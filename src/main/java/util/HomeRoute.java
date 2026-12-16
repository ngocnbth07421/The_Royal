package util;

import entity.KhachHang;
import entity.NguoiDung;
import entity.VaiTro;
import jakarta.servlet.http.HttpSession;

/** Resolves only application-owned home routes for error navigation. */
public final class HomeRoute {
    private HomeRoute() {}

    public static String forSession(HttpSession session) {
        if (session == null) return "/khach-hang";
        try {
            Object role = session.getAttribute("currentRole");
            if (!(role instanceof VaiTro)) {
                Object account = session.getAttribute("currentNguoiDung");
                if (account instanceof NguoiDung user) role = user.getVaiTro();
            }
            if (role instanceof VaiTro vaiTro && vaiTro.getMaVaiTro() != null) {
                return "KHACH_HANG".equalsIgnoreCase(vaiTro.getMaVaiTro().trim())
                        ? "/khach-hang" : "/trang-chu";
            }
            if (session.getAttribute("currentKhachHang") instanceof KhachHang) return "/khach-hang";
            if (session.getAttribute("currentUser") != null || session.getAttribute("currentNguoiDung") != null)
                return "/trang-chu";
        } catch (IllegalStateException ignored) {
            // The session may have expired during error handling.
        }
        return "/khach-hang";
    }
}
