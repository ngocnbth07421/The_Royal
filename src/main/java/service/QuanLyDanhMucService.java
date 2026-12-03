package service;

import exception.NghiepVuException;
import org.hibernate.Session;
import util.TransactionHelper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Tập trung nghiệp vụ của 3 màn hình quản trị: loại phòng, mã giảm giá, thanh toán.
 * Dùng native SQL vì các bảng này có nhiều khóa ngoại thuộc các module khác của nhóm.
 * Mỗi thao tác ghi chạy trong một transaction để dữ liệu không bị cập nhật dở dang.
 */
public class QuanLyDanhMucService {

    // =============================== LOẠI PHÒNG ===============================
    public List<Object[]> danhSachLoaiPhong(String tuKhoa) {
        return TransactionHelper.chay(s -> s.createNativeQuery("""
            SELECT lp.id_loai_phong, lp.ten, hp.ma_hang_phong, lg.ten,
                   lp.gia_moi_dem, lp.mo_ta,
                   (SELECT COUNT(*) FROM phong p WHERE p.id_loai_phong = lp.id_loai_phong)
            FROM loai_phong lp
            JOIN hang_phong hp ON hp.id_hang_phong = lp.id_hang_phong
            JOIN loai_giuong lg ON lg.id_loai_giuong = lp.id_loai_giuong
            WHERE (:kw = '' OR lp.ten LIKE :likeKw OR hp.ma_hang_phong LIKE :likeKw)
            ORDER BY lp.id_loai_phong DESC
            """).setParameter("kw", sach(tuKhoa)).setParameter("likeKw", "%" + sach(tuKhoa) + "%").list());
    }

    public List<Object[]> danhSachHangPhong() {
        return TransactionHelper.chay(s -> s.createNativeQuery(
                "SELECT id_hang_phong, ma_hang_phong FROM hang_phong ORDER BY ma_hang_phong").list());
    }

    public List<Object[]> danhSachLoaiGiuong() {
        return TransactionHelper.chay(s -> s.createNativeQuery(
                "SELECT id_loai_giuong, ten, suc_chua FROM loai_giuong ORDER BY ten").list());
    }

    public Object[] layLoaiPhong(long id) {
        List<Object[]> rows = TransactionHelper.chay(s -> s.createNativeQuery("""
            SELECT id_loai_phong, id_hang_phong, id_loai_giuong, ten, gia_moi_dem, mo_ta
            FROM loai_phong WHERE id_loai_phong = :id
            """).setParameter("id", id).list());
        if (rows.isEmpty()) throw new NghiepVuException("Không tìm thấy loại phòng.");
        return rows.get(0);
    }

