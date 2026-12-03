package service;

import exception.NghiepVuException;
import util.TransactionHelper;
import java.util.List;

/** Membership tier eligibility requires BOTH completed-stay nights and net collected spend. */
public class ThanhVienService {
    private static final String CHI_TIEU_SQL = """
        WITH dem AS (
          SELECT id_khach_hang, SUM(so_dem) AS so_dem
          FROM dat_phong
          WHERE trang_thai = 'DA_TRA_PHONG'
          GROUP BY id_khach_hang
        ), thu_theo_khach AS (
          SELECT dp.id_khach_hang, SUM(tt.tien_thanh_toan) AS tong_thu
          FROM dat_phong dp
          JOIN thanh_toan tt ON tt.id_dat_phong = dp.id_dat_phong
          WHERE tt.trang_thai IN ('THANH_CONG','DA_HOAN')
          GROUP BY dp.id_khach_hang
        ), hoan_theo_khach AS (
          SELECT dp.id_khach_hang, SUM(ht.so_tien_hoan) AS tong_hoan
          FROM dat_phong dp
          JOIN thanh_toan tt ON tt.id_dat_phong = dp.id_dat_phong
          JOIN hoan_tien ht ON ht.id_thanh_toan = tt.id_thanh_toan
          WHERE ht.trang_thai = 'DA_HOAN'
          GROUP BY dp.id_khach_hang
        ), chi_tieu AS (
          SELECT kh.id_khach_hang,
                 COALESCE(d.so_dem, 0) AS so_dem,
                 CASE WHEN COALESCE(t.tong_thu, 0) - COALESCE(h.tong_hoan, 0) < 0 THEN 0
                      ELSE COALESCE(t.tong_thu, 0) - COALESCE(h.tong_hoan, 0) END AS tong_chi
          FROM khach_hang kh
          LEFT JOIN dem d ON d.id_khach_hang = kh.id_khach_hang
          LEFT JOIN thu_theo_khach t ON t.id_khach_hang = kh.id_khach_hang
          LEFT JOIN hoan_theo_khach h ON h.id_khach_hang = kh.id_khach_hang
        )
        """;

    public List<Object[]> danhSachDanhGia() {
        return TransactionHelper.chay(s -> s.createNativeQuery(CHI_TIEU_SQL + """
            , xep_hang AS (
              SELECT kh.id_khach_hang,kh.ho_ten,kh.so_dien_thoai,c.so_dem,c.tong_chi,
                     tv.id_the_thanh_vien,tv.ma_qr,htv.id_hang_thanh_vien,htv.ten_hang_thanh_vien,
                     (SELECT TOP 1 h.id_hang_thanh_vien FROM hang_thanh_vien h
                      WHERE h.so_dem_toi_thieu<=c.so_dem AND h.tong_chi_tieu_toi_thieu<=c.tong_chi
                      ORDER BY h.so_dem_toi_thieu DESC,h.tong_chi_tieu_toi_thieu DESC,h.id_hang_thanh_vien DESC) hang_du_dieu_kien
              FROM khach_hang kh JOIN chi_tieu c ON c.id_khach_hang=kh.id_khach_hang
              LEFT JOIN the_thanh_vien tv ON tv.id_khach_hang=kh.id_khach_hang
              LEFT JOIN hang_thanh_vien htv ON htv.id_hang_thanh_vien=tv.id_hang_thanh_vien
              WHERE kh.trang_thai='HOAT_DONG'
            )
            SELECT x.id_khach_hang,x.ho_ten,x.so_dien_thoai,x.so_dem,x.tong_chi,x.id_the_thanh_vien,x.ma_qr,
                   x.ten_hang_thanh_vien,hd.ten_hang_thanh_vien,x.hang_du_dieu_kien,
                   COALESCE(y.trang_thai,'CHUA_GUI') trang_thai_yeu_cau,y.id_yeu_cau,x.id_hang_thanh_vien current_tier_id
            FROM xep_hang x LEFT JOIN hang_thanh_vien hd ON hd.id_hang_thanh_vien=x.hang_du_dieu_kien
            OUTER APPLY (SELECT TOP 1 yc.trang_thai,yc.id_yeu_cau FROM yeu_cau_hang_thanh_vien yc
                         WHERE yc.id_khach_hang=x.id_khach_hang ORDER BY yc.id_yeu_cau DESC) y
            ORDER BY x.id_khach_hang
            """).list());
    }

