package repository;

import entity.*;
import controller.NghiepVuException;
import jakarta.persistence.LockModeType;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateConfig;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Repository trung tâm cho toàn bộ nghiệp vụ đặt phòng khách sạn:
 * tra cứu phòng trống, giữ chỗ tạm 15 phút, tạo đơn đặt phòng, xác nhận, check-in/check-out,
 * đổi phòng, gia hạn, hủy đơn/hoàn tiền và tự động giải phóng đơn quá hạn/không đến.
 */
public class DatPhongRepository {

    /** Trạng thái dat_phong_chi_tiet đang "chiếm" phòng (khớp với trigger trg_dat_phong_chi_tiet_overlap). */
    private static final List<String> TRANG_THAI_CHIEM_PHONG =
            List.of(DatPhongChiTiet.TAM_GIU, DatPhongChiTiet.CHUA_XAC_NHAN, DatPhongChiTiet.DA_XAC_NHAN,
                    DatPhongChiTiet.KHACH_DANG_O, "TAM_GIU", "CHUA_XAC_NHAN", "DA_XAC_NHAN", "KHACH_DANG_O");
    private static final List<String> TRANG_THAI_DA_TRA_PHONG =
            List.of(DatPhongChiTiet.DA_TRA_PHONG, "DA_TRA_PHONG");
    private static final List<String> TRANG_THAI_DANG_LUU_TRU = List.of(
            "Khách đang ở", "Đang ở", "Đang lưu trú", "Khách đang lưu trú",
            "KHACH_DANG_O", "DANG_LUU_TRU", "DANG_O", "KHACH_DANG_LUU_TRU"
    );
    private static final List<String> TRANG_THAI_THE_HOAT_DONG = List.of("Hoạt động", "HOAT_DONG");
    private static final List<String> TRANG_THAI_THANH_TOAN_THANH_CONG = List.of("Thành công", "THANH_CONG");
    private static final List<String> TRANG_THAI_DA_XAC_NHAN = List.of("Đã xác nhận", "DA_XAC_NHAN");

    // ------------------------------------------------------------------ TRA CỨU PHÒNG

    /**
     * Phòng còn trống trong khoảng [nhan, tra): khoảng ngày lấy từ đơn đặt phòng.
     */
    public List<Phong> timPhongTrong(Session s, LocalDate nhan, LocalDate tra,
                                     Long idHangPhong, Long idLoaiGiuong, int soNguoiToiThieu) {
        return timPhongTrong(s, nhan, tra, idHangPhong, idLoaiGiuong, soNguoiToiThieu, null);
    }

    /**
     * Tìm các phòng còn trống trong khoảng [nhan, tra), đáp ứng sức chứa tối thiểu,
     * không trùng đơn đang chiếm phòng, không vướng 2 giờ dọn phòng sau check-out gần nhất
     * và không bị phiên trình duyệt khác giữ chỗ tạm trong bảng {@code giu_cho_phong}.
     */
    public List<Phong> timPhongTrong(Session s, LocalDate nhan, LocalDate tra,
                                     Long idHangPhong, Long idLoaiGiuong, int soNguoiToiThieu,
                                     String sessionToken) {
        StringBuilder hql = new StringBuilder("""
                select p from Phong p
                  join fetch p.tang t
                  join fetch t.toaNha tn
                  join fetch p.loaiPhong lp
                  join fetch lp.hangPhong hp
                  join fetch lp.loaiGiuong lg
                where p.trangThai in :trangThaiDatDuoc
                  and lg.sucChua >= :soNguoi
                  and not exists (
                      select 1 from LichSuDoiPhong ls join ls.datPhongChiTiet d
                      where ls.phong = p and ls.ketThucLuc is null
                        and d.trangThai in :chiemPhong
                        and d.datPhong.thoiGianNhanPhong < :tra
                        and d.datPhong.thoiGianTraPhong > :nhan)
                  and not exists (
                      select cleanLs.idLichSuDoiPhong from LichSuDoiPhong cleanLs join cleanLs.datPhongChiTiet clean
                      where cleanLs.phong = p and cleanLs.ketThucLuc is null and clean.trangThai in :checkedOut
                        and clean.thoiGianCheckOut > :cleaningCutoff)
                """);
        if (idHangPhong != null)  hql.append(" and hp.id = :idHang");
        if (idLoaiGiuong != null) hql.append(" and lg.id = :idGiuong");
        hql.append(" order by lp.giaMoiDem, p.maPhong");

        var q = s.createQuery(hql.toString(), Phong.class)
                // Trạng thái vận hành hiện tại của phòng chỉ là ảnh chụp tức thời; phòng đang giữ/đang ở/cần dọn
                // vẫn có thể đặt cho khoảng ngày khác không giao nhau. Riêng phòng bảo trì luôn không đặt được.
                .setParameter("trangThaiDatDuoc", List.of(Phong.SAN_SANG, Phong.GIU_CHO,
                        Phong.DANG_O, Phong.CAN_DON, "Chờ dọn phòng"))
                .setParameter("soNguoi", soNguoiToiThieu)
                .setParameter("chiemPhong", TRANG_THAI_CHIEM_PHONG)
                .setParameter("checkedOut", TRANG_THAI_DA_TRA_PHONG)
                .setParameter("nhan", nhan.atTime(GIO_NHAN_PHONG))
                .setParameter("tra", tra.atTime(GIO_TRA_PHONG))
                .setParameter("cleaningCutoff", nhan.atTime(GIO_NHAN_PHONG).minusHours(2));
        if (idHangPhong != null)  q.setParameter("idHang", idHangPhong);
        if (idLoaiGiuong != null) q.setParameter("idGiuong", idLoaiGiuong);
        List<Phong> rooms = q.getResultList();
        if (!rooms.isEmpty() && bangGiuChoPhongTonTai(s)) {
            String heldSql = "SELECT DISTINCT id_phong FROM dbo.giu_cho_phong " +
                    "WHERE thoi_gian_het_han > :now AND thoi_gian_nhan < :tra AND thoi_gian_tra > :nhan";
            if (sessionToken != null) heldSql += " AND ma_phien<>:token";
            var heldQuery = s.createNativeQuery(heldSql).setParameter("now", LocalDateTime.now())
                    .setParameter("nhan", nhan.atTime(GIO_NHAN_PHONG)).setParameter("tra", tra.atTime(GIO_TRA_PHONG));
            if (sessionToken != null) heldQuery.setParameter("token", sessionToken);
            List<Long> heldIds = ((List<?>) heldQuery.list()).stream()
                    .filter(Number.class::isInstance).map(Number.class::cast).map(Number::longValue).toList();
            if (!heldIds.isEmpty()) rooms.removeIf(room -> heldIds.contains(room.getId()));
        }
        return rooms;
    }

    /** Lấy danh sách phòng theo tập ID kèm loại phòng, hạng phòng và loại giường. */
    public List<Phong> timPhongTheoDanhSachId(Session s, List<Long> ids) {
        if (ids.isEmpty()) return List.of();
        return s.createQuery("""
                        select p from Phong p
                          join fetch p.loaiPhong lp
                          join fetch lp.hangPhong
                          join fetch lp.loaiGiuong
                        where p.id in :ids order by p.maPhong
                        """, Phong.class)
                .setParameter("ids", ids)
                .getResultList();
    }

    /** Lấy phòng + khóa dòng (UPDLOCK) để 2 người không đặt cùng 1 phòng cùng lúc. */
    public Phong timPhongVaKhoa(Session s, Long idPhong) {
        return s.find(Phong.class, idPhong, LockModeType.PESSIMISTIC_WRITE);
    }

    /** Kiểm tra phòng có bị trùng lịch với đơn đặt phòng nào đang chiếm phòng trong khoảng [nhan, tra) không. */
    public boolean phongBiTrung(Session s, Long idPhong, LocalDate nhan, LocalDate tra) {
        Long dem = s.createQuery("""
                        select count(distinct d.id) from LichSuDoiPhong ls join ls.datPhongChiTiet d
                        where ls.phong.id = :id and ls.ketThucLuc is null and d.trangThai in :chiemPhong
                          and d.datPhong.thoiGianNhanPhong < :tra
                          and d.datPhong.thoiGianTraPhong > :nhan
                        """, Long.class)
                .setParameter("id", idPhong)
                .setParameter("chiemPhong", TRANG_THAI_CHIEM_PHONG)
                .setParameter("nhan", nhan.atTime(GIO_NHAN_PHONG))
                .setParameter("tra", tra.atTime(GIO_TRA_PHONG))
                .getSingleResult();
        return dem > 0;
    }

    /** Đảm bảo khoảng đệm 2 giờ dọn phòng sau lần check-out thực tế gần nhất trước giờ nhận phòng mới. */
    private boolean phongDangTrongThoiGianDon(Session s, Long idPhong, LocalDateTime checkIn) {
        if (idPhong == null || checkIn == null) return false;
        Long recentCheckout = s.createQuery("""
                        select count(distinct c.id) from LichSuDoiPhong ls join ls.datPhongChiTiet c
                        where ls.phong.id=:room and ls.ketThucLuc is null and c.trangThai in :checkedOut
                          and c.thoiGianCheckOut > :cutoff and c.thoiGianCheckOut <= :checkIn
                        """, Long.class)
                .setParameter("room", idPhong)
                .setParameter("checkedOut", TRANG_THAI_DA_TRA_PHONG)
                .setParameter("cutoff", checkIn.minusHours(2))
                .setParameter("checkIn", checkIn)
                .getSingleResult();
        return recentCheckout != null && recentCheckout > 0;
    }

    public List<HangPhong> layHangPhong(Session s) {
        return s.createQuery("from HangPhong h order by h.id", HangPhong.class).getResultList();
    }

    public List<LoaiGiuong> layLoaiGiuong(Session s) {
        return s.createQuery("from LoaiGiuong g order by g.sucChua, g.id", LoaiGiuong.class).getResultList();
    }

    // ------------------------------------------------------------------ KHÁCH HÀNG (chỉ để chọn khi đặt)

    /** Tìm tối đa 50 khách hàng đang hoạt động theo tên hoặc số điện thoại để chọn khi tạo đơn. */
    public List<KhachHang> timKhachHang(Session s, String tuKhoa) {
        boolean coLoc = tuKhoa != null && !tuKhoa.isBlank();
        String hql = "select k from KhachHang k left join fetch k.nguoiDung nd where (nd is null or nd.trangThai in :activeStatuses)"
                + (coLoc ? " and (lower(k.hoTen) like :kw or k.soDienThoai like :kw)" : "")
                + " order by k.thoiGianTao desc, k.id desc";
        var q = s.createQuery(hql, KhachHang.class)
                .setParameter("activeStatuses", List.of("HOAT_DONG", "Hoạt động"));
        if (coLoc) q.setParameter("kw", "%" + tuKhoa.trim().toLowerCase() + "%");
        return q.setMaxResults(50).getResultList();
    }

    // ------------------------------------------------------------------ HẠNG THÀNH VIÊN

    /** % giảm giá phòng theo hạng thẻ thành viên đang hoạt động của khách (0 nếu không có thẻ). */
    public int phanTramGiamHangThanhVien(Session s, Long idKhachHang) {
        Long cardId = s.createQuery("select t.id from TheThanhVien t where t.khachHang.id=:id and t.trangThai in :activeStatuses", Long.class)
                .setParameter("id", idKhachHang)
                .setParameter("activeStatuses", TRANG_THAI_THE_HOAT_DONG)
                .setMaxResults(1).uniqueResult();
        HangThanhVienRepository.capNhatHangTheoNam(s, cardId);
        List<?> rs = s.createNativeQuery("""
                        SELECT h.phan_tram_giam_gia_phong
                        FROM the_thanh_vien t
                        JOIN hang_thanh_vien h ON h.id_hang_thanh_vien = t.id_hang_thanh_vien
                        WHERE t.id_khach_hang = :id AND t.trang_thai IN (N'Hoạt động', 'HOAT_DONG')
                        """)
                .setParameter("id", idKhachHang)
                .getResultList();
        return rs.isEmpty() ? 0 : ((Number) rs.get(0)).intValue();
    }

    // ------------------------------------------------------------------ ĐẶT PHÒNG

    /** Sinh mã dạng DP2026001, DP2026002... (cùng format seed data). UNIQUE trong DB là chốt chặn cuối. */
    public String sinhMaDatPhong(Session s) {
        String tienTo = "DP" + LocalDate.now().getYear();
        List<String> rs = s.createQuery("""
                        select d.maDatPhong from DatPhong d where d.maDatPhong like :p
                        order by length(d.maDatPhong) desc, d.maDatPhong desc
                        """, String.class)
                .setParameter("p", tienTo + "%")
                .setMaxResults(1)
                .getResultList();
        int tiepTheo = rs.isEmpty() ? 1 : Integer.parseInt(rs.get(0).substring(tienTo.length())) + 1;
        return tienTo + String.format("%03d", tiepTheo);
    }

    /** Lưu đơn đặt phòng và ghi nhận bản ghi khởi tạo đầu tiên vào {@link LichSuDatPhong}. */
    public void luuDatPhong(Session s, DatPhong dp) {
        s.persist(dp);
        s.flush();
        LichSuDatPhong history = new LichSuDatPhong();
        history.setDatPhong(dp);
        history.setThoiGianDatPhong(LocalDateTime.now());
        history.setGhiChu("Đơn đặt phòng được tạo");
        s.persist(history);
    }

    // ------------------------------------------------------------------ TRA CỨU ĐẶT PHÒNG

