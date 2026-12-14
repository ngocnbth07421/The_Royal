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
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_dat_phong_chi_tiet", referencedColumnName = "id_dat_phong_chi_tiet", nullable = false)
    private DatPhongChiTiet datPhongChiTiet;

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

    @Transient
    public DatPhong getDatPhong() { return datPhongChiTiet == null ? null : datPhongChiTiet.getDatPhong(); }
    public void setDatPhong(DatPhong datPhong) {
        if (datPhong == null) { datPhongChiTiet = null; return; }
        if (datPhongChiTiet == null) datPhongChiTiet = new DatPhongChiTiet();
        datPhongChiTiet.setDatPhong(datPhong);
    }
    @Transient
    public Long getIdDatPhong() { return getDatPhong() == null ? null : getDatPhong().getId(); }
    @Transient
    public Phong getPhong() { return datPhongChiTiet == null ? null : datPhongChiTiet.getPhong(); }
    @Transient
    public Long getIdPhong() { return getPhong() == null ? null : getPhong().getId(); }
    public void setIdPhong(Long idPhong) {
        if (idPhong == null) return;
        if (datPhongChiTiet == null) datPhongChiTiet = new DatPhongChiTiet();
        datPhongChiTiet.setPhong(new Phong());
        datPhongChiTiet.getPhong().setId(idPhong);
    }
    @Transient
    public Long getIdDatPhongChiTiet() { return datPhongChiTiet == null ? null : datPhongChiTiet.getId(); }
    public void setIdDatPhongChiTiet(Long id) {
        if (id == null) { datPhongChiTiet = null; return; }
        if (datPhongChiTiet == null) datPhongChiTiet = new DatPhongChiTiet();
        datPhongChiTiet.setId(id);
    }
    public DatPhongChiTiet getDatPhongChiTiet() { return datPhongChiTiet; }
    public void setDatPhongChiTiet(DatPhongChiTiet datPhongChiTiet) { this.datPhongChiTiet = datPhongChiTiet; }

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
