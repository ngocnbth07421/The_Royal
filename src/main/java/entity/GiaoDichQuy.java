package entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "giao_dich_quy")
public class GiaoDichQuy {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_giao_dich_quy")
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_tai_khoan", nullable = false)
    private TaiKhoanTaiChinh taiKhoan;
    @Column(name = "loai_giao_dich", nullable = false, length = 10)
    private String loaiGiaoDich;
    @Column(name = "so_tien", nullable = false, precision = 14, scale = 0)
    private BigDecimal soTien;
    @Column(name = "thoi_gian", nullable = false)
    private LocalDateTime thoiGian = LocalDateTime.now();
    @Column(name = "ghi_chu", length = 255)
    private String ghiChu;

    public Long getId(){return id;} public void setId(Long v){id=v;}
    public TaiKhoanTaiChinh getTaiKhoan(){return taiKhoan;} public void setTaiKhoan(TaiKhoanTaiChinh v){taiKhoan=v;}
    public String getLoaiGiaoDich(){return loaiGiaoDich;} public void setLoaiGiaoDich(String v){loaiGiaoDich=v;}
    public BigDecimal getSoTien(){return soTien;} public void setSoTien(BigDecimal v){soTien=v;}
    public LocalDateTime getThoiGian(){return thoiGian;} public void setThoiGian(LocalDateTime v){thoiGian=v;}
    public String getGhiChu(){return ghiChu;} public void setGhiChu(String v){ghiChu=v;}
    @Transient public String getThoiGianHienThi(){return thoiGian == null ? "" : thoiGian.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));}
}
