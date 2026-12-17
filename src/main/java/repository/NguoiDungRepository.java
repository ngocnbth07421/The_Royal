package repository;

import entity.NguoiDung;
import entity.VaiTro;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateConfig;

import java.util.List;

/**
 * Repository quản lý tài khoản đăng nhập ({@link NguoiDung}) và mật khẩu người dùng.
 */
public class NguoiDungRepository {
    /** Mở Hibernate Session mới từ SessionFactory dùng chung. */
    private Session getSession() {
        return HibernateConfig.getFACTORY().openSession();
    }

    /** Lấy toàn bộ danh sách tài khoản người dùng, mới nhất lên đầu. */
    public List<NguoiDung> getAll() {
        try (Session session = getSession()) {
            return session.createQuery("FROM NguoiDung ORDER BY idNguoiDung DESC", NguoiDung.class).list();
        }
    }

    /** Tìm tài khoản người dùng theo ID. */
    public NguoiDung getOne(Long id) {
        try (Session session = getSession()) {
            return session.find(NguoiDung.class, id);
        }
    }

    /** Tìm tài khoản theo email đăng nhập (dùng cho xác thực và quên mật khẩu). */
    public NguoiDung findByEmail(String email) {
        try (Session session = getSession()) {
            return session.createQuery("FROM NguoiDung nd WHERE nd.email = :email", NguoiDung.class)
                    .setParameter("email", email)
                    .uniqueResult();
        }
    }

    /** Tìm tài khoản liên kết với một nhân viên cụ thể. */
    public NguoiDung findByNhanVien(Long idNhanVien) {
        try (Session session = getSession()) {
            return session.createQuery("FROM NguoiDung nd WHERE nd.nhanVien.idNhanVien = :id", NguoiDung.class)
                    .setParameter("id", idNhanVien)
                    .uniqueResult();
        }
    }

    /** Thêm mới một tài khoản người dùng vào cơ sở dữ liệu. */
    public void add(NguoiDung nd) {
        try (Session session = getSession()) {
            session.getTransaction().begin();
            session.save(nd);
            session.getTransaction().commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Cập nhật thông tin tài khoản (email, mật khẩu, trạng thái và vai trò).
     * Dùng {@code getReference} cho vai trò để tránh truy vấn thừa.
     */
    public void update(NguoiDung nd) {
        Transaction tx = null;
        try (Session session = getSession()) {
            tx = session.beginTransaction();
            NguoiDung managed = session.find(NguoiDung.class, nd.getIdNguoiDung());
            if (managed == null) throw new IllegalArgumentException("Không tìm thấy tài khoản cần cập nhật.");
            managed.setEmail(nd.getEmail());
            managed.setMatKhau(nd.getMatKhau());
            managed.setTrangThai(nd.getTrangThai());
            Long roleId = nd.getIdVaiTro();
            if (roleId != null) managed.setVaiTro(session.getReference(VaiTro.class, roleId));
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }

    /** Chỉ cập nhật trường mật khẩu theo ID và ném lỗi nếu không tìm thấy bản ghi. */
    public void updatePassword(Long idNguoiDung, String matKhauMoi) {
        Transaction tx = null;
        try (Session session = getSession()) {
            tx = session.beginTransaction();
            int updated = session.createQuery(
                            "UPDATE NguoiDung SET matKhau = :matKhau WHERE idNguoiDung = :id")
                    .setParameter("matKhau", matKhauMoi)
                    .setParameter("id", idNguoiDung)
                    .executeUpdate();
            if (updated != 1) {
                throw new IllegalStateException("Không tìm thấy tài khoản để cập nhật mật khẩu.");
            }
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }

    /** Xóa tài khoản người dùng theo ID nếu tồn tại. */
    public void delete(Long id) {
        try (Session session = getSession()) {
            session.getTransaction().begin();
            NguoiDung nd = session.find(NguoiDung.class, id);
            if (nd != null) {
                session.delete(nd);
            }
            session.getTransaction().commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
