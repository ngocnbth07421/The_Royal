package repository;

import entity.DanhGia;
import entity.KhachHang;
import entity.Phong;
import entity.DatPhongChiTiet;
import controller.NghiepVuException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateConfig;

import java.time.LocalDateTime;
import java.util.List;

public class DanhGiaRepository {

    public List<DanhGia> getAll() {
        return search(null, null);
    }

    public List<DanhGia> search(String tuKhoa, Integer diem) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            StringBuilder hql = new StringBuilder(
                    "SELECT d FROM DanhGia d LEFT JOIN FETCH d.phong p LEFT JOIN FETCH d.khachHang kh WHERE 1 = 1");
            if (tuKhoa != null && !tuKhoa.isBlank()) {
                hql.append(" AND (LOWER(p.maPhong) LIKE :kw OR LOWER(kh.hoTen) LIKE :kw OR LOWER(kh.email) LIKE :kw OR LOWER(d.binhLuan) LIKE :kw)");
            }
            if (diem != null) {
                hql.append(" AND d.diemDanhGia = :diem");
            }
            hql.append(" ORDER BY d.idDanhGia DESC");
            var q = session.createQuery(hql.toString(), DanhGia.class);
            if (tuKhoa != null && !tuKhoa.isBlank()) {
                q.setParameter("kw", "%" + tuKhoa.trim().toLowerCase() + "%");
            }
            if (diem != null) {
                q.setParameter("diem", diem);
            }
            return q.list();
        }
    }

    public DanhGia getOne(Integer id) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            List<DanhGia> rs = session.createQuery(
                            "SELECT d FROM DanhGia d LEFT JOIN FETCH d.phong LEFT JOIN FETCH d.khachHang WHERE d.idDanhGia = :id",
                            DanhGia.class)
                    .setParameter("id", id)
                    .list();
            return rs.isEmpty() ? null : rs.get(0);
        }
    }

    public List<DanhGia> getVisibleByRoom(Long idPhong, boolean includeIdentity) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            String hql = "SELECT d FROM DanhGia d " + (includeIdentity ? "LEFT JOIN FETCH d.khachHang " : "") +
                    "WHERE d.phong.id = :id AND (d.biAn IS NULL OR d.biAn = false) " +
                    "ORDER BY d.thoiGianDanhGia DESC, d.idDanhGia DESC";
            return session.createQuery(hql, DanhGia.class).setParameter("id", idPhong).getResultList();
        }
    }

    public boolean coLichSuTraPhong(Long idKhachHang, Long idPhong) {
        if (idKhachHang == null || idPhong == null) return false;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            Long count = session.createQuery("""
                            select count(ct.id) from DatPhongChiTiet ct
                            where ct.datPhong.khachHang.id = :customerId and ct.phong.id = :roomId
                              and ct.trangThai in ('Đã trả phòng', 'DA_TRA_PHONG')
                              and ct.thoiGianCheckOut is not null
                            """, Long.class)
                    .setParameter("customerId", idKhachHang).setParameter("roomId", idPhong).getSingleResult();
            return count != null && count > 0;
        }
    }

    public void setVisibility(Integer id, boolean hidden, String reason) {
        if (hidden && (reason == null || reason.isBlank() || reason.trim().length() > 255))
            throw new NghiepVuException("Nhập lý do ẩn đánh giá, tối đa 255 ký tự.");
        Transaction tx = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            tx = session.beginTransaction();
            DanhGia review = session.find(DanhGia.class, id);
            if (review != null) {
                review.setBiAn(hidden);
                review.setLyDoAn(hidden ? reason : null);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw new RuntimeException("Không thể cập nhật trạng thái ẩn đánh giá", e);
        }
    }

    public void add(DanhGia dg) {
        Transaction tx = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            tx = session.beginTransaction();
            if (dg.getIdPhong() == null || dg.getIdKhachHang() == null)
                throw new NghiepVuException("Thiếu thông tin phòng hoặc khách hàng.");
            if (dg.getDiemDanhGia() == null || dg.getDiemDanhGia() < 1 || dg.getDiemDanhGia() > 5)
                throw new NghiepVuException("Điểm đánh giá phải từ 1 đến 5 sao.");
            if (dg.getBinhLuan() == null || dg.getBinhLuan().isBlank() || dg.getBinhLuan().trim().length() > 1000)
                throw new NghiepVuException("Bình luận không được để trống và tối đa 1.000 ký tự.");

            Long eligible = session.createQuery("""
                            select count(ct.id) from DatPhongChiTiet ct
                            where ct.datPhong.khachHang.id = :customerId and ct.phong.id = :roomId
                              and ct.trangThai in ('Đã trả phòng', 'DA_TRA_PHONG')
                              and ct.thoiGianCheckOut is not null
                            """, Long.class)
                    .setParameter("customerId", dg.getIdKhachHang().longValue())
                    .setParameter("roomId", dg.getIdPhong()).getSingleResult();
            if (eligible == null || eligible == 0)
                throw new NghiepVuException("Chỉ khách đã check-out phòng này mới được gửi đánh giá.");

            dg.setPhong(session.getReference(Phong.class, dg.getIdPhong()));
            dg.setKhachHang(session.getReference(KhachHang.class, dg.getIdKhachHang().longValue()));
            dg.setThoiGianDanhGia(LocalDateTime.now());
            dg.setBiAn(false);
            dg.setLyDoAn(null);
            session.persist(dg);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            if (e instanceof NghiepVuException ne) throw ne;
            throw new RuntimeException("Lỗi thêm đánh giá", e);
        }
    }

    public void update(DanhGia dg) {
        Transaction tx = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            tx = session.beginTransaction();
            session.merge(dg);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw new RuntimeException("Lỗi cập nhật đánh giá", e);
        }
    }

    public void delete(Integer id) {
        Transaction tx = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            tx = session.beginTransaction();
            DanhGia dg = session.find(DanhGia.class, id);
            if (dg != null) {
                session.remove(dg);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw new RuntimeException("Lỗi xóa đánh giá", e);
        }
    }

    public List<Phong> getAllPhong() {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.createQuery("FROM Phong ORDER BY maPhong", Phong.class).list();
        }
    }

    public List<KhachHang> getAllKhachHang() {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.createQuery("FROM KhachHang ORDER BY thoiGianTao DESC, id DESC", KhachHang.class).list();
        }
    }
}
