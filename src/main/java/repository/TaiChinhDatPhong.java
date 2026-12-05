package repository;

import entity.DatPhong;
import org.hibernate.Session;

import java.math.BigDecimal;

/** Keeps the booking's financial snapshot aligned with successful payments and used services. */
public final class TaiChinhDatPhong {
    private TaiChinhDatPhong() { }

    public static void dongBo(Session session, Long idDatPhong) {
        DatPhong booking = session.find(DatPhong.class, idDatPhong);
        if (booking == null) return;

        BigDecimal paid = session.createQuery("""
                        select coalesce(sum(t.tienThanhToan), 0) from ThanhToan t
                        where t.datPhong.id = :id and t.trangThai in ('Thành công', 'THANH_CONG')
                        """, BigDecimal.class).setParameter("id", idDatPhong).getSingleResult();
        BigDecimal services = session.createQuery("""
                        select coalesce(sum(sd.thanh_tien - coalesce(sd.tien_giam_gia, 0)), 0)
                        from SuDungDichVu sd where sd.datPhongChiTiet.datPhong.id = :id
                        """, BigDecimal.class).setParameter("id", idDatPhong).getSingleResult();

        BigDecimal room = zero(booking.getTienPhong());
        BigDecimal discount = zero(booking.getGiamGia());
        BigDecimal fees = zero(booking.getPhiDichVu());
        BigDecimal charges = room.subtract(discount).add(fees).add(zero(services)).max(BigDecimal.ZERO);
        BigDecimal collected = zero(paid).max(BigDecimal.ZERO);
        BigDecimal total = charges.max(collected);

        booking.setTongTien(total);
        booking.setTienCoc(collected);
        booking.setTienThanhToan(total.subtract(collected).max(BigDecimal.ZERO));
    }

    private static BigDecimal zero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
