package repository;

import entity.ToaNha;
import org.hibernate.Session;
import util.HibernateConfig;

import java.util.List;

/**
 * Repository thao tác CRUD với thực thể {@link ToaNha} (các tòa nhà trong khách sạn).
 */
public class ToaNhaRepository {
    private Session getSession() {
        return HibernateConfig.getFACTORY().openSession();
    }

    /** Lấy toàn bộ danh sách tòa nhà, sắp xếp theo mã giảm dần. */
    public List<ToaNha> getAll() {
        try (Session session = getSession()) {
            return session.createQuery("FROM ToaNha ORDER BY idToaNha DESC", ToaNha.class).list();
        }
    }

    /** Tìm thông tin một tòa nhà theo mã định danh. */
    public ToaNha getOne(Long id) {
        try (Session session = getSession()) {
            return session.find(ToaNha.class, id);
        }
    }

    /** Thêm mới một tòa nhà. */
    public void add(ToaNha toaNha) {
        try (Session session = getSession()) {
            session.getTransaction().begin();
            session.save(toaNha);
            session.getTransaction().commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Cập nhật thông tin tòa nhà đã tồn tại. */
    public void update(ToaNha toaNha) {
        try (Session session = getSession()) {
            session.getTransaction().begin();
            session.merge(toaNha);
            session.getTransaction().commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Xóa tòa nhà theo mã định danh nếu tồn tại. */
    public void delete(Long id) {
        try (Session session = getSession()) {
            session.getTransaction().begin();
            ToaNha tn = session.find(ToaNha.class, id);
            if (tn != null) {
                session.delete(tn);
            }
            session.getTransaction().commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
