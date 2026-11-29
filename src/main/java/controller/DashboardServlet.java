package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import repository.DashboardRepository;

import java.io.IOException;
import java.util.Map;

@WebServlet("/trang-chu")
public class DashboardServlet extends HttpServlet {
    private final DashboardRepository dashboardRepository = new DashboardRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("currentUser") == null) {
            resp.sendRedirect(req.getContextPath() + "/index.jsp?msg=require_login");
            return;
        }

        Map<String, Object> stats = dashboardRepository.loadStatistics();
        for (Map.Entry<String, Object> entry : stats.entrySet()) {
            req.setAttribute(entry.getKey(), entry.getValue());
        }
        req.setAttribute("tieuDe", "Tổng quan");
        req.setAttribute("menu", "dashboard");
        req.getRequestDispatcher("/trang-chu/dashboard.jsp").forward(req, resp);
    }
}
