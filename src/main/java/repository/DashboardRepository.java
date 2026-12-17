package repository;

import org.hibernate.Session;
import entity.ThanhToan;
import util.HibernateConfig;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.text.Normalizer;
import java.util.Locale;

/**
 * Repository truy vấn tổng hợp chỉ đọc (read-only) phục vụ bảng điều khiển quản trị:
 * báo cáo doanh thu, phân bổ loại phòng/dịch vụ và các chỉ số thống kê tổng quan.
 */
public class DashboardRepository {
    /** Các trạng thái thanh toán được tính là đã thu tiền thành công. */
    private static final List<String> PAID_STATUSES = List.of("Thành công", "THANH_CONG");

    /** Tải báo cáo doanh thu theo kỳ (không lọc theo vị trí tòa/tầng/phòng). */
    public Map<String, Object> loadRevenueReport(String period, int year, int month) {
        return loadRevenueReport(period, year, month, null, null, null);
    }

    /** Tải báo cáo doanh thu theo kỳ và tùy chọn lọc theo tòa nhà, tầng, phòng. */
    public Map<String, Object> loadRevenueReport(String period, int year, int month,
                                                  Long towerId, Long floorId, Long roomId) {
        return loadRevenueReport(period, year, month, towerId, floorId, roomId, null, null);
    }

    /**
     * Tải báo cáo doanh thu tổng hợp từ bảng {@link ThanhToan} theo kỳ ({@code day}, {@code month},
     * {@code quarter}, {@code year}, {@code range}), có thể lọc theo vị trí phòng và khoảng ngày tùy chọn.
     * Tự động điền các mốc thời gian không có giao dịch với giá trị 0 để biểu đồ liên tục.
     */
    public Map<String, Object> loadRevenueReport(String period, int year, int month,
                                                  Long towerId, Long floorId, Long roomId,
                                                  LocalDate startDate, LocalDate endDate) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            StringBuilder hql = new StringBuilder("""
                    from ThanhToan tt
                    where tt.datPhong is not null
                      and tt.trangThai in :paidStatuses
                    """);
            boolean hasLocationFilter = towerId != null || floorId != null || roomId != null;
            if (hasLocationFilter) {
                // Lọc theo phòng hiện tại (bản ghi LichSuDoiPhong đang mở: ketThucLuc IS NULL) của đơn đặt phòng.
                hql.append(" and exists (select ls.idLichSuDoiPhong from LichSuDoiPhong ls join ls.datPhongChiTiet ct join ls.phong p join p.tang t where ct.datPhong.id = tt.datPhong.id and ls.ketThucLuc is null");
                if (towerId != null) hql.append(" and t.toaNha.idToaNha = :towerId");
                if (floorId != null) hql.append(" and t.idTang = :floorId");
                if (roomId != null) hql.append(" and p.id = :roomId");
                hql.append(")");
            }
            hql.append(" order by tt.thoiGianThanhToan asc, tt.id asc");
            var query = session.createQuery(hql.toString(), ThanhToan.class)
                    .setParameter("paidStatuses", PAID_STATUSES);
            if (towerId != null) query.setParameter("towerId", towerId);
            if (floorId != null) query.setParameter("floorId", floorId);
            if (roomId != null) query.setParameter("roomId", roomId);
            List<ThanhToan> payments = query.getResultList();
            Map<String, Object[]> grouped = new TreeMap<>();
            int yearMin = year;
            int yearMax = year;
            for (ThanhToan payment : payments) {
                LocalDateTime paidAt = payment.getThoiGianThanhToan();
                if (paidAt == null) continue;
                LocalDate date = paidAt.toLocalDate();
                if ("range".equals(period)
                        && (startDate == null || endDate == null || endDate.isBefore(startDate))) continue;
                if (startDate != null && date.isBefore(startDate)) continue;
                if (endDate != null && date.isAfter(endDate)) continue;
                yearMin = Math.min(yearMin, date.getYear());
                yearMax = Math.max(yearMax, date.getYear());
                String key;
                String label;
                switch (period) {
                    case "day" -> {
                        if (date.getYear() != year || date.getMonthValue() != month) continue;
                        key = String.format("%04d-%02d-%02d", year, month, date.getDayOfMonth());
                        label = String.format("%02d/%02d", date.getDayOfMonth(), month);
                    }
                    case "quarter" -> {
                        if (date.getYear() != year) continue;
                        int quarter = (date.getMonthValue() - 1) / 3 + 1;
                        key = String.format("Q%d", quarter);
                        label = key;
                    }
                    case "year" -> {
                        key = String.valueOf(date.getYear());
                        label = key;
                    }
                    case "range" -> {
                        key = date.toString();
                        label = String.format("%02d/%02d", date.getDayOfMonth(), date.getMonthValue());
                    }
                    default -> {
                        if (date.getYear() != year) continue;
                        key = String.format("%02d", date.getMonthValue());
                        label = String.format("%02d/%d", date.getMonthValue(), year);
                    }
                }
                Object[] values = grouped.get(key);
                if (values == null) {
                    values = new Object[]{label, BigDecimal.ZERO, 0L};
                    grouped.put(key, values);
                }
                values[1] = ((BigDecimal) values[1]).add(payment.getTienThanhToan() == null ? BigDecimal.ZERO : payment.getTienThanhToan());
                values[2] = (Long) values[2] + 1;
            }

