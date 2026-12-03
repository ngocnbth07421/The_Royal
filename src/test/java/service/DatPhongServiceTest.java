package service;

import entity.DatPhong;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DatPhongServiceTest {

    private final LocalDateTime now = LocalDateTime.of(2026, 12, 1, 10, 0);

    @Test
    void khachHuyTruoc48GioDuocHoan100PhanTram() {
        assertEquals(0, DatPhongService.tiLeHoan(now.plusHours(48), DatPhong.KHACH_HUY, now)
                .compareTo(BigDecimal.ONE));
    }

    @Test
    void khachHuyTrongKhoang24Den48GioDuocHoan50PhanTram() {
        assertEquals(0, DatPhongService.tiLeHoan(now.plusHours(36), DatPhong.KHACH_HUY, now)
                .compareTo(new BigDecimal("0.5")));
    }

    @Test
    void khachHuyDung24GioDuocHoan50PhanTram() {
        assertEquals(0, DatPhongService.tiLeHoan(now.plusHours(24), DatPhong.KHACH_HUY, now)
                .compareTo(new BigDecimal("0.5")));
    }

    @Test
    void khachHuyDuoi24GioKhongDuocHoan() {
        assertEquals(0, DatPhongService.tiLeHoan(now.plusHours(23), DatPhong.KHACH_HUY, now)
                .compareTo(BigDecimal.ZERO));
    }

    @Test
    void khachSanHuyDuocHoan100PhanTramKhongPhuThuocThoiDiem() {
        assertEquals(0, DatPhongService.tiLeHoan(now.plusHours(2), DatPhong.KHACH_SAN_HUY, now)
                .compareTo(BigDecimal.ONE));
    }
}
