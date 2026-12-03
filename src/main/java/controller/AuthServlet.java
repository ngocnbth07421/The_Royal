package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import service.AuthService;
import java.io.IOException;

@WebServlet(urlPatterns = {"/login", "/logout"})
public class AuthServlet extends HttpServlet {
    private final AuthService service = new AuthService();
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("/logout".equals(req.getServletPath())) { resp.sendRedirect(req.getContextPath()+"/dat-phong"); return; }
        req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if ("/logout".equals(req.getServletPath())) { HttpSession current=req.getSession(false); if(current!=null) current.invalidate(); resp.sendRedirect(req.getContextPath()+"/login"); return; }
        String username = req.getParameter("username");
        char[] password = req.getParameter("password") == null ? new char[0] : req.getParameter("password").toCharArray();
        try {
            AuthService.NhanVienDangNhap nv = service.dangNhap(username, password);
            java.util.Arrays.fill(password, '\0');
            if (nv == null) { req.setAttribute("loi", "Thông tin đăng nhập không đúng, tài khoản bị khóa hoặc nhân viên đã ngừng hoạt động."); doGet(req, resp); return; }
            HttpSession old = req.getSession(false); if (old != null) old.invalidate();
            HttpSession session = req.getSession(true);
            session.setAttribute("idNhanVien", nv.id());
            session.setAttribute("maNhanVien", nv.ma());
            session.setAttribute("hoTenNhanVien", nv.hoTen());
            session.setAttribute("maVaiTro", nv.vaiTro());
            session.setMaxInactiveInterval(30 * 60);
            resp.sendRedirect(req.getContextPath()+"/dat-phong");
        } catch (RuntimeException ex) {
            java.util.Arrays.fill(password, '\0');
            req.setAttribute("loi", "Không thể đăng nhập do lỗi hệ thống. Kiểm tra cấu hình database."); doGet(req, resp);
        }
    }
}