    public void luuLoaiPhong(Long id, Long idHang, Long idGiuong, String ten, BigDecimal gia, String moTa) {
        String tenSach = batBuoc(ten, "Tên loại phòng");
        if (tenSach.length() > 150) throw new NghiepVuException("Tên loại phòng tối đa 150 ký tự.");
        if (idHang == null || idGiuong == null) throw new NghiepVuException("Vui lòng chọn hạng phòng và loại giường.");
        if (gia == null || gia.compareTo(BigDecimal.ZERO) <= 0) throw new NghiepVuException("Giá mỗi đêm phải lớn hơn 0.");
        if (gia.stripTrailingZeros().scale() > 0) throw new NghiepVuException("Giá mỗi đêm phải là số nguyên VNĐ.");
        if (moTa != null && moTa.length() > 4000) throw new NghiepVuException("Mô tả tối đa 4000 ký tự.");
        TransactionHelper.chayVoid(s -> {
            batBuocTonTai(s, "SELECT COUNT(*) FROM hang_phong WHERE id_hang_phong=:id", idHang, "Hạng phòng không tồn tại.");
            batBuocTonTai(s, "SELECT COUNT(*) FROM loai_giuong WHERE id_loai_giuong=:id", idGiuong, "Loại giường không tồn tại.");
            Number trung = (Number) s.createNativeQuery("""
                SELECT COUNT(*) FROM loai_phong
                WHERE (id_hang_phong=:hang AND id_loai_giuong=:giuong OR LOWER(LTRIM(RTRIM(ten)))=LOWER(:ten))
                  AND (:id IS NULL OR id_loai_phong<>:id)
                """).setParameter("hang", idHang).setParameter("giuong", idGiuong)
                    .setParameter("ten", tenSach).setParameter("id", id == null ? -1L : id).uniqueResult();
            if (trung.longValue() > 0) throw new NghiepVuException("Tên loại phòng hoặc cặp hạng phòng - loại giường đã được sử dụng.");
            if (id == null) {
                s.createNativeQuery("""
                    INSERT INTO loai_phong(id_hang_phong,id_loai_giuong,ten,gia_moi_dem,mo_ta)
                    VALUES(:hang,:giuong,:ten,:gia,:mota)
                    """).setParameter("hang", idHang).setParameter("giuong", idGiuong).setParameter("ten", tenSach)
                    .setParameter("gia", gia).setParameter("mota", moTa).executeUpdate();
            } else {
                batBuocTonTai(s, "SELECT COUNT(*) FROM loai_phong WHERE id_loai_phong=:id", id, "Loại phòng không tồn tại.");
                s.createNativeQuery("""
                    UPDATE loai_phong SET id_hang_phong=:hang,id_loai_giuong=:giuong,ten=:ten,gia_moi_dem=:gia,mo_ta=:mota
                    WHERE id_loai_phong=:id
                    """).setParameter("hang", idHang).setParameter("giuong", idGiuong).setParameter("ten", tenSach)
                    .setParameter("gia", gia).setParameter("mota", moTa).setParameter("id", id).executeUpdate();
            }
        });
    }

    public void xoaLoaiPhong(long id) {
        TransactionHelper.chayVoid(s -> {
            Number count = (Number) s.createNativeQuery("SELECT COUNT(*) FROM phong WHERE id_loai_phong=:id").setParameter("id", id).uniqueResult();
            if (count.longValue() > 0) throw new NghiepVuException("Không thể xóa: loại phòng đang được sử dụng bởi " + count + " phòng.");
            int n = s.createNativeQuery("DELETE FROM loai_phong WHERE id_loai_phong=:id").setParameter("id", id).executeUpdate();
            if (n == 0) throw new NghiepVuException("Loại phòng không tồn tại.");
        });
    }

    // =============================== MÃ GIẢM GIÁ ===============================
    public List<Object[]> danhSachMaGiamGia(String tuKhoa) {
        return TransactionHelper.chay(s -> s.createNativeQuery("""
            SELECT m.id_ma_giam_gia,m.ma_giam_gia,m.loai_giam_gia,m.gia_tri,
                   m.bat_dau_luc,m.ket_thuc_luc,m.so_luot_da_dung,m.trang_thai,
                   SUM(CASE WHEN d.trang_thai NOT IN ('KHACH_HUY','KHACH_SAN_HUY','TU_HUY') THEN 1 ELSE 0 END),m.so_luot_su_dung_toi_da,m.so_luot_moi_khach,
                   m.gia_tri_don_toi_thieu,m.giam_toi_da
            FROM ma_giam_gia m LEFT JOIN dat_phong d ON d.id_ma_giam_gia=m.id_ma_giam_gia
            WHERE (:kw='' OR m.ma_giam_gia LIKE :likeKw)
            GROUP BY m.id_ma_giam_gia,m.ma_giam_gia,m.loai_giam_gia,m.gia_tri,
                     m.bat_dau_luc,m.ket_thuc_luc,m.so_luot_da_dung,m.trang_thai,
                     m.so_luot_su_dung_toi_da,m.so_luot_moi_khach,
                     m.gia_tri_don_toi_thieu,m.giam_toi_da
            ORDER BY m.id_ma_giam_gia DESC
            """).setParameter("kw", sach(tuKhoa)).setParameter("likeKw", "%"+sach(tuKhoa)+"%").list());
    }

