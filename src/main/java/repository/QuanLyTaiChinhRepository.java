package repository;

import controller.NghiepVuException;
import entity.GiaoDichQuy;
import entity.TaiKhoanTaiChinh;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateConfig;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class QuanLyTaiChinhRepository {
    public List<TaiKhoanTaiChinh> layTaiKhoan() {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            List<TaiKhoanTaiChinh> accounts = s.createQuery("from TaiKhoanTaiChinh order by loaiTaiKhoan, id", TaiKhoanTaiChinh.class).list();
            for (TaiKhoanTaiChinh a : accounts) {
                BigDecimal activity = s.createQuery("select coalesce(sum(case when g.loaiGiaoDich='THU' then g.soTien else -g.soTien end),0) from GiaoDichQuy g where g.taiKhoan.id=:id", BigDecimal.class)
                        .setParameter("id", a.getId()).getSingleResult();
                BigDecimal paymentIncome = BigDecimal.ZERO;
                if ("TIEN_MAT".equals(a.getLoaiTaiKhoan())) {
                    paymentIncome = s.createQuery("select coalesce(sum(t.tienThanhToan),0) from ThanhToan t where t.phuongThucThanhToan in ('Tiền mặt','TIEN_MAT') and t.trangThai in ('Thành công','THANH_CONG')", BigDecimal.class).getSingleResult();
                }
                a.setSoDuHienTai(a.getSoDuDauKy().add(activity).add(paymentIncome));
            }
            return accounts;
        }
    }

    public List<GiaoDichQuy> layGiaoDich() {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return s.createQuery("select g from GiaoDichQuy g join fetch g.taiKhoan order by g.thoiGian desc, g.id desc", GiaoDichQuy.class)
                    .setMaxResults(200).list();
        }
    }

    public void taoTaiKhoan(TaiKhoanTaiChinh a) {
        if (a.getTenTaiKhoan() == null || a.getTenTaiKhoan().isBlank()) throw new NghiepVuException("Vui lòng nhập tên tài khoản.");
        if (!List.of("NGAN_HANG").contains(a.getLoaiTaiKhoan())) throw new NghiepVuException("Loại tài khoản không hợp lệ.");
        if (a.getSoDuDauKy() == null || a.getSoDuDauKy().signum() < 0) throw new NghiepVuException("Số dư đầu kỳ không hợp lệ.");
        if (a.getTenNganHang() == null || a.getTenNganHang().isBlank() || a.getSoTaiKhoan() == null || a.getSoTaiKhoan().isBlank())
            throw new NghiepVuException("Vui lòng nhập ngân hàng và số tài khoản.");
        a.setMaTaiKhoan("BANK-" + java.util.UUID.randomUUID().toString().substring(0,8).toUpperCase(java.util.Locale.ROOT));
        a.setTrangThai("HOAT_DONG");
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Transaction tx = s.beginTransaction(); s.persist(a); tx.commit();
        }
    }

    public void ghiNhan(Long accountId, String type, BigDecimal amount, String note) {
        if (accountId == null || amount == null || amount.signum() <= 0 || amount.scale() > 0)
            throw new NghiepVuException("Chọn tài khoản và nhập số tiền nguyên dương.");
        if (!"THU".equals(type) && !"CHI".equals(type)) throw new NghiepVuException("Loại thu chi không hợp lệ.");
        if (note == null || note.isBlank() || note.trim().length() > 255) throw new NghiepVuException("Nhập nội dung thu chi (tối đa 255 ký tự).");
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Transaction tx = s.beginTransaction();
            TaiKhoanTaiChinh account = s.find(TaiKhoanTaiChinh.class, accountId, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
            if (account == null || !"HOAT_DONG".equals(account.getTrangThai())) throw new NghiepVuException("Tài khoản không tồn tại hoặc đã khóa.");
            if ("CHI".equals(type)) {
                BigDecimal movements = s.createQuery("select coalesce(sum(case when g.loaiGiaoDich='THU' then g.soTien else -g.soTien end),0) from GiaoDichQuy g where g.taiKhoan.id=:id", BigDecimal.class)
                        .setParameter("id", accountId).getSingleResult();
                BigDecimal automaticCash = BigDecimal.ZERO;
                if ("TIEN_MAT".equals(account.getLoaiTaiKhoan())) {
                    automaticCash = s.createQuery("select coalesce(sum(t.tienThanhToan),0) from ThanhToan t where t.phuongThucThanhToan in ('Tiền mặt','TIEN_MAT') and t.trangThai in ('Thành công','THANH_CONG')", BigDecimal.class).getSingleResult();
                }
                BigDecimal current = account.getSoDuDauKy().add(movements).add(automaticCash);
                if (amount.compareTo(current) > 0) throw new NghiepVuException("Số tiền chi vượt quá số dư hiện có của tài khoản.");
            }
            GiaoDichQuy g = new GiaoDichQuy(); g.setTaiKhoan(account); g.setLoaiGiaoDich(type); g.setSoTien(amount); g.setGhiChu(note.trim()); g.setThoiGian(LocalDateTime.now());
            s.persist(g); tx.commit();
        }
    }

    public void doiTrangThai(Long id, String status) {
        if (id == null || !("HOAT_DONG".equals(status) || "BI_KHOA".equals(status))) throw new NghiepVuException("Trạng thái tài khoản không hợp lệ.");
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Transaction tx = s.beginTransaction();
            TaiKhoanTaiChinh a = s.find(TaiKhoanTaiChinh.class, id, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
            if (a == null || "TIEN_MAT".equals(a.getLoaiTaiKhoan())) throw new NghiepVuException("Không thể khóa quỹ tiền mặt mặc định.");
            a.setTrangThai(status); tx.commit();
        }
    }
}
