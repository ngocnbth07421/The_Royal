package repository;

import controller.NghiepVuException;
import entity.KhachHangMaGiamGia;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateConfig;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;

public class KhachHangMaGiamGiaRepository {
    public List<KhachHangMaGiamGia> getAll() {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.createQuery("""
                    SELECT g FROM KhachHangMaGiamGia g
                    JOIN FETCH g.khachHang
                    JOIN FETCH g.maGiamGia m
                    JOIN FETCH m.hangThanhVien
                    ORDER BY g.thoiGianCap DESC
                    """, KhachHangMaGiamGia.class).list();
        }
    }

    public void capQuyen(Long idKhachHang, Long idMaGiamGia) {
        capQuyen(List.of(idKhachHang), idMaGiamGia);
    }

    public void capQuyen(Collection<Long> idKhachHangs, Long idMaGiamGia) {
        if (idKhachHangs == null || idKhachHangs.isEmpty())
            throw new NghiepVuException("Cần chọn ít nhất một khách hàng.");
        Transaction tx = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            tx = session.beginTransaction();
            for (Long idKhachHang : new LinkedHashSet<>(idKhachHangs)) {
                Long id = session.createQuery("""
                                SELECT g.id FROM KhachHangMaGiamGia g
                                WHERE g.khachHang.id = :kh AND g.maGiamGia.id = :mgg
                                """, Long.class)
                        .setParameter("kh", idKhachHang).setParameter("mgg", idMaGiamGia)
                        .uniqueResult();
                KhachHangMaGiamGia grant;
                if (id != null) {
                    grant = session.find(KhachHangMaGiamGia.class, id);
                    if (KhachHangMaGiamGia.DA_SU_DUNG.equals(grant.getTrangThai()))
                        throw new NghiepVuException("Mã đã được một khách hàng trong danh sách sử dụng, không thể cấp lại.");
                    grant.setTrangThai(KhachHangMaGiamGia.CHO_SU_DUNG);
                    grant.setThoiGianCap(LocalDateTime.now());
                } else {
                    grant = new KhachHangMaGiamGia();
                    grant.setKhachHang(session.getReference(entity.KhachHang.class, idKhachHang));
                    grant.setMaGiamGia(session.getReference(entity.MaGiamGia.class, idMaGiamGia));
                    grant.setTrangThai(KhachHangMaGiamGia.CHO_SU_DUNG);
                    session.persist(grant);
                }
            }
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }

    public void thuHoi(Long id) {
        Transaction tx = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            tx = session.beginTransaction();
            KhachHangMaGiamGia grant = session.find(KhachHangMaGiamGia.class, id);
            if (grant == null) throw new NghiepVuException("Không tìm thấy lượt cấp quyền.");
            if (KhachHangMaGiamGia.DA_SU_DUNG.equals(grant.getTrangThai()))
                throw new NghiepVuException("Mã đã được sử dụng nên không thể thu hồi.");
            grant.setTrangThai(KhachHangMaGiamGia.THU_HOI);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }
}
