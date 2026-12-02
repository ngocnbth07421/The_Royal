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

public class NhiemVuDonPhongRepository {
    private Session getSession() {
        return HibernateConfig.getFACTORY().openSession();
    }

    public static void phanCongBuongPhong(Session session, NhiemVuDonPhong task) {
        NhanVien employee = session.createQuery("""
                select nv from NhanVien nv join fetch nv.vaiTro role left join fetch nv.nguoiDung nd
                where role.maVaiTro = 'BUONG_PHONG'
                  and (nd.idNguoiDung is null or nd.trangThai in ('Hoạt động', 'HOAT_DONG'))
                order by (select count(openTask.idNhiemVu) from NhiemVuDonPhong openTask
                          where openTask.nhanVien = nv and openTask.trangThai in ('CHO_XU_LY','DANG_LAM','Chờ xử lý','Đang làm')),
                         nv.idNhanVien
                """, NhanVien.class).setMaxResults(1).uniqueResult();
        if (employee != null) task.setNhanVien(employee);
    }

    public List<NhiemVuDonPhong> getAll() {
        try (Session session = getSession()) {
            return session.createQuery("""
                    select nv from NhiemVuDonPhong nv
                    join fetch nv.datPhongChiTiet ct
                    join fetch ct.phong
                    join fetch ct.datPhong
                    left join fetch nv.nhanVien
                    left join fetch nv.suDungDichVu sd
                    left join fetch sd.dichVu
                    order by case when nv.loaiNhiemVu = 'YEU_CAU_DON_PHONG' then 0 else 1 end, nv.idNhiemVu desc
                    """, NhiemVuDonPhong.class).list();
        }
    }

    public List<NhiemVuDonPhong> getForEmployee(Long employeeId) {
        try (Session session = getSession()) {
            return session.createQuery("""
                    select nv from NhiemVuDonPhong nv
                    join fetch nv.datPhongChiTiet ct join fetch ct.phong join fetch ct.datPhong
                    left join fetch nv.nhanVien
                    left join fetch nv.suDungDichVu sd left join fetch sd.dichVu
                    where nv.nhanVien.idNhanVien = :employeeId or nv.nhanVien is null
                    order by case when nv.loaiNhiemVu = 'YEU_CAU_DON_PHONG' then 0 else 1 end, nv.idNhiemVu desc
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
            if (managed.getSuDungDichVu() != null && !managed.getIdDatPhongChiTiet().equals(task.getIdDatPhongChiTiet()))
                throw new IllegalArgumentException("Không thể đổi phòng của yêu cầu dọn gắn với lượt sử dụng dịch vụ.");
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
            if (task.getIdNhanVien() != null && !task.getIdNhanVien().equals(employeeId))
                throw new IllegalArgumentException("Nhiệm vụ này đã được giao cho nhân viên khác.");
            if (task.getIdNhanVien() == null) task.setNhanVien(session.getReference(NhanVien.class, employeeId));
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
