package repository;

import entity.DanhGia;
import entity.DatPhong;
import entity.KhachHang;
import entity.LichSuDoiPhong;
import entity.Phong;
import entity.DatPhongChiTiet;
import controller.NghiepVuException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateConfig;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class DanhGiaRepository {
    private static final List<String> CHECKED_OUT_STATUSES = List.of("Đã trả phòng", "DA_TRA_PHONG");

    public static class DonTraPhongDanhGia {
        private final Long idDatPhong;
        private final String maDatPhong;
        private final Long idKhachHang;
        private final String tenKhachHang;
        private final String emailKhachHang;
        private final List<Phong> phongs;

        public DonTraPhongDanhGia(Long idDatPhong, String maDatPhong, Long idKhachHang,
                                  String tenKhachHang, String emailKhachHang, List<Phong> phongs) {
            this.idDatPhong = idDatPhong;
            this.maDatPhong = maDatPhong;
            this.idKhachHang = idKhachHang;
            this.tenKhachHang = tenKhachHang;
            this.emailKhachHang = emailKhachHang;
            this.phongs = phongs;
        }

        public Long getIdDatPhong() { return idDatPhong; }
        public String getMaDatPhong() { return maDatPhong; }
        public Long getIdKhachHang() { return idKhachHang; }
        public String getTenKhachHang() { return tenKhachHang; }
        public String getEmailKhachHang() { return emailKhachHang; }
        public List<Phong> getPhongs() { return phongs; }
    }

    public List<DanhGia> getAll() {
        return search(null, null);
    }

    public List<DanhGia> search(String tuKhoa, Integer diem) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            StringBuilder hql = new StringBuilder(
                    "SELECT d FROM DanhGia d LEFT JOIN FETCH d.datPhong dp LEFT JOIN FETCH d.phong p LEFT JOIN FETCH d.khachHang kh WHERE 1 = 1");
            if (tuKhoa != null && !tuKhoa.isBlank()) {
                hql.append(" AND (LOWER(p.maPhong) LIKE :kw OR LOWER(dp.maDatPhong) LIKE :kw OR LOWER(kh.hoTen) LIKE :kw OR LOWER(kh.email) LIKE :kw OR LOWER(d.binhLuan) LIKE :kw)");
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

    public List<DanhGia> search(String tuKhoa, Integer diem, int page, int pageSize) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            StringBuilder hql = new StringBuilder(
                    "SELECT d FROM DanhGia d LEFT JOIN FETCH d.datPhong dp LEFT JOIN FETCH d.phong p LEFT JOIN FETCH d.khachHang kh WHERE 1 = 1");
            appendSearchFilters(hql, tuKhoa, diem);
            hql.append(" ORDER BY d.idDanhGia DESC");
            var query = session.createQuery(hql.toString(), DanhGia.class)
                    .setFirstResult(Math.max(0, page - 1) * pageSize)
                    .setMaxResults(pageSize);
            setSearchParameters(query, tuKhoa, diem);
            return query.list();
        }
    }

    public long countSearch(String tuKhoa, Integer diem) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            StringBuilder hql = new StringBuilder(
                    "SELECT COUNT(d.idDanhGia) FROM DanhGia d LEFT JOIN d.datPhong dp LEFT JOIN d.phong p LEFT JOIN d.khachHang kh WHERE 1 = 1");
            appendSearchFilters(hql, tuKhoa, diem);
            var query = session.createQuery(hql.toString(), Long.class);
            setSearchParameters(query, tuKhoa, diem);
            return query.getSingleResult();
        }
    }

    private void appendSearchFilters(StringBuilder hql, String tuKhoa, Integer diem) {
        if (tuKhoa != null && !tuKhoa.isBlank())
            hql.append(" AND (LOWER(p.maPhong) LIKE :kw OR LOWER(dp.maDatPhong) LIKE :kw OR LOWER(kh.hoTen) LIKE :kw OR LOWER(kh.email) LIKE :kw OR LOWER(d.binhLuan) LIKE :kw)");
        if (diem != null) hql.append(" AND d.diemDanhGia = :diem");
    }

    private void setSearchParameters(org.hibernate.query.Query<?> query, String tuKhoa, Integer diem) {
        if (tuKhoa != null && !tuKhoa.isBlank()) query.setParameter("kw", "%" + tuKhoa.trim().toLowerCase() + "%");
        if (diem != null) query.setParameter("diem", diem);
    }

    public List<DonTraPhongDanhGia> getCheckedOutBookingsForReview() {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            List<DatPhong> bookings = session.createQuery("""
                            SELECT DISTINCT dp FROM DatPhong dp
                              JOIN FETCH dp.khachHang kh
                              JOIN dp.chiTiet checkedOutDetail
                            WHERE checkedOutDetail.trangThai IN :checkedOutStatuses
                            ORDER BY dp.id DESC
                            """, DatPhong.class)
                    .setParameter("checkedOutStatuses", CHECKED_OUT_STATUSES)
                    .setMaxResults(100)
                    .getResultList();
            if (bookings.isEmpty()) return List.of();
            List<Long> bookingIds = bookings.stream().map(DatPhong::getId).toList();

            Map<Long, Map<Long, Phong>> roomsByBooking = new LinkedHashMap<>();
            for (DatPhongChiTiet ct : session.createQuery("""
                            SELECT ct FROM DatPhongChiTiet ct
                              JOIN FETCH ct.phong p
                            WHERE ct.datPhong.id IN :ids
                              AND ct.trangThai IN :checkedOutStatuses
                            ORDER BY ct.id
                            """, DatPhongChiTiet.class)
                    .setParameter("ids", bookingIds)
                    .setParameter("checkedOutStatuses", CHECKED_OUT_STATUSES)
                    .getResultList()) {
                roomsByBooking.computeIfAbsent(ct.getDatPhong().getId(), k -> new LinkedHashMap<>())
                        .putIfAbsent(ct.getPhong().getId(), ct.getPhong());
            }
            for (LichSuDoiPhong ls : session.createQuery("""
                            SELECT ls FROM LichSuDoiPhong ls
                              JOIN FETCH ls.phongCu
                              JOIN FETCH ls.phongMoi
                              JOIN FETCH ls.datPhongChiTiet ct
                            WHERE ct.datPhong.id IN :ids
                            ORDER BY ls.id
                            """, LichSuDoiPhong.class).setParameter("ids", bookingIds).getResultList()) {
                Map<Long, Phong> map = roomsByBooking.computeIfAbsent(ls.getDatPhongChiTiet().getDatPhong().getId(), k -> new LinkedHashMap<>());
                if (ls.getPhongCu() != null) map.putIfAbsent(ls.getPhongCu().getId(), ls.getPhongCu());
                if (ls.getPhongMoi() != null) map.putIfAbsent(ls.getPhongMoi().getId(), ls.getPhongMoi());
            }

            Set<String> reviewedKeys = new LinkedHashSet<>();
            for (Object[] row : session.createQuery("""
                            SELECT d.datPhong.id, d.phong.id, d.khachHang.id
                            FROM DanhGia d
                            WHERE d.datPhong.id IN :ids
                            """, Object[].class).setParameter("ids", bookingIds).getResultList()) {
                reviewedKeys.add(row[0] + ":" + row[1] + ":" + row[2]);
            }

            List<DonTraPhongDanhGia> result = new ArrayList<>();
            for (DatPhong dp : bookings) {
                Map<Long, Phong> allRooms = roomsByBooking.getOrDefault(dp.getId(), Map.of());
                List<Phong> unreviewedRooms = new ArrayList<>();
                for (Phong p : allRooms.values()) {
                    String key = dp.getId() + ":" + p.getId() + ":" + dp.getKhachHang().getId();
                    if (!reviewedKeys.contains(key)) unreviewedRooms.add(p);
                }
                if (!unreviewedRooms.isEmpty()) {
                    result.add(new DonTraPhongDanhGia(
                            dp.getId(), dp.getMaDatPhong(), dp.getKhachHang().getId(),
                            dp.getKhachHang().getHoTen(), dp.getKhachHang().getEmail(), unreviewedRooms));
                }
            }
            return result;
        }
    }

    public void reply(Integer id, String phanHoi) {
        if (id == null) throw new NghiepVuException("Thiếu mã đánh giá.");
        if (phanHoi == null || phanHoi.isBlank() || phanHoi.trim().length() > 1000)
            throw new NghiepVuException("Nội dung phản hồi không được để trống và tối đa 1.000 ký tự.");
        Transaction tx = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            tx = session.beginTransaction();
            DanhGia review = session.find(DanhGia.class, id);
            if (review == null) throw new NghiepVuException("Không tìm thấy đánh giá.");
            if (review.getPhanHoi() != null && !review.getPhanHoi().isBlank())
                throw new NghiepVuException("Đánh giá này đã được phản hồi và không thể sửa lại.");
            review.setPhanHoi(phanHoi.trim());
            review.setThoiGianPhanHoi(LocalDateTime.now());
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            if (e instanceof NghiepVuException ne) throw ne;
            throw new RuntimeException("Không thể lưu phản hồi đánh giá.", e);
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

            if (dg.getIdDatPhong() != null) {
                DatPhong booking = session.find(DatPhong.class, dg.getIdDatPhong());
                if (booking == null || !CHECKED_OUT_STATUSES.contains(booking.getTrangThai()))
                    throw new NghiepVuException("Chỉ được đánh giá đơn đặt phòng đã trả phòng.");
                if (!booking.getKhachHang().getId().equals(dg.getIdKhachHang().longValue()))
                    throw new NghiepVuException("Khách hàng không khớp với đơn đặt phòng đã chọn.");

                Long roomInDetail = session.createQuery("""
                                select count(ct.id) from DatPhongChiTiet ct
                                where ct.datPhong.id = :bookingId and ct.phong.id = :roomId
                                """, Long.class)
                        .setParameter("bookingId", dg.getIdDatPhong())
                        .setParameter("roomId", dg.getIdPhong()).getSingleResult();
                Long roomInSwitch = session.createQuery("""
                                select count(ls.id) from LichSuDoiPhong ls
                                where ls.datPhongChiTiet.datPhong.id = :bookingId
                                  and (ls.phongCu.id = :roomId or ls.phongMoi.id = :roomId)
                                """, Long.class)
                        .setParameter("bookingId", dg.getIdDatPhong())
                        .setParameter("roomId", dg.getIdPhong()).getSingleResult();
                if ((roomInDetail == null || roomInDetail == 0) && (roomInSwitch == null || roomInSwitch == 0))
                    throw new NghiepVuException("Phòng này không thuộc đơn đặt phòng đã chọn.");

                Long existingReview = session.createQuery("""
                                select count(d.idDanhGia) from DanhGia d
                                where d.datPhong.id = :bookingId and d.phong.id = :roomId and d.khachHang.id = :customerId
                                """, Long.class)
                        .setParameter("bookingId", dg.getIdDatPhong())
                        .setParameter("roomId", dg.getIdPhong())
                        .setParameter("customerId", dg.getIdKhachHang().longValue()).getSingleResult();
                if (existingReview != null && existingReview > 0)
                    throw new NghiepVuException("Mỗi phòng của mỗi đơn đặt phòng, khách hàng chỉ được đánh giá 1 lần.");
                dg.setDatPhong(booking);
            } else {
                Long eligible = session.createQuery("""
                                select count(ct.id) from DatPhongChiTiet ct
                                where ct.datPhong.khachHang.id = :customerId and ct.phong.id = :roomId
                                  and ct.trangThai in :checkedOutStatuses
                                  and ct.thoiGianCheckOut is not null
                                """, Long.class)
                        .setParameter("customerId", dg.getIdKhachHang().longValue())
                        .setParameter("roomId", dg.getIdPhong())
                        .setParameter("checkedOutStatuses", CHECKED_OUT_STATUSES).getSingleResult();
                if (eligible == null || eligible == 0)
                    throw new NghiepVuException("Chỉ khách đã check-out phòng này mới được gửi đánh giá.");
            }

            dg.setPhong(session.getReference(Phong.class, dg.getIdPhong()));
            dg.setKhachHang(session.getReference(KhachHang.class, dg.getIdKhachHang().longValue()));
            dg.setAnDanh(Boolean.TRUE.equals(dg.getAnDanh()));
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
