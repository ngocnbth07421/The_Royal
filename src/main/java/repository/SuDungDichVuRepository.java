
package repository;

import entity.SuDungDichVu;
import entity.DatPhongChiTiet;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateConfig;

import java.util.List;

public class SuDungDichVuRepository {

    // Lấy danh sách có phân trang và tìm kiếm
    public List<SuDungDichVu> searchUsage(String keyword, int page, int pageSize) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {

            String pattern = "%" + (keyword == null ? "" : keyword.trim().toLowerCase()) + "%";

            return session.createQuery("""
                    SELECT s
                    FROM SuDungDichVu s
                    JOIN FETCH s.datPhongChiTiet ct
                    JOIN FETCH ct.datPhong dp
                    JOIN FETCH ct.phong p
                    JOIN FETCH dp.khachHang kh
                    JOIN FETCH s.dichVu dv
                    WHERE
                        :keyword = ''
                        OR LOWER(COALESCE(dp.maDatPhong, '')) LIKE :pattern
                        OR LOWER(COALESCE(p.maPhong, '')) LIKE :pattern
                        OR LOWER(COALESCE(kh.hoTen, '')) LIKE :pattern
                        OR LOWER(COALESCE(dv.ten_dich_vu, '')) LIKE :pattern
                    ORDER BY s.id_su_dung_dich_vu DESC
                    """, SuDungDichVu.class)
                    .setParameter("keyword", keyword == null ? "" : keyword.trim())
                    .setParameter("pattern", pattern)
                    .setFirstResult((page - 1) * pageSize)
                    .setMaxResults(pageSize)
                    .getResultList();
        }
    }

    // Đếm tổng số kết quả sau khi tìm kiếm
    public long countUsage(String keyword) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {

            String pattern = "%" + (keyword == null ? "" : keyword.trim().toLowerCase()) + "%";

            return session.createQuery("""
                    SELECT COUNT(s.id_su_dung_dich_vu)
                    FROM SuDungDichVu s
                    JOIN s.datPhongChiTiet ct
                    JOIN ct.datPhong dp
                    JOIN ct.phong p
                    JOIN dp.khachHang kh
                    JOIN s.dichVu dv
                    WHERE
                        :keyword = ''
                        OR LOWER(COALESCE(dp.maDatPhong, '')) LIKE :pattern
                        OR LOWER(COALESCE(p.maPhong, '')) LIKE :pattern
                        OR LOWER(COALESCE(kh.hoTen, '')) LIKE :pattern
                        OR LOWER(COALESCE(dv.ten_dich_vu, '')) LIKE :pattern
                    """, Long.class)
                    .setParameter("keyword", keyword == null ? "" : keyword.trim())
                    .setParameter("pattern", pattern)
                    .getSingleResult();
        }
    }

    public List<SuDungDichVu> getAll() {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.createQuery(
                    "SELECT s FROM SuDungDichVu s LEFT JOIN FETCH s.dichVu ORDER BY s.id_su_dung_dich_vu DESC",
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

    public SuDungDichVu getOne(Long id) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.find(SuDungDichVu.class, id);
        }
    }

    public void add(SuDungDichVu sddv) {
        Transaction transaction = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            transaction = session.beginTransaction();
            session.persist(sddv);
            transaction.commit();
        } catch (RuntimeException e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw e;
        }
    }

    public void update(SuDungDichVu sddv) {
        Transaction transaction = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            transaction = session.beginTransaction();
            session.merge(sddv);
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
                session.remove(sddv);
            }
            transaction.commit();
        } catch (RuntimeException e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw e;
        }
    }

    public List<Object[]> getBookingRoomOptions() {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {

            return session.createQuery("""
                    SELECT ct.id,
                           dp.maDatPhong,
                           p.maPhong,
                           kh.hoTen
                    FROM DatPhongChiTiet ct
                    JOIN ct.datPhong dp
                    JOIN ct.phong p
                    JOIN dp.khachHang kh
                    WHERE ct.trangThai = :trangThai
                    ORDER BY dp.maDatPhong DESC
                    """, Object[].class)
                    .setParameter("trangThai", DatPhongChiTiet.KHACH_DANG_O)
                    .getResultList();
        }
    }
}
