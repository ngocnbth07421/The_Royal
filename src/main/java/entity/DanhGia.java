package entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@NoArgsConstructor
@Table(name = "danh_gia")

public class DanhGia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_danh_gia")
    private Integer idDanhGia;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_dat_phong", referencedColumnName = "id_dat_phong")
    private DatPhong datPhong;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_phong", referencedColumnName = "id_phong", nullable = false)
    private Phong phong;

    // Quan hệ: Nhiều đánh giá - 1 khách hàng
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_khach_hang", referencedColumnName = "id_khach_hang", nullable = false)
    private KhachHang khachHang;
    @Column(name = "diem_danh_gia")
    private Integer diemDanhGia;
    @Column(name = "binh_luan")
    private String binhLuan;
    @Column(name = "bi_an")
    private Boolean biAn;
    @Column(name = "an_danh", nullable = false)
    private Boolean anDanh = false;
    @Column(name = "ly_do_an")
    private String lyDoAn;
    @Column(name = "phan_hoi", length = 1000)
    private String phanHoi;
    @Column(name = "thoi_gian_phan_hoi")
    private LocalDateTime thoiGianPhanHoi;
    @Column(name = "thoi_gian_danh_gia", nullable = false)
    private LocalDateTime thoiGianDanhGia;

    @Transient
    public String getNgayDanhGiaHienThi() {
        return thoiGianDanhGia == null ? "" : thoiGianDanhGia.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    @Transient
    public String getNgayPhanHoiHienThi() {
        return thoiGianPhanHoi == null ? "" : thoiGianPhanHoi.format(DateTimeFormatter.ofPattern("dd/MM/yy HH:mm"));
    }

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

    public Phong getPhong() { return phong; }
    public void setPhong(Phong phong) { this.phong = phong; }
    public Long getIdPhong() {
        return phong != null ? phong.getId() : null;
    }
    public void setIdPhong(Long idPhong) {
        if (idPhong != null) {
            if (this.phong == null) this.phong = new Phong();
            this.phong.setId(idPhong);
        } else {
            this.phong = null;
        }
    }

    public KhachHang getKhachHang() { return khachHang; }
    public void setKhachHang(KhachHang khachHang) { this.khachHang = khachHang; }
    public Integer getIdKhachHang() {
        return khachHang != null && khachHang.getId() != null ? khachHang.getId().intValue() : null;
    }
    public void setIdKhachHang(Integer idKhachHang) {
        if (idKhachHang != null) {
            if (this.khachHang == null) this.khachHang = new KhachHang();
            this.khachHang.setId(idKhachHang.longValue());
        } else {
            this.khachHang = null;
        }
    }
}
