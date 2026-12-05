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
    // ERD: mỗi đánh giá thuộc trực tiếp về một phòng, không gắn với đơn đặt phòng.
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
    @Column(name = "ly_do_an")
    private String lyDoAn;
    @Column(name = "thoi_gian_danh_gia", nullable = false)
    private LocalDateTime thoiGianDanhGia;

    @Transient
    public String getNgayDanhGiaHienThi() {
        return thoiGianDanhGia == null ? "" : thoiGianDanhGia.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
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
