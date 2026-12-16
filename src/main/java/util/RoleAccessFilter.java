package util;

import entity.NguoiDung;
import entity.VaiTro;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Set;

/** Central URL allowlist for the role-based hotel menus. */
public class RoleAccessFilter implements Filter {
    private static final Set<String> PUBLIC_AUTH = Set.of(
            "/login", "/logout", "/dang-ky", "/quen-mat-khau", "/dat-lai-mat-khau",
            "/xac-thuc-email", "/xac-nhan-ma", "/sua-thong-tin", "/doi-mat-khau");

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getServletPath();
        String method = req.getMethod();
        if (isPublicRoomRoute(path, method)) {
            String role = roleCode(req);
            if (role == null || "KHACH_HANG".equals(role)) {
                String target = req.getContextPath() + "/phong-nghi";
                if ("/quan-ly-phong/detail".equals(path)) {
                    String id = req.getParameter("id");
                    if (id != null && id.matches("[0-9]+")) target += "/chi-tiet?id=" + id;
                }
                resp.sendRedirect(target);
                return;
            }
        }
        if (isStatic(path) || "/index.jsp".equals(path) || "/dieu-khoan-dat-phong.jsp".equals(path)
                || PUBLIC_AUTH.contains(path) || path.startsWith("/vnpay/return")
                || path.startsWith("/vnpay/ipn") || "/khach-hang".equals(path)
                || isPublicRoomRoute(path, method)
                || ("GET".equalsIgnoreCase(method) && ("/phong-nghi".equals(path) || "/phong-nghi/chi-tiet".equals(path)))
                || ("/dat-phong".equals(path) && "GET".equalsIgnoreCase(method)
                    && ("timPhong".equals(req.getParameter("action"))
                        || "formDat".equals(req.getParameter("action"))))) {
            chain.doFilter(request, response);
            return;
        }

        String role = roleCode(req);
        if (role == null) {
            resp.sendRedirect(req.getContextPath() + "/khach-hang");
            return;
        }
        if ("ADMIN".equals(role) || "QUAN_LY".equals(role)) {
            chain.doFilter(request, response);
            return;
        }
        boolean allowed = switch (role) {
            case "KHACH_HANG" -> customerAllowed(path, method);
            case "LE_TAN" -> receptionistAllowed(path);
            case "BUONG_PHONG" -> housekeepingAllowed(path, method);
            case "KE_TOAN" -> accountantAllowed(path, method);
            default -> false;
        };
        if (!allowed) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Tài khoản không có quyền truy cập chức năng này.");
            return;
        }
        chain.doFilter(request, response);
    }

    private static boolean isStatic(String path) {
        return path == null || path.isEmpty() || path.equals("/") || path.startsWith("/assets/")
                || path.startsWith("/css/") || path.startsWith("/js/") || path.startsWith("/fonts/")
                || path.startsWith("/images/") || path.startsWith("/webjars/")
                || path.equals("/favicon.ico") || path.equals("/error.jsp");
    }

    private static boolean isPublicRoomRoute(String path, String method) {
        if (!"GET".equalsIgnoreCase(method)) return false;
        return "/quan-ly-phong/view".equals(path) || "/quan-ly-phong/detail".equals(path);
    }

    private static String roleCode(HttpServletRequest req) {
        Object value = req.getSession(false) == null ? null : req.getSession(false).getAttribute("currentRole");
        if (!(value instanceof VaiTro)) {
            Object user = req.getSession(false) == null ? null : req.getSession(false).getAttribute("currentNguoiDung");
            if (user instanceof NguoiDung nd) value = nd.getVaiTro();
        }
        if (value instanceof VaiTro role && role.getMaVaiTro() != null)
            return role.getMaVaiTro().trim().toUpperCase(java.util.Locale.ROOT);
        return null;
    }

    private static boolean customerAllowed(String path, String method) {
        return "/dat-phong".equals(path) || "/hoa-don".equals(path)
                || "/khach-hang".equals(path) || "/khach-hang/thong-tin".equals(path) && "GET".equalsIgnoreCase(method)
                || "/sua-thong-tin".equals(path)
                || "/doi-mat-khau".equals(path) || "/vnpay/create".equals(path)
                || isPublicRoomRoute(path, method);
    }

    private static boolean receptionistAllowed(String path) {
        return path.startsWith("/trang-chu") || path.startsWith("/so-do-phong")
                || roomReadOnlyRoute(path)
                || path.startsWith("/dat-phong")
                || path.startsWith("/quan-ly-khach-hang") || path.startsWith("/thanh-toan")
                || path.startsWith("/hoa-don") || path.startsWith("/ma-giam-gia")
                || path.startsWith("/quan-ly-dich-vu") || path.startsWith("/quan-ly-danh-gia");
    }

    private static boolean housekeepingAllowed(String path, String method) {
        if ("/dat-phong".equals(path)) return "GET".equalsIgnoreCase(method);
        return path.startsWith("/trang-chu") || roomReadOnlyRoute(path)
                || path.startsWith("/quan-ly-phong/tien-nghi")
                || path.startsWith("/quan-ly-nhiem-vu-don-phong") || path.startsWith("/tien-nghi")
                || path.startsWith("/quan-ly-dich-vu");
    }

    private static boolean accountantAllowed(String path, String method) {
        if ("/dat-phong".equals(path)) return "GET".equalsIgnoreCase(method);
        return path.startsWith("/trang-chu") || path.startsWith("/quan-ly-khach-hang")
                || path.startsWith("/hoa-don") || path.startsWith("/thanh-toan")
                || path.startsWith("/quan-ly-tai-chinh") || path.startsWith("/ma-giam-gia");
    }

    private static boolean roomReadOnlyRoute(String path) {
        return "/quan-ly-phong/view".equals(path) || "/quan-ly-phong/detail".equals(path);
    }
}
