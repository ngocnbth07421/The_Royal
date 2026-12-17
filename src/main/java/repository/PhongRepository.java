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

/**
 * Repository quản lý phòng ({@link Phong}): tìm kiếm phòng công khai có lọc/phân trang,
 * suy diễn và đồng bộ trạng thái vận hành từ đơn đặt phòng/tạm giữ/dọn phòng, và các thao tác CRUD.
 */
public class PhongRepository {
    /** Kết quả phân trang danh sách phòng hiển thị trên trang công khai. */
    public record PublicRoomPage(List<Phong> rooms, long total, int page, int totalPages) {}

    /**
     * Tìm kiếm và phân trang danh sách phòng công khai theo nhiều tiêu chí
     * (từ khóa, tòa nhà, tầng, hạng phòng, loại giường, loại phòng, số khách và thứ tự sắp xếp).
     */
    public PublicRoomPage searchPublicRooms(String keyword, Long buildingId, Long floorId, Long gradeId,
                                           Long bedId, Long roomTypeId, Integer guests, String sort,
                                           int requestedPage, int pageSize) {
        try (Session session = getSession()) {
            String joins = " FROM Phong p LEFT JOIN p.tang t LEFT JOIN t.toaNha tn "
                    + "LEFT JOIN p.loaiPhong lp LEFT JOIN lp.hangPhong hp LEFT JOIN lp.loaiGiuong lg ";
            StringBuilder filters = new StringBuilder(" WHERE 1 = 1 ");
            Map<String, Object> parameters = new HashMap<>();
            if (keyword != null && !keyword.isBlank()) {
                filters.append(" AND (LOWER(p.maPhong) LIKE :keyword OR LOWER(lp.ten) LIKE :keyword ")
                        .append("OR LOWER(hp.maHangPhong) LIKE :keyword OR LOWER(tn.ten) LIKE :keyword) ");
                parameters.put("keyword", "%" + keyword.toLowerCase(java.util.Locale.ROOT) + "%");
            }
            if (buildingId != null) { filters.append(" AND tn.idToaNha = :building "); parameters.put("building", buildingId); }
            if (floorId != null) { filters.append(" AND t.idTang = :floor "); parameters.put("floor", floorId); }
            if (gradeId != null) { filters.append(" AND hp.id = :grade "); parameters.put("grade", gradeId); }
            if (bedId != null) { filters.append(" AND lg.id = :bed "); parameters.put("bed", bedId); }
            if (roomTypeId != null) { filters.append(" AND lp.id = :roomType "); parameters.put("roomType", roomTypeId); }
            if (guests != null) {
                // Chuẩn hóa sức chứa theo mã loại giường chuẩn và giới hạn trong khoảng 1..4 khách
                filters.append("""
                     AND (CASE
                       WHEN upper(trim(lg.maLoaiGiuong)) = 'SINGLE' THEN 1
                       WHEN upper(trim(lg.maLoaiGiuong)) IN ('TWIN','DOUBLE') THEN 2
                       WHEN upper(trim(lg.maLoaiGiuong)) IN ('TRIPLE','TRIPLE_MIX') THEN 3
                       WHEN upper(trim(lg.maLoaiGiuong)) IN ('QUAD_DOUBLE','QUAD_MIX','FAMILY') THEN 4
                       WHEN lg.sucChua < 1 THEN 1 WHEN lg.sucChua > 4 THEN 4
                       ELSE coalesce(lg.sucChua, 1) END) >= :guests
                    """);
                parameters.put("guests", guests);
            }
            var count = session.createQuery("SELECT COUNT(p.id)" + joins + filters, Long.class);
            parameters.forEach(count::setParameter);
            long total = count.getSingleResult();
            int totalPages = (int) Math.max(1, (total + pageSize - 1) / pageSize);
            int page = Math.max(1, Math.min(requestedPage, totalPages));
            String fetch = "SELECT p FROM Phong p LEFT JOIN FETCH p.tang t LEFT JOIN FETCH t.toaNha tn "
                    + "LEFT JOIN FETCH p.loaiPhong lp LEFT JOIN FETCH lp.hangPhong hp LEFT JOIN FETCH lp.loaiGiuong lg ";
            String order = switch (sort == null ? "" : sort) {
                case "price-asc" -> " ORDER BY CASE WHEN lp.giaMoiDem IS NULL THEN 1 ELSE 0 END, lp.giaMoiDem ASC, p.id";
                case "price-desc" -> " ORDER BY CASE WHEN lp.giaMoiDem IS NULL THEN 1 ELSE 0 END, lp.giaMoiDem DESC, p.id";
                default -> " ORDER BY tn.idToaNha, t.soTang, p.maPhong, p.id";
            };
            var query = session.createQuery(fetch + filters + order, Phong.class);
            parameters.forEach(query::setParameter);
            return new PublicRoomPage(query.setFirstResult((page - 1) * pageSize).setMaxResults(pageSize).getResultList(),
                    total, page, totalPages);
        }
    }

