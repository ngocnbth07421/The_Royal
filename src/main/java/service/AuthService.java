package service;

import security.PasswordUtil;
import util.TransactionHelper;
import java.util.List;

public class AuthService {
    public record NhanVienDangNhap(Long id, String ma, String hoTen, String vaiTro) {}

    public NhanVienDangNhap dangNhap(String username, char[] password) {
        if (username == null || username.isBlank() || password == null || password.length == 0) return null;
        return TransactionHelper.chay(s -> {
            List<Object[]> rows = s.createNativeQuery("""
                SELECT TOP 1 nv.id_nhan_vien,nv.ma_nhan_vien,nv.ho_ten,vt.ma_vai_tro,tk.password_hash,
                       tk.trang_thai,tk.khoa_den
                FROM tai_khoan_nhan_vien tk
                JOIN nhan_vien nv ON nv.id_nhan_vien=tk.id_nhan_vien
                JOIN vai_tro vt ON vt.id_vai_tro=nv.id_vai_tro
                WHERE tk.ten_dang_nhap=:u AND nv.trang_thai='HOAT_DONG'
                """).setParameter("u", username.trim()).list();
            if (rows.isEmpty()) return null;
            Object[] r = rows.get(0);
            boolean locked = false;
            if (r[6] instanceof java.sql.Timestamp ts) locked = ts.toInstant().isAfter(java.time.Instant.now());
            else if (r[6] instanceof java.time.LocalDateTime ldt) locked = ldt.isAfter(java.time.LocalDateTime.now());
            if (!"HOAT_DONG".equals(r[5]) || locked) return null;
            boolean valid = PasswordUtil.verify(password, (String) r[4]);
            if (!valid) {
                s.createNativeQuery("UPDATE tai_khoan_nhan_vien SET so_lan_sai=so_lan_sai+1, khoa_den=CASE WHEN so_lan_sai+1>=5 THEN DATEADD(MINUTE,15,SYSDATETIME()) ELSE khoa_den END WHERE ten_dang_nhap=:u")
                        .setParameter("u", username.trim()).executeUpdate();
                return null;
            }
            s.createNativeQuery("UPDATE tai_khoan_nhan_vien SET so_lan_sai=0,khoa_den=NULL,dang_nhap_cuoi=SYSDATETIME() WHERE ten_dang_nhap=:u")
                    .setParameter("u", username.trim()).executeUpdate();
            return new NhanVienDangNhap(((Number)r[0]).longValue(), (String)r[1], (String)r[2], (String)r[3]);
        });
    }
}
