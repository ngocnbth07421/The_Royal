package repository;

import controller.NghiepVuException;
import entity.BangThuChi;
import entity.DanhMucChi;
import entity.NhanVien;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateConfig;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class QuanLyTaiChinhRepository {
    private static final ZoneId HOTEL_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final String DANH_MUC_DOANH_THU = "Doanh thu";
    private static final String DANH_MUC_LUONG = "Lương nhân viên";

    public List<DanhMucChi> layDanhMuc() {
        khoiTaoDanhMucChiMacDinh();
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return s.createQuery("""
                            from DanhMucChi d
                            where lower(d.tenDanhMuc) not in (:revenue, :salary)
                            order by d.tenDanhMuc
                            """, DanhMucChi.class)
                    .setParameter("revenue", DANH_MUC_DOANH_THU.toLowerCase(java.util.Locale.ROOT))
                    .setParameter("salary", DANH_MUC_LUONG.toLowerCase(java.util.Locale.ROOT))
                    .list();
        }
    }

    public List<DanhMucChi> layDanhMucChiPhiNhapTay() {
        khoiTaoDanhMucChiMacDinh();
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return s.createQuery("""
                            from DanhMucChi d
                            where d.tenDanhMuc not in (:revenue, :salary)
                            order by d.tenDanhMuc
                            """, DanhMucChi.class)
                    .setParameter("revenue", DANH_MUC_DOANH_THU)
                    .setParameter("salary", DANH_MUC_LUONG).list();
        }
    }

    /** Restore missing standard expense categories so they remain available for manual transactions. */
    private void khoiTaoDanhMucChiMacDinh() {
        Map<String, String> defaults = Map.of(
                "Tiền điện", "Vận hành",
                "Tiền nước", "Vận hành",
                "Bảo trì, sửa chữa", "Vận hành",
                "Vật tư, đồ dùng phòng", "Vật tư",
                "Chi phí khác", "Khác"
        );
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Transaction tx = s.beginTransaction();
            try {
                List<String> existingNames = s.createQuery("select lower(d.tenDanhMuc) from DanhMucChi d", String.class).list();
                java.util.Set<String> existing = new java.util.HashSet<>(existingNames);
                for (Map.Entry<String, String> entry : defaults.entrySet()) {
                    if (existing.contains(entry.getKey().toLowerCase(java.util.Locale.ROOT))) continue;
                    DanhMucChi category = new DanhMucChi();
                    category.setTenDanhMuc(entry.getKey());
                    category.setLoaiChiPhi(entry.getValue());
                    s.persist(category);
                }
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }

    public List<BangThuChi> layGiaoDich() {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return s.createQuery("""
                            select b from BangThuChi b join fetch b.danhMucChi
                            order by b.thoiGian desc, b.idThuChi desc
                            """, BangThuChi.class)
                    .setMaxResults(200).list();
        }
    }

    public List<BangThuChi> layGiaoDich(LocalDateTime start, LocalDateTime endExclusive) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return s.createQuery("""
                            select b from BangThuChi b join fetch b.danhMucChi
                            where b.thoiGian >= :start and b.thoiGian < :end
                            order by b.thoiGian desc, b.idThuChi desc
                            """, BangThuChi.class)
                    .setParameter("start", start)
                    .setParameter("end", endExclusive).setMaxResults(500).list();
        }
    }

    public long demGiaoDich(LocalDateTime start, LocalDateTime endExclusive, String keyword, String type, Long categoryId) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            var query = s.createQuery(buildTransactionCountHql(start, endExclusive, keyword, type, categoryId), Long.class);
            bindTransactionFilters(query, start, endExclusive, keyword, type, categoryId);
            return query.getSingleResult();
        }
    }

    public List<BangThuChi> timGiaoDich(LocalDateTime start, LocalDateTime endExclusive, String keyword,
                                        String type, Long categoryId, int page, int pageSize) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            var query = s.createQuery(buildTransactionListHql(start, endExclusive, keyword, type, categoryId), BangThuChi.class);
            bindTransactionFilters(query, start, endExclusive, keyword, type, categoryId);
            return query.setFirstResult(Math.max(0, (page - 1) * pageSize)).setMaxResults(pageSize).list();
        }
    }

    private String buildTransactionWhere(LocalDateTime start, LocalDateTime endExclusive, String keyword, String type, Long categoryId) {
        StringBuilder hql = new StringBuilder(" where b.thoiGian >= :start");
        if (endExclusive != null) hql.append(" and b.thoiGian < :end");
        if (keyword != null && !keyword.isBlank()) hql.append(" and (lower(coalesce(b.ghiChu, '')) like :keyword").append(isLong(keyword) ? " or b.idThuChi = :id" : "").append(")");
        if (type != null && !type.isBlank()) hql.append(" and b.loaiGiaoDich = :type");
        if (categoryId != null) hql.append(" and b.danhMucChi.idDanhMuc = :categoryId");
        return hql.toString();
    }

    private String buildTransactionCountHql(LocalDateTime start, LocalDateTime endExclusive, String keyword, String type, Long categoryId) {
        return "select count(b.idThuChi) from BangThuChi b" + buildTransactionWhere(start, endExclusive, keyword, type, categoryId);
    }

    private String buildTransactionListHql(LocalDateTime start, LocalDateTime endExclusive, String keyword, String type, Long categoryId) {
        return "select b from BangThuChi b join fetch b.danhMucChi" + buildTransactionWhere(start, endExclusive, keyword, type, categoryId)
                + " order by b.thoiGian desc, b.idThuChi desc";
    }

    private void bindTransactionFilters(org.hibernate.query.Query<?> query, LocalDateTime start, LocalDateTime endExclusive,
                                        String keyword, String type, Long categoryId) {
        query.setParameter("start", start);
        if (endExclusive != null) query.setParameter("end", endExclusive);
        if (keyword != null && !keyword.isBlank()) {
            query.setParameter("keyword", "%" + keyword.trim().toLowerCase(java.util.Locale.ROOT) + "%");
            if (isLong(keyword)) query.setParameter("id", Long.valueOf(keyword.trim()));
        }
        if (type != null && !type.isBlank()) query.setParameter("type", type);
        if (categoryId != null) query.setParameter("categoryId", categoryId);
    }

    private boolean isLong(String value) {
        try { Long.valueOf(value.trim()); return true; }
        catch (RuntimeException e) { return false; }
    }

    public Map<String, BigDecimal> layThongKeThanhToan() {
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        result.put("tienMat", BigDecimal.ZERO);
        result.put("chuyenKhoan", BigDecimal.ZERO);
        result.put("the", BigDecimal.ZERO);
        result.put("tong", BigDecimal.ZERO);
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            List<Object[]> rows = s.createQuery("""
                            select t.phuongThucThanhToan, coalesce(sum(t.tienThanhToan), 0)
                            from ThanhToan t
                            where t.trangThai in ('Thành công', 'THANH_CONG')
                              and t.datPhong is not null
                            group by t.phuongThucThanhToan
                            """, Object[].class).list();
            for (Object[] row : rows) {
                String method = row[0] == null ? "" : row[0].toString().trim().toUpperCase(java.util.Locale.ROOT);
                BigDecimal amount = row[1] instanceof BigDecimal value ? value : BigDecimal.ZERO;
                String bucket = switch (method) {
                    case "TIỀN MẶT", "TIEN_MAT" -> "tienMat";
                    case "VNPAY", "CHUYỂN KHOẢN", "CHUYEN_KHOAN" -> "chuyenKhoan";
                    case "THẺ", "THE" -> "the";
                    default -> null;
                };
                if (bucket != null) result.put(bucket, result.get(bucket).add(amount));
                result.put("tong", result.get("tong").add(amount));
            }
            BigDecimal topups = s.createQuery("""
                            select coalesce(sum(t.tienThanhToan), 0)
                            from ThanhToan t
                            where t.trangThai in ('Thành công', 'THANH_CONG')
                              and t.theThanhVien is not null and t.datPhong is null
                            """, BigDecimal.class).uniqueResult();
            result.put("the", result.get("the").add(topups == null ? BigDecimal.ZERO : topups));
        }
        return result;
    }

    public Map<String, BigDecimal> layThongKeThanhToan(LocalDateTime start, LocalDateTime endExclusive) {
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        result.put("tienMat", BigDecimal.ZERO);
        result.put("chuyenKhoan", BigDecimal.ZERO);
        result.put("the", BigDecimal.ZERO);
        result.put("tong", BigDecimal.ZERO);
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            List<Object[]> rows = s.createQuery("""
                            select t.phuongThucThanhToan, coalesce(sum(t.tienThanhToan), 0)
                            from ThanhToan t
                            where t.trangThai in ('Thành công', 'THANH_CONG')
                              and t.datPhong is not null
                              and t.thoiGianThanhToan >= :start and t.thoiGianThanhToan < :end
                            group by t.phuongThucThanhToan
                            """, Object[].class)
                    .setParameter("start", start).setParameter("end", endExclusive).list();
            for (Object[] row : rows) {
                String method = row[0] == null ? "" : row[0].toString().trim().toUpperCase(java.util.Locale.ROOT);
                BigDecimal amount = row[1] instanceof BigDecimal value ? value : BigDecimal.ZERO;
                String bucket = switch (method) {
                    case "TIỀN MẶT", "TIEN_MAT" -> "tienMat";
                    case "VNPAY", "CHUYỂN KHOẢN", "CHUYEN_KHOAN" -> "chuyenKhoan";
                    case "THẺ", "THE" -> "the";
                    default -> null;
                };
                if (bucket != null) result.put(bucket, result.get(bucket).add(amount));
                result.put("tong", result.get("tong").add(amount));
            }
            BigDecimal topups = s.createQuery("""
                            select coalesce(sum(t.tienThanhToan), 0)
                            from ThanhToan t
                            where t.trangThai in ('Thành công', 'THANH_CONG')
                              and t.theThanhVien is not null and t.datPhong is null
                              and t.thoiGianThanhToan >= :start and t.thoiGianThanhToan < :end
                            """, BigDecimal.class)
                    .setParameter("start", start).setParameter("end", endExclusive).uniqueResult();
            result.put("the", result.get("the").add(topups == null ? BigDecimal.ZERO : topups));
        }
        return result;
    }

    public BigDecimal layDoanhThuThang(YearMonth month) {
        return tongThanhToan(month);
    }

    public BigDecimal layDoanhThu(LocalDateTime start, LocalDateTime endExclusive) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            BigDecimal payments = s.createQuery("""
                            select coalesce(sum(t.tienThanhToan), 0) from ThanhToan t
                            where t.thoiGianThanhToan >= :start and t.thoiGianThanhToan < :end
                              and t.trangThai in ('Thành công', 'THANH_CONG') and t.datPhong is not null
                            """, BigDecimal.class)
                    .setParameter("start", start).setParameter("end", endExclusive).getSingleResult();
            BigDecimal manualIncome = s.createQuery("""
                            select coalesce(sum(b.soTien), 0) from BangThuChi b
                            where b.loaiGiaoDich = 'THU' and b.thoiGian >= :start and b.thoiGian < :end
                              and b.danhMucChi.tenDanhMuc <> :revenue
                            """, BigDecimal.class)
                    .setParameter("start", start).setParameter("end", endExclusive)
                    .setParameter("revenue", DANH_MUC_DOANH_THU)
                    .getSingleResult();
            return payments.add(manualIncome);
        }
    }

    /** Manually entered income, excluding the system's month-close revenue summaries. */
    public BigDecimal layThuNhapThuCong(LocalDateTime start, LocalDateTime endExclusive) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return s.createQuery("""
                            select coalesce(sum(b.soTien), 0) from BangThuChi b
                            where b.loaiGiaoDich = 'THU' and b.thoiGian >= :start and b.thoiGian < :end
                              and b.danhMucChi.tenDanhMuc <> :revenue
                            """, BigDecimal.class)
                    .setParameter("start", start).setParameter("end", endExclusive)
                    .setParameter("revenue", DANH_MUC_DOANH_THU)
                    .getSingleResult();
        }
    }

    public BigDecimal layChiPhiThuCongThang(YearMonth month) {
        LocalDateTime start = month.atDay(1).atStartOfDay();
        LocalDateTime end = month.plusMonths(1).atDay(1).atStartOfDay();
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return s.createQuery("""
                            select coalesce(sum(b.soTien), 0) from BangThuChi b
                            where b.loaiGiaoDich = 'CHI' and b.danhMucChi.tenDanhMuc <> :salary
                              and b.thoiGian >= :start and b.thoiGian < :end
                            """, BigDecimal.class).setParameter("salary", DANH_MUC_LUONG)
                    .setParameter("start", start).setParameter("end", end).getSingleResult();
        }
    }

    public BigDecimal layChiPhiThuCong(LocalDateTime start, LocalDateTime endExclusive) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return s.createQuery("""
                            select coalesce(sum(b.soTien), 0) from BangThuChi b
                            where b.loaiGiaoDich = 'CHI' and b.danhMucChi.tenDanhMuc <> :salary
                              and b.thoiGian >= :start and b.thoiGian < :end
                            """, BigDecimal.class).setParameter("salary", DANH_MUC_LUONG)
                    .setParameter("start", start).setParameter("end", endExclusive).getSingleResult();
        }
    }

    public BigDecimal layLuongDaXacNhanThang(YearMonth month) {
        LocalDate start = month.atDay(1);
        LocalDate end = month.atEndOfMonth();
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return s.createQuery("""
                            select coalesce(sum(b.luongTong), 0) from BangLuong b
                            where b.thoiGianNhan between :start and :end
                              and b.trangThai in ('Đã xác nhận', 'DA_XAC_NHAN')
                            """, BigDecimal.class).setParameter("start", start).setParameter("end", end).getSingleResult();
        }
    }

    public BigDecimal layLuongDaXacNhan(LocalDate start, LocalDate endInclusive) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return s.createQuery("""
                            select coalesce(sum(b.luongTong), 0) from BangLuong b
                            where b.thoiGianNhan between :start and :end
                              and b.trangThai in ('Đã xác nhận', 'DA_XAC_NHAN')
                            """, BigDecimal.class).setParameter("start", start)
                    .setParameter("end", endInclusive).getSingleResult();
        }
    }

    public List<entity.BangLuong> layBangLuongThang(YearMonth month) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return s.createQuery("""
                            select b from BangLuong b join fetch b.nhanVien
                            where b.thoiGianNhan between :start and :end
                            order by b.nhanVien.hoTen, b.idBangLuong
                            """, entity.BangLuong.class)
                    .setParameter("start", month.atDay(1)).setParameter("end", month.atEndOfMonth()).list();
        }
    }

    public List<entity.BangLuong> layBangLuong(LocalDate start, LocalDate endInclusive) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return s.createQuery("""
                            select b from BangLuong b join fetch b.nhanVien
                            where b.thoiGianNhan between :start and :end
                            order by b.thoiGianNhan desc, b.nhanVien.hoTen, b.idBangLuong
                            """, entity.BangLuong.class)
                    .setParameter("start", start).setParameter("end", endInclusive).list();
        }
    }

    /** Removes only unlinked payroll demo rows from the legacy seed date. */
    public int xoaLuongMauCu() {
        LocalDate legacySeedDate = LocalDate.of(2026, 10, 25);
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Transaction tx = s.beginTransaction();
            try {
                List<Long> ids = s.createQuery("""
                                select b.idBangLuong from BangLuong b
                                where b.thoiGianNhan = :seedDate and b.trangThai in ('Đã xác nhận', 'DA_XAC_NHAN')
                                """, Long.class)
                        .setParameter("seedDate", legacySeedDate).list();
                int deleted = 0;
                for (Long id : ids) {
                    Long cashbookLinks = s.createQuery("""
                                    select count(tc.idThuChi) from BangThuChi tc
                                    where tc.bangLuong.idBangLuong = :payrollId
                                    """, Long.class).setParameter("payrollId", id).getSingleResult();
                    if (cashbookLinks == 0) {
                        entity.BangLuong demo = s.find(entity.BangLuong.class, id);
                        if (demo != null) {
                            s.remove(demo);
                            deleted++;
                        }
                    }
                }
                tx.commit();
                return deleted;
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }

    /** Creates or updates one employee's payroll record for a selected month. */
    public boolean ghiNhanBangLuong(Long employeeId, YearMonth month, BigDecimal base, BigDecimal allowance,
                                    BigDecimal deduction, String status) {
        if (employeeId == null) throw new NghiepVuException("Vui lòng chọn nhân viên.");
        if (month == null || month.isAfter(YearMonth.now(HOTEL_ZONE)))
            throw new NghiepVuException("Tháng lương không hợp lệ hoặc đang ở tương lai.");
        if (base == null || base.signum() <= 0 || allowance == null || allowance.signum() < 0
                || deduction == null || deduction.signum() < 0 || base.add(allowance).compareTo(deduction) < 0)
            throw new NghiepVuException("Lương cơ bản phải lớn hơn 0; phụ cấp, khấu trừ hợp lệ và thực nhận không âm.");
        if (base.precision() > 14 || allowance.precision() > 14 || deduction.precision() > 14)
            throw new NghiepVuException("Số tiền vượt giới hạn lưu trữ.");
        if (!List.of(entity.BangLuong.CHO_CAP_NHAT, entity.BangLuong.DA_XAC_NHAN).contains(status))
            throw new NghiepVuException("Trạng thái bảng lương không hợp lệ.");

        LocalDate start = month.atDay(1);
        LocalDate end = month.atEndOfMonth();
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Transaction tx = s.beginTransaction();
            try {
                NhanVien employee = s.find(NhanVien.class, employeeId, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
                if (employee == null) throw new NghiepVuException("Không tìm thấy nhân viên.");
                String accountStatus = employee.getNguoiDung() == null ? null : employee.getNguoiDung().getTrangThai();
                String normalizedAccountStatus = accountStatus == null ? "" : accountStatus.trim();
                if (!"Hoạt động".equalsIgnoreCase(normalizedAccountStatus)
                        && !"HOAT_DONG".equalsIgnoreCase(normalizedAccountStatus)
                        && !"Đang hoạt động".equalsIgnoreCase(normalizedAccountStatus)
                        && !"DANG_HOAT_DONG".equalsIgnoreCase(normalizedAccountStatus))
                    throw new NghiepVuException("Không thể cấp lương cho nhân viên đang bị khóa hoặc chưa có tài khoản hoạt động.");
                LocalDateTime summaryStart = start.atStartOfDay();
                LocalDateTime summaryEnd = month.plusMonths(1).atDay(1).atStartOfDay();
                Long summaryCount = s.createQuery("""
                                select count(b.idThuChi) from BangThuChi b
                                where b.danhMucChi.tenDanhMuc = :category
                                  and b.loaiGiaoDich = 'CHI' and b.ghiChu = :note
                                  and b.thoiGian >= :start and b.thoiGian < :end
                                """, Long.class)
                        .setParameter("category", DANH_MUC_LUONG)
                        .setParameter("note", noiDungTongKetLuong(month))
                        .setParameter("start", summaryStart).setParameter("end", summaryEnd)
                        .getSingleResult();
                if (summaryCount != null && summaryCount > 0)
                    throw new NghiepVuException("Tháng lương đã được tổng kết và khóa, không thể sửa hoặc cấp thêm lương.");
                Long paidPayrollCount = s.createQuery("""
                                select count(b.idBangLuong) from BangLuong b
                                where b.nhanVien.idNhanVien = :employeeId and b.thoiGianNhan between :start and :end
                                  and b.trangThai in ('Đã xác nhận', 'DA_XAC_NHAN')
                                """, Long.class)
                        .setParameter("employeeId", employeeId).setParameter("start", start).setParameter("end", end)
                        .getSingleResult();
                if (paidPayrollCount != null && paidPayrollCount > 0)
                    throw new NghiepVuException("Bảng lương tháng này đã xác nhận và chi trả, không thể sửa.");
                entity.BangLuong payroll = s.createQuery("""
                                select b from BangLuong b
                                where b.nhanVien.idNhanVien = :employeeId and b.thoiGianNhan between :start and :end
                                order by b.idBangLuong desc
                                """, entity.BangLuong.class)
                        .setParameter("employeeId", employeeId).setParameter("start", start).setParameter("end", end)
                        .setLockMode(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
                        .setMaxResults(1).uniqueResult();
                boolean created = payroll == null;
                if (created) {
                    payroll = new entity.BangLuong();
                    payroll.setNhanVien(employee);
                }
                payroll.setThoiGianNhan(end);
                payroll.setLuongCoBan(base);
                payroll.setPhuCap(allowance);
                payroll.setKhauTru(deduction);
                payroll.setTrangThai(status);
                if (created) s.persist(payroll);
                tx.commit();
                return created;
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                if (e instanceof NghiepVuException business) throw business;
                throw new NghiepVuException("Không lưu được bảng lương.", e);
            }
        }
    }

    /** Creates or refreshes the monthly cashbook expense from payrolls marked as paid. */
    public boolean tongKetLuongThang(YearMonth month) {
        if (month == null || month.isAfter(YearMonth.now(HOTEL_ZONE)))
            throw new NghiepVuException("Tháng tổng kết lương không hợp lệ hoặc đang ở tương lai.");
        LocalDate start = month.atDay(1);
        LocalDate end = month.atEndOfMonth();
        String note = noiDungTongKetLuong(month);
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Transaction tx = s.beginTransaction();
            try {
                BigDecimal total = s.createQuery("""
                                select coalesce(sum(b.luongTong), 0) from BangLuong b
                                where b.thoiGianNhan between :start and :end
                                  and b.trangThai in ('Đã xác nhận', 'DA_XAC_NHAN')
                                """, BigDecimal.class)
                        .setParameter("start", start).setParameter("end", end).getSingleResult();
                if (total == null || total.signum() <= 0)
                    throw new NghiepVuException("Tháng này chưa có bảng lương đã xác nhận để tổng kết.");
                if (total.precision() > 14)
                    throw new NghiepVuException("Tổng lương tháng vượt giới hạn lưu trữ của sổ thu chi.");

                DanhMucChi category = s.createQuery(
                                "from DanhMucChi d where d.tenDanhMuc = :name", DanhMucChi.class)
                        .setParameter("name", DANH_MUC_LUONG)
                        .setLockMode(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
                        .uniqueResult();
                if (category == null) {
                    category = new DanhMucChi();
                    category.setTenDanhMuc(DANH_MUC_LUONG);
                    category.setLoaiChiPhi(DanhMucChi.NHAN_SU);
                    s.persist(category);
                    s.flush();
                }

                LocalDateTime startTime = start.atStartOfDay();
                LocalDateTime endTime = month.plusMonths(1).atDay(1).atStartOfDay();
                BangThuChi existing = s.createQuery("""
                                select b from BangThuChi b
                                where b.danhMucChi.idDanhMuc = :categoryId
                                  and b.loaiGiaoDich = 'CHI' and b.ghiChu = :note
                                  and b.thoiGian >= :start and b.thoiGian < :end
                                order by b.idThuChi
                                """, BangThuChi.class)
                        .setParameter("categoryId", category.getIdDanhMuc())
                        .setParameter("note", note).setParameter("start", startTime).setParameter("end", endTime)
                        .setLockMode(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
                        .setMaxResults(1).uniqueResult();
                if (existing != null)
                    throw new NghiepVuException("Bảng lương tháng này đã tổng kết và khóa, không thể sửa tổng kết.");

                BangThuChi summary = new BangThuChi();
                summary.setDanhMucChi(category);
                summary.setThoiGian(end.atTime(LocalTime.of(23, 59, 59)));
                summary.setSoTien(total.setScale(0, java.math.RoundingMode.HALF_UP));
                summary.setLoaiGiaoDich("CHI");
                summary.setGhiChu(note);
                s.persist(summary);
                tx.commit();
                return true;
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                if (e instanceof NghiepVuException business) throw business;
                throw new NghiepVuException("Không tổng kết được bảng lương vào sổ thu chi.", e);
            }
        }
    }

    public boolean daTongKetLuongThang(YearMonth month) {
        if (month == null) return false;
        LocalDateTime start = month.atDay(1).atStartOfDay();
        LocalDateTime end = month.plusMonths(1).atDay(1).atStartOfDay();
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Long count = s.createQuery("""
                            select count(b.idThuChi) from BangThuChi b
                            where b.danhMucChi.tenDanhMuc = :category
                              and b.loaiGiaoDich = 'CHI' and b.ghiChu = :note
                              and b.thoiGian >= :start and b.thoiGian < :end
                            """, Long.class)
                    .setParameter("category", DANH_MUC_LUONG)
                    .setParameter("note", noiDungTongKetLuong(month))
                    .setParameter("start", start).setParameter("end", end).getSingleResult();
            return count != null && count > 0;
        }
    }

    private String noiDungTongKetLuong(YearMonth month) {
        return "Lương tháng " + String.format(java.util.Locale.ROOT, "%02d/ năm %d", month.getMonthValue(), month.getYear());
    }

    /** Automatically posts a single revenue summary for every closed month with successful payments. */
    public int tuDongTongKetDoanhThuThangDaDong() {
        LocalDateTime firstPayment;
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            firstPayment = s.createQuery("""
                            select min(t.thoiGianThanhToan) from ThanhToan t
                            where t.trangThai in ('Thành công', 'THANH_CONG')
                            """, LocalDateTime.class).getSingleResult();
        }
        if (firstPayment == null) return 0;
        YearMonth month = YearMonth.from(firstPayment);
        YearMonth lastClosed = YearMonth.now(HOTEL_ZONE).minusMonths(1);
        int created = 0;
        while (!month.isAfter(lastClosed)) {
            if (tongKetDoanhThuThang(month)) created++;
            month = month.plusMonths(1);
        }
        return created;
    }

    /** Writes one month-end revenue summary to the cashbook, idempotently. */
    private boolean tongKetDoanhThuThang(YearMonth month) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Transaction tx = s.beginTransaction();
            try {
                DanhMucChi category = s.createQuery(
                                "from DanhMucChi d where d.tenDanhMuc = :name", DanhMucChi.class)
                        .setParameter("name", DANH_MUC_DOANH_THU)
                        .setLockMode(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
                        .uniqueResult();
                if (category == null) {
                    category = new DanhMucChi();
                    category.setTenDanhMuc(DANH_MUC_DOANH_THU);
                    category.setLoaiChiPhi(DanhMucChi.KHAC);
                    s.persist(category);
                    s.flush();
                }

                LocalDateTime start = month.atDay(1).atStartOfDay();
                LocalDateTime end = month.plusMonths(1).atDay(1).atStartOfDay();
                BangThuChi existing = s.createQuery("""
                                select b from BangThuChi b
                                where b.loaiGiaoDich = 'THU'
                                  and b.danhMucChi.idDanhMuc = :categoryId
                                  and b.thoiGian >= :start and b.thoiGian < :end
                                """, BangThuChi.class)
                        .setParameter("categoryId", category.getIdDanhMuc())
                        .setParameter("start", start).setParameter("end", end)
                        .setLockMode(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
                        .setMaxResults(1).uniqueResult();

                BigDecimal revenue = s.createQuery("""
                                select coalesce(sum(t.tienThanhToan), 0) from ThanhToan t
                                where t.trangThai in ('Thành công', 'THANH_CONG')
                                  and t.datPhong is not null
                                  and t.thoiGianThanhToan >= :start and t.thoiGianThanhToan < :end
                                """, BigDecimal.class)
                        .setParameter("start", start).setParameter("end", end).getSingleResult();
                if (revenue == null || revenue.signum() <= 0) {
                    if (existing != null) existing.setSoTien(BigDecimal.ZERO);
                    tx.commit();
                    return false;
                }

                BangThuChi summary = existing == null ? new BangThuChi() : existing;
                summary.setDanhMucChi(category);
                summary.setThoiGian(LocalDate.of(month.getYear(), month.getMonthValue(), month.lengthOfMonth())
                        .atTime(LocalTime.of(23, 59, 59)));
                summary.setSoTien(revenue.setScale(0, java.math.RoundingMode.HALF_UP));
                summary.setLoaiGiaoDich("THU");
                summary.setGhiChu("Doanh thu tháng " + String.format(java.util.Locale.ROOT, "%02d/ năm %d", month.getMonthValue(), month.getYear()));
                if (existing == null) s.persist(summary);
                tx.commit();
                return existing == null;
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }

    public boolean ghiNhanChiPhi(Long categoryId, YearMonth month, BigDecimal amount) {
        if (categoryId == null) throw new NghiepVuException("Vui lòng chọn danh mục thu chi.");
        if (month == null || month.isAfter(YearMonth.now(HOTEL_ZONE)))
            throw new NghiepVuException("Tháng chi phí không hợp lệ hoặc đang ở tương lai.");
        if (amount == null || amount.signum() <= 0 || amount.scale() > 0)
            throw new NghiepVuException("Số tiền phải là số nguyên dương.");

        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Transaction tx = s.beginTransaction();
            try {
                DanhMucChi category = s.find(DanhMucChi.class, categoryId,
                        jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
                if (category == null) throw new NghiepVuException("Danh mục không tồn tại.");
                if (DANH_MUC_DOANH_THU.equals(category.getTenDanhMuc())
                        || DANH_MUC_LUONG.equals(category.getTenDanhMuc()))
                    throw new NghiepVuException("Doanh thu lấy tự động từ thanh toán; lương lấy từ bảng lương.");

                LocalDateTime start = month.atDay(1).atStartOfDay();
                LocalDateTime end = month.plusMonths(1).atDay(1).atStartOfDay();
                boolean monthlyUtility = "Tiền điện".equals(category.getTenDanhMuc())
                        || "Tiền nước".equals(category.getTenDanhMuc());
                if (monthlyUtility) {
                    BangThuChi existing = s.createQuery("""
                                    select b from BangThuChi b
                                    where b.danhMucChi.idDanhMuc = :categoryId
                                      and b.loaiGiaoDich = 'CHI' and b.thoiGian >= :start and b.thoiGian < :end
                                    order by b.idThuChi desc
                                    """, BangThuChi.class)
                            .setParameter("categoryId", categoryId).setParameter("start", start).setParameter("end", end)
                            .setLockMode(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
                            .setMaxResults(1).uniqueResult();
                    if (existing != null) {
                        existing.setSoTien(amount);
                        existing.setThoiGian(month.atEndOfMonth().atTime(LocalTime.of(23, 59, 59)));
                        tx.commit();
                        return true;
                    }
                }
                BangThuChi record = new BangThuChi();
                record.setDanhMucChi(category);
                record.setThoiGian(month.atEndOfMonth().atTime(LocalTime.of(23, 59, 59)));
                record.setSoTien(amount);
                record.setLoaiGiaoDich("CHI");
                s.persist(record);
                tx.commit();
                return false;
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }

    public void taoGiaoDichThuChi(Long categoryId, String type, LocalDateTime time, BigDecimal amount, String note) {
        if (categoryId == null) throw new NghiepVuException("Vui lòng chọn danh mục.");
        if (!"THU".equals(type) && !"CHI".equals(type)) throw new NghiepVuException("Loại thu chi không hợp lệ.");
        if (time == null || time.isAfter(LocalDateTime.now(HOTEL_ZONE))) throw new NghiepVuException("Thời gian giao dịch không hợp lệ hoặc đang ở tương lai.");
        if (note == null || note.isBlank() || note.trim().length() > 255)
            throw new NghiepVuException("Vui lòng nhập nội dung giao dịch (tối đa 255 ký tự).");
        if (amount == null || amount.compareTo(BigDecimal.valueOf(1000)) < 0 || amount.scale() > 0
                || amount.remainder(BigDecimal.valueOf(1000)).signum() != 0)
            throw new NghiepVuException("Số tiền phải từ 1.000 đ và theo bội số 1.000 đ.");
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Transaction tx = s.beginTransaction();
            try {
                DanhMucChi category = s.find(DanhMucChi.class, categoryId, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
                if (category == null) throw new NghiepVuException("Danh mục không tồn tại.");
                if (DANH_MUC_DOANH_THU.equals(category.getTenDanhMuc())
                        || DANH_MUC_LUONG.equals(category.getTenDanhMuc()))
                    throw new NghiepVuException("Danh mục doanh thu tự động và lương không được nhập thủ công.");
                BangThuChi record = new BangThuChi();
                record.setDanhMucChi(category);
                record.setThoiGian(time);
                record.setSoTien(amount);
                record.setLoaiGiaoDich(type);
                record.setGhiChu(note.trim());
                s.persist(record);
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                if (e instanceof NghiepVuException business) throw business;
                throw new NghiepVuException("Không tạo được giao dịch thu chi.", e);
            }
        }
    }

    public void taoDanhMuc(String name, String categoryType) {
        if (name == null || name.isBlank() || name.trim().length() > 100)
            throw new NghiepVuException("Tên danh mục bắt buộc nhập và tối đa 100 ký tự.");
        if (!List.of("Nhân sự", "Vật tư", "Khác", "Vận hành").contains(categoryType))
            throw new NghiepVuException("Loại danh mục không hợp lệ.");
        String normalizedName = name.trim();
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Transaction tx = s.beginTransaction();
            try {
                Long duplicate = s.createQuery("select count(d.idDanhMuc) from DanhMucChi d where lower(d.tenDanhMuc)=:name", Long.class)
                        .setParameter("name", normalizedName.toLowerCase(java.util.Locale.ROOT)).getSingleResult();
                if (duplicate != null && duplicate > 0) {
                    boolean systemCategory = DANH_MUC_DOANH_THU.equalsIgnoreCase(normalizedName)
                            || DANH_MUC_LUONG.equalsIgnoreCase(normalizedName);
                    throw new NghiepVuException(systemCategory
                            ? "Danh mục hệ thống đã có sẵn; vui lòng chọn trong danh sách, không tạo lại."
                            : "Tên danh mục đã tồn tại.");
                }
                DanhMucChi category = new DanhMucChi();
                category.setTenDanhMuc(normalizedName);
                category.setLoaiChiPhi(categoryType);
                s.persist(category);
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                if (e instanceof NghiepVuException business) throw business;
                throw new NghiepVuException("Không tạo được danh mục. Kiểm tra tên danh mục bị trùng.", e);
            }
        }
    }

    private BigDecimal tongThanhToan(YearMonth month) {
        LocalDateTime start = month.atDay(1).atStartOfDay();
        LocalDateTime end = month.plusMonths(1).atDay(1).atStartOfDay();
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return s.createQuery("""
                            select coalesce(sum(t.tienThanhToan), 0) from ThanhToan t
                            where t.thoiGianThanhToan >= :start and t.thoiGianThanhToan < :end
                              and t.trangThai in ('Thành công', 'THANH_CONG')
                              and t.datPhong is not null
                            """, BigDecimal.class).setParameter("start", start).setParameter("end", end).getSingleResult();
        }
    }
}
