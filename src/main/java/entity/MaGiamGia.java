package entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ma_giam_gia")
public class MaGiamGia {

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

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_hang_thanh_vien", referencedColumnName = "id_hang_thanh_vien", nullable = false)
    private HangThanhVien hangThanhVien;

    @Column(name = "yeu_cau_tai_khoan_moi", nullable = false)
    private Boolean yeuCauTaiKhoanMoi = false;

    @Column(name = "chi_danh_cho_khach_duoc_cap", nullable = false)
    private Boolean chiDanhChoKhachDuocCap = false;

    public HangThanhVien getHangThanhVien() { return hangThanhVien; }
    public void setHangThanhVien(HangThanhVien hangThanhVien) { this.hangThanhVien = hangThanhVien; }

    public Boolean getYeuCauTaiKhoanMoi() { return yeuCauTaiKhoanMoi; }
    public void setYeuCauTaiKhoanMoi(Boolean yeuCauTaiKhoanMoi) { this.yeuCauTaiKhoanMoi = yeuCauTaiKhoanMoi; }
    public Boolean getChiDanhChoKhachDuocCap() { return chiDanhChoKhachDuocCap; }
    public void setChiDanhChoKhachDuocCap(Boolean chiDanhChoKhachDuocCap) { this.chiDanhChoKhachDuocCap = chiDanhChoKhachDuocCap; }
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

    // Compatibility alias for existing code
    public Integer getSoLuotDaDung() { return soLuotConDung; }
    public void setSoLuotDaDung(Integer soLuot) { this.soLuotConDung = soLuot; }

}
