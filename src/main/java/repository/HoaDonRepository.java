package repository;

import controller.NghiepVuException;
import entity.DatPhong;
import entity.HoaDon;
import org.hibernate.Session;
import util.HibernateConfig;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Builds an invoice view from the booking, used services, and payment ledger. */
public class HoaDonRepository {
    public HoaDon lapHoaDon(Long idDatPhong) {
        if (idDatPhong == null) throw new NghiepVuException("Thiếu đơn đặt phòng.");
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            DatPhong booking = s.createQuery(
                            "select d from DatPhong d join fetch d.khachHang where d.id=:id", DatPhong.class)
                    .setParameter("id", idDatPhong).uniqueResult();
            if (booking == null) throw new NghiepVuException("Không tìm thấy đơn đặt phòng.");

            BigDecimal services = s.createQuery("""
                            select coalesce(sum(sd.thanh_tien - coalesce(sd.tien_giam_gia, 0)), 0)
                            from SuDungDichVu sd where sd.datPhongChiTiet.datPhong.id=:id
                            """, BigDecimal.class).setParameter("id", idDatPhong).getSingleResult();
            BigDecimal paid = s.createQuery("""
                            select coalesce(sum(t.tienThanhToan), 0) from ThanhToan t
                            where t.datPhong.id=:id and t.trangThai in ('Thành công', 'THANH_CONG')
                            """, BigDecimal.class).setParameter("id", idDatPhong).getSingleResult();

            BigDecimal serviceAmount = services == null ? BigDecimal.ZERO : services;
            BigDecimal collected = paid == null ? BigDecimal.ZERO : paid;
            BigDecimal total = booking.getTienPhong().subtract(booking.getGiamGia())
                    .add(booking.getPhiDichVu()).add(serviceAmount).max(BigDecimal.ZERO).max(collected);
            HoaDon invoice = new HoaDon();
            invoice.setThoiGianLap(LocalDateTime.now());
            invoice.setTienPhong(booking.getTienPhong());
            invoice.setGiamGia(booking.getGiamGia());
            invoice.setPhiDichVu(booking.getPhiDichVu().add(serviceAmount));
            invoice.setTongTien(total);
            invoice.setDaThanhToan(collected);
            invoice.setConPhaiTra(total.subtract(collected).max(BigDecimal.ZERO));
            invoice.setGhiChu("Tổng tiền đơn = đã thanh toán + còn phải trả; không cộng VAT 10%.");
            return invoice;
        }
    }

    /** Invoice rendering no longer requires creating a separate database record. */
    public boolean daLapHoaDon(Long idDatPhong) {
        return idDatPhong != null;
    }
}
