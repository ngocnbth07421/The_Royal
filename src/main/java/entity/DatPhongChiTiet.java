package entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "dat_phong_chi_tiet")
public class DatPhongChiTiet {
    private static final DateTimeFormatter ROOM_BOOKING_TIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    // 7 trạng thái chi tiết đặt phòng mới
    public static final String TAM_GIU          = "Tạm giữ";
    public static final String CHUA_XAC_NHAN    = "Chưa xác nhận";
    public static final String DA_XAC_NHAN      = "Đã xác nhận";
    public static final String KHACH_DANG_O     = "Khách đang ở";
    public static final String DA_TRA_PHONG     = "Đã trả phòng";
    public static final String DA_HUY           = "Đã hủy";
    public static final String KHONG_DEN        = "Không đến";
    public static final String KHONG_THANH_CONG = "Không thành công";

    // Hằng số tương thích ngược
    public static final String HIEU_LUC         = "Đã xác nhận";
    public static final String DANG_LUU_TRU     = "Khách đang ở";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_dat_phong_chi_tiet")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_dat_phong", nullable = false)
    private DatPhong datPhong;

    @OneToMany(mappedBy = "datPhongChiTiet", fetch = FetchType.LAZY)
    @OrderBy("batDauLuc ASC, idLichSuDoiPhong ASC")
    private java.util.Set<LichSuDoiPhong> lichSuPhong = new java.util.LinkedHashSet<>();

    @Transient
    private Phong transientPhong;

    @Column(name = "so_nguoi_lon", nullable = false)
    private Integer soNguoiLon = 1;
    @Column(name = "so_tre_em_duoi_6", nullable = false)
    private Integer soTreEmDuoi6 = 0;
    @Column(name = "so_tre_em_tu_6_tuoi", nullable = false)
    private Integer soTreEmTu6Tuoi = 0;

    @Column(name = "trang_thai", nullable = false, length = 30)
    private String trangThai = CHUA_XAC_NHAN;

    @Column(name = "thoi_gian_luu_tru", nullable = false)
    private Integer thoiGianLuuTru = 1;

    @Column(name = "thoi_gian_check_in")
    private LocalDateTime thoiGianCheckIn;
    @Column(name = "thoi_gian_check_out")
    private LocalDateTime thoiGianCheckOut;
    @Column(name = "phu_thu_nhan_phong", nullable = false)
    private java.math.BigDecimal phuThuNhanPhong = java.math.BigDecimal.ZERO;
    @Column(name = "phu_thu_tra_phong", nullable = false)
    private java.math.BigDecimal phuThuTraPhong = java.math.BigDecimal.ZERO;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public DatPhong getDatPhong() { return datPhong; }
    public void setDatPhong(DatPhong datPhong) { this.datPhong = datPhong; }
    public java.util.Set<LichSuDoiPhong> getLichSuPhong() { return lichSuPhong; }
    public void setLichSuPhong(java.util.Set<LichSuDoiPhong> lichSuPhong) { this.lichSuPhong = lichSuPhong; }
    @Transient
    public Phong getPhong() {
        if (transientPhong != null) return transientPhong;
        if (lichSuPhong != null && !lichSuPhong.isEmpty()) {
            Phong active = null;
            Phong last = null;
            for (LichSuDoiPhong ls : lichSuPhong) {
                if (ls != null && ls.getPhong() != null) {
                    last = ls.getPhong();
                    if (ls.getKetThucLuc() == null) active = ls.getPhong();
                }
            }
            return active != null ? active : last;
        }
        return null;
    }
    public void setPhong(Phong phong) { this.transientPhong = phong; }
    public Integer getSoNguoiLon() { return soNguoiLon; }
    public void setSoNguoiLon(Integer v) { this.soNguoiLon = v; }
    public Integer getSoTreEmDuoi6() { return soTreEmDuoi6; }
    public void setSoTreEmDuoi6(Integer v) { this.soTreEmDuoi6 = v; }
    public Integer getSoTreEmTu6Tuoi() { return soTreEmTu6Tuoi; }
    public void setSoTreEmTu6Tuoi(Integer v) { this.soTreEmTu6Tuoi = v; }
    public String getTrangThai() { return trangThai; }
    @Transient
    public String getTrangThaiHienThi() {
        if ((DatPhong.CHUA_XAC_NHAN.equals(trangThai) || DatPhong.TAM_GIU.equals(trangThai)) && datPhong != null
                && datPhong.getTienCoc() != null
                && datPhong.getTienCoc().compareTo(datPhong.getTienCocYeuCau()) >= 0) return "Giữ chỗ";
        return trangThai;
    }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public Integer getThoiGianLuuTru() { return thoiGianLuuTru; }
    public void setThoiGianLuuTru(Integer thoiGianLuuTru) { this.thoiGianLuuTru = thoiGianLuuTru; }
    public LocalDateTime getThoiGianCheckIn() { return thoiGianCheckIn; }
    public void setThoiGianCheckIn(LocalDateTime value) { this.thoiGianCheckIn = value; }
    public LocalDateTime getThoiGianCheckOut() { return thoiGianCheckOut; }
    public void setThoiGianCheckOut(LocalDateTime value) { this.thoiGianCheckOut = value; }
    @Transient
    public String getNhanPhongLichHienThi() {
        LocalDateTime value = thoiGianCheckIn != null ? thoiGianCheckIn
                : datPhong == null ? null : datPhong.getThoiGianNhanPhong();
        return value == null ? "—" : value.format(ROOM_BOOKING_TIME_FORMAT);
    }
    @Transient
    public String getTraPhongLichHienThi() {
        LocalDateTime value = thoiGianCheckOut != null ? thoiGianCheckOut
                : datPhong == null ? null : datPhong.getThoiGianTraPhong();
        return value == null ? "—" : value.format(ROOM_BOOKING_TIME_FORMAT);
    }
    public java.math.BigDecimal getPhuThuNhanPhong() { return phuThuNhanPhong; }
    public void setPhuThuNhanPhong(java.math.BigDecimal value) { this.phuThuNhanPhong = value == null ? java.math.BigDecimal.ZERO : value; }
    public java.math.BigDecimal getPhuThuTraPhong() { return phuThuTraPhong; }
    public void setPhuThuTraPhong(java.math.BigDecimal value) { this.phuThuTraPhong = value == null ? java.math.BigDecimal.ZERO : value; }

    // Cac getter nay giu giao dien cu hoat dong; ngay thuc te doc tu don dat phong.
    @Transient
    public LocalDate getNgayNhan() {
        return datPhong == null || datPhong.getThoiGianNhanPhong() == null
                ? null : datPhong.getThoiGianNhanPhong().toLocalDate();
    }

    @Transient
    public LocalDate getNgayTra() {
        return datPhong == null || datPhong.getThoiGianTraPhong() == null
                ? null : datPhong.getThoiGianTraPhong().toLocalDate();
    }
}
