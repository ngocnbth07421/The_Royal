package service;

import exception.NghiepVuException;
import util.TransactionHelper;
import java.math.BigDecimal;
import java.util.List;

public class HoaDonService {
    /** Các đơn đã trả phòng nhưng chưa phát hành hóa đơn. */
    public List<Object[]> danhSachChoPhatHanh() {
        return TransactionHelper.chay(s -> s.createNativeQuery("""
            SELECT dp.id_dat_phong, dp.ma_dat_phong, kh.ho_ten, dp.tong_tien
            FROM dat_phong dp JOIN khach_hang kh ON kh.id_khach_hang=dp.id_khach_hang
            WHERE dp.trang_thai='DA_TRA_PHONG'
              AND NOT EXISTS (SELECT 1 FROM hoa_don hd WHERE hd.id_dat_phong=dp.id_dat_phong)
            ORDER BY dp.id_dat_phong DESC
            """).list());
    }

    public List<Object[]> danhSach(String tuKhoa, String trangThai) {
        return TransactionHelper.chay(s -> s.createNativeQuery("""
            SELECT hd.id_hoa_don,hd.ma_hoa_don,dp.ma_dat_phong,kh.ho_ten,hd.tong_tien,hd.da_thanh_toan,hd.trang_thai,hd.phat_hanh_luc
            FROM hoa_don hd JOIN dat_phong dp ON dp.id_dat_phong=hd.id_dat_phong
            JOIN khach_hang kh ON kh.id_khach_hang=dp.id_khach_hang
            WHERE (:kw='' OR hd.ma_hoa_don LIKE :lk OR dp.ma_dat_phong LIKE :lk OR kh.ho_ten LIKE :lk)
              AND (:tt='' OR hd.trang_thai=:tt)
            ORDER BY hd.id_hoa_don DESC
            """).setParameter("kw", safe(tuKhoa)).setParameter("lk", "%"+safe(tuKhoa)+"%").setParameter("tt", safe(trangThai)).list());
    }

    public Object[] chiTiet(long id) {
        return TransactionHelper.chay(s -> {
            List<Object[]> rows = s.createNativeQuery("""
                SELECT hd.id_hoa_don,hd.ma_hoa_don,dp.ma_dat_phong,kh.ho_ten,kh.so_dien_thoai,kh.email,
                       hd.tong_tien,hd.da_thanh_toan,hd.trang_thai,hd.phat_hanh_luc
                FROM hoa_don hd JOIN dat_phong dp ON dp.id_dat_phong=hd.id_dat_phong
                JOIN khach_hang kh ON kh.id_khach_hang=dp.id_khach_hang WHERE hd.id_hoa_don=:id
                """).setParameter("id",id).list();
            if (rows.isEmpty()) throw new NghiepVuException("Không tìm thấy hóa đơn.");
            return rows.get(0);
        });
    }

    public List<Object[]> chiTietDong(long id) {
        return TransactionHelper.chay(s -> s.createNativeQuery("SELECT ten_hang_muc,so_luong,don_gia,thanh_tien FROM hoa_don_chi_tiet WHERE id_hoa_don=:id ORDER BY id_hoa_don_chi_tiet")
                .setParameter("id",id).list());
    }

