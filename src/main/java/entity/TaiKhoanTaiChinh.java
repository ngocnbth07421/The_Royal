package entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "tai_khoan_tai_chinh")
public class TaiKhoanTaiChinh {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tai_khoan")
    private Long id;
    @Column(name = "ma_tai_khoan", nullable = false, length = 30, unique = true)
    private String maTaiKhoan;
    @Column(name = "ten_tai_khoan", nullable = false, length = 120)
    private String tenTaiKhoan;
    @Column(name = "loai_tai_khoan", nullable = false, length = 20)
    private String loaiTaiKhoan;
    @Column(name = "ten_ngan_hang", length = 100)
    private String tenNganHang;
    @Column(name = "so_tai_khoan", length = 50)
    private String soTaiKhoan;
    @Column(name = "so_du_dau_ky", nullable = false, precision = 14, scale = 0)
    private BigDecimal soDuDauKy = BigDecimal.ZERO;
    @Column(name = "trang_thai", nullable = false, length = 20)
    private String trangThai = "HOAT_DONG";
    @Transient private BigDecimal soDuHienTai = BigDecimal.ZERO;

    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getMaTaiKhoan(){return maTaiKhoan;} public void setMaTaiKhoan(String v){maTaiKhoan=v;}
    public String getTenTaiKhoan(){return tenTaiKhoan;} public void setTenTaiKhoan(String v){tenTaiKhoan=v;}
    public String getLoaiTaiKhoan(){return loaiTaiKhoan;} public void setLoaiTaiKhoan(String v){loaiTaiKhoan=v;}
    public String getTenNganHang(){return tenNganHang;} public void setTenNganHang(String v){tenNganHang=v;}
    public String getSoTaiKhoan(){return soTaiKhoan;} public void setSoTaiKhoan(String v){soTaiKhoan=v;}
    public BigDecimal getSoDuDauKy(){return soDuDauKy;} public void setSoDuDauKy(BigDecimal v){soDuDauKy=v;}
    public String getTrangThai(){return trangThai;} public void setTrangThai(String v){trangThai=v;}
    public BigDecimal getSoDuHienTai(){return soDuHienTai;} public void setSoDuHienTai(BigDecimal v){soDuHienTai=v;}
}
