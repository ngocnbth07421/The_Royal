package entity;

import java.time.LocalDate;

/** Thông tin một khách lưu trú gửi trước khi tạo đơn. */
public record KhachLuuTruYeuCau(String hoTen, LocalDate ngaySinh, String quocTich,
                                String loaiGiayTo, String soGiayTo, String moTaGiayTo) {
    public KhachLuuTruYeuCau(String hoTen, LocalDate ngaySinh, String quocTich,
                             String loaiGiayTo, String soGiayTo) {
        this(hoTen, ngaySinh, quocTich, loaiGiayTo, soGiayTo, null);
    }
}
