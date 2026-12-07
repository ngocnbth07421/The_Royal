package repository;

import entity.SuDungDichVu;
import entity.DatPhongChiTiet;
import entity.DatPhong;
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

    public List<DatPhong> getBookingOptions() {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.createQuery("""
                    SELECT DISTINCT dp FROM DatPhong dp
                      JOIN FETCH dp.khachHang
                    ORDER BY dp.id DESC
                    """, DatPhong.class).getResultList();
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
                    "SELECT s FROM SuDungDichVu s LEFT JOIN FETCH s.dichVu JOIN FETCH s.datPhong dp JOIN FETCH dp.khachHang ORDER BY s.thoi_gian_su_dung DESC, s.id_su_dung_dich_vu DESC",
                    SuDungDichVu.class
            ).getResultList();
        }
    }

    public List<SuDungDichVu> getRoomServiceHistory(Long idPhong) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.createQuery("""
                    SELECT DISTINCT s FROM SuDungDichVu s
                      JOIN FETCH s.dichVu
                      JOIN FETCH s.datPhong dp
                      JOIN FETCH dp.chiTiet ct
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
                      JOIN FETCH s.datPhong dp
                    WHERE dp.id = :bookingId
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
            DatPhong booking = session.find(DatPhong.class, sddv.getId_dat_phong());
            DichVu service = session.find(DichVu.class, sddv.getId_dich_vu());
            if (booking == null || service == null) throw new IllegalArgumentException("Đơn đặt phòng hoặc dịch vụ không tồn tại.");
            sddv.setDatPhong(booking);
            sddv.setDichVu(service);
            boolean cleaningRequest = laDichVuDonPhong(service)
                    && DatPhongChiTiet.KHACH_DANG_O.equals(booking.getTrangThai());
            if (laDichVuDonPhong(service) && !cleaningRequest)
                throw new IllegalArgumentException("Chỉ tạo yêu cầu dọn phòng khi khách đang lưu trú.");
            sddv.setTrang_thai(cleaningRequest ? "CHO_XU_LY" : "DA_HOAN_THANH");
            session.persist(sddv);
            TaiChinhDatPhong.dongBo(session, booking.getId());
            if (cleaningRequest) {
                DatPhongChiTiet detail = session.createQuery("""
                                select c from DatPhongChiTiet c join fetch c.phong
                                where c.datPhong.id=:booking and c.trangThai in ('Khách đang ở','KHACH_DANG_O','DANG_LUU_TRU')
                                order by c.id
                                """, DatPhongChiTiet.class).setParameter("booking", booking.getId())
                        .setMaxResults(1).uniqueResult();
                if (detail == null) throw new IllegalArgumentException("Không tìm thấy phòng đang lưu trú để tạo nhiệm vụ dọn phòng.");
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
            Long previousBookingId = managed.getDatPhong().getId();
            if (!previousBookingId.equals(sddv.getId_dat_phong())) {
                Long linkedTasks = session.createQuery("select count(t.idNhiemVu) from NhiemVuDonPhong t where t.suDungDichVu.id_su_dung_dich_vu=:usage", Long.class)
                        .setParameter("usage", sddv.getId_su_dung_dich_vu()).getSingleResult();
                if (linkedTasks > 0) throw new IllegalArgumentException("Không thể chuyển đơn của lượt dịch vụ đã gắn với nhiệm vụ dọn phòng.");
            }
            managed.setDatPhong(session.getReference(DatPhong.class, sddv.getId_dat_phong()));
            managed.setDichVu(session.getReference(DichVu.class, sddv.getId_dich_vu()));
            managed.setSo_luong(sddv.getSo_luong());
            managed.setThanh_tien(sddv.getThanh_tien());
            managed.setTien_giam_gia(sddv.getTien_giam_gia());
            managed.setThoi_gian_su_dung(sddv.getThoi_gian_su_dung());
            TaiChinhDatPhong.dongBo(session, previousBookingId);
            if (!previousBookingId.equals(sddv.getId_dat_phong()))
                TaiChinhDatPhong.dongBo(session, sddv.getId_dat_phong());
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
                Long bookingId = sddv.getDatPhong().getId();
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
