package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import repository.VaiTroRepository;

import java.io.IOException;

/**
 * Servlet xử lý các đường dẫn liên quan đến vai trò; hiện nạp danh sách vai trò
 * và chuyển tiếp sang màn hình quản lý nhân viên.
 */
@WebServlet(name = "controller.VaiTroServlet", value = {
        "/vai-tro/view",
        "/vai-tro/detail",
        "/vai-tro/delete",
        "/vai-tro/view-update",
        "/vai-tro/update",
        "/vai-tro/add"
})
public class VaiTroServlet extends HttpServlet {
    private final VaiTroRepository vaiTroRepository = new VaiTroRepository();

    /** Nạp toàn bộ danh sách vai trò và chuyển tiếp tới trang quản lý nhân viên. */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        req.setAttribute("listVaiTro", vaiTroRepository.getAll());
        req.getRequestDispatcher("/quan-ly-nhan-vien/view.jsp").forward(req, resp);
    }
}
