package repository;

import entity.Phong;
import entity.TienNghi;
import controller.NghiepVuException;
import jakarta.persistence.LockModeType;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateConfig;

import java.util.*;
import java.util.stream.Collectors;

public class TienNghiRepository {

    public List<TienNghi> danhSach(String tuKhoa) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return timTatCa(s, tuKhoa);
        }
    }

    public TienNghi layTheoId(Long id) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            TienNghi t = timTheoId(s, id);
            if (t == null) throw new NghiepVuException("Không tìm thấy tiện nghi.");
            return t;
        }
    }

    public TienNghi them(String ten, Integer soLuong) {
        String tenSach = kiemTraDauVao(ten, soLuong);
        Transaction tx = null;
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            tx = s.beginTransaction();
            if (tonTaiTen(s, tenSach, null))
                throw new NghiepVuException("Tiện nghi '" + tenSach + "' đã tồn tại.");
            TienNghi t = new TienNghi(tenSach, soLuong);
            them(s, t);
            tx.commit();
            return t;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            if (e instanceof NghiepVuException) throw (NghiepVuException) e;
            throw new RuntimeException("Lỗi thêm tiện nghi", e);
        }
    }

    public TienNghi capNhat(Long id, String ten, Integer soLuong) {
        String tenSach = kiemTraDauVao(ten, soLuong);
        Transaction tx = null;
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            tx = s.beginTransaction();
            TienNghi t = timTheoId(s, id);
            if (t == null) throw new NghiepVuException("Không tìm thấy tiện nghi.");
            if (tonTaiTen(s, tenSach, id))
                throw new NghiepVuException("Tiện nghi '" + tenSach + "' đã tồn tại.");
            long daCap = demPhongDangDung(s, id);
            if (soLuong < daCap)
                throw new NghiepVuException("Số lượng kho không thể thấp hơn số đang gán cho phòng (" + daCap + ").");
            t.setTenTienNghi(tenSach);
            t.setSoLuong(soLuong);
            s.merge(t);
            tx.commit();
            return t;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            if (e instanceof NghiepVuException) throw (NghiepVuException) e;
            throw new RuntimeException("Lỗi cập nhật tiện nghi", e);
        }
    }

    public void xoa(Long id) {
        Transaction tx = null;
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            tx = s.beginTransaction();
            TienNghi t = timTheoId(s, id);
            if (t == null) throw new NghiepVuException("Tiện nghi không tồn tại (có thể đã bị xóa).");
            long soPhong = demPhongDangDung(s, id);
            if (soPhong > 0)
                throw new NghiepVuException("Không thể xóa: tiện nghi '" + t.getTenTienNghi()
                        + "' đang được gắn cho " + soPhong + " phòng. Hãy gỡ khỏi các phòng trước.");
            xoa(s, t);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            if (e instanceof NghiepVuException) throw (NghiepVuException) e;
            throw new RuntimeException("Lỗi xóa tiện nghi", e);
        }
    }

    public List<Phong> danhSachPhong() {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return s.createQuery("select distinct p from Phong p join fetch p.tang t join fetch t.toaNha "
                    + "left join fetch p.tienNghis order by p.maPhong", Phong.class).getResultList();
        }
    }

    public List<TienNghi> danhSachTatCa() {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return s.createQuery("from TienNghi t order by t.tenTienNghi", TienNghi.class).getResultList();
        }
    }

    public Map<Long, Long> thongKeSoPhongDaGan() {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Map<Long, Long> counts = new HashMap<>();
            for (Object[] row : s.createQuery("select t.id, count(p.id) from Phong p join p.tienNghis t group by t.id", Object[].class).getResultList())
                counts.put(((Number) row[0]).longValue(), ((Number) row[1]).longValue());
            return counts;
        }
    }

    public Set<Long> idTienNghiCuaPhong(Long idPhong) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Phong room = s.createQuery("select distinct p from Phong p left join fetch p.tienNghis where p.id=:id", Phong.class)
                    .setParameter("id", idPhong).uniqueResult();
            if (room == null) throw new NghiepVuException("Không tìm thấy phòng.");
            return room.getTienNghis().stream().map(TienNghi::getId).collect(Collectors.toSet());
        }
    }

    /** Replace amenities on one room and validate inventory before changing the join table. */
    public void capNhatTienNghiChoPhong(Long idPhong, Collection<Long> idTienNghi) {
        if (idPhong == null) throw new NghiepVuException("Vui lòng chọn phòng.");
        Set<Long> desired = idTienNghi == null ? Set.of() : idTienNghi.stream()
                .filter(Objects::nonNull).collect(Collectors.toSet());
        Transaction tx = null;
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            tx = s.beginTransaction();
            Phong room = s.find(Phong.class, idPhong, LockModeType.PESSIMISTIC_WRITE);
            if (room == null) throw new NghiepVuException("Phòng đã chọn không còn tồn tại.");
            Set<Long> current = room.getTienNghis().stream().map(TienNghi::getId).collect(Collectors.toSet());
            List<TienNghi> amenities = desired.isEmpty() ? List.of() : s.createQuery(
                            "from TienNghi t where t.id in :ids order by t.id", TienNghi.class)
                    .setParameter("ids", desired).setLockMode(LockModeType.PESSIMISTIC_WRITE).getResultList();
            if (amenities.size() != desired.size()) throw new NghiepVuException("Có tiện nghi không còn tồn tại. Tải lại trang rồi thử lại.");
            for (TienNghi amenity : amenities) {
                if (current.contains(amenity.getId())) continue;
                long assigned = demPhongDangDung(s, amenity.getId());
                if (assigned >= amenity.getSoLuong())
                    throw new NghiepVuException("Tiện nghi '" + amenity.getTenTienNghi() + "' đã hết tồn kho, không thể gắn thêm cho phòng này.");
            }
            room.getTienNghis().clear();
            room.getTienNghis().addAll(amenities);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            if (e instanceof NghiepVuException) throw (NghiepVuException) e;
            throw new RuntimeException("Không thể cập nhật tiện nghi cho phòng.", e);
        }
    }

    public Phong layPhong(Long idPhong) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Phong p = s.find(Phong.class, idPhong);
            if (p == null) throw new NghiepVuException("Không tìm thấy phòng.");
            return p;
        }
    }

    public List<TienNghi> tienNghiCuaPhong(Long idPhong) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Phong p = s.find(Phong.class, idPhong);
            if (p == null) throw new NghiepVuException("Không tìm thấy phòng.");
            return p.getTienNghis().stream()
                    .sorted(Comparator.comparing(TienNghi::getTenTienNghi))
                    .collect(Collectors.toList());
        }
    }

    /** Replaces the room set carrying one amenity, enforcing its inventory quantity. */
    public void capNhatPhongChoTienNghi(Long idTienNghi, Collection<Long> idPhong) {
        if (idTienNghi == null) throw new NghiepVuException("Thiếu mã tiện nghi.");
        Set<Long> desiredRooms = idPhong == null ? Set.of() : idPhong.stream()
                .filter(Objects::nonNull).collect(Collectors.toSet());
        Transaction tx = null;
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            tx = s.beginTransaction();
            TienNghi amenity = s.find(TienNghi.class, idTienNghi, LockModeType.PESSIMISTIC_WRITE);
            if (amenity == null) throw new NghiepVuException("Không tìm thấy tiện nghi.");
            if (desiredRooms.size() > amenity.getSoLuong())
                throw new NghiepVuException("Chỉ có " + amenity.getSoLuong() + " đơn vị trong kho; hãy bỏ chọn bớt phòng.");

            List<Phong> rooms = s.createQuery("select distinct p from Phong p join fetch p.tang t join fetch t.toaNha "
                    + "left join fetch p.tienNghis", Phong.class).getResultList();
            Set<Long> knownRoomIds = rooms.stream().map(Phong::getId).collect(Collectors.toSet());
            if (!knownRoomIds.containsAll(desiredRooms))
                throw new NghiepVuException("Có phòng không còn tồn tại. Tải lại sơ đồ rồi thử lại.");

            for (Phong room : rooms) {
                boolean shouldHaveAmenity = desiredRooms.contains(room.getId());
                boolean alreadyHasAmenity = room.getTienNghis().stream()
                        .anyMatch(item -> idTienNghi.equals(item.getId()));
                if (shouldHaveAmenity && !alreadyHasAmenity) room.getTienNghis().add(amenity);
                else if (!shouldHaveAmenity && alreadyHasAmenity)
                    room.getTienNghis().removeIf(item -> idTienNghi.equals(item.getId()));
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            if (e instanceof NghiepVuException) throw (NghiepVuException) e;
            throw new RuntimeException("Lỗi lưu danh sách phòng của tiện nghi.", e);
        }
    }

    private String kiemTraDauVao(String ten, Integer soLuong) {
        if (ten == null || ten.isBlank()) throw new NghiepVuException("Tên tiện nghi không được để trống.");
        String sach = ten.trim().replaceAll("\\s+", " ");
        if (sach.length() > 100) throw new NghiepVuException("Tên tiện nghi tối đa 100 ký tự.");
        if (soLuong == null || soLuong < 0) throw new NghiepVuException("Số lượng phải là số nguyên >= 0.");
        return sach;
    }

    public List<TienNghi> timTatCa(Session s, String tuKhoa) {
        boolean coLoc = tuKhoa != null && !tuKhoa.isBlank();
        String hql = "from TienNghi t" + (coLoc ? " where lower(t.tenTienNghi) like :kw" : "")
                + " order by t.id desc";
        var q = s.createQuery(hql, TienNghi.class);
        if (coLoc) q.setParameter("kw", "%" + tuKhoa.trim().toLowerCase() + "%");
        return q.getResultList();
    }

    public TienNghi timTheoId(Session s, Long id) {
        return s.find(TienNghi.class, id);
    }

    /** Kiểm tra trùng tên (không phân biệt hoa thường). boQuaId dùng khi cập nhật để không tự trùng chính nó. */
    public boolean tonTaiTen(Session s, String ten, Long boQuaId) {
        String hql = "select count(t) from TienNghi t where lower(t.tenTienNghi) = :ten"
                + (boQuaId != null ? " and t.id <> :id" : "");
        var q = s.createQuery(hql, Long.class).setParameter("ten", ten.trim().toLowerCase());
        if (boQuaId != null) q.setParameter("id", boQuaId);
        return q.getSingleResult() > 0;
    }

    /** Số phòng đang gắn tiện nghi này (bảng tien_nghi_phong). */
    public long demPhongDangDung(Session s, Long idTienNghi) {
        return s.createQuery("select count(p) from Phong p join p.tienNghis t where t.id = :id", Long.class)
                .setParameter("id", idTienNghi)
                .getSingleResult();
    }

    public void them(Session s, TienNghi t) { s.persist(t); }

    public void xoa(Session s, TienNghi t) { s.remove(t); }

    public List<TienNghi> timTheoDanhSachId(Session s, List<Long> ids) {
        if (ids.isEmpty()) return List.of();
        return s.createQuery("from TienNghi t where t.id in :ids", TienNghi.class)
                .setParameter("ids", ids)
                .getResultList();
    }
}
