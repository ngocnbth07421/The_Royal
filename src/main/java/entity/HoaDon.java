package entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Read-only invoice view assembled from dat_phong and successful thanh_toan rows. */
public class HoaDon {
    private LocalDateTime thoiGianLap;
    private BigDecimal tienPhong = BigDecimal.ZERO;
    private BigDecimal giamGia = BigDecimal.ZERO;
    private BigDecimal giamGiaDichVu = BigDecimal.ZERO;
    private BigDecimal phiDichVu = BigDecimal.ZERO;
    private BigDecimal tienDichVu = BigDecimal.ZERO;
    private BigDecimal tongTien = BigDecimal.ZERO;
    private BigDecimal daThanhToan = BigDecimal.ZERO;
    private BigDecimal conPhaiTra = BigDecimal.ZERO;
    private String ghiChu;

    public LocalDateTime getThoiGianLap() { return thoiGianLap; }
    public void setThoiGianLap(LocalDateTime value) { thoiGianLap = value; }
    public BigDecimal getTienPhong() { return tienPhong; }
    public void setTienPhong(BigDecimal value) { tienPhong = value; }
    public BigDecimal getGiamGia() { return giamGia; }
    public void setGiamGia(BigDecimal value) { giamGia = value; }
    public BigDecimal getGiamGiaDichVu() { return giamGiaDichVu; }
    public void setGiamGiaDichVu(BigDecimal value) { giamGiaDichVu = value; }
    public BigDecimal getPhiDichVu() { return phiDichVu; }
    public void setPhiDichVu(BigDecimal value) { phiDichVu = value; }
    public BigDecimal getTienDichVu() { return tienDichVu; }
    public void setTienDichVu(BigDecimal value) { tienDichVu = value; }
    public BigDecimal getTongTien() { return tongTien; }
    public void setTongTien(BigDecimal value) { tongTien = value; }
    public BigDecimal getDaThanhToan() { return daThanhToan; }
    public void setDaThanhToan(BigDecimal value) { daThanhToan = value; }
    public BigDecimal getConPhaiTra() { return conPhaiTra; }
    public void setConPhaiTra(BigDecimal value) { conPhaiTra = value; }
    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String value) { ghiChu = value; }
}
