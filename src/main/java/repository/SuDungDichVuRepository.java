package repository;

import entity.SuDungDichVu;
import entity.DatPhongChiTiet;
import entity.DichVu;
import entity.NhiemVuDonPhong;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateConfig;

import java.util.List;

public class SuDungDichVuRepository {

    public List<DatPhongChiTiet> getBookingRoomOptions() {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.createQuery("""
                    SELECT DISTINCT ct FROM DatPhongChiTiet ct
                      JOIN FETCH ct.datPhong dp
                      JOIN FETCH dp.khachHang
                      JOIN FETCH dp.khachHang kh
                      JOIN FETCH ct.phong p
                    WHERE ct.trangThai IN ('Khách đang ở', 'KHACH_DANG_O', 'DANG_LUU_TRU')
                    ORDER BY dp.id DESC, p.maPhong
                    """, DatPhongChiTiet.class).getResultList();
        }
    }

    public DatPhongChiTiet getBookingRoom(Long id) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.createQuery("""
                    SELECT ct FROM DatPhongChiTiet ct
                      JOIN FETCH ct.datPhong dp
                      JOIN FETCH ct.phong
                    WHERE ct.id = :id
                    """, DatPhongChiTiet.class)
                    .setParameter("id", id).uniqueResult();
        }
    }

    public List<SuDungDichVu> getAll() {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.createQuery(
                    "SELECT s FROM SuDungDichVu s LEFT JOIN FETCH s.dichVu JOIN FETCH s.datPhongChiTiet ct JOIN FETCH ct.phong JOIN FETCH ct.datPhong ORDER BY s.thoi_gian_su_dung DESC, s.id_su_dung_dich_vu DESC",
                    SuDungDichVu.class
            ).getResultList();
        }
    }

    public List<SuDungDichVu> getRoomServiceHistory(Long idPhong) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.createQuery("""
                    SELECT s FROM SuDungDichVu s
                      JOIN FETCH s.dichVu
                      JOIN FETCH s.datPhongChiTiet ct
                      JOIN FETCH ct.datPhong dp
                    WHERE ct.phong.id = :roomId
                    ORDER BY s.thoi_gian_su_dung DESC
                    """, SuDungDichVu.class)
                    .setParameter("roomId", idPhong)
                    .getResultList();
        }
    }

    public List<SuDungDichVu> getBookingServiceHistory(Long idDatPhong) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.createQuery("""
                    SELECT s FROM SuDungDichVu s
                      JOIN FETCH s.dichVu
                      JOIN FETCH s.datPhongChiTiet ct
                      JOIN FETCH ct.phong
                    WHERE ct.datPhong.id = :bookingId
                    ORDER BY s.thoi_gian_su_dung DESC
                    """, SuDungDichVu.class)
                    .setParameter("bookingId", idDatPhong)
                    .getResultList();
        }
    }

    public SuDungDichVu getOne(Long id) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.find(SuDungDichVu.class, id);
        }
    }

    public void add(SuDungDichVu sddv) {
        Transaction transaction = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            transaction = session.beginTransaction();
            DatPhongChiTiet detail = session.find(DatPhongChiTiet.class, sddv.getId_dat_phong());
            DichVu service = session.find(DichVu.class, sddv.getId_dich_vu());
            if (detail == null || service == null) throw new IllegalArgumentException("Đơn đặt phòng hoặc dịch vụ không tồn tại.");
            sddv.setDatPhongChiTiet(detail);
            sddv.setDichVu(service);
            boolean cleaningRequest = laDichVuDonPhong(service)
                    && DatPhongChiTiet.KHACH_DANG_O.equals(detail.getTrangThai());
            if (laDichVuDonPhong(service) && !cleaningRequest)
                throw new IllegalArgumentException("Chỉ tạo yêu cầu dọn phòng khi khách đang lưu trú.");
            sddv.setTrang_thai(cleaningRequest ? "CHO_XU_LY" : "DA_HOAN_THANH");
            session.persist(sddv);
            TaiChinhDatPhong.dongBo(session, detail.getDatPhong().getId());
            if (cleaningRequest) {
                NhiemVuDonPhong task = new NhiemVuDonPhong();
                task.setDatPhongChiTiet(detail);
                task.setSuDungDichVu(sddv);
                task.setLoaiNhiemVu("YEU_CAU_DON_PHONG");
                task.setTrangThai("CHO_XU_LY");
                NhiemVuDonPhongRepository.phanCongBuongPhong(session, task);
                session.persist(task);
            }
            transaction.commit();
        } catch (RuntimeException e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw e;
        }
    }

    private boolean laDichVuDonPhong(DichVu service) {
        String code = service.getMa_dich_vu() == null ? "" : service.getMa_dich_vu().toUpperCase(java.util.Locale.ROOT);
        String name = service.getTen_dich_vu() == null ? "" : service.getTen_dich_vu().toLowerCase(java.util.Locale.ROOT);
        String category = service.getDanh_muc() == null ? "" : service.getDanh_muc().toLowerCase(java.util.Locale.ROOT);
        return code.contains("DON_PHONG") || name.contains("dọn phòng") || name.contains("don phong")
                || category.contains("buồng phòng") || category.contains("buong phong");
    }

    public void update(SuDungDichVu sddv) {
        Transaction transaction = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            transaction = session.beginTransaction();
            SuDungDichVu managed = session.find(SuDungDichVu.class, sddv.getId_su_dung_dich_vu());
            if (managed == null) throw new IllegalArgumentException("Không tìm thấy lượt sử dụng dịch vụ.");
            managed.setDatPhongChiTiet(session.getReference(DatPhongChiTiet.class, sddv.getId_dat_phong()));
            managed.setDichVu(session.getReference(DichVu.class, sddv.getId_dich_vu()));
            managed.setSo_luong(sddv.getSo_luong());
            managed.setThanh_tien(sddv.getThanh_tien());
            managed.setTien_giam_gia(sddv.getTien_giam_gia());
            managed.setThoi_gian_su_dung(sddv.getThoi_gian_su_dung());
            TaiChinhDatPhong.dongBo(session, managed.getDatPhongChiTiet().getDatPhong().getId());
            transaction.commit();
        } catch (RuntimeException e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw e;
        }
    }

    public void delete(Long id) {
        Transaction transaction = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            transaction = session.beginTransaction();
            SuDungDichVu sddv = session.find(SuDungDichVu.class, id);
            if (sddv != null) {
                Long bookingId = sddv.getDatPhongChiTiet().getDatPhong().getId();
                session.remove(sddv);
                session.flush();
                TaiChinhDatPhong.dongBo(session, bookingId);
            }
            transaction.commit();
        } catch (RuntimeException e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw e;
        }
    }
}
