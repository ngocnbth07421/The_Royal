package entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "khach_hang_ma_giam_gia",
        uniqueConstraints = @UniqueConstraint(name = "UQ_khach_hang_ma_giam_gia", columnNames = {"id_khach_hang", "id_ma_giam_gia"}))
public class KhachHangMaGiamGia {
    public static final String CHO_SU_DUNG = "CHO_SU_DUNG";
    public static final String DA_SU_DUNG = "DA_SU_DUNG";
    public static final String THU_HOI = "THU_HOI";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_khach_hang_ma_giam_gia")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_khach_hang", nullable = false)
    private KhachHang khachHang;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_ma_giam_gia", nullable = false)
    private MaGiamGia maGiamGia;

    @Column(name = "thoi_gian_cap", nullable = false)
    private LocalDateTime thoiGianCap = LocalDateTime.now();

    @Column(name = "trang_thai", nullable = false, length = 20)
    private String trangThai = CHO_SU_DUNG;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public KhachHang getKhachHang() { return khachHang; }
    public void setKhachHang(KhachHang khachHang) { this.khachHang = khachHang; }
    public MaGiamGia getMaGiamGia() { return maGiamGia; }
    public void setMaGiamGia(MaGiamGia maGiamGia) { this.maGiamGia = maGiamGia; }
    public LocalDateTime getThoiGianCap() { return thoiGianCap; }
    public String getNgayCapHienThi() {
        return thoiGianCap == null ? "—" : thoiGianCap.format(DateTimeFormatter.ofPattern("dd/MM/yy"));
    }
    public void setThoiGianCap(LocalDateTime thoiGianCap) { this.thoiGianCap = thoiGianCap; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
}
