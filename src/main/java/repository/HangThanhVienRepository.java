package repository;

import entity.HangThanhVien;
import org.hibernate.Session;
import entity.TheThanhVien;
import util.HibernateConfig;

import java.math.BigDecimal;
import java.util.List;

public class HangThanhVienRepository {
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

    public int phanTramGiamDichVuCuaKhach(Long idKhachHang) {
        if (idKhachHang == null) return 0;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            var tx = session.beginTransaction();
            Long cardId = session.createQuery("select t.id from TheThanhVien t where t.khachHang.id=:customer and t.trangThai in ('Hoạt động','HOAT_DONG')", Long.class)
                    .setParameter("customer", idKhachHang).setMaxResults(1).uniqueResult();
            capNhatHangTheoNam(session, cardId);
            List<Short> result = session.createQuery("""
                    select h.phanTramGiamGiaDichVu from TheThanhVien t
                    join t.hangThanhVien h
                    where t.khachHang.id = :customerId
                      and t.trangThai in ('Hoạt động', 'HOAT_DONG')
                    """, Short.class).setParameter("customerId", idKhachHang).setMaxResults(1).list();
            int percent = result.isEmpty() || result.get(0) == null ? 0 : result.get(0).intValue();
            tx.commit();
            return percent;
        }
    }

    /** Tính hạng theo số đêm đã checkout hoặc tổng nạp trong năm hiện tại. */
    public static void capNhatHangTheoNam(Session session, Long idThe) {
        TheThanhVien card = session.find(TheThanhVien.class, idThe);
        if (card == null || card.getKhachHang() == null) return;
        int year = java.time.Year.now().getValue();
        Long nights = session.createQuery("""
                select coalesce(sum(ct.thoiGianLuuTru), 0) from DatPhongChiTiet ct
                where ct.datPhong.khachHang.id=:customer and ct.trangThai in ('Đã trả phòng','DA_TRA_PHONG')
                  and ct.thoiGianCheckOut is not null and year(ct.thoiGianCheckOut)=:year
                """, Long.class).setParameter("customer", card.getKhachHang().getId()).setParameter("year", year).getSingleResult();
        BigDecimal topups = session.createQuery("""
                select coalesce(sum(p.tienThanhToan), 0) from ThanhToan p
                where p.theThanhVien.id=:card and p.datPhong is null
                  and p.phuongThucThanhToan in ('VNPay','VNPAY') and p.trangThai in ('Thành công','THANH_CONG')
                  and year(p.thoiGianThanhToan)=:year
                """, BigDecimal.class).setParameter("card", idThe).setParameter("year", year).getSingleResult();
        List<HangThanhVien> tiers = session.createQuery("from HangThanhVien h order by h.soDemToiThieu desc", HangThanhVien.class).list();
        HangThanhVien chosen = tiers.isEmpty() ? null : tiers.get(tiers.size()-1);
        for (HangThanhVien tier : tiers) {
            boolean byNights = nights != null && nights >= tier.getSoDemToiThieu();
            boolean byTopups = topups != null && topups.compareTo(tier.getMucNapToiThieu()) >= 0;
            if (byNights || byTopups) { chosen = tier; break; }
        }
        if (chosen != null && !chosen.getIdHangThanhVien().equals(card.getIdHangThanhVien()))
            card.setHangThanhVien(chosen);
    }
}
