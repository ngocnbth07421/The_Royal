package repository;

import controller.NghiepVuException;
import entity.DatPhong;
import entity.KhachHang;
import entity.KhachHangMaGiamGia;
import entity.MaGiamGia;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateConfig;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Repository quản lý mã giảm giá ({@link MaGiamGia}):
 * tra cứu, tạo mới kèm kiểm tra quy tắc nghiệp vụ, bật/tắt trạng thái,
 * tự động ngưng mã hết hạn/hết lượt và gợi ý mã tối ưu cho hóa đơn/dịch vụ.
 */
public class MaGiamGiaRepository {
    private static final List<String> ACTIVE_CARD_STATUSES = List.of("Hoạt động", "HOAT_DONG");

    /** DTO kết quả gợi ý mã giảm giá cho hóa đơn, kèm số tiền giảm và mức tiết kiệm thêm so với ưu đãi hiện tại. */
    public static class GoiYMaGiamGia {
        private final MaGiamGia ma;
        private final BigDecimal soTienGiam;
        private final BigDecimal soTienTietKiemThem;
        private final boolean totNhat;

        public GoiYMaGiamGia(MaGiamGia ma, BigDecimal soTienGiam, BigDecimal soTienTietKiemThem, boolean totNhat) {
            this.ma = ma;
            this.soTienGiam = soTienGiam;
            this.soTienTietKiemThem = soTienTietKiemThem;
            this.totNhat = totNhat;
        }

        public MaGiamGia getMa() { return ma; }
        public String getMaGiamGia() { return ma.getMaGiamGia(); }
        public String getPhamViApDung() { return ma.getPhamViApDung(); }
        public String getLoaiGiamGia() { return ma.getLoaiGiamGia(); }
        public BigDecimal getGiaTri() { return ma.getGiaTri(); }
        public Integer getSoLuotConDung() { return ma.getSoLuotConDung(); }
        public BigDecimal getSoTienGiam() { return soTienGiam; }
        public BigDecimal getSoTienTietKiemThem() { return soTienTietKiemThem; }
        public boolean isTotNhat() { return totNhat; }
    }

    /** DTO chứa thông tin hỗ trợ tính/chọn mã giảm giá dịch vụ cho một đơn đặt phòng trên giao diện. */
    public static class ThongTinHoTroMaDichVu {
        private final int tierServicePercent;
        private final BigDecimal baseOrderTotal;
        private final String eligibleCouponCodesJoined;

        public ThongTinHoTroMaDichVu(int tierServicePercent, BigDecimal baseOrderTotal, Collection<String> eligibleCodes) {
            this.tierServicePercent = tierServicePercent;
            this.baseOrderTotal = baseOrderTotal;
            this.eligibleCouponCodesJoined = eligibleCodes == null || eligibleCodes.isEmpty()
                    ? "" : String.join("|", eligibleCodes);
        }

        public int getTierServicePercent() { return tierServicePercent; }
        public BigDecimal getBaseOrderTotal() { return baseOrderTotal; }
        public String getEligibleCouponCodesJoined() { return eligibleCouponCodesJoined; }
    }
    private Session getSession() {
        return HibernateConfig.getFACTORY().openSession();
    }

    /** Lấy toàn bộ danh sách mã giảm giá. */
    public List<MaGiamGia> findAll() {
        return search(null, null);
    }

