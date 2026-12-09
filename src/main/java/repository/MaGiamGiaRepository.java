package repository;

import controller.NghiepVuException;
import entity.MaGiamGia;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateConfig;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.time.LocalDateTime;
import java.time.ZoneId;

public class MaGiamGiaRepository {
    private Session getSession() {
        return HibernateConfig.getFACTORY().openSession();
    }

    public List<MaGiamGia> findAll() {
        return search(null, null);
    }

    public List<MaGiamGia> findCurrentlyUsable() {
        ngungMaHetHanVaHetLuot();
        // Coupon datetimes are hotel-local (Vietnam), not the JVM/SQL Server host timezone.
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        try (Session session = getSession()) {
            // Read the date/status candidates first, then apply the mode flags with
            // null-safe Java checks. Older databases may contain NULL in columns
            // added after the original coupon rows were created.
            return session.createQuery("""
                    SELECT m FROM MaGiamGia m LEFT JOIN FETCH m.hangThanhVien
                    WHERE m.soLuotConDung > 0
                      AND m.batDauLuc <= :now AND m.ketThucLuc > :now
                    ORDER BY m.id DESC
                    """, MaGiamGia.class)
                    .setParameter("now", now)
                    .getResultList()
                    .stream()
                    .filter(m -> MaGiamGia.HOAT_DONG.equals(m.getTrangThai()) || "HOAT_DONG".equals(m.getTrangThai()))
                    .filter(m -> Boolean.TRUE.equals(m.getChiDanhChoKhachDuocCap()))
                    .filter(m -> m.getHangThanhVien() == null)
                    .filter(m -> !Boolean.TRUE.equals(m.getYeuCauTaiKhoanMoi()))
                    .filter(m -> !Boolean.TRUE.equals(m.getChiDanhChoKhachChuaCoHang()))
                    .toList();
        }
    }

    public List<MaGiamGia> findCurrentlyUsableServiceCoupons() {
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        try (Session session = getSession()) {
            return session.createQuery("""
                            SELECT m FROM MaGiamGia m LEFT JOIN FETCH m.hangThanhVien
                            ORDER BY m.id DESC
                            """, MaGiamGia.class)
                    .getResultList()
                    .stream()
                    .filter(m -> laPhamViDichVu(m.getPhamViApDung()))
                    .filter(m -> laMaDangHoatDong(m.getTrangThai()))
                    .filter(m -> m.getSoLuotConDung() != null && m.getSoLuotConDung() > 0)
                    .filter(m -> m.getBatDauLuc() != null && !m.getBatDauLuc().isAfter(now))
                    .filter(m -> m.getKetThucLuc() != null && m.getKetThucLuc().isAfter(now))
                    .toList();
        }
    }

    private boolean laPhamViDichVu(String phamVi) {
        if (phamVi == null) return false;
        String normalized = phamVi.trim().toUpperCase(Locale.ROOT);
        return "TIEN_DICH_VU".equals(normalized)
                || "TIỀN DỊCH VỤ".equals(normalized)
                || "TIEN DICH VU".equals(normalized);
    }

    private boolean laMaDangHoatDong(String trangThai) {
        if (trangThai == null) return false;
        String normalized = trangThai.trim().toUpperCase(Locale.ROOT);
        return "HOẠT ĐỘNG".equals(normalized) || "HOAT_DONG".equals(normalized);
    }

    public List<MaGiamGia> search(String tuKhoa, String trangThai) {
        return search(tuKhoa, trangThai, null, null, null);
    }

    public List<MaGiamGia> search(String tuKhoa, String trangThai, Long idHangThanhVien,
                                  LocalDateTime tuLuc, LocalDateTime denLuc) {
        return searchByTierFilter(tuKhoa, trangThai, idHangThanhVien == null ? null : idHangThanhVien.toString(), tuLuc, denLuc);
    }

