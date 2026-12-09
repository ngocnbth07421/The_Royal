package repository;

import controller.NghiepVuException;
import entity.DichVu;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateConfig;

import java.util.List;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

public class DichVuRepository {

    public List<DichVu> getAll() {
        return search(null, null);
    }

    public List<DichVu> search(String tuKhoa, String trangThai) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            StringBuilder hql = new StringBuilder("FROM DichVu d WHERE 1 = 1");
            if (tuKhoa != null && !tuKhoa.isBlank()) {
                hql.append(" AND (LOWER(d.ma_dich_vu) LIKE :kw OR LOWER(d.ten_dich_vu) LIKE :kw OR LOWER(d.danh_muc) LIKE :kw)");
            }
            if (trangThai != null && !trangThai.isBlank()) {
                if ("Hoạt động".equals(trangThai) || "HOAT_DONG".equals(trangThai)) {
                    hql.append(" AND d.trang_thai IN :activeStatuses");
                } else {
                    hql.append(" AND d.trang_thai IN :inactiveStatuses");
                }
            }
            hql.append(" ORDER BY d.id_dich_vu DESC");
            var q = session.createQuery(hql.toString(), DichVu.class);
            if (tuKhoa != null && !tuKhoa.isBlank()) {
                q.setParameter("kw", "%" + tuKhoa.trim().toLowerCase() + "%");
            }
            if ("Hoạt động".equals(trangThai) || "HOAT_DONG".equals(trangThai)) {
                q.setParameter("activeStatuses", List.of("Hoạt động", "HOAT_DONG"));
            } else if (trangThai != null && !trangThai.isBlank()) {
                q.setParameter("inactiveStatuses", List.of("Ngưng", "NGUNG"));
            }
            return q.getResultList();
        }
    }

    public DichVu getOne(Long id) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.find(DichVu.class, id);
        }
    }

    public Map<Long, Long> getUsageCounts() {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            Map<Long, Long> counts = new LinkedHashMap<>();
            for (Object[] row : session.createQuery("""
                    select s.dichVu.id_dich_vu, count(s.id_su_dung_dich_vu)
                    from SuDungDichVu s group by s.dichVu.id_dich_vu
                    """, Object[].class).getResultList()) {
                counts.put(((Number) row[0]).longValue(), ((Number) row[1]).longValue());
            }
            return counts;
        }
    }

    public boolean hasUsage(Long id) {
        if (id == null) return false;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            Long count = session.createQuery("select count(s.id_su_dung_dich_vu) from SuDungDichVu s where s.dichVu.id_dich_vu=:id", Long.class)
                    .setParameter("id", id).getSingleResult();
            return count != null && count > 0;
        }
    }

    public void add(DichVu dv) {
        validatePrice(dv);
        Transaction transaction = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            transaction = session.beginTransaction();
            session.persist(dv);
            transaction.commit();
        } catch (RuntimeException e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw e;
        }
    }

    public void update(DichVu dv) {
        validatePrice(dv);
        Transaction transaction = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            transaction = session.beginTransaction();
            Long usageCount = session.createQuery(
                            "select count(s.id_su_dung_dich_vu) from SuDungDichVu s where s.dichVu.id_dich_vu=:id", Long.class)
                    .setParameter("id", dv.getId_dich_vu()).getSingleResult();
            if (usageCount != null && usageCount > 0)
                throw new NghiepVuException("Dịch vụ đã phát sinh lượt sử dụng nên không thể sửa. Hãy tạo dịch vụ mới để thay đổi thông tin.");
            session.merge(dv);
            transaction.commit();
        } catch (RuntimeException e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw e;
        }
    }

    private void validatePrice(DichVu dv) {
        BigDecimal price = dv == null ? null : dv.getDon_gia();
        if (price == null || price.signum() < 0) {
            throw new NghiepVuException("Đơn giá dịch vụ phải là số không âm.");
        }
        if (price.remainder(new BigDecimal("1000")).compareTo(BigDecimal.ZERO) != 0) {
            throw new NghiepVuException("Đơn giá dịch vụ phải chia hết cho 1.000 đ.");
        }
    }

    public void toggleStatus(Long id) {
        Transaction transaction = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            transaction = session.beginTransaction();
            DichVu service = session.find(DichVu.class, id);
            if (service == null) throw new NghiepVuException("Không tìm thấy dịch vụ.");
            boolean active = "Hoạt động".equalsIgnoreCase(service.getTrang_thai())
                    || "HOAT_DONG".equalsIgnoreCase(service.getTrang_thai());
            service.setTrang_thai(active ? "NGUNG" : "HOAT_DONG");
            transaction.commit();
        } catch (RuntimeException e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw e;
        }
    }
}
