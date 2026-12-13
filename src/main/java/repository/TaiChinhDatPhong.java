package repository;

import entity.DatPhong;
import org.hibernate.Session;

import java.math.BigDecimal;
import java.util.List;

/** Keeps the booking's financial snapshot aligned with successful payments and used services. */
public final class TaiChinhDatPhong {
    private static final List<String> PAID_STATUSES = List.of("Thành công", "THANH_CONG");
    private static final List<String> REFUND_STATUSES = List.of("Đã hoàn", "DA_HOAN");

    private TaiChinhDatPhong() { }

    public static void dongBo(Session session, Long idDatPhong) {
        DatPhong booking = session.find(DatPhong.class, idDatPhong);
        if (booking == null) return;

        BigDecimal paid = session.createQuery("""
                        select coalesce(sum(t.tienThanhToan), 0) from ThanhToan t
                        where t.datPhong.id = :id and t.trangThai in :paidStatuses
                        """, BigDecimal.class)
                .setParameter("id", idDatPhong)
                .setParameter("paidStatuses", PAID_STATUSES)
                .getSingleResult();
        BigDecimal refunded = session.createQuery("""
                        select coalesce(sum(t.tienThanhToan), 0) from ThanhToan t
                        where t.datPhong.id = :id and t.trangThai in :refundStatuses
                        """, BigDecimal.class)
                .setParameter("id", idDatPhong)
                .setParameter("refundStatuses", REFUND_STATUSES)
                .getSingleResult();
        BigDecimal services = session.createQuery("""
                        select coalesce(sum(sd.thanh_tien - coalesce(sd.tien_giam_gia, 0)), 0)
                        from SuDungDichVu sd where sd.datPhong.id = :id
                        """, BigDecimal.class).setParameter("id", idDatPhong).getSingleResult();

        BigDecimal room = zero(booking.getTienPhong());
        BigDecimal discount = zero(booking.getGiamGia());
        BigDecimal fees = zero(booking.getPhiDichVu());
        BigDecimal charges = room.subtract(discount).add(fees).add(zero(services)).max(BigDecimal.ZERO);
        BigDecimal collected = zero(paid).subtract(zero(refunded)).max(BigDecimal.ZERO);
        BigDecimal total = charges.max(collected);

        booking.setTongTien(total);
        booking.setTienCoc(collected);
        booking.setTienThanhToan(total.subtract(collected).max(BigDecimal.ZERO));
    }

    private static BigDecimal zero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