    public Object[] layMaGiamGia(long id) {
        List<Object[]> rows = TransactionHelper.chay(s -> s.createNativeQuery("""
            SELECT id_ma_giam_gia,ma_giam_gia,loai_giam_gia,gia_tri,
                   CONVERT(varchar(16),bat_dau_luc,126),
                   CONVERT(varchar(16),ket_thuc_luc,126),trang_thai,
                   so_luot_su_dung_toi_da,so_luot_moi_khach,
                   gia_tri_don_toi_thieu,giam_toi_da
            FROM ma_giam_gia WHERE id_ma_giam_gia=:id
            """).setParameter("id", id).list());
        if (rows.isEmpty()) throw new NghiepVuException("Không tìm thấy mã giảm giá.");
        return rows.get(0);
    }

    public void luuMaGiamGia(Long id, String ma, String loai, BigDecimal giaTri,
                             LocalDateTime batDau, LocalDateTime ketThuc, String trangThai,
                             Integer hanMucTong, Integer hanMucMoiKhach,
                             BigDecimal donToiThieu, BigDecimal giamToiDa) {
        String code = batBuoc(ma, "Mã giảm giá").toUpperCase();
        if (!code.matches("[A-Z0-9_-]{3,30}")) throw new NghiepVuException("Mã giảm giá dài 3-30 ký tự, chỉ gồm chữ in hoa, số, _ hoặc -.");
        if (!"PHAN_TRAM".equals(loai) && !"SO_TIEN".equals(loai)) throw new NghiepVuException("Loại giảm giá không hợp lệ.");
        if (giaTri == null || giaTri.compareTo(BigDecimal.ZERO) <= 0) throw new NghiepVuException("Giá trị giảm phải lớn hơn 0.");
        if ("PHAN_TRAM".equals(loai) && giaTri.compareTo(new BigDecimal("100")) > 0)
            throw new NghiepVuException("Giảm theo phần trăm phải lớn hơn 0 và tối đa 100%.");
        if (batDau == null || ketThuc == null || !ketThuc.isAfter(batDau)) throw new NghiepVuException("Thời điểm kết thúc phải sau thời điểm bắt đầu.");
        if (!"HOAT_DONG".equals(trangThai) && !"NGUNG".equals(trangThai)) throw new NghiepVuException("Trạng thái mã giảm giá không hợp lệ.");
        if (hanMucTong == null || hanMucTong <= 0) throw new NghiepVuException("Hạn mức tổng phải lớn hơn 0.");
        if (hanMucMoiKhach == null || hanMucMoiKhach <= 0 || hanMucMoiKhach > hanMucTong)
            throw new NghiepVuException("Hạn mức mỗi khách phải lớn hơn 0 và không vượt hạn mức tổng.");
        if (donToiThieu == null || donToiThieu.compareTo(BigDecimal.ZERO) < 0)
            throw new NghiepVuException("Giá trị đơn tối thiểu không được âm.");
        if (giamToiDa != null && giamToiDa.compareTo(BigDecimal.ZERO) <= 0)
            throw new NghiepVuException("Mức giảm tối đa phải lớn hơn 0 hoặc để trống.");
        TransactionHelper.chayVoid(s -> {
            Number trung = (Number) s.createNativeQuery("SELECT COUNT(*) FROM ma_giam_gia WHERE ma_giam_gia=:ma AND (:id IS NULL OR id_ma_giam_gia<>:id)")
                    .setParameter("ma", code).setParameter("id", id == null ? -1L : id).uniqueResult();
            if (trung.longValue()>0) throw new NghiepVuException("Mã giảm giá đã tồn tại.");
            if (id == null) {
                s.createNativeQuery("""
                    INSERT INTO ma_giam_gia
                    (ma_giam_gia,loai_giam_gia,gia_tri,bat_dau_luc,ket_thuc_luc,
                     so_luot_su_dung_toi_da,so_luot_moi_khach,gia_tri_don_toi_thieu,giam_toi_da,trang_thai)
                    VALUES(:ma,:loai,:gia,:bd,:kt,:hanTong,:hanKhach,:donMin,:giamMax,:tt)
                    """).setParameter("ma",code).setParameter("loai",loai).setParameter("gia",giaTri)
                    .setParameter("bd",batDau).setParameter("kt",ketThuc)
                    .setParameter("hanTong",hanMucTong).setParameter("hanKhach",hanMucMoiKhach)
                    .setParameter("donMin",donToiThieu).setParameter("giamMax",giamToiDa)
                    .setParameter("tt",trangThai).executeUpdate();
            } else {
                batBuocTonTai(s,"SELECT COUNT(*) FROM ma_giam_gia WHERE id_ma_giam_gia=:id",id,"Mã giảm giá không tồn tại.");
                Number daDung=(Number)s.createNativeQuery("""
                        SELECT COUNT(*) FROM dat_phong
                        WHERE id_ma_giam_gia=:id AND trang_thai NOT IN ('KHACH_HUY','KHACH_SAN_HUY','TU_HUY')
                        """).setParameter("id",id).uniqueResult();
                if (hanMucTong < daDung.intValue())
                    throw new NghiepVuException("Hạn mức tổng không được nhỏ hơn số lượt đang được giữ/đã sử dụng ("+daDung+").");
                s.createNativeQuery("UPDATE ma_giam_gia SET so_luot_da_dung=:n WHERE id_ma_giam_gia=:id")
                        .setParameter("n",daDung.intValue()).setParameter("id",id).executeUpdate();
                s.createNativeQuery("""
                    UPDATE ma_giam_gia SET ma_giam_gia=:ma,loai_giam_gia=:loai,gia_tri=:gia,
                    bat_dau_luc=:bd,ket_thuc_luc=:kt,trang_thai=:tt,
                    so_luot_su_dung_toi_da=:hanTong,so_luot_moi_khach=:hanKhach,
                    gia_tri_don_toi_thieu=:donMin,giam_toi_da=:giamMax
                    WHERE id_ma_giam_gia=:id
                    """).setParameter("ma",code).setParameter("loai",loai).setParameter("gia",giaTri)
                    .setParameter("bd",batDau).setParameter("kt",ketThuc).setParameter("tt",trangThai)
                    .setParameter("hanTong",hanMucTong).setParameter("hanKhach",hanMucMoiKhach)
                    .setParameter("donMin",donToiThieu).setParameter("giamMax",giamToiDa)
                    .setParameter("id",id).executeUpdate();
            }
        });
    }

