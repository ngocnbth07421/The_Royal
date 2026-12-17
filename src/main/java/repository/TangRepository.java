package repository;

import entity.Tang;
import org.hibernate.Session;
import util.HibernateConfig;

import java.util.List;

/**
 * Repository thao tác CRUD với thực thể {@link Tang} (tầng trong các tòa nhà).
 */
public class TangRepository {
    private Session getSession() {
        return HibernateConfig.getFACTORY().openSession();
    }

    /** Lấy toàn bộ danh sách tầng kèm thông tin tòa nhà, sắp xếp theo số tầng tăng dần. */
    public List<Tang> getAll() {
        try (Session session = getSession()) {
            // Dùng JOIN FETCH để nạp sẵn tòa nhà, tránh lỗi LazyInitializationException ngoài session
            return session.createQuery("SELECT t FROM Tang t JOIN FETCH t.toaNha ORDER BY t.soTang ASC", Tang.class).list();
        }
    }

    /** Tìm một tầng theo mã định danh. */
    public Tang getOne(Long id) {
        try (Session session = getSession()) {
            return session.find(Tang.class, id);
        }
    }

    /** Thêm mới một bản ghi tầng vào cơ sở dữ liệu. */
    public void add(Tang tang) {
        try (Session session = getSession()) {
            session.getTransaction().begin();
            session.save(tang);
            session.getTransaction().commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Cập nhật thông tin tầng đã tồn tại. */
    public void update(Tang tang) {
        try (Session session = getSession()) {
            session.getTransaction().begin();
            session.merge(tang);
            session.getTransaction().commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Xóa tầng theo mã định danh nếu bản ghi tồn tại. */
    public void delete(Long id) {
        try (Session session = getSession()) {
            session.getTransaction().begin();
            Tang t = session.find(Tang.class, id);
            if (t != null) {
                session.delete(t);
            }
            session.getTransaction().commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
