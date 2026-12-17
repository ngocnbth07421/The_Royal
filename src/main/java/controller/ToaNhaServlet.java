package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import repository.ToaNhaRepository;

import java.io.IOException;

/**
 * Servlet xử lý các đường dẫn liên quan đến tòa nhà; hiện nạp danh sách tòa nhà
 * và chuyển tiếp sang màn hình quản lý phòng.
 */
@WebServlet(name = "controller.ToaNhaServlet", value = {
        "/toa-nha/view",
        "/toa-nha/detail",
        "/toa-nha/delete",
        "/toa-nha/view-update",
        "/toa-nha/update",
        "/toa-nha/add"
})
public class ToaNhaServlet extends HttpServlet {
    private final ToaNhaRepository toaNhaRepository = new ToaNhaRepository();

    /** Nạp toàn bộ danh sách tòa nhà và chuyển tiếp tới trang hiển thị quản lý phòng. */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        req.setAttribute("listToaNha", toaNhaRepository.getAll());
        req.getRequestDispatcher("/quan-ly-phong/view.jsp").forward(req, resp);
    }
}
