package repository;

import controller.NghiepVuException;
import entity.HangPhong;
import entity.LoaiGiuong;
import entity.LoaiPhong;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateConfig;

import java.math.BigDecimal;
import java.util.List;

/**
 * Repository quản lý loại phòng ({@link LoaiPhong}), hạng phòng và danh mục loại giường chuẩn.
 */
public class LoaiPhongRepository {
    /** Lấy toàn bộ danh sách hạng phòng, sắp xếp theo ID. */
    public List<HangPhong> getHangPhong() {
        try (Session session = getSession()) {
            return session.createQuery("from HangPhong order by id", HangPhong.class).getResultList();
        }
    }

    private Session getSession() {
        return HibernateConfig.getFACTORY().openSession();
    }

    /** Lấy toàn bộ danh sách loại phòng kèm hạng phòng và loại giường. */
    public List<LoaiPhong> findAll() {
        return search(null);
    }

    /** Tìm kiếm loại phòng theo từ khóa. */
    public List<LoaiPhong> search(String tuKhoa) {
        return search(tuKhoa, null, null);
    }

    /** Tìm kiếm loại phòng theo từ khóa (tên loại phòng, mô tả hạng phòng, tên giường), hạng phòng và loại giường. */
    public List<LoaiPhong> search(String tuKhoa, Long idHangPhong, Long idLoaiGiuong) {
        try (Session session = getSession()) {
            StringBuilder hql = new StringBuilder(
                    "SELECT lp FROM LoaiPhong lp JOIN FETCH lp.hangPhong hp JOIN FETCH lp.loaiGiuong lg WHERE 1 = 1");
            if (tuKhoa != null && !tuKhoa.isBlank()) {
                hql.append(" AND (LOWER(lp.ten) LIKE :kw OR LOWER(hp.moTa) LIKE :kw OR LOWER(lg.ten) LIKE :kw)");
            }
            if (idHangPhong != null) hql.append(" AND hp.id = :idHangPhong");
            if (idLoaiGiuong != null) hql.append(" AND lg.id = :idLoaiGiuong");
            hql.append(" ORDER BY lp.id DESC");
            var q = session.createQuery(hql.toString(), LoaiPhong.class);
            if (tuKhoa != null && !tuKhoa.isBlank()) {
                q.setParameter("kw", "%" + tuKhoa.trim().toLowerCase() + "%");
            }
            if (idHangPhong != null) q.setParameter("idHangPhong", idHangPhong);
            if (idLoaiGiuong != null) q.setParameter("idLoaiGiuong", idLoaiGiuong);
            return q.list();
        }
    }

    public List<LoaiPhong> getAll() {
        return findAll();
    }

    /** Tìm chi tiết một loại phòng theo ID (fetch sẵn hạng phòng và loại giường). */
    public LoaiPhong findById(Long id) {
        try (Session session = getSession()) {
            List<LoaiPhong> rs = session.createQuery(
                            "SELECT lp FROM LoaiPhong lp JOIN FETCH lp.hangPhong JOIN FETCH lp.loaiGiuong WHERE lp.id = :id",
                            LoaiPhong.class)
                    .setParameter("id", id)
                    .list();
            return rs.isEmpty() ? null : rs.get(0);
        }
    }

    public LoaiPhong getOne(Long id) {
        return findById(id);
    }

    public void add(LoaiPhong lp) { saveOrUpdate(lp); }
    public void update(LoaiPhong lp) { saveOrUpdate(lp); }

    /** Lấy toàn bộ hạng phòng để hiển thị bộ lọc/form cấu hình. */
    public List<HangPhong> findAllHangPhong() {
        try (Session session = getSession()) {
            return session.createQuery("FROM HangPhong ORDER BY id", HangPhong.class).list();
        }
    }