    public void xoaMaGiamGia(long id) {
        TransactionHelper.chayVoid(s -> {
            Number used=(Number)s.createNativeQuery("SELECT COUNT(*) FROM dat_phong WHERE id_ma_giam_gia=:id").setParameter("id",id).uniqueResult();
            if(used.longValue()>0) throw new NghiepVuException("Không thể xóa mã đã được gắn vào đơn đặt phòng. Hãy chuyển trạng thái sang NGUNG.");
            int n=s.createNativeQuery("DELETE FROM ma_giam_gia WHERE id_ma_giam_gia=:id").setParameter("id",id).executeUpdate();
            if(n==0) throw new NghiepVuException("Mã giảm giá không tồn tại.");
        });
    }

    // =============================== THANH TOÁN ===============================
    public List<Object[]> danhSachThanhToan(String tuKhoa, String trangThai) {
        return TransactionHelper.chay(s -> s.createNativeQuery("""
            SELECT tt.id_thanh_toan,dp.ma_dat_phong,kh.ho_ten,tt.phuong_thuc_thanh_toan,
                   tt.tien_thanh_toan,tt.trang_thai,dp.id_dat_phong
            FROM thanh_toan tt JOIN dat_phong dp ON dp.id_dat_phong=tt.id_dat_phong
            JOIN khach_hang kh ON kh.id_khach_hang=dp.id_khach_hang
            WHERE (:kw='' OR dp.ma_dat_phong LIKE :likeKw OR kh.ho_ten LIKE :likeKw)
              AND (:tt='' OR tt.trang_thai=:tt)
            ORDER BY tt.id_thanh_toan DESC
            """).setParameter("kw",sach(tuKhoa)).setParameter("likeKw","%"+sach(tuKhoa)+"%")
                .setParameter("tt",sach(trangThai)).list());
    }

    public List<Object[]> danhSachDatPhong() {
        return TransactionHelper.chay(s -> s.createNativeQuery("""
            SELECT dp.id_dat_phong,dp.ma_dat_phong,kh.ho_ten,dp.tong_tien,dp.tien_thanh_toan,dp.trang_thai
            FROM dat_phong dp JOIN khach_hang kh ON kh.id_khach_hang=dp.id_khach_hang
            WHERE dp.trang_thai NOT IN ('KHACH_HUY','KHACH_SAN_HUY','TU_HUY') ORDER BY dp.id_dat_phong DESC
            """).list());
    }

