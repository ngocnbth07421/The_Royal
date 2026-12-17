package repository;

import entity.DatPhong;
import org.hibernate.Session;

import java.math.BigDecimal;
import java.util.List;

/**
 * Tiện ích đồng bộ số liệu tài chính của đơn đặt phòng ({@link DatPhong})
 * theo các giao dịch thanh toán thành công/hoàn tiền và lượt sử dụng dịch vụ hiện có.
 */
public final class TaiChinhDatPhong {
    private static final List<String> PAID_STATUSES = List.of("Thành công", "THANH_CONG");
    private static final List<String> REFUND_STATUSES = List.of("Đã hoàn", "DA_HOAN");

    private TaiChinhDatPhong() { }

    /**
     * Tính lại và cập nhật tổng tiền, tiền cọc đã thu và số tiền còn phải thanh toán của đơn đặt phòng
     * ngay trong phiên Hibernate hiện tại.
     */
    public static void dongBo(Session session, Long idDatPhong) {
        DatPhong booking = session.find(DatPhong.class, idDatPhong);
        if (booking == null) return;

        // Tổng tiền đã thanh toán thành công của đơn đặt phòng
        BigDecimal paid = session.createQuery("""
                        select coalesce(sum(t.tienThanhToan), 0) from ThanhToan t
                        where t.datPhong.id = :id and t.trangThai in :paidStatuses
                        """, BigDecimal.class)
                .setParameter("id", idDatPhong)
                .setParameter("paidStatuses", PAID_STATUSES)
                .getSingleResult();
        // Tổng tiền đã hoàn trả cho khách
        BigDecimal refunded = session.createQuery("""
                        select coalesce(sum(t.tienThanhToan), 0) from ThanhToan t
                        where t.datPhong.id = :id and t.trangThai in :refundStatuses
                        """, BigDecimal.class)
                .setParameter("id", idDatPhong)
                .setParameter("refundStatuses", REFUND_STATUSES)
                .getSingleResult();
        // Tổng tiền dịch vụ sau khi trừ giảm giá riêng của từng lượt dịch vụ
        BigDecimal services = session.createQuery("""
                        select coalesce(sum(sd.thanh_tien - coalesce(sd.tien_giam_gia, 0)), 0)
                        from SuDungDichVu sd where sd.datPhong.id = :id
                        """, BigDecimal.class).setParameter("id", idDatPhong).getSingleResult();

        // Tổng chi phí = (tiền phòng - giảm giá + phí dịch vụ + dịch vụ phát sinh), không âm
        BigDecimal room = zero(booking.getTienPhong());
        BigDecimal discount = zero(booking.getGiamGia());
        BigDecimal fees = zero(booking.getPhiDichVu());
        BigDecimal charges = room.subtract(discount).add(fees).add(zero(services)).max(BigDecimal.ZERO);
        // Thực thu ròng = tổng đã thanh toán - tổng đã hoàn, không âm
        BigDecimal collected = zero(paid).subtract(zero(refunded)).max(BigDecimal.ZERO);
        BigDecimal total = charges;

        booking.setTongTien(total);
        booking.setTienCoc(collected);
        booking.setTienThanhToan(total.subtract(collected).max(BigDecimal.ZERO));
    }

    /** Trả về 0 nếu giá trị BigDecimal bị null để tránh NullPointerException khi cộng trừ. */
    private static BigDecimal zero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