    /**
     * Lấy danh sách mã giảm giá loại "chỉ dành cho khách được cấp" hiện còn hiệu lực và còn lượt
     * để quản lý chọn khi cấp mã cho khách hàng.
     */
    public List<MaGiamGia> findCurrentlyUsable() {
        ngungMaHetHanVaHetLuot();
        // Thời gian hiệu lực mã tính theo giờ Việt Nam (giờ địa phương khách sạn), không phụ thuộc timezone server.
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        try (Session session = getSession()) {
            // Lọc trước theo lượt/thời gian ở DB, sau đó lọc các cờ điều kiện bằng Java an toàn với giá trị NULL ở DB cũ.
            return session.createQuery("""
                    SELECT m FROM MaGiamGia m LEFT JOIN FETCH m.hangThanhVien
                    WHERE m.soLuotConDung > 0
                      AND m.batDauLuc <= :now AND m.ketThucLuc > :now
                    ORDER BY m.id DESC
                    """, MaGiamGia.class)
                    .setParameter("now", now)
                    .getResultList()
                    .stream()
                    .filter(m -> MaGiamGia.HOAT_DONG.equals(m.getTrangThai()) || "HOAT_DONG".equals(m.getTrangThai()))
                    .filter(m -> Boolean.TRUE.equals(m.getChiDanhChoKhachDuocCap()))
                    .filter(m -> m.getHangThanhVien() == null)
                    .filter(m -> !Boolean.TRUE.equals(m.getYeuCauTaiKhoanMoi()))
                    .filter(m -> !Boolean.TRUE.equals(m.getChiDanhChoKhachChuaCoHang()))
                    .toList();
        }
    }

    /** Lấy danh sách các mã giảm giá phạm vi tiền dịch vụ đang hoạt động, còn lượt và trong thời gian hiệu lực. */
    public List<MaGiamGia> findCurrentlyUsableServiceCoupons() {
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        try (Session session = getSession()) {
            return session.createQuery("""
                            SELECT m FROM MaGiamGia m LEFT JOIN FETCH m.hangThanhVien
                            ORDER BY m.id DESC
                            """, MaGiamGia.class)
                    .getResultList()
                    .stream()
                    .filter(m -> laPhamViDichVu(m.getPhamViApDung()))
                    .filter(m -> laMaDangHoatDong(m.getTrangThai()))
                    .filter(m -> m.getSoLuotConDung() != null && m.getSoLuotConDung() > 0)
                    .filter(m -> m.getBatDauLuc() != null && !m.getBatDauLuc().isAfter(now))
                    .filter(m -> m.getKetThucLuc() != null && m.getKetThucLuc().isAfter(now))
                    .toList();
        }
    }

    private boolean laPhamViDichVu(String phamVi) {
        if (phamVi == null) return false;
        String normalized = phamVi.trim().toUpperCase(Locale.ROOT);
        return "TIEN_DICH_VU".equals(normalized)
                || "TIỀN DỊCH VỤ".equals(normalized)
                || "TIEN DICH VU".equals(normalized);
    }

    private boolean laMaDangHoatDong(String trangThai) {
        if (trangThai == null) return false;
        String normalized = trangThai.trim().toUpperCase(Locale.ROOT);
        return "HOẠT ĐỘNG".equals(normalized) || "HOAT_DONG".equals(normalized);
    }

    /** Tìm kiếm mã giảm giá theo từ khóa mã code và trạng thái. */
    public List<MaGiamGia> search(String tuKhoa, String trangThai) {
        return search(tuKhoa, trangThai, null, null, null);
    }

    /** Tìm kiếm mã giảm giá theo từ khóa, trạng thái, ID hạng thành viên và khoảng thời gian hiệu lực. */
    public List<MaGiamGia> search(String tuKhoa, String trangThai, Long idHangThanhVien,
                                  LocalDateTime tuLuc, LocalDateTime denLuc) {
        return searchByTierFilter(tuKhoa, trangThai, idHangThanhVien == null ? null : idHangThanhVien.toString(), tuLuc, denLuc);
    }

