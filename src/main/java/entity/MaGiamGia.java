package entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "ma_giam_gia")
public class MaGiamGia {
    private static final DateTimeFormatter NGAY_HIEN_THI = DateTimeFormatter.ofPattern("dd/MM/yy");

    @Column(name = "trang_thai", nullable = false, length = 20)
    private String trangThai = HOAT_DONG;

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ma_giam_gia")
    private Long id;

    @Column(name = "ma_giam_gia", nullable = false, unique = true, length = 30)
    private String maGiamGia;

    public static final String HOAT_DONG = "Hoạt động";
    public static final String NGUNG      = "Ngưng";

    @Nationalized
    @Column(name = "loai_giam_gia", nullable = false, length = 20)
    private String loaiGiamGia;

    @Column(name = "gia_tri", nullable = false, precision = 14, scale = 2)
    private BigDecimal giaTri;

    @Column(name = "bat_dau_luc", nullable = false)
    private LocalDateTime batDauLuc;

    @Column(name = "ket_thuc_luc", nullable = false)
    private LocalDateTime ketThucLuc;

    @Column(name = "so_luot_con_dung", nullable = false)
    private Integer soLuotConDung = 0;

    @Column(name = "so_luong", nullable = false)
    private Integer soLuong = 0;

    @Column(name = "don_hang_toi_thieu", nullable = false, precision = 14, scale = 0)
    private BigDecimal donHangToiThieu = BigDecimal.ZERO;

    @Column(name = "gia_tri_toi_da", precision = 14, scale = 0)
    private BigDecimal giaTriToiDa;

    @Column(name = "pham_vi_ap_dung", nullable = false, length = 20)
    private String phamViApDung = "TIEN_PHONG";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_hang_thanh_vien", referencedColumnName = "id_hang_thanh_vien")
    private HangThanhVien hangThanhVien;

    @Column(name = "yeu_cau_tai_khoan_moi", nullable = false)
    private Boolean yeuCauTaiKhoanMoi = false;

    @Column(name = "chi_danh_cho_khach_duoc_cap", nullable = false)
    private Boolean chiDanhChoKhachDuocCap = false;

    @Column(name = "chi_danh_cho_khach_chua_co_hang", nullable = false)
    private Boolean chiDanhChoKhachChuaCoHang = false;


    public HangThanhVien getHangThanhVien() { return hangThanhVien; }
    public void setHangThanhVien(HangThanhVien hangThanhVien) { this.hangThanhVien = hangThanhVien; }

    public Boolean getYeuCauTaiKhoanMoi() { return yeuCauTaiKhoanMoi; }
    public void setYeuCauTaiKhoanMoi(Boolean yeuCauTaiKhoanMoi) { this.yeuCauTaiKhoanMoi = yeuCauTaiKhoanMoi; }
    public Boolean getChiDanhChoKhachDuocCap() { return chiDanhChoKhachDuocCap; }
    public void setChiDanhChoKhachDuocCap(Boolean chiDanhChoKhachDuocCap) { this.chiDanhChoKhachDuocCap = chiDanhChoKhachDuocCap; }
    public Boolean getChiDanhChoKhachChuaCoHang() { return chiDanhChoKhachChuaCoHang; }
    public void setChiDanhChoKhachChuaCoHang(Boolean chiDanhChoKhachChuaCoHang) { this.chiDanhChoKhachChuaCoHang = chiDanhChoKhachChuaCoHang; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getMaGiamGia() { return maGiamGia; }
    public void setMaGiamGia(String maGiamGia) { this.maGiamGia = maGiamGia; }
    public String getLoaiGiamGia() { return loaiGiamGia; }
    public void setLoaiGiamGia(String loaiGiamGia) { this.loaiGiamGia = loaiGiamGia; }
    public BigDecimal getGiaTri() { return giaTri; }
    public void setGiaTri(BigDecimal giaTri) { this.giaTri = giaTri; }
    public LocalDateTime getBatDauLuc() { return batDauLuc; }
    public void setBatDauLuc(LocalDateTime batDauLuc) { this.batDauLuc = batDauLuc; }
    public LocalDateTime getKetThucLuc() { return ketThucLuc; }
    public void setKetThucLuc(LocalDateTime ketThucLuc) { this.ketThucLuc = ketThucLuc; }
    public Integer getSoLuotConDung() { return soLuotConDung; }
    public void setSoLuotConDung(Integer soLuotConDung) { this.soLuotConDung = soLuotConDung; }

    public Integer getSoLuong() { return soLuong; }
    public void setSoLuong(Integer soLuong) { this.soLuong = soLuong; }
    public Integer getSoLuotDaDung() { return Math.max(0, (soLuong == null ? 0 : soLuong) - (soLuotConDung == null ? 0 : soLuotConDung)); }
    public BigDecimal getDonHangToiThieu() { return donHangToiThieu; }
    public void setDonHangToiThieu(BigDecimal donHangToiThieu) { this.donHangToiThieu = donHangToiThieu; }
    public BigDecimal getGiaTriToiDa() { return giaTriToiDa; }
    public void setGiaTriToiDa(BigDecimal giaTriToiDa) { this.giaTriToiDa = giaTriToiDa; }
    public String getPhamViApDung() { return phamViApDung; }
    public void setPhamViApDung(String phamViApDung) { this.phamViApDung = phamViApDung; }
    public boolean getCoTheKichHoat() {
        LocalDate today = LocalDate.now();
        LocalDate ngayKetThuc = getNgayKetThucHienThi();
        return soLuotConDung != null && soLuotConDung > 0
                && batDauLuc != null && !batDauLuc.toLocalDate().isAfter(today)
                && ngayKetThuc != null && !ngayKetThuc.isBefore(today);
    }
    public LocalDate getNgayBatDauHienThi() { return batDauLuc == null ? null : batDauLuc.toLocalDate(); }
    public String getNgayBatDauDinhDang() { return getNgayBatDauHienThi() == null ? "—" : getNgayBatDauHienThi().format(NGAY_HIEN_THI); }
    public LocalDate getNgayKetThucHienThi() {
        if (ketThucLuc == null) return null;
        return ketThucLuc.toLocalTime().equals(LocalTime.MIDNIGHT)
                ? ketThucLuc.toLocalDate().minusDays(1) : ketThucLuc.toLocalDate();
    }
    public String getNgayKetThucDinhDang() { return getNgayKetThucHienThi() == null ? "—" : getNgayKetThucHienThi().format(NGAY_HIEN_THI); }

}