    /**
     * Đồng bộ danh mục 7 loại giường chuẩn vào bảng {@code loai_giuong} (quy đổi mã cũ {@code FAMILY} sang {@code QUAD_MIX})
     * và trả về danh sách các loại giường hợp lệ.
     */
    public List<LoaiGiuong> findAllLoaiGiuong() {
        try (Session session = getSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                session.createNativeQuery("""
                        UPDATE dbo.loai_giuong
                        SET ma_loai_giuong = 'QUAD_MIX', ten = N'1 Giường Đôi & 2 Giường Đơn', suc_chua = 4
                        WHERE ma_loai_giuong = 'FAMILY'
                          AND NOT EXISTS (
                              SELECT 1 FROM dbo.loai_giuong WHERE ma_loai_giuong = 'QUAD_MIX'
                          )
                        """).executeUpdate();
                session.createNativeQuery("""
                        MERGE dbo.loai_giuong AS target
                        USING (VALUES
                            ('SINGLE',      N'1 Giường Đơn',                   1),
                            ('TWIN',        N'2 Giường Đơn',                   2),
                            ('DOUBLE',      N'1 Giường Đôi',                   2),
                            ('TRIPLE',      N'3 Giường Đơn',                   3),
                            ('TRIPLE_MIX',  N'1 Giường Đôi & 1 Giường Đơn',   3),
                            ('QUAD_DOUBLE', N'2 Giường Đôi',                   4),
                            ('QUAD_MIX',    N'1 Giường Đôi & 2 Giường Đơn',   4)
                        ) AS source(ma_loai_giuong, ten, suc_chua)
                        ON target.ma_loai_giuong = source.ma_loai_giuong
                        WHEN MATCHED THEN UPDATE SET target.ten = source.ten, target.suc_chua = source.suc_chua
                        WHEN NOT MATCHED THEN INSERT (ma_loai_giuong, ten, suc_chua)
                            VALUES (source.ma_loai_giuong, source.ten, source.suc_chua);
                        """).executeUpdate();
                transaction.commit();
            } catch (RuntimeException e) {
                try {
                    if (transaction.isActive()) transaction.rollback();
                } catch (RuntimeException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
            return session.createQuery("FROM LoaiGiuong WHERE maLoaiGiuong IN ('SINGLE', 'TWIN', 'DOUBLE', 'TRIPLE', 'TRIPLE_MIX', 'QUAD_DOUBLE', 'QUAD_MIX') ORDER BY id", LoaiGiuong.class).list();
        }
    }

    /** Tìm loại phòng theo cặp (hạng phòng, loại giường) để chống trùng tổ hợp. */
    public LoaiPhong findByHangVaGiuong(Long idHangPhong, Long idLoaiGiuong) {
        try (Session session = getSession()) {
            return session.createQuery(
                            "FROM LoaiPhong WHERE hangPhong.id = :hp AND loaiGiuong.id = :lg", LoaiPhong.class)
                    .setParameter("hp", idHangPhong)
                    .setParameter("lg", idLoaiGiuong)
                    .uniqueResult();
        }
    }

    /** Thêm mới hoặc cập nhật thực thể {@link LoaiPhong} trong một giao dịch. */
    public void saveOrUpdate(LoaiPhong lp) {
        Transaction transaction = null;
        try (Session session = getSession()) {
            transaction = session.beginTransaction();
            if (lp.getId() == null) {
                session.persist(lp);
            } else {
                session.merge(lp);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw new RuntimeException("Lỗi lưu loại phòng", e);
        }
    }

    /**
     * Xóa một loại phòng và chuyển các phòng đang gắn loại này về trạng thái chưa phân loại ('Bảo trì')
     * để không vi phạm ràng buộc khóa ngoại và tránh cho đặt nhầm.
     *
     * @return số phòng đã chuyển sang chưa phân loại
     */
    public int delete(Long id) {
        try (Session session = getSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                int soPhongChuyenChuaPhanLoai = session.createNativeQuery(
                                "UPDATE dbo.phong SET id_loai_phong = NULL, trang_thai = N'Bảo trì' WHERE id_loai_phong = :id")
                        .setParameter("id", id).executeUpdate();
                LoaiPhong lp = session.find(LoaiPhong.class, id);
                if (lp != null) session.remove(lp);
                transaction.commit();
                return soPhongChuyenChuaPhanLoai;
            } catch (NghiepVuException e) {
                rollbackSafely(transaction, e);
                throw e;
            } catch (RuntimeException e) {
                rollbackSafely(transaction, e);
                throw new NghiepVuException("Không thể xóa loại phòng. Hãy kiểm tra dữ liệu phòng đang tham chiếu.", e);
            }
        }
    }

    private void rollbackSafely(Transaction transaction, RuntimeException originalError) {
        try {
            if (transaction != null && transaction.isActive()) transaction.rollback();
        } catch (RuntimeException rollbackError) {
            originalError.addSuppressed(rollbackError);
        }
    }

    public List<LoaiPhong> layDanhSach() { return findAll(); }
    public List<LoaiPhong> layDanhSach(String tuKhoa) { return search(tuKhoa); }
    public List<LoaiPhong> layDanhSach(String tuKhoa, Long idHangPhong, Long idLoaiGiuong) {
        return search(tuKhoa, idHangPhong, idLoaiGiuong);
    }
    public LoaiPhong timTheoId(Long id) { return findById(id); }
    public List<HangPhong> layDanhSachHangPhong() { return findAllHangPhong(); }
    public List<LoaiGiuong> layDanhSachLoaiGiuong() { return findAllLoaiGiuong(); }

    /**
     * Validate và lưu loại phòng mới hoặc cập nhật loại phòng hiện có.
     * Tự động ghép tên theo "Hạng phòng - Loại giường" nếu người dùng để trống, kiểm tra giá > 0 chia hết cho 1.000 đ
     * và đảm bảo mỗi tổ hợp (hạng phòng, loại giường) là duy nhất.
     */
    public void luuLoaiPhong(Long id, String ten, BigDecimal giaMoiDem, String moTa, Long idHangPhong, Long idLoaiGiuong) {
        if (idHangPhong == null || idLoaiGiuong == null) {
            throw new NghiepVuException("Vui lòng chọn hạng phòng và loại giường.");
        }
        String tenDaNhap = ten == null ? "" : ten.trim();
        if (tenDaNhap.isEmpty() || tenDaNhap.matches("-+")) {
            tenDaNhap = taoTenLoaiPhong(idHangPhong, idLoaiGiuong);
        }
        if (tenDaNhap == null || tenDaNhap.isBlank()) {
            throw new NghiepVuException("Không tạo được tên loại phòng. Vui lòng chọn hạng phòng và loại giường hợp lệ.");
        }
        if (giaMoiDem == null || giaMoiDem.compareTo(BigDecimal.ZERO) <= 0) {
            throw new NghiepVuException("Giá mỗi đêm bắt buộc phải lớn hơn 0.");
        }
        if (giaMoiDem.remainder(new BigDecimal("1000")).compareTo(BigDecimal.ZERO) != 0) {
            throw new NghiepVuException("Giá mỗi đêm phải chia hết cho 1.000 đ.");
        }

        LoaiPhong trung = findByHangVaGiuong(idHangPhong, idLoaiGiuong);
        if (trung != null && (id == null || !trung.getId().equals(id))) {
            throw new NghiepVuException("Tổ hợp Hạng phòng và Loại giường này đã tồn tại ở loại phòng: " + trung.getTen());
        }

        LoaiPhong lp = (id != null) ? findById(id) : new LoaiPhong();
        if (lp == null) lp = new LoaiPhong();

        HangPhong hp = new HangPhong();
        hp.setId(idHangPhong);
        LoaiGiuong lg = new LoaiGiuong();
        lg.setId(idLoaiGiuong);

        lp.setTen(tenDaNhap);
        lp.setGiaMoiDem(giaMoiDem);
        lp.setMoTa(moTa != null ? moTa.trim() : null);
        lp.setHangPhong(hp);
        lp.setLoaiGiuong(lg);

        saveOrUpdate(lp);
    }

    /** Tự động ghép tên loại phòng theo định dạng "{Tên hạng phòng} - {Tên loại giường}". */
    private String taoTenLoaiPhong(Long idHangPhong, Long idLoaiGiuong) {
        try (Session session = getSession()) {
            List<Object[]> ketQua = session.createQuery(
                            "SELECT hp.moTa, hp.maHangPhong, lg.ten FROM HangPhong hp, LoaiGiuong lg " +
                                    "WHERE hp.id = :idHangPhong AND lg.id = :idLoaiGiuong", Object[].class)
                    .setParameter("idHangPhong", idHangPhong)
                    .setParameter("idLoaiGiuong", idLoaiGiuong)
                    .setMaxResults(1)
                    .list();
            if (ketQua.isEmpty()) return null;
            Object[] row = ketQua.get(0);
            String tenHang = row[0] == null ? null : row[0].toString().trim();
            if (tenHang == null || tenHang.isEmpty()) tenHang = row[1] == null ? null : row[1].toString().trim();
            String tenGiuong = row[2] == null ? null : row[2].toString().trim();
            return tenHang == null || tenHang.isEmpty() || tenGiuong == null || tenGiuong.isEmpty()
                    ? null : tenHang + " - " + tenGiuong;
        }
    }

    public int xoaLoaiPhong(Long id) {
        return delete(id);
    }
}
