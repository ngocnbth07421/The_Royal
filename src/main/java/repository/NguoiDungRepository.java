package repository;

import entity.NguoiDung;
import entity.VaiTro;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateConfig;

import java.util.List;

public class NguoiDungRepository {
    private Session getSession() {
        return HibernateConfig.getFACTORY().openSession();
    }

    public List<NguoiDung> getAll() {
        try (Session session = getSession()) {
            return session.createQuery("FROM NguoiDung ORDER BY idNguoiDung DESC", NguoiDung.class).list();
        }
    }

    public NguoiDung getOne(Long id) {
        try (Session session = getSession()) {
            return session.find(NguoiDung.class, id);
        }
    }

    public NguoiDung findByEmail(String email) {
        try (Session session = getSession()) {
            return session.createQuery("FROM NguoiDung nd WHERE nd.email = :email", NguoiDung.class)
                    .setParameter("email", email)
                    .uniqueResult();
        }
    }

    public NguoiDung findByNhanVien(Long idNhanVien) {
        try (Session session = getSession()) {
            return session.createQuery("FROM NguoiDung nd WHERE nd.nhanVien.idNhanVien = :id", NguoiDung.class)
                    .setParameter("id", idNhanVien)
                    .uniqueResult();
        }
    }

    public void add(NguoiDung nd) {
        try (Session session = getSession()) {
            session.getTransaction().begin();
            session.save(nd);
            session.getTransaction().commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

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

    /** Update account email and its linked customer profile atomically. */
    public void updateEmail(Long userId, String oldEmail, String newEmail) {
        Transaction tx = null;
        try (Session session = getSession()) {
            tx = session.beginTransaction();
            NguoiDung managed = session.find(NguoiDung.class, userId,
                    jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
            if (managed == null) throw new IllegalArgumentException("Không tìm thấy tài khoản cần cập nhật email.");
            managed.setEmail(newEmail);
            session.createNativeQuery("UPDATE dbo.khach_hang SET email = :email WHERE id_nguoi_dung = :userId")
                    .setParameter("email", newEmail)
                    .setParameter("userId", userId)
                    .executeUpdate();
            // Đồng bộ các hồ sơ khách hàng cũ chưa được gắn id_nguoi_dung.
            session.createNativeQuery("UPDATE dbo.khach_hang SET email = :email WHERE id_nguoi_dung IS NULL AND LOWER(email) = LOWER(:oldEmail)")
                    .setParameter("email", newEmail)
                    .setParameter("oldEmail", oldEmail)
                    .executeUpdate();
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }

    /** Persist only the password field and report a failure to the caller. */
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
