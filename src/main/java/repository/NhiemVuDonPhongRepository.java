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

public class NhiemVuDonPhongRepository {
    private Session getSession() {
        return HibernateConfig.getFACTORY().openSession();
    }

    public static void phanCongBuongPhong(Session session, NhiemVuDonPhong task) {
        List<NhanVien> employees = session.createQuery("""
                select distinct nv from NhanVien nv join fetch nv.vaiTro role left join fetch nv.nguoiDung nd
                where upper(trim(role.maVaiTro)) = 'BUONG_PHONG'
                  and (nd.idNguoiDung is null or upper(trim(nd.trangThai)) not in ('BI_KHOA', 'BỊ KHÓA', 'NGUNG_HOAT_DONG', 'NGỪNG HOẠT ĐỘNG'))
                order by nv.idNhanVien
                """, NhanVien.class).getResultList();
        if (employees.isEmpty()) return;

        List<Long> employeeIds = employees.stream().map(NhanVien::getIdNhanVien).toList();
        Map<Long, Long> workload = new HashMap<>();
        List<Object[]> counts = session.createQuery("""
                select task.nhanVien.idNhanVien, count(task.idNhiemVu)
                from NhiemVuDonPhong task
                where task.nhanVien.idNhanVien in :employeeIds
                  and task.trangThai in ('CHO_XU_LY','DANG_LAM','DANG_THUC_HIEN','Chờ xử lý','Đang làm')
                group by task.nhanVien.idNhanVien
                """, Object[].class).setParameter("employeeIds", employeeIds).getResultList();
        for (Object[] row : counts)
            workload.put(((Number) row[0]).longValue(), ((Number) row[1]).longValue());

        NhanVien employee = employees.stream()
                .min(java.util.Comparator.comparingLong(nv -> workload.getOrDefault(nv.getIdNhanVien(), 0L)))
                .orElse(null);
        if (employee != null) task.setNhanVien(employee);
    }

    /** Assigns existing open tasks with no assignee, balancing active workload. */
    public void phanCongNhiemVuChuaPhanCong() {
        try (Session session = getSession()) {
            Transaction tx = session.beginTransaction();
            List<NhiemVuDonPhong> unassigned = session.createQuery("""
                    select task from NhiemVuDonPhong task
                    where task.nhanVien is null
                      and task.trangThai in ('CHO_XU_LY','DANG_LAM','DANG_THUC_HIEN','Chờ xử lý','Đang làm')
                    order by task.idNhiemVu asc
                    """, NhiemVuDonPhong.class)
                    .setLockMode(LockModeType.PESSIMISTIC_WRITE).getResultList();
            for (NhiemVuDonPhong task : unassigned) {
                phanCongBuongPhong(session, task);
                if (task.getNhanVien() != null) session.flush();
            }
            tx.commit();
        }
    }

