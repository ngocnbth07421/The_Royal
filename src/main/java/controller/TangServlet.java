package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import repository.TangRepository;

import java.io.IOException;

/**
 * Servlet xử lý các đường dẫn liên quan đến tầng; hiện nạp danh sách tầng
 * và chuyển tiếp sang màn hình quản lý phòng.
 */
@WebServlet(name = "controller.TangServlet", value = {
        "/tang/view",
        "/tang/detail",
        "/tang/delete",
        "/tang/view-update",
        "/tang/update",
        "/tang/add"
})
public class TangServlet extends HttpServlet {
    private static final String VIEW = "/quan-ly-phong/";
    private final TangRepository tangRepository = new TangRepository();

    /** Nạp toàn bộ danh sách tầng và chuyển tiếp tới trang hiển thị quản lý phòng. */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
resp.setCharacterEncoding("UTF-8");
        req.setAttribute("listTang", tangRepository.getAll());
        req.getRequestDispatcher(VIEW + "view.jsp").forward(req, resp);
    }
}
