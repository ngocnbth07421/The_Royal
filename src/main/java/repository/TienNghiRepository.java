package repository;

import entity.Phong;
import entity.TienNghi;
import entity.TienNghiPhong;
import controller.NghiepVuException;
import jakarta.persistence.LockModeType;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateConfig;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Repository quản lý kho tiện nghi ({@link TienNghi}) và phân bổ số lượng tiện nghi cho từng phòng ({@link TienNghiPhong});
 * đảm bảo ràng buộc tồn kho bằng khóa bi quan và tương thích ngược với CSDL cũ chưa có cột {@code so_luong}.
 */
public class TienNghiRepository {

    /** Tìm kiếm danh sách tiện nghi theo từ khóa (tên tiện nghi). */
    public List<TienNghi> danhSach(String tuKhoa) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return timTatCa(s, tuKhoa);
        }
    }

    /** Lấy chi tiết một tiện nghi theo mã, ném {@link NghiepVuException} nếu không tồn tại. */
    public TienNghi layTheoId(Long id) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            TienNghi t = timTheoId(s, id);
            if (t == null) throw new NghiepVuException("Không tìm thấy tiện nghi.");
            return t;
        }
    }

    /** Thêm mới tiện nghi vào kho sau khi kiểm tra hợp lệ và chống trùng tên. */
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

    /** Cập nhật tên và số lượng tồn kho của tiện nghi; không cho phép giảm tồn kho thấp hơn số đang gán cho các phòng. */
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

    /** Xóa tiện nghi khỏi kho; chỉ cho phép xóa khi không còn phòng nào đang sử dụng tiện nghi đó. */
    public void xoa(Long id) {
        Transaction tx = null;
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            tx = s.beginTransaction();
            TienNghi t = timTheoId(s, id);
            if (t == null) throw new NghiepVuException("Tiện nghi không tồn tại (có thể đã bị xóa).");
            // Chỉ đếm dòng liên kết thay vì đọc cột so_luong để an toàn với CSDL cũ chưa migrate cột số lượng
            Number linkedRooms = (Number) s.createNativeQuery(
                            "select count(*) from tien_nghi_phong where id_tien_nghi = :id")
                    .setParameter("id", id).getSingleResult();
            long soPhong = linkedRooms == null ? 0 : linkedRooms.longValue();
            if (soPhong > 0)
                throw new NghiepVuException("Không thể xóa: tiện nghi '" + t.getTenTienNghi()
                        + "' đang phân bổ " + soPhong + " đơn vị cho các phòng. Hãy thu hồi trước.");
            xoa(s, t);
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                try { tx.rollback(); }
                catch (RuntimeException rollbackError) { e.addSuppressed(rollbackError); }
            }
            if (e instanceof NghiepVuException) throw (NghiepVuException) e;
            throw new RuntimeException("Lỗi xóa tiện nghi", e);
        }
    }

    /** Lấy danh sách tất cả phòng kèm tầng, tòa nhà và tiện nghi để phục vụ màn hình phân bổ. */
    public List<Phong> danhSachPhong() {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return s.createQuery("select distinct p from Phong p join fetch p.tang t join fetch t.toaNha "
                    + "left join fetch p.tienNghis order by p.maPhong", Phong.class).getResultList();
        }
    }

    /** Lấy toàn bộ danh sách tiện nghi sắp xếp theo tên tăng dần. */
    public List<TienNghi> danhSachTatCa() {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return s.createQuery("from TienNghi t order by t.tenTienNghi", TienNghi.class).getResultList();
        }
    }

    /** Thống kê tổng số lượng đã phân bổ cho các phòng theo từng mã tiện nghi (có fallback khi thiếu cột so_luong). */
    public Map<Long, Long> thongKeSoPhongDaGan() {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Map<Long, Long> counts = new HashMap<>();
            for (Object[] row : s.createQuery("select tnp.idTienNghi, sum(tnp.soLuong) from TienNghiPhong tnp group by tnp.idTienNghi", Object[].class).getResultList())
                counts.put(((Number) row[0]).longValue(), ((Number) row[1]).longValue());
            return counts;
        } catch (RuntimeException e) {
            if (!isMissingQuantityColumn(e)) throw e;
            try (Session s = HibernateConfig.getFACTORY().openSession()) {
                Map<Long, Long> counts = new HashMap<>();
                for (Object[] row : s.createQuery("select t.id, count(p.id) from Phong p join p.tienNghis t group by t.id", Object[].class).getResultList())
                    counts.put(((Number) row[0]).longValue(), ((Number) row[1]).longValue());
                return counts;
            }
        }
    }

    /** Tính tổng số đơn vị của một tiện nghi đang được gán cho các phòng. */
    public long soLuongDaGan(Long idTienNghi) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Long total = s.createQuery("select coalesce(sum(tnp.soLuong), 0) from TienNghiPhong tnp where tnp.idTienNghi=:id", Long.class)
                    .setParameter("id", idTienNghi).getSingleResult();
            return total == null ? 0 : total;
        } catch (RuntimeException e) {
            if (!isMissingQuantityColumn(e)) throw e;
            try (Session s = HibernateConfig.getFACTORY().openSession()) {
                Long total = s.createQuery("select count(p.id) from Phong p join p.tienNghis t where t.id=:id", Long.class)
                        .setParameter("id", idTienNghi).getSingleResult();
                return total == null ? 0 : total;
            }
        }
    }

    /** Trả về map {@code idPhong -> soLuong} các phòng đang gắn một tiện nghi cụ thể. */
    public Map<Long, Integer> soLuongTheoPhong(Long idTienNghi) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Map<Long, Integer> result = new HashMap<>();
            for (Object[] row : s.createQuery("select tnp.idPhong, tnp.soLuong from TienNghiPhong tnp where tnp.idTienNghi=:id", Object[].class)
                    .setParameter("id", idTienNghi).getResultList())
                result.put(((Number) row[0]).longValue(), (Integer) row[1]);
            return result;
        } catch (RuntimeException e) {
            if (!isMissingQuantityColumn(e)) throw e;
            try (Session s = HibernateConfig.getFACTORY().openSession()) {
                Map<Long, Integer> result = new HashMap<>();
                for (Long roomId : s.createQuery("select p.id from Phong p join p.tienNghis t where t.id=:id", Long.class)
                        .setParameter("id", idTienNghi).getResultList()) result.put(roomId, 1);
                return result;
            }
        }
    }

    /** Trả về map {@code idTienNghi -> soLuong} các tiện nghi đang có trong một phòng cụ thể. */
    public Map<Long, Integer> soLuongTienNghiCuaPhong(Long idPhong) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Map<Long, Integer> result = new HashMap<>();
            for (Object[] row : s.createQuery("select tnp.idTienNghi, tnp.soLuong from TienNghiPhong tnp where tnp.idPhong=:id", Object[].class)
                    .setParameter("id", idPhong).getResultList())
                result.put((Long) row[0], (Integer) row[1]);
            return result;
        } catch (RuntimeException e) {
            if (!isMissingQuantityColumn(e)) throw e;
            try (Session s = HibernateConfig.getFACTORY().openSession()) {
                Phong room = s.createQuery("select distinct p from Phong p left join fetch p.tienNghis where p.id=:id", Phong.class)
                        .setParameter("id", idPhong).uniqueResult();
                if (room == null) throw new NghiepVuException("Không tìm thấy phòng.");
                Map<Long, Integer> result = new HashMap<>();
                room.getTienNghis().forEach(amenity -> result.put(amenity.getId(), 1));
                return result;
            }
        }
    }

    /** Nhận diện lỗi SQL do thiếu cột {@code so_luong} trên bản CSDL cũ để chuyển sang truy vấn dự phòng. */
    private boolean isMissingQuantityColumn(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            String message = cause.getMessage();
            if (message != null && message.toLowerCase(Locale.ROOT).contains("so_luong")
                    && (message.toLowerCase(Locale.ROOT).contains("column") || message.toLowerCase(Locale.ROOT).contains("columna"))) return true;
        }
        return false;
    }

    /** Lấy tập mã tiện nghi đang gắn cho một phòng. */
    public Set<Long> idTienNghiCuaPhong(Long idPhong) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Phong room = s.createQuery("select distinct p from Phong p left join fetch p.tienNghis where p.id=:id", Phong.class)
                    .setParameter("id", idPhong).uniqueResult();
            if (room == null) throw new NghiepVuException("Không tìm thấy phòng.");
            return room.getTienNghis().stream().map(TienNghi::getId).collect(Collectors.toSet());
        }
    }

    /**
     * Thay thế toàn bộ danh sách tiện nghi và số lượng của một phòng;
     * khóa bi quan phòng và các tiện nghi liên quan (theo thứ tự id tăng dần để tránh deadlock) rồi kiểm tra tồn kho.
     */
    public void capNhatTienNghiChoPhong(Long idPhong, Map<Long, Integer> quantities) {
        if (idPhong == null) throw new NghiepVuException("Vui lòng chọn phòng.");
        Map<Long, Integer> desired = quantities == null ? Map.of() : new HashMap<>(quantities);
        if (desired.values().stream().anyMatch(value -> value == null || value < 1))
            throw new NghiepVuException("Số lượng tiện nghi trong phòng phải từ 1 trở lên.");
        Transaction tx = null;
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            tx = s.beginTransaction();
            Phong room = s.find(Phong.class, idPhong, LockModeType.PESSIMISTIC_WRITE);
            if (room == null) throw new NghiepVuException("Phòng đã chọn không còn tồn tại.");
            List<TienNghi> amenities = desired.isEmpty() ? List.of() : s.createQuery(
                            "from TienNghi t where t.id in :ids order by t.id", TienNghi.class)
                    .setParameter("ids", desired.keySet()).setLockMode(LockModeType.PESSIMISTIC_WRITE).getResultList();
            if (amenities.size() != desired.size()) throw new NghiepVuException("Có tiện nghi không còn tồn tại. Tải lại trang rồi thử lại.");
            for (TienNghi amenity : amenities) {
                long assigned = tongSoLuongDaGan(s, amenity.getId());
                TienNghiPhong existing = link(s, idPhong, amenity.getId());
                long currentQuantity = existing == null ? 0 : existing.getSoLuong();
                long projected = assigned - currentQuantity + desired.get(amenity.getId());
                if (projected > amenity.getSoLuong())
                    throw new NghiepVuException("Không đủ tồn kho cho '" + amenity.getTenTienNghi() + "'. Đang gắn " + assigned + ", yêu cầu tổng " + projected + ", tồn kho " + amenity.getSoLuong() + ".");
            }
            List<TienNghiPhong> currentLinks = s.createQuery("from TienNghiPhong where idPhong=:id", TienNghiPhong.class)
                    .setParameter("id", idPhong).getResultList();
            for (TienNghiPhong current : currentLinks) if (!desired.containsKey(current.getIdTienNghi())) s.remove(current);
            for (TienNghi amenity : amenities) {
                TienNghiPhong current = link(s, idPhong, amenity.getId());
                if (current == null) {
                    current = new TienNghiPhong(idPhong, amenity.getId(), desired.get(amenity.getId()));
                    s.persist(current);
                } else current.setSoLuong(desired.get(amenity.getId()));
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            if (e instanceof NghiepVuException) throw (NghiepVuException) e;
            throw new RuntimeException("Không thể cập nhật tiện nghi cho phòng.", e);
        }
    }

    /**
     * Thay thế danh sách phòng và số lượng phân bổ cho một tiện nghi cụ thể;
     * khóa bi quan tiện nghi để kiểm tra tổng phân bổ không vượt quá số lượng kho.
     */
    public void capNhatPhongChoTienNghi(Long idTienNghi, Map<Long, Integer> roomQuantities) {
        if (idTienNghi == null) throw new NghiepVuException("Thiếu mã tiện nghi.");
        Map<Long, Integer> desired = roomQuantities == null ? Map.of() : new HashMap<>(roomQuantities);
        if (desired.values().stream().anyMatch(value -> value == null || value < 1))
            throw new NghiepVuException("Số lượng tiện nghi theo phòng phải từ 1 trở lên.");
        Transaction tx = null;
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            tx = s.beginTransaction();
            TienNghi amenity = s.find(TienNghi.class, idTienNghi, LockModeType.PESSIMISTIC_WRITE);
            if (amenity == null) throw new NghiepVuException("Không tìm thấy tiện nghi.");
            long requestedTotal = desired.values().stream().mapToLong(Integer::longValue).sum();
            if (requestedTotal > amenity.getSoLuong())
                throw new NghiepVuException("Tổng số lượng theo phòng (" + requestedTotal + ") vượt tồn kho (" + amenity.getSoLuong() + ").");

            if (!desired.isEmpty()) {
                List<Long> foundRoomIds = s.createQuery("select p.id from Phong p where p.id in :ids", Long.class)
                        .setParameter("ids", desired.keySet()).getResultList();
                if (foundRoomIds.size() != desired.size()) throw new NghiepVuException("Có phòng không còn tồn tại. Tải lại sơ đồ rồi thử lại.");
            }
            List<TienNghiPhong> currentLinks = s.createQuery("from TienNghiPhong where idTienNghi=:id", TienNghiPhong.class)
                    .setParameter("id", idTienNghi).getResultList();
            Map<Long, TienNghiPhong> existingByRoom = new HashMap<>();
            for (TienNghiPhong link : currentLinks) existingByRoom.put(link.getIdPhong(), link);
            for (TienNghiPhong current : currentLinks) if (!desired.containsKey(current.getIdPhong())) s.remove(current);
            for (Map.Entry<Long, Integer> entry : desired.entrySet()) {
                TienNghiPhong current = existingByRoom.get(entry.getKey());
                if (current == null) s.persist(new TienNghiPhong(entry.getKey(), idTienNghi, entry.getValue()));
                else current.setSoLuong(entry.getValue());
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            if (e instanceof NghiepVuException) throw (NghiepVuException) e;
            throw new RuntimeException("Lỗi lưu số lượng tiện nghi theo phòng.", e);
        }
    }

    /** Tìm bản ghi liên kết giữa một phòng và một tiện nghi trong session hiện tại. */
    private TienNghiPhong link(Session s, Long idPhong, Long idTienNghi) {
        return s.createQuery("from TienNghiPhong where idPhong=:room and idTienNghi=:amenity", TienNghiPhong.class)
                .setParameter("room", idPhong).setParameter("amenity", idTienNghi).uniqueResult();
    }

    /** Tính tổng số lượng đã gán của một tiện nghi trên tất cả các phòng trong session hiện tại. */
    private long tongSoLuongDaGan(Session s, Long idTienNghi) {
        Long total = s.createQuery("select coalesce(sum(tnp.soLuong), 0) from TienNghiPhong tnp where tnp.idTienNghi=:id", Long.class)
                .setParameter("id", idTienNghi).getSingleResult();
        return total == null ? 0 : total;
    }

    /** Phiên bản tương thích ngược cho biểu mẫu cũ không gửi kèm số lượng (mặc định mỗi tiện nghi gán 1 đơn vị). */
    public void capNhatTienNghiChoPhong(Long idPhong, Collection<Long> idTienNghi) {
        Map<Long, Integer> quantities = new HashMap<>();
        if (idTienNghi != null) idTienNghi.stream().filter(Objects::nonNull).forEach(id -> quantities.put(id, 1));
        capNhatTienNghiChoPhong(idPhong, quantities);
    }

    /** Phiên bản tương thích ngược gán tiện nghi cho danh sách phòng (mỗi phòng nhận 1 đơn vị). */
    public void capNhatPhongChoTienNghi(Long idTienNghi, Collection<Long> idPhong) {
        Map<Long, Integer> quantities = new HashMap<>();
        if (idPhong != null) idPhong.stream().filter(Objects::nonNull).forEach(roomId -> quantities.put(roomId, 1));
        capNhatPhongChoTienNghi(idTienNghi, quantities);
    }

    /** Chuẩn hóa tên tiện nghi và kiểm tra điều kiện đầu vào hợp lệ. */
    private String kiemTraDauVao(String ten, Integer soLuong) {
        if (ten == null || ten.isBlank()) throw new NghiepVuException("Tên tiện nghi không được để trống.");
        String sach = ten.trim().replaceAll("\\s+", " ");
        if (sach.length() > 100) throw new NghiepVuException("Tên tiện nghi tối đa 100 ký tự.");
        if (soLuong == null || soLuong < 0) throw new NghiepVuException("Số lượng phải là số nguyên >= 0.");
        return sach;
    }

    /** Truy vấn danh sách tiện nghi trong session hiện tại, có lọc tùy chọn theo từ khóa. */
    public List<TienNghi> timTatCa(Session s, String tuKhoa) {
        boolean coLoc = tuKhoa != null && !tuKhoa.isBlank();
        String hql = "from TienNghi t" + (coLoc ? " where lower(t.tenTienNghi) like :kw" : "")
                + " order by t.id desc";
        var q = s.createQuery(hql, TienNghi.class);
        if (coLoc) q.setParameter("kw", "%" + tuKhoa.trim().toLowerCase() + "%");
        return q.getResultList();
    }

    /** Tìm tiện nghi theo mã trong session hiện tại. */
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
        return s.createQuery("select coalesce(sum(tnp.soLuong), 0) from TienNghiPhong tnp where tnp.idTienNghi = :id", Long.class)
                .setParameter("id", idTienNghi)
                .getSingleResult();
    }

    /** Lưu mới thực thể tiện nghi trong session hiện tại. */
    public void them(Session s, TienNghi t) { s.persist(t); }

    /** Xóa thực thể tiện nghi trong session hiện tại. */
    public void xoa(Session s, TienNghi t) { s.remove(t); }

}