    public void taoThanhToan(Long idDatPhong, Long idThe, String phuongThuc, BigDecimal soTien) {
        if (idDatPhong == null) throw new NghiepVuException("Vui lòng chọn đơn đặt phòng.");
        if (phuongThuc == null || !List.of("TIEN_MAT", "VNPAY", "THE").contains(phuongThuc))
            throw new NghiepVuException("Phương thức thanh toán không hợp lệ.");
        if ("VNPAY".equals(phuongThuc))
            throw new NghiepVuException("VNPAY chưa được tích hợp cổng thanh toán và xác minh chữ ký. Tạm thời không cho tạo giao dịch VNPAY để tránh ghi nhận thanh toán giả.");
        if (soTien == null || soTien.compareTo(BigDecimal.ZERO) <= 0)
            throw new NghiepVuException("Số tiền thanh toán phải lớn hơn 0.");
        if (soTien.stripTrailingZeros().scale() > 0)
            throw new NghiepVuException("Số tiền thanh toán phải là số nguyên VNĐ.");
        if ("THE".equals(phuongThuc) && idThe == null)
            throw new NghiepVuException("Thanh toán bằng thẻ thành viên bắt buộc chọn thẻ thành viên.");

        TransactionHelper.chayVoid(s -> {
            List<Object[]> dp = s.createNativeQuery("""
                    SELECT id_khach_hang, tong_tien, tien_thanh_toan, trang_thai
                    FROM dat_phong WITH (UPDLOCK, ROWLOCK) WHERE id_dat_phong=:id
                    """).setParameter("id", idDatPhong).list();
            if (dp.isEmpty()) throw new NghiepVuException("Đơn đặt phòng không tồn tại.");
            Object[] row = dp.get(0);
            if (List.of("KHACH_HUY", "KHACH_SAN_HUY", "TU_HUY").contains(row[3].toString()))
                throw new NghiepVuException("Không thể thanh toán cho đơn đã hủy.");
            Number giaoDichCho = (Number) s.createNativeQuery("""
                    SELECT COUNT(*) FROM thanh_toan WITH (UPDLOCK, ROWLOCK)
                    WHERE id_dat_phong=:dp AND trang_thai='CHO_XU_LY'
                    """).setParameter("dp", idDatPhong).uniqueResult();
            if (giaoDichCho.intValue() > 0)
                throw new NghiepVuException("Đơn đặt phòng đang có giao dịch chờ xử lý. Hãy xử lý giao dịch đó trước khi tạo giao dịch mới để tránh thanh toán trùng.");
            BigDecimal daChoXuLy = (BigDecimal) s.createNativeQuery("""
                    SELECT COALESCE(SUM(tien_thanh_toan), 0) FROM thanh_toan
                    WHERE id_dat_phong=:dp AND trang_thai='CHO_XU_LY'
                    """).setParameter("dp", idDatPhong).getSingleResult();
            BigDecimal conLai = ((BigDecimal) row[1]).subtract((BigDecimal) row[2]).subtract(daChoXuLy);
            if (conLai.signum() <= 0 || soTien.compareTo(conLai) > 0)
                throw new NghiepVuException("Số tiền vượt quá số tiền còn có thể tạo giao dịch (đã trừ giao dịch đang chờ): " + conLai.max(BigDecimal.ZERO).toPlainString() + ".");

            if ("THE".equals(phuongThuc)) {
                Number the = (Number) s.createNativeQuery("""
                        SELECT COUNT(*) FROM the_thanh_vien
                        WHERE id_the_thanh_vien=:id AND id_khach_hang=:kh
                          AND trang_thai='HOAT_DONG'
                        """).setParameter("id", idThe).setParameter("kh", row[0]).uniqueResult();
                if (the.longValue() == 0)
                    throw new NghiepVuException("Thẻ không hoạt động hoặc không thuộc khách hàng của đơn đặt phòng.");
            }
            s.createNativeQuery("""
                    INSERT INTO thanh_toan(id_dat_phong,id_the_thanh_vien,phuong_thuc_thanh_toan,tien_thanh_toan,trang_thai)
                    VALUES(:dp,:the,:pt,:tien,'CHO_XU_LY')
                    """).setParameter("dp", idDatPhong).setParameter("the", idThe)
                    .setParameter("pt", phuongThuc).setParameter("tien", soTien).executeUpdate();
        });
    }

