package repository;

import controller.NghiepVuException;
import entity.NhanVien;
import entity.NguoiDung;
import entity.VaiTro;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.LockMode;
import org.hibernate.query.Query;
import util.HibernateConfig;

import java.util.List;

public class NhanVienRepository {
    private Session getSession() {
        return HibernateConfig.getFACTORY().openSession();
    }

    public List<NhanVien> getAll() {
        try (Session session = getSession()) {
            return session.createQuery(
                    "SELECT DISTINCT nv FROM NhanVien nv LEFT JOIN FETCH nv.nguoiDung nd LEFT JOIN FETCH nd.vaiTro ORDER BY nv.idNhanVien DESC",
                    NhanVien.class).list();
        }
    }

    /** All employees for payroll assignment; the UI disables employees without active accounts. */
    public List<NhanVien> getAllForPayroll() {
        try (Session session = getSession()) {
            return session.createQuery("""
                    SELECT DISTINCT nv FROM NhanVien nv
                    LEFT JOIN FETCH nv.nguoiDung nd
                    LEFT JOIN FETCH nd.vaiTro
                    ORDER BY nv.idNhanVien DESC
                    """, NhanVien.class).list();
        }
    }

    public List<NhanVien> getPage(int page, int pageSize) {
        try (Session session = getSession()) {
            Query<NhanVien> query = session.createQuery(
                    "SELECT DISTINCT nv FROM NhanVien nv LEFT JOIN FETCH nv.nguoiDung nd LEFT JOIN FETCH nd.vaiTro ORDER BY nv.idNhanVien DESC",
                    NhanVien.class);
            query.setFirstResult((page - 1) * pageSize);
            query.setMaxResults(pageSize);
            return query.list();
        }
    }

    public long count() {
        try (Session session = getSession()) {
            return session.createQuery("SELECT COUNT(nv.idNhanVien) FROM NhanVien nv", Long.class).uniqueResult();
        }
    }

    public NhanVien getOne(Long id) {
        try (Session session = getSession()) {
            return session.createQuery(
                            "SELECT nv FROM NhanVien nv LEFT JOIN FETCH nv.nguoiDung nd LEFT JOIN FETCH nd.vaiTro WHERE nv.idNhanVien = :id",
                            NhanVien.class)
                    .setParameter("id", id)
                    .uniqueResult();
        }
    }

    public NhanVien findByMaNhanVien(String maNhanVien) {
        try (Session session = getSession()) {
            return session.createQuery("FROM NhanVien WHERE maNhanVien = :maNhanVien", NhanVien.class)
                    .setParameter("maNhanVien", maNhanVien)
                    .uniqueResult();
        }
    }

    public NhanVien findBySoDienThoai(String soDienThoai) {
        try (Session session = getSession()) {
            return session.createQuery("FROM NhanVien WHERE soDienThoai = :soDienThoai", NhanVien.class)
                    .setParameter("soDienThoai", soDienThoai)
                    .uniqueResult();
        }
    }

    /** Load an employee profile directly from the linked login email (including detached-safe fields). */
    public NhanVien findByNguoiDungEmail(String email) {
        if (email == null || email.isBlank()) return null;
        try (Session session = getSession()) {
            return session.createQuery("""
                            SELECT nv FROM NhanVien nv
                            JOIN FETCH nv.nguoiDung nd
                            LEFT JOIN FETCH nd.vaiTro
                            WHERE LOWER(nd.email) = :email
                            """, NhanVien.class)
                    .setParameter("email", email.trim().toLowerCase(java.util.Locale.ROOT))
                    .uniqueResult();
        }
    }

    public void add(NhanVien nhanVien) {
        if (nhanVien == null || nhanVien.getNguoiDung() == null)
            throw new NghiepVuException("Không thể tạo nhân viên khi chưa có tài khoản người dùng.");
        saveEmployee(nhanVien, nhanVien.getNguoiDung());
    }

    public void addWithAccount(NhanVien nhanVien, NguoiDung account) {
        saveEmployee(nhanVien, account);
    }

    private void saveEmployee(NhanVien nhanVien, NguoiDung account) {
        Transaction tx = null;
        try (Session session = getSession()) {
            tx = session.beginTransaction();
            Long roleId = nhanVien.getIdVaiTro();
            if (roleId == null) throw new IllegalArgumentException("Nhân viên cần được gán vai trò.");
            var role = session.getReference(VaiTro.class, roleId);
            if (account != null) {
                String email = account.getEmail() == null ? "" : account.getEmail().trim().toLowerCase(java.util.Locale.ROOT);
                if (email.isBlank()) throw new NghiepVuException("Email tài khoản nhân viên không được để trống.");
                Long duplicateEmail = session.createQuery(
                                "select count(nd.idNguoiDung) from NguoiDung nd where lower(nd.email)=:email", Long.class)
                        .setParameter("email", email).getSingleResult();
                if (duplicateEmail > 0) throw new NghiepVuException("Email này đã được sử dụng.");
                Long duplicateCustomerEmail = session.createQuery(
                                "select count(k.id) from KhachHang k where lower(k.email)=:email", Long.class)
                        .setParameter("email", email).getSingleResult();
                if (duplicateCustomerEmail > 0) throw new NghiepVuException("Email này đã được sử dụng cho khách hàng.");
                String phone = nhanVien.getSoDienThoai() == null ? "" : nhanVien.getSoDienThoai().trim();
                if (!phone.isBlank()) {
                    Long duplicateStaffPhone = session.createQuery(
                                    "select count(nv.idNhanVien) from NhanVien nv where nv.soDienThoai=:phone", Long.class)
                            .setParameter("phone", phone).getSingleResult();
                    Long duplicateCustomerPhone = session.createQuery(
                                    "select count(k.id) from KhachHang k where k.soDienThoai=:phone", Long.class)
                            .setParameter("phone", phone).getSingleResult();
                    if (duplicateStaffPhone + duplicateCustomerPhone > 0)
                        throw new NghiepVuException("Số điện thoại này đã được sử dụng.");
                }
                account.setEmail(email);
                account.setVaiTro(role);
                session.persist(account);
                nhanVien.setNguoiDung(account);
            }
            nhanVien.setVaiTro(role);
            session.persist(nhanVien);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null) {
                try {
                    if (tx.isActive()) tx.rollback();
                } catch (RuntimeException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
            }
            throw e;
        }
    }

