package repository;

import entity.DatPhongChiTiet;
import entity.NhanVien;
import entity.NhiemVuDonPhong;
import entity.Phong;
import jakarta.persistence.LockModeType;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateConfig;

import java.util.List;
import java.util.HashMap;
import java.util.Map;

/**
 * Repository quản lý nhiệm vụ dọn phòng ({@link NhiemVuDonPhong}),
 * bao gồm phân công tự động nhân viên buồng phòng ít việc nhất và cập nhật trạng thái phòng/dịch vụ khi hoàn thành.
 */
public class NhiemVuDonPhongRepository {
    private Session getSession() {
        return HibernateConfig.getFACTORY().openSession();
    }

    /**
     * Tự động chọn và phân công nhân viên buồng phòng đang hoạt động có số lượng nhiệm vụ chưa hoàn thành ít nhất.
     * Chạy trong cùng session với thao tác tạo nhiệm vụ để đảm bảo tính nhất quán.
     */
    public static void phanCongBuongPhong(Session session, NhiemVuDonPhong task) {
        // Lấy danh sách nhân viên vai trò BUONG_PHONG không bị khóa/ngừng hoạt động
        List<NhanVien> employees = session.createQuery("""
                select distinct nv from NhanVien nv join fetch nv.nguoiDung nd join fetch nd.vaiTro role
                where upper(trim(role.maVaiTro)) = 'BUONG_PHONG'
                  and (nd.idNguoiDung is null or upper(trim(nd.trangThai)) not in :blockedStatuses)
                order by nv.idNhanVien
                """, NhanVien.class)
                .setParameter("blockedStatuses", List.of("BI_KHOA", "BỊ KHÓA", "NGUNG_HOAT_DONG", "NGỪNG HOẠT ĐỘNG"))
                .getResultList();
        if (employees.isEmpty()) return;

        // Đếm số nhiệm vụ đang mở (chờ xử lý / đang làm) của từng nhân viên để cân bằng tải
        List<Long> employeeIds = employees.stream().map(NhanVien::getIdNhanVien).toList();
        Map<Long, Long> workload = new HashMap<>();
        List<Object[]> counts = session.createQuery("""
                select task.nhanVien.idNhanVien, count(task.idNhiemVu)
                from NhiemVuDonPhong task
                where task.nhanVien.idNhanVien in :employeeIds
                  and task.trangThai in :activeTaskStatuses
                group by task.nhanVien.idNhanVien
                """, Object[].class)
                .setParameter("employeeIds", employeeIds)
                .setParameter("activeTaskStatuses", List.of("CHO_XU_LY", "DANG_LAM", "DANG_THUC_HIEN", "Chờ xử lý", "Đang làm"))
                .getResultList();
        for (Object[] row : counts)
            workload.put(((Number) row[0]).longValue(), ((Number) row[1]).longValue());

        NhanVien employee = employees.stream()
                .min(java.util.Comparator.comparingLong(nv -> workload.getOrDefault(nv.getIdNhanVien(), 0L)))
                .orElse(null);
        if (employee != null) task.setNhanVien(employee);
    }

    /** Lấy toàn bộ nhiệm vụ dọn phòng kèm thông tin phòng, tầng, tòa nhà, đơn đặt, nhân viên và dịch vụ liên quan. */
    public List<NhiemVuDonPhong> getAll() {
        try (Session session = getSession()) {
            return session.createQuery("""
                    select distinct nv from NhiemVuDonPhong nv
                    join fetch nv.datPhongChiTiet ct
                    left join fetch ct.lichSuPhong ls
                    left join fetch ls.phong room
                    left join fetch room.tang floor
                    left join fetch floor.toaNha
                    join fetch ct.datPhong
                    left join fetch nv.nhanVien
                    left join fetch nv.suDungDichVu sd
                    left join fetch sd.dichVu
                    order by nv.idNhiemVu asc
                    """, NhiemVuDonPhong.class).list();
        }
    }

    /** Lấy danh sách nhiệm vụ dọn phòng được giao cho một nhân viên cụ thể. */
    public List<NhiemVuDonPhong> getForEmployee(Long employeeId) {
        try (Session session = getSession()) {
            return session.createQuery("""
                    select distinct nv from NhiemVuDonPhong nv
                    join fetch nv.datPhongChiTiet ct left join fetch ct.lichSuPhong ls left join fetch ls.phong room
                    left join fetch room.tang floor left join fetch floor.toaNha
                    join fetch ct.datPhong
                    left join fetch nv.nhanVien
                    left join fetch nv.suDungDichVu sd left join fetch sd.dichVu
                    where nv.nhanVien.idNhanVien = :employeeId
                    order by nv.idNhiemVu asc
                    """, NhiemVuDonPhong.class).setParameter("employeeId", employeeId).list();
        }
    }