    /** Tất cả điều kiện đều tùy chọn (null = bỏ qua). Lọc ngày theo ngày nhận phòng. */
    public List<DatPhong> timKiem(Session s, String maDatPhong, String tuKhoaKhach, String trangThai,
                                  LocalDate tuNgay, LocalDate denNgay) {
        StringBuilder hql = new StringBuilder(
                "select distinct d from DatPhong d join fetch d.khachHang k left join fetch d.chiTiet c left join fetch c.lichSuPhong ls left join fetch ls.phong where 1 = 1");
        if (maDatPhong != null)  hql.append(" and lower(d.maDatPhong) like :ma");
        if (tuKhoaKhach != null) hql.append(" and (lower(k.hoTen) like :kh or k.soDienThoai like :kh)");
        boolean waitingForStaff = "CHO_XAC_NHAN".equals(trangThai);
        boolean waitingForDeposit = "CHUA_XAC_NHAN".equals(trangThai);
        boolean guestCancelled = "KHACH_HUY".equals(trangThai);
        boolean hotelCancelled = "KHACH_SAN_HUY".equals(trangThai);
        if (waitingForStaff) {
            hql.append(" and d.tienCoc >= round(d.tienPhong * 0.30, 0) and exists (select 1 from DatPhongChiTiet ct where ct.datPhong = d and ct.trangThai in :pendingStatuses)");
        } else if (waitingForDeposit) {
            hql.append(" and d.tienCoc < round(d.tienPhong * 0.30, 0) and exists (select 1 from DatPhongChiTiet ct where ct.datPhong = d and ct.trangThai in :pendingStatuses)");
        } else if (guestCancelled) {
            hql.append(" and exists (select 1 from DatPhongChiTiet ct where ct.datPhong = d and trim(ct.trangThai) = :tt)");
            hql.append(" and not exists (select 1 from LichSuDatPhong ls where ls.idDatPhong = d.id and ls.ghiChu like :hotelCancelPrefix)");
        } else if (hotelCancelled) {
            hql.append(" and exists (select 1 from DatPhongChiTiet ct where ct.datPhong = d and trim(ct.trangThai) = :tt)");
            hql.append(" and exists (select 1 from LichSuDatPhong ls where ls.idDatPhong = d.id and ls.ghiChu like :hotelCancelPrefix)");
        } else if (trangThai != null) {
            hql.append(" and exists (select 1 from DatPhongChiTiet ct where ct.datPhong = d and trim(ct.trangThai) = :tt)");
        }
        if (tuNgay != null)      hql.append(" and d.thoiGianNhanPhong >= :tu");
        if (denNgay != null)     hql.append(" and d.thoiGianNhanPhong < :den");
        hql.append(" order by d.id desc");

        var q = s.createQuery(hql.toString(), DatPhong.class);
        if (maDatPhong != null)  q.setParameter("ma", "%" + maDatPhong.toLowerCase() + "%");
        if (tuKhoaKhach != null) q.setParameter("kh", "%" + tuKhoaKhach.toLowerCase() + "%");
        if (waitingForStaff || waitingForDeposit) q.setParameter("pendingStatuses", List.of(DatPhongChiTiet.CHUA_XAC_NHAN,
                DatPhongChiTiet.TAM_GIU, "CHUA_XAC_NHAN", "TAM_GIU", "Chờ cọc", "CHO_COC"));
        else if (guestCancelled || hotelCancelled) {
            q.setParameter("tt", DatPhong.DA_HUY);
            q.setParameter("hotelCancelPrefix", "[Khách sạn hủy]%");
        }
        else if (trangThai != null) q.setParameter("tt", chuanHoaTrangThai(trangThai));
        if (tuNgay != null)      q.setParameter("tu", tuNgay.atStartOfDay());
        if (denNgay != null)     q.setParameter("den", denNgay.plusDays(1).atStartOfDay());
        List<DatPhong> results = q.getResultList();
        for (DatPhong dp : results) deduplicateDetails(s, dp);
        return results;
    }

    /** Loại bỏ trùng lặp phần tử {@code chiTiet} phát sinh do nhiều LEFT JOIN FETCH (chiTiet -> lichSuPhong -> phong). */
    private void deduplicateDetails(Session s, DatPhong dp) {
        if (dp == null || dp.getChiTiet() == null || dp.getChiTiet().size() <= 1) return;
        Map<Long, DatPhongChiTiet> unique = new LinkedHashMap<>();
        for (DatPhongChiTiet ct : dp.getChiTiet()) {
            if (ct != null && ct.getId() != null) unique.putIfAbsent(ct.getId(), ct);
        }
        s.evict(dp);
        dp.setChiTiet(new ArrayList<>(unique.values()));
    }

    /** Quy đổi mã trạng thái từ bộ lọc UI/mã cũ sang chuỗi trạng thái chuẩn lưu trong DB. */
    private String chuanHoaTrangThai(String tt) {
        if (tt == null) return null;
        return switch (tt) {
            case "CHO_COC" -> DatPhong.CHUA_XAC_NHAN;
            case "TAM_GIU" -> DatPhong.TAM_GIU;
            case "CHUA_XAC_NHAN" -> DatPhong.CHUA_XAC_NHAN;
            case "CHO_XAC_NHAN" -> "CHO_XAC_NHAN";
            case "DA_XAC_NHAN" -> DatPhong.DA_XAC_NHAN;
            case "DANG_LUU_TRU", "KHACH_DANG_O" -> DatPhong.KHACH_DANG_O;
            case "DA_TRA_PHONG" -> DatPhong.DA_TRA_PHONG;
            case "KHACH_HUY", "KHACH_SAN_HUY", "DA_HUY" -> DatPhong.DA_HUY;
            case "TU_HUY", "KHONG_DEN" -> DatPhong.KHONG_DEN;
            case "KHONG_THANH_CONG" -> DatPhong.KHONG_THANH_CONG;
            default -> tt;
        };
    }

    /** Đơn + khách + các phòng (kèm loại phòng) - fetch hết để JSP dùng được sau khi Session đóng. */
    public DatPhong timTheoIdDayDu(Session s, Long id) {
        List<DatPhong> rs = s.createQuery("""
                        select distinct d from DatPhong d
                          join fetch d.khachHang
                          left join fetch d.chiTiet c
                          left join fetch c.lichSuPhong ls
                          left join fetch ls.phong p
                          left join fetch p.loaiPhong
                        where d.id = :id
                        """, DatPhong.class)
                .setParameter("id", id)
                .getResultList();
        if (rs.isEmpty()) return null;
        DatPhong dp = rs.get(0);
        deduplicateDetails(s, dp);
        return dp;
    }

    // ------------------------------------------------------------------ HỦY PHÒNG

    /** Khóa bi quan ({@code PESSIMISTIC_WRITE}) bản ghi {@link DatPhong} trước khi cập nhật trạng thái/tài chính. */
    public DatPhong timVaKhoaDatPhong(Session s, Long id) {
        return s.find(DatPhong.class, id, LockModeType.PESSIMISTIC_WRITE);
    }

    public void danhDauHuyChiTiet(Session s, Long idDatPhong) {
        s.createQuery("update DatPhongChiTiet c set c.trangThai = :tt where c.datPhong.id = :id")
                .setParameter("tt", DatPhongChiTiet.DA_HUY)
                .setParameter("id", idDatPhong)
                .executeUpdate();
    }

    public void luuLichSuHuy(Session s, LichSuDatPhong ls) { s.persist(ls); }

    public LichSuDatPhong timLichSuHuy(Session s, Long idDatPhong) {
        List<LichSuDatPhong> rs = s.createQuery("""
                        from LichSuDatPhong l
                        where l.idDatPhong = :id
                          and l.datPhong.trangThai in ('Đã hủy', 'DA_HUY')
                        """, LichSuDatPhong.class)
                .setParameter("id", idDatPhong)
                .getResultList();
        return rs.isEmpty() ? null : rs.get(0);
    }

    // ------------------------------------------------------------------ NGHIỆP VỤ ĐẶT PHÒNG
    static final BigDecimal TY_LE_COC = new BigDecimal("0.30");
    static final int THOI_GIAN_GIU_PHONG_PHUT = 30;
    private static final int THOI_GIAN_TAM_GIU_PHONG_PHUT = 15;
    static final LocalTime  GIO_NHAN_PHONG = LocalTime.of(14, 0);
    static final LocalTime  GIO_TRA_PHONG  = LocalTime.of(12, 0);
    static final int HOAN_DAY_DU_TRUOC_GIO = 48;
    static final int HOAN_MOT_NUA_TRUOC_GIO = 24;

    public List<Phong> traCuuPhongTrong(LocalDate nhan, LocalDate tra, Long idHangPhong,
                                        Long idLoaiGiuong, int soNguoi) {
        return traCuuPhongTrong(nhan, tra, idHangPhong, idLoaiGiuong, soNguoi, null);
    }