    public void update(NhanVien nhanVien) {
        updateEmployee(nhanVien, null, null, false);
    }

    public void updateWithAccount(NhanVien nhanVien, String email, String status) {
        updateEmployee(nhanVien, email, status, true);
    }

    private void updateEmployee(NhanVien nhanVien, String email, String status, boolean updateAccount) {
        try (Session session = getSession()) {
            Transaction tx = session.beginTransaction();
            try {
                NhanVien managed = session.createQuery(
                                "SELECT nv FROM NhanVien nv LEFT JOIN FETCH nv.nguoiDung WHERE nv.idNhanVien=:id",
                                NhanVien.class)
                        .setParameter("id", nhanVien.getIdNhanVien()).uniqueResult();
                if (managed == null) throw new NghiepVuException("Không tìm thấy nhân viên cần cập nhật.");

                Long roleId = nhanVien.getIdVaiTro();
                if (roleId == null) throw new NghiepVuException("Nhân viên cần được gán vai trò.");
                // Update the managed entity so all editable profile fields are flushed together.
                managed.setMaNhanVien(nhanVien.getMaNhanVien());
                managed.setHoTen(nhanVien.getHoTen());
                managed.setSoDienThoai(nhanVien.getSoDienThoai());
                managed.setNgayVaoLam(nhanVien.getNgayVaoLam());
                managed.setLuongCoBan(nhanVien.getLuongCoBan());
                managed.setPhuCap(nhanVien.getPhuCap());
                managed.setKhauTru(nhanVien.getKhauTru());
                managed.setVaiTro(session.getReference(VaiTro.class, roleId));
                if (updateAccount && managed.getNguoiDung() != null) {
                    NguoiDung account = managed.getNguoiDung();
                    if (email != null && !email.isBlank()) {
                        String normalizedEmail = email.trim().toLowerCase(java.util.Locale.ROOT);
                        if (normalizedEmail.length() > 150 || !normalizedEmail.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
                            throw new NghiepVuException("Email không hợp lệ hoặc vượt quá 150 ký tự.");
                        Long duplicateCount = session.createQuery(
                                        "SELECT COUNT(u.idNguoiDung) FROM NguoiDung u WHERE LOWER(u.email) = :email AND u.idNguoiDung <> :id",
                                        Long.class)
                                .setParameter("email", normalizedEmail)
                                .setParameter("id", account.getIdNguoiDung())
                                .getSingleResult();
                        if (duplicateCount > 0) throw new NghiepVuException("Email này đã được tài khoản khác sử dụng.");
                        account.setEmail(normalizedEmail);
                    }
                    account.setVaiTro(managed.getVaiTro());
                    if (status != null && !status.isBlank()) account.setTrangThai(status);
                }
                session.flush();
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    try { tx.rollback(); }
                    catch (RuntimeException rollbackError) { e.addSuppressed(rollbackError); }
                }
                if (e instanceof NghiepVuException) throw e;
                throw new NghiepVuException("Không thể lưu hồ sơ nhân viên. Vui lòng kiểm tra dữ liệu và thử lại.", e);
            }
        }
    }

    public String toggleStatus(Long id) {
        if (id == null) throw new NghiepVuException("Thiếu mã nhân viên.");
        Transaction tx = null;
        try (Session session = getSession()) {
            tx = session.beginTransaction();
            NhanVien employee = session.createQuery(
                            "SELECT nv FROM NhanVien nv LEFT JOIN FETCH nv.nguoiDung WHERE nv.idNhanVien = :id",
                            NhanVien.class)
                    .setParameter("id", id)
                    .setLockMode("nv", LockMode.PESSIMISTIC_WRITE)
                    .uniqueResult();
            if (employee == null) throw new NghiepVuException("Không tìm thấy nhân viên.");
            String current = employee.getTrangThai();
            boolean active = current != null && ("Hoạt động".equalsIgnoreCase(current.trim())
                    || "HOAT_DONG".equalsIgnoreCase(current.trim()));
            String next = active ? "Bị khóa" : "Hoạt động";
            employee.setTrangThai(next);
            if (employee.getNguoiDung() != null) employee.getNguoiDung().setTrangThai(next);
            tx.commit();
            return next;
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) {
                try { tx.rollback(); }
                catch (RuntimeException rollbackError) { e.addSuppressed(rollbackError); }
            }
            if (e instanceof NghiepVuException business) throw business;
            throw new NghiepVuException("Không thể đổi trạng thái nhân viên. Vui lòng thử lại.", e);
        }
    }

}
