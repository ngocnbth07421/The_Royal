package repository;

import entity.TienNghi;
import entity.TienNghiPhong;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateConfig;

import java.util.Collections;
import java.util.List;

/**
 * Repository quản lý bảng trung gian {@link TienNghiPhong} liên kết giữa phòng và tiện nghi.
 */
public class TienNghiPhongRepository {
    private Session getSession() {
        return HibernateConfig.getFACTORY().openSession();
    }

    /** Lấy toàn bộ bản ghi liên kết tiện nghi - phòng, sắp xếp theo mã phòng và mã tiện nghi giảm dần. */
    public List<TienNghiPhong> getAll() {
        try (Session session = getSession()) {
            return session.createQuery("FROM TienNghiPhong ORDER BY idPhong DESC, idTienNghi DESC", TienNghiPhong.class).list();
        }
    }

    /** Lấy danh sách bản ghi liên kết tiện nghi theo mã phòng. */
    public List<TienNghiPhong> getByPhong(Long idPhong) {
        try (Session session = getSession()) {
            return session.createQuery("FROM TienNghiPhong WHERE idPhong = :idPhong", TienNghiPhong.class)
                    .setParameter("idPhong", idPhong)
                    .list();
        }
    }

    /** Lấy danh sách đối tượng {@link TienNghi} đang được gắn cho một phòng cụ thể. */
    public List<TienNghi> getTienNghiListByPhong(Long idPhong) {
        try (Session session = getSession()) {
            String hql = "SELECT tn FROM TienNghi tn WHERE tn.id IN " +
                    "(SELECT tnp.idTienNghi FROM TienNghiPhong tnp WHERE tnp.idPhong = :idPhong)";
            return session.createQuery(hql, TienNghi.class)
                    .setParameter("idPhong", idPhong)
                    .list();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    /** Thêm một liên kết tiện nghi cho phòng. */
    public void add(TienNghiPhong tnp) {
        try (Session session = getSession()) {
            session.getTransaction().begin();
            session.save(tnp);
            session.getTransaction().commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Xóa toàn bộ liên kết tiện nghi của một phòng trong một transaction (thường dùng trước khi gán lại). */
    public void deleteByPhong(Long idPhong) {
        Transaction tx = null;
        try (Session session = getSession()) {
            tx = session.beginTransaction();
            session.createQuery("DELETE FROM TienNghiPhong WHERE idPhong = :idPhong")
                    .setParameter("idPhong", idPhong).executeUpdate();
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }
}
