package repository;

import entity.HangThanhVien;
import org.hibernate.Session;
import entity.TheThanhVien;
import entity.MaGiamGia;
import util.HibernateConfig;

import java.math.BigDecimal;
import java.util.List;
import controller.NghiepVuException;
import org.hibernate.Transaction;

public class HangThanhVienRepository {
    private static final List<String> ACTIVE_CARD_STATUSES = List.of("Hoạt động", "HOAT_DONG");
    private static final List<String> CHECKED_OUT_STATUSES = List.of("Đã trả phòng", "DA_TRA_PHONG");
    private static final List<String> PAID_STATUSES = List.of("Thành công", "THANH_CONG");
    private static final List<String> COMPLETED_SERVICE_STATUSES = List.of("DA_HOAN_THANH", "Đã hoàn thành");

    public List<HangThanhVien> getAll() {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.createQuery("FROM HangThanhVien h ORDER BY h.soDemToiThieu", HangThanhVien.class).list();
        }
    }

    public HangThanhVien getOne(Long id) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.find(HangThanhVien.class, id);
        }
    }

    public void luuHang(HangThanhVien input) {
        if (input == null) throw new NghiepVuException("Thiếu thông tin hạng thành viên.");
        Transaction tx = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            tx = session.beginTransaction();
            HangThanhVien target = input.getIdHangThanhVien() == null
                    ? new HangThanhVien() : session.find(HangThanhVien.class, input.getIdHangThanhVien());
            if (target == null) throw new NghiepVuException("Không tìm thấy hạng thành viên cần sửa.");
            target.setMaHangThanhVien(input.getMaHangThanhVien());
            target.setTenHangThanhVien(input.getTenHangThanhVien());
            target.setSoDemToiThieu(input.getSoDemToiThieu());
            target.setMucNapToiThieu(input.getMucNapToiThieu());
            target.setPhanTramGiamGiaPhong(input.getPhanTramGiamGiaPhong());
            target.setPhanTramGiamGiaDichVu(input.getPhanTramGiamGiaDichVu());
            if (input.getIdHangThanhVien() == null) session.persist(target);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            if (e instanceof NghiepVuException business) throw business;
            throw new NghiepVuException("Không lưu được hạng thành viên. Mã hạng có thể đã tồn tại.", e);
        }
    }

    /** Xóa hạng, bỏ liên kết khuyến mãi và xét lại hạng các thẻ đang dùng hạng đó. */
    public int xoaHangVaXetLaiThe(Long idHang) {
        if (idHang == null) throw new NghiepVuException("Thiếu ID hạng cần xóa.");
        Transaction tx = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            tx = session.beginTransaction();
            HangThanhVien tier = session.find(HangThanhVien.class, idHang);
            if (tier == null) throw new NghiepVuException("Không tìm thấy hạng thành viên cần xóa.");

            List<Long> affectedIds = session.createQuery(
                            "select t.id from TheThanhVien t where t.hangThanhVien.id=:tierId", Long.class)
                    .setParameter("tierId", idHang).getResultList();
            for (Long cardId : affectedIds) {
                TheThanhVien card = session.find(TheThanhVien.class, cardId);
                if (card != null) card.setHangThanhVien(null);
            }
            List<MaGiamGia> coupons = session.createQuery(
                            "from MaGiamGia g where g.hangThanhVien.id=:tierId", MaGiamGia.class)
                    .setParameter("tierId", idHang).getResultList();
            for (MaGiamGia coupon : coupons) coupon.setHangThanhVien(null);

            session.flush();
            session.remove(tier);
            session.flush();

            List<HangThanhVien> remainingTiers = session.createQuery(
                    "from HangThanhVien h order by h.soDemToiThieu desc, h.mucNapToiThieu desc", HangThanhVien.class).list();
            HangThanhVien nearestFallback = remainingTiers.isEmpty()
                    ? null : remainingTiers.get(remainingTiers.size() - 1);
            for (Long cardId : affectedIds) {
                capNhatHangTheoNam(session, cardId);
                TheThanhVien card = session.find(TheThanhVien.class, cardId);
                if (card != null && card.getHangThanhVien() == null && nearestFallback != null)
                    card.setHangThanhVien(nearestFallback);
            }
            tx.commit();
            return affectedIds.size();
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            if (e instanceof NghiepVuException business) throw business;
            throw new NghiepVuException("Không xóa được hạng thành viên. Dữ liệu liên quan đã được giữ nguyên.", e);
        }
    }

    public int phanTramGiamDichVuCuaKhach(Long idKhachHang) {
        if (idKhachHang == null) return 0;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            var tx = session.beginTransaction();
            Long cardId = session.createQuery("select t.id from TheThanhVien t where t.khachHang.id=:customer and t.trangThai in :activeStatuses", Long.class)
                    .setParameter("customer", idKhachHang)
                    .setParameter("activeStatuses", ACTIVE_CARD_STATUSES)
                    .setMaxResults(1).uniqueResult();
            capNhatHangTheoNam(session, cardId);
            List<Short> result = session.createQuery("""
                    select h.phanTramGiamGiaDichVu from TheThanhVien t
                    join t.hangThanhVien h
                    where t.khachHang.id = :customerId
                      and t.trangThai in :activeStatuses
                    """, Short.class)
                    .setParameter("customerId", idKhachHang)
                    .setParameter("activeStatuses", ACTIVE_CARD_STATUSES)
                    .setMaxResults(1).list();
            int percent = result.isEmpty() || result.get(0) == null ? 0 : result.get(0).intValue();
            tx.commit();
            return percent;
        }
    }

    /** Tính hạng theo số đêm đã checkout hoặc tổng nạp trong năm hiện tại. */
    public static void capNhatHangTheoNam(Session session, Long idThe) {
        if (session == null || idThe == null) return;
        TheThanhVien card = session.find(TheThanhVien.class, idThe);
        if (card == null || card.getKhachHang() == null) return;
        int year = java.time.Year.now().getValue();
        Long nights = session.createQuery("""
                select coalesce(sum(ct.thoiGianLuuTru), 0) from DatPhongChiTiet ct
                where ct.datPhong.khachHang.id=:customer and ct.trangThai in :checkedOutStatuses
                  and ct.thoiGianCheckOut is not null and year(ct.thoiGianCheckOut)=:year
                """, Long.class)
                .setParameter("customer", card.getKhachHang().getId())
                .setParameter("checkedOutStatuses", CHECKED_OUT_STATUSES)
                .setParameter("year", year).getSingleResult();
        BigDecimal topups = session.createQuery("""
                select coalesce(sum(p.tienThanhToan), 0) from ThanhToan p
                where p.theThanhVien.id=:card and p.datPhong is null
                  and p.tienThanhToan > 0 and p.trangThai in :paidStatuses
                  and year(p.thoiGianThanhToan)=:year
                """, BigDecimal.class)
                .setParameter("card", idThe)
                .setParameter("paidStatuses", PAID_STATUSES)
                .setParameter("year", year).getSingleResult();
        Long paidBookings = session.createQuery("""
                        select count(p.id) from ThanhToan p
                        where p.datPhong.khachHang.id=:customer and p.tienThanhToan > 0
                          and p.trangThai in :paidStatuses
                          and year(p.thoiGianThanhToan)=:year
                        """, Long.class)
                .setParameter("customer", card.getKhachHang().getId())
                .setParameter("paidStatuses", PAID_STATUSES)
                .setParameter("year", year).getSingleResult();
        Long completedServiceCharges = session.createQuery("""
                        select count(s.id_su_dung_dich_vu) from SuDungDichVu s
                        where s.datPhong.khachHang.id=:customer and s.thanh_tien > 0
                          and s.thoi_gian_su_dung is not null
                          and s.trang_thai in :completedStatuses
                          and year(s.thoi_gian_su_dung)=:year
                        """, Long.class)
                .setParameter("customer", card.getKhachHang().getId())
                .setParameter("completedStatuses", COMPLETED_SERVICE_STATUSES)
                .setParameter("year", year).getSingleResult();
        List<HangThanhVien> tiers = session.createQuery("from HangThanhVien h order by h.soDemToiThieu desc", HangThanhVien.class).list();
        // Chỉ xét hạng khi khách có đêm đã trả phòng thành công, giao dịch thành công hoặc mức nạp đạt ngưỡng.
        HangThanhVien chosen = null;
        for (HangThanhVien tier : tiers) {
            boolean byNights = nights != null && nights >= tier.getSoDemToiThieu();
            boolean byTopups = topups != null && topups.compareTo(tier.getMucNapToiThieu()) >= 0;
            boolean baseTierActivity = "HOI_VIEN".equalsIgnoreCase(tier.getMaHangThanhVien())
                    && ((nights != null && nights > 0)
                    || (paidBookings != null && paidBookings > 0)
                    || (completedServiceCharges != null && completedServiceCharges > 0));
            if (byNights || byTopups || baseTierActivity) { chosen = tier; break; }
        }
        Long currentTierId = card.getHangThanhVien() == null ? null : card.getHangThanhVien().getIdHangThanhVien();
        Long chosenTierId = chosen == null ? null : chosen.getIdHangThanhVien();
        if (!java.util.Objects.equals(currentTierId, chosenTierId)) {
            card.setHangThanhVien(chosen);
        }
    }

    /** Xét lại toàn bộ thẻ đang hoạt động theo số đêm/nạp tiền của năm hiện tại. */
    public static int capNhatTatCaHangTheoNam() {
        try (Session session = util.HibernateConfig.getFACTORY().openSession()) {
            var tx = session.beginTransaction();
            List<Long> cardIds = session.createQuery(
                            "select t.id from TheThanhVien t where t.trangThai in :activeStatuses",
                            Long.class)
                    .setParameter("activeStatuses", ACTIVE_CARD_STATUSES)
                    .getResultList();
            for (Long cardId : cardIds) capNhatHangTheoNam(session, cardId);
            tx.commit();
            return cardIds.size();
        }
    }
}
