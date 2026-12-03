package util;

import security.PasswordUtil;
import javax.swing.*;
import java.awt.GraphicsEnvironment;
import java.io.Console;
import java.util.Arrays;

/** One-time account bootstrap. Program args: employeeCode username. */
public final class TaoTaiKhoanNhanVien {
    public static void main(String[] args) {
        if (args.length != 2) throw new IllegalArgumentException("Cú pháp: <maNhanVien> <tenDangNhap>");
        String ma = args[0].trim(), username = args[1].trim();
        if (username.length() < 4 || username.length() > 50) throw new IllegalArgumentException("Tên đăng nhập phải từ 4 đến 50 ký tự.");
        char[] password;
        Console console = System.console();
        if (console != null) password = console.readPassword("Nhập mật khẩu (ít nhất 10 ký tự): ");
        else if (!GraphicsEnvironment.isHeadless()) {
            JPasswordField field = new JPasswordField(24);
            int result = JOptionPane.showConfirmDialog(null, field, "Nhập mật khẩu (ít nhất 10 ký tự)", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) throw new IllegalStateException("Đã hủy tạo tài khoản.");
            password = field.getPassword();
        } else throw new IllegalStateException("Không có console tương tác để nhập mật khẩu an toàn.");
        if (password == null || password.length < 10) { if(password!=null) Arrays.fill(password,'\0'); throw new IllegalArgumentException("Mật khẩu phải có ít nhất 10 ký tự."); }
        String hash;
        try { hash = PasswordUtil.hash(password); }
        finally { Arrays.fill(password, '\0'); }
        TransactionHelper.chayVoid(s -> {
            Number n = (Number)s.createNativeQuery("SELECT COUNT(*) FROM nhan_vien WHERE ma_nhan_vien=:ma AND trang_thai='HOAT_DONG'").setParameter("ma",ma).uniqueResult();
            if (n.intValue()!=1) throw new IllegalArgumentException("Không tìm thấy nhân viên đang hoạt động.");
            s.createNativeQuery("INSERT INTO tai_khoan_nhan_vien(id_nhan_vien,ten_dang_nhap,password_hash) SELECT id_nhan_vien,:u,:p FROM nhan_vien WHERE ma_nhan_vien=:ma")
                    .setParameter("u",username).setParameter("p",hash).setParameter("ma",ma).executeUpdate();
        });
        System.out.println("Đã tạo tài khoản cho " + ma);
    }
}
