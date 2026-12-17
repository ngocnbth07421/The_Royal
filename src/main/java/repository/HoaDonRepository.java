package repository;

import controller.NghiepVuException;
import entity.DatPhong;
import entity.HoaDon;
import entity.MaGiamGia;
import entity.KhachHangMaGiamGia;
import entity.SuDungDichVu;
import org.hibernate.Session;
import org.hibernate.LockMode;
import org.hibernate.Transaction;
import util.HibernateConfig;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/**
 * Repository lập hóa đơn tổng hợp từ đơn đặt phòng, dịch vụ sử dụng và lịch sử thanh toán,
 * đồng thời xử lý áp dụng mã giảm giá và gửi hóa đơn qua email.
 */
public class HoaDonRepository {
    private static final List<String> ACTIVE_CARD_STATUSES = List.of("Hoạt động", "HOAT_DONG");
    private static final List<String> PAID_STATUSES = List.of("Thành công", "THANH_CONG");
    private static final List<String> REFUND_STATUSES = List.of("Đã hoàn", "DA_HOAN");

    /** Lập hóa đơn và gửi bất đồng bộ qua email cho khách hàng của đơn đặt phòng. */
    public boolean guiHoaDonQuaEmail(Long idDatPhong) {
        if (idDatPhong == null || !util.EmailUtil.isConfigured()) return false;
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            DatPhong booking = s.createQuery(
                            "select d from DatPhong d join fetch d.khachHang where d.id=:id", DatPhong.class)
                    .setParameter("id", idDatPhong).uniqueResult();
            if (booking == null || booking.getKhachHang() == null
                    || booking.getKhachHang().getEmail() == null || booking.getKhachHang().getEmail().isBlank()) return false;
            util.EmailUtil.guiHoaDonAsync(booking.getKhachHang().getEmail(), booking.getKhachHang().getHoTen(),
                    booking.getMaDatPhong(), lapHoaDon(idDatPhong));
            return true;
        }
    }

    /**
     * Áp dụng một mã giảm giá vào đơn đặt phòng trong giao dịch có khóa ghi ({@code PESSIMISTIC_WRITE}).
     * Kiểm tra điều kiện hiệu lực, giới hạn 1 lần/khách, đối tượng áp dụng (tài khoản mới, hạng thẻ, cấp riêng),
     * giá trị đơn tối thiểu, so sánh với ưu đãi hiện tại (chỉ áp dụng nếu có lợi hơn cho khách) rồi trừ lượt atomically.
     */
    public void apDungMaGiamGia(Long idDatPhong, String maCode) {
        if (idDatPhong == null || maCode == null || maCode.isBlank())
            throw new NghiepVuException("Nhập mã giảm giá cần áp dụng.");
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Transaction tx = s.beginTransaction();
            try {
                DatPhong booking = s.createQuery("select d from DatPhong d join fetch d.khachHang where d.id=:id", DatPhong.class)
                        .setParameter("id", idDatPhong).setLockMode("d", LockMode.PESSIMISTIC_WRITE).uniqueResult();
                if (booking == null) throw new NghiepVuException("Không tìm thấy đơn đặt phòng.");
                if (booking.getMaGiamGia() != null) throw new NghiepVuException("Đơn này đã áp dụng mã giảm giá.");
                LocalDateTime now = LocalDateTime.now();
                MaGiamGia coupon = s.createQuery("select m from MaGiamGia m left join fetch m.hangThanhVien where lower(m.maGiamGia)=:code", MaGiamGia.class)
                        .setParameter("code", maCode.trim().toLowerCase(Locale.ROOT))
                        .setLockMode("m", LockMode.PESSIMISTIC_WRITE).uniqueResult();
                if (coupon == null) throw new NghiepVuException("Không tìm thấy mã giảm giá.");
                LocalDate today = now.toLocalDate();
                LocalDate endDate = coupon.getNgayKetThucHienThi();
                if (!(MaGiamGia.HOAT_DONG.equals(coupon.getTrangThai()) || "HOAT_DONG".equals(coupon.getTrangThai()))
                        || coupon.getSoLuotConDung() == null || coupon.getSoLuotConDung() <= 0
                        || coupon.getBatDauLuc() == null || coupon.getBatDauLuc().toLocalDate().isAfter(today)
                        || endDate == null || endDate.isBefore(today))
                    throw new NghiepVuException("Mã giảm giá đã ngưng, hết lượt hoặc ngoài thời gian áp dụng.");

                Long customerId = booking.getKhachHang().getId();
                Long usedInBookings = s.createQuery("""
                                select count(d.id) from DatPhong d
                                where d.khachHang.id=:customer and d.maGiamGia.id=:coupon
                                  and d.trangThai not in :excludedStatuses
                                """, Long.class)
                        .setParameter("customer", customerId).setParameter("coupon", coupon.getId())
                        .setParameter("excludedStatuses", List.of("Đã hủy", "Không thành công", "Không đến", "DA_HUY", "KHONG_THANH_CONG", "KHONG_DEN"))
                        .getSingleResult();
                Long usedInServices = s.createQuery("""
                                select count(sd.id_su_dung_dich_vu) from SuDungDichVu sd
                                where sd.datPhong.khachHang.id=:customer and sd.maGiamGia.id=:coupon
                                  and sd.trang_thai not in ('DA_HUY', 'HUY')
                                """, Long.class)
                        .setParameter("customer", customerId).setParameter("coupon", coupon.getId())
                        .getSingleResult();
                if ((usedInBookings != null && usedInBookings > 0) || (usedInServices != null && usedInServices > 0))
                    throw new NghiepVuException("Mỗi khách hàng chỉ được sử dụng mã giảm giá này 1 lần.");

                // Mã giảm giá cũ có thể bật đồng thời nhiều cờ điều kiện; ưu tiên kiểm tra theo thứ tự:
                // tài khoản mới -> khách chưa có hạng -> đúng hạng thành viên -> khách được cấp riêng.
                boolean newAccountMode = Boolean.TRUE.equals(coupon.getYeuCauTaiKhoanMoi());
                boolean unrankedMode = !newAccountMode && Boolean.TRUE.equals(coupon.getChiDanhChoKhachChuaCoHang());
                boolean tierMode = !newAccountMode && !unrankedMode && coupon.getHangThanhVien() != null;
                boolean assignedMode = !newAccountMode && !unrankedMode && !tierMode
                        && Boolean.TRUE.equals(coupon.getChiDanhChoKhachDuocCap());
                if (tierMode || unrankedMode) {
                    Long cardId = s.createQuery("select t.id from TheThanhVien t where t.khachHang.id=:customer and t.trangThai in :activeStatuses", Long.class)
                            .setParameter("customer", booking.getKhachHang().getId())
                            .setParameter("activeStatuses", ACTIVE_CARD_STATUSES)
                            .setMaxResults(1).uniqueResult();
                    HangThanhVienRepository.capNhatHangTheoNam(s, cardId);
                    Long currentTierId = s.createQuery("""
                                    select h.idHangThanhVien from TheThanhVien t left join t.hangThanhVien h
                                    where t.khachHang.id=:customer and t.trangThai in :activeStatuses
                                    """, Long.class).setParameter("customer", booking.getKhachHang().getId())
                            .setParameter("activeStatuses", ACTIVE_CARD_STATUSES)
                            .setMaxResults(1).uniqueResult();
                    if (unrankedMode && currentTierId != null)
                        throw new NghiepVuException("Mã này chỉ dành cho khách chưa có hạng thành viên.");
                    if (tierMode && !coupon.getHangThanhVien().getIdHangThanhVien().equals(currentTierId))
                        throw new NghiepVuException("Mã này chỉ dùng được cho khách đúng hạng thành viên được chọn.");
                }

                Long grantId = s.createQuery("""
                                select g.id from KhachHangMaGiamGia g
                                where g.khachHang.id=:customer and g.maGiamGia.id=:coupon and g.trangThai=:status
                                """, Long.class)
                        .setParameter("customer", booking.getKhachHang().getId()).setParameter("coupon", coupon.getId())
                        .setParameter("status", KhachHangMaGiamGia.CHO_SU_DUNG).setMaxResults(1).uniqueResult();
                if (assignedMode && grantId == null)
                    throw new NghiepVuException("Mã này chỉ dành cho khách được quản lý cấp mã.");

                if (newAccountMode) {
                    LocalDate createdDate = booking.getKhachHang().getThoiGianTao() == null
                            ? null : booking.getKhachHang().getThoiGianTao().toLocalDate();
                    LocalDate oldestEligibleDate = now.toLocalDate().minusDays(30);
                    if (createdDate == null || createdDate.isBefore(oldestEligibleDate) || createdDate.isAfter(now.toLocalDate()))
                        throw new NghiepVuException("Mã này chỉ dành cho tài khoản được tạo trong 30 ngày gần nhất.");
                }

                BigDecimal serviceGross = s.createQuery("""
                                select coalesce(sum(sd.thanh_tien), 0)
                                from SuDungDichVu sd where sd.datPhong.id=:id
                                """, BigDecimal.class).setParameter("id", idDatPhong).getSingleResult();
                BigDecimal currentServiceDiscount = s.createQuery("""
                                select coalesce(sum(sd.tien_giam_gia), 0)
                                from SuDungDichVu sd where sd.datPhong.id=:id
                                """, BigDecimal.class).setParameter("id", idDatPhong).getSingleResult();
                BigDecimal grossServices = serviceGross == null ? BigDecimal.ZERO : serviceGross;
                BigDecimal existingServiceDiscount = currentServiceDiscount == null ? BigDecimal.ZERO : currentServiceDiscount;
                BigDecimal serviceAmount = grossServices.subtract(existingServiceDiscount).max(BigDecimal.ZERO);
                BigDecimal roomPrice = booking.getTienPhong() == null ? BigDecimal.ZERO : booking.getTienPhong().max(BigDecimal.ZERO);
                BigDecimal currentRoomDiscount = booking.getGiamGia() == null ? BigDecimal.ZERO : booking.getGiamGia().max(BigDecimal.ZERO);
                BigDecimal orderTotal = roomPrice.subtract(currentRoomDiscount)
                        .add(booking.getPhiDichVu()).add(serviceAmount).max(BigDecimal.ZERO);
                if (orderTotal.compareTo(coupon.getDonHangToiThieu() == null ? BigDecimal.ZERO : coupon.getDonHangToiThieu()) < 0)
                    throw new NghiepVuException("Đơn chưa đạt tổng tối thiểu " + coupon.getDonHangToiThieu() + " ₫ để dùng mã.");

                boolean serviceCoupon = "TIEN_DICH_VU".equals(coupon.getPhamViApDung());
                BigDecimal applicableAmount = serviceCoupon ? grossServices : roomPrice;
                BigDecimal couponDiscount = ("Phần trăm".equals(coupon.getLoaiGiamGia()) || "PHAN_TRAM".equals(coupon.getLoaiGiamGia()))
                        ? applicableAmount.multiply(coupon.getGiaTri()).divide(new BigDecimal("100"), 0, java.math.RoundingMode.HALF_UP)
                        : coupon.getGiaTri();
                if (coupon.getGiaTriToiDa() != null) couponDiscount = couponDiscount.min(coupon.getGiaTriToiDa());
                couponDiscount = couponDiscount.min(applicableAmount).max(BigDecimal.ZERO);
                if (couponDiscount.signum() <= 0) throw new NghiepVuException("Khoản áp dụng mã giảm giá hiện không có giá trị.");

                // Không ghi đè nếu ưu đãi hiện tại (ví dụ giảm theo hạng thẻ) đã giảm nhiều hơn hoặc bằng mã mới.
                BigDecimal existingDiscount = serviceCoupon ? existingServiceDiscount : currentRoomDiscount;
                if (couponDiscount.compareTo(existingDiscount) <= 0) {
                    throw new NghiepVuException("Ưu đãi hiện tại đang giảm nhiều hơn hoặc bằng mã này ("
                            + String.format(Locale.forLanguageTag("vi-VN"), "%,.0f", existingDiscount) + " ₫ ≥ "
                            + String.format(Locale.forLanguageTag("vi-VN"), "%,.0f", couponDiscount)
                            + " ₫). Hệ thống giữ mức có lợi hơn cho khách và không áp dụng mã.");
                }

                // Trừ lượt sử dụng trực tiếp bằng câu UPDATE có điều kiện để chống race condition;
                // tự chuyển trạng thái sang 'Ngưng' khi dùng hết lượt cuối cùng.
                int updated = s.createNativeQuery("""
                                UPDATE dbo.ma_giam_gia
                                SET so_luot_con_dung=so_luot_con_dung-1,
                                    trang_thai=CASE WHEN so_luot_con_dung=1 THEN N'Ngưng' ELSE trang_thai END
                                WHERE id_ma_giam_gia=:id AND so_luot_con_dung>0
                                  AND trang_thai IN (N'Hoạt động','HOAT_DONG')
                                  AND bat_dau_luc<=:now AND ket_thuc_luc>:now
                                """).setParameter("id", coupon.getId()).setParameter("now", now).executeUpdate();
                if (updated != 1) throw new NghiepVuException("Mã giảm giá vừa hết lượt hoặc hết hạn. Hãy thử mã khác.");
                if (grantId != null) {
                    s.createQuery("update KhachHangMaGiamGia g set g.trangThai=:used where g.id=:id")
                            .setParameter("used", KhachHangMaGiamGia.DA_SU_DUNG).setParameter("id", grantId).executeUpdate();
                }
                booking.setMaGiamGia(coupon);
                if (serviceCoupon) {
                    allocateServiceDiscount(s, idDatPhong, couponDiscount);
                } else {
                    booking.setGiamGia(couponDiscount);
                }
                TaiChinhDatPhong.dongBo(s, idDatPhong);
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                if (e instanceof NghiepVuException ne) throw ne;
                throw new NghiepVuException("Không thể áp dụng mã giảm giá. Vui lòng thử lại.");
            }
        }
    }

    /**
     * Tổng hợp hóa đơn cho một đơn đặt phòng gồm tiền phòng, giảm giá, phụ thu,
     * tổng dịch vụ, số tiền đã thu thực tế (đã trừ hoàn tiền) và số tiền còn phải trả.
     */
    public HoaDon lapHoaDon(Long idDatPhong) {
        if (idDatPhong == null) throw new NghiepVuException("Thiếu đơn đặt phòng.");
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            DatPhong booking = s.createQuery(
                            "select d from DatPhong d join fetch d.khachHang where d.id=:id", DatPhong.class)
                    .setParameter("id", idDatPhong).uniqueResult();
            if (booking == null) throw new NghiepVuException("Không tìm thấy đơn đặt phòng.");

            BigDecimal serviceGross = s.createQuery("""
                            select coalesce(sum(sd.thanh_tien), 0)
                            from SuDungDichVu sd where sd.datPhong.id=:id
                            """, BigDecimal.class).setParameter("id", idDatPhong).getSingleResult();
            BigDecimal serviceDiscount = s.createQuery("""
                            select coalesce(sum(sd.tien_giam_gia), 0)
                            from SuDungDichVu sd where sd.datPhong.id=:id
                            """, BigDecimal.class).setParameter("id", idDatPhong).getSingleResult();
            BigDecimal paid = s.createQuery("""
                            select coalesce(sum(t.tienThanhToan), 0) from ThanhToan t
                            where t.datPhong.id=:id and t.trangThai in :paidStatuses
                            """, BigDecimal.class)
                    .setParameter("id", idDatPhong)
                    .setParameter("paidStatuses", PAID_STATUSES)
                    .getSingleResult();
            BigDecimal refunded = s.createQuery("""
                            select coalesce(sum(t.tienThanhToan), 0) from ThanhToan t
                            where t.datPhong.id=:id and t.trangThai in :refundStatuses
                            """, BigDecimal.class)
                    .setParameter("id", idDatPhong)
                    .setParameter("refundStatuses", REFUND_STATUSES)
                    .getSingleResult();

            BigDecimal grossServices = serviceGross == null ? BigDecimal.ZERO : serviceGross;
            BigDecimal serviceDiscounts = serviceDiscount == null ? BigDecimal.ZERO : serviceDiscount;
            BigDecimal serviceAmount = grossServices.subtract(serviceDiscounts).max(BigDecimal.ZERO);
            BigDecimal collected = (paid == null ? BigDecimal.ZERO : paid)
                    .subtract(refunded == null ? BigDecimal.ZERO : refunded).max(BigDecimal.ZERO);
            BigDecimal total = booking.getTienPhong().subtract(booking.getGiamGia())
                    .add(booking.getPhiDichVu()).add(serviceAmount).max(BigDecimal.ZERO).max(collected);
            HoaDon invoice = new HoaDon();
            invoice.setThoiGianLap(LocalDateTime.now());
            invoice.setTienPhong(booking.getTienPhong());
            invoice.setGiamGia(booking.getGiamGia());
            invoice.setPhiDichVu(booking.getPhiDichVu());
            invoice.setTienDichVu(grossServices);
            invoice.setGiamGiaDichVu(serviceDiscounts);
            invoice.setTongTien(total);
            invoice.setDaThanhToan(collected);
            invoice.setConPhaiTra(total.subtract(collected).max(BigDecimal.ZERO));
            invoice.setGhiChu("Tổng tiền đơn = đã thanh toán + còn phải trả; không cộng VAT 10%.");
            return invoice;
        }
    }

    /** Phân bổ số tiền giảm giá dịch vụ lần lượt vào từng dòng {@link SuDungDichVu} của đơn. */
    private void allocateServiceDiscount(Session session, Long idDatPhong, BigDecimal discount) {
        BigDecimal remaining = discount == null ? BigDecimal.ZERO : discount;
        if (remaining.signum() <= 0) return;
        var rows = session.createQuery("""
                select sd from SuDungDichVu sd
                where sd.datPhong.id=:id
                order by sd.id_su_dung_dich_vu
                """, SuDungDichVu.class).setParameter("id", idDatPhong).getResultList();
        for (SuDungDichVu row : rows) {
            row.setTien_giam_gia(BigDecimal.ZERO);
        }
        for (SuDungDichVu row : rows) {
            BigDecimal gross = row.getThanh_tien() == null ? BigDecimal.ZERO : row.getThanh_tien();
            BigDecimal applied = remaining.min(gross.max(BigDecimal.ZERO));
            if (applied.signum() > 0) {
                row.setTien_giam_gia(applied);
                remaining = remaining.subtract(applied);
            }
            if (remaining.signum() <= 0) break;
        }
        if (remaining.signum() > 0)
            throw new NghiepVuException("Giá trị giảm vượt quá tổng tiền dịch vụ có thể áp dụng.");
    }

}