    /**
     * Tra cứu phòng trống (mở session riêng): kiểm tra khoảng ngày, giải phóng giữ chỗ/đơn quá hạn
     * và cập nhật đơn không đến trước khi truy vấn.
     */
    public List<Phong> traCuuPhongTrong(LocalDate nhan, LocalDate tra, Long idHangPhong,
                                        Long idLoaiGiuong, int soNguoi, String sessionToken) {
        kiemTraKhoangNgay(nhan, tra);
        if (soNguoi < 1) throw new NghiepVuException("Số người phải >= 1.");
        giaiPhongDatChoHetHan();
        capNhatDonKhongDen();
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return timPhongTrong(s, nhan, tra, idHangPhong, idLoaiGiuong, soNguoi, sessionToken);
        }
    }

    public List<HangPhong> layHangPhong() {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return layHangPhong(s);
        }
    }

    public List<LoaiGiuong> layLoaiGiuong() {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return layLoaiGiuong(s);
        }
    }

    public List<KhachHang> timKhachHang(String tuKhoa) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return timKhachHang(s, tuKhoa);
        }
    }

    public List<Phong> layPhongDeDat(List<Long> ids) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return timPhongTheoDanhSachId(s, ids);
        }
    }

    public boolean phongDatDuoc(Long idPhong, LocalDate nhan, LocalDate tra) {
        return phongDatDuoc(idPhong, nhan, tra, null);
    }

    /** Kiểm tra nhanh một phòng có đặt được trong khoảng [nhan, tra) (không bảo trì, không trùng lịch, không bị phiên khác giữ). */
    public boolean phongDatDuoc(Long idPhong, LocalDate nhan, LocalDate tra, String maPhienGiuCho) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Phong phong = s.find(Phong.class, idPhong);
            if (phong == null || phong.getLoaiPhong() == null || Phong.BAO_TRI.equals(phong.getTrangThai())
                    || phongBiTrung(s, idPhong, nhan, tra)
                    || phongDangTrongThoiGianDon(s, idPhong, nhan.atTime(GIO_NHAN_PHONG))) return false;
            if (!bangGiuChoPhongTonTai(s))
                throw new NghiepVuException("Cơ sở dữ liệu chưa có bảng giữ phòng. Hãy chạy src/main/resources/the_royal_sqlserver.sql rồi thử lại.");
            String sql = "SELECT COUNT(*) FROM dbo.giu_cho_phong WHERE id_phong=:room AND thoi_gian_het_han>:now AND thoi_gian_nhan<:checkout AND thoi_gian_tra>:checkin";
            if (maPhienGiuCho != null) sql += " AND ma_phien<>:token";
            var query = s.createNativeQuery(sql).setParameter("room", idPhong).setParameter("now", LocalDateTime.now())
                    .setParameter("checkin", nhan.atStartOfDay()).setParameter("checkout", tra.atStartOfDay());
            if (maPhienGiuCho != null) query.setParameter("token", maPhienGiuCho);
            return ((Number) query.getSingleResult()).longValue() == 0;
        }
    }

    /** Tạo bản ghi giữ chỗ tạm 15 phút trong {@code giu_cho_phong} (khóa phòng theo thứ tự ID tăng dần để tránh deadlock). */
    public LocalDateTime taoGiuChoPhong(String sessionToken, List<Long> roomIds, LocalDate checkIn, LocalDate checkOut) {
        if (sessionToken == null || sessionToken.isBlank()) throw new NghiepVuException("Phiên giữ phòng không hợp lệ.");
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Transaction tx = null;
            try {
            tx = s.beginTransaction();
            if (!bangGiuChoPhongTonTai(s))
                throw new NghiepVuException("Cơ sở dữ liệu chưa có bảng giữ phòng. Hãy chạy src/main/resources/the_royal_sqlserver.sql rồi thử lại.");
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime expires = now.plusMinutes(THOI_GIAN_TAM_GIU_PHONG_PHUT);
            s.createNativeQuery("DELETE FROM dbo.giu_cho_phong WHERE thoi_gian_het_han<=:now OR ma_phien=:token")
                    .setParameter("now", now).setParameter("token", sessionToken).executeUpdate();
            for (Long roomId : roomIds.stream().distinct().sorted().toList()) {
                Phong room = timPhongVaKhoa(s, roomId);
                if (room == null) throw new NghiepVuException("Phòng không tồn tại hoặc đã bị gỡ khỏi hệ thống.");
                if (room.getLoaiPhong() == null || Phong.BAO_TRI.equals(room.getTrangThai()))
                throw new NghiepVuException("Phòng " + room.getMaPhong() + " chưa phân loại hoặc đang bảo trì nên không thể đặt.");
                if (phongBiTrung(s, roomId, checkIn, checkOut)) throw new NghiepVuException("Phòng đã được đặt trong khoảng ngày này.");
                if (phongDangTrongThoiGianDon(s, roomId, checkIn.atTime(GIO_NHAN_PHONG)))
                    throw new NghiepVuException("Phòng cần tối thiểu 2 giờ để dọn sau khi khách trước trả phòng.");
                Number conflicts = (Number) s.createNativeQuery("""
                        SELECT COUNT(*) FROM dbo.giu_cho_phong
                        WHERE id_phong=:room AND thoi_gian_het_han>:now
                          AND thoi_gian_nhan<:checkout AND thoi_gian_tra>:checkin
                        """).setParameter("room", roomId).setParameter("now", now)
                    .setParameter("checkin", checkIn.atTime(GIO_NHAN_PHONG)).setParameter("checkout", checkOut.atTime(GIO_TRA_PHONG)).getSingleResult();
                if (conflicts.longValue() > 0) throw new NghiepVuException("Phòng đã được đặt. Vui lòng thử lại.");
                s.createNativeQuery("INSERT INTO dbo.giu_cho_phong(ma_phien,id_phong,thoi_gian_nhan,thoi_gian_tra,thoi_gian_het_han) VALUES (:token,:room,:checkin,:checkout,:expires)")
                        .setParameter("token", sessionToken).setParameter("room", roomId)
                        .setParameter("checkin", checkIn.atStartOfDay()).setParameter("checkout", checkOut.atStartOfDay())
                        .setParameter("expires", expires).executeUpdate();
            }
            tx.commit();
            return expires;
            } catch (RuntimeException e) {
                if (tx != null && tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }

    /** Hủy giữ chỗ tạm thuộc một phiên trình duyệt (toàn bộ hoặc theo một phòng cụ thể). */
    public void huyGiuChoPhong(String sessionToken, Long roomId) {
        if (sessionToken == null || sessionToken.isBlank()) return;
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            if (!bangGiuChoPhongTonTai(s)) return;
            Transaction tx = s.beginTransaction();
            var query = s.createNativeQuery("DELETE FROM dbo.giu_cho_phong WHERE ma_phien=:token")
                    .setParameter("token", sessionToken);
            if (roomId != null) {
                query = s.createNativeQuery("DELETE FROM dbo.giu_cho_phong WHERE ma_phien=:token AND id_phong=:room")
                        .setParameter("token", sessionToken).setParameter("room", roomId);
            }
            query.executeUpdate();
            tx.commit();
        }
    }

    /** Xóa các bản ghi giữ chỗ tạm 15 phút đã quá hạn trước khi hiển thị sơ đồ phòng. */
    public int giaiPhongGiuChoHetHan() {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            if (!bangGiuChoPhongTonTai(s)) return 0;
            Transaction tx = s.beginTransaction();
            try {
                int removed = s.createNativeQuery("DELETE FROM dbo.giu_cho_phong WHERE thoi_gian_het_han<=:now")
                        .setParameter("now", LocalDateTime.now()).executeUpdate();
                tx.commit();
                return removed;
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }

    /** Lấy tập ID phòng đang được giữ chỗ tạm còn hiệu lực của phiên trình duyệt hiện tại. */
    public Set<Long> layPhongGiuChoTheoPhien(String sessionToken) {
        if (sessionToken == null || sessionToken.isBlank()) return Set.of();
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            if (!bangGiuChoPhongTonTai(s)) return Set.of();
            List<?> rows = s.createNativeQuery("SELECT DISTINCT id_phong FROM dbo.giu_cho_phong WHERE ma_phien=:token AND thoi_gian_het_han>:now")
                    .setParameter("token", sessionToken).setParameter("now", LocalDateTime.now()).list();
            Set<Long> roomIds = new HashSet<>();
            for (Object row : rows) if (row instanceof Number id) roomIds.add(id.longValue());
            return roomIds;
        }
    }

    /**
     * Tạo đơn đặt phòng mới trong một giao dịch nguyên tử:
     * kiểm tra đầu vào, giải phóng đơn hết hạn, xác nhận giữ chỗ 15 phút (nếu có),
     * khóa phòng, tính tiền phòng/phụ thu/giảm giá hạng thẻ, lưu chi tiết, lịch sử phòng và danh sách khách lưu trú.
     */
    public DatPhong datPhong(YeuCauDatPhong yc) {
        kiemTraYeuCau(yc);
        Transaction tx = null;
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            tx = s.beginTransaction();
            giaiPhongDatChoHetHan(s);
            if (yc.maPhienGiuCho() != null) {
                if (!bangGiuChoPhongTonTai(s))
                    throw new NghiepVuException("Cơ sở dữ liệu chưa có bảng giữ phòng. Hãy chạy src/main/resources/the_royal_sqlserver.sql rồi thử lại.");
                for (PhongYeuCau room : yc.phongs()) {
                    Number held = (Number) s.createNativeQuery("""
                            SELECT COUNT(*) FROM dbo.giu_cho_phong
                            WHERE ma_phien=:token AND id_phong=:room AND thoi_gian_het_han>:now
                              AND thoi_gian_nhan=:checkin AND thoi_gian_tra=:checkout
                            """).setParameter("token", yc.maPhienGiuCho()).setParameter("room", room.idPhong())
                            .setParameter("now", LocalDateTime.now()).setParameter("checkin", yc.ngayNhan().atStartOfDay())
                            .setParameter("checkout", yc.ngayTra().atStartOfDay()).getSingleResult();
                    if (held.longValue() == 0) throw new NghiepVuException("Thời gian giữ phòng 15 phút đã hết. Vui lòng chọn phòng lại.");
                }
            }
            DatPhong dp = thucHienDatPhong(s, yc);
            if (yc.maPhienGiuCho() != null) s.createNativeQuery("DELETE FROM dbo.giu_cho_phong WHERE ma_phien=:token")
                    .setParameter("token", yc.maPhienGiuCho()).executeUpdate();
            tx.commit();
            return dp;
        } catch (NghiepVuException e) {
            rollbackDatPhongSafely(tx, e);
            throw e;
        } catch (RuntimeException e) {
            rollbackDatPhongSafely(tx, e);
            RuntimeException translated = chuyenLoiTrigger(e);
            if (translated != e) translated.addSuppressed(e);
            throw translated;
        }
    }

    /** Rollback an toàn để lỗi rollback không che mất lỗi DB/nghiệp vụ gốc làm thất bại thao tác đặt phòng. */
    private void rollbackDatPhongSafely(Transaction tx, RuntimeException original) {
        if (tx == null || !tx.isActive()) return;
        try {
            tx.rollback();
        } catch (RuntimeException rollbackError) {
            original.addSuppressed(rollbackError);
        }
    }

    /** Thực thi lõi nghiệp vụ tạo đơn đặt phòng bên trong transaction đang mở. */
    private DatPhong thucHienDatPhong(Session s, YeuCauDatPhong yc) {
        // Kiểm tra lại mốc 14:00 sau khi mở transaction để tránh race condition sát giờ nhận phòng.
        kiemTraKhoangNgay(yc.ngayNhan(), yc.ngayTra());
        KhachHang kh = yc.idKhachHang() == null ? taoKhachHangMoi(s, yc) : s.find(KhachHang.class, yc.idKhachHang());
        if (kh == null || ("BI_KHOA".equals(kh.getTrangThai()) || "Bị khóa".equals(kh.getTrangThai())))
            throw new NghiepVuException("Khách hàng không tồn tại hoặc đang bị khóa.");

        int soDem = (int) ChronoUnit.DAYS.between(yc.ngayNhan(), yc.ngayTra());

        DatPhong dp = new DatPhong();
        dp.setKhachHang(kh);
        dp.setThoiGianNhanPhong(yc.ngayNhan().atTime(GIO_NHAN_PHONG));
        dp.setThoiGianTraPhong(yc.ngayTra().atTime(GIO_TRA_PHONG));
        dp.setSoDem(soDem);

        BigDecimal tienPhong = BigDecimal.ZERO;
        BigDecimal phuThuTreEm = BigDecimal.ZERO;
        List<PhongYeuCau> dsPhong = yc.phongs().stream()
                .sorted(Comparator.comparing(PhongYeuCau::idPhong)).toList();
        boolean coKhachDu18Tuoi = false;
        for (PhongYeuCau pyc : dsPhong) {
            Phong p = timPhongVaKhoa(s, pyc.idPhong());
            if (p == null) throw new NghiepVuException("Phòng id=" + pyc.idPhong() + " không tồn tại.");
            if (Phong.BAO_TRI.equals(p.getTrangThai()))
                throw new NghiepVuException("Phòng " + p.getMaPhong() + " đang bảo trì.");

            if (p.getLoaiPhong() == null)
                throw new NghiepVuException("Phòng " + p.getMaPhong() + " chưa được phân loại nên chưa thể đặt.");
            int sucChua = p.getLoaiPhong().getLoaiGiuong().getSucChuaNguoiLon();
            if (pyc.soTreEmDuoi6() + pyc.soTreEmTu6Tuoi() > 2)
                throw new NghiepVuException("Mỗi phòng chỉ nhận tối đa 2 trẻ em dưới 12 tuổi.");
            int tongKhach = pyc.soNguoiLon() + pyc.soTreEmDuoi6() + pyc.soTreEmTu6Tuoi();
            if (pyc.soNguoiLon() > sucChua || tongKhach > sucChua + 2)
                throw new NghiepVuException("Phòng " + p.getMaPhong() + " cho tối đa " + sucChua
                        + " người lớn và thêm không quá 2 trẻ em (tổng tối đa " + (sucChua + 2) + " khách).");
            LocalDate ngayNhan = yc.ngayNhan();
            List<KhachLuuTruYeuCau> khach = pyc.khachLuuTru();
            int treDuoi6ThucTe = 0;
            int tre6Den11ThucTe = 0;
            int nguoiTu12ThucTe = 0;
            for (int i = 0; i < khach.size(); i++) {
                KhachLuuTruYeuCau guest = khach.get(i);
                int tuoi = Period.between(guest.ngaySinh(), ngayNhan).getYears();
                String loaiGiayTo = guest.loaiGiayTo();
                if (tuoi >= 18) coKhachDu18Tuoi = true;
                if (tuoi >= 14 && !"CCCD".equals(loaiGiayTo))
                    throw new NghiepVuException("Khách từ đủ 14 tuổi phải chọn CCCD.");
                if ("Không có".equals(loaiGiayTo)) {
                    if (tuoi >= 14) throw new NghiepVuException("Chỉ khách dưới 14 tuổi mới được chọn 'Không có' giấy tờ.");
                } else if (guest.soGiayTo() == null || guest.soGiayTo().isBlank()) {
                    throw new NghiepVuException("Vui lòng nhập số giấy tờ.");
                } else {
                    String soGt = guest.soGiayTo().trim();
                    if ("CCCD".equals(loaiGiayTo) && !soGt.matches("^\\d{12}$"))
                        throw new NghiepVuException("Số CCCD phải gồm đúng 12 chữ số.");
                    if ("Hộ chiếu".equals(loaiGiayTo) && !soGt.matches("^[A-Za-z]\\d{8}$"))
                        throw new NghiepVuException("Số hộ chiếu phải bắt đầu bằng 1 chữ cái và tiếp theo là 8 chữ số.");
                }
                if ("Khác".equals(loaiGiayTo) && (guest.moTaGiayTo() == null || guest.moTaGiayTo().isBlank()))
                    throw new NghiepVuException("Vui lòng ghi rõ tên giấy tờ khi chọn 'Khác'.");
                if (tongKhach == 1 && tuoi < 18)
                    throw new NghiepVuException("Khách đặt phòng một mình phải đủ 18 tuổi tính đến ngày nhận phòng.");
                if (tuoi < 6) treDuoi6ThucTe++;
                else if (tuoi < 12) tre6Den11ThucTe++;
                else nguoiTu12ThucTe++;
                boolean dungNhom = i < pyc.soNguoiLon() ? tuoi >= 12
                        : i < pyc.soNguoiLon() + pyc.soTreEmDuoi6() ? tuoi < 6
                        : tuoi >= 6 && tuoi < 12;
                if (!dungNhom)
                    throw new NghiepVuException("Ngày sinh không khớp nhóm tuổi. Khách đi một mình phải đủ 18 tuổi; nếu có người đi cùng, khách từ 12 tuổi kê khai là người lớn.");
            }
            if (treDuoi6ThucTe != pyc.soTreEmDuoi6() || tre6Den11ThucTe != pyc.soTreEmTu6Tuoi())
                throw new NghiepVuException("Số lượng người lớn và trẻ em chưa khớp với ngày sinh đã kê khai.");
            if (nguoiTu12ThucTe > sucChua)
                throw new NghiepVuException("Phòng " + p.getMaPhong() + " chỉ nhận tối đa " + sucChua + " người từ 12 tuổi trở lên theo loại giường.");
            if (phongBiTrung(s, p.getId(), yc.ngayNhan(), yc.ngayTra()))
                throw new NghiepVuException("Phòng " + p.getMaPhong() + " đã có người đặt trong khoảng thời gian này.");

            DatPhongChiTiet ct = new DatPhongChiTiet();
            ct.setDatPhong(dp);
            ct.setPhong(p);
            ct.setSoNguoiLon(pyc.soNguoiLon());
            ct.setSoTreEmDuoi6(pyc.soTreEmDuoi6());
            ct.setSoTreEmTu6Tuoi(pyc.soTreEmTu6Tuoi());
            ct.setThoiGianLuuTru(soDem);
            dp.getChiTiet().add(ct);

            tienPhong = tienPhong.add(p.getLoaiPhong().getGiaMoiDem().multiply(BigDecimal.valueOf(soDem)));
            // Tre duoi 6 tuoi mien phi; tre 6-11 tuoi phu thu 150.000 VND/be/dem.
            phuThuTreEm = phuThuTreEm.add(BigDecimal.valueOf(150_000L)
                    .multiply(BigDecimal.valueOf(pyc.soTreEmTu6Tuoi())).multiply(BigDecimal.valueOf(soDem)));
        }

        if (!coKhachDu18Tuoi)
            throw new NghiepVuException("Mỗi đơn đặt phòng cần có ít nhất một khách đủ 18 tuổi tính đến ngày nhận phòng.");

        BigDecimal giamGia = phanTram(tienPhong, phanTramGiamHangThanhVien(s, kh.getId()));
        giamGia = giamGia.min(tienPhong);

        BigDecimal phiDichVu = BigDecimal.ZERO;
        phiDichVu = phiDichVu.add(phuThuTreEm);
        BigDecimal tong = tienPhong.subtract(giamGia).add(phiDichVu).max(BigDecimal.ZERO);

        dp.setMaDatPhong(sinhMaDatPhong(s));
        dp.setTrangThai(DatPhong.CHUA_XAC_NHAN);
        dp.setTienPhong(tienPhong);
        dp.setGiamGia(giamGia);
        dp.setPhiDichVu(phiDichVu);
        dp.setTongTien(tong);
        // tien_coc là tổng đã thu; số cọc phải thu được tính riêng từ 30% tiền phòng.
        dp.setTienCoc(BigDecimal.ZERO);
        dp.setTienThanhToan(tong);

        luuDatPhong(s, dp);
        Map<Long, DatPhongChiTiet> chiTietTheoPhong = new HashMap<>();
        for (DatPhongChiTiet ct : dp.getChiTiet()) {
            LichSuDoiPhong initialRoom = new LichSuDoiPhong();
            initialRoom.setDatPhongChiTiet(ct);
            initialRoom.setPhong(ct.getPhong());
            initialRoom.setBatDauLuc(dp.getThoiGianNhanPhong() != null ? dp.getThoiGianNhanPhong() : LocalDateTime.now());
            initialRoom.setKetThucLuc(null);
            initialRoom.setChenhLechGia(BigDecimal.ZERO);
            initialRoom.setLyDo("Nhận phòng ban đầu");
            s.persist(initialRoom);
            ct.getLichSuPhong().add(initialRoom);
            chiTietTheoPhong.put(ct.getPhong().getId(), ct);
        }
        for (PhongYeuCau pyc : dsPhong) {
            DatPhongChiTiet ct = chiTietTheoPhong.get(pyc.idPhong());
            List<KhachLuuTruYeuCau> khach = pyc.khachLuuTru();
            for (int i = 0; i < khach.size(); i++) {
                KhachLuuTruYeuCau input = khach.get(i);
                KhachLuuTruChiTiet guest = new KhachLuuTruChiTiet();
                guest.setDatPhongChiTiet(ct);
                guest.setHoTen(input.hoTen());
                guest.setNgaySinh(input.ngaySinh());
                guest.setQuocTich(input.quocTich());
                guest.setLoaiGiayTo(input.loaiGiayTo());
                guest.setSoGiayTo("Không có".equals(input.loaiGiayTo()) ? null
                        : "Khác".equals(input.loaiGiayTo())
                        ? "Tên giấy tờ: " + input.moTaGiayTo().trim() + "; Số: " + input.soGiayTo().trim()
                        : input.soGiayTo());
                guest.setLaTreEm(i >= pyc.soNguoiLon());
                s.persist(guest);
            }
        }
        return dp;
    }

    /**
     * Hủy đơn đặt phòng đang ở trạng thái 'Chưa xác nhận' hoặc 'Đã xác nhận'.
     * Tính và ghi nhận hoàn tiền theo chính sách hủy (khách sạn hủy hoàn 100%; khách hủy hoàn 100%/50%/0% theo mốc 48h/24h),
     * đồng thời cập nhật trạng thái chi tiết phòng và lưu lý do vào {@link LichSuDatPhong}.
     */
    public LichSuDatPhong huyDatPhong(Long idDatPhong, String loaiHuy, String ghiChu) {
        String loaiHuyChuanHoa = loaiHuy == null ? "" : loaiHuy.trim().toUpperCase(Locale.ROOT);
        if (!"KHACH_HUY".equals(loaiHuyChuanHoa) && !"KHACH_SAN_HUY".equals(loaiHuyChuanHoa))
            throw new NghiepVuException("Loại hủy không hợp lệ.");
        if (ghiChu == null || ghiChu.isBlank()) throw new NghiepVuException("Vui lòng ghi rõ lý do hủy đơn đặt phòng.");
        if (ghiChu.length() > 255) throw new NghiepVuException("Lý do hủy tối đa 255 ký tự.");

        Transaction tx = null;
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            tx = s.beginTransaction();
            DatPhong dp = timVaKhoaDatPhong(s, idDatPhong);
            if (dp == null) throw new NghiepVuException("Không tìm thấy đơn đặt phòng.");
            if (!DatPhong.CHUA_XAC_NHAN.equals(dp.getTrangThai()) && !DatPhong.DA_XAC_NHAN.equals(dp.getTrangThai()))
                throw new NghiepVuException("Chỉ hủy được đơn đang 'Chưa xác nhận' hoặc 'Đã xác nhận' (hiện tại: "
                        + dp.getTrangThai() + ").");

            BigDecimal hoan = tinhTienHoan(s, dp, loaiHuyChuanHoa);
            ghiNhanHoanTien(s, dp, hoan);

            dp.setTrangThai(DatPhong.DA_HUY);
            danhDauHuyChiTiet(s, dp.getId());

            // Mỗi đơn chỉ có 1 bản ghi lịch sử đặt phòng; truy vấn trực tiếp theo khóa ngoại idDatPhong
            // thay vì lọc theo trạng thái dẫn xuất của entity trong lúc đang hủy đơn.
            LichSuDatPhong ls = s.createQuery(
                            "from LichSuDatPhong l where l.idDatPhong=:id", LichSuDatPhong.class)
                    .setParameter("id", dp.getId()).setMaxResults(1).uniqueResult();
            if (ls == null) {
                ls = new LichSuDatPhong();
                ls.setDatPhong(s.getReference(DatPhong.class, dp.getId()));
                ls.setThoiGianDatPhong(LocalDateTime.now());
            }
            ls.setSoTienGiaoDich(hoan);
            String cancelPrefix = "KHACH_SAN_HUY".equals(loaiHuyChuanHoa) ? "[Khách sạn hủy] " : "[Khách hủy] ";
            String storedReason = cancelPrefix + ghiChu.trim();
            if (storedReason.length() > 255) storedReason = storedReason.substring(0, 255);
            ls.setGhiChu(storedReason);
            if (ls.getId() == null) luuLichSuHuy(s, ls);
            tx.commit();
            return ls;
        } catch (NghiepVuException e) {
            rollbackDatPhongSafely(tx, e);
            throw e;
        } catch (RuntimeException e) {
            rollbackDatPhongSafely(tx, e);
            throw new RuntimeException("Lỗi hủy đặt phòng: " + e.getMessage(), e);
        }
    }

    /** Tính số tiền hoàn lại dựa trên tổng đã thu và chính sách hủy (khách sạn hủy: 100%; khách hủy: >=48h hoàn 100%, >=24h hoàn 50%, <24h hoàn 0%). */
    BigDecimal tinhTienHoan(Session s, DatPhong dp, String loaiHuy) {
        BigDecimal daThu = s.createQuery("""
                        select coalesce(sum(t.tienThanhToan), 0) from ThanhToan t
                        where t.datPhong.id = :id and t.trangThai in :paidStatuses
                        """, BigDecimal.class)
                .setParameter("id", dp.getId())
                .setParameter("paidStatuses", TRANG_THAI_THANH_TOAN_THANH_CONG)
                .getSingleResult();
        if (daThu == null) daThu = BigDecimal.ZERO;
        if ("KHACH_SAN_HUY".equalsIgnoreCase(loaiHuy)) return daThu;

        long gioConLai = Duration.between(LocalDateTime.now(), dp.getThoiGianNhanPhong()).toHours();
        if (gioConLai >= HOAN_DAY_DU_TRUOC_GIO) return daThu;
        if (gioConLai >= HOAN_MOT_NUA_TRUOC_GIO)
            return daThu.divide(BigDecimal.valueOf(2), 0, RoundingMode.HALF_UP);
        return BigDecimal.ZERO;
    }

    /** Ghi nhận giao dịch hoàn tiền mặt (trạng thái 'Đã hoàn') vào bảng {@link ThanhToan}. */
    private void ghiNhanHoanTien(Session session, DatPhong booking, BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) return;
        ThanhToan refund = new ThanhToan();
        refund.setDatPhong(booking);
        refund.setPhuongThucThanhToan("Tiền mặt");
        refund.setTienThanhToan(amount.setScale(0, RoundingMode.HALF_UP));
        refund.setTrangThai("Đã hoàn");
        refund.setThoiGianThanhToan(LocalDateTime.now());
        session.persist(refund);
    }

    /** Tra cứu danh sách đơn đặt phòng sau khi đồng bộ đơn quá hạn, đơn không đến và hiệu chỉnh số liệu đơn đã trả phòng. */
    public List<DatPhong> traCuuDatPhong(String maDatPhong, String tuKhoaKhach, String trangThai,
                                         LocalDate tuNgay, LocalDate denNgay) {
        if (tuNgay != null && denNgay != null && denNgay.isBefore(tuNgay))
            throw new NghiepVuException("'Đến ngày' phải sau hoặc bằng 'Từ ngày'.");
        giaiPhongDatChoHetHan();
        capNhatDonKhongDen();
        suaSoLieuDonDaTraPhongTheoThoiGianThucTe();
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return timKiem(s, maDatPhong, tuKhoaKhach, trangThai, tuNgay, denNgay);
        }
    }

    /** Hiệu chỉnh idempotent tiền phòng theo số đêm lưu trú thực tế cho các đơn đã trả phòng trước khi bật tính tiền theo đêm thực tế. */
    private void suaSoLieuDonDaTraPhongTheoThoiGianThucTe() {
        Transaction tx = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            tx = session.beginTransaction();
            List<Long> bookingIds = session.createQuery("""
                            select distinct d.id from DatPhong d join d.chiTiet c
                            where trim(c.trangThai) in :closedRoomStatuses
                              and c.thoiGianCheckIn is not null and c.thoiGianCheckOut is not null
                            """, Long.class)
                    .setParameter("closedRoomStatuses", TRANG_THAI_DA_TRA_PHONG)
                    .getResultList();
            for (Long bookingId : bookingIds) {
                DatPhong booking = session.find(DatPhong.class, bookingId, LockModeType.PESSIMISTIC_WRITE);
                if (booking == null) continue;
                List<DatPhongChiTiet> details = session.createQuery("""
                                select distinct c from DatPhongChiTiet c
                                left join fetch c.lichSuPhong ls left join fetch ls.phong p left join fetch p.loaiPhong
                                where c.datPhong.id = :id
                                """, DatPhongChiTiet.class)
                        .setParameter("id", bookingId).getResultList();
                boolean changed = false;
                for (DatPhongChiTiet detail : details) {
                    if (TRANG_THAI_DA_TRA_PHONG.contains(detail.getTrangThai()))
                        changed |= capTienPhongTheoThoiGianLuuTruThucTe(booking, detail, detail.getThoiGianCheckOut());
                }
                if (!changed) continue;
                booking.setSoDem(details.stream().map(DatPhongChiTiet::getThoiGianLuuTru)
                        .filter(Objects::nonNull).max(Integer::compareTo).orElse(booking.getSoDem()));
                TaiChinhDatPhong.dongBo(session, bookingId);
            }
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw new RuntimeException("Không thể hiệu chỉnh tiền các đơn đã trả phòng theo thời gian thực tế.", e);
        }
    }

    public DatPhong layChiTiet(Long id) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            DatPhong dp = timTheoIdDayDu(s, id);
            if (dp == null) throw new NghiepVuException("Không tìm thấy đơn đặt phòng.");
            return dp;
        }
    }

    public Map<Long, Long> layDonDangLuuTruTheoPhong() {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Map<Long, Long> bookingByRoom = new LinkedHashMap<>();
            List<Object[]> rows = s.createQuery("""
                            select ls.phong.id, ct.datPhong.id
                            from LichSuDoiPhong ls join ls.datPhongChiTiet ct
                            where ls.ketThucLuc is null
                              and (trim(ct.trangThai) in :inStayStatuses
                               or trim(ct.datPhong.trangThai) in :inStayStatuses)
                            order by ct.datPhong.id desc, ct.id desc
                            """, Object[].class)
                    .setParameter("inStayStatuses", TRANG_THAI_DANG_LUU_TRU)
                    .getResultList();
            for (Object[] row : rows) {
                Long roomId = ((Number) row[0]).longValue();
                Long bookingId = ((Number) row[1]).longValue();
                bookingByRoom.putIfAbsent(roomId, bookingId);
            }
            return bookingByRoom;
        }
    }

    public Map<Long, String> layMaDonDangLuuTruTheoPhong() {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Map<Long, String> bookingCodeByRoom = new LinkedHashMap<>();
            List<Object[]> rows = s.createQuery("""
                            select ls.phong.id, ct.datPhong.maDatPhong
                            from LichSuDoiPhong ls join ls.datPhongChiTiet ct
                            where ls.ketThucLuc is null
                              and (trim(ct.trangThai) in :inStayStatuses
                               or trim(ct.datPhong.trangThai) in :inStayStatuses)
                            order by ct.datPhong.id desc, ct.id desc
                            """, Object[].class)
                    .setParameter("inStayStatuses", TRANG_THAI_DANG_LUU_TRU)
                    .getResultList();
            for (Object[] row : rows) {
                Long roomId = ((Number) row[0]).longValue();
                String bookingCode = (String) row[1];
                bookingCodeByRoom.putIfAbsent(roomId, bookingCode);
            }
            return bookingCodeByRoom;
        }
    }

    public DatPhong layDonDangLuuTru(Long bookingId, Long roomId) {
        if (bookingId == null) return null;
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            String roomFilter = roomId == null ? "" : "and ls.phong.id=:room and ls.ketThucLuc is null";
            var query = s.createQuery("""
                            select dp from DatPhong dp join fetch dp.khachHang
                            where dp.id=:booking and exists (
                                select ct.id from LichSuDoiPhong ls join ls.datPhongChiTiet ct
                                where ct.datPhong=dp %s
                                  and (trim(ct.trangThai) in :inStayStatuses
                                       or trim(dp.trangThai) in :inStayStatuses)
                            )
                            """.formatted(roomFilter), DatPhong.class)
                    .setParameter("booking", bookingId)
                    .setParameter("inStayStatuses", TRANG_THAI_DANG_LUU_TRU);
            if (roomId != null) query.setParameter("room", roomId);
            return query.uniqueResult();
        }
    }

    public DatPhong layDonDangLuuTruTheoPhong(Long roomId) {
        if (roomId == null) return null;
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            List<DatPhong> bookings = s.createQuery("""
                            select distinct dp from DatPhong dp join fetch dp.khachHang
                            where exists (
                                select ct.id from LichSuDoiPhong ls join ls.datPhongChiTiet ct
                                where ct.datPhong=dp and ls.phong.id=:room and ls.ketThucLuc is null
                                  and (
                                      trim(ct.trangThai) in :inStayStatuses
                                      or trim(dp.trangThai) in :inStayStatuses
                                  )
                            )
                            order by dp.id desc
                            """, DatPhong.class)
                    .setParameter("room", roomId)
                    .setParameter("inStayStatuses", TRANG_THAI_DANG_LUU_TRU)
                    .setMaxResults(1)
                    .getResultList();
            return bookings.isEmpty() ? null : bookings.get(0);
        }
    }

    /** Lấy danh sách hồ sơ khách lưu trú đã kê khai cho từng phòng thuộc đơn đặt phòng. */
    public List<KhachLuuTruChiTiet> layKhachLuuTruTheoDatPhong(Long idDatPhong) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return s.createQuery("""
                            select distinct k from KhachLuuTruChiTiet k
                              join fetch k.datPhongChiTiet ct
                              left join fetch ct.lichSuPhong ls
                              left join fetch ls.phong
                            where ct.datPhong.id = :id
                            order by ct.id, k.idKhachLuuTru
                            """, KhachLuuTruChiTiet.class)
                    .setParameter("id", idDatPhong)
                    .getResultList();
        }
    }

    public List<LichSuDoiPhong> layLichSuDoiPhong(Long idDatPhong) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return s.createQuery("select h from LichSuDoiPhong h join fetch h.datPhongChiTiet c " +
                            "join fetch c.datPhong d join fetch h.phong left join fetch h.nguoiTao " +
                            "where d.id=:id order by h.batDauLuc desc, h.idLichSuDoiPhong desc", LichSuDoiPhong.class)
                    .setParameter("id", idDatPhong).getResultList();
        }
    }

    private boolean laKhachDangO(String status) {
        return DatPhongChiTiet.KHACH_DANG_O.equals(status)
                || "KHACH_DANG_O".equalsIgnoreCase(status)
                || "DANG_LUU_TRU".equalsIgnoreCase(status);
    }

    private boolean phongMoiBiChiếm(Session s, Long roomId, Long detailId,
                                    LocalDateTime from, LocalDateTime until) {
        Long overlap = s.createQuery("""
                        select count(distinct c.id) from LichSuDoiPhong ls join ls.datPhongChiTiet c
                        where ls.phong.id=:room and ls.ketThucLuc is null and c.id<>:detail and c.trangThai in :active
                          and c.datPhong.thoiGianNhanPhong<:until and c.datPhong.thoiGianTraPhong>:from
                        """, Long.class)
                .setParameter("room", roomId).setParameter("detail", detailId)
                .setParameter("active", TRANG_THAI_CHIEM_PHONG).setParameter("from", from)
                .setParameter("until", until).getSingleResult();
        if (overlap > 0 || phongDangTrongThoiGianDon(s, roomId, from)) return true;
        if (!bangGiuChoPhongTonTai(s)) return false;
        Number holds = (Number) s.createNativeQuery("""
                        SELECT COUNT(*) FROM dbo.giu_cho_phong
                        WHERE id_phong=:room AND thoi_gian_het_han>:now
                          AND thoi_gian_nhan<:until AND thoi_gian_tra>:now
                        """).setParameter("room", roomId).setParameter("now", from)
                .setParameter("until", until).getSingleResult();
        return holds.longValue() > 0;
    }

    /** Lấy danh sách các phòng khả dụng có thể đổi sang cho một chi tiết đặt phòng đang lưu trú. */
    public List<Phong> layPhongCoTheDoi(Long idChiTiet) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            DatPhongChiTiet ct = s.find(DatPhongChiTiet.class, idChiTiet);
            if (ct == null) return List.of();
            LocalDateTime now = LocalDateTime.now();
            List<Phong> candidates = s.createQuery("select p from Phong p join fetch p.loaiPhong lp join fetch lp.loaiGiuong " +
                            "where p.id<>:current and p.trangThai in :allowed and not exists " +
                            "(select ls.idLichSuDoiPhong from LichSuDoiPhong ls join ls.datPhongChiTiet c where ls.phong=p and ls.ketThucLuc is null and c.id<>:detail " +
                            "and c.trangThai in :active and c.datPhong.thoiGianNhanPhong<:checkout " +
                            "and c.datPhong.thoiGianTraPhong>:checkin) and not exists " +
                            "(select cleanLs.idLichSuDoiPhong from LichSuDoiPhong cleanLs join cleanLs.datPhongChiTiet clean where cleanLs.phong=p and cleanLs.ketThucLuc is null " +
                            "and clean.trangThai in :checkedOut and clean.thoiGianCheckOut>:cleaningCutoff) " +
                            "order by p.maPhong", Phong.class)
                    .setParameter("current", ct.getPhong().getId()).setParameter("detail", idChiTiet)
                    .setParameter("allowed", List.of(Phong.SAN_SANG, Phong.GIU_CHO, Phong.DANG_O,
                            Phong.CAN_DON, "Chờ dọn phòng", "SAN_SANG", "GIU_CHO", "DANG_O", "CAN_DON"))
                    .setParameter("active", TRANG_THAI_CHIEM_PHONG).setParameter("checkedOut", TRANG_THAI_DA_TRA_PHONG)
                    .setParameter("checkin", now).setParameter("checkout", ct.getDatPhong().getThoiGianTraPhong())
                    .setParameter("cleaningCutoff", now.minusHours(2)).getResultList();
            if (bangGiuChoPhongTonTai(s)) {
                List<Long> held = ((List<?>) s.createNativeQuery("""
                                SELECT DISTINCT id_phong FROM dbo.giu_cho_phong
                                WHERE thoi_gian_het_han>:now AND thoi_gian_nhan<:checkout AND thoi_gian_tra>:now
                                """).setParameter("now", now).setParameter("checkout", ct.getDatPhong().getThoiGianTraPhong()).list())
                        .stream().filter(Number.class::isInstance).map(Number.class::cast).map(Number::longValue).toList();
                if (!held.isEmpty()) candidates.removeIf(p -> held.contains(p.getId()));
            }
            return candidates;
        }
    }

    public void kiemTraPhongDoi(Long idChiTiet, Long idPhongMoi) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            DatPhongChiTiet ct = s.find(DatPhongChiTiet.class, idChiTiet);
            Phong room = idPhongMoi == null ? null : s.find(Phong.class, idPhongMoi);
            if (ct == null || !laKhachDangO(ct.getTrangThai()))
                throw new NghiepVuException("Chỉ đổi được phòng đang có khách lưu trú.");
            if (room == null || room.getId().equals(ct.getPhong().getId()) || room.getLoaiPhong() == null
                    || Phong.BAO_TRI.equals(room.getTrangThai()))
                throw new NghiepVuException("Phòng mới không hợp lệ, chưa sẵn sàng hoặc đang bảo trì.");
            int capacity = room.getLoaiPhong().getLoaiGiuong().getSucChuaNguoiLon();
            if (ct.getSoNguoiLon() > capacity || ct.getSoNguoiLon() + ct.getSoTreEmDuoi6() + ct.getSoTreEmTu6Tuoi() > capacity + 2)
                throw new NghiepVuException("Phòng mới không đủ sức chứa cho số khách đang lưu trú.");
            if (phongMoiBiChiếm(s, idPhongMoi, idChiTiet, LocalDateTime.now(), ct.getDatPhong().getThoiGianTraPhong()))
                throw new NghiepVuException("Phòng mới đã có khách/đơn giữ hoặc chưa đủ 2 giờ dọn đến giờ trả phòng của đơn.");
        }
    }

    /**
     * Thực hiện đổi phòng cho khách đang lưu trú trong giao dịch có khóa ghi (chi tiết, đơn, phòng mới):
     * kiểm tra sức chứa, trùng lịch/2h dọn phòng, đóng bản ghi {@link LichSuDoiPhong} cũ, mở bản ghi mới,
     * cộng chênh lệch giá vào tiền phòng và đồng bộ lại tài chính đơn.
     */
    public void doiPhong(Long idChiTiet, Long idPhongMoi, Long idNhanVien, String lyDo) {
        if (lyDo == null || lyDo.isBlank() || lyDo.length() > 255)
            throw new NghiepVuException("Vui lòng nhập lý do đổi phòng (tối đa 255 ký tự).");
        Transaction tx = null;
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            tx = s.beginTransaction();
            DatPhongChiTiet ct = s.find(DatPhongChiTiet.class, idChiTiet, LockModeType.PESSIMISTIC_WRITE);
            if (ct == null || !laKhachDangO(ct.getTrangThai()))
                throw new NghiepVuException("Chỉ đổi được phòng đang có khách lưu trú.");
            DatPhong dp = s.find(DatPhong.class, ct.getDatPhong().getId(), LockModeType.PESSIMISTIC_WRITE);
            Phong oldRoom = ct.getPhong();
            if (oldRoom.getLoaiPhong() == null)
                throw new NghiepVuException("Phòng hiện tại chưa được phân loại; không thể tính chênh lệch giá khi đổi phòng.");
            Phong newRoom = s.find(Phong.class, idPhongMoi, LockModeType.PESSIMISTIC_WRITE);
            if (newRoom == null || newRoom.getId().equals(oldRoom.getId()) || newRoom.getLoaiPhong() == null
                    || Phong.BAO_TRI.equals(newRoom.getTrangThai()))
                throw new NghiepVuException("Phòng mới không hợp lệ, chưa sẵn sàng hoặc đang bảo trì.");
            int capacity = newRoom.getLoaiPhong().getLoaiGiuong().getSucChuaNguoiLon();
            if (ct.getSoNguoiLon() > capacity || ct.getSoNguoiLon() + ct.getSoTreEmDuoi6() + ct.getSoTreEmTu6Tuoi() > capacity + 2)
                throw new NghiepVuException("Phòng mới không đủ sức chứa cho số khách đang lưu trú.");
            if (phongMoiBiChiếm(s, idPhongMoi, idChiTiet, LocalDateTime.now(), dp.getThoiGianTraPhong()))
                throw new NghiepVuException("Phòng mới đã có đặt phòng trùng thời gian hoặc chưa đủ 2 giờ dọn.");

            BigDecimal oldNight = oldRoom.getLoaiPhong().getGiaMoiDem();
            BigDecimal newNight = newRoom.getLoaiPhong().getGiaMoiDem();
            BigDecimal delta = newNight.subtract(oldNight).multiply(BigDecimal.valueOf(dp.getSoDem()));
            LocalDateTime now = LocalDateTime.now();
            List<LichSuDoiPhong> activeEntries = s.createQuery(
                            "from LichSuDoiPhong h where h.datPhongChiTiet.id=:ctId and h.ketThucLuc is null",
                            LichSuDoiPhong.class)
                    .setParameter("ctId", ct.getId()).getResultList();
            for (LichSuDoiPhong prev : activeEntries) prev.setKetThucLuc(now);

            LichSuDoiPhong history = new LichSuDoiPhong();
            history.setDatPhongChiTiet(ct);
            history.setPhong(newRoom);
            history.setBatDauLuc(now);
            history.setKetThucLuc(null);
            history.setChenhLechGia(delta);
            history.setLyDo(lyDo.trim());
            if (idNhanVien != null) history.setNguoiTao(s.getReference(NhanVien.class, idNhanVien));
            s.persist(history);
            ct.getLichSuPhong().add(history);
            ct.setPhong(newRoom);
            oldRoom.setTrangThai(Phong.CAN_DON);
            newRoom.setTrangThai(Phong.DANG_O);
            dp.setTienPhong(dp.getTienPhong().add(delta));
            dp.setTongTien(dp.getTongTien().add(delta));
            TaiChinhDatPhong.dongBo(s, dp.getId());
            tx.commit();
        } catch (NghiepVuException e) { if (tx != null && tx.isActive()) tx.rollback(); throw e; }
        catch (RuntimeException e) { if (tx != null && tx.isActive()) tx.rollback(); throw new RuntimeException("Không thể đổi phòng.", e); }
    }

    /**
     * Gia hạn ngày trả phòng cho đơn đang có khách lưu trú (tổng thời gian lưu trú không quá 30 đêm).
     * Kiểm tra toàn bộ phòng trong đơn đã check-in và không trùng đơn/giữ chỗ khác trong khoảng gia hạn,
     * sau đó cộng tiền đêm phát sinh và đồng bộ lại tài chính.
     */
    public void giaHanDatPhong(Long idDatPhong, LocalDate ngayTraMoi) {
        if (ngayTraMoi == null) throw new NghiepVuException("Vui lòng chọn ngày trả phòng mới.");
        Transaction tx = null;
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            tx = s.beginTransaction();
            DatPhong dp = s.find(DatPhong.class, idDatPhong, LockModeType.PESSIMISTIC_WRITE);
            if (dp == null || !DatPhong.KHACH_DANG_O.equals(dp.getTrangThai()))
                throw new NghiepVuException("Chỉ gia hạn đơn đang có khách lưu trú.");
            LocalDate oldDate = dp.getThoiGianTraPhong().toLocalDate();
            if (!ngayTraMoi.isAfter(oldDate)) throw new NghiepVuException("Ngày trả mới phải sau ngày trả hiện tại.");
            long nights = ChronoUnit.DAYS.between(dp.getThoiGianNhanPhong().toLocalDate(), ngayTraMoi);
            if (nights > 30) throw new NghiepVuException("Mỗi đơn đặt phòng tối đa 30 đêm.");
            List<DatPhongChiTiet> details = s.createQuery("select distinct c from DatPhongChiTiet c left join fetch c.lichSuPhong ls left join fetch ls.phong p " +
                            "left join fetch p.loaiPhong where c.datPhong.id=:id", DatPhongChiTiet.class)
                    .setParameter("id", idDatPhong).getResultList();
            if (details.stream().anyMatch(c -> c.getPhong().getLoaiPhong() == null))
                throw new NghiepVuException("Có phòng chưa được phân loại nên không thể tính giá gia hạn. Hãy gán lại loại phòng trước.");
            if (details.isEmpty() || details.stream().anyMatch(c -> !DatPhongChiTiet.KHACH_DANG_O.equals(c.getTrangThai())))
                throw new NghiepVuException("Chỉ gia hạn khi tất cả phòng trong đơn đã check-in.");
            LocalDateTime newCheckout = ngayTraMoi.atTime(GIO_TRA_PHONG);
            for (DatPhongChiTiet ct : details) {
                Long conflict = s.createQuery("select count(distinct c.id) from LichSuDoiPhong ls join ls.datPhongChiTiet c where ls.phong.id=:room and ls.ketThucLuc is null " +
                                "and c.id<>:detail and c.trangThai in :active and c.datPhong.thoiGianNhanPhong<:newEnd " +
                                "and c.datPhong.thoiGianTraPhong>:oldEnd", Long.class)
                        .setParameter("room", ct.getPhong().getId()).setParameter("detail", ct.getId())
                        .setParameter("active", TRANG_THAI_CHIEM_PHONG).setParameter("oldEnd", dp.getThoiGianTraPhong())
                        .setParameter("newEnd", newCheckout).getSingleResult();
                if (conflict > 0) throw new NghiepVuException("Phòng " + ct.getPhong().getMaPhong() + " đã được đặt trong thời gian muốn gia hạn.");
                if (phongCoGiuChoTrongKhoang(s, ct.getPhong().getId(), dp.getThoiGianTraPhong(), newCheckout))
                    throw new NghiepVuException("Phòng " + ct.getPhong().getMaPhong() + " đang được giữ trong thời gian muốn gia hạn.");
            }
            long additionalNights = nights - dp.getSoDem();
            BigDecimal addedRoom = BigDecimal.ZERO;
            for (DatPhongChiTiet ct : details) addedRoom = addedRoom.add(ct.getPhong().getLoaiPhong().getGiaMoiDem()
                    .multiply(BigDecimal.valueOf(additionalNights)));
            dp.setThoiGianTraPhong(newCheckout); dp.setSoDem((int) nights);
            dp.setTienPhong(dp.getTienPhong().add(addedRoom)); dp.setTongTien(dp.getTongTien().add(addedRoom));
            details.forEach(ct -> ct.setThoiGianLuuTru((int) nights));
            TaiChinhDatPhong.dongBo(s, dp.getId());
            LichSuDatPhong history = s.createQuery("from LichSuDatPhong l where l.datPhong.id=:id", LichSuDatPhong.class)
                    .setParameter("id", idDatPhong).uniqueResult();
            if (history != null) history.setGhiChu((history.getGhiChu() == null ? "" : history.getGhiChu() + " | ")
                    + "Gia hạn đến " + newCheckout.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yy HH:mm"))
                    + " lúc " + LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yy HH:mm")));
            tx.commit();
        } catch (NghiepVuException e) { if (tx != null && tx.isActive()) tx.rollback(); throw e; }
        catch (RuntimeException e) { if (tx != null && tx.isActive()) tx.rollback(); throw new RuntimeException("Không thể gia hạn đặt phòng.", e); }
    }

    /** Kiểm tra trước (read-only) điều kiện gia hạn đơn đặt phòng để phản hồi nhanh cho UI. */
    public void kiemTraGiaHan(Long idDatPhong, LocalDate ngayTraMoi) {
        if (ngayTraMoi == null) throw new NghiepVuException("Vui lòng chọn ngày trả phòng mới.");
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            DatPhong dp = s.find(DatPhong.class, idDatPhong);
            if (dp == null || !DatPhong.KHACH_DANG_O.equals(dp.getTrangThai()))
                throw new NghiepVuException("Chỉ gia hạn đơn đang có khách lưu trú.");
            LocalDate oldDate = dp.getThoiGianTraPhong().toLocalDate();
            if (!ngayTraMoi.isAfter(oldDate)) throw new NghiepVuException("Ngày trả mới phải sau ngày trả hiện tại.");
            long nights = ChronoUnit.DAYS.between(dp.getThoiGianNhanPhong().toLocalDate(), ngayTraMoi);
            if (nights > 30) throw new NghiepVuException("Mỗi đơn đặt phòng tối đa 30 đêm.");
            List<DatPhongChiTiet> details = s.createQuery("select distinct c from DatPhongChiTiet c left join fetch c.lichSuPhong ls left join fetch ls.phong p " +
                            "where c.datPhong.id=:id", DatPhongChiTiet.class).setParameter("id", idDatPhong).getResultList();
            if (details.isEmpty() || details.stream().anyMatch(c -> !DatPhongChiTiet.KHACH_DANG_O.equals(c.getTrangThai())))
                throw new NghiepVuException("Chỉ gia hạn khi tất cả phòng trong đơn đã check-in.");
            LocalDateTime end = ngayTraMoi.atTime(GIO_TRA_PHONG);
            for (DatPhongChiTiet ct : details) {
                Long conflict = s.createQuery("select count(distinct c.id) from LichSuDoiPhong ls join ls.datPhongChiTiet c where ls.phong.id=:room and ls.ketThucLuc is null " +
                                "and c.id<>:detail and c.trangThai in :active and c.datPhong.thoiGianNhanPhong<:newEnd " +
                                "and c.datPhong.thoiGianTraPhong>:oldEnd", Long.class)
                        .setParameter("room", ct.getPhong().getId()).setParameter("detail", ct.getId())
                        .setParameter("active", TRANG_THAI_CHIEM_PHONG).setParameter("oldEnd", dp.getThoiGianTraPhong())
                        .setParameter("newEnd", end).getSingleResult();
                if (conflict > 0) throw new NghiepVuException("Phòng " + ct.getPhong().getMaPhong() + " đã có đơn trong khoảng muốn gia hạn.");
                if (phongCoGiuChoTrongKhoang(s, ct.getPhong().getId(), dp.getThoiGianTraPhong(), end))
                    throw new NghiepVuException("Phòng " + ct.getPhong().getMaPhong() + " đang được giữ trong khoảng muốn gia hạn.");
            }
        }
    }

    private boolean phongCoGiuChoTrongKhoang(Session s, Long roomId, LocalDateTime from, LocalDateTime until) {
        if (!bangGiuChoPhongTonTai(s)) return false;
        Number count = (Number) s.createNativeQuery("""
                        SELECT COUNT(*) FROM dbo.giu_cho_phong
                        WHERE id_phong=:room AND thoi_gian_het_han>:now
                          AND thoi_gian_nhan<:until AND thoi_gian_tra>:from
                        """)
                .setParameter("room", roomId).setParameter("now", LocalDateTime.now())
                .setParameter("from", from).setParameter("until", until).getSingleResult();
        return count.longValue() > 0;
    }

    public boolean laDonCuaKhachHang(Long idDatPhong, Long idKhachHang) {
        if (idDatPhong == null || idKhachHang == null) return false;
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Long count = s.createQuery("select count(d.id) from DatPhong d where d.id = :booking and d.khachHang.id = :customer", Long.class)
                    .setParameter("booking", idDatPhong).setParameter("customer", idKhachHang).getSingleResult();
            return count != null && count > 0;
        }
    }

    public boolean laDonDaHoanTat(Long idDatPhong) {
        if (idDatPhong == null) return false;
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Long total = s.createQuery("select count(c.id) from DatPhongChiTiet c where c.datPhong.id=:id", Long.class)
                    .setParameter("id", idDatPhong).getSingleResult();
            if (total == null || total == 0) return false;
            Long notCheckedOut = s.createQuery("select count(c.id) from DatPhongChiTiet c where c.datPhong.id=:id and c.trangThai not in :checkedOut", Long.class)
                    .setParameter("id", idDatPhong)
                    .setParameter("checkedOut", TRANG_THAI_DA_TRA_PHONG).getSingleResult();
            return notCheckedOut != null && notCheckedOut == 0;
        }
    }

    /** Check-in/check-out một phòng trong đơn, khóa đơn để tránh hai thao tác cập nhật đồng thời. */
    public void capNhatTrangThaiPhong(Long idChiTiet, boolean checkIn) {
        Transaction tx = null;
        boolean committedBeforeBusinessMessage = false;
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            tx = s.beginTransaction();
            DatPhongChiTiet ct = s.createQuery("""
                            select distinct c from DatPhongChiTiet c
                            left join fetch c.lichSuPhong ls
                            left join fetch ls.phong p
                            left join fetch p.loaiPhong
                            where c.id = :id
                            """, DatPhongChiTiet.class)
                    .setParameter("id", idChiTiet)
                    .uniqueResult();
            if (ct == null) throw new NghiepVuException("Không tìm thấy phòng trong đơn đặt.");
            DatPhong dp = s.find(DatPhong.class, ct.getDatPhong().getId(), LockModeType.PESSIMISTIC_WRITE);
            if (dp == null) throw new NghiepVuException("Không tìm thấy đơn đặt phòng.");

            String current = ct.getTrangThai();
            if (checkIn) {
                if (!DatPhongChiTiet.DA_XAC_NHAN.equals(current))
                    throw new NghiepVuException("Chỉ check-in được đơn đã xác nhận thanh toán cọc.");
                LocalDateTime now = LocalDateTime.now();
                LocalDateTime createdAt = s.createQuery(
                                "select min(l.thoiGianDatPhong) from LichSuDatPhong l where l.datPhong.id = :id", LocalDateTime.class)
                        .setParameter("id", dp.getId()).uniqueResult();
                if (createdAt != null && !now.isAfter(createdAt))
                    throw new NghiepVuException("Thời gian check-in phải sau thời gian tạo đơn.");
                if (dp.getThoiGianNhanPhong() != null) {
                    if (now.isAfter(dp.getThoiGianNhanPhong().plusHours(1)))
                        throw new NghiepVuException("Đã quá 15:00, đơn được xử lý theo trạng thái Không đến.");
                    if (!now.isBefore(dp.getThoiGianTraPhong()))
                        throw new NghiepVuException("Không thể check-in sau thời điểm trả phòng dự kiến.");
                }
                BigDecimal earlyCharge = tinhPhuThuThoiGian(dp, ct, now, true);
                ct.setPhuThuNhanPhong(earlyCharge);
                dp.setPhiDichVu((dp.getPhiDichVu() == null ? BigDecimal.ZERO : dp.getPhiDichVu()).add(earlyCharge));
                dp.setTongTien(dp.getTongTien().add(earlyCharge));
                ct.setTrangThai(DatPhongChiTiet.KHACH_DANG_O);
                ct.setThoiGianCheckIn(now);
                for (LichSuDoiPhong ls : ct.getLichSuPhong()) {
                    if (ls.getKetThucLuc() == null) ls.setBatDauLuc(now);
                }
                if (ct.getPhong() != null) ct.getPhong().setTrangThai(Phong.DANG_O);
                TaiChinhDatPhong.dongBo(s, dp.getId());
            } else {
                if (!DatPhongChiTiet.KHACH_DANG_O.equals(current))
                    throw new NghiepVuException("Phòng này chưa check-in hoặc đã check-out.");
                LocalDateTime now = LocalDateTime.now();
                if (ct.getThoiGianCheckIn() == null || !now.isAfter(ct.getThoiGianCheckIn()))
                    throw new NghiepVuException("Thời gian check-out phải sau thời gian check-in thực tế.");
                BigDecimal lateCharge = tinhPhuThuThoiGian(dp, ct, now, false);
                BigDecimal additionalLateCharge = lateCharge.subtract(ct.getPhuThuTraPhong() == null
                        ? BigDecimal.ZERO : ct.getPhuThuTraPhong()).max(BigDecimal.ZERO);
                if (additionalLateCharge.signum() > 0) {
                    ct.setPhuThuTraPhong(lateCharge);
                    dp.setPhiDichVu((dp.getPhiDichVu() == null ? BigDecimal.ZERO : dp.getPhiDichVu()).add(additionalLateCharge));
                    dp.setTongTien(dp.getTongTien().add(additionalLateCharge));
                    TaiChinhDatPhong.dongBo(s, dp.getId());
                    if (dp.getTienThanhToan().signum() > 0) {
                        BigDecimal remaining = dp.getTienThanhToan();
                        tx.commit();
                        committedBeforeBusinessMessage = true;
                        throw new NghiepVuException("Đã cập nhật phụ thu trả phòng muộn thêm " + dinhDangTien(additionalLateCharge)
                                + ". Đơn còn phải thanh toán " + dinhDangTien(remaining) + " trước khi check-out.");
                    }
                }
                capTienPhongTheoThoiGianLuuTruThucTe(dp, ct, now);
                TaiChinhDatPhong.dongBo(s, dp.getId());
                if (dp.getTienThanhToan().signum() > 0)
                    throw new NghiepVuException("Chưa thể check-out: đơn còn phải thanh toán "
                            + String.format(java.util.Locale.forLanguageTag("vi-VN"), "%,.0f", dp.getTienThanhToan()) + " ₫.");
                ct.setTrangThai(DatPhongChiTiet.DA_TRA_PHONG);
                ct.setThoiGianCheckOut(now);
                for (LichSuDoiPhong ls : ct.getLichSuPhong()) {
                    if (ls.getKetThucLuc() == null) ls.setKetThucLuc(now);
                }
                // Chi tiết đặt phòng đã check-out luôn đặt lại trạng thái phòng thành Cần dọn, kể cả khi trạng thái phòng bị lệch trước đó.
                if (ct.getPhong() != null) ct.getPhong().setTrangThai(Phong.CAN_DON);
                Long existingCleaningTask = s.createQuery("""
                                select count(nv.idNhiemVu) from NhiemVuDonPhong nv
                                where nv.datPhongChiTiet.id = :detailId and nv.loaiNhiemVu = 'SAU_TRA_PHONG'
                                """, Long.class).setParameter("detailId", ct.getId()).getSingleResult();
                if (existingCleaningTask == 0) {
                    NhiemVuDonPhong cleaningTask = new NhiemVuDonPhong();
                    cleaningTask.setDatPhongChiTiet(ct);
                    cleaningTask.setLoaiNhiemVu("SAU_TRA_PHONG");
                    cleaningTask.setTrangThai("CHO_XU_LY");
                    cleaningTask.setThoiGianYeuCau(now);
                    NhiemVuDonPhongRepository.phanCongBuongPhong(s, cleaningTask);
                    s.persist(cleaningTask);
                }
                Long memberCardId = s.createQuery("select t.id from TheThanhVien t where t.khachHang.id=:customer and t.trangThai in :activeStatuses", Long.class)
                        .setParameter("customer", dp.getKhachHang().getId())
                        .setParameter("activeStatuses", TRANG_THAI_THE_HOAT_DONG)
                        .setMaxResults(1).uniqueResult();
                HangThanhVienRepository.capNhatHangTheoNam(s, memberCardId);
            }

            // Giữ trạng thái từng phòng độc lập; trạng thái đơn tổng hợp theo các phòng.
            List<DatPhongChiTiet> details = s.createQuery(
                            "select c from DatPhongChiTiet c where c.datPhong.id = :id", DatPhongChiTiet.class)
                    .setParameter("id", dp.getId()).getResultList();
            boolean allOut = !details.isEmpty() && details.stream()
                    .allMatch(d -> DatPhongChiTiet.DA_TRA_PHONG.equals(d.getTrangThai()));
            if (allOut) dp.setSoDem(details.stream().map(DatPhongChiTiet::getThoiGianLuuTru)
                    .filter(Objects::nonNull).max(Integer::compareTo).orElse(dp.getSoDem()));
            boolean anyStaying = details.stream().anyMatch(d -> DatPhongChiTiet.KHACH_DANG_O.equals(d.getTrangThai()));
            boolean anyConfirmed = details.stream().anyMatch(d -> DatPhongChiTiet.DA_XAC_NHAN.equals(d.getTrangThai()));
            boolean anyHeld = details.stream().anyMatch(d -> DatPhongChiTiet.TAM_GIU.equals(d.getTrangThai()));
            String parentStatus = allOut ? DatPhong.DA_TRA_PHONG
                    : anyStaying ? DatPhong.KHACH_DANG_O
                    : anyConfirmed ? DatPhong.DA_XAC_NHAN
                    : anyHeld ? DatPhong.TAM_GIU : current;
            dp.setTrangThaiDon(parentStatus);
            tx.commit();
        } catch (NghiepVuException e) {
            rollbackQuietly(tx, committedBeforeBusinessMessage);
            throw e;
        } catch (RuntimeException e) {
            rollbackQuietly(tx, committedBeforeBusinessMessage);
            throw new RuntimeException("Không thể cập nhật nhận/trả phòng.", e);
        }
    }

    /**
     * Nhân viên xác nhận đơn đặt phòng sau khi đã thanh toán đủ cọc (>= 30% tiền phòng)
     * và hồ sơ kê khai thông tin/giấy tờ của toàn bộ khách lưu trú đều đầy đủ, hợp lệ.
     */
    public void xacNhanDonSauKiemTra(Long idDatPhong) {
        if (idDatPhong == null) throw new NghiepVuException("Thiếu mã đơn đặt phòng.");
        Transaction tx = null;
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            tx = s.beginTransaction();
            DatPhong booking = s.find(DatPhong.class, idDatPhong, LockModeType.PESSIMISTIC_WRITE);
            if (booking == null) throw new NghiepVuException("Không tìm thấy đơn đặt phòng.");
            if (!DatPhong.CHUA_XAC_NHAN.equals(booking.getTrangThai())
                    && !DatPhong.TAM_GIU.equals(booking.getTrangThai()))
                throw new NghiepVuException("Đơn không còn ở trạng thái chờ xác nhận.");
            TaiChinhDatPhong.dongBo(s, idDatPhong);
            if (booking.getTienCoc().compareTo(booking.getTienCocYeuCau()) < 0)
                throw new NghiepVuException("Đơn chưa thanh toán đủ tiền cọc nên chưa thể xác nhận.");

            List<DatPhongChiTiet> rooms = s.createQuery(
                            "select c from DatPhongChiTiet c where c.datPhong.id=:id", DatPhongChiTiet.class)
                    .setParameter("id", idDatPhong).getResultList();
            if (rooms.isEmpty()) throw new NghiepVuException("Đơn chưa có phòng để xác nhận.");
            List<KhachLuuTruChiTiet> guests = s.createQuery("""
                            select g from KhachLuuTruChiTiet g
                            join fetch g.datPhongChiTiet c
                            where c.datPhong.id=:id
                            """, KhachLuuTruChiTiet.class).setParameter("id", idDatPhong).getResultList();
            int expected = rooms.stream().mapToInt(r -> (r.getSoNguoiLon() == null ? 0 : r.getSoNguoiLon())
                    + (r.getSoTreEmDuoi6() == null ? 0 : r.getSoTreEmDuoi6())
                    + (r.getSoTreEmTu6Tuoi() == null ? 0 : r.getSoTreEmTu6Tuoi())).sum();
            if (guests.size() != expected)
                throw new NghiepVuException("Thiếu thông tin khách lưu trú. Hãy bổ sung đủ trước khi xác nhận.");
            for (KhachLuuTruChiTiet guest : guests) {
                if (guest.getNgaySinh() == null || guest.getHoTen() == null || guest.getHoTen().isBlank())
                    throw new NghiepVuException("Hồ sơ khách lưu trú còn thiếu họ tên hoặc ngày sinh.");
                int age = Period.between(guest.getNgaySinh(), booking.getThoiGianNhanPhong().toLocalDate()).getYears();
                if (age >= 14 && (!"CCCD".equals(guest.getLoaiGiayTo())
                        || guest.getSoGiayTo() == null || !guest.getSoGiayTo().trim().matches("^\\d{12}$")))
                    throw new NghiepVuException("Khách từ đủ 14 tuổi phải có số CCCD gồm đúng 12 chữ số trước khi xác nhận.");
                if ("Hộ chiếu".equals(guest.getLoaiGiayTo())
                        && (guest.getSoGiayTo() == null || !guest.getSoGiayTo().trim().matches("^[A-Za-z]\\d{8}$")))
                    throw new NghiepVuException("Số hộ chiếu phải bắt đầu bằng 1 chữ cái và tiếp theo là 8 chữ số.");
                if (age < 14 && !"Không có".equals(guest.getLoaiGiayTo())
                        && (guest.getSoGiayTo() == null || guest.getSoGiayTo().isBlank()))
                    throw new NghiepVuException("Hồ sơ giấy tờ của khách dưới 14 tuổi chưa đầy đủ.");
                if ("Khác".equals(guest.getLoaiGiayTo())
                        && (guest.getSoGiayTo() == null || !guest.getSoGiayTo().startsWith("Tên giấy tờ:")))
                    throw new NghiepVuException("Hồ sơ chọn 'Khác' chưa ghi rõ tên loại giấy tờ.");
            }
            s.createQuery("update DatPhongChiTiet c set c.trangThai=:confirmed "
                            + "where c.datPhong.id=:id and c.trangThai in :pending")
                    .setParameter("confirmed", DatPhongChiTiet.DA_XAC_NHAN)
                    .setParameter("pending", List.of(DatPhongChiTiet.CHUA_XAC_NHAN, DatPhongChiTiet.TAM_GIU,
                            "CHUA_XAC_NHAN", "TAM_GIU", "Chờ xác nhận", "Chờ cọc", "CHO_COC"))
                    .setParameter("id", idDatPhong).executeUpdate();
            booking.setTrangThaiDon(DatPhong.DA_XAC_NHAN);
            tx.commit();
        } catch (NghiepVuException e) {
            rollbackQuietly(tx, false);
            throw e;
        } catch (RuntimeException e) {
            rollbackQuietly(tx, false);
            throw new RuntimeException("Không thể xác nhận đơn đặt phòng.", e);
        }
    }

    /** Rollback nhẹ nếu giao dịch chưa commit, tránh che mất lỗi gốc khi kết nối JDBC đã đóng. */
    private void rollbackQuietly(Transaction tx, boolean alreadyCommitted) {
        if (alreadyCommitted || tx == null) return;
        try {
            if (tx.isActive()) tx.rollback();
        } catch (RuntimeException ignored) {
            // Giữ nguyên lỗi đặt phòng/SQL ban đầu nếu kết nối JDBC đã đóng.
        }
    }

    /**
     * Tính phụ thu nhận phòng sớm hoặc trả phòng muộn theo bậc thời gian chênh lệch:
     * <= 60 phút miễn phí; <= 2h tính 10%; <= 6h tính 30%; <= 9h tính 50%; > 9h tính tròn theo số đêm.
     */
    private BigDecimal tinhPhuThuThoiGian(DatPhong dp, DatPhongChiTiet ct, LocalDateTime actual, boolean checkIn) {
        LocalDateTime standard = checkIn ? dp.getThoiGianNhanPhong() : dp.getThoiGianTraPhong();
        if (standard == null || actual == null) return BigDecimal.ZERO;
        long minutes = checkIn ? Duration.between(actual, standard).toMinutes()
                : Duration.between(standard, actual).toMinutes();
        if (minutes <= 60) return BigDecimal.ZERO;
        BigDecimal nightly = ct.getPhong() == null || ct.getPhong().getLoaiPhong() == null
                || ct.getPhong().getLoaiPhong().getGiaMoiDem() == null
                ? BigDecimal.ZERO : ct.getPhong().getLoaiPhong().getGiaMoiDem();
        if (minutes <= 120) return nightly.multiply(new BigDecimal("0.10")).setScale(0, RoundingMode.HALF_UP);
        if (minutes <= 360) return nightly.multiply(new BigDecimal("0.30")).setScale(0, RoundingMode.HALF_UP);
        if (minutes <= 540) return nightly.multiply(new BigDecimal("0.50")).setScale(0, RoundingMode.HALF_UP);
        long nights = checkIn
                ? Math.max(1, ChronoUnit.DAYS.between(actual.toLocalDate(), standard.toLocalDate()) + 1)
                : Math.max(1, ChronoUnit.DAYS.between(standard.toLocalDate(), actual.toLocalDate()) + 1);
        return nightly.multiply(BigDecimal.valueOf(nights));
    }

    /** Giảm trừ tiền phòng, giảm giá theo tỷ lệ và phụ thu trẻ em cho các đêm chưa sử dụng khi khách trả phòng sớm. */
    private boolean capTienPhongTheoThoiGianLuuTruThucTe(DatPhong booking, DatPhongChiTiet detail, LocalDateTime actualCheckout) {
        if (detail.getThoiGianCheckIn() == null || actualCheckout == null) return false;
        int bookedNights = detail.getThoiGianLuuTru() == null
                ? (booking.getSoDem() == null ? 1 : booking.getSoDem()) : detail.getThoiGianLuuTru();
        int actualNights = (int) Math.max(1, ChronoUnit.DAYS.between(
                detail.getThoiGianCheckIn().toLocalDate(), actualCheckout.toLocalDate()));
        actualNights = Math.min(bookedNights, actualNights);
        int reducedNights = bookedNights - actualNights;
        if (reducedNights <= 0) return false;

        BigDecimal nightlyRate = detail.getPhong() == null || detail.getPhong().getLoaiPhong() == null
                || detail.getPhong().getLoaiPhong().getGiaMoiDem() == null
                ? BigDecimal.ZERO : detail.getPhong().getLoaiPhong().getGiaMoiDem();
        BigDecimal oldRoomTotal = booking.getTienPhong() == null ? BigDecimal.ZERO : booking.getTienPhong();
        BigDecimal roomReduction = nightlyRate.multiply(BigDecimal.valueOf(reducedNights)).min(oldRoomTotal);
        BigDecimal newRoomTotal = oldRoomTotal.subtract(roomReduction).max(BigDecimal.ZERO);
        BigDecimal oldDiscount = booking.getGiamGia() == null ? BigDecimal.ZERO : booking.getGiamGia();
        BigDecimal newDiscount = oldRoomTotal.signum() > 0
                ? oldDiscount.multiply(newRoomTotal).divide(oldRoomTotal, 0, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        booking.setTienPhong(newRoomTotal);
        booking.setGiamGia(newDiscount);

        BigDecimal childSurchargeReduction = BigDecimal.valueOf(150_000L)
                .multiply(BigDecimal.valueOf(detail.getSoTreEmTu6Tuoi() == null ? 0 : detail.getSoTreEmTu6Tuoi()))
                .multiply(BigDecimal.valueOf(reducedNights));
        BigDecimal currentFees = booking.getPhiDichVu() == null ? BigDecimal.ZERO : booking.getPhiDichVu();
        booking.setPhiDichVu(currentFees.subtract(childSurchargeReduction).max(BigDecimal.ZERO));
        detail.setThoiGianLuuTru(actualNights);
        return true;
    }

    /** Ghi nhận hoàn tiền phần thu dư (nếu tổng đã thu vượt tổng chi phí thực tế của đơn). */
    private void hoanPhanThuDuNeuCo(Session session, DatPhong booking) {
        BigDecimal services = session.createQuery("""
                        select coalesce(sum(sd.thanh_tien - coalesce(sd.tien_giam_gia, 0)), 0)
                        from SuDungDichVu sd where sd.datPhong.id = :id
                        """, BigDecimal.class).setParameter("id", booking.getId()).getSingleResult();
        BigDecimal room = booking.getTienPhong() == null ? BigDecimal.ZERO : booking.getTienPhong();
        BigDecimal discount = booking.getGiamGia() == null ? BigDecimal.ZERO : booking.getGiamGia();
        BigDecimal fees = booking.getPhiDichVu() == null ? BigDecimal.ZERO : booking.getPhiDichVu();
        BigDecimal charges = room.subtract(discount).add(fees)
                .add(services == null ? BigDecimal.ZERO : services).max(BigDecimal.ZERO);
        BigDecimal netCollected = booking.getTienCoc() == null ? BigDecimal.ZERO : booking.getTienCoc();
        BigDecimal refund = netCollected.subtract(charges).max(BigDecimal.ZERO);
        if (refund.signum() > 0) ghiNhanHoanTien(session, booking, refund);
    }

    private String dinhDangTien(BigDecimal amount) {
        return String.format(Locale.forLanguageTag("vi-VN"), "%,.0f ₫", amount);
    }

    public LichSuDatPhong layLichSuHuy(Long idDatPhong) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return timLichSuHuy(s, idDatPhong);
        }
    }

    public LichSuDatPhong layLichSuDatPhong(Long idDatPhong) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return s.createQuery("from LichSuDatPhong l where l.idDatPhong=:id", LichSuDatPhong.class)
                    .setParameter("id", idDatPhong).uniqueResult();
        }
    }

    private void kiemTraKhoangNgay(LocalDate nhan, LocalDate tra) {
        if (nhan == null || tra == null) throw new NghiepVuException("Vui lòng chọn ngày nhận và ngày trả phòng.");
        if (!tra.isAfter(nhan)) throw new NghiepVuException("Ngày trả phòng phải sau ngày nhận phòng ít nhất 1 ngày.");
        if (ChronoUnit.DAYS.between(nhan, tra) > 30)
            throw new NghiepVuException("Mỗi đơn đặt phòng tối đa 30 đêm.");
        LocalDateTime scheduledCheckIn = nhan.atTime(GIO_NHAN_PHONG);
        if (scheduledCheckIn.isBefore(LocalDateTime.now()))
            throw new NghiepVuException("Giờ nhận phòng dự kiến phải sau thời điểm tạo đơn. Chọn ngày nhận mới rồi thử lại.");
    }

    private void kiemTraYeuCau(YeuCauDatPhong yc) {
        if (yc == null) throw new NghiepVuException("Thiếu thông tin đặt phòng.");
        boolean taoKhachMoi = yc.idKhachHang() == null;
        if (taoKhachMoi && (yc.khachHangMoiHoTen() == null || yc.khachHangMoiHoTen().isBlank()
                || yc.khachHangMoiSoDienThoai() == null || yc.khachHangMoiSoDienThoai().isBlank()
                || yc.khachHangMoiEmail() == null || yc.khachHangMoiEmail().isBlank()))
            throw new NghiepVuException("Chọn khách hàng hiện có hoặc nhập họ tên, số điện thoại và email khách hàng mới.");
        if (taoKhachMoi && (yc.khachHangMoiHoTen().trim().length() > 150
                || yc.khachHangMoiSoDienThoai().trim().length() > 20
                || yc.khachHangMoiEmail().trim().length() > 150))
            throw new NghiepVuException("Thông tin khách hàng mới vượt quá độ dài cho phép.");
        kiemTraKhoangNgay(yc.ngayNhan(), yc.ngayTra());
        if (yc.phongs() == null || yc.phongs().isEmpty()) throw new NghiepVuException("Vui lòng chọn ít nhất 1 phòng.");

        Set<Long> daThay = new HashSet<>();
        for (PhongYeuCau p : yc.phongs()) {
            if (p.idPhong() == null || !daThay.add(p.idPhong()))
                throw new NghiepVuException("Danh sách phòng bị trống hoặc trùng lặp.");
            if (p.soNguoiLon() < 1) throw new NghiepVuException("Mỗi phòng cần ít nhất 1 người lớn.");
            if (p.soTreEmDuoi6() < 0 || p.soTreEmDuoi6() > 2) throw new NghiepVuException("Trẻ dưới 6 tuổi: 0 đến 2 trẻ/phòng.");
            if (p.soTreEmTu6Tuoi() < 0 || p.soTreEmTu6Tuoi() > 2) throw new NghiepVuException("Trẻ từ 6 đến 11 tuổi: 0 đến 2 trẻ/phòng.");
            if (p.soTreEmDuoi6() + p.soTreEmTu6Tuoi() > 2) throw new NghiepVuException("Mỗi phòng chỉ nhận tối đa 2 trẻ em dưới 12 tuổi.");
            int expectedGuests = p.soNguoiLon() + p.soTreEmDuoi6() + p.soTreEmTu6Tuoi();
            if (expectedGuests > 20) throw new NghiepVuException("Số người lưu trú vượt giới hạn mỗi phòng.");
            if (p.khachLuuTru() == null || p.khachLuuTru().size() != expectedGuests)
                throw new NghiepVuException("Cần kê khai đúng thông tin của tất cả người lưu trú trong từng phòng.");
            for (KhachLuuTruYeuCau guest : p.khachLuuTru()) {
                if (guest == null || guest.hoTen() == null || guest.hoTen().isBlank() || guest.hoTen().length() > 150
                        || guest.ngaySinh() == null || guest.ngaySinh().isAfter(LocalDate.now())
                        || guest.quocTich() == null || guest.quocTich().isBlank() || guest.quocTich().length() > 60
                        || guest.loaiGiayTo() == null || !Set.of("CCCD", "Hộ chiếu", "Khác", "Không có").contains(guest.loaiGiayTo())
                        || (!"Không có".equals(guest.loaiGiayTo()) && (guest.soGiayTo() == null || guest.soGiayTo().isBlank())))
                    throw new NghiepVuException("Thông tin một khách lưu trú chưa hợp lệ hoặc còn thiếu.");
            }
        }
    }

    private KhachHang taoKhachHangMoi(Session session, YeuCauDatPhong yc) {
        String phone = yc.khachHangMoiSoDienThoai().trim();
        Long duplicatePhone = session.createQuery("select count(k.id) from KhachHang k where k.soDienThoai = :phone", Long.class)
                .setParameter("phone", phone).getSingleResult();
        if (duplicatePhone > 0)
            throw new NghiepVuException("Số điện thoại đã thuộc khách hàng có sẵn. Hãy chọn khách hàng đó trong danh sách.");
        Long duplicateStaffPhone = session.createQuery("select count(nv.idNhanVien) from NhanVien nv where nv.soDienThoai = :phone", Long.class)
                .setParameter("phone", phone).getSingleResult();
        if (duplicateStaffPhone > 0)
            throw new NghiepVuException("Số điện thoại này đã thuộc nhân viên. Vui lòng kiểm tra lại.");

        String email = yc.khachHangMoiEmail() == null ? "" : yc.khachHangMoiEmail().trim().toLowerCase(Locale.ROOT);
        if (email.isBlank()) throw new NghiepVuException("Vui lòng nhập email khách hàng mới.");
        if (email.length() > 150) throw new NghiepVuException("Email khách hàng tối đa 150 ký tự.");
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
            throw new NghiepVuException("Email khách hàng không đúng định dạng.");
        Long duplicateEmail = session.createQuery("select count(k.id) from KhachHang k where lower(k.email) = :email", Long.class)
                .setParameter("email", email).getSingleResult();
        if (duplicateEmail > 0)
            throw new NghiepVuException("Email đã thuộc khách hàng có sẵn. Hãy chọn khách hàng đó trong danh sách.");

        KhachHang customer = new KhachHang();
        customer.setHoTen(yc.khachHangMoiHoTen().trim());
        customer.setSoDienThoai(phone);
        customer.setEmail(email);
        customer.setThoiGianTao(LocalDateTime.now());
        KhachHangRepository.ganHoacTaoTaiKhoanKhachHang(session, customer);
        if (customer.getNguoiDung() == null)
            throw new NghiepVuException("Không thể tạo hồ sơ khách hàng khi chưa có tài khoản người dùng.");
        session.persist(customer);
        session.flush();
        return customer;
    }

    /** Đơn chưa xác nhận hết hạn sau 30 phút kể từ lúc tạo nếu chưa thanh toán đủ cọc. */
    public int giaiPhongDatChoHetHan() {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Transaction tx = s.beginTransaction();
            int count = giaiPhongDatChoHetHan(s);
            tx.commit();
            return count;
        }
    }

    private int giaiPhongDatChoHetHan(Session s) {
        if (bangGiuChoPhongTonTai(s)) {
            s.createNativeQuery("DELETE FROM dbo.giu_cho_phong WHERE thoi_gian_het_han<=:now")
                    .setParameter("now", LocalDateTime.now()).executeUpdate();
        }
        // Không tự xác nhận đơn khi thanh toán đủ cọc. Lễ tân/quản lý/admin xác nhận sau khi kiểm tra hồ sơ.
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(THOI_GIAN_GIU_PHONG_PHUT);
        @SuppressWarnings("unchecked")
        List<Number> expiredIdRows = s.createNativeQuery("""
                        SELECT d.id_dat_phong
                        FROM dbo.dat_phong d WITH (UPDLOCK, ROWLOCK)
                        WHERE d.trang_thai IN (N'Chưa xác nhận', 'CHUA_XAC_NHAN', N'Chờ cọc', 'CHO_COC', N'Chờ xác nhận', N'Tạm giữ', 'TAM_GIU')
                          AND (
                            NOT EXISTS (SELECT 1 FROM dbo.lich_su_dat_phong ls WHERE ls.id_dat_phong=d.id_dat_phong)
                            OR EXISTS (SELECT 1 FROM dbo.lich_su_dat_phong ls
                                       WHERE ls.id_dat_phong=d.id_dat_phong AND ls.thoi_gian_dat_phong < :cutoff)
                          )
                          AND COALESCE(d.tien_coc, 0) < ROUND(COALESCE(d.tien_phong, 0) * 0.30, 0)
                          AND COALESCE((
                                SELECT SUM(t.tien_thanh_toan) FROM dbo.thanh_toan t
                                WHERE t.id_dat_phong=d.id_dat_phong
                                  AND t.trang_thai IN (N'Thành công', 'THANH_CONG')
                          ), 0) < ROUND(COALESCE(d.tien_phong, 0) * 0.30, 0)
                        """)
                .setParameter("cutoff", cutoff).getResultList();
        int count = 0;
        for (Number expiredIdRow : expiredIdRows) {
            Long id = expiredIdRow.longValue();
            s.createNativeQuery("""
                    UPDATE dbo.dat_phong_chi_tiet SET trang_thai=N'Không thành công'
                    WHERE id_dat_phong=:id AND trang_thai IN (N'Chưa xác nhận', 'CHUA_XAC_NHAN', N'Chờ cọc', 'CHO_COC', N'Chờ xác nhận', N'Tạm giữ', 'TAM_GIU')
                    """).setParameter("id", id).executeUpdate();
            count += s.createNativeQuery("""
                    UPDATE dbo.dat_phong SET trang_thai=N'Không thành công'
                    WHERE id_dat_phong=:id AND trang_thai IN (N'Chưa xác nhận', 'CHUA_XAC_NHAN', N'Chờ cọc', 'CHO_COC', N'Chờ xác nhận', N'Tạm giữ', 'TAM_GIU')
                    """).setParameter("id", id).executeUpdate();
        }
        return count;
    }

    private boolean bangGiuChoPhongTonTai(Session s) {
        Number exists = (Number) s.createNativeQuery(
                "SELECT CASE WHEN OBJECT_ID(N'dbo.giu_cho_phong', N'U') IS NULL THEN 0 ELSE 1 END")
                .getSingleResult();
        return exists.intValue() == 1;
    }

    /** Chuyển các đơn đã xác nhận nhưng quá hạn nhận phòng 1 giờ (sau 15:00) sang trạng thái 'Không đến' và trả phòng về 'Sẵn sàng'. */
    public int capNhatDonKhongDen() {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Transaction tx = s.beginTransaction();
            int count = capNhatDonKhongDen(s);
            tx.commit();
            return count;
        }
    }

    private int capNhatDonKhongDen(Session s) {
        List<DatPhong> due = s.createQuery("""
                        select distinct d from DatPhong d left join fetch d.chiTiet
                        where d.trangThai in :confirmedStatuses and d.thoiGianNhanPhong < :deadline
                        """, DatPhong.class)
                .setParameter("confirmedStatuses", TRANG_THAI_DA_XAC_NHAN)
                .setParameter("deadline", LocalDateTime.now().minusHours(1)).getResultList();
        int count = 0;
        for (DatPhong dp : due) {
            boolean changed = false;
            for (DatPhongChiTiet ct : dp.getChiTiet()) {
                if (trangThaiLa(ct.getTrangThai(), DatPhongChiTiet.DA_XAC_NHAN, "DA_XAC_NHAN")) {
                    ct.setTrangThai(DatPhongChiTiet.KHONG_DEN);
                    if (ct.getPhong() != null) ct.getPhong().setTrangThai(Phong.SAN_SANG);
                    changed = true;
                }
            }
            if (!changed) continue;
            boolean allNoShow = dp.getChiTiet().stream()
                    .allMatch(c -> trangThaiLa(c.getTrangThai(), DatPhongChiTiet.KHONG_DEN, "KHONG_DEN"));
            boolean anyStaying = dp.getChiTiet().stream()
                    .anyMatch(c -> trangThaiLa(c.getTrangThai(), DatPhongChiTiet.KHACH_DANG_O, "KHACH_DANG_O"));
            boolean anyConfirmed = dp.getChiTiet().stream()
                    .anyMatch(c -> trangThaiLa(c.getTrangThai(), DatPhongChiTiet.DA_XAC_NHAN, "DA_XAC_NHAN"));
            dp.setTrangThaiDon(allNoShow ? DatPhong.KHONG_DEN
                    : anyStaying ? DatPhong.KHACH_DANG_O
                    : anyConfirmed ? DatPhong.DA_XAC_NHAN : DatPhong.KHONG_DEN);
            count++;
        }
        return count;
    }

    private boolean trangThaiLa(String actual, String vietnamese, String legacy) {
        return actual != null && (vietnamese.equalsIgnoreCase(actual.trim()) || legacy.equalsIgnoreCase(actual.trim()));
    }

    private BigDecimal phanTram(BigDecimal soTien, int phanTram) {
        return soTien.multiply(BigDecimal.valueOf(phanTram)).divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
    }

    /** Chuyển thông báo lỗi từ SQL Server trigger (trùng phòng / vượt sức chứa) sang {@link NghiepVuException} thân thiện. */
    private RuntimeException chuyenLoiTrigger(RuntimeException e) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            String m = t.getMessage();
            if (m != null && (m.contains("Phong da duoc dat") || m.contains("So nguoi vuot suc chua")))
                return new NghiepVuException(m.contains("Phong da duoc dat")
                        ? "Phòng vừa được người khác đặt trong khoảng thời gian này. Vui lòng chọn phòng khác."
                        : "Số người vượt quá sức chứa của phòng.");
        }
        return e;
    }
}
