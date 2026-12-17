package repository;

import entity.DanhGia;
import entity.DatPhong;
import entity.KhachHang;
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

/**
 * Repository quản lý đánh giá của khách hàng ({@link DanhGia}),
 * bao gồm hiển thị công khai, tìm kiếm/phân trang, phản hồi quản lý, ẩn/hiện và tạo đánh giá sau khi trả phòng.
 */
public class DanhGiaRepository {
    /** Các giá trị trạng thái biểu thị phòng đã được trả (hỗ trợ cả tiếng Việt và mã cũ). */
    private static final List<String> CHECKED_OUT_STATUSES = List.of("Đã trả phòng", "DA_TRA_PHONG");

    /** DTO gọn dùng để hiển thị đánh giá công khai trên trang chủ. */
    public static class PublicReview {
        private final String name;
        private final String comment;
        private final Integer score;
        private final String date;

        public PublicReview(String name, String comment, Integer score, String date) {
            this.name = name;
            this.comment = comment;
            this.score = score;
            this.date = date;
        }

        public String getName() { return name; }
        public String getComment() { return comment; }
        public Integer getScore() { return score; }
        public String getDate() { return date; }
    }
    /** Lấy 3 đánh giá công khai mới nhất (không bị ẩn, có bình luận và điểm 1-5) cho trang chủ. */
    public List<PublicReview> getHomepageReviews() {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.createQuery("""
                            select d from DanhGia d left join fetch d.khachHang
                            where (d.biAn is null or d.biAn = false)
                              and d.diemDanhGia between 1 and 5
                              and d.binhLuan is not null and trim(d.binhLuan) <> ''
                            order by d.thoiGianDanhGia desc, d.idDanhGia desc
                            """, DanhGia.class)
                    .setMaxResults(3).getResultList().stream()
                    .map(review -> new PublicReview( // Nếu khách chọn ẩn danh (AnDanh=true) hoặc không có khách hàng -> hiện "Khách hàng ẩn danh"
                            Boolean.TRUE.equals(review.getAnDanh()) || review.getKhachHang() == null
                                    ? "Khách hàng ẩn danh" : review.getKhachHang().getHoTen(),
                            review.getBinhLuan(), review.getDiemDanhGia(), review.getNgayDanhGiaHienThi()))
                    .toList();
        }
    }
    /** DTO đại diện cho một đơn đặt phòng đã trả phòng nhưng còn chi tiết phòng chưa được đánh giá. */
    public static class DonTraPhongDanhGia {
        private final Long idDatPhong;
        private final String maDatPhong;
        private final Long idKhachHang;
        private final String tenKhachHang;
        private final String emailKhachHang;
        private final List<DatPhongChiTiet> chiTiet;

        public DonTraPhongDanhGia(Long idDatPhong, String maDatPhong, Long idKhachHang,
                                  String tenKhachHang, String emailKhachHang, List<DatPhongChiTiet> chiTiet) {
            this.idDatPhong = idDatPhong;
            this.maDatPhong = maDatPhong;
            this.idKhachHang = idKhachHang;
            this.tenKhachHang = tenKhachHang;
            this.emailKhachHang = emailKhachHang;
            this.chiTiet = chiTiet;
        }

        public Long getIdDatPhong() { return idDatPhong; }
        public String getMaDatPhong() { return maDatPhong; }
        public Long getIdKhachHang() { return idKhachHang; }
        public String getTenKhachHang() { return tenKhachHang; }
        public String getEmailKhachHang() { return emailKhachHang; }
        public List<DatPhongChiTiet> getChiTiet() { return chiTiet; }
    }
    /** Lấy toàn bộ danh sách đánh giá (không lọc). */
    public List<DanhGia> getAll() {
        return search(null, null);
    }

    /** Tìm kiếm đánh giá theo từ khóa (mã phòng, mã đơn, tên/email khách, bình luận) và số sao. */
    public List<DanhGia> search(String tuKhoa, Integer diem) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            StringBuilder hql = new StringBuilder(//Join fetch: laays luôn chi tết đặt phòng + đặt phòng + phòng trong 1 query duy nhất
                    "SELECT d FROM DanhGia d JOIN FETCH d.datPhongChiTiet ct JOIN FETCH ct.datPhong dp JOIN FETCH ct.phong p LEFT JOIN FETCH d.khachHang kh WHERE 1 = 1");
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

    /** Tìm kiếm đánh giá có phân trang theo từ khóa và số sao. */
    public List<DanhGia> search(String tuKhoa, Integer diem, int page, int pageSize) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            StringBuilder hql = new StringBuilder(
                    "SELECT d FROM DanhGia d JOIN FETCH d.datPhongChiTiet ct JOIN FETCH ct.datPhong dp JOIN FETCH ct.phong p LEFT JOIN FETCH d.khachHang kh WHERE 1 = 1");
            appendSearchFilters(hql, tuKhoa, diem); // Dùng chung hàm thêm điều kiện lọc với countSearch
            hql.append(" ORDER BY d.idDanhGia DESC");
            var query = session.createQuery(hql.toString(), DanhGia.class)
                    .setFirstResult(Math.max(0, page - 1) * pageSize)
                    .setMaxResults(pageSize);
            setSearchParameters(query, tuKhoa, diem);
            return query.list();
        }
    }

    /** Đếm tổng số đánh giá khớp điều kiện tìm kiếm để tính tổng số trang (dùng JOIN thường thay vì FETCH). */
    public long countSearch(String tuKhoa, Integer diem) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            StringBuilder hql = new StringBuilder(
                    "SELECT COUNT(d.idDanhGia) FROM DanhGia d JOIN d.datPhongChiTiet ct JOIN ct.datPhong dp JOIN ct.phong p LEFT JOIN d.khachHang kh WHERE 1 = 1");
            appendSearchFilters(hql, tuKhoa, diem);
            var query = session.createQuery(hql.toString(), Long.class);
            setSearchParameters(query, tuKhoa, diem);
            return query.getSingleResult();
        }
    }
    //dùng để nối thêm điều kiện lọc tìm kiếm động vào câu truy vấn HQL
    private void appendSearchFilters(StringBuilder hql, String tuKhoa, Integer diem) {
        if (tuKhoa != null && !tuKhoa.isBlank())
            hql.append(" AND (LOWER(p.maPhong) LIKE :kw OR LOWER(dp.maDatPhong) LIKE :kw OR LOWER(kh.hoTen) LIKE :kw OR LOWER(kh.email) LIKE :kw OR LOWER(d.binhLuan) LIKE :kw)");
        if (diem != null) hql.append(" AND d.diemDanhGia = :diem");
    }
    //Gán giá trị cho các tham số đã khai báo ở hàm trên
    private void setSearchParameters(org.hibernate.query.Query<?> query, String tuKhoa, Integer diem) {
        if (tuKhoa != null && !tuKhoa.isBlank()) query.setParameter("kw", "%" + tuKhoa.trim().toLowerCase() + "%");
        if (diem != null) query.setParameter("diem", diem);
    }


    /** Lấy danh sách tối đa 100 đơn đặt phòng đã trả phòng nhưng vẫn còn ít nhất một phòng chưa đánh giá. */
    public List<DonTraPhongDanhGia> getCheckedOutBookingsForReview() {
        try (Session session = HibernateConfig.getFACTORY().openSession())

        {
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
            if (bookings.isEmpty()) return List.of();//nếu không có đơn nào thì trả về rỗng
            //lấy danh sách ID của các đơn vừa tìm được đề dùng cho tuy vấn tiếp theo
            List<Long> bookingIds = bookings.stream().map(DatPhong::getId).toList();

            //lấy tất cả chi tiết đang ở trạng thái đã trả phòng
            //gom theo ID để dễ tra cứu
            Map<Long, List<DatPhongChiTiet>> detailsByBooking = new LinkedHashMap<>();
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
                detailsByBooking.computeIfAbsent(ct.getDatPhong().getId(), k -> new ArrayList<>()).add(ct);
            }

            //lấy danh sách ID các chi tiết đã ược đánh giá rồi để loại trừ bước sau
            //Dùng set để tra cứu contain() nhanh n thay vì list
            Set<Long> reviewedIds = new LinkedHashSet<>(session.createQuery("""
                            SELECT d.datPhongChiTiet.id FROM DanhGia d
                            WHERE d.datPhongChiTiet.datPhong.id IN :ids
                            """, Long.class).setParameter("ids", bookingIds).getResultList());

            //với mỗi đơn lọc ra các chi tiết chưa đc đánh giá
            //nếu đơn chưa được đánh giá thì thêm vào kết quả trả về
            List<DonTraPhongDanhGia> result = new ArrayList<>();
            for (DatPhong dp : bookings) {
                List<DatPhongChiTiet> unreviewedDetails = detailsByBooking.getOrDefault(dp.getId(), List.of()).stream()
                        .filter(ct -> !reviewedIds.contains(ct.getId())).toList();
                if (!unreviewedDetails.isEmpty()) {
                    result.add(new DonTraPhongDanhGia(
                            dp.getId(), dp.getMaDatPhong(), dp.getKhachHang().getId(),
                            dp.getKhachHang().getHoTen(), dp.getKhachHang().getEmail(), unreviewedDetails));
                }
            }
            return result;
        }
    }
    /** Lưu phản hồi của khách sạn cho một đánh giá (chỉ cho phép phản hồi một lần, tối đa 1.000 ký tự). */
    public void reply(Integer id, String phanHoi) {
        if (id == null) throw new NghiepVuException("Thiếu mã đánh giá.");
        if (phanHoi == null || phanHoi.isBlank() || phanHoi.trim().length() > 1000)
            throw new NghiepVuException("Nội dung phản hồi không được để trống và tối đa 1.000 ký tự.");
        Transaction tx = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            tx = session.beginTransaction();
            DanhGia review = session.find(DanhGia.class, id);
            if (review == null) throw new NghiepVuException("Không tìm thấy đánh giá.");
            //chặn sửa phản hồi cũ, không cho ghi đè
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

    /** Lấy chi tiết một đánh giá theo ID kèm thông tin phòng, đơn đặt và khách hàng. */
    public DanhGia getOne(Integer id) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            List<DanhGia> rs = session.createQuery(
                            "SELECT d FROM DanhGia d JOIN FETCH d.datPhongChiTiet ct JOIN FETCH ct.datPhong JOIN FETCH ct.phong LEFT JOIN FETCH d.khachHang WHERE d.idDanhGia = :id",
                            DanhGia.class)
                    .setParameter("id", id)
                    .list();
            //dùng list() + kiểm tra rỗng
            return rs.isEmpty() ? null : rs.get(0);
        }
    }

    /**
     * Lấy danh sách đánh giá công khai (không bị ẩn) của một phòng.
     *
     * @param includeIdentity {@code true} nếu cần fetch thêm thông tin khách hàng; {@code false} nếu chỉ hiển thị ẩn danh.
     */
    public List<DanhGia> getVisibleByRoom(Long idPhong, boolean includeIdentity) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            String hql = "SELECT d FROM DanhGia d JOIN FETCH d.datPhongChiTiet ct JOIN FETCH ct.datPhong JOIN FETCH ct.phong " +
                    (includeIdentity ? "LEFT JOIN FETCH d.khachHang " : "") +
                    "WHERE ct.phong.id = :id AND (d.biAn IS NULL OR d.biAn = false) " +
                    "ORDER BY d.thoiGianDanhGia DESC, d.idDanhGia DESC";
            return session.createQuery(hql, DanhGia.class).setParameter("id", idPhong).getResultList();
        }
    }

    /** Kiểm tra khách hàng đã từng lưu trú và hoàn tất trả phòng này hay chưa. */
    public boolean coLichSuTraPhong(Long idKhachHang, Long idPhong) {
        if (idKhachHang == null || idPhong == null) return false; // Thiếu dữ liệu đầu vào -> coi như chưa có lịch sử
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
    /** Ẩn hoặc hiện lại một đánh giá; bắt buộc nhập lý do (tối đa 255 ký tự) khi ẩn. */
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
            // Lưu ý: nếu review == null, hàm này âm thầm bỏ qua (không ném lỗi "không tìm thấy").
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw new RuntimeException("Không thể cập nhật trạng thái ẩn đánh giá", e);
        }
    }
    /**
     * Thêm mới đánh giá cho một phòng đã trả.
     * Xác thực khách hàng đã check-out đúng phòng/chi tiết đặt phòng và mỗi chi tiết chỉ được đánh giá 1 lần.
     */
    public void add(DanhGia dg) {
        Transaction tx = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            tx = session.beginTransaction();

            if (dg.getIdKhachHang() == null || (dg.getIdDatPhongChiTiet() == null && dg.getIdPhong() == null))
                throw new NghiepVuException("Thiếu thông tin phòng, chi tiết đặt phòng hoặc khách hàng.");
            if (dg.getDiemDanhGia() == null || dg.getDiemDanhGia() < 1 || dg.getDiemDanhGia() > 5)
                throw new NghiepVuException("Điểm đánh giá phải từ 1 đến 5 sao.");
            if (dg.getBinhLuan() == null || dg.getBinhLuan().isBlank() || dg.getBinhLuan().trim().length() > 1000)
                throw new NghiepVuException("Bình luận không được để trống và tối đa 1.000 ký tự.");

            DatPhongChiTiet detail;
            if (dg.getIdDatPhongChiTiet() != null) {
                detail = session.createQuery("""
                                select ct from DatPhongChiTiet ct
                                join fetch ct.datPhong dp join fetch dp.khachHang join fetch ct.phong
                                where ct.id=:detailId and ct.datPhong.khachHang.id=:customerId
                                  and ct.trangThai in :checkedOutStatuses and ct.thoiGianCheckOut is not null
                                """, DatPhongChiTiet.class)
                        .setParameter("detailId", dg.getIdDatPhongChiTiet())
                        .setParameter("customerId", dg.getIdKhachHang().longValue())
                        .setParameter("checkedOutStatuses", CHECKED_OUT_STATUSES).uniqueResult();
            } else {
                detail = session.createQuery("""
                                select ct from DatPhongChiTiet ct
                                join fetch ct.datPhong dp join fetch dp.khachHang join fetch ct.phong
                                where ct.datPhong.khachHang.id=:customerId and ct.phong.id=:roomId
                                  and ct.trangThai in :checkedOutStatuses and ct.thoiGianCheckOut is not null
                                  and not exists (select d.idDanhGia from DanhGia d where d.datPhongChiTiet.id=ct.id)
                                order by ct.thoiGianCheckOut desc
                                """, DatPhongChiTiet.class)
                        .setParameter("customerId", dg.getIdKhachHang().longValue())
                        .setParameter("roomId", dg.getIdPhong())
                        .setParameter("checkedOutStatuses", CHECKED_OUT_STATUSES)
                        .setMaxResults(1).uniqueResult();
            }
            // Không tìm được chi tiết hợp lệ nào -> khách chưa từng ở/trả phòng này -> không cho đánh giá.
            if (detail == null) throw new NghiepVuException("Chỉ khách đã trả phòng mới được đánh giá phòng này.");

            if (detail.getPhong() == null || (dg.getIdPhong() != null && !detail.getPhong().getId().equals(dg.getIdPhong())))
                throw new NghiepVuException("Phòng không khớp với chi tiết đặt phòng đã chọn.");
            Long existingReview = session.createQuery("select count(d.idDanhGia) from DanhGia d where d.datPhongChiTiet.id=:detailId", Long.class)
                    .setParameter("detailId", detail.getId()).getSingleResult();
            if (existingReview != null && existingReview > 0)
                throw new NghiepVuException("Phòng của đơn này đã được đánh giá.");
            dg.setDatPhongChiTiet(detail);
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
    /** Cập nhật thông tin một đánh giá đã tồn tại. */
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
    /** Xóa một đánh giá theo ID nếu tồn tại. */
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

    // Lấy toàn bộ danh sách phòng, sắp xếp theo mã phòng
    public List<Phong> getAllPhong() {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.createQuery("FROM Phong ORDER BY maPhong", Phong.class).list();
        }
    }
    //Lấy toàn bộ danh sách khách hàng, khách mới tạo tài khoản gần đây lên trước
    public List<KhachHang> getAllKhachHang() {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.createQuery("FROM KhachHang ORDER BY thoiGianTao DESC, id DESC", KhachHang.class).list();
        }
    }
}