    public List<MaGiamGia> searchByTierFilter(String tuKhoa, String trangThai, String hangFilter,
                                               LocalDateTime tuLuc, LocalDateTime denLuc) {
        ngungMaHetHanVaHetLuot();
        try (Session session = getSession()) {
            StringBuilder hql = new StringBuilder("SELECT m FROM MaGiamGia m LEFT JOIN FETCH m.hangThanhVien WHERE 1 = 1");
            if (tuKhoa != null && !tuKhoa.isBlank()) {
                hql.append(" AND LOWER(m.maGiamGia) LIKE :kw");
            }
            if (trangThai != null && !trangThai.isBlank()) {
                if ("Hoạt động".equals(trangThai) || "HOAT_DONG".equals(trangThai)) {
                    hql.append(" AND m.trangThai IN ('Hoạt động', 'HOAT_DONG')");
                } else {
                    hql.append(" AND m.trangThai IN ('Ngưng', 'NGUNG')");
                }
            }
            boolean filterUnranked = "NULL".equals(hangFilter);
            Long idHangThanhVien = null;
            if (hangFilter != null && !hangFilter.isBlank()) {
                if (filterUnranked) hql.append(" AND m.chiDanhChoKhachChuaCoHang = true");
                else {
                    idHangThanhVien = Long.valueOf(hangFilter);
                    hql.append(" AND m.hangThanhVien.idHangThanhVien = :idHang");
                }
            }
            if (tuLuc != null) hql.append(" AND m.batDauLuc >= :tuLuc");
            if (denLuc != null) hql.append(" AND m.ketThucLuc <= :denLuc");
            hql.append(" ORDER BY m.id DESC");
            var q = session.createQuery(hql.toString(), MaGiamGia.class);
            if (tuKhoa != null && !tuKhoa.isBlank()) {
                q.setParameter("kw", "%" + tuKhoa.trim().toLowerCase() + "%");
            }
            if (idHangThanhVien != null) q.setParameter("idHang", idHangThanhVien);
            if (tuLuc != null) q.setParameter("tuLuc", tuLuc);
            if (denLuc != null) q.setParameter("denLuc", denLuc);
            return q.list();
        }
    }

    public MaGiamGia findById(Long id) {
        try (Session session = getSession()) {
            return session.createQuery("SELECT m FROM MaGiamGia m LEFT JOIN FETCH m.hangThanhVien WHERE m.id = :id", MaGiamGia.class)
                    .setParameter("id", id).uniqueResult();
        }
    }

    public MaGiamGia findByMaCode(String maCode) {
        try (Session session = getSession()) {
            return session.createQuery(
                            "FROM MaGiamGia WHERE maGiamGia = :ma", MaGiamGia.class)
                    .setParameter("ma", maCode)
                    .uniqueResult();
        }
    }

