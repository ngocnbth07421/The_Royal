package security;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Set;

@WebFilter("/*")
public class SecurityFilter implements Filter {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Set<String> PUBLIC_PREFIX = Set.of("/css/", "/js/", "/assets/", "/favicon.ico");
    @Override public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getRequestURI().substring(req.getContextPath().length());
        HttpSession session = req.getSession(true);
        String token = (String) session.getAttribute("csrfToken");
        if (token == null) { byte[] bytes = new byte[32]; RANDOM.nextBytes(bytes); token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes); session.setAttribute("csrfToken", token); }
        if ("POST".equalsIgnoreCase(req.getMethod())) {
            String sent = req.getParameter("_csrf");
            if (sent == null || !constantTimeEquals(token, sent)) { resp.sendError(403, "CSRF token không hợp lệ hoặc phiên đã hết hạn."); return; }
        }
        if (path.equals("/login") || path.equals("/logout") || path.equals("/") || path.equals("/index.jsp")
                || path.equals("/index.html") || path.startsWith("/trang-chu/") || PUBLIC_PREFIX.stream().anyMatch(path::startsWith)) {
            chain.doFilter(request, response); return;
        }
        if (session.getAttribute("idNhanVien") == null) { resp.sendRedirect(req.getContextPath()+"/login"); return; }
        String role = String.valueOf(session.getAttribute("maVaiTro"));
        if (!allowed(path, role)) { resp.sendError(403, "Tài khoản không có quyền truy cập chức năng này."); return; }
        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.setHeader("X-Frame-Options", "DENY");
        resp.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        chain.doFilter(request, response);
    }
    private static boolean allowed(String path, String role) {
        if ("ADMIN".equals(role) || "QUAN_LY".equals(role)) return true;
        if ("LE_TAN".equals(role)) return path.startsWith("/dat-phong") || path.startsWith("/thanh-toan") || path.startsWith("/ma-giam-gia") || path.startsWith("/hoa-don") || path.startsWith("/thanh-vien") || path.startsWith("/loai-phong") || path.startsWith("/tien-nghi");
        if ("KE_TOAN".equals(role)) return path.startsWith("/thanh-toan") || path.startsWith("/hoa-don") || path.startsWith("/thanh-vien");
        return false;
    }
    private static boolean constantTimeEquals(String a, String b) {
        if (a == null || b == null) return false;
        int diff = a.length() ^ b.length(); int n = Math.max(a.length(), b.length());
        for (int i=0;i<n;i++) diff |= (i<a.length()?a.charAt(i):0) ^ (i<b.length()?b.charAt(i):0);
        return diff == 0;
    }
}
