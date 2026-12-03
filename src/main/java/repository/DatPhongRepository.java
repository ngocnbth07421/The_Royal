package repository;

import entity.*;
import jakarta.persistence.LockModeType;
import org.hibernate.Session;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class DatPhongRepository {

    /** Trạng thái dat_phong_chi_tiet đang "chiếm" phòng (khớp với trigger trg_dat_phong_chi_tiet_overlap). */
    private static final List<String> TRANG_THAI_CHIEM_PHONG =
            List.of(DatPhongChiTiet.HIEU_LUC, DatPhongChiTiet.DANG_LUU_TRU);

    // ------------------------------------------------------------------ TRA CỨU PHÒNG

    /**
     * Phòng còn trống trong khoảng [nhan, tra): không bảo trì, đủ sức chứa, và KHÔNG có chi tiết đặt
     * nào đang hiệu lực giao nhau. Điều kiện giao nhau y hệt trigger: d.nhan < tra AND d.tra > nhan.
     */
    public List<Phong> timPhongTrong(Session s, LocalDate nhan, LocalDate tra,
                                     Long idHangPhong, Long idLoaiGiuong, int soNguoiToiThieu) {
        StringBuilder hql = new StringBuilder("""
                select p from Phong p
                  join fetch p.loaiPhong lp
                  join fetch lp.hangPhong hp
                  join fetch lp.loaiGiuong lg
                where p.trangThai not in (:baoTri, :canDon)
                  and (:nhan > :homNay OR p.trangThai = :sanSang)
                  and lg.sucChua >= :soNguoi
                  and not exists (
                      select 1 from DatPhongChiTiet d
                      where d.phong = p
                        and d.trangThai in :chiemPhong
                        and d.ngayNhan < :tra
                        and d.ngayTra > :nhan)
                """);
        if (idHangPhong != null)  hql.append(" and hp.id = :idHang");
        if (idLoaiGiuong != null) hql.append(" and lg.id = :idGiuong");
        hql.append(" order by lp.giaMoiDem, p.maPhong");

        var q = s.createQuery(hql.toString(), Phong.class)
                .setParameter("baoTri", Phong.BAO_TRI)
                .setParameter("canDon", Phong.CAN_DON)
                .setParameter("sanSang", Phong.SAN_SANG)
                .setParameter("homNay", LocalDate.now())
                .setParameter("soNguoi", soNguoiToiThieu)
                .setParameter("chiemPhong", TRANG_THAI_CHIEM_PHONG)
                .setParameter("nhan", nhan)
                .setParameter("tra", tra);
        if (idHangPhong != null)  q.setParameter("idHang", idHangPhong);
        if (idLoaiGiuong != null) q.setParameter("idGiuong", idLoaiGiuong);
        return q.getResultList();
    }

    public List<Phong> timPhongTheoDanhSachId(Session s, List<Long> ids) {
        if (ids.isEmpty()) return List.of();
        return s.createQuery("""
                        select p from Phong p
                          join fetch p.loaiPhong lp
                          join fetch lp.hangPhong
                          join fetch lp.loaiGiuong
                        where p.id in :ids order by p.maPhong
                        """, Phong.class)
                .setParameter("ids", ids)
                .getResultList();
    }

    /** Lấy phòng + khóa dòng (UPDLOCK) để 2 người không đặt cùng 1 phòng cùng lúc. */
    public Phong timPhongVaKhoa(Session s, Long idPhong) {
        return s.find(Phong.class, idPhong, LockModeType.PESSIMISTIC_WRITE);
    }

    public boolean phongBiTrung(Session s, Long idPhong, LocalDate nhan, LocalDate tra) {
        Long dem = s.createQuery("""
                        select count(d) from DatPhongChiTiet d
                        where d.phong.id = :id and d.trangThai in :chiemPhong
                          and d.ngayNhan < :tra and d.ngayTra > :nhan
                        """, Long.class)
                .setParameter("id", idPhong)
                .setParameter("chiemPhong", TRANG_THAI_CHIEM_PHONG)
                .setParameter("nhan", nhan)
                .setParameter("tra", tra)
                .getSingleResult();
        return dem > 0;
    }

    public List<HangPhong> layHangPhong(Session s) {
        return s.createQuery("from HangPhong h order by h.id", HangPhong.class).getResultList();
    }

    public List<LoaiGiuong> layLoaiGiuong(Session s) {
        return s.createQuery("from LoaiGiuong g order by g.sucChua, g.id", LoaiGiuong.class).getResultList();
    }

    // ------------------------------------------------------------------ KHÁCH HÀNG (chỉ để chọn khi đặt)

    public List<KhachHang> timKhachHang(Session s, String tuKhoa) {
        boolean coLoc = tuKhoa != null && !tuKhoa.isBlank();
        String hql = "from KhachHang k where k.trangThai = 'HOAT_DONG'"
                + (coLoc ? " and (lower(k.hoTen) like :kw or k.soDienThoai like :kw)" : "")
                + " order by k.hoTen";
        var q = s.createQuery(hql, KhachHang.class);
        if (coLoc) q.setParameter("kw", "%" + tuKhoa.trim().toLowerCase() + "%");
        return q.setMaxResults(50).getResultList();
    }

    // ------------------------------------------------------------------ MÃ GIẢM GIÁ / HẠNG THÀNH VIÊN (native SQL để không đụng entity của người khác)

    /**
     * Kiểm tra hạn mức toàn hệ thống, hạn mức từng khách và giá trị đơn tối thiểu.
     * Khóa dòng mã giảm giá trong transaction để tránh hai đơn cùng lấy lượt cuối.
     * @return {id, loai_giam_gia, gia_tri, gia_tri_don_toi_thieu, giam_toi_da}
     */
    public Object[] timMaGiamGiaHopLe(Session s, String ma, LocalDateTime bayGio,
                                      Long idKhachHang, java.math.BigDecimal tienPhong) {
        List<?> rs = s.createNativeQuery("""
                        SELECT id_ma_giam_gia, loai_giam_gia, gia_tri,
                               gia_tri_don_toi_thieu, giam_toi_da,
                               so_luot_su_dung_toi_da, so_luot_moi_khach,
                               so_luot_da_dung
                        FROM ma_giam_gia WITH (UPDLOCK, ROWLOCK)
                        WHERE ma_giam_gia = :ma AND trang_thai = 'HOAT_DONG'
                          AND bat_dau_luc <= :now AND ket_thuc_luc >= :now
                        """)
                .setParameter("ma", ma)
                .setParameter("now", bayGio)
                .getResultList();
        if (rs.isEmpty()) return null;

        Object[] mg = (Object[]) rs.get(0);
        java.math.BigDecimal donToiThieu = new java.math.BigDecimal(mg[3].toString());
        if (tienPhong.compareTo(donToiThieu) < 0)
            throw new exception.NghiepVuException("Đơn đặt phòng chưa đạt giá trị tối thiểu để sử dụng mã.");

        int hanTong = ((Number) mg[5]).intValue();
        int hanMoiKhach = ((Number) mg[6]).intValue();
        int daDung = ((Number) mg[7]).intValue();
        if (daDung >= hanTong)
            throw new exception.NghiepVuException("Mã giảm giá đã hết lượt sử dụng.");

        Number soLanKhachDung = (Number) s.createNativeQuery("""
                SELECT COUNT(*) FROM dat_phong
                WHERE id_ma_giam_gia = :idMa AND id_khach_hang = :idKhach
                  AND trang_thai NOT IN ('KHACH_HUY','KHACH_SAN_HUY','TU_HUY')
                """).setParameter("idMa", ((Number) mg[0]).longValue())
                .setParameter("idKhach", idKhachHang).getSingleResult();
        if (soLanKhachDung.intValue() >= hanMoiKhach)
            throw new exception.NghiepVuException("Bạn đã sử dụng hết số lượt cho phép của mã giảm giá này.");

        return new Object[]{mg[0], mg[1], mg[2], mg[3], mg[4]};
    }

    /** Tăng lượt có điều kiện; câu UPDATE là chốt chặn cuối của hạn mức tổng. */
    public void tangLuotDungMaGiamGia(Session s, Long idMa) {
        int updated = s.createNativeQuery("""
                UPDATE ma_giam_gia
                SET so_luot_da_dung = so_luot_da_dung + 1
                WHERE id_ma_giam_gia = :id
                  AND so_luot_da_dung < so_luot_su_dung_toi_da
                """).setParameter("id", idMa).executeUpdate();
        if (updated == 0)
            throw new exception.NghiepVuException("Mã giảm giá vừa hết lượt sử dụng. Vui lòng chọn mã khác.");
    }

    /** Hoàn lại lượt mã khi đơn bị hủy; chỉ giảm nếu lượt đã được ghi nhận trước đó. */
    public void giamLuotDungMaGiamGia(Session s, Long idMa) {
        if (idMa == null) return;
        s.createNativeQuery("UPDATE ma_giam_gia SET so_luot_da_dung = CASE WHEN so_luot_da_dung > 0 THEN so_luot_da_dung - 1 ELSE 0 END WHERE id_ma_giam_gia = :id")
                .setParameter("id", idMa).executeUpdate();
    }

    public java.math.BigDecimal tongTienDaThuThucTe(Session s, Long idDatPhong) {
        return (java.math.BigDecimal) s.createNativeQuery("""
                SELECT COALESCE(SUM(tien_thanh_toan),0) FROM thanh_toan
                WHERE id_dat_phong = :id AND trang_thai = 'THANH_CONG'
                """).setParameter("id", idDatPhong).getSingleResult();
    }

    /** Tạo yêu cầu hoàn tiền theo tỷ lệ trên từng giao dịch đã thu; không tự nhận là đã hoàn tiền thật. */
    public java.math.BigDecimal taoYeuCauHoanTien(Session s, Long idDatPhong, java.math.BigDecimal tiLe) {
        List<Object[]> payments = s.createNativeQuery("""
                SELECT id_thanh_toan, tien_thanh_toan, phuong_thuc_thanh_toan
                FROM thanh_toan WITH (UPDLOCK, ROWLOCK)
                WHERE id_dat_phong = :id AND trang_thai = 'THANH_CONG'
                ORDER BY id_thanh_toan
                """).setParameter("id", idDatPhong).list();
        java.math.BigDecimal tongHoan = java.math.BigDecimal.ZERO;
        for (Object[] payment : payments) {
            Long idThanhToan = ((Number) payment[0]).longValue();
            java.math.BigDecimal daHoanHoacCho = (java.math.BigDecimal) s.createNativeQuery("""
                    SELECT COALESCE(SUM(so_tien_hoan),0) FROM hoan_tien
                    WHERE id_thanh_toan = :id AND trang_thai IN ('CHO_HOAN','DA_HOAN')
                    """).setParameter("id", idThanhToan).getSingleResult();
            java.math.BigDecimal conLai = ((java.math.BigDecimal) payment[1]).subtract(daHoanHoacCho);
            if (conLai.signum() <= 0) continue;
            java.math.BigDecimal tienHoan = conLai.multiply(tiLe).setScale(0, java.math.RoundingMode.HALF_UP);
            if (tienHoan.signum() <= 0) continue;
            s.createNativeQuery("""
                    INSERT INTO hoan_tien(id_thanh_toan, so_tien_hoan, trang_thai, tao_luc)
                    VALUES(:id, :tien, 'CHO_HOAN', SYSDATETIME())
                    """).setParameter("id", idThanhToan).setParameter("tien", tienHoan).executeUpdate();
            tongHoan = tongHoan.add(tienHoan);
        }
        return tongHoan;
    }

    /** % giảm giá phòng theo hạng thẻ thành viên đang hoạt động của khách (0 nếu không có thẻ). */
    public int phanTramGiamHangThanhVien(Session s, Long idKhachHang) {
        List<?> rs = s.createNativeQuery("""
                        SELECT h.phan_tram_giam_gia_phong
                        FROM the_thanh_vien t
                        JOIN hang_thanh_vien h ON h.id_hang_thanh_vien = t.id_hang_thanh_vien
                        WHERE t.id_khach_hang = :id AND t.trang_thai = 'HOAT_DONG'
                        """)
                .setParameter("id", idKhachHang)
                .getResultList();
        return rs.isEmpty() ? 0 : ((Number) rs.get(0)).intValue();
    }

    // ------------------------------------------------------------------ ĐẶT PHÒNG

    /** Sinh mã dạng DP2026001, DP2026002... (cùng format seed data). UNIQUE trong DB là chốt chặn cuối. */
    public String sinhMaDatPhong(Session s) {
        // Khóa bảng trong transaction để hai đơn tạo đồng thời không cùng đọc một số kế tiếp.
        // UNIQUE(ma_dat_phong) trong SQL vẫn là lớp bảo vệ cuối cùng.
        s.createNativeQuery("SELECT COUNT_BIG(*) FROM dat_phong WITH (TABLOCKX, HOLDLOCK)").getSingleResult();
        String tienTo = "DP" + LocalDate.now().getYear();
        List<String> rs = s.createQuery("""
                        select d.maDatPhong from DatPhong d where d.maDatPhong like :p
                        order by length(d.maDatPhong) desc, d.maDatPhong desc
                        """, String.class)
                .setParameter("p", tienTo + "%")
                .setMaxResults(1)
                .getResultList();
        int tiepTheo = rs.isEmpty() ? 1 : Integer.parseInt(rs.get(0).substring(tienTo.length())) + 1;
        return tienTo + String.format("%03d", tiepTheo);
    }

    public void luuDatPhong(Session s, DatPhong dp) { s.persist(dp); }

    // ------------------------------------------------------------------ TRA CỨU ĐẶT PHÒNG

    /** Tất cả điều kiện đều tùy chọn (null = bỏ qua). Lọc ngày theo ngày nhận phòng. */
    public List<DatPhong> timKiem(Session s, String maDatPhong, String tuKhoaKhach, String trangThai,
                                  LocalDate tuNgay, LocalDate denNgay) {
        StringBuilder hql = new StringBuilder(
                "select d from DatPhong d join fetch d.khachHang k where 1 = 1");
        if (maDatPhong != null)  hql.append(" and lower(d.maDatPhong) like :ma");
        if (tuKhoaKhach != null) hql.append(" and (lower(k.hoTen) like :kh or k.soDienThoai like :kh)");
        if (trangThai != null)   hql.append(" and d.trangThai = :tt");
        if (tuNgay != null)      hql.append(" and d.thoiGianNhanPhong >= :tu");
        if (denNgay != null)     hql.append(" and d.thoiGianNhanPhong < :den");
        hql.append(" order by d.id desc");

        var q = s.createQuery(hql.toString(), DatPhong.class);
        if (maDatPhong != null)  q.setParameter("ma", "%" + maDatPhong.toLowerCase() + "%");
        if (tuKhoaKhach != null) q.setParameter("kh", "%" + tuKhoaKhach.toLowerCase() + "%");
        if (trangThai != null)   q.setParameter("tt", trangThai);
        if (tuNgay != null)      q.setParameter("tu", tuNgay.atStartOfDay());
        if (denNgay != null)     q.setParameter("den", denNgay.plusDays(1).atStartOfDay());
        return q.getResultList();
    }

    /** Đơn + khách + các phòng (kèm loại phòng) - fetch hết để JSP dùng được sau khi Session đóng. */
    public DatPhong timTheoIdDayDu(Session s, Long id) {
        List<DatPhong> rs = s.createQuery("""
                        select distinct d from DatPhong d
                          join fetch d.khachHang
                          left join fetch d.chiTiet c
                          left join fetch c.phong p
                          left join fetch p.loaiPhong
                        where d.id = :id
                        """, DatPhong.class)
                .setParameter("id", id)
                .getResultList();
        return rs.isEmpty() ? null : rs.get(0);
    }

    // ------------------------------------------------------------------ HỦY PHÒNG

    public DatPhong timVaKhoaDatPhong(Session s, Long id) {
        return s.find(DatPhong.class, id, LockModeType.PESSIMISTIC_WRITE);
    }

    public void danhDauHuyChiTiet(Session s, Long idDatPhong) {
        s.createQuery("update DatPhongChiTiet c set c.trangThai = :tt where c.datPhong.id = :id")
                .setParameter("tt", DatPhongChiTiet.DA_HUY)
                .setParameter("id", idDatPhong)
                .executeUpdate();
    }

    public void luuLichSuHuy(Session s, LichSuDatPhong ls) { s.persist(ls); }

    public LichSuDatPhong timLichSuHuy(Session s, Long idDatPhong) {
        List<LichSuDatPhong> rs = s.createQuery("from LichSuDatPhong l where l.idDatPhong = :id", LichSuDatPhong.class)
                .setParameter("id", idDatPhong)
                .getResultList();
        return rs.isEmpty() ? null : rs.get(0);
    }
}