    /** Xác nhận giao dịch. Với phương thức THE, tiền chỉ bị trừ khỏi ví tại thời điểm xác nhận thành công. */
    public void capNhatTrangThaiThanhToan(long id, String trangThaiMoi) {
        if (trangThaiMoi == null || !List.of("THANH_CONG", "THAT_BAI").contains(trangThaiMoi))
            throw new NghiepVuException("Trạng thái giao dịch không hợp lệ. Hoàn tiền phải xử lý tại mục hoàn tiền.");
        TransactionHelper.chayVoid(s -> {
            List<?> bookingIds = s.createNativeQuery("SELECT id_dat_phong FROM thanh_toan WHERE id_thanh_toan=:id")
                    .setParameter("id", id).list();
            if (bookingIds.isEmpty()) throw new NghiepVuException("Không tìm thấy giao dịch.");
            Long bookingId = ((Number) bookingIds.get(0)).longValue();
            // Khóa đơn trước, thống nhất thứ tự khóa với luồng hủy đặt phòng.
            s.createNativeQuery("SELECT id_dat_phong FROM dat_phong WITH (UPDLOCK, ROWLOCK) WHERE id_dat_phong=:dp")
                    .setParameter("dp", bookingId).getSingleResult();
            List<Object[]> rows = s.createNativeQuery("""
                    SELECT id_dat_phong,id_the_thanh_vien,phuong_thuc_thanh_toan,tien_thanh_toan,trang_thai
                    FROM thanh_toan WITH (UPDLOCK, ROWLOCK) WHERE id_thanh_toan=:id
                    """).setParameter("id", id).list();
            if (rows.isEmpty()) throw new NghiepVuException("Không tìm thấy giao dịch.");
            Object[] tt = rows.get(0);
            String cu = tt[4].toString();
            if (cu.equals(trangThaiMoi)) return;
            if ("VNPAY".equals(tt[2].toString()) && "THANH_CONG".equals(trangThaiMoi))
                throw new NghiepVuException("Không được xác nhận VNPAY thủ công. Chỉ callback đã xác minh chữ ký từ cổng thanh toán mới được đánh dấu thành công.");
            if (!"CHO_XU_LY".equals(cu))
                throw new NghiepVuException("Chỉ giao dịch CHO_XU_LY mới được xác nhận hoặc đánh dấu thất bại.");

            BigDecimal amount = (BigDecimal) tt[3];
            Long idDatPhong = ((Number) tt[0]).longValue();
            if ("THANH_CONG".equals(trangThaiMoi)) {
                int updated = s.createNativeQuery("""
                        UPDATE dat_phong SET tien_thanh_toan=tien_thanh_toan+:tien
                        WHERE id_dat_phong=:dp AND tien_thanh_toan+:tien<=tong_tien
                          AND trang_thai NOT IN ('KHACH_HUY','KHACH_SAN_HUY','TU_HUY')
                        """).setParameter("tien", amount).setParameter("dp", idDatPhong).executeUpdate();
                if (updated == 0)
                    throw new NghiepVuException("Không thể xác nhận: đơn đã hủy hoặc tổng thanh toán sẽ vượt tổng tiền.");

                if ("THE".equals(tt[2].toString())) {
                    Long idThe = ((Number) tt[1]).longValue();
                    int debited = s.createNativeQuery("""
                            UPDATE the_thanh_vien SET so_du=so_du-:tien
                            WHERE id_the_thanh_vien=:id AND trang_thai='HOAT_DONG' AND so_du>=:tien
                            """).setParameter("tien", amount).setParameter("id", idThe).executeUpdate();
                    if (debited == 0)
                        throw new NghiepVuException("Số dư thẻ không đủ hoặc thẻ đã bị khóa. Giao dịch chưa được xác nhận.");
                }
            }
            s.createNativeQuery("UPDATE thanh_toan SET trang_thai=:tt WHERE id_thanh_toan=:id")
                    .setParameter("tt", trangThaiMoi).setParameter("id", id).executeUpdate();
            if ("THANH_CONG".equals(trangThaiMoi)) {
                s.createNativeQuery("""
                    UPDATE hd SET da_thanh_toan=dp.tien_thanh_toan,
                      trang_thai=CASE WHEN dp.tien_thanh_toan>=hd.tong_tien THEN 'DA_THANH_TOAN'
                                      WHEN dp.tien_thanh_toan>0 THEN 'THANH_TOAN_MOT_PHAN' ELSE 'CHUA_THANH_TOAN' END
                    FROM hoa_don hd JOIN dat_phong dp ON dp.id_dat_phong=hd.id_dat_phong
                    WHERE dp.id_dat_phong=:dp
                    """).setParameter("dp", idDatPhong).executeUpdate();
            }
        });
    }

