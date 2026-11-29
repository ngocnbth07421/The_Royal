package entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Dữ liệu giao dịch và thời điểm đặt phòng gắn với một đơn đặt phòng. */
@Entity
@Table(name = "lich_su_dat_phong")
public class LichSuDatPhong {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_lich_su_dat_phong")
    private Long id;

    // Quan hệ: 1 biên bản hủy - 1 đặt phòng (UNIQUE)
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_dat_phong", referencedColumnName = "id_dat_phong", nullable = false, unique = true)
    private DatPhong datPhong;

    @Column(name = "id_dat_phong", insertable = false, updatable = false)
    private Long idDatPhong;

    // Thời điểm khách tạo đơn đặt phòng, được lưu cùng bản ghi lịch sử.
    @Column(name = "thoi_gian_dat_phong", nullable = false)
    private LocalDateTime thoiGianDatPhong = LocalDateTime.now();

    @Column(name = "so_tien_giao_dich", nullable = false, precision = 14, scale = 0)
    private BigDecimal soTienGiaoDich = BigDecimal.ZERO;

    @Nationalized
    @Column(name = "ghi_chu", length = 500)
    private String ghiChu;

    // ------------------- Getters / Setters -------------------
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public DatPhong getDatPhong() { return datPhong; }
    public void setDatPhong(DatPhong datPhong) { this.datPhong = datPhong; }
    public Long getIdDatPhong() { return datPhong != null ? datPhong.getId() : null; }
    public void setIdDatPhong(Long idDatPhong) {
        if (idDatPhong != null) {
            if (this.datPhong == null) this.datPhong = new DatPhong();
            this.datPhong.setId(idDatPhong);
        } else {
            this.datPhong = null;
        }
    }
    public LocalDateTime getThoiGianDatPhong() { return thoiGianDatPhong; }
    public void setThoiGianDatPhong(LocalDateTime thoiGianDatPhong) { this.thoiGianDatPhong = thoiGianDatPhong; }
    public BigDecimal getSoTienGiaoDich() { return soTienGiaoDich; }
    public void setSoTienGiaoDich(BigDecimal soTienGiaoDich) { this.soTienGiaoDich = soTienGiaoDich; }
    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }
}