    public List<NhiemVuDonPhong> getAll() {
        try (Session session = getSession()) {
            return session.createQuery("""
                    select nv from NhiemVuDonPhong nv
                    join fetch nv.datPhongChiTiet ct
                    join fetch ct.phong room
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

    public List<NhiemVuDonPhong> getForEmployee(Long employeeId) {
        try (Session session = getSession()) {
            return session.createQuery("""
                    select nv from NhiemVuDonPhong nv
                    join fetch nv.datPhongChiTiet ct join fetch ct.phong room
                    left join fetch room.tang floor left join fetch floor.toaNha
                    join fetch ct.datPhong
                    left join fetch nv.nhanVien
                    left join fetch nv.suDungDichVu sd left join fetch sd.dichVu
                    where nv.nhanVien.idNhanVien = :employeeId or nv.nhanVien is null
                    order by nv.idNhiemVu asc
                    """, NhiemVuDonPhong.class).setParameter("employeeId", employeeId).list();
        }
    }

    public List<NhiemVuDonPhong> getByPhong(Long idPhong) {
        try (Session session = getSession()) {
            return session.createQuery("""
                    select nv from NhiemVuDonPhong nv
                    join fetch nv.datPhongChiTiet ct
                    join fetch ct.phong
                    join fetch ct.datPhong
                    left join fetch nv.nhanVien
                    left join fetch nv.suDungDichVu sd
                    left join fetch sd.dichVu
                    where ct.phong.id = :idPhong order by nv.idNhiemVu desc
                    """, NhiemVuDonPhong.class)
                    .setParameter("idPhong", idPhong).list();
        }
    }

    public NhiemVuDonPhong getOne(Long id) {
        try (Session session = getSession()) {
            return session.createQuery("""
                    select nv from NhiemVuDonPhong nv
                    join fetch nv.datPhongChiTiet ct
                    join fetch ct.phong
                    join fetch ct.datPhong
                    left join fetch nv.nhanVien
                    left join fetch nv.suDungDichVu sd
                    left join fetch sd.dichVu
                    where nv.idNhiemVu = :id
                    """, NhiemVuDonPhong.class)
                    .setParameter("id", id).uniqueResult();
        }
    }

    public List<DatPhongChiTiet> getBookingDetails() {
        try (Session session = getSession()) {
            return session.createQuery("""
                    select ct from DatPhongChiTiet ct
                    join fetch ct.phong
                    join fetch ct.datPhong dp
                    order by dp.thoiGianTraPhong desc, ct.id desc
                    """, DatPhongChiTiet.class).list();
        }
    }

    public List<NhanVien> getEmployees() {
        try (Session session = getSession()) {
            return session.createQuery("""
                    select distinct nv from NhanVien nv
                    left join fetch nv.nguoiDung
                    left join fetch nv.vaiTro
                    order by nv.hoTen
                    """, NhanVien.class).list();
        }
    }

    public DatPhongChiTiet getBookingDetail(Long id) {
        try (Session session = getSession()) {
            return session.createQuery("""
                    select ct from DatPhongChiTiet ct
                    join fetch ct.phong
                    join fetch ct.datPhong
                    where ct.id = :id
                    """, DatPhongChiTiet.class)
                    .setParameter("id", id).uniqueResult();
        }
    }

    public void add(NhiemVuDonPhong task) {
        try (Session session = getSession()) {
            session.beginTransaction();
            session.persist(task);
            session.getTransaction().commit();
        }
    }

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

    public void updateStatus(Long taskId, Long employeeId, String status) {
        updateStatus(taskId, employeeId, status, false);
    }

    public void updateStatus(Long taskId, Long employeeId, String status, boolean managerOverride) {
        if (!List.of("DANG_LAM", "HOAN_THANH").contains(status))
            throw new IllegalArgumentException("Trạng thái cập nhật nhiệm vụ không hợp lệ.");
        Transaction tx = null;
        try (Session session = getSession()) {
            tx = session.beginTransaction();
            NhiemVuDonPhong task = session.createQuery("""
                    select nv from NhiemVuDonPhong nv
                    join fetch nv.datPhongChiTiet ct join fetch ct.phong
                    left join fetch nv.suDungDichVu
                    where nv.idNhiemVu=:id
                    """, NhiemVuDonPhong.class).setParameter("id", taskId)
                    .setLockMode(LockModeType.PESSIMISTIC_WRITE).uniqueResult();
            if (task == null) throw new IllegalArgumentException("Không tìm thấy nhiệm vụ.");
            if (!managerOverride && task.getIdNhanVien() != null && !task.getIdNhanVien().equals(employeeId))
                throw new IllegalArgumentException("Nhiệm vụ này đã được giao cho nhân viên khác.");
            if (!managerOverride && task.getIdNhanVien() == null)
                task.setNhanVien(session.getReference(NhanVien.class, employeeId));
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

    private void completeEffects(Session session, NhiemVuDonPhong task) {
        if (task.getSuDungDichVu() != null) {
            task.getSuDungDichVu().setTrang_thai("DA_HOAN_THANH");
        } else {
            String roomStatus = task.getDatPhongChiTiet().getPhong().getTrangThai();
            if (Phong.CAN_DON.equalsIgnoreCase(roomStatus) || "Cần dọn".equalsIgnoreCase(roomStatus))
                task.getDatPhongChiTiet().getPhong().setTrangThai(Phong.SAN_SANG);
        }
    }

    public void delete(Long id) {
        try (Session session = getSession()) {
            session.beginTransaction();
            NhiemVuDonPhong task = session.find(NhiemVuDonPhong.class, id);
            if (task != null) session.remove(task);
            session.getTransaction().commit();
        }
    }
}
