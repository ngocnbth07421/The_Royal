package repository;

import entity.SuDungDichVu;
import entity.DatPhongChiTiet;
import entity.DatPhong;
import entity.DichVu;
import entity.NhiemVuDonPhong;
import entity.MaGiamGia;
import entity.KhachHangMaGiamGia;
import org.hibernate.LockMode;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateConfig;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Set;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.math.BigDecimal;
import java.util.Locale;

/**
 * Repository quản lý lượt sử dụng dịch vụ ({@link SuDungDichVu}) của các đơn đang lưu trú:
 * tra cứu/lọc lịch sử, ghi nhận dịch vụ kèm áp dụng mã giảm giá dịch vụ,
 * tự động sinh nhiệm vụ dọn phòng khi gọi dịch vụ buồng phòng và đồng bộ lại tài chính đơn đặt phòng.
 */
public class SuDungDichVuRepository {

    /** Danh sách biến thể trạng thái "đang lưu trú" (tiếng Việt và mã chuẩn) để lọc nhất quán. */
    private static final List<String> IN_STAY_STATUSES = List.of(
            "Khách đang ở", "Đang ở", "Đang lưu trú", "Khách đang lưu trú",
            "KHACH_DANG_O", "DANG_LUU_TRU", "DANG_O", "KHACH_DANG_LUU_TRU"
    );
    private static final List<String> ACTIVE_CARD_STATUSES = List.of("Hoạt động", "HOAT_DONG");

