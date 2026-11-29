package repository;

import entity.Phong;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateConfig;

import java.util.List;
import entity.DatPhongChiTiet;

public class PhongRepository {
    private Session getSession() {
        return HibernateConfig.getFACTORY().openSession();
    }

    public List<Phong> getAll() {
        try (Session session = getSession()) {
            return session.createQuery(
                    "SELECT DISTINCT p FROM Phong p LEFT JOIN FETCH p.tang t LEFT JOIN FETCH t.toaNha LEFT JOIN FETCH p.loaiPhong LEFT JOIN FETCH p.tienNghis ORDER BY p.id ASC",
                    Phong.class).list();
        }
    }

    public List<Phong> getPage(int page, int pageSize) {
        try (Session session = getSession()) {
            return session.createQuery("""
                            SELECT p FROM Phong p
                              LEFT JOIN FETCH p.tang t
                              LEFT JOIN FETCH t.toaNha
                              LEFT JOIN FETCH p.loaiPhong
                            ORDER BY p.id ASC
                            """, Phong.class)
                    .setFirstResult(Math.max(0, (page - 1) * pageSize))
                    .setMaxResults(pageSize)
                    .getResultList();
        }
    }

    public Phong getDetailed(Long id) {
        try (Session session = getSession()) {
            List<Phong> rows = session.createQuery("""
                    SELECT p FROM Phong p
                      LEFT JOIN FETCH p.tang t LEFT JOIN FETCH t.toaNha
                      LEFT JOIN FETCH p.loaiPhong lp LEFT JOIN FETCH lp.loaiGiuong
                    WHERE p.id = :id
                    """, Phong.class).setParameter("id", id).getResultList();
            return rows.isEmpty() ? null : rows.get(0);
        }
    }

    public List<DatPhongChiTiet> getBookingPeriods(Long idPhong) {
        try (Session session = getSession()) {
            return session.createQuery("""
                    SELECT ct FROM DatPhongChiTiet ct
                      JOIN FETCH ct.datPhong dp
                      LEFT JOIN FETCH dp.khachHang
                    WHERE ct.phong.id = :id AND ct.trangThai NOT IN :excluded
                    ORDER BY dp.thoiGianNhanPhong DESC
                    """, DatPhongChiTiet.class)
                    .setParameter("id", idPhong)
                    .setParameter("excluded", List.of(DatPhongChiTiet.DA_HUY, DatPhongChiTiet.KHONG_THANH_CONG))
                    .getResultList();
        }
    }

    public long count() {
        try (Session session = getSession()) {
            return session.createQuery("SELECT COUNT(p.id) FROM Phong p", Long.class).uniqueResult();
        }
    }

    public Phong getOne(Long id) {
        try (Session session = getSession()) {
            return session.find(Phong.class, id);
        }
    }

    public Phong findByMaPhong(String maPhong) {
        try (Session session = getSession()) {
            return session.createQuery("FROM Phong WHERE maPhong = :maPhong", Phong.class)
                    .setParameter("maPhong", maPhong)
                    .uniqueResult();
        }
    }

    public void add(Phong phong) {
        Transaction tx = null;
        try (Session session = getSession()) {
            tx = session.beginTransaction();
            session.persist(phong);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }

    public void update(Phong phong) {
        Transaction tx = null;
        try (Session session = getSession()) {
            tx = session.beginTransaction();
            Phong managed = session.find(Phong.class, phong.getId());
            if (managed == null) throw new IllegalArgumentException("Không tìm thấy phòng cần cập nhật.");
            managed.setMaPhong(phong.getMaPhong());
            managed.setIdTang(phong.getIdTang());
            managed.setIdLoaiPhong(phong.getIdLoaiPhong());
            managed.setHinhAnhPhong(phong.getHinhAnhPhong());
            managed.setTrangThai(phong.getTrangThai());
            managed.setGhiChu(phong.getGhiChu());
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }

    public void delete(Long id) {
        Transaction tx = null;
        try (Session session = getSession()) {
            tx = session.beginTransaction();
            Phong room = session.find(Phong.class, id);
            if (room != null) session.remove(room);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }
}