            if ("day".equals(period)) {
                int days = LocalDate.of(year, month, 1).lengthOfMonth();
                for (int day = 1; day <= days; day++) {
                    String key = String.format("%04d-%02d-%02d", year, month, day);
                    grouped.putIfAbsent(key, new Object[]{String.format("%02d/%02d", day, month), BigDecimal.ZERO, 0L});
                }
            } else if ("month".equals(period)) {
                for (int m = 1; m <= 12; m++) {
                    String key = String.format("%02d", m);
                    grouped.putIfAbsent(key, new Object[]{String.format("%02d/%d", m, year), BigDecimal.ZERO, 0L});
                }
            } else if ("quarter".equals(period)) {
                for (int q = 1; q <= 4; q++) {
                    String key = "Q" + q;
                    grouped.putIfAbsent(key, new Object[]{key, BigDecimal.ZERO, 0L});
                }
            } else if ("range".equals(period) && startDate != null && endDate != null
                    && !endDate.isBefore(startDate)) {
                for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
                    grouped.putIfAbsent(date.toString(), new Object[]{
                            String.format("%02d/%02d", date.getDayOfMonth(), date.getMonthValue()), BigDecimal.ZERO, 0L});
                }
            }

            List<Map<String, Object>> rows = new ArrayList<>();
            BigDecimal total = BigDecimal.ZERO;
            long count = 0;
            for (Object[] values : grouped.values()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("label", values[0]);
                row.put("value", values[1]);
                row.put("count", values[2]);
                rows.add(row);
                total = total.add((BigDecimal) values[1]);
                count += (Long) values[2];
            }
            Map<String, Object> report = new LinkedHashMap<>();
            report.put("revenueRows", rows);
            report.put("reportRevenueCollected", total);
            report.put("reportPaymentCount", count);
            report.put("reportYearMin", yearMin);
            report.put("reportYearMax", yearMax);
            return report;
        }
    }

    /** Lấy danh sách cấu trúc phân cấp Tòa nhà -> Tầng -> Phòng dùng cho bộ lọc trên dashboard. */
    public List<Object[]> loadRoomFilterRows() {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.createQuery("""
                    select b.idToaNha, b.ten, t.idTang, t.soTang, p.id, p.maPhong
                    from Phong p join p.tang t join t.toaNha b
                    order by b.idToaNha, t.soTang, p.maPhong
                    """, Object[].class).getResultList();
        }
    }

    /** Thống kê phân bổ lượt đặt loại phòng và số lượng dịch vụ toàn thời gian. */
    public Map<String, Object> loadBookingDistributions() {
        return loadBookingDistributions("year", LocalDate.now().getYear(), LocalDate.now().getMonthValue(),
                null, null, null, null, null);
    }

    /**
     * Thống kê phân bổ lượt đặt theo loại phòng và số lượng dịch vụ sử dụng theo kỳ và vị trí.
     * Với mỗi chi tiết đặt phòng, lấy bản ghi {@code LichSuDoiPhong} mới nhất để phản ánh phòng sau cùng (kể cả đã đổi phòng).
     */
    public Map<String, Object> loadBookingDistributions(String period, int year, int month,
                                                        Long towerId, Long floorId, Long roomId,
                                                        LocalDate startDate, LocalDate endDate) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            StringBuilder roomHql = new StringBuilder("""
                    select lp.ten, coalesce(c.thoiGianCheckIn, dp.thoiGianNhanPhong)
                    from LichSuDoiPhong ls join ls.datPhongChiTiet c join c.datPhong dp join ls.phong p join p.tang t join p.loaiPhong lp
                    where ls.idLichSuDoiPhong = (select max(ls2.idLichSuDoiPhong) from LichSuDoiPhong ls2 where ls2.datPhongChiTiet = c)
                      and c.trangThai in :statuses
                    """);
            if (towerId != null) roomHql.append(" and t.toaNha.idToaNha = :towerId");
            if (floorId != null) roomHql.append(" and t.idTang = :floorId");
            if (roomId != null) roomHql.append(" and p.id = :roomId");
            var roomQuery = session.createQuery(roomHql.toString(), Object[].class)
                    .setParameter("statuses", List.of("Đã xác nhận", "Khách đang ở", "Đã trả phòng",
                            "DA_XAC_NHAN", "KHACH_DANG_O", "DANG_LUU_TRU", "DANG_O", "DA_TRA_PHONG",
                            "Đang lưu trú", "Khách đang lưu trú"));
            if (towerId != null) roomQuery.setParameter("towerId", towerId);
            if (floorId != null) roomQuery.setParameter("floorId", floorId);
            if (roomId != null) roomQuery.setParameter("roomId", roomId);

            Map<String, BigDecimal> roomCounts = new LinkedHashMap<>();
            for (Object[] row : roomQuery.getResultList()) {
                LocalDateTime dt = (LocalDateTime) row[1];
                if (!matchesPeriod(dt, period, year, month, startDate, endDate)) continue;
                String label = row[0] == null ? "Chưa đặt tên" : row[0].toString().trim();
                roomCounts.merge(label, BigDecimal.ONE, BigDecimal::add);
            }

            StringBuilder serviceHql = new StringBuilder("""
                    select d.ten_dich_vu, s.so_luong, coalesce(s.thoi_gian_su_dung, dp.thoiGianNhanPhong)
                    from SuDungDichVu s join s.dichVu d join s.datPhong dp
                    where s.trang_thai in :statuses
                      and dp.trangThai not in :excluded
                    """);
            boolean hasLocationFilter = towerId != null || floorId != null || roomId != null;
            if (hasLocationFilter) {
                serviceHql.append(" and exists (select ls.idLichSuDoiPhong from LichSuDoiPhong ls join ls.datPhongChiTiet ct join ls.phong p join p.tang t where ct.datPhong.id = dp.id and ls.ketThucLuc is null");
                if (towerId != null) serviceHql.append(" and t.toaNha.idToaNha = :towerId");
                if (floorId != null) serviceHql.append(" and t.idTang = :floorId");
                if (roomId != null) serviceHql.append(" and p.id = :roomId");
                serviceHql.append(")");
            }
            var serviceQuery = session.createQuery(serviceHql.toString(), Object[].class)
                    .setParameter("statuses", List.of("CHO_XU_LY", "DA_HOAN_THANH"))
                    .setParameter("excluded", List.of("Đã hủy", "Không đến", "Không thành công",
                            "DA_HUY", "KHONG_DEN", "KHONG_THANH_CONG"));
            if (towerId != null) serviceQuery.setParameter("towerId", towerId);
            if (floorId != null) serviceQuery.setParameter("floorId", floorId);
            if (roomId != null) serviceQuery.setParameter("roomId", roomId);

            Map<String, BigDecimal> serviceCounts = new LinkedHashMap<>();
            for (Object[] row : serviceQuery.getResultList()) {
                LocalDateTime dt = (LocalDateTime) row[2];
                if (!matchesPeriod(dt, period, year, month, startDate, endDate)) continue;
                BigDecimal qty = row[1] == null ? BigDecimal.ZERO : new BigDecimal(row[1].toString());
                if (qty.signum() <= 0) continue;
                String label = row[0] == null ? "Chưa đặt tên" : row[0].toString().trim();
                serviceCounts.merge(label, qty, BigDecimal::add);
            }

            return Map.of(
                    "roomDistribution", distribution(toSortedRows(roomCounts)),
                    "serviceDistribution", distribution(toSortedRows(serviceCounts)));
        }
    }

    /** Kiểm tra mốc thời gian có thuộc kỳ lọc đang chọn ({@code year}, {@code range}, {@code day}, mặc định theo năm) hay không. */
    private boolean matchesPeriod(LocalDateTime dateTime, String period, int year, int month,
                                  LocalDate startDate, LocalDate endDate) {
        if ("year".equals(period)) return true;
        if (dateTime == null) return false;
        LocalDate date = dateTime.toLocalDate();
        if ("range".equals(period)) {
            if (startDate == null || endDate == null || endDate.isBefore(startDate)) return false;
            return !date.isBefore(startDate) && !date.isAfter(endDate);
        }
        if ("day".equals(period)) {
            return date.getYear() == year && date.getMonthValue() == month;
        }
        return date.getYear() == year;
    }

    /** Chuyển map đếm sang danh sách dòng đã sắp xếp giảm dần theo giá trị (cùng giá trị thì theo tên A-Z). */
    private List<Object[]> toSortedRows(Map<String, BigDecimal> counts) {
        List<Map.Entry<String, BigDecimal>> entries = new ArrayList<>(counts.entrySet());
        entries.sort((a, b) -> {
            int cmp = b.getValue().compareTo(a.getValue());
            return cmp != 0 ? cmp : a.getKey().compareToIgnoreCase(b.getKey());
        });
        List<Object[]> rows = new ArrayList<>(entries.size());
        for (Map.Entry<String, BigDecimal> entry : entries) {
            rows.add(new Object[]{entry.getKey(), entry.getKey(), entry.getValue()});
        }
        return rows;
    }

    /** Tính tỷ lệ phần trăm, gán màu và tạo chuỗi CSS {@code conic-gradient} cho biểu đồ tròn. */
    private Map<String, Object> distribution(List<Object[]> rows) {
        BigDecimal total = BigDecimal.ZERO;
        for (Object[] row : rows) total = total.add(new BigDecimal(row[2].toString()));
        List<Map<String, Object>> items = new ArrayList<>();
        List<String> stops = new ArrayList<>();
        String[] colors = {"#538572", "#d29b48", "#527ba4", "#a16c94", "#729baf", "#a47d56",
                "#74845a", "#bd7264", "#747ab0", "#459b98", "#986e59", "#899b44"};
        BigDecimal position = BigDecimal.ZERO;
        for (Object[] row : rows) {
            BigDecimal value = new BigDecimal(row[2].toString());
            if (value.signum() <= 0 || total.signum() <= 0) continue;
            int index = items.size();
            String color = index < colors.length ? colors[index] : "hsl(" + ((index * 137) % 360) + " 55% 48%)";
            BigDecimal percent = value.multiply(BigDecimal.valueOf(100)).divide(total, 4, java.math.RoundingMode.HALF_UP);
            BigDecimal end = position.add(percent).min(BigDecimal.valueOf(100));
            stops.add(color + " " + position.toPlainString() + "% " + end.toPlainString() + "%");
            items.add(Map.of("label", row[1] == null ? "Chưa đặt tên" : row[1].toString(),
                    "value", value, "percent", percent, "color", color));
            position = end;
        }
        String gradient = stops.isEmpty() ? "#dce4df" : "conic-gradient(" + String.join(", ", stops) + ")";
        return Map.of("items", items, "total", total, "background", gradient);
    }

    /** Tải các chỉ số tổng quan cho dashboard (tổng phòng, đơn, khách, nhân viên không tính ADMIN, doanh thu, thẻ hoạt động và đếm theo trạng thái). */
    public Map<String, Object> loadStatistics() {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            Map<String, Object> stats = new LinkedHashMap<>();
            stats.put("totalRooms", count(session, "select count(p.id) from Phong p"));
            stats.put("totalBookings", count(session, "select count(d.id) from DatPhong d"));
            stats.put("totalCustomers", count(session, "select count(k.id) from KhachHang k"));
            stats.put("totalStaff", count(session,
                    "select count(nv.idNhanVien) from NhanVien nv left join nv.nguoiDung nd left join nd.vaiTro vt where vt is null or vt.maVaiTro <> 'ADMIN'"));
            stats.put("totalServices", count(session, "select count(d.id_dich_vu) from DichVu d"));
            stats.put("serviceUses", count(session, "select count(s.id_su_dung_dich_vu) from SuDungDichVu s"));
            Long successfulPayments = session.createQuery(
                            "select count(tt.id) from ThanhToan tt where tt.datPhong is not null and tt.trangThai in :paidStatuses",
                            Long.class)
                    .setParameter("paidStatuses", PAID_STATUSES)
                    .getSingleResult();
            stats.put("successfulPayments", successfulPayments != null ? successfulPayments : 0L);
            BigDecimal revenueCollected = session.createQuery(
                            "select sum(tt.tienThanhToan) from ThanhToan tt where tt.datPhong is not null and tt.trangThai in :paidStatuses",
                            BigDecimal.class)
                    .setParameter("paidStatuses", PAID_STATUSES)
                    .getSingleResult();
            stats.put("revenueCollected", revenueCollected != null ? revenueCollected : BigDecimal.ZERO);
            long activeCards = 0;
            List<Object[]> cardStatuses = session.createQuery("""
                    select t.trangThai, count(t.id)
                    from TheThanhVien t group by t.trangThai
                    """, Object[].class).getResultList();
            for (Object[] row : cardStatuses) {
                if (!isActiveCardStatus(row[0] == null ? null : row[0].toString())) continue;
                activeCards += ((Number) row[1]).longValue();
            }
            stats.put("activeMemberCards", activeCards);
            stats.put("roomStatusCounts", groupedCounts(session,
                    "select p.trangThai, count(p.id) from Phong p group by p.trangThai"));
            stats.put("bookingStatusCounts", groupedCounts(session,
                    "select c.trangThai, count(distinct c.datPhong.id) from DatPhongChiTiet c group by c.trangThai"));
            return stats;
        }
    }

    /** Chuẩn hóa không dấu để nhận diện trạng thái thẻ thành viên đang hoạt động ("Hoạt động" / "Đang hoạt động"). */
    private boolean isActiveCardStatus(String status) {
        if (status == null || status.isBlank()) return false;
        String normalized = Normalizer.normalize(status.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").replace('đ', 'd').replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_+|_+$", "");
        return normalized.equals("hoat_dong") || normalized.equals("dang_hoat_dong");
    }

    /** Thực thi câu truy vấn đếm an toàn; trả về 0 nếu kết quả null hoặc gặp lỗi để không làm vỡ dashboard. */
    private Long count(Session session, String hql) {
        try {
            Long value = session.createQuery(hql, Long.class).getSingleResult();
            return value != null ? value : 0L;
        } catch (Exception e) {
            // Trả về 0 thay vì ném lỗi để các chỉ số khác trên dashboard vẫn hiển thị được.
            return 0L;
        }
    }

    /** Thực thi câu truy vấn tính tổng {@link BigDecimal}, trả về 0 nếu không có bản ghi. */
    private BigDecimal sum(Session session, String hql) {
        BigDecimal value = session.createQuery(hql, BigDecimal.class).getSingleResult();
        return value == null ? BigDecimal.ZERO : value;
    }

    /** Chạy truy vấn GROUP BY (nhãn, số lượng) và trả về map giữ nguyên thứ tự truy vấn. */
    private Map<String, Long> groupedCounts(Session session, String hql) {
        Map<String, Long> values = new LinkedHashMap<>();
        List<Object[]> rows = session.createQuery(hql, Object[].class).getResultList();
        for (Object[] row : rows) {
            values.put(String.valueOf(row[0]), ((Number) row[1]).longValue());
        }
        return values;
    }
}
