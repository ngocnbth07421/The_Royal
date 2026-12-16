package entity;

import jakarta.persistence.*;
import org.hibernate.Hibernate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Entity
@Table(name = "dat_phong")
public class DatPhong {
    private static final DateTimeFormatter ACTUAL_TIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    // 7 trạng thái chi tiết đặt phòng (theo nghiệp vụ khách sạn mới)
    public static final String TAM_GIU           = "Tạm giữ";
    public static final String CHUA_XAC_NHAN     = "Chưa xác nhận";
    public static final String DA_XAC_NHAN       = "Đã xác nhận";
    public static final String KHACH_DANG_O      = "Khách đang ở";
    public static final String DA_TRA_PHONG      = "Đã trả phòng";
    public static final String DA_HUY            = "Đã hủy";
    public static final String KHONG_DEN         = "Không đến";
    public static final String KHONG_THANH_CONG  = "Không thành công";

    // Hằng số tương thích ngược với code cũ
    public static final String CHO_COC           = CHUA_XAC_NHAN;
    public static final String DANG_LUU_TRU      = "Khách đang ở";
    public static final String KHACH_HUY         = "Đã hủy";
    public static final String KHACH_SAN_HUY     = "Đã hủy";
    public static final String TU_HUY            = "Không đến";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_dat_phong")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_khach_hang", nullable = false)
    private KhachHang khachHang;



    @Column(name = "ma_dat_phong", nullable = false, length = 20, unique = true)
    private String maDatPhong;

    @Column(name = "trang_thai", nullable = false, length = 30)
    private String trangThai = CHUA_XAC_NHAN;

    @Column(name = "thoi_gian_nhan_phong", nullable = false)
    private LocalDateTime thoiGianNhanPhong;

    @Column(name = "thoi_gian_tra_phong", nullable = false)
    private LocalDateTime thoiGianTraPhong;

    @Column(name = "so_dem", nullable = false)
    private Integer soDem;

    @Column(name = "tien_phong", nullable = false, precision = 14, scale = 0)
    private BigDecimal tienPhong = BigDecimal.ZERO;
    @Column(name = "giam_gia", nullable = false, precision = 14, scale = 0)
    private BigDecimal giamGia = BigDecimal.ZERO;
    @Column(name = "phi_dich_vu", nullable = false, precision = 14, scale = 0)
    private BigDecimal phiDichVu = BigDecimal.ZERO;
    @Column(name = "tong_tien", nullable = false, precision = 14, scale = 0)
    private BigDecimal tongTien = BigDecimal.ZERO;
    @Column(name = "tien_coc", nullable = false, precision = 14, scale = 0)
    private BigDecimal tienCoc = BigDecimal.ZERO;
    @Column(name = "tien_thanh_toan", nullable = false, precision = 14, scale = 0)
    private BigDecimal tienThanhToan = BigDecimal.ZERO;

    // Optional coupon used by this booking; booking history intentionally does not link to coupons.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ma_giam_gia")
    private MaGiamGia maGiamGia;

    @OneToMany(mappedBy = "datPhong", cascade = CascadeType.PERSIST)
    private List<DatPhongChiTiet> chiTiet = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getIdDatPhong() { return id; }
    public void setIdDatPhong(Long id) { this.id = id; }
    public KhachHang getKhachHang() { return khachHang; }
    public void setKhachHang(KhachHang khachHang) { this.khachHang = khachHang; }


    public MaGiamGia getMaGiamGia() { return maGiamGia; }
    public void setMaGiamGia(MaGiamGia maGiamGia) { this.maGiamGia = maGiamGia; }
    public Long getIdMaGiamGia() { return maGiamGia != null ? maGiamGia.getId() : null; }
    public void setIdMaGiamGia(Long idMaGiamGia) {
        if (idMaGiamGia != null) {
            if (this.maGiamGia == null) this.maGiamGia = new MaGiamGia();
            this.maGiamGia.setId(idMaGiamGia);
        } else {
            this.maGiamGia = null;
        }
    }

    public String getMaDatPhong() { return maDatPhong; }
    public void setMaDatPhong(String maDatPhong) { this.maDatPhong = maDatPhong; }
    public String getTrangThai() {
        // Chi tiết từng phòng là nguồn chuẩn khi dữ liệu cũ ở bảng đơn bị lệch.
        if (Hibernate.isInitialized(chiTiet) && chiTiet != null && !chiTiet.isEmpty()) {
            List<String> statuses = chiTiet.stream().map(DatPhongChiTiet::getTrangThai)
                    .filter(value -> value != null).map(DatPhong::chuanHoaTrangThai).toList();
            if (!statuses.isEmpty()) {
                if (statuses.stream().allMatch(DA_TRA_PHONG::equalsIgnoreCase)) return DA_TRA_PHONG;
                if (statuses.stream().allMatch(DA_HUY::equalsIgnoreCase)) return DA_HUY;
                if (statuses.stream().allMatch(KHONG_DEN::equalsIgnoreCase)) return KHONG_DEN;
                if (statuses.stream().allMatch(KHONG_THANH_CONG::equalsIgnoreCase)) return KHONG_THANH_CONG;
                if (statuses.stream().anyMatch(KHACH_DANG_O::equalsIgnoreCase)) return KHACH_DANG_O;
                if (statuses.stream().anyMatch(DA_XAC_NHAN::equalsIgnoreCase)) return DA_XAC_NHAN;
                if (statuses.stream().anyMatch(CHUA_XAC_NHAN::equalsIgnoreCase)) return CHUA_XAC_NHAN;
                if (statuses.stream().anyMatch(TAM_GIU::equalsIgnoreCase)) return TAM_GIU;
            }
        }
        if (trangThai != null) return trangThai;
        if (chiTiet != null && !chiTiet.isEmpty()) {
            return chiTiet.get(0).getTrangThai();
        }
        return TAM_GIU;
    }
    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
        if (this.chiTiet != null) {
            for (DatPhongChiTiet ct : this.chiTiet) {
                ct.setTrangThai(trangThai);
            }
        }
    }
    /** Trạng thái hiển thị tách theo tiền cọc; trạng thái lưu trữ vẫn tương thích dữ liệu cũ. */
    @Transient
    public String getTrangThaiHienThi() {
        String status = getTrangThai();
        if (CHUA_XAC_NHAN.equals(status) || TAM_GIU.equals(status)) {
            if (tienCoc != null && tienCoc.compareTo(getTienCocYeuCau()) >= 0) return "Chờ xác nhận";
            return status;
        }
        return status;
    }
    /** Cập nhật trạng thái đơn mà không ghi đè trạng thái riêng của từng phòng. */
    public void setTrangThaiDon(String trangThai) { this.trangThai = trangThai; }
    private static String chuanHoaTrangThai(String value) {
        return switch (value.trim().toUpperCase(Locale.ROOT)) {
            case "TAM_GIU" -> TAM_GIU;
            case "CHO_COC" -> CHUA_XAC_NHAN;
            case "CHUA_XAC_NHAN" -> CHUA_XAC_NHAN;
            case "DA_XAC_NHAN", "HIEU_LUC" -> DA_XAC_NHAN;
            case "KHACH_DANG_O", "DANG_LUU_TRU" -> KHACH_DANG_O;
            case "DA_TRA_PHONG" -> DA_TRA_PHONG;
            case "DA_HUY", "KHACH_HUY", "KHACH_SAN_HUY" -> DA_HUY;
            case "KHONG_DEN", "TU_HUY" -> KHONG_DEN;
            case "KHONG_THANH_CONG" -> KHONG_THANH_CONG;
            default -> value.trim();
        };
    }
    public LocalDateTime getThoiGianNhanPhong() { return thoiGianNhanPhong; }
    public void setThoiGianNhanPhong(LocalDateTime v) { this.thoiGianNhanPhong = v; }
    public LocalDateTime getThoiGianTraPhong() { return thoiGianTraPhong; }
    public void setThoiGianTraPhong(LocalDateTime v) { this.thoiGianTraPhong = v; }
    public Integer getSoDem() { return soDem; }
    public void setSoDem(Integer soDem) { this.soDem = soDem; }
    public BigDecimal getTienPhong() { return tienPhong; }
    public void setTienPhong(BigDecimal v) { this.tienPhong = v; }
    public BigDecimal getGiamGia() { return giamGia; }
    public void setGiamGia(BigDecimal v) { this.giamGia = v; }
    public BigDecimal getPhiDichVu() { return phiDichVu; }
    public void setPhiDichVu(BigDecimal v) { this.phiDichVu = v; }
    /** Total booking amount, including recorded services and fees, always excluding VAT. */
    public BigDecimal getTongTien() {
        if (tongTien != null) return tongTien;
        BigDecimal room = tienPhong == null ? BigDecimal.ZERO : tienPhong;
        BigDecimal discount = giamGia == null ? BigDecimal.ZERO : giamGia;
        BigDecimal fees = phiDichVu == null ? BigDecimal.ZERO : phiDichVu;
        return room.subtract(discount).add(fees).max(BigDecimal.ZERO)
                .setScale(0, java.math.RoundingMode.HALF_UP);
    }
    public void setTongTien(BigDecimal v) { this.tongTien = v; }
    public BigDecimal getTienCoc() { return tienCoc; }
    public void setTienCoc(BigDecimal v) { this.tienCoc = v; }
    /** Required 30% deposit, derived from room charges; tien_coc stores collected payments. */
    @Transient
    public BigDecimal getTienCocYeuCau() {
        BigDecimal room = tienPhong == null ? BigDecimal.ZERO : tienPhong;
        return room.multiply(new BigDecimal("0.30")).setScale(0, java.math.RoundingMode.HALF_UP);
    }
    public BigDecimal getTienThanhToan() { return tienThanhToan; }
    public void setTienThanhToan(BigDecimal v) { this.tienThanhToan = v; }
    public List<DatPhongChiTiet> getChiTiet() { return chiTiet; }
    public void setChiTiet(List<DatPhongChiTiet> chiTiet) { this.chiTiet = chiTiet; }

    /** Actual arrival across rooms: use the earliest room check-in recorded for this booking. */
    @Transient
    public LocalDateTime getThoiGianNhanPhongThucTe() {
        if (chiTiet == null) return null;
        return chiTiet.stream().map(DatPhongChiTiet::getThoiGianCheckIn)
                .filter(java.util.Objects::nonNull).min(LocalDateTime::compareTo).orElse(null);
    }

    /** Actual departure across rooms: use the latest room check-out recorded for this booking. */
    @Transient
    public LocalDateTime getThoiGianTraPhongThucTe() {
        if (chiTiet == null) return null;
        return chiTiet.stream().map(DatPhongChiTiet::getThoiGianCheckOut)
                .filter(java.util.Objects::nonNull).max(LocalDateTime::compareTo).orElse(null);
    }

    @Transient
    public String getNhanPhongThucTeHienThi() {
        LocalDateTime value = getThoiGianNhanPhongThucTe();
        return value == null ? "Chưa nhận phòng" : value.format(ACTUAL_TIME_FORMAT);
    }

    @Transient
    public String getTraPhongThucTeHienThi() {
        LocalDateTime value = getThoiGianTraPhongThucTe();
        return value == null ? "Chưa trả phòng" : value.format(ACTUAL_TIME_FORMAT);
    }

    @Transient
    public LocalDateTime getThoiGianNhanPhongHienThi() {
        LocalDateTime actual = getThoiGianNhanPhongThucTe();
        String status = getTrangThai();
        boolean occupiedOrClosed = KHACH_DANG_O.equals(status) || DA_TRA_PHONG.equals(status);
        return occupiedOrClosed && actual != null ? actual : thoiGianNhanPhong;
    }

    @Transient
    public String getNhanPhongHienThi() {
        LocalDateTime value = getThoiGianNhanPhongHienThi();
        return value == null ? "—" : value.format(ACTUAL_TIME_FORMAT);
    }

    @Transient
    public LocalDateTime getThoiGianTraPhongHienThi() {
        LocalDateTime actual = getThoiGianTraPhongThucTe();
        return DA_TRA_PHONG.equals(getTrangThai()) && actual != null ? actual : thoiGianTraPhong;
    }

    @Transient
    public String getTraPhongHienThi() {
        LocalDateTime value = getThoiGianTraPhongHienThi();
        return value == null ? "—" : value.format(ACTUAL_TIME_FORMAT);
    }
}