    public void phatHanh(long idDatPhong, Long idNhanVien) {
        if (idNhanVien == null) throw new NghiepVuException("Không xác định nhân viên phát hành.");
        TransactionHelper.chayVoid(s -> {
            List<Object[]> rows = s.createNativeQuery("""
                SELECT dp.ma_dat_phong,dp.tong_tien,
                       COALESCE((SELECT SUM(CASE WHEN tt.trang_thai IN ('THANH_CONG','DA_HOAN') THEN tt.tien_thanh_toan ELSE 0 END)
                                 FROM thanh_toan tt WHERE tt.id_dat_phong=dp.id_dat_phong),0)
                       -COALESCE((SELECT SUM(ht.so_tien_hoan) FROM hoan_tien ht JOIN thanh_toan tt ON tt.id_thanh_toan=ht.id_thanh_toan
                                  WHERE tt.id_dat_phong=dp.id_dat_phong AND ht.trang_thai='DA_HOAN'),0) AS da_thanh_toan,
                       dp.tien_phong,dp.giam_gia,dp.phi_dich_vu,dp.thue_vat,dp.trang_thai
                FROM dat_phong dp WITH (UPDLOCK,ROWLOCK) WHERE dp.id_dat_phong=:id
                """).setParameter("id",idDatPhong).list();
            if (rows.isEmpty()) throw new NghiepVuException("Đơn đặt phòng không tồn tại.");
            Object[] r=rows.get(0);
            if (!"DA_TRA_PHONG".equals(r[7])) throw new NghiepVuException("Chỉ phát hành hóa đơn sau khi khách đã trả phòng.");
            BigDecimal total=(BigDecimal)r[1], paid=(BigDecimal)r[2];
            BigDecimal lineTotal=((BigDecimal)r[3]).subtract((BigDecimal)r[4]).add((BigDecimal)r[5]).add((BigDecimal)r[6]);
            if(paid.signum()<0 || paid.compareTo(total)>0) throw new NghiepVuException("Dữ liệu tiền đã thu không hợp lệ; cần đối soát trước khi phát hành hóa đơn.");
            if(lineTotal.compareTo(total)!=0) throw new NghiepVuException("Tổng các khoản trên đơn không khớp tổng tiền. Cần kiểm tra dữ liệu trước khi phát hành hóa đơn.");
            Number exists=(Number)s.createNativeQuery("SELECT COUNT(*) FROM hoa_don WHERE id_dat_phong=:id").setParameter("id",idDatPhong).uniqueResult();
            if (exists.intValue()>0) throw new NghiepVuException("Đơn này đã có hóa đơn. Không phát hành trùng.");
            String code="HD"+String.format(java.util.Locale.ROOT,"%08d",idDatPhong);
            Number id=(Number)s.createNativeQuery("""
                INSERT INTO hoa_don(id_dat_phong,ma_hoa_don,tong_tien,da_thanh_toan,trang_thai,id_nhan_vien_phat_hanh,phat_hanh_luc)
                OUTPUT INSERTED.id_hoa_don VALUES(:dp,:ma,:tong,:da,CASE WHEN :da>=:tong THEN 'DA_THANH_TOAN' WHEN :da>0 THEN 'THANH_TOAN_MOT_PHAN' ELSE 'CHUA_THANH_TOAN' END,:nv,SYSDATETIME())
                """).setParameter("dp",idDatPhong).setParameter("ma",code).setParameter("tong",r[1]).setParameter("da",r[2]).setParameter("nv",idNhanVien).getSingleResult();
            long invoiceId=id.longValue();
            insertLine(s,invoiceId,"Tiền phòng",BigDecimal.ONE,(BigDecimal)r[3]);
            insertLine(s,invoiceId,"Giảm giá",BigDecimal.ONE,((BigDecimal)r[4]).negate());
            insertLine(s,invoiceId,"Phí dịch vụ",BigDecimal.ONE,(BigDecimal)r[5]);
            insertLine(s,invoiceId,"Thuế VAT",BigDecimal.ONE,(BigDecimal)r[6]);
        });
    }

    private static void insertLine(org.hibernate.Session s,long id,String name,BigDecimal qty,BigDecimal amount) {
        BigDecimal thanhTien = qty.multiply(amount).setScale(0, java.math.RoundingMode.HALF_UP);
        s.createNativeQuery("INSERT INTO hoa_don_chi_tiet(id_hoa_don,ten_hang_muc,so_luong,don_gia,thanh_tien) VALUES(:id,:ten,:sl,:dg,:tt)")
                .setParameter("id",id).setParameter("ten",name).setParameter("sl",qty).setParameter("dg",amount).setParameter("tt",thanhTien).executeUpdate();
    }
    private static String safe(String v){return v==null?"":v.trim();}
}