    /** Lấy danh sách các đơn đặt phòng đang lưu trú để hiển thị trong ô chọn khi thêm dịch vụ. */
    public List<DatPhong> getBookingOptions() {
        // Truyền danh sách trạng thái qua parameter để SQL Server so sánh chuỗi NVARCHAR có dấu chính xác
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.createQuery("""
                    SELECT DISTINCT dp FROM DatPhong dp
                      JOIN FETCH dp.khachHang
                    WHERE trim(dp.trangThai) IN :inStayStatuses
                       OR EXISTS (
                            SELECT ct.id FROM DatPhongChiTiet ct
                            WHERE ct.datPhong = dp
                              AND trim(ct.trangThai) IN :inStayStatuses
                        )
                    ORDER BY dp.id DESC
                    """, DatPhong.class)
                    .setParameter("inStayStatuses", IN_STAY_STATUSES)
                    .getResultList();
        }
    }

    /** Lấy toàn bộ lịch sử sử dụng dịch vụ kèm thông tin dịch vụ, đơn đặt và khách hàng. */
    public List<SuDungDichVu> getAll() {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.createQuery(
                    "SELECT s FROM SuDungDichVu s LEFT JOIN FETCH s.dichVu JOIN FETCH s.datPhong dp JOIN FETCH dp.khachHang ORDER BY s.thoi_gian_su_dung DESC, s.id_su_dung_dich_vu DESC",
                    SuDungDichVu.class
            ).getResultList();
        }
    }

    /** Đếm tổng số bản ghi lịch sử sử dụng dịch vụ khớp bộ lọc (phục vụ phân trang). */
    public long countUsageHistory(String keyword, Long serviceId, String status,
                                  LocalDate fromDate, LocalDate toDate) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            StringBuilder hql = new StringBuilder("select count(s.id_su_dung_dich_vu) from SuDungDichVu s join s.datPhong dp join dp.khachHang kh join s.dichVu dv where 1=1");
            appendUsageFilters(hql, keyword, serviceId, status, fromDate, toDate);
            var query = session.createQuery(hql.toString(), Long.class);
            bindUsageFilters(query, keyword, serviceId, status, fromDate, toDate);
            return query.getSingleResult();
        }
    }

    /**
     * Tìm kiếm và phân trang lịch sử sử dụng dịch vụ theo từ khóa, dịch vụ, trạng thái và khoảng ngày;
     * sau đó truy vấn bổ sung mã phòng hiện tại của từng đơn để hiển thị trên bảng.
     */
    public List<SuDungDichVu> searchUsageHistory(String keyword, Long serviceId, String status,
                                                  LocalDate fromDate, LocalDate toDate,
                                                  int page, int pageSize) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            StringBuilder hql = new StringBuilder("select s from SuDungDichVu s join fetch s.dichVu dv join fetch s.datPhong dp join fetch dp.khachHang kh where 1=1");
            appendUsageFilters(hql, keyword, serviceId, status, fromDate, toDate);
            hql.append(" order by s.thoi_gian_su_dung desc, s.id_su_dung_dich_vu desc");
            var query = session.createQuery(hql.toString(), SuDungDichVu.class);
            bindUsageFilters(query, keyword, serviceId, status, fromDate, toDate);
            List<SuDungDichVu> results = query.setFirstResult(Math.max(0, page - 1) * pageSize)
                    .setMaxResults(pageSize).getResultList();
            if (results.isEmpty()) return results;

            // Nạp gộp mã các phòng đang gắn với từng lượt sử dụng trong 1 truy vấn để tránh N+1
            List<Long> usageIds = results.stream()
                    .map(SuDungDichVu::getId_su_dung_dich_vu)
                    .toList();
            Map<Long, Set<String>> roomCodesByUsage = new LinkedHashMap<>();
            List<Object[]> roomRows = session.createQuery("""
                    SELECT s.id_su_dung_dich_vu, p.maPhong
                    FROM SuDungDichVu s
                      JOIN s.datPhong dp
                      JOIN dp.chiTiet ct
                      JOIN ct.lichSuPhong ls
                      JOIN ls.phong p
                    WHERE ls.ketThucLuc IS NULL AND s.id_su_dung_dich_vu IN :usageIds
                    ORDER BY p.maPhong
                    """, Object[].class)
                    .setParameter("usageIds", usageIds)
                    .getResultList();
            for (Object[] row : roomRows) {
                Long usageId = (Long) row[0];
                String roomCode = (String) row[1];
                roomCodesByUsage.computeIfAbsent(usageId, ignored -> new LinkedHashSet<>()).add(roomCode);
            }
            for (SuDungDichVu usage : results) {
                Set<String> roomCodes = roomCodesByUsage.get(usage.getId_su_dung_dich_vu());
                usage.setPhongHienThi(roomCodes == null || roomCodes.isEmpty()
                        ? "—" : String.join(", ", roomCodes));
            }
            return results;
        }
    }

    /** Nối điều kiện lọc động vào câu HQL lịch sử sử dụng dịch vụ. */
    private void appendUsageFilters(StringBuilder hql, String keyword, Long serviceId, String status,
                                    LocalDate fromDate, LocalDate toDate) {
        if (keyword != null && !keyword.isBlank())
            hql.append(" and (lower(kh.hoTen) like :keyword or lower(kh.soDienThoai) like :keyword or lower(kh.email) like :keyword or lower(dp.maDatPhong) like :keyword or lower(dv.ma_dich_vu) like :keyword or lower(dv.ten_dich_vu) like :keyword)");
        if (serviceId != null) hql.append(" and dv.id_dich_vu=:serviceId");
        if (status != null && !status.isBlank()) hql.append(" and s.trang_thai=:status");
        if (fromDate != null) hql.append(" and s.thoi_gian_su_dung>=:fromDate");
        if (toDate != null) hql.append(" and s.thoi_gian_su_dung<:toDateExclusive");
    }

    /** Gán giá trị tham số tương ứng với các bộ lọc đã nối vào câu HQL. */
    private void bindUsageFilters(org.hibernate.query.Query<?> query, String keyword, Long serviceId,
                                  String status, LocalDate fromDate, LocalDate toDate) {
        if (keyword != null && !keyword.isBlank()) query.setParameter("keyword", "%" + keyword.trim().toLowerCase(java.util.Locale.ROOT) + "%");
        if (serviceId != null) query.setParameter("serviceId", serviceId);
        if (status != null && !status.isBlank()) query.setParameter("status", status);
        if (fromDate != null) query.setParameter("fromDate", fromDate.atStartOfDay());
        if (toDate != null) query.setParameter("toDateExclusive", toDate.plusDays(1).atStartOfDay());
    }

    /** Lấy danh sách lượt sử dụng dịch vụ của một đơn đặt phòng cụ thể, mới nhất trước. */
    public List<SuDungDichVu> getBookingServiceHistory(Long idDatPhong) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.createQuery("""
                    SELECT s FROM SuDungDichVu s
                      JOIN FETCH s.dichVu
                      JOIN FETCH s.datPhong dp
                    WHERE dp.id = :bookingId
                    ORDER BY s.thoi_gian_su_dung DESC
                    """, SuDungDichVu.class)
                    .setParameter("bookingId", idDatPhong)
                    .getResultList();
        }
    }

    /** Tìm một lượt sử dụng dịch vụ theo mã định danh. */
    public SuDungDichVu getOne(Long id) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.find(SuDungDichVu.class, id);
        }
    }

    /** Thêm lượt sử dụng dịch vụ (không áp mã giảm giá và không ràng buộc phòng cụ thể). */
    public void add(SuDungDichVu sddv) {
        add(sddv, null);
    }

    /** Thêm lượt sử dụng dịch vụ có thể kèm mã giảm giá dịch vụ. */
    public void add(SuDungDichVu sddv, String maGiamGiaDichVu) {
        add(sddv, maGiamGiaDichVu, null);
    }

    /**
     * Ghi nhận lượt sử dụng dịch vụ cho đơn đang lưu trú trong một transaction:
     * khóa bi quan đơn đặt phòng, kiểm tra điều kiện lưu trú (và đúng phòng nếu gọi từ sơ đồ phòng),
     * áp mã giảm giá dịch vụ (nếu có), đồng bộ tài chính đơn, và tự tạo/phân công nhiệm vụ dọn phòng nếu là dịch vụ buồng phòng.
     */
    public void add(SuDungDichVu sddv, String maGiamGiaDichVu, Long requiredRoomId) {
        Transaction transaction = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            transaction = session.beginTransaction();
            DatPhong booking = session.createQuery("select dp from DatPhong dp where dp.id=:id", DatPhong.class)
                    .setParameter("id", sddv.getId_dat_phong())
                    .setLockMode("dp", LockMode.PESSIMISTIC_WRITE).uniqueResult();
            DichVu service = session.find(DichVu.class, sddv.getId_dich_vu());
            if (booking == null || service == null) throw new IllegalArgumentException("Đơn đặt phòng hoặc dịch vụ không tồn tại.");
            String inStayHql = requiredRoomId == null
                    ? "select count(ct.id) from DatPhongChiTiet ct where ct.datPhong.id=:booking "
                    + "and (trim(ct.trangThai) in :inStayStatuses or trim(ct.datPhong.trangThai) in :inStayStatuses)"
                    : "select count(distinct ct.id) from LichSuDoiPhong ls join ls.datPhongChiTiet ct "
                    + "where ct.datPhong.id=:booking and ls.phong.id=:room and ls.ketThucLuc is null "
                    + "and (trim(ct.trangThai) in :inStayStatuses or trim(ct.datPhong.trangThai) in :inStayStatuses)";
            var inStayQuery = session.createQuery(inStayHql, Long.class)
                    .setParameter("booking", booking.getId())
                    .setParameter("inStayStatuses", IN_STAY_STATUSES);
            if (requiredRoomId != null) inStayQuery.setParameter("room", requiredRoomId);
            Long inStayRooms = inStayQuery.getSingleResult();
            if (inStayRooms == null || inStayRooms == 0)
                throw new IllegalArgumentException(requiredRoomId == null
                        ? "Chỉ đơn đặt phòng đang lưu trú mới được sử dụng dịch vụ."
                        : "Phòng này không thuộc đơn đang lưu trú. Tải lại sơ đồ phòng để thử lại.");
            sddv.setDatPhong(booking);
            sddv.setDichVu(service);
            boolean cleaningRequest = laDichVuDonPhong(service);
            sddv.setTrang_thai(cleaningRequest ? "CHO_XU_LY" : "DA_HOAN_THANH");
            if (maGiamGiaDichVu != null && !maGiamGiaDichVu.isBlank()) {
                applyServiceCoupon(session, booking, sddv, maGiamGiaDichVu.trim());
            }
            session.persist(sddv);
            // Đồng bộ lại tổng tiền và số tiền còn phải thanh toán của đơn đặt phòng
            TaiChinhDatPhong.dongBo(session, booking.getId());
            // Nếu là dịch vụ dọn phòng thì tự động tạo nhiệm vụ buồng phòng và phân công nhân viên ít việc nhất
            if (cleaningRequest) {
                String detailHql = """
                                select distinct c from DatPhongChiTiet c left join fetch c.lichSuPhong ls left join fetch ls.phong
                                where c.datPhong.id=:booking
                                  and (trim(c.trangThai) in :inStayStatuses or trim(c.datPhong.trangThai) in :inStayStatuses)
                                """ + (requiredRoomId == null ? "" : " and ls.phong.id=:room and ls.ketThucLuc is null") + """
                                 order by c.id
                                """;
                var detailQuery = session.createQuery(detailHql, DatPhongChiTiet.class)
                        .setParameter("booking", booking.getId())
                        .setParameter("inStayStatuses", IN_STAY_STATUSES)
                        .setMaxResults(1);
                if (requiredRoomId != null) detailQuery.setParameter("room", requiredRoomId);
                DatPhongChiTiet detail = detailQuery.uniqueResult();
                if (detail == null) throw new IllegalArgumentException("Không tìm thấy phòng đang lưu trú để tạo nhiệm vụ dọn phòng.");
                NhiemVuDonPhong task = new NhiemVuDonPhong();
                task.setDatPhongChiTiet(detail);
                task.setSuDungDichVu(sddv);
                task.setLoaiNhiemVu("YEU_CAU_DON_PHONG");
                task.setTrangThai("CHO_XU_LY");
                task.setThoiGianYeuCau(LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh")));
                NhiemVuDonPhongRepository.phanCongBuongPhong(session, task);
                session.persist(task);
            }
            transaction.commit();
        } catch (RuntimeException e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw e;
        }
    }

    /**
     * Kiểm tra và áp dụng mã giảm giá phạm vi {@code TIEN_DICH_VU} với khóa bi quan trên mã giảm giá:
     * xác thực hiệu lực, lượt dùng, giới hạn 1 lần/khách, điều kiện đối tượng (tài khoản mới/hạng/cấp riêng),
     * giá trị đơn tối thiểu; chỉ trừ lượt nếu mức giảm của mã cao hơn ưu đãi hạng thành viên.
     */
    private void applyServiceCoupon(Session session, DatPhong booking, SuDungDichVu usage, String code) {
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        MaGiamGia coupon = session.createQuery("""
                        select m from MaGiamGia m left join fetch m.hangThanhVien
                        where lower(m.maGiamGia)=:code
                        """, MaGiamGia.class)
                .setParameter("code", code.toLowerCase(Locale.ROOT))
                .setLockMode("m", LockMode.PESSIMISTIC_WRITE).uniqueResult();
        if (coupon == null) throw new IllegalArgumentException("Không tìm thấy mã giảm giá dịch vụ.");
        if (!"TIEN_DICH_VU".equals(coupon.getPhamViApDung()))
            throw new IllegalArgumentException("Chỉ chọn được mã áp dụng cho tiền dịch vụ.");
        if (!(MaGiamGia.HOAT_DONG.equals(coupon.getTrangThai()) || "HOAT_DONG".equals(coupon.getTrangThai()))
                || coupon.getSoLuotConDung() == null || coupon.getSoLuotConDung() <= 0
                || coupon.getBatDauLuc() == null || coupon.getBatDauLuc().isAfter(now)
                || coupon.getKetThucLuc() == null || !coupon.getKetThucLuc().isAfter(now))
            throw new IllegalArgumentException("Mã giảm giá đã ngưng, hết lượt hoặc ngoài thời gian áp dụng.");

        boolean newAccountMode = Boolean.TRUE.equals(coupon.getYeuCauTaiKhoanMoi());
        boolean unrankedMode = !newAccountMode && Boolean.TRUE.equals(coupon.getChiDanhChoKhachChuaCoHang());
        boolean tierMode = !newAccountMode && !unrankedMode && coupon.getHangThanhVien() != null;
        boolean assignedMode = !newAccountMode && !unrankedMode && !tierMode
                && Boolean.TRUE.equals(coupon.getChiDanhChoKhachDuocCap());
        Long customerId = booking.getKhachHang().getId();
        Long usedInServices = session.createQuery("""
                        select count(s.id_su_dung_dich_vu) from SuDungDichVu s
                        where s.datPhong.khachHang.id=:customer and s.maGiamGia.id=:coupon
                          and s.trang_thai not in ('DA_HUY', 'HUY')
                        """, Long.class)
                .setParameter("customer", customerId).setParameter("coupon", coupon.getId()).getSingleResult();
        Long usedInBookings = session.createQuery("""
                        select count(d.id) from DatPhong d
                        where d.khachHang.id=:customer and d.maGiamGia.id=:coupon
                          and d.trangThai not in :excludedStatuses
                        """, Long.class)
                .setParameter("customer", customerId).setParameter("coupon", coupon.getId())
                .setParameter("excludedStatuses", List.of("Đã hủy", "Không thành công", "Không đến", "DA_HUY", "KHONG_THANH_CONG", "KHONG_DEN"))
                .getSingleResult();
        if ((usedInServices != null && usedInServices > 0) || (usedInBookings != null && usedInBookings > 0))
            throw new IllegalArgumentException("Mỗi khách hàng chỉ được sử dụng mã giảm giá này 1 lần.");
        if (tierMode || unrankedMode) {
            Long cardId = session.createQuery("""
                            select t.id from TheThanhVien t
                            where t.khachHang.id=:customer and t.trangThai in :activeStatuses
                            """, Long.class)
                    .setParameter("customer", customerId)
                    .setParameter("activeStatuses", ACTIVE_CARD_STATUSES)
                    .setMaxResults(1).uniqueResult();
            HangThanhVienRepository.capNhatHangTheoNam(session, cardId);
            Long tierId = session.createQuery("""
                            select h.idHangThanhVien from TheThanhVien t left join t.hangThanhVien h
                            where t.khachHang.id=:customer and t.trangThai in :activeStatuses
                            """, Long.class)
                    .setParameter("customer", customerId)
                    .setParameter("activeStatuses", ACTIVE_CARD_STATUSES)
                    .setMaxResults(1).uniqueResult();
            if (unrankedMode && tierId != null)
                throw new IllegalArgumentException("Mã này chỉ dành cho khách chưa có hạng thành viên.");
            if (tierMode && !coupon.getHangThanhVien().getIdHangThanhVien().equals(tierId))
                throw new IllegalArgumentException("Khách không thuộc hạng thành viên áp dụng mã này.");
        }

        Long grantId = session.createQuery("""
                        select g.id from KhachHangMaGiamGia g
                        where g.khachHang.id=:customer and g.maGiamGia.id=:coupon and g.trangThai=:status
                        """, Long.class)
                .setParameter("customer", customerId).setParameter("coupon", coupon.getId())
                .setParameter("status", KhachHangMaGiamGia.CHO_SU_DUNG).setMaxResults(1).uniqueResult();
        if (assignedMode && grantId == null)
            throw new IllegalArgumentException("Mã này chỉ dành cho khách đã được cấp mã.");
        if (newAccountMode) {
            LocalDate created = booking.getKhachHang().getThoiGianTao() == null
                    ? null : booking.getKhachHang().getThoiGianTao().toLocalDate();
            LocalDate oldestAllowed = now.toLocalDate().minusDays(30);
            if (created == null || created.isBefore(oldestAllowed) || created.isAfter(now.toLocalDate()))
                throw new IllegalArgumentException("Mã này chỉ dành cho tài khoản được tạo trong 30 ngày gần nhất.");
        }

        BigDecimal gross = usage.getThanh_tien() == null ? BigDecimal.ZERO : usage.getThanh_tien();
        BigDecimal priorServiceTotal = session.createQuery("""
                        select coalesce(sum(sd.thanh_tien - coalesce(sd.tien_giam_gia, 0)), 0)
                        from SuDungDichVu sd where sd.datPhong.id=:booking
                        """, BigDecimal.class).setParameter("booking", booking.getId()).getSingleResult();
        BigDecimal orderTotal = booking.getTienPhong().subtract(booking.getGiamGia())
                .add(booking.getPhiDichVu()).add(priorServiceTotal == null ? BigDecimal.ZERO : priorServiceTotal)
                .add(gross).max(BigDecimal.ZERO);
        if (orderTotal.compareTo(coupon.getDonHangToiThieu() == null ? BigDecimal.ZERO : coupon.getDonHangToiThieu()) < 0)
            throw new IllegalArgumentException("Đơn chưa đạt tổng tối thiểu để dùng mã giảm giá.");

        BigDecimal tierDiscount = usage.getTien_giam_gia() == null
                ? BigDecimal.ZERO : usage.getTien_giam_gia().min(gross).max(BigDecimal.ZERO);
        BigDecimal couponDiscount = ("Phần trăm".equals(coupon.getLoaiGiamGia()) || "PHAN_TRAM".equals(coupon.getLoaiGiamGia()))
                ? gross.multiply(coupon.getGiaTri()).divide(new BigDecimal("100"), 0, java.math.RoundingMode.HALF_UP)
                : coupon.getGiaTri();
        if (coupon.getGiaTriToiDa() != null) couponDiscount = couponDiscount.min(coupon.getGiaTriToiDa());
        couponDiscount = couponDiscount.min(gross).max(BigDecimal.ZERO);
        if (couponDiscount.signum() <= 0)
            throw new IllegalArgumentException("Dịch vụ này không còn số tiền để áp dụng giảm giá.");

        // Không cộng dồn ưu đãi hạng thành viên và mã giảm giá; giữ lại mức giảm có lợi hơn cho khách
        if (couponDiscount.compareTo(tierDiscount) <= 0) {
            usage.setTien_giam_gia(tierDiscount);
            return;
        }

        // Trừ lượt sử dụng nguyên tử trong SQL và tự chuyển sang 'Ngưng' nếu dùng hết lượt cuối
        int updated = session.createNativeQuery("""
                        UPDATE dbo.ma_giam_gia
                        SET so_luot_con_dung=so_luot_con_dung-1,
                            trang_thai=CASE WHEN so_luot_con_dung=1 THEN N'Ngưng' ELSE trang_thai END
                        WHERE id_ma_giam_gia=:id AND so_luot_con_dung>0
                          AND trang_thai IN (N'Hoạt động','HOAT_DONG')
                          AND bat_dau_luc<=:now AND ket_thuc_luc>:now
                        """).setParameter("id", coupon.getId()).setParameter("now", now).executeUpdate();
        if (updated != 1) throw new IllegalArgumentException("Mã vừa hết lượt hoặc hết hạn. Hãy chọn mã khác.");
        if (grantId != null) {
            session.createQuery("update KhachHangMaGiamGia g set g.trangThai=:used where g.id=:id")
                    .setParameter("used", KhachHangMaGiamGia.DA_SU_DUNG).setParameter("id", grantId).executeUpdate();
        }
        usage.setTien_giam_gia(couponDiscount);
    }

    /** Nhận diện dịch vụ thuộc nhóm dọn phòng/buồng phòng dựa trên mã, tên hoặc danh mục dịch vụ. */
    private boolean laDichVuDonPhong(DichVu service) {
        String code = service.getMa_dich_vu() == null ? "" : service.getMa_dich_vu().toUpperCase(java.util.Locale.ROOT);
        String name = service.getTen_dich_vu() == null ? "" : service.getTen_dich_vu().toLowerCase(java.util.Locale.ROOT);
        String category = service.getDanh_muc() == null ? "" : service.getDanh_muc().toLowerCase(java.util.Locale.ROOT);
        return code.contains("DON_PHONG") || name.contains("dọn phòng") || name.contains("don phong")
                || category.contains("buồng phòng") || category.contains("buong phong");
    }

    /**
     * Cập nhật lượt sử dụng dịch vụ và đồng bộ lại tài chính của đơn đặt phòng liên quan;
     * không cho phép đổi sang đơn khác nếu lượt dịch vụ đã gắn với nhiệm vụ dọn phòng.
     */
    public void update(SuDungDichVu sddv) {
        Transaction transaction = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            transaction = session.beginTransaction();
            SuDungDichVu managed = session.find(SuDungDichVu.class, sddv.getId_su_dung_dich_vu());
            if (managed == null) throw new IllegalArgumentException("Không tìm thấy lượt sử dụng dịch vụ.");
            Long previousBookingId = managed.getDatPhong().getId();
            if (!previousBookingId.equals(sddv.getId_dat_phong())) {
                Long linkedTasks = session.createQuery("select count(t.idNhiemVu) from NhiemVuDonPhong t where t.suDungDichVu.id_su_dung_dich_vu=:usage", Long.class)
                        .setParameter("usage", sddv.getId_su_dung_dich_vu()).getSingleResult();
                if (linkedTasks > 0) throw new IllegalArgumentException("Không thể chuyển đơn của lượt dịch vụ đã gắn với nhiệm vụ dọn phòng.");
            }
            managed.setDatPhong(session.getReference(DatPhong.class, sddv.getId_dat_phong()));
            DichVu selectedService = session.find(DichVu.class, sddv.getId_dich_vu());
            if (selectedService == null) throw new IllegalArgumentException("Dịch vụ không tồn tại.");
            managed.setDichVu(selectedService);
            managed.setSo_luong(sddv.getSo_luong());
            managed.setThanh_tien(sddv.getThanh_tien());
            managed.setTien_giam_gia(sddv.getTien_giam_gia());
            managed.setThoi_gian_su_dung(sddv.getThoi_gian_su_dung());
            TaiChinhDatPhong.dongBo(session, previousBookingId);
            if (!previousBookingId.equals(sddv.getId_dat_phong()))
                TaiChinhDatPhong.dongBo(session, sddv.getId_dat_phong());
            transaction.commit();
        } catch (RuntimeException e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw e;
        }
    }

    /** Xóa lượt sử dụng dịch vụ và đồng bộ lại tài chính của đơn đặt phòng. */
    public void delete(Long id) {
        Transaction transaction = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            transaction = session.beginTransaction();
            SuDungDichVu sddv = session.find(SuDungDichVu.class, id);
            if (sddv != null) {
                Long bookingId = sddv.getDatPhong().getId();
                session.remove(sddv);
                session.flush();
                TaiChinhDatPhong.dongBo(session, bookingId);
            }
            transaction.commit();
        } catch (RuntimeException e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw e;
        }
    }
}
