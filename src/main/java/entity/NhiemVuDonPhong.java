package entity;

import jakarta.persistence.*;
import java.time.format.DateTimeFormatter;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "nhiem_vu_don_phong")
public class NhiemVuDonPhong {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_nhiem_vu")
    private Long idNhiemVu;

    // Phong duoc suy ra tu dat_phong_chi_tiet; bang nhiem_vu khong con id_phong.
    @Transient
    private Phong phong;

    @Transient
    private Long idPhong;

    // Quan hệ: Nhiều nhiệm vụ - 1 đặt phòng chi tiết
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_dat_phong_chi_tiet", referencedColumnName = "id_dat_phong_chi_tiet", nullable = false)
    private DatPhongChiTiet datPhongChiTiet;

    @Column(name = "id_dat_phong_chi_tiet", insertable = false, updatable = false)
    private Long idDatPhongChiTiet;

    // Quan hệ: Nhiều nhiệm vụ - 1 nhân viên (tùy chọn)
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "id_nhan_vien", referencedColumnName = "id_nhan_vien")
    private NhanVien nhanVien;

    @Column(name = "id_nhan_vien", insertable = false, updatable = false)
    private Long idNhanVien;

    @Column(name = "trang_thai", length = 20, nullable = false)
    private String trangThai;

    @Column(name = "loai_nhiem_vu", length = 30, nullable = false)
    private String loaiNhiemVu = "SAU_TRA_PHONG";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_su_dung_dich_vu")
    private SuDungDichVu suDungDichVu;

    @Column(name = "id_su_dung_dich_vu", insertable = false, updatable = false)
    private Long idSuDungDichVu;

    @Column(name = "thoi_gian_yeu_cau")
    private java.time.LocalDateTime thoiGianYeuCau;

    public Long getIdNhiemVu() { return idNhiemVu; }
    public void setIdNhiemVu(Long idNhiemVu) { this.idNhiemVu = idNhiemVu; }

    public Phong getPhong() {
        return datPhongChiTiet != null && datPhongChiTiet.getPhong() != null
                ? datPhongChiTiet.getPhong() : phong;
    }
    public void setPhong(Phong phong) { this.phong = phong; }
    public Long getIdPhong() {
        Phong room = getPhong();
        return room != null ? room.getId() : idPhong;
    }
    public void setIdPhong(Long idPhong) {
        if (idPhong != null) {
            if (this.phong == null) this.phong = new Phong();
            this.phong.setId(idPhong);
        } else {
            this.phong = null;
        }
    }

    public DatPhongChiTiet getDatPhongChiTiet() { return datPhongChiTiet; }
    public void setDatPhongChiTiet(DatPhongChiTiet datPhongChiTiet) { this.datPhongChiTiet = datPhongChiTiet; }
    public Long getIdDatPhongChiTiet() { return datPhongChiTiet != null ? datPhongChiTiet.getId() : null; }
    public void setIdDatPhongChiTiet(Long idDatPhongChiTiet) {
        if (idDatPhongChiTiet != null) {
            if (this.datPhongChiTiet == null) this.datPhongChiTiet = new DatPhongChiTiet();
            this.datPhongChiTiet.setId(idDatPhongChiTiet);
        } else {
            this.datPhongChiTiet = null;
        }
    }

    public NhanVien getNhanVien() { return nhanVien; }
    public void setNhanVien(NhanVien nhanVien) { this.nhanVien = nhanVien; }
    public Long getIdNhanVien() { return nhanVien != null ? nhanVien.getIdNhanVien() : null; }
    public void setIdNhanVien(Long idNhanVien) {
        if (idNhanVien != null) {
            if (this.nhanVien == null) this.nhanVien = new NhanVien();
            this.nhanVien.setIdNhanVien(idNhanVien);
        } else {
            this.nhanVien = null;
        }
    }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public String getLoaiNhiemVu() { return loaiNhiemVu; }
    public void setLoaiNhiemVu(String loaiNhiemVu) { this.loaiNhiemVu = loaiNhiemVu; }
    public SuDungDichVu getSuDungDichVu() { return suDungDichVu; }
    public void setSuDungDichVu(SuDungDichVu suDungDichVu) { this.suDungDichVu = suDungDichVu; }
    public Long getIdSuDungDichVu() { return suDungDichVu != null ? suDungDichVu.getId_su_dung_dich_vu() : idSuDungDichVu; }
    public void setIdSuDungDichVu(Long id) { this.idSuDungDichVu = id; }
    public java.time.LocalDateTime getThoiGianYeuCau() { return thoiGianYeuCau; }
    public void setThoiGianYeuCau(java.time.LocalDateTime thoiGianYeuCau) { this.thoiGianYeuCau = thoiGianYeuCau; }

    @Transient
    public String getThoiGianYeuCauHienThi() {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        if (thoiGianYeuCau != null) return thoiGianYeuCau.format(format);
        if (datPhongChiTiet != null && datPhongChiTiet.getThoiGianCheckOut() != null)
            return datPhongChiTiet.getThoiGianCheckOut().format(format);
        if (suDungDichVu != null && suDungDichVu.getThoi_gian_su_dung() != null
                && !suDungDichVu.getThoi_gian_su_dung().isAfter(java.time.LocalDateTime.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh"))))
            return suDungDichVu.getThoi_gian_su_dung().format(format);
        return "—";
    }
}