    /** Lấy danh sách nhiệm vụ dọn phòng của một phòng (chỉ tính phòng hiện tại có ketThucLuc IS NULL). */
    public List<NhiemVuDonPhong> getByPhong(Long idPhong) {
        try (Session session = getSession()) {
            return session.createQuery("""
                    select distinct nv from NhiemVuDonPhong nv
                    join fetch nv.datPhongChiTiet ct
                    join fetch ct.lichSuPhong ls
                    join fetch ls.phong
                    join fetch ct.datPhong
                    left join fetch nv.nhanVien
                    left join fetch nv.suDungDichVu sd
                    left join fetch sd.dichVu
                    where ls.phong.id = :idPhong and ls.ketThucLuc is null order by nv.idNhiemVu desc
                    """, NhiemVuDonPhong.class)
                    .setParameter("idPhong", idPhong).list();
        }
    }

    /** Lấy chi tiết một nhiệm vụ dọn phòng theo mã định danh. */
    public NhiemVuDonPhong getOne(Long id) {
        try (Session session = getSession()) {
            return session.createQuery("""
                    select distinct nv from NhiemVuDonPhong nv
                    join fetch nv.datPhongChiTiet ct
                    left join fetch ct.lichSuPhong ls
                    left join fetch ls.phong
                    join fetch ct.datPhong
                    left join fetch nv.nhanVien
                    left join fetch nv.suDungDichVu sd
                    left join fetch sd.dichVu
                    where nv.idNhiemVu = :id
                    """, NhiemVuDonPhong.class)
                    .setParameter("id", id).uniqueResult();
        }
    }

    /** Lấy danh sách chi tiết đặt phòng phục vụ chọn phòng khi tạo/sửa nhiệm vụ dọn phòng. */
    public List<DatPhongChiTiet> getBookingDetails() {
        try (Session session = getSession()) {
            return session.createQuery("""
                    select distinct ct from DatPhongChiTiet ct
                    left join fetch ct.lichSuPhong ls
                    left join fetch ls.phong
                    join fetch ct.datPhong dp
                    order by dp.thoiGianTraPhong desc, ct.id desc
                    """, DatPhongChiTiet.class).list();
        }
    }

    /** Lấy danh sách nhân viên kèm tài khoản và vai trò để phân công nhiệm vụ. */
    public List<NhanVien> getEmployees() {
        try (Session session = getSession()) {
            return session.createQuery("""
                    select distinct nv from NhanVien nv
                    left join fetch nv.nguoiDung nd
                    left join fetch nd.vaiTro
                    order by nv.hoTen
                    """, NhanVien.class).list();
        }
    }

    /** Lấy một chi tiết đặt phòng kèm thông tin phòng và đơn đặt theo mã. */
    public DatPhongChiTiet getBookingDetail(Long id) {
        try (Session session = getSession()) {
            return session.createQuery("""
                    select distinct ct from DatPhongChiTiet ct
                    left join fetch ct.lichSuPhong ls
                    left join fetch ls.phong
                    join fetch ct.datPhong
                    where ct.id = :id
                    """, DatPhongChiTiet.class)
                    .setParameter("id", id).uniqueResult();
        }
    }

    /** Thêm mới một nhiệm vụ dọn phòng. */
    public void add(NhiemVuDonPhong task) {
        try (Session session = getSession()) {
            session.beginTransaction();
            session.persist(task);
            session.getTransaction().commit();
        }
    }

