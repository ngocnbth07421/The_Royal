package repository;

import entity.DatPhongChiTiet;
import entity.NhanVien;
import entity.NhiemVuDonPhong;
import org.hibernate.Session;
import util.HibernateConfig;

import java.util.List;

public class NhiemVuDonPhongRepository {
    private Session getSession() {
        return HibernateConfig.getFACTORY().openSession();
    }

    public List<NhiemVuDonPhong> getAll() {
        try (Session session = getSession()) {
            return session.createQuery("""
                    select nv from NhiemVuDonPhong nv
                    join fetch nv.datPhongChiTiet ct
                    join fetch ct.phong
                    join fetch ct.datPhong
                    left join fetch nv.nhanVien
                    order by nv.idNhiemVu desc
                    """, NhiemVuDonPhong.class).list();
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
        try (Session session = getSession()) {
            session.beginTransaction();
            session.merge(task);
            session.getTransaction().commit();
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
