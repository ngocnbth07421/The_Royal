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

/**
 * Repository quản lý hồ sơ nhân viên ({@link NhanVien}) cùng tài khoản đăng nhập ({@link NguoiDung})
 * và vai trò liên kết; hỗ trợ tra cứu, phân trang, tạo/cập nhật đồng bộ và khóa/mở khóa trạng thái.
 */
public class NhanVienRepository {
    private Session getSession() {
        return HibernateConfig.getFACTORY().openSession();
    }

    /** Lấy toàn bộ danh sách nhân viên kèm tài khoản và vai trò, sắp xếp mới nhất trước. */
    public List<NhanVien> getAll() {
        try (Session session = getSession()) {
            return session.createQuery(
                    "SELECT DISTINCT nv FROM NhanVien nv LEFT JOIN FETCH nv.nguoiDung nd LEFT JOIN FETCH nd.vaiTro ORDER BY nv.idNhanVien DESC",
                    NhanVien.class).list();
        }
    }

    /** Lấy toàn bộ nhân viên cho màn hình chấm công/tính lương; giao diện sẽ vô hiệu hóa nhân viên chưa có tài khoản hoạt động. */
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

    /** Lấy danh sách nhân viên theo trang (page bắt đầu từ 1). */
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

    /** Đếm tổng số nhân viên hiện có trong hệ thống. */
    public long count() {
        try (Session session = getSession()) {
            return session.createQuery("SELECT COUNT(nv.idNhanVien) FROM NhanVien nv", Long.class).uniqueResult();
        }
    }

    /** Lấy chi tiết một nhân viên theo mã định danh, nạp sẵn tài khoản và vai trò. */
    public NhanVien getOne(Long id) {
        try (Session session = getSession()) {
            return session.createQuery(
                            "SELECT nv FROM NhanVien nv LEFT JOIN FETCH nv.nguoiDung nd LEFT JOIN FETCH nd.vaiTro WHERE nv.idNhanVien = :id",
                            NhanVien.class)
                    .setParameter("id", id)
                    .uniqueResult();
        }
    }

    /** Tìm nhân viên theo mã nhân viên (dùng kiểm tra trùng mã hoặc tra cứu nhanh). */
    public NhanVien findByMaNhanVien(String maNhanVien) {
        try (Session session = getSession()) {
            return session.createQuery("FROM NhanVien WHERE maNhanVien = :maNhanVien", NhanVien.class)
                    .setParameter("maNhanVien", maNhanVien)
                    .uniqueResult();
        }
    }

    /** Tìm nhân viên theo số điện thoại. */
    public NhanVien findBySoDienThoai(String soDienThoai) {
        try (Session session = getSession()) {
            return session.createQuery("FROM NhanVien WHERE soDienThoai = :soDienThoai", NhanVien.class)
                    .setParameter("soDienThoai", soDienThoai)
                    .uniqueResult();
        }
    }

    /** Tải hồ sơ nhân viên trực tiếp từ email đăng nhập (nạp sẵn tài khoản và vai trò để dùng ngoài session). */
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

    /** Thêm nhân viên mới kèm tài khoản người dùng đã gắn sẵn trong đối tượng. */
    public void add(NhanVien nhanVien) {
        if (nhanVien == null || nhanVien.getNguoiDung() == null)
            throw new NghiepVuException("Không thể tạo nhân viên khi chưa có tài khoản người dùng.");
        saveEmployee(nhanVien, nhanVien.getNguoiDung());
    }

    /** Thêm nhân viên mới và tạo đồng thời tài khoản {@link NguoiDung} trong cùng một transaction. */
    public void addWithAccount(NhanVien nhanVien, NguoiDung account) {
        saveEmployee(nhanVien, account);
    }

    /**
     * Lưu nhân viên và tài khoản liên kết trong một transaction duy nhất;
     * kiểm tra trùng email/số điện thoại trên cả bảng nhân viên và khách hàng trước khi persist.
     */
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
                // Kiểm tra trùng email trên cả tài khoản nhân viên lẫn khách hàng để tránh xung đột đăng nhập
                Long duplicateEmail = session.createQuery(
                                "select count(nd.idNguoiDung) from NguoiDung nd where lower(nd.email)=:email", Long.class)
                        .setParameter("email", email).getSingleResult();
                if (duplicateEmail > 0) throw new NghiepVuException("Email này đã được sử dụng.");
                Long duplicateCustomerEmail = session.createQuery(
                                "select count(k.id) from KhachHang k where lower(k.email)=:email", Long.class)
                        .setParameter("email", email).getSingleResult();
                if (duplicateCustomerEmail > 0) throw new NghiepVuException("Email này đã được sử dụng cho khách hàng.");
                // Nếu có số điện thoại thì kiểm tra trùng chéo giữa nhân viên và khách hàng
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

    /** Cập nhật thông tin hồ sơ nhân viên (không thay đổi email/trạng thái tài khoản). */
    public void update(NhanVien nhanVien) {
        updateEmployee(nhanVien, null, null, false);
    }

    /** Cập nhật đồng thời hồ sơ nhân viên, email và trạng thái tài khoản đăng nhập. */
    public void updateWithAccount(NhanVien nhanVien, String email, String status) {
        updateEmployee(nhanVien, email, status, true);
    }

    /** Cập nhật thực thể nhân viên đang được quản lý trong session và đồng bộ vai trò/email/trạng thái sang tài khoản. */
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
                // Cập nhật trực tiếp trên entity managed để Hibernate tự động đồng bộ toàn bộ trường thay đổi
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

    /**
     * Đảo trạng thái hoạt động/bị khóa của nhân viên và đồng bộ sang tài khoản người dùng;
     * khóa bi quan (PESSIMISTIC_WRITE) để tránh xung đột khi nhiều quản trị viên thao tác đồng thời.
     */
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
