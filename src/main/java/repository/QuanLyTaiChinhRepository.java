package repository;

import controller.NghiepVuException;
import entity.BangThuChi;
import entity.DanhMucChi;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateConfig;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class QuanLyTaiChinhRepository {
    private static final String DANH_MUC_DOANH_THU = "Doanh thu khác";
    private static final String DANH_MUC_LUONG = "Lương nhân viên";

    public List<DanhMucChi> layDanhMuc() {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return s.createQuery("from DanhMucChi order by tenDanhMuc", DanhMucChi.class).list();
        }
    }

    public List<DanhMucChi> layDanhMucChiPhiNhapTay() {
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

    public List<BangThuChi> layGiaoDich() {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return s.createQuery("""
                            select b from BangThuChi b join fetch b.danhMucChi
                            where b.danhMucChi.tenDanhMuc <> :salary
                            order by b.thoiGian desc, b.idThuChi desc
                            """, BangThuChi.class)
                    .setParameter("salary", DANH_MUC_LUONG).setMaxResults(200).list();
        }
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
        }
        return result;
    }

    public BigDecimal layDoanhThuThang(YearMonth month) {
        return tongThanhToan(month);
    }

    public BigDecimal layChiPhiThuCongThang(YearMonth month) {
        LocalDateTime start = month.atDay(1).atStartOfDay();
        LocalDateTime end = month.plusMonths(1).atDay(1).atStartOfDay();
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return s.createQuery("""
                            select coalesce(sum(b.doanhThu), 0) from BangThuChi b
                            where b.loaiGiaoDich = 'CHI' and b.danhMucChi.tenDanhMuc <> :salary
                              and b.thoiGian >= :start and b.thoiGian < :end
                            """, BigDecimal.class).setParameter("salary", DANH_MUC_LUONG)
                    .setParameter("start", start).setParameter("end", end).getSingleResult();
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
        YearMonth lastClosed = YearMonth.now().minusMonths(1);
        int created = 0;
        while (!month.isAfter(lastClosed)) {
            if (tongKetDoanhThuThang(month)) created++;
            month = month.plusMonths(1);
        }
        return created;
    }

    /** Writes one month-end revenue summary to the cashbook, idempotently. */
    private boolean tongKetDoanhThuThang(YearMonth month) {
        String note = "Tổng kết doanh thu tháng " + String.format(java.util.Locale.ROOT, "%02d/%d", month.getMonthValue(), month.getYear());
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Transaction tx = s.beginTransaction();
            try {
                DanhMucChi category = s.createQuery(
                                "from DanhMucChi d where d.tenDanhMuc = :name", DanhMucChi.class)
                        .setParameter("name", DANH_MUC_DOANH_THU)
                        .setLockMode(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
                        .uniqueResult();
                if (category == null)
                    throw new NghiepVuException("Không tìm thấy danh mục 'Doanh thu khác' trong sổ thu chi.");

                BangThuChi existing = s.createQuery("""
                                select b from BangThuChi b
                                where b.loaiGiaoDich = 'THU' and b.ghiChu = :note
                                """, BangThuChi.class).setParameter("note", note)
                        .setLockMode(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
                        .setMaxResults(1).uniqueResult();

                LocalDateTime start = month.atDay(1).atStartOfDay();
                LocalDateTime end = month.plusMonths(1).atDay(1).atStartOfDay();
                BigDecimal revenue = s.createQuery("""
                                select coalesce(sum(t.tienThanhToan), 0) from ThanhToan t
                                where t.trangThai in ('Thành công', 'THANH_CONG')
                                  and t.datPhong is not null
                                  and t.thoiGianThanhToan >= :start and t.thoiGianThanhToan < :end
                                """, BigDecimal.class)
                        .setParameter("start", start).setParameter("end", end).getSingleResult();
                if (revenue == null || revenue.signum() <= 0) {
                    if (existing != null) existing.setDoanhThu(BigDecimal.ZERO);
                    tx.commit();
                    return false;
                }

                BangThuChi summary = existing == null ? new BangThuChi() : existing;
                summary.setDanhMucChi(category);
                summary.setThoiGian(LocalDate.of(month.getYear(), month.getMonthValue(), month.lengthOfMonth())
                        .atTime(LocalTime.of(23, 59, 59)));
                summary.setDoanhThu(revenue.setScale(0, java.math.RoundingMode.HALF_UP));
                summary.setLoaiGiaoDich("THU");
                summary.setGhiChu(note);
                if (existing == null) s.persist(summary);
                tx.commit();
                return existing == null;
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }

    public boolean ghiNhanChiPhi(Long categoryId, YearMonth month, BigDecimal amount, String note) {
        if (categoryId == null) throw new NghiepVuException("Vui lòng chọn danh mục thu chi.");
        if (month == null || month.isAfter(YearMonth.now()))
            throw new NghiepVuException("Tháng chi phí không hợp lệ hoặc đang ở tương lai.");
        if (amount == null || amount.signum() <= 0 || amount.scale() > 0)
            throw new NghiepVuException("Số tiền phải là số nguyên dương.");
        if (note == null || note.isBlank() || note.trim().length() > 255)
            throw new NghiepVuException("Nhập nội dung thu chi (tối đa 255 ký tự).");

        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Transaction tx = s.beginTransaction();
            try {
                DanhMucChi category = s.find(DanhMucChi.class, categoryId,
                        jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
                if (category == null) throw new NghiepVuException("Danh mục không tồn tại.");
                if (DANH_MUC_DOANH_THU.equals(category.getTenDanhMuc()) || DANH_MUC_LUONG.equals(category.getTenDanhMuc()))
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
                        existing.setDoanhThu(amount);
                        existing.setGhiChu(note.trim());
                        existing.setThoiGian(month.atEndOfMonth().atTime(LocalTime.of(23, 59, 59)));
                        tx.commit();
                        return true;
                    }
                }
                BangThuChi record = new BangThuChi();
                record.setDanhMucChi(category);
                record.setThoiGian(month.atEndOfMonth().atTime(LocalTime.of(23, 59, 59)));
                record.setDoanhThu(amount);
                record.setLoaiGiaoDich("CHI");
                record.setGhiChu(note.trim());
                s.persist(record);
                tx.commit();
                return false;
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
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
