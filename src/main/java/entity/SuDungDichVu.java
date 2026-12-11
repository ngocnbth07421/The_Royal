package entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "su_dung_dich_vu")
public class SuDungDichVu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_su_dung_dich_vu")
    private Long id_su_dung_dich_vu;

    // A service use belongs to the booking. Room tasks keep their own detail link.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_dat_phong", referencedColumnName = "id_dat_phong", nullable = false)
    private DatPhong datPhong;

    // Quan hệ: Nhiều sử dụng dịch vụ - 1 dịch vụ
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_dich_vu", referencedColumnName = "id_dich_vu", nullable = false)
    private DichVu dichVu;

    @Column(name = "so_luong")
    private BigDecimal so_luong; // DB là numeric(10, 2) nên dùng BigDecimal

    @Column(name = "thanh_tien")
    private BigDecimal thanh_tien;

    @Column(name = "tien_giam_gia")
    private BigDecimal tien_giam_gia;

    @Column(name = "thoi_gian_su_dung")
    private LocalDateTime thoi_gian_su_dung;

    @Column(name = "trang_thai", length = 25, nullable = false)
    private String trang_thai = "DA_HOAN_THANH";

    @Transient
    private String phongHienThi;

    @Transient
    public String getTenDichVuHienThi() {
        return dichVu == null ? "" : dichVu.getTen_dich_vu();
    }

    @Transient
    public String getMaDichVuHienThi() {
        return dichVu == null ? "" : dichVu.getMa_dich_vu();
    }

    @Transient
    public BigDecimal getDonGiaHienThi() {
        return dichVu == null ? BigDecimal.ZERO : dichVu.getDon_gia();
    }

    public Long getId_dat_phong() {
        return datPhong != null ? datPhong.getId() : null;
    }

    public void setId_dat_phong(Long id) {
        if (id != null) {
            if (this.datPhong == null) this.datPhong = new DatPhong();
            this.datPhong.setId(id);
        } else {
            this.datPhong = null;
        }
    }

    public Long getId_dich_vu() {
        return dichVu != null ? dichVu.getId_dich_vu() : null;
    }

    public void setId_dich_vu(Long id) {
        if (id != null) {
            if (this.dichVu == null) this.dichVu = new DichVu();
            this.dichVu.setId_dich_vu(id);
        } else {
            this.dichVu = null;
        }
    }

    @Transient
    public String getThoiGianHienThi() {
        return thoi_gian_su_dung == null ? "" : thoi_gian_su_dung.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }
}