    public void saveOrUpdate(MaGiamGia mgg) {
        if (mgg.getId() != null) throw new NghiepVuException("Mã giảm giá đã tạo chỉ được xem, không thể chỉnh sửa.");
        Transaction transaction = null;
        try (Session session = getSession()) {
            transaction = session.beginTransaction();
            if (mgg.getId() == null) {
                session.persist(mgg);
            } else {
                session.merge(mgg);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw new RuntimeException("Lỗi lưu mã giảm giá", e);
        }
    }

    public void doiTrangThai(Long id) {
        ngungMaHetHanVaHetLuot();
        Transaction transaction = null;
        try (Session session = getSession()) {
            transaction = session.beginTransaction();
            MaGiamGia mgg = session.find(MaGiamGia.class, id);
            if (mgg == null) throw new NghiepVuException("Không tìm thấy mã giảm giá.");
            boolean dangHoatDong = "Hoạt động".equals(mgg.getTrangThai()) || "HOAT_DONG".equals(mgg.getTrangThai());
            if (!dangHoatDong && !mgg.getCoTheKichHoat()) {
                throw new NghiepVuException("Mã chưa đến ngày bắt đầu, đã hết hạn hoặc hết lượt nên không thể kích hoạt.");
            }
            mgg.setTrangThai(dangHoatDong ? MaGiamGia.NGUNG : MaGiamGia.HOAT_DONG);
            session.merge(mgg);
            transaction.commit();
        } catch (NghiepVuException e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw e;
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw new RuntimeException("Lỗi đổi trạng thái mã giảm giá", e);
        }
    }

    public void delete(Long id) {
        throw new NghiepVuException("Mã giảm giá không thể xóa; hãy chuyển sang trạng thái Ngưng.");
    }

    public List<MaGiamGia> layDanhSach() { return findAll(); }
    public List<MaGiamGia> layDanhSach(String tuKhoa, String trangThai) { return search(tuKhoa, trangThai); }
    public List<MaGiamGia> layDanhSach(String tuKhoa, String trangThai, Long idHangThanhVien,
                                       LocalDateTime tuLuc, LocalDateTime denLuc) {
        return search(tuKhoa, trangThai, idHangThanhVien, tuLuc, denLuc);
    }
    public List<MaGiamGia> layDanhSachTheoHang(String tuKhoa, String trangThai, String hangFilter,
                                               LocalDateTime tuLuc, LocalDateTime denLuc) {
        return searchByTierFilter(tuKhoa, trangThai, hangFilter, tuLuc, denLuc);
    }
    public MaGiamGia timTheoId(Long id) { return findById(id); }

    public void luuMaGiamGia(MaGiamGia mgg) {
        if (mgg.getId() != null) throw new NghiepVuException("Mã giảm giá đã tạo chỉ được xem, không thể chỉnh sửa.");
        if (mgg.getMaGiamGia() == null || mgg.getMaGiamGia().trim().isEmpty()) {
            throw new NghiepVuException("Mã giảm giá không được để trống.");
        }
        int soDieuKien = (mgg.getHangThanhVien() != null ? 1 : 0)
                + (Boolean.TRUE.equals(mgg.getChiDanhChoKhachDuocCap()) ? 1 : 0)
                + (Boolean.TRUE.equals(mgg.getChiDanhChoKhachChuaCoHang()) ? 1 : 0)
                + (Boolean.TRUE.equals(mgg.getYeuCauTaiKhoanMoi()) ? 1 : 0);
        if (soDieuKien > 1)
            throw new NghiepVuException("Mã giảm giá chỉ được chọn một điều kiện sử dụng.");
        String code = mgg.getMaGiamGia().trim().toUpperCase();
        MaGiamGia trung = findByMaCode(code);
        if (trung != null && (mgg.getId() == null || !trung.getId().equals(mgg.getId()))) {
            throw new NghiepVuException("Mã giảm giá '" + code + "' đã tồn tại trên hệ thống.");
        }

        if (mgg.getGiaTri() == null || mgg.getGiaTri().compareTo(BigDecimal.ZERO) <= 0) {
            throw new NghiepVuException("Giá trị giảm phải lớn hơn 0.");
        }

        if ("PHAN_TRAM".equals(mgg.getLoaiGiamGia()) || "Phần trăm".equals(mgg.getLoaiGiamGia())) {
            if (mgg.getGiaTri().stripTrailingZeros().scale() > 0 || mgg.getGiaTri().compareTo(new BigDecimal("100")) > 0) {
                throw new NghiepVuException("Mức giảm theo phần trăm phải là số nguyên từ 1% đến 100%.");
            }
        } else if ("Số tiền".equals(mgg.getLoaiGiamGia()) || "SO_TIEN".equals(mgg.getLoaiGiamGia())) {
            if (mgg.getGiaTri().stripTrailingZeros().scale() > 0
                    || mgg.getGiaTri().remainder(new BigDecimal("1000")).compareTo(BigDecimal.ZERO) != 0)
                throw new NghiepVuException("Mức giảm bằng tiền phải chia hết cho 1.000 ₫.");
        } else throw new NghiepVuException("Loại giảm giá không hợp lệ.");

        if (mgg.getDonHangToiThieu() == null || mgg.getDonHangToiThieu().signum() < 0
                || mgg.getDonHangToiThieu().stripTrailingZeros().scale() > 0
                || mgg.getDonHangToiThieu().remainder(new BigDecimal("1000")).signum() != 0)
            throw new NghiepVuException("Tổng đơn tối thiểu phải là bội số của 1.000 ₫.");
        if ("PHAN_TRAM".equals(mgg.getLoaiGiamGia()) || "Phần trăm".equals(mgg.getLoaiGiamGia())) {
            if (mgg.getGiaTriToiDa() != null && (mgg.getGiaTriToiDa().signum() <= 0
                    || mgg.getGiaTriToiDa().stripTrailingZeros().scale() > 0
                    || mgg.getGiaTriToiDa().remainder(new BigDecimal("1000")).signum() != 0))
                throw new NghiepVuException("Mức giảm tối đa phải là bội số của 1.000 ₫.");
        } else if (mgg.getGiaTriToiDa() != null) {
            throw new NghiepVuException("Mức giảm tối đa chỉ áp dụng cho mã giảm theo phần trăm.");
        }
        if (!"TIEN_PHONG".equals(mgg.getPhamViApDung()) && !"TIEN_DICH_VU".equals(mgg.getPhamViApDung()))
            throw new NghiepVuException("Chọn phạm vi áp dụng tiền phòng hoặc tiền dịch vụ.");
        if (mgg.getSoLuong() == null || mgg.getSoLuong() <= 0)
            throw new NghiepVuException("Số lượng mã ban đầu phải lớn hơn 0.");
        mgg.setSoLuotConDung(mgg.getSoLuong());
        if (mgg.getBatDauLuc() == null || mgg.getKetThucLuc() == null
                || !mgg.getKetThucLuc().isAfter(mgg.getBatDauLuc())) {
            throw new NghiepVuException("Thời điểm kết thúc bắt buộc phải lớn hơn thời điểm bắt đầu.");
        }
        mgg.setMaGiamGia(code);
        saveOrUpdate(mgg);
    }

    public void xoaMaGiamGia(Long id) {
        delete(id);
    }

    private void ngungMaHetHanVaHetLuot() {
        try (Session session = getSession()) {
            Transaction tx = session.beginTransaction();
            session.createNativeQuery("UPDATE dbo.ma_giam_gia SET trang_thai=N'Ngưng' WHERE trang_thai IN (N'Hoạt động','HOAT_DONG') AND (so_luot_con_dung<=0 OR ket_thuc_luc<=CONVERT(datetime, CONVERT(date, GETDATE())))")
                    .executeUpdate();
            tx.commit();
        }
    }
}