    /**
     * Tìm kiếm mã giảm giá hỗ trợ bộ lọc hạng dạng chuỗi ("NULL" = chỉ khách chưa có hạng, hoặc ID hạng).
     * Tự động cập nhật ngưng các mã đã hết hạn/hết lượt trước khi truy vấn.
     */
    public List<MaGiamGia> searchByTierFilter(String tuKhoa, String trangThai, String hangFilter,
                                               LocalDateTime tuLuc, LocalDateTime denLuc) {
        ngungMaHetHanVaHetLuot();
        try (Session session = getSession()) {
            StringBuilder hql = new StringBuilder("SELECT m FROM MaGiamGia m LEFT JOIN FETCH m.hangThanhVien WHERE 1 = 1");
            if (tuKhoa != null && !tuKhoa.isBlank()) {
                hql.append(" AND LOWER(m.maGiamGia) LIKE :kw");
            }
            if (trangThai != null && !trangThai.isBlank()) {
                if ("Hoạt động".equals(trangThai) || "HOAT_DONG".equals(trangThai)) {
                    hql.append(" AND m.trangThai IN ('Hoạt động', 'HOAT_DONG')");
                } else {
                    hql.append(" AND m.trangThai IN ('Ngưng', 'NGUNG')");
                }
            }
            boolean filterUnranked = "NULL".equals(hangFilter);
            Long idHangThanhVien = null;
            if (hangFilter != null && !hangFilter.isBlank()) {
                if (filterUnranked) hql.append(" AND m.chiDanhChoKhachChuaCoHang = true");
                else {
                    idHangThanhVien = Long.valueOf(hangFilter);
                    hql.append(" AND m.hangThanhVien.idHangThanhVien = :idHang");
                }
            }
            if (tuLuc != null) hql.append(" AND m.batDauLuc >= :tuLuc");
            if (denLuc != null) hql.append(" AND m.ketThucLuc <= :denLuc");
            hql.append(" ORDER BY m.id DESC");
            var q = session.createQuery(hql.toString(), MaGiamGia.class);
            if (tuKhoa != null && !tuKhoa.isBlank()) {
                q.setParameter("kw", "%" + tuKhoa.trim().toLowerCase() + "%");
            }
            if (idHangThanhVien != null) q.setParameter("idHang", idHangThanhVien);
            if (tuLuc != null) q.setParameter("tuLuc", tuLuc);
            if (denLuc != null) q.setParameter("denLuc", denLuc);
            return q.list();
        }
    }

    /** Tìm mã giảm giá theo ID (fetch sẵn hạng thành viên). */
    public MaGiamGia findById(Long id) {
        try (Session session = getSession()) {
            return session.createQuery("SELECT m FROM MaGiamGia m LEFT JOIN FETCH m.hangThanhVien WHERE m.id = :id", MaGiamGia.class)
                    .setParameter("id", id).uniqueResult();
        }
    }

    /** Tìm mã giảm giá theo chuỗi mã code chính xác. */
    public MaGiamGia findByMaCode(String maCode) {
        try (Session session = getSession()) {
            return session.createQuery(
                            "FROM MaGiamGia WHERE maGiamGia = :ma", MaGiamGia.class)
                    .setParameter("ma", maCode)
                    .uniqueResult();
        }
    }