    public void guiYeuCau(long idKhach, Long idNhanVien) {
        if(idNhanVien==null) throw new NghiepVuException("Không xác định nhân viên.");
        TransactionHelper.chayVoid(s->{
            Number eligible=(Number)s.createNativeQuery(CHI_TIEU_SQL + """
                SELECT COUNT(*) FROM chi_tieu c JOIN hang_thanh_vien h
                  ON h.so_dem_toi_thieu<=c.so_dem AND h.tong_chi_tieu_toi_thieu<=c.tong_chi
                WHERE c.id_khach_hang=:kh
                  AND NOT EXISTS(SELECT 1 FROM yeu_cau_hang_thanh_vien y WHERE y.id_khach_hang=:kh AND y.trang_thai='CHO_XAC_NHAN')
                  AND (NOT EXISTS(SELECT 1 FROM the_thanh_vien tv WHERE tv.id_khach_hang=:kh)
                       OR h.id_hang_thanh_vien>(SELECT tv.id_hang_thanh_vien FROM the_thanh_vien tv WHERE tv.id_khach_hang=:kh))
                """).setParameter("kh",idKhach).uniqueResult();
            if(((Number)eligible).intValue()==0) throw new NghiepVuException("Khách chưa đủ đồng thời điều kiện số đêm và tổng chi tiêu, hoặc đã có yêu cầu chờ xác nhận.");
            s.createNativeQuery("INSERT INTO yeu_cau_hang_thanh_vien(id_khach_hang,id_nhan_vien_gui,trang_thai,tao_luc) VALUES(:kh,:nv,'CHO_XAC_NHAN',SYSDATETIME())")
                    .setParameter("kh",idKhach).setParameter("nv",idNhanVien).executeUpdate();
        });
    }

    public void xacNhan(long idYeuCau,Long idNhanVien,boolean chapNhan,String ghiChu){
        if(idNhanVien==null) throw new NghiepVuException("Không xác định nhân viên xác nhận.");
        TransactionHelper.chayVoid(s->{
            List<Object[]> rows=s.createNativeQuery("SELECT id_khach_hang,trang_thai FROM yeu_cau_hang_thanh_vien WITH (UPDLOCK,ROWLOCK) WHERE id_yeu_cau=:id")
                    .setParameter("id",idYeuCau).list();
            if(rows.isEmpty()||!"CHO_XAC_NHAN".equals(rows.get(0)[1])) throw new NghiepVuException("Yêu cầu không tồn tại hoặc đã được xử lý.");
            long kh=((Number)rows.get(0)[0]).longValue();
            if(chapNhan){
                List<?> eligible=s.createNativeQuery(CHI_TIEU_SQL + """
                    SELECT TOP 1 h.id_hang_thanh_vien FROM chi_tieu c JOIN hang_thanh_vien h
                      ON h.so_dem_toi_thieu<=c.so_dem AND h.tong_chi_tieu_toi_thieu<=c.tong_chi
                    WHERE c.id_khach_hang=:kh
                    ORDER BY h.so_dem_toi_thieu DESC,h.tong_chi_tieu_toi_thieu DESC,h.id_hang_thanh_vien DESC
                    """).setParameter("kh",kh).list();
                if(eligible.isEmpty()) throw new NghiepVuException("Khách không còn đủ điều kiện nâng hạng tại thời điểm xác nhận.");
                long tier=((Number)eligible.get(0)).longValue();
                Number card=(Number)s.createNativeQuery("SELECT COUNT(*) FROM the_thanh_vien WHERE id_khach_hang=:kh").setParameter("kh",kh).uniqueResult();
                if(card.intValue()==0) s.createNativeQuery("INSERT INTO the_thanh_vien(id_khach_hang,id_hang_thanh_vien,ma_qr,trang_thai,so_du,kich_hoat_luc) VALUES(:kh,:hang,CONVERT(varchar(36),NEWID()),'HOAT_DONG',0,SYSDATETIME())")
                        .setParameter("kh",kh).setParameter("hang",tier).executeUpdate();
                else {
                    Number current=(Number)s.createNativeQuery("SELECT id_hang_thanh_vien FROM the_thanh_vien WHERE id_khach_hang=:kh").setParameter("kh",kh).uniqueResult();
                    if(tier<=current.longValue()) throw new NghiepVuException("Khách không đạt hạng cao hơn hạng hiện tại.");
                    s.createNativeQuery("UPDATE the_thanh_vien SET id_hang_thanh_vien=:hang,trang_thai='HOAT_DONG' WHERE id_khach_hang=:kh")
                            .setParameter("hang",tier).setParameter("kh",kh).executeUpdate();
                }
            }
            s.createNativeQuery("UPDATE yeu_cau_hang_thanh_vien SET trang_thai=:tt,id_nhan_vien_xac_nhan=:nv,xac_nhan_luc=SYSDATETIME(),ghi_chu=:gc WHERE id_yeu_cau=:id")
                    .setParameter("tt",chapNhan?"DA_XAC_NHAN":"TU_CHOI").setParameter("nv",idNhanVien).setParameter("gc",ghiChu==null?"":ghiChu.trim()).setParameter("id",idYeuCau).executeUpdate();
        });
    }
}
