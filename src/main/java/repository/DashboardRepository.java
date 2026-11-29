package repository;

import org.hibernate.Session;
import util.HibernateConfig;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Read-only aggregates for the administrator dashboard. */
public class DashboardRepository {
    public Map<String, Object> loadStatistics() {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            Map<String, Object> stats = new LinkedHashMap<>();
            stats.put("totalRooms", count(session, "select count(p.id) from Phong p"));
            stats.put("totalBookings", count(session, "select count(d.id) from DatPhong d"));
            stats.put("totalCustomers", count(session, "select count(k.id) from KhachHang k"));
            stats.put("totalStaff", count(session,
                    "select count(nv.idNhanVien) from NhanVien nv where nv.vaiTro is null or nv.vaiTro.maVaiTro <> 'ADMIN'"));
            stats.put("totalServices", count(session, "select count(d.id_dich_vu) from DichVu d"));
            stats.put("serviceUses", count(session, "select count(s.id_su_dung_dich_vu) from SuDungDichVu s"));
            stats.put("successfulPayments", count(session,
                    "select count(tt.id) from ThanhToan tt where tt.trangThai in ('Thành công', 'THANH_CONG')"));
            stats.put("revenueCollected", sum(session,
                    "select sum(tt.tienThanhToan) from ThanhToan tt where tt.trangThai in ('Thành công', 'THANH_CONG')"));
            stats.put("activeMemberCards", count(session,
                    "select count(t.id) from TheThanhVien t where t.trangThai in ('Hoạt động', 'HOAT_DONG')"));
            stats.put("memberBalance", sum(session,
                    "select sum(t.soDu) from TheThanhVien t where t.trangThai in ('Hoạt động', 'HOAT_DONG')"));
            stats.put("roomStatusCounts", groupedCounts(session,
                    "select p.trangThai, count(p.id) from Phong p group by p.trangThai"));
            stats.put("bookingStatusCounts", groupedCounts(session,
                    "select c.trangThai, count(distinct c.datPhong.id) from DatPhongChiTiet c group by c.trangThai"));
            return stats;
        }
    }

    /**
     * Safely execute a count query. Returns 0 if the query returns null.
     */
    private Long count(Session session, String hql) {
        try {
            Long value = session.createQuery(hql, Long.class).getSingleResult();
            return value != null ? value : 0L;
        } catch (Exception e) {
            // Log could be added; for now return 0 to avoid breaking dashboard
            return 0L;
        }
    }

    private BigDecimal sum(Session session, String hql) {
        BigDecimal value = session.createQuery(hql, BigDecimal.class).getSingleResult();
        return value == null ? BigDecimal.ZERO : value;
    }

    private Map<String, Long> groupedCounts(Session session, String hql) {
        Map<String, Long> values = new LinkedHashMap<>();
        List<Object[]> rows = session.createQuery(hql, Object[].class).getResultList();
        for (Object[] row : rows) {
            values.put(String.valueOf(row[0]), ((Number) row[1]).longValue());
        }
        return values;
    }
}
