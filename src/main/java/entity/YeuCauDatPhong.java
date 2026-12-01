package entity;

import java.time.LocalDate;
import java.util.List;

/**
 * Dữ liệu đầu vào của nghiệp vụ "Đặt phòng".
 * Servlet gom dữ liệu từ form và đưa cho Repository.
 * maGiamGia có thể null/rỗng.
 */
public class YeuCauDatPhong {

    private final Long idKhachHang;
    private final String maGiamGia;
    private final LocalDate ngayNhan;
    private final LocalDate ngayTra;
    private final List<PhongYeuCau> phongs;

    public YeuCauDatPhong(
            Long idKhachHang,
            String maGiamGia,
            LocalDate ngayNhan,
            LocalDate ngayTra,
            List<PhongYeuCau> phongs) {
        this.idKhachHang = idKhachHang;
        this.maGiamGia = maGiamGia;
        this.ngayNhan = ngayNhan;
        this.ngayTra = ngayTra;
        this.phongs = phongs;
    }

    public Long idKhachHang() {
        return idKhachHang;
    }

    public String maGiamGia() {
        return maGiamGia;
    }

    public LocalDate ngayNhan() {
        return ngayNhan;
    }

    public LocalDate ngayTra() {
        return ngayTra;
    }

    public List<PhongYeuCau> phongs() {
        return phongs;
    }
}