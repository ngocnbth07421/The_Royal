package repository;

import entity.VaiTro;
import org.hibernate.Session;
import util.HibernateConfig;

import java.util.List;

/**
 * Repository thao tác CRUD với thực thể {@link VaiTro} (vai trò phân quyền người dùng/nhân viên).
 */
public class VaiTroRepository {
    private Session getSession() {
        return HibernateConfig.getFACTORY().openSession();
    }

    /** Lấy toàn bộ danh sách vai trò, sắp xếp theo mã giảm dần. */
    public List<VaiTro> getAll() {
        try (Session session = getSession()) {
            return session.createQuery("FROM VaiTro ORDER BY idVaiTro DESC", VaiTro.class).list();
        }
    }

    /** Tìm một vai trò theo mã định danh. */
    public VaiTro getOne(Long id) {
        try (Session session = getSession()) {
            return session.find(VaiTro.class, id);
        }
    }

    /** Thêm mới một vai trò. */
    public void add(VaiTro vaiTro) {
        try (Session session = getSession()) {
            session.getTransaction().begin();
            session.save(vaiTro);
            session.getTransaction().commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Cập nhật thông tin vai trò đã tồn tại. */
    public void update(VaiTro vaiTro) {
        try (Session session = getSession()) {
            session.getTransaction().begin();
            session.merge(vaiTro);
            session.getTransaction().commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Xóa vai trò theo mã định danh nếu tồn tại. */
    public void delete(Long id) {
        try (Session session = getSession()) {
            session.getTransaction().begin();
            VaiTro vt = session.find(VaiTro.class, id);
            if (vt != null) {
                session.delete(vt);
            }
            session.getTransaction().commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
