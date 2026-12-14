package entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.math.RoundingMode;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "bang_luong")
public class BangLuong {
    public static final String CHO_CAP_NHAT = "Chờ cập nhật";
    public static final String DA_XAC_NHAN  = "Đã xác nhận";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_bang_luong")
    private Long idBangLuong;

    // Quan hệ: Nhiều bảng lương - 1 nhân viên
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_nhan_vien", referencedColumnName = "id_nhan_vien", nullable = false)
    private NhanVien nhanVien;

    @Column(name = "thoi_gian_nhan", nullable = false)
    private LocalDate thoiGianNhan;

    @Column(name = "so_cong", nullable = false)
    private Integer soCong = 28;

    @Column(name = "luong_co_ban", nullable = false, precision = 14, scale = 0)
    private BigDecimal luongCoBan;

    @Column(name = "phu_cap", nullable = false, precision = 14, scale = 0)
    private BigDecimal phuCap = BigDecimal.ZERO;

    @Column(name = "khau_tru", nullable = false, precision = 14, scale = 0)
    private BigDecimal khauTru = BigDecimal.ZERO;

    @Column(name = "luong_tong", nullable = false, precision = 14, scale = 0)
    private BigDecimal luongTong;

    @Column(name = "trang_thai", length = 25, nullable = false)
    private String trangThai = CHO_CAP_NHAT;

    @Transient
    public BigDecimal getLuongCoBanTheoCong() {
        BigDecimal base = luongCoBan == null ? BigDecimal.ZERO : luongCoBan;
        int days = soCong == null ? 28 : soCong;
        return base.multiply(BigDecimal.valueOf(days))
                .divide(BigDecimal.valueOf(28), 0, RoundingMode.HALF_UP);
    }

    @PrePersist
    @PreUpdate
    private void tinhLuongTong() {
        BigDecimal allowance = phuCap == null ? BigDecimal.ZERO : phuCap;
        BigDecimal deduction = khauTru == null ? BigDecimal.ZERO : khauTru;
        luongTong = getLuongCoBanTheoCong().add(allowance).subtract(deduction);
    }
}
