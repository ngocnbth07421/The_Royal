package entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "hoa_don")
public class HoaDon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_hoa_don")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_dat_phong", nullable = false, unique = true)
    private DatPhong datPhong;

    @Column(name = "thoi_gian_lap", nullable = false)
    private LocalDateTime thoiGianLap = LocalDateTime.now();

    @Column(name = "tien_phong", nullable = false, precision = 14, scale = 0)
    private BigDecimal tienPhong = BigDecimal.ZERO;
    @Column(name = "giam_gia", nullable = false, precision = 14, scale = 0)
    private BigDecimal giamGia = BigDecimal.ZERO;
    @Column(name = "phi_dich_vu", nullable = false, precision = 14, scale = 0)
    private BigDecimal phiDichVu = BigDecimal.ZERO;
    @Column(name = "tong_tien", nullable = false, precision = 14, scale = 0)
    private BigDecimal tongTien = BigDecimal.ZERO;
    @Column(name = "da_thanh_toan", nullable = false, precision = 14, scale = 0)
    private BigDecimal daThanhToan = BigDecimal.ZERO;
    @Column(name = "con_phai_tra", nullable = false, precision = 14, scale = 0)
    private BigDecimal conPhaiTra = BigDecimal.ZERO;
    @Nationalized
    @Column(name = "ghi_chu", nullable = false, length = 255)
    private String ghiChu = "Hóa đơn không cộng thuế VAT 10%; tiền cọc và các khoản đã thanh toán được trừ khỏi tổng tiền.";

    public Long getId() { return id; }
    public DatPhong getDatPhong() { return datPhong; }
    public void setDatPhong(DatPhong datPhong) { this.datPhong = datPhong; }
    public LocalDateTime getThoiGianLap() { return thoiGianLap; }
    public void setThoiGianLap(LocalDateTime thoiGianLap) { this.thoiGianLap = thoiGianLap; }
    public BigDecimal getTienPhong() { return tienPhong; }
    public void setTienPhong(BigDecimal tienPhong) { this.tienPhong = tienPhong; }
    public BigDecimal getGiamGia() { return giamGia; }
    public void setGiamGia(BigDecimal giamGia) { this.giamGia = giamGia; }
    public BigDecimal getPhiDichVu() { return phiDichVu; }
    public void setPhiDichVu(BigDecimal phiDichVu) { this.phiDichVu = phiDichVu; }
    public BigDecimal getTongTien() { return tongTien; }
    public void setTongTien(BigDecimal tongTien) { this.tongTien = tongTien; }
    public BigDecimal getDaThanhToan() { return daThanhToan; }
    public void setDaThanhToan(BigDecimal daThanhToan) { this.daThanhToan = daThanhToan; }
    public BigDecimal getConPhaiTra() { return conPhaiTra; }
    public void setConPhaiTra(BigDecimal conPhaiTra) { this.conPhaiTra = conPhaiTra; }
    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }
}
