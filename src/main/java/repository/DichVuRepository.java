package repository;

import controller.NghiepVuException;
import entity.DichVu;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateConfig;

import java.util.List;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * Repository quản lý danh mục dịch vụ khách sạn ({@link DichVu}).
 * Hỗ trợ tìm kiếm, thêm/sửa có bảo toàn lịch sử giá cũ và bật/tắt trạng thái hoạt động.
 */
public class DichVuRepository {

    /** Lấy toàn bộ dịch vụ hiện hành (đã loại bỏ các bản sao lưu lịch sử mã {@code OLD-*}). */
    public List<DichVu> getAll() {
        return search(null, null);
    }

    /** Lấy tất cả dịch vụ kể cả bản sao lưu {@code OLD-*} để hiển thị chính xác lịch sử sử dụng dịch vụ. */
    public List<DichVu> getAllForUsageHistory() {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.createQuery("FROM DichVu d ORDER BY d.id_dich_vu DESC", DichVu.class).getResultList();
        }
    }

    /**
     * Tìm kiếm dịch vụ hiện hành theo từ khóa (mã, tên, danh mục) và trạng thái.
     * Luôn ẩn các bản ghi lưu trữ có tiền tố {@code OLD-}.
     */
    public List<DichVu> search(String tuKhoa, String trangThai) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            StringBuilder hql = new StringBuilder("FROM DichVu d WHERE d.ma_dich_vu NOT LIKE 'OLD-%'");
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

    /** Tìm một dịch vụ theo ID. */
    public DichVu getOne(Long id) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.find(DichVu.class, id);
        }
    }

    /** Thêm mới dịch vụ sau khi kiểm tra đơn giá hợp lệ. */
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

    /**
     * Cập nhật thông tin dịch vụ.
     * Nếu dịch vụ đã có lượt sử dụng, tự động tạo bản sao lưu ({@code OLD-*}) ở trạng thái NGUNG
     * và trỏ lịch sử sử dụng cũ sang bản sao này để không làm sai lệch hóa đơn/đơn giá cũ.
     */
    public void update(DichVu dv) {
        validatePrice(dv);
        Transaction transaction = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            transaction = session.beginTransaction();
            DichVu current = session.find(DichVu.class, dv.getId_dich_vu());
            if (current == null) throw new NghiepVuException("Không tìm thấy dịch vụ.");

            Long usageCount = session.createQuery(
                            "select count(s.id_su_dung_dich_vu) from SuDungDichVu s where s.dichVu.id_dich_vu=:id", Long.class)
                    .setParameter("id", current.getId_dich_vu()).getSingleResult();
            if (usageCount != null && usageCount > 0) {
                DichVu archived = new DichVu();
                archived.setMa_dich_vu(createArchiveCode(session));
                archived.setTen_dich_vu(current.getTen_dich_vu());
                archived.setDanh_muc(current.getDanh_muc());
                archived.setDon_vi_tinh(current.getDon_vi_tinh());
                archived.setDon_gia(current.getDon_gia());
                archived.setTrang_thai("NGUNG");
                session.persist(archived);
                session.flush();

                session.createQuery(
                                "update SuDungDichVu s set s.dichVu=:archived where s.dichVu.id_dich_vu=:currentId")
                        .setParameter("archived", archived)
                        .setParameter("currentId", current.getId_dich_vu())
                        .executeUpdate();
            }

            current.setMa_dich_vu(dv.getMa_dich_vu());
            current.setTen_dich_vu(dv.getTen_dich_vu());
            current.setDanh_muc(dv.getDanh_muc());
            current.setDon_vi_tinh(dv.getDon_vi_tinh());
            current.setDon_gia(dv.getDon_gia());
            current.setTrang_thai(dv.getTrang_thai());
            transaction.commit();
        } catch (RuntimeException e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw e;
        }
    }

    /** Sinh mã dịch vụ lưu trữ duy nhất có tiền tố {@code OLD-}. */
    private String createArchiveCode(Session session) {
        String code;
        do {
            code = "OLD-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        } while (session.createQuery("select count(d.id_dich_vu) from DichVu d where d.ma_dich_vu=:code", Long.class)
                .setParameter("code", code).getSingleResult() > 0);
        return code;
    }

    /** Kiểm tra đơn giá dịch vụ phải không âm và là bội số của 1.000 đ. */
    private void validatePrice(DichVu dv) {
        BigDecimal price = dv == null ? null : dv.getDon_gia();
        if (price == null || price.signum() < 0) {
            throw new NghiepVuException("Đơn giá dịch vụ phải là số không âm.");
        }
        if (price.remainder(new BigDecimal("1000")).compareTo(BigDecimal.ZERO) != 0) {
            throw new NghiepVuException("Đơn giá dịch vụ phải chia hết cho 1.000 đ.");
        }
    }

    /** Chuyển đổi qua lại giữa trạng thái {@code HOAT_DONG} và {@code NGUNG} của dịch vụ. */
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