    private Session getSession() {
        return HibernateConfig.getFACTORY().openSession();
    }

    /** Chuyển các phòng chưa gán loại phòng về trạng thái Bảo trì vì không đủ điều kiện mở bán. */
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

    /** Đồng bộ và lưu trạng thái vận hành suy ra từ đơn đặt phòng xuống bảng phòng để mọi màn hình đọc thống nhất. */
    public void dongBoTrangThaiPhong() {
        capNhatTrangThaiPhongChuaPhanLoai();
        Map<Long, String> bookingStatuses = getBookingRoomStatuses();
        try (Session session = getSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                List<Phong> rooms = session.createQuery("SELECT p FROM Phong p LEFT JOIN FETCH p.loaiPhong", Phong.class)
                        .getResultList();
                apDungTrangThaiDon(rooms, bookingStatuses);
                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) transaction.rollback();
                throw e;
            }
        }
    }

    /** Lấy toàn bộ danh sách phòng kèm tầng, tòa nhà, loại phòng và tiện nghi. */
    public List<Phong> getAll() {
        try (Session session = getSession()) {
            return session.createQuery(
                    "SELECT DISTINCT p FROM Phong p LEFT JOIN FETCH p.tang t LEFT JOIN FETCH t.toaNha LEFT JOIN FETCH p.loaiPhong LEFT JOIN FETCH p.tienNghis ORDER BY p.id ASC",
                    Phong.class).list();
        }
    }

    /** Lấy danh sách phòng theo trang (page bắt đầu từ 1). */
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

    /** Lấy toàn bộ danh sách phòng kèm hạng phòng và loại giường cho bảng quản lý phân trang phía client. */
    public List<Phong> getAllForList() {
        try (Session session = getSession()) {
            return session.createQuery("""
                            SELECT p FROM Phong p
                              LEFT JOIN FETCH p.tang t
                              LEFT JOIN FETCH t.toaNha
                              LEFT JOIN FETCH p.loaiPhong lp
                              LEFT JOIN FETCH lp.hangPhong
                              LEFT JOIN FETCH lp.loaiGiuong
                            ORDER BY p.id DESC
                            """, Phong.class)
                    .getResultList();
        }
    }

    /** Lấy chi tiết một phòng kèm tầng, tòa nhà, loại phòng, loại giường và hạng phòng. */
    public Phong getDetailed(Long id) {
        try (Session session = getSession()) {
            List<Phong> rows = session.createQuery("""
                    SELECT p FROM Phong p
                      LEFT JOIN FETCH p.tang t LEFT JOIN FETCH t.toaNha
                      LEFT JOIN FETCH p.loaiPhong lp LEFT JOIN FETCH lp.loaiGiuong LEFT JOIN FETCH lp.hangPhong
                    WHERE p.id = :id
                    """, Phong.class).setParameter("id", id).getResultList();
            return rows.isEmpty() ? null : rows.get(0);
        }
    }

    /** Lấy danh sách các lượt đặt phòng còn hiệu lực/lịch sử gắn với một phòng (loại trừ đơn đã hủy hoặc không thành công). */
    public List<DatPhongChiTiet> getBookingPeriods(Long idPhong) {
        try (Session session = getSession()) {
            return session.createQuery("""
                    SELECT DISTINCT ct FROM DatPhongChiTiet ct
                      JOIN FETCH ct.datPhong dp
                      LEFT JOIN FETCH dp.khachHang
                      JOIN FETCH ct.lichSuPhong ls
                      JOIN FETCH ls.phong
                    WHERE ls.phong.id = :id AND ls.ketThucLuc IS NULL AND ct.trangThai NOT IN :excluded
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
                    SELECT ls.phong.id, ct.trangThai, dp.thoiGianNhanPhong, dp.thoiGianTraPhong
                    FROM LichSuDoiPhong ls JOIN ls.datPhongChiTiet ct JOIN ct.datPhong dp
                    WHERE ls.ketThucLuc IS NULL AND ct.trangThai IN :active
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
            Map<Long, String> result = new HashMap<>();
            for (Object[] row : rows) {
                Long roomId = (Long) row[0];
                String bookingStatus = (String) row[1];
                String operational;
                if (DatPhongChiTiet.KHACH_DANG_O.equals(bookingStatus) || "KHACH_DANG_O".equals(bookingStatus)) {
                    // Chi tiết chỉ chuyển sang KHACH_DANG_O sau khi check-in thực tế (có thể sớm hơn giờ dự kiến)
                    operational = Phong.DANG_O;
                } else {
                    operational = Phong.GIU_CHO;
                }
                // Trạng thái đang ở luôn ưu tiên cao hơn trạng thái giữ chỗ trên cùng một phòng
                if (!Phong.DANG_O.equals(result.get(roomId)) || Phong.DANG_O.equals(operational))
                    result.put(roomId, operational);
            }
            // Kiểm tra thêm bảng giữ chỗ tạm thời (giu_cho_phong) nếu đã được tạo trong CSDL
            String holdSql = "SELECT DISTINCT id_phong FROM dbo.giu_cho_phong WHERE thoi_gian_het_han>:now";
            if (byDateRange) holdSql += " AND thoi_gian_nhan<:checkout AND thoi_gian_tra>:checkin";
            try {
                if (((Number) session.createNativeQuery("SELECT CASE WHEN OBJECT_ID(N'dbo.giu_cho_phong', N'U') IS NULL THEN 0 ELSE 1 END")
                        .getSingleResult()).intValue() == 1) {
                    var holds = session.createNativeQuery(holdSql).setParameter("now", LocalDateTime.now());
                    if (byDateRange) holds.setParameter("checkin", checkIn.atStartOfDay()).setParameter("checkout", checkOut.atStartOfDay());
                    for (Object row : (List<?>) holds.list())
                        if (row instanceof Number id) result.putIfAbsent(id.longValue(), Phong.TAM_GIU);
                }
            } catch (RuntimeException ignored) {
                // Giữ sơ đồ phòng hoạt động bình thường nếu môi trường chưa chạy migration bảng giu_cho_phong
            }
            // Khi xem hiện tại (không lọc khoảng ngày), đánh dấu Cần dọn nếu phòng còn nhiệm vụ dọn phòng đang mở
            if (!byDateRange) {
                List<Long> openCleaningRoomIds = session.createQuery("""
                                SELECT DISTINCT ls.phong.id
                                FROM NhiemVuDonPhong nv
                                JOIN nv.datPhongChiTiet c
                                JOIN c.lichSuPhong ls
                                WHERE ls.idLichSuDoiPhong = (SELECT MAX(ls2.idLichSuDoiPhong) FROM LichSuDoiPhong ls2 WHERE ls2.datPhongChiTiet = c)
                                  AND nv.trangThai IN :openTaskStatuses
                                """, Long.class)
                        .setParameter("openTaskStatuses", List.of("CHO_XU_LY", "DANG_LAM", "DANG_THUC_HIEN", "Chờ xử lý", "Đang làm"))
                        .getResultList();
                for (Long roomId : openCleaningRoomIds) {
                    if (roomId != null) result.putIfAbsent(roomId, Phong.CAN_DON);
                }
            }
            // Khung thời gian dọn phòng 2 giờ sau lần check-out gần nhất: trong 2 giờ là Cần dọn, sau 2 giờ là Sẵn sàng
            {
                LocalDateTime referenceCheckIn = byDateRange ? checkIn.atTime(14, 0) : LocalDateTime.now();
                LocalDateTime housekeepingCutoff = referenceCheckIn.minusHours(2);
                List<Object[]> latestCheckouts = session.createQuery("""
                                SELECT ls.phong.id, MAX(c.thoiGianCheckOut)
                                FROM LichSuDoiPhong ls JOIN ls.datPhongChiTiet c
                                WHERE ls.idLichSuDoiPhong = (SELECT MAX(ls2.idLichSuDoiPhong) FROM LichSuDoiPhong ls2 WHERE ls2.datPhongChiTiet = c)
                                  AND c.trangThai IN :checkedOut AND c.thoiGianCheckOut IS NOT NULL
                                GROUP BY ls.phong.id
                                """, Object[].class)
                        .setParameter("checkedOut", List.of(DatPhongChiTiet.DA_TRA_PHONG, "DA_TRA_PHONG"))
                        .getResultList();
                for (Object[] row : latestCheckouts) {
                    if (row[0] instanceof Number roomId && row[1] instanceof LocalDateTime checkout
                            && !checkout.isAfter(referenceCheckIn)) {
                        result.putIfAbsent(roomId.longValue(), checkout.isAfter(housekeepingCutoff)
                                ? Phong.CAN_DON : Phong.SAN_SANG);
                    }
                }
            }
            return result;
        }
    }

    /** Áp dụng trạng thái vận hành suy ra từ đơn đặt lên danh sách phòng cho sơ đồ phòng và màn hình quản lý. */
    public void apDungTrangThaiDon(List<Phong> rooms, Map<Long, String> bookingStatuses) {
        if (rooms == null || bookingStatuses == null) return;
        for (Phong room : rooms) {
            if (room == null) continue;
            if (room.getLoaiPhong() == null) {
                room.setTrangThai(Phong.BAO_TRI);
                continue;
            }
            String bookingStatus = bookingStatuses.get(room.getId());
            String storedStatus = room.getTrangThai();
            // Khách đang lưu trú luôn có độ ưu tiên cao nhất để sơ đồ phòng đồng bộ với đơn đặt
            if (Phong.DANG_O.equals(bookingStatus)) {
                room.setTrangThai(Phong.DANG_O);
                continue;
            }
            // Giữ nguyên trạng thái Bảo trì và khung Cần dọn 2 giờ sau check-out;
            // hết khung dọn phòng thì trả về Sẵn sàng trừ khi có đơn mới ghi đè
            if (Phong.BAO_TRI.equalsIgnoreCase(storedStatus)) {
                continue;
            }
            if ((Phong.CAN_DON.equalsIgnoreCase(storedStatus) || "Chờ dọn phòng".equalsIgnoreCase(storedStatus))
                    && !Phong.SAN_SANG.equals(bookingStatus)) {
                continue;
            }
            if (bookingStatus != null) {
                room.setTrangThai(bookingStatus);
            } else if (bookingStatus == null
                    && ("GIU_CHO".equalsIgnoreCase(storedStatus) || "Giữ chỗ".equalsIgnoreCase(storedStatus)
                    || "TAM_GIU".equalsIgnoreCase(storedStatus) || "Tạm giữ".equalsIgnoreCase(storedStatus)
                    || Phong.DANG_O.equalsIgnoreCase(storedStatus) || "Đang ở".equalsIgnoreCase(storedStatus))) {
                room.setTrangThai(Phong.SAN_SANG);
            }
        }
    }

    /** Đếm tổng số phòng hiện có. */
    public long count() {
        try (Session session = getSession()) {
            return session.createQuery("SELECT COUNT(p.id) FROM Phong p", Long.class).uniqueResult();
        }
    }

    /** Lấy một phòng theo mã định danh kèm tầng và loại phòng. */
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

    /** Tìm phòng theo mã phòng (ví dụ: P101). */
    public Phong findByMaPhong(String maPhong) {
        try (Session session = getSession()) {
            return session.createQuery("FROM Phong WHERE maPhong = :maPhong", Phong.class)
                    .setParameter("maPhong", maPhong)
                    .uniqueResult();
        }
    }

    /** Thêm mới một phòng và gắn tham chiếu tới tầng, loại phòng đã chọn. */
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

    /** Rollback transaction an toàn và gắn lỗi rollback vào ngoại lệ gốc (suppressed) nếu có. */
    private void rollbackSafely(Transaction tx, RuntimeException original) {
        if (tx == null || !tx.isActive()) return;
        try { tx.rollback(); } catch (RuntimeException rollbackError) { original.addSuppressed(rollbackError); }
    }

    /** Cập nhật thông tin phòng (mã phòng, tầng, loại phòng, hình ảnh, trạng thái, ghi chú). */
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

    /** Xóa phòng theo mã định danh trong một transaction. */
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
