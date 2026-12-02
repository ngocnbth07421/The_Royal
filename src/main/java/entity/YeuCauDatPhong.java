package entity;

import java.time.LocalDate;
import java.util.List;

/**
 * Dữ liệu đầu vào của nghiệp vụ "Đặt phòng" (Servlet gom từ form -> đưa cho Repository).
 * maGiamGia có thể null/rỗng.
 */
public record YeuCauDatPhong(Long idKhachHang,
                             String maGiamGia,
                             LocalDate ngayNhan,
                             LocalDate ngayTra,
                             List<PhongYeuCau> phongs,
                             String maPhienGiuCho) {
    public YeuCauDatPhong(Long idKhachHang, String maGiamGia, LocalDate ngayNhan,
                          LocalDate ngayTra, List<PhongYeuCau> phongs) {
        this(idKhachHang, maGiamGia, ngayNhan, ngayTra, phongs, null);
    }
}