    /** Lưu mã giảm giá mới; chặn chỉnh sửa mã đã tồn tại để đảm bảo tính minh bạch lịch sử khuyến mãi. */
    public void saveOrUpdate(MaGiamGia mgg) {
        if (mgg.getId() != null) throw new NghiepVuException("Mã giảm giá đã tạo chỉ được xem, không thể chỉnh sửa.");
        Transaction transaction = null;
        try (Session session = getSession()) {
            transaction = session.beginTransaction();
            if (mgg.getId() == null) {
                session.persist(mgg);
            } else {
                session.merge(mgg);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw new RuntimeException("Lỗi lưu mã giảm giá", e);
        }
    }

    /** Chuyển đổi trạng thái giữa Hoạt động và Ngưng; chặn kích hoạt lại nếu mã chưa đến ngày, đã hết hạn hoặc hết lượt. */
    public void doiTrangThai(Long id) {
        ngungMaHetHanVaHetLuot();
        Transaction transaction = null;
        try (Session session = getSession()) {
            transaction = session.beginTransaction();
            MaGiamGia mgg = session.find(MaGiamGia.class, id);
            if (mgg == null) throw new NghiepVuException("Không tìm thấy mã giảm giá.");
            boolean dangHoatDong = "Hoạt động".equals(mgg.getTrangThai()) || "HOAT_DONG".equals(mgg.getTrangThai());
            if (!dangHoatDong && !mgg.getCoTheKichHoat()) {
                throw new NghiepVuException("Mã chưa đến ngày bắt đầu, đã hết hạn hoặc hết lượt nên không thể kích hoạt.");
            }
            mgg.setTrangThai(dangHoatDong ? MaGiamGia.NGUNG : MaGiamGia.HOAT_DONG);
            session.merge(mgg);
            transaction.commit();
        } catch (NghiepVuException e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw e;
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw new RuntimeException("Lỗi đổi trạng thái mã giảm giá", e);
        }
    }

    /** Không hỗ trợ xóa cứng mã giảm giá nhằm bảo toàn dữ liệu hóa đơn/lịch sử; hướng dẫn chuyển sang Ngưng. */
    public void delete(Long id) {
        throw new NghiepVuException("Mã giảm giá không thể xóa; hãy chuyển sang trạng thái Ngưng.");
    }

    public List<MaGiamGia> layDanhSach() { return findAll(); }
    public List<MaGiamGia> layDanhSach(String tuKhoa, String trangThai) { return search(tuKhoa, trangThai); }
    public List<MaGiamGia> layDanhSach(String tuKhoa, String trangThai, Long idHangThanhVien,
                                       LocalDateTime tuLuc, LocalDateTime denLuc) {
        return search(tuKhoa, trangThai, idHangThanhVien, tuLuc, denLuc);
    }
    public List<MaGiamGia> layDanhSachTheoHang(String tuKhoa, String trangThai, String hangFilter,
                                               LocalDateTime tuLuc, LocalDateTime denLuc) {
        return searchByTierFilter(tuKhoa, trangThai, hangFilter, tuLuc, denLuc);
    }
    public MaGiamGia timTheoId(Long id) { return findById(id); }

    /**
     * Kiểm tra đầy đủ quy tắc nghiệp vụ (mã duy nhất, chỉ chọn tối đa 1 điều kiện đối tượng,
     * giá trị giảm hợp lệ, bội số 1.000 đ, khoảng ngày hợp lệ theo giờ VN) rồi tạo mới mã giảm giá.
     */
    public void luuMaGiamGia(MaGiamGia mgg) {
        if (mgg.getId() != null) throw new NghiepVuException("Mã giảm giá đã tạo chỉ được xem, không thể chỉnh sửa.");
        if (mgg.getMaGiamGia() == null || mgg.getMaGiamGia().trim().isEmpty()) {
            throw new NghiepVuException("Mã giảm giá không được để trống.");
        }
        int soDieuKien = (mgg.getHangThanhVien() != null ? 1 : 0)
                + (Boolean.TRUE.equals(mgg.getChiDanhChoKhachDuocCap()) ? 1 : 0)
                + (Boolean.TRUE.equals(mgg.getChiDanhChoKhachChuaCoHang()) ? 1 : 0)
                + (Boolean.TRUE.equals(mgg.getYeuCauTaiKhoanMoi()) ? 1 : 0);
        if (soDieuKien > 1)
            throw new NghiepVuException("Mã giảm giá chỉ được chọn một điều kiện sử dụng.");
        String code = mgg.getMaGiamGia().trim().toUpperCase();
        MaGiamGia trung = findByMaCode(code);
        if (trung != null && (mgg.getId() == null || !trung.getId().equals(mgg.getId()))) {
            throw new NghiepVuException("Mã giảm giá '" + code + "' đã tồn tại trên hệ thống.");
        }

        if (mgg.getGiaTri() == null || mgg.getGiaTri().compareTo(BigDecimal.ZERO) <= 0) {
            throw new NghiepVuException("Giá trị giảm phải lớn hơn 0.");
        }

        if ("PHAN_TRAM".equals(mgg.getLoaiGiamGia()) || "Phần trăm".equals(mgg.getLoaiGiamGia())) {
            if (mgg.getGiaTri().stripTrailingZeros().scale() > 0 || mgg.getGiaTri().compareTo(new BigDecimal("100")) > 0) {
                throw new NghiepVuException("Mức giảm theo phần trăm phải là số nguyên từ 1% đến 100%.");
            }
        } else if ("Số tiền".equals(mgg.getLoaiGiamGia()) || "SO_TIEN".equals(mgg.getLoaiGiamGia())) {
            if (mgg.getGiaTri().stripTrailingZeros().scale() > 0
                    || mgg.getGiaTri().remainder(new BigDecimal("1000")).compareTo(BigDecimal.ZERO) != 0)
                throw new NghiepVuException("Mức giảm bằng tiền phải chia hết cho 1.000 ₫.");
        } else throw new NghiepVuException("Loại giảm giá không hợp lệ.");

        if (mgg.getDonHangToiThieu() == null || mgg.getDonHangToiThieu().signum() < 0
                || mgg.getDonHangToiThieu().stripTrailingZeros().scale() > 0
                || mgg.getDonHangToiThieu().remainder(new BigDecimal("1000")).signum() != 0)
            throw new NghiepVuException("Tổng đơn tối thiểu phải là bội số của 1.000 ₫.");
        if ("PHAN_TRAM".equals(mgg.getLoaiGiamGia()) || "Phần trăm".equals(mgg.getLoaiGiamGia())) {
            if (mgg.getGiaTriToiDa() != null && (mgg.getGiaTriToiDa().signum() <= 0
                    || mgg.getGiaTriToiDa().stripTrailingZeros().scale() > 0
                    || mgg.getGiaTriToiDa().remainder(new BigDecimal("1000")).signum() != 0))
                throw new NghiepVuException("Mức giảm tối đa phải là bội số của 1.000 ₫.");
        } else if (mgg.getGiaTriToiDa() != null) {
            throw new NghiepVuException("Mức giảm tối đa chỉ áp dụng cho mã giảm theo phần trăm.");
        }
        if (!"TIEN_PHONG".equals(mgg.getPhamViApDung()) && !"TIEN_DICH_VU".equals(mgg.getPhamViApDung()))
            throw new NghiepVuException("Chọn phạm vi áp dụng tiền phòng hoặc tiền dịch vụ.");
        if (mgg.getSoLuong() == null || mgg.getSoLuong() <= 0)
            throw new NghiepVuException("Số lượng mã ban đầu phải lớn hơn 0.");
        mgg.setSoLuotConDung(mgg.getSoLuong());
        if (mgg.getBatDauLuc() == null || mgg.getKetThucLuc() == null
                || !mgg.getKetThucLuc().isAfter(mgg.getBatDauLuc())) {
            throw new NghiepVuException("Ngày kết thúc phải sau ngày bắt đầu.");
        }
        java.time.LocalDate ngayBatDau = mgg.getBatDauLuc().toLocalDate();
        java.time.LocalDate ngayKetThuc = mgg.getKetThucLuc().toLocalDate().minusDays(1);
        if (ngayBatDau.isBefore(java.time.LocalDate.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh"))))
            throw new NghiepVuException("Ngày bắt đầu phải là hôm nay hoặc một ngày trong tương lai.");
        if (!ngayKetThuc.isAfter(ngayBatDau))
            throw new NghiepVuException("Ngày kết thúc phải sau ngày bắt đầu.");
        mgg.setMaGiamGia(code);
        saveOrUpdate(mgg);
    }

    /**
     * Gợi ý các mã giảm giá hợp lệ và có lợi hơn ưu đãi hiện tại cho một đơn đặt phòng.
     * Sắp xếp giảm dần theo số tiền giảm, sau đó theo mức tiết kiệm thêm và đánh dấu mã đứng đầu là {@code totNhat = true}.
     */
    public List<GoiYMaGiamGia> goiYMaChoHoaDon(Long idDatPhong) {
        if (idDatPhong == null) return List.of();
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        try (Session session = getSession()) {
            DatPhong booking = session.createQuery(
                            "select d from DatPhong d join fetch d.khachHang where d.id=:id", DatPhong.class)
                    .setParameter("id", idDatPhong).uniqueResult();
            if (booking == null || booking.getMaGiamGia() != null || booking.getKhachHang() == null) return List.of();

            BigDecimal roomPrice = zero(booking.getTienPhong()).max(BigDecimal.ZERO);
            BigDecimal currentRoomDiscount = zero(booking.getGiamGia()).max(BigDecimal.ZERO);
            BigDecimal serviceGross = zero(session.createQuery("""
                            select coalesce(sum(sd.thanh_tien), 0)
                            from SuDungDichVu sd where sd.datPhong.id=:id
                            """, BigDecimal.class).setParameter("id", idDatPhong).getSingleResult()).max(BigDecimal.ZERO);
            BigDecimal currentServiceDiscount = zero(session.createQuery("""
                            select coalesce(sum(sd.tien_giam_gia), 0)
                            from SuDungDichVu sd where sd.datPhong.id=:id
                            """, BigDecimal.class).setParameter("id", idDatPhong).getSingleResult()).max(BigDecimal.ZERO);
            BigDecimal serviceNet = serviceGross.subtract(currentServiceDiscount).max(BigDecimal.ZERO);
            BigDecimal orderTotal = roomPrice.subtract(currentRoomDiscount)
                    .add(zero(booking.getPhiDichVu())).add(serviceNet).max(BigDecimal.ZERO);

            KhachHang customer = booking.getKhachHang();
            Long tierId = layHangKhachHang(session, customer.getId());
            Set<Long> grantedIds = layMaDuocCapChoKhach(session, customer.getId());

            List<MaGiamGia> candidates = session.createQuery("""
                            SELECT m FROM MaGiamGia m LEFT JOIN FETCH m.hangThanhVien
                            ORDER BY m.id DESC
                            """, MaGiamGia.class)
                    .getResultList()
                    .stream()
                    .filter(m -> maDangHieuLucTheoThoiGian(m, now))
                    .toList();

            List<GoiYMaGiamGia> matches = new java.util.ArrayList<>();
            for (MaGiamGia coupon : candidates) {
                if (!duDieuKienKhachHang(coupon, customer, tierId, grantedIds, now)) continue;
                if (orderTotal.compareTo(zero(coupon.getDonHangToiThieu())) < 0) continue;

                boolean serviceCoupon = laPhamViDichVu(coupon.getPhamViApDung());
                BigDecimal applicableAmount = serviceCoupon ? serviceGross : roomPrice;
                BigDecimal existingDiscount = serviceCoupon ? currentServiceDiscount : currentRoomDiscount;
                BigDecimal couponDiscount = tinhSoTienGiam(coupon, applicableAmount);
                if (couponDiscount.signum() <= 0 || couponDiscount.compareTo(existingDiscount) <= 0) continue;

                BigDecimal extraSavings = couponDiscount.subtract(existingDiscount);
                matches.add(new GoiYMaGiamGia(coupon, couponDiscount, extraSavings, false));
            }
            matches.sort(Comparator.comparing(GoiYMaGiamGia::getSoTienGiam).reversed()
                    .thenComparing(GoiYMaGiamGia::getSoTienTietKiemThem, Comparator.reverseOrder())
                    .thenComparing(item -> item.getSoLuotConDung() == null ? Integer.MAX_VALUE : item.getSoLuotConDung()));
            if (matches.isEmpty()) return List.of();

            List<GoiYMaGiamGia> result = new java.util.ArrayList<>(matches.size());
            for (int i = 0; i < matches.size(); i++) {
                GoiYMaGiamGia item = matches.get(i);
                result.add(new GoiYMaGiamGia(item.getMa(), item.getSoTienGiam(), item.getSoTienTietKiemThem(), i == 0));
            }
            return result;
        }
    }

    /**
     * Tổng hợp sẵn thông tin ưu đãi dịch vụ (tỷ lệ giảm theo hạng, tổng đơn nền, danh sách mã dịch vụ hợp lệ)
     * cho nhiều đơn đặt phòng cùng lúc nhằm tránh truy vấn N+1 khi render màn hình quản lý dịch vụ.
     */
    public Map<Long, ThongTinHoTroMaDichVu> layThongTinMaDichVuTheoDon(Collection<Long> bookingIds) {
        if (bookingIds == null || bookingIds.isEmpty()) return Map.of();
        List<Long> ids = bookingIds.stream().filter(java.util.Objects::nonNull).distinct().toList();
        if (ids.isEmpty()) return Map.of();
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        try (Session session = getSession()) {
            List<DatPhong> bookings = session.createQuery("""
                            select d from DatPhong d join fetch d.khachHang
                            where d.id in :ids
                            """, DatPhong.class).setParameter("ids", ids).getResultList();
            if (bookings.isEmpty()) return Map.of();

            List<MaGiamGia> serviceCoupons = session.createQuery("""
                            SELECT m FROM MaGiamGia m LEFT JOIN FETCH m.hangThanhVien
                            ORDER BY m.id DESC
                            """, MaGiamGia.class).getResultList().stream()
                    .filter(m -> laPhamViDichVu(m.getPhamViApDung()))
                    .filter(m -> maDangHieuLucTheoThoiGian(m, now))
                    .toList();

            Map<Long, BigDecimal> priorServiceNets = new HashMap<>();
            for (Object[] row : session.createQuery("""
                            select sd.datPhong.id, coalesce(sum(sd.thanh_tien - coalesce(sd.tien_giam_gia, 0)), 0)
                            from SuDungDichVu sd
                            where sd.datPhong.id in :ids
                            group by sd.datPhong.id
                            """, Object[].class).setParameter("ids", ids).getResultList()) {
                priorServiceNets.put(((Number) row[0]).longValue(), zero((BigDecimal) row[1]).max(BigDecimal.ZERO));
            }

            Map<Long, Integer> tierPercentByCustomer = new HashMap<>();
            Map<Long, Long> tierIdByCustomer = new HashMap<>();
            Map<Long, Set<Long>> grantedByCustomer = new HashMap<>();
            Map<Long, ThongTinHoTroMaDichVu> hints = new HashMap<>();

            for (DatPhong booking : bookings) {
                KhachHang customer = booking.getKhachHang();
                if (customer == null) continue;
                Long customerId = customer.getId();
                if (!tierIdByCustomer.containsKey(customerId)) {
                    Object[] tierInfo = layHangVaPhanTramDichVuKhach(session, customerId);
                    tierIdByCustomer.put(customerId, (Long) tierInfo[0]);
                    tierPercentByCustomer.put(customerId, (Integer) tierInfo[1]);
                    grantedByCustomer.put(customerId, layMaDuocCapChoKhach(session, customerId));
                }
                Long tierId = tierIdByCustomer.get(customerId);
                int tierPercent = tierPercentByCustomer.getOrDefault(customerId, 0);
                Set<Long> granted = grantedByCustomer.getOrDefault(customerId, Set.of());

                Set<String> eligibleCodes = new LinkedHashSet<>();
                for (MaGiamGia coupon : serviceCoupons) {
                    if (duDieuKienKhachHang(coupon, customer, tierId, granted, now)) {
                        eligibleCodes.add(coupon.getMaGiamGia());
                    }
                }
                BigDecimal baseOrderTotal = zero(booking.getTienPhong())
                        .subtract(zero(booking.getGiamGia()))
                        .add(zero(booking.getPhiDichVu()))
                        .add(priorServiceNets.getOrDefault(booking.getId(), BigDecimal.ZERO))
                        .max(BigDecimal.ZERO);
                hints.put(booking.getId(), new ThongTinHoTroMaDichVu(tierPercent, baseOrderTotal, eligibleCodes));
            }
            return hints;
        }
    }

    /** Kiểm tra mã đang ở trạng thái hoạt động, còn lượt và thời điểm hiện tại nằm trong [batDauLuc, ketThucLuc). */
    private boolean maDangHieuLucTheoThoiGian(MaGiamGia m, LocalDateTime now) {
        return laMaDangHoatDong(m.getTrangThai())
                && m.getSoLuotConDung() != null && m.getSoLuotConDung() > 0
                && m.getBatDauLuc() != null && !m.getBatDauLuc().isAfter(now)
                && m.getKetThucLuc() != null && m.getKetThucLuc().isAfter(now);
    }

    /** Kiểm tra khách hàng có thỏa điều kiện đối tượng của mã (tài khoản mới <= 30 ngày, chưa có hạng, đúng hạng, hoặc được cấp riêng). */
    private boolean duDieuKienKhachHang(MaGiamGia coupon, KhachHang customer, Long customerTierId,
                                        Set<Long> grantedCouponIds, LocalDateTime now) {
        boolean newAccountMode = Boolean.TRUE.equals(coupon.getYeuCauTaiKhoanMoi());
        boolean unrankedMode = !newAccountMode && Boolean.TRUE.equals(coupon.getChiDanhChoKhachChuaCoHang());
        boolean tierMode = !newAccountMode && !unrankedMode && coupon.getHangThanhVien() != null;
        boolean assignedMode = !newAccountMode && !unrankedMode && !tierMode
                && Boolean.TRUE.equals(coupon.getChiDanhChoKhachDuocCap());

        if (unrankedMode && customerTierId != null) return false;
        if (tierMode && !coupon.getHangThanhVien().getIdHangThanhVien().equals(customerTierId)) return false;
        if (assignedMode && (grantedCouponIds == null || !grantedCouponIds.contains(coupon.getId()))) return false;
        if (newAccountMode) {
            LocalDate created = customer.getThoiGianTao() == null ? null : customer.getThoiGianTao().toLocalDate();
            LocalDate oldestAllowed = now.toLocalDate().minusDays(30);
            if (created == null || created.isBefore(oldestAllowed) || created.isAfter(now.toLocalDate())) return false;
        }
        return true;
    }

    /** Tính số tiền giảm thực tế (theo % hoặc số tiền cố định), có áp trần {@code giaTriToiDa} và không vượt quá giá trị áp dụng. */
    private BigDecimal tinhSoTienGiam(MaGiamGia coupon, BigDecimal applicableAmount) {
        BigDecimal gross = zero(applicableAmount).max(BigDecimal.ZERO);
        if (gross.signum() <= 0 || coupon.getGiaTri() == null) return BigDecimal.ZERO;
        BigDecimal discount = ("Phần trăm".equals(coupon.getLoaiGiamGia()) || "PHAN_TRAM".equals(coupon.getLoaiGiamGia()))
                ? gross.multiply(coupon.getGiaTri()).divide(new BigDecimal("100"), 0, RoundingMode.HALF_UP)
                : coupon.getGiaTri();
        if (coupon.getGiaTriToiDa() != null) discount = discount.min(coupon.getGiaTriToiDa());
        return discount.min(gross).max(BigDecimal.ZERO);
    }

    private Long layHangKhachHang(Session session, Long customerId) {
        return (Long) layHangVaPhanTramDichVuKhach(session, customerId)[0];
    }

    private Object[] layHangVaPhanTramDichVuKhach(Session session, Long customerId) {
        if (customerId == null) return new Object[]{null, 0};
        List<Object[]> rows = session.createQuery("""
                        select h.idHangThanhVien, h.phanTramGiamGiaDichVu
                        from TheThanhVien t left join t.hangThanhVien h
                        where t.khachHang.id=:customer and t.trangThai in :activeStatuses
                        """, Object[].class)
                .setParameter("customer", customerId)
                .setParameter("activeStatuses", ACTIVE_CARD_STATUSES)
                .setMaxResults(1).getResultList();
        if (rows.isEmpty()) return new Object[]{null, 0};
        Object[] row = rows.get(0);
        Long tierId = (Long) row[0];
        int servicePercent = row[1] == null ? 0 : ((Number) row[1]).intValue();
        return new Object[]{tierId, servicePercent};
    }

    private Set<Long> layMaDuocCapChoKhach(Session session, Long customerId) {
        if (customerId == null) return Set.of();
        List<Long> ids = session.createQuery("""
                        select g.maGiamGia.id from KhachHangMaGiamGia g
                        where g.khachHang.id=:customer and g.trangThai=:status
                        """, Long.class)
                .setParameter("customer", customerId)
                .setParameter("status", KhachHangMaGiamGia.CHO_SU_DUNG)
                .getResultList();
        return new HashSet<>(ids);
    }

    private BigDecimal zero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    /** Tự động chuyển trạng thái các mã đã hết lượt hoặc quá hạn sang 'Ngưng'. */
    private void ngungMaHetHanVaHetLuot() {
        try (Session session = getSession()) {
            Transaction tx = session.beginTransaction();
            session.createNativeQuery("UPDATE dbo.ma_giam_gia SET trang_thai=N'Ngưng' WHERE trang_thai IN (N'Hoạt động','HOAT_DONG') AND (so_luot_con_dung<=0 OR ket_thuc_luc<=CONVERT(datetime, CONVERT(date, GETDATE())))")
                    .executeUpdate();
            tx.commit();
        }
    }
}
