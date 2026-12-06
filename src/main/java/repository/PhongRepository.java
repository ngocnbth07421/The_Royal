package repository;

import entity.Phong;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateConfig;

import java.util.List;
import entity.DatPhongChiTiet;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class PhongRepository {
    private Session getSession() {
        return HibernateConfig.getFACTORY().openSession();
    }

    /** Unclassified rooms are unavailable for sale and must stay in technical maintenance. */
    public void capNhatTrangThaiPhongChuaPhanLoai() {
        try (Session session = getSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                session.createNativeQuery("UPDATE dbo.phong SET trang_thai = N'Bảo trì' " +
                        "WHERE id_loai_phong IS NULL AND trang_thai NOT IN (N'Bảo trì', N'BAO_TRI')")
                        .executeUpdate();
                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) transaction.rollback();
                throw e;
            }
        }
    }

    public List<Phong> getAll() {
        try (Session session = getSession()) {
            return session.createQuery(
                    "SELECT DISTINCT p FROM Phong p LEFT JOIN FETCH p.tang t LEFT JOIN FETCH t.toaNha LEFT JOIN FETCH p.loaiPhong LEFT JOIN FETCH p.tienNghis ORDER BY p.id ASC",
                    Phong.class).list();
        }
    }

    public List<Phong> getPage(int page, int pageSize) {
        try (Session session = getSession()) {
            return session.createQuery("""
                            SELECT p FROM Phong p
                              LEFT JOIN FETCH p.tang t
                              LEFT JOIN FETCH t.toaNha
                              LEFT JOIN FETCH p.loaiPhong
                            ORDER BY p.id DESC
                            """, Phong.class)
                    .setFirstResult(Math.max(0, (page - 1) * pageSize))
                    .setMaxResults(pageSize)
                    .getResultList();
        }
    }

    /** All rooms for the shared client-side table pager used by the management screen. */
    public List<Phong> getAllForList() {
        try (Session session = getSession()) {
            return session.createQuery("""
                            SELECT p FROM Phong p
                              LEFT JOIN FETCH p.tang t
                              LEFT JOIN FETCH t.toaNha
                              LEFT JOIN FETCH p.loaiPhong
                            ORDER BY p.id DESC
                            """, Phong.class)
                    .getResultList();
        }
    }

    public Phong getDetailed(Long id) {
        try (Session session = getSession()) {
            List<Phong> rows = session.createQuery("""
                    SELECT p FROM Phong p
                      LEFT JOIN FETCH p.tang t LEFT JOIN FETCH t.toaNha
                      LEFT JOIN FETCH p.loaiPhong lp LEFT JOIN FETCH lp.loaiGiuong
                    WHERE p.id = :id
                    """, Phong.class).setParameter("id", id).getResultList();
            return rows.isEmpty() ? null : rows.get(0);
        }
    }

    public List<DatPhongChiTiet> getBookingPeriods(Long idPhong) {
        try (Session session = getSession()) {
            return session.createQuery("""
                    SELECT ct FROM DatPhongChiTiet ct
                      JOIN FETCH ct.datPhong dp
                      LEFT JOIN FETCH dp.khachHang
                    WHERE ct.phong.id = :id AND ct.trangThai NOT IN :excluded
                    ORDER BY dp.thoiGianNhanPhong DESC
                    """, DatPhongChiTiet.class)
                    .setParameter("id", idPhong)
                    .setParameter("excluded", List.of(DatPhongChiTiet.DA_HUY, DatPhongChiTiet.KHONG_THANH_CONG))
                    .getResultList();
        }
    }

    /** Trạng thái vận hành suy ra từ các đơn còn hiệu lực để sơ đồ phòng phản ánh booking mới ngay. */
    public Map<Long, String> getBookingRoomStatuses() {
        return getBookingRoomStatuses(null, null);
    }

    /** Trả trạng thái phòng theo khoảng ngày được chọn trên sơ đồ. */
    public Map<Long, String> getBookingRoomStatuses(LocalDate checkIn, LocalDate checkOut) {
        try (Session session = getSession()) {
            boolean byDateRange = checkIn != null && checkOut != null;
            String hql = """
                    SELECT ct.phong.id, ct.trangThai, dp.thoiGianNhanPhong, dp.thoiGianTraPhong
                    FROM DatPhongChiTiet ct JOIN ct.datPhong dp
                    WHERE ct.trangThai IN :active
                    """;
            if (byDateRange) hql += " AND dp.thoiGianNhanPhong < :checkOut AND dp.thoiGianTraPhong > :checkIn";
            hql += " ORDER BY dp.thoiGianNhanPhong DESC";
            var query = session.createQuery(hql, Object[].class)
                    .setParameter("active", List.of(DatPhongChiTiet.TAM_GIU, DatPhongChiTiet.CHUA_XAC_NHAN,
                            DatPhongChiTiet.DA_XAC_NHAN, DatPhongChiTiet.KHACH_DANG_O,
                            "TAM_GIU", "CHUA_XAC_NHAN", "DA_XAC_NHAN", "KHACH_DANG_O"));
            if (byDateRange) query.setParameter("checkIn", checkIn.atTime(14, 0))
                    .setParameter("checkOut", checkOut.atTime(12, 0));
            List<Object[]> rows = query.getResultList();
            LocalDateTime now = LocalDateTime.now();
            Map<Long, String> result = new HashMap<>();
            for (Object[] row : rows) {
                Long roomId = (Long) row[0];
                String bookingStatus = (String) row[1];
                String operational;
                if (DatPhongChiTiet.KHACH_DANG_O.equals(bookingStatus) || "KHACH_DANG_O".equals(bookingStatus)) {
                    operational = byDateRange || !now.isBefore((LocalDateTime) row[2]) ? Phong.DANG_O : Phong.GIU_CHO;
                } else {
                    operational = Phong.GIU_CHO;
                }
                // An occupied stay takes precedence over another reservation for the same room.
                if (!Phong.DANG_O.equals(result.get(roomId)) || Phong.DANG_O.equals(operational))
                    result.put(roomId, operational);
            }
            return result;
        }
    }

    public long count() {
        try (Session session = getSession()) {
            return session.createQuery("SELECT COUNT(p.id) FROM Phong p", Long.class).uniqueResult();
        }
    }

    public Phong getOne(Long id) {
        try (Session session = getSession()) {
            List<Phong> rows = session.createQuery("""
                    SELECT p FROM Phong p
                      LEFT JOIN FETCH p.tang
                      LEFT JOIN FETCH p.loaiPhong
                    WHERE p.id = :id
                    """, Phong.class)
                    .setParameter("id", id)
                    .getResultList();
            return rows.isEmpty() ? null : rows.get(0);
        }
    }

    public Phong findByMaPhong(String maPhong) {
        try (Session session = getSession()) {
            return session.createQuery("FROM Phong WHERE maPhong = :maPhong", Phong.class)
                    .setParameter("maPhong", maPhong)
                    .uniqueResult();
        }
    }

    public void add(Phong phong) {
        Transaction tx = null;
        try (Session session = getSession()) {
            tx = session.beginTransaction();
            if (phong.getIdTang() == null || phong.getIdLoaiPhong() == null)
                throw new IllegalArgumentException("Vui lòng chọn tòa/tầng và loại phòng.");
            phong.setTang(session.getReference(entity.Tang.class, phong.getIdTang()));
            phong.setLoaiPhong(session.getReference(entity.LoaiPhong.class, phong.getIdLoaiPhong()));
            session.persist(phong);
            tx.commit();
        } catch (RuntimeException e) {
            rollbackSafely(tx, e);
            throw e;
        }
    }

    private void rollbackSafely(Transaction tx, RuntimeException original) {
        if (tx == null || !tx.isActive()) return;
        try { tx.rollback(); } catch (RuntimeException rollbackError) { original.addSuppressed(rollbackError); }
    }

    public void update(Phong phong) {
        Transaction tx = null;
        try (Session session = getSession()) {
            tx = session.beginTransaction();
            Phong managed = session.find(Phong.class, phong.getId());
            if (managed == null) throw new IllegalArgumentException("Không tìm thấy phòng cần cập nhật.");
            managed.setMaPhong(phong.getMaPhong());
            if (phong.getIdTang() == null)
                throw new IllegalArgumentException("Vui lòng chọn tòa/tầng.");
            managed.setTang(session.getReference(entity.Tang.class, phong.getIdTang()));
            managed.setLoaiPhong(phong.getIdLoaiPhong() == null ? null
                    : session.getReference(entity.LoaiPhong.class, phong.getIdLoaiPhong()));
            managed.setHinhAnhPhong(phong.getHinhAnhPhong());
            managed.setTrangThai(phong.getTrangThai());
            managed.setGhiChu(phong.getGhiChu());
            tx.commit();
        } catch (RuntimeException e) {
            rollbackSafely(tx, e);
            throw e;
        }
    }

    public void delete(Long id) {
        Transaction tx = null;
        try (Session session = getSession()) {
            tx = session.beginTransaction();
            Phong room = session.find(Phong.class, id);
            if (room != null) session.remove(room);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }
}