    /** Danh sách các yêu cầu hoàn tiền đang chờ hoặc đã xử lý. */
    public List<Object[]> danhSachHoanTien() {
        return TransactionHelper.chay(s -> s.createNativeQuery("""
                SELECT h.id_hoan_tien,dp.ma_dat_phong,tt.id_thanh_toan,tt.phuong_thuc_thanh_toan,
                       h.so_tien_hoan,h.trang_thai,h.tao_luc
                FROM hoan_tien h JOIN thanh_toan tt ON tt.id_thanh_toan=h.id_thanh_toan
                JOIN dat_phong dp ON dp.id_dat_phong=tt.id_dat_phong
                ORDER BY h.id_hoan_tien DESC
                """).list());
    }

    /** Nhân viên chỉ xác nhận DA_HOAN sau khi đã thực hiện hoàn tiền thật ở quầy/cổng thanh toán. */
    public void capNhatTrangThaiHoanTien(long idHoanTien, String trangThaiMoi) {
        if (trangThaiMoi == null || !List.of("DA_HOAN", "THAT_BAI").contains(trangThaiMoi))
            throw new NghiepVuException("Trạng thái hoàn tiền không hợp lệ.");
        TransactionHelper.chayVoid(s -> {
            List<?> bookingIds = s.createNativeQuery("""
                    SELECT tt.id_dat_phong FROM hoan_tien h
                    JOIN thanh_toan tt ON tt.id_thanh_toan=h.id_thanh_toan
                    WHERE h.id_hoan_tien=:id
                    """).setParameter("id", idHoanTien).list();
            if (bookingIds.isEmpty()) throw new NghiepVuException("Không tìm thấy yêu cầu hoàn tiền.");
            Long bookingId = ((Number) bookingIds.get(0)).longValue();
            s.createNativeQuery("SELECT id_dat_phong FROM dat_phong WITH (UPDLOCK, ROWLOCK) WHERE id_dat_phong=:dp")
                    .setParameter("dp", bookingId).getSingleResult();
            List<Object[]> rows = s.createNativeQuery("""
                    SELECT h.id_thanh_toan,h.so_tien_hoan,h.trang_thai,
                           tt.id_dat_phong,tt.id_the_thanh_vien,tt.phuong_thuc_thanh_toan,tt.tien_thanh_toan
                    FROM hoan_tien h WITH (UPDLOCK, ROWLOCK)
                    JOIN thanh_toan tt WITH (UPDLOCK, ROWLOCK) ON tt.id_thanh_toan=h.id_thanh_toan
                    WHERE h.id_hoan_tien=:id
                    """).setParameter("id", idHoanTien).list();
            if (rows.isEmpty()) throw new NghiepVuException("Không tìm thấy yêu cầu hoàn tiền.");
            Object[] r = rows.get(0);
            if (!List.of("CHO_HOAN", "THAT_BAI").contains(r[2].toString()))
                throw new NghiepVuException("Yêu cầu hoàn tiền này đã được xử lý.");
            BigDecimal amount = (BigDecimal) r[1];
            Long idDatPhong = ((Number) r[3]).longValue();
            if ("DA_HOAN".equals(trangThaiMoi)) {
                // Khóa bản ghi giao dịch đã được lấy ở trên; kiểm tra lại tổng yêu cầu
                // đang chờ + đã hoàn, cộng khoản hiện tại nếu đang thử lại từ THAT_BAI.
                // Đây là lớp bảo vệ cuối để không hoàn vượt số tiền của một giao dịch.
                BigDecimal daGiuHoacDaHoan = (BigDecimal) s.createNativeQuery("""
                        SELECT COALESCE(SUM(so_tien_hoan),0) FROM hoan_tien WITH (UPDLOCK, HOLDLOCK)
                        WHERE id_thanh_toan=:id AND trang_thai IN ('CHO_HOAN','DA_HOAN')
                        """).setParameter("id", r[0]).getSingleResult();
                if ("THAT_BAI".equals(r[2].toString())) {
                    daGiuHoacDaHoan = daGiuHoacDaHoan.add(amount);
                }
                if (daGiuHoacDaHoan.compareTo((BigDecimal) r[6]) > 0) {
                    throw new NghiepVuException("Tổng yêu cầu hoàn và số đã hoàn vượt số tiền giao dịch. Không thể xác nhận hoàn tiền.");
                }

                int updated = s.createNativeQuery("""
                        UPDATE dat_phong SET tien_thanh_toan=tien_thanh_toan-:tien
                        WHERE id_dat_phong=:dp AND tien_thanh_toan>=:tien
                        """).setParameter("tien", amount).setParameter("dp", idDatPhong).executeUpdate();
                if (updated == 0) throw new NghiepVuException("Số tiền đã thu không đủ để ghi nhận khoản hoàn này.");

                if ("THE".equals(r[5].toString())) {
                    Long idThe = ((Number) r[4]).longValue();
                    s.createNativeQuery("UPDATE the_thanh_vien SET so_du=so_du+:tien WHERE id_the_thanh_vien=:id")
                            .setParameter("tien", amount).setParameter("id", idThe).executeUpdate();
                }
                Number tongDaHoan = (Number) s.createNativeQuery("""
                        SELECT COALESCE(SUM(so_tien_hoan),0) FROM hoan_tien
                        WHERE id_thanh_toan=:id AND trang_thai='DA_HOAN'
                        """).setParameter("id", r[0]).getSingleResult();
                if (new BigDecimal(tongDaHoan.toString()).add(amount).compareTo((BigDecimal) r[6]) >= 0) {
                    s.createNativeQuery("UPDATE thanh_toan SET trang_thai='DA_HOAN' WHERE id_thanh_toan=:id")
                            .setParameter("id", r[0]).executeUpdate();
                }
            }
            s.createNativeQuery("UPDATE hoan_tien SET trang_thai=:tt,xu_ly_luc=SYSDATETIME() WHERE id_hoan_tien=:id")
                    .setParameter("tt", trangThaiMoi).setParameter("id", idHoanTien).executeUpdate();
            if ("DA_HOAN".equals(trangThaiMoi)) {
                s.createNativeQuery("""
                    UPDATE hd SET da_thanh_toan=dp.tien_thanh_toan,
                      trang_thai=CASE WHEN dp.tien_thanh_toan>=hd.tong_tien THEN 'DA_THANH_TOAN'
                                      WHEN dp.tien_thanh_toan>0 THEN 'THANH_TOAN_MOT_PHAN' ELSE 'CHUA_THANH_TOAN' END
                    FROM hoa_don hd JOIN dat_phong dp ON dp.id_dat_phong=hd.id_dat_phong
                    WHERE dp.id_dat_phong=:dp
                    """).setParameter("dp", idDatPhong).executeUpdate();
            }
        });
    }

    private static String sach(String s){ return s==null?"":s.trim(); }
    private static String batBuoc(String s,String ten){ if(s==null||s.isBlank()) throw new NghiepVuException(ten+" không được để trống."); return s.trim().replaceAll("\\s+"," "); }
    private static void batBuocTonTai(Session s,String sql,Long id,String message){
        Number n=(Number)s.createNativeQuery(sql).setParameter("id",id).uniqueResult();
        if(n.longValue()==0) throw new NghiepVuException(message);
    }
}