    /**
     * Cập nhật thông tin nhiệm vụ dọn phòng với khóa bi quan;
     * đảm bảo nếu nhiệm vụ gắn với dịch vụ dọn phòng thì phòng chọn lại vẫn thuộc cùng đơn đặt phòng,
     * và tự động xử lý tác động hoàn thành khi chuyển sang trạng thái HOAN_THANH.
     */
    public void update(NhiemVuDonPhong task) {
        Transaction tx = null;
        try (Session session = getSession()) {
            tx = session.beginTransaction();
            NhiemVuDonPhong managed = session.find(NhiemVuDonPhong.class, task.getIdNhiemVu(), LockModeType.PESSIMISTIC_WRITE);
            if (managed == null) throw new IllegalArgumentException("Không tìm thấy nhiệm vụ.");
            if (managed.getSuDungDichVu() != null) {
                Long serviceBookingId = managed.getSuDungDichVu().getDatPhong().getId();
                Long targetBookingId = session.createQuery("select c.datPhong.id from DatPhongChiTiet c where c.id=:id", Long.class)
                        .setParameter("id", task.getIdDatPhongChiTiet()).uniqueResult();
                if (!java.util.Objects.equals(serviceBookingId, targetBookingId))
                    throw new IllegalArgumentException("Yêu cầu dọn phải gắn với phòng thuộc đúng đơn đặt dịch vụ.");
            }
            managed.setDatPhongChiTiet(session.getReference(DatPhongChiTiet.class, task.getIdDatPhongChiTiet()));
            managed.setNhanVien(task.getIdNhanVien() == null ? null : session.getReference(NhanVien.class, task.getIdNhanVien()));
            managed.setTrangThai(task.getTrangThai());
            if ("HOAN_THANH".equals(task.getTrangThai())) completeEffects(session, managed);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }

    /** Cập nhật trạng thái nhiệm vụ bởi chính nhân viên được giao (không ghi đè quyền quản lý). */
    public void updateStatus(Long taskId, Long employeeId, String status) {
        updateStatus(taskId, employeeId, status, false);
    }

    /**
     * Chuyển trạng thái nhiệm vụ sang DANG_LAM hoặc HOAN_THANH;
     * khóa bi quan bản ghi để tránh cập nhật trùng và kiểm tra quyền sở hữu nhiệm vụ trừ khi quản lý ghi đè.
     */
    public void updateStatus(Long taskId, Long employeeId, String status, boolean managerOverride) {
        if (!List.of("DANG_LAM", "HOAN_THANH").contains(status))
            throw new IllegalArgumentException("Trạng thái cập nhật nhiệm vụ không hợp lệ.");
        Transaction tx = null;
        try (Session session = getSession()) {
            tx = session.beginTransaction();
            NhiemVuDonPhong task = session.createQuery("""
                    select distinct nv from NhiemVuDonPhong nv
                    join fetch nv.datPhongChiTiet ct left join fetch ct.lichSuPhong ls left join fetch ls.phong
                    left join fetch nv.suDungDichVu
                    where nv.idNhiemVu=:id
                    """, NhiemVuDonPhong.class).setParameter("id", taskId)
                    .setLockMode(LockModeType.PESSIMISTIC_WRITE).uniqueResult();
            if (task == null) throw new IllegalArgumentException("Không tìm thấy nhiệm vụ.");
            if (!managerOverride && (employeeId == null || task.getIdNhanVien() == null
                    || !task.getIdNhanVien().equals(employeeId)))
                throw new IllegalArgumentException("Nhiệm vụ này đã được giao cho nhân viên khác.");
            if ("HOAN_THANH".equals(task.getTrangThai()))
                throw new IllegalArgumentException("Nhiệm vụ này đã hoàn thành.");
            task.setTrangThai(status);
            if ("HOAN_THANH".equals(status)) completeEffects(session, task);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }

    /**
     * Xử lý hệ quả khi hoàn thành nhiệm vụ: nếu là yêu cầu dịch vụ thì đánh dấu dịch vụ đã hoàn thành;
     * nếu là dọn phòng sau trả phòng thì chuyển phòng từ Cần dọn sang Sẵn sàng.
     */
    private void completeEffects(Session session, NhiemVuDonPhong task) {
        if (task.getSuDungDichVu() != null) {
            task.getSuDungDichVu().setTrang_thai("DA_HOAN_THANH");
        } else {
            String roomStatus = task.getDatPhongChiTiet().getPhong().getTrangThai();
            if (Phong.CAN_DON.equalsIgnoreCase(roomStatus) || "Cần dọn".equalsIgnoreCase(roomStatus))
                task.getDatPhongChiTiet().getPhong().setTrangThai(Phong.SAN_SANG);
        }
    }

    /** Đóng (hoàn thành) toàn bộ nhiệm vụ dọn phòng đang mở của một phòng (khi phòng được chuyển sang sẵn sàng thủ công). */
    public void completeOpenTasksForRoom(Long roomId) {
        if (roomId == null) return;
        Transaction tx = null;
        try (Session session = getSession()) {
            tx = session.beginTransaction();
            List<NhiemVuDonPhong> openTasks = session.createQuery("""
                            select distinct nv from NhiemVuDonPhong nv
                            join fetch nv.datPhongChiTiet ct
                            join ct.lichSuPhong ls
                            left join fetch nv.suDungDichVu
                            where ls.phong.id = :roomId
                              and nv.trangThai in :openStatuses
                            """, NhiemVuDonPhong.class)
                    .setParameter("roomId", roomId)
                    .setParameter("openStatuses", List.of("CHO_XU_LY", "DANG_LAM", "DANG_THUC_HIEN", "Chờ xử lý", "Đang làm"))
                    .getResultList();
            for (NhiemVuDonPhong task : openTasks) {
                task.setTrangThai("HOAN_THANH");
                if (task.getSuDungDichVu() != null) task.getSuDungDichVu().setTrang_thai("DA_HOAN_THANH");
            }
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }

    /** Xóa một nhiệm vụ dọn phòng theo mã định danh. */
    public void delete(Long id) {
        try (Session session = getSession()) {
            session.beginTransaction();
            NhiemVuDonPhong task = session.find(NhiemVuDonPhong.class, id);
            if (task != null) session.remove(task);
            session.getTransaction().commit();
        }
    }
}
