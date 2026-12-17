package repository;

import controller.NghiepVuException;
import entity.KhachHangMaGiamGia;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateConfig;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * Repository quản lý lịch sử cấp quyền và thu hồi mã giảm giá riêng cho từng khách hàng.
 */
public class KhachHangMaGiamGiaRepository {
    /** Lấy toàn bộ danh sách lượt cấp mã kèm khách hàng, mã giảm giá và hạng thành viên. */
    public List<KhachHangMaGiamGia> getAll() {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.createQuery("""
                    SELECT g FROM KhachHangMaGiamGia g
                    JOIN FETCH g.khachHang
                    JOIN FETCH g.maGiamGia m
                    LEFT JOIN FETCH m.hangThanhVien
                    ORDER BY g.thoiGianCap DESC
                    """, KhachHangMaGiamGia.class).list();
        }
    }

    /**
     * Tra cứu lịch sử cấp mã giảm giá riêng (chỉ mã có cờ {@code chiDanhChoKhachDuocCap = true}).
     * Hỗ trợ lọc theo từ khóa khách hàng, mã giảm giá, hạng thẻ hiện tại, trạng thái và khoảng ngày cấp.
     */
    public List<KhachHangMaGiamGia> searchHistory(String customerKeyword, String couponKeyword,
                                                   String tierFilter, String status,
                                                   LocalDate fromDate, LocalDate toDate) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            StringBuilder hql = new StringBuilder("""
                    SELECT g FROM KhachHangMaGiamGia g
                    JOIN FETCH g.khachHang kh
                    JOIN FETCH g.maGiamGia m
                    LEFT JOIN FETCH m.hangThanhVien
                    WHERE m.chiDanhChoKhachDuocCap = true
                    """);
            if (customerKeyword != null && !customerKeyword.isBlank()) {
                hql.append(" AND (LOWER(kh.hoTen) LIKE :customerKeyword OR LOWER(kh.soDienThoai) LIKE :customerKeyword OR LOWER(kh.email) LIKE :customerKeyword)");
            }
            if (couponKeyword != null && !couponKeyword.isBlank()) hql.append(" AND m.maGiamGia = :couponKeyword");
            if (status != null && !status.isBlank()) hql.append(" AND g.trangThai = :status");
            if (tierFilter != null && !tierFilter.isBlank()) {
                // "NONE" lọc khách chưa có thẻ thành viên đang hoạt động hoặc chưa có hạng.
                if ("NONE".equals(tierFilter)) {
                    hql.append(" AND NOT EXISTS (SELECT tv.id FROM TheThanhVien tv WHERE tv.khachHang.id = kh.id AND tv.trangThai IN ('Hoạt động', 'HOAT_DONG') AND tv.hangThanhVien.idHangThanhVien IS NOT NULL)");
                } else {
                    hql.append(" AND EXISTS (SELECT tv.id FROM TheThanhVien tv WHERE tv.khachHang.id = kh.id AND tv.trangThai IN ('Hoạt động', 'HOAT_DONG') AND tv.hangThanhVien.idHangThanhVien = :tierId)");
                }
            }
            if (fromDate != null) hql.append(" AND g.thoiGianCap >= :fromDate");
            if (toDate != null) hql.append(" AND g.thoiGianCap < :toDate");
            hql.append(" ORDER BY g.thoiGianCap DESC");

            var query = session.createQuery(hql.toString(), KhachHangMaGiamGia.class);
            if (customerKeyword != null && !customerKeyword.isBlank()) query.setParameter("customerKeyword", "%" + customerKeyword.trim().toLowerCase() + "%");
            if (couponKeyword != null && !couponKeyword.isBlank()) query.setParameter("couponKeyword", couponKeyword.trim());
            if (status != null && !status.isBlank()) query.setParameter("status", status);
            if (tierFilter != null && !tierFilter.isBlank() && !"NONE".equals(tierFilter)) query.setParameter("tierId", Long.valueOf(tierFilter));
            if (fromDate != null) query.setParameter("fromDate", fromDate.atStartOfDay());
            if (toDate != null) query.setParameter("toDate", toDate.plusDays(1).atStartOfDay());
            return query.getResultList();
        }
    }

    /** Cấp quyền sử dụng một mã giảm giá cho một khách hàng. */
    public void capQuyen(Long idKhachHang, Long idMaGiamGia) {
        capQuyen(List.of(idKhachHang), idMaGiamGia);
    }

    /**
     * Cấp quyền sử dụng một mã giảm giá cho nhiều khách hàng trong cùng một giao dịch.
     * Nếu khách đã từng được cấp và bị thu hồi thì kích hoạt lại; chặn cấp lại nếu khách đã dùng mã.
     */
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

    /** Thu hồi lượt cấp mã giảm giá; không cho phép thu hồi nếu mã đã được khách sử dụng. */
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
