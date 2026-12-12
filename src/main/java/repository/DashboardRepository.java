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

/** Read-only aggregates for the administrator dashboard. */
public class DashboardRepository {
    public Map<String, Object> loadRevenueReport(String period, int year, int month) {
        return loadRevenueReport(period, year, month, null, null, null);
    }

    public Map<String, Object> loadRevenueReport(String period, int year, int month,
                                                  Long towerId, Long floorId, Long roomId) {
        return loadRevenueReport(period, year, month, towerId, floorId, roomId, null, null);
    }

    public Map<String, Object> loadRevenueReport(String period, int year, int month,
                                                  Long towerId, Long floorId, Long roomId,
                                                  LocalDate startDate, LocalDate endDate) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            StringBuilder hql = new StringBuilder("""
                    from ThanhToan tt
                    where tt.datPhong is not null
                      and tt.trangThai in ('Thành công', 'THANH_CONG')
                    """);
            boolean hasLocationFilter = towerId != null || floorId != null || roomId != null;
            if (hasLocationFilter) {
                hql.append(" and exists (select ct.id from DatPhongChiTiet ct join ct.phong p join p.tang t where ct.datPhong.id = tt.datPhong.id");
                if (towerId != null) hql.append(" and t.toaNha.idToaNha = :towerId");
                if (floorId != null) hql.append(" and t.idTang = :floorId");
                if (roomId != null) hql.append(" and p.id = :roomId");
                hql.append(")");
            }
            hql.append(" order by tt.thoiGianThanhToan asc, tt.id asc");
            var query = session.createQuery(hql.toString(), ThanhToan.class);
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

    public List<Object[]> loadRoomFilterRows() {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.createQuery("""
                    select b.idToaNha, b.ten, t.idTang, t.soTang, p.id, p.maPhong
                    from Phong p join p.tang t join t.toaNha b
                    order by b.idToaNha, t.soTang, p.maPhong
                    """, Object[].class).getResultList();
        }
    }

    public Map<String, Object> loadStatistics() {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            Map<String, Object> stats = new LinkedHashMap<>();
            stats.put("totalRooms", count(session, "select count(p.id) from Phong p"));
            stats.put("totalBookings", count(session, "select count(d.id) from DatPhong d"));
            stats.put("totalCustomers", count(session, "select count(k.id) from KhachHang k"));
            stats.put("totalStaff", count(session,
                    "select count(nv.idNhanVien) from NhanVien nv where nv.vaiTro is null or nv.vaiTro.maVaiTro <> 'ADMIN'"));
            stats.put("totalServices", count(session, "select count(d.id_dich_vu) from DichVu d"));
            stats.put("serviceUses", count(session, "select count(s.id_su_dung_dich_vu) from SuDungDichVu s"));
            stats.put("successfulPayments", count(session,
                    "select count(tt.id) from ThanhToan tt where tt.datPhong is not null and tt.trangThai in ('Thành công', 'THANH_CONG')"));
            stats.put("revenueCollected", sum(session,
                    "select sum(tt.tienThanhToan) from ThanhToan tt where tt.datPhong is not null and tt.trangThai in ('Thành công', 'THANH_CONG')"));
            long activeCards = 0;
            BigDecimal activeBalance = BigDecimal.ZERO;
            List<Object[]> cardStatuses = session.createQuery("""
                    select t.trangThai, count(t.id), sum(t.soDu)
                    from TheThanhVien t group by t.trangThai
                    """, Object[].class).getResultList();
            for (Object[] row : cardStatuses) {
                if (!isActiveCardStatus(row[0] == null ? null : row[0].toString())) continue;
                activeCards += ((Number) row[1]).longValue();
                if (row[2] != null) activeBalance = activeBalance.add((BigDecimal) row[2]);
            }
            stats.put("activeMemberCards", activeCards);
            stats.put("memberBalance", activeBalance);
            stats.put("roomStatusCounts", groupedCounts(session,
                    "select p.trangThai, count(p.id) from Phong p group by p.trangThai"));
            stats.put("bookingStatusCounts", groupedCounts(session,
                    "select c.trangThai, count(distinct c.datPhong.id) from DatPhongChiTiet c group by c.trangThai"));
            return stats;
        }
    }

    private boolean isActiveCardStatus(String status) {
        if (status == null || status.isBlank()) return false;
        String normalized = Normalizer.normalize(status.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").replace('đ', 'd').replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_+|_+$", "");
        return normalized.equals("hoat_dong") || normalized.equals("dang_hoat_dong");
    }

    /**
     * Safely execute a count query. Returns 0 if the query returns null.
     */
    private Long count(Session session, String hql) {
        try {
            Long value = session.createQuery(hql, Long.class).getSingleResult();
            return value != null ? value : 0L;
        } catch (Exception e) {
            // Log could be added; for now return 0 to avoid breaking dashboard
            return 0L;
        }
    }

    private BigDecimal sum(Session session, String hql) {
        BigDecimal value = session.createQuery(hql, BigDecimal.class).getSingleResult();
        return value == null ? BigDecimal.ZERO : value;
    }

    private Map<String, Long> groupedCounts(Session session, String hql) {
        Map<String, Long> values = new LinkedHashMap<>();
        List<Object[]> rows = session.createQuery(hql, Object[].class).getResultList();
        for (Object[] row : rows) {
            values.put(String.valueOf(row[0]), ((Number) row[1]).longValue());
        }
        return values;
    }
}
