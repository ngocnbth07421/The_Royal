package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import repository.DashboardRepository;
import util.RevenueExcelExporter;
import entity.NguoiDung;
import entity.VaiTro;

import java.io.IOException;
import java.time.LocalDate;
import java.time.Year;
import java.util.Map;

@WebServlet("/trang-chu")
public class DashboardServlet extends HttpServlet {
    private final DashboardRepository dashboardRepository = new DashboardRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false);
        Object account = session == null ? null : session.getAttribute("currentNguoiDung");
        Object roleValue = session == null ? null : session.getAttribute("currentRole");
        String roleCode = roleValue instanceof VaiTro role ? role.getMaVaiTro() :
                account instanceof NguoiDung user && user.getVaiTro() != null ? user.getVaiTro().getMaVaiTro() : null;
        if (!(account instanceof NguoiDung) || roleCode == null || "KHACH_HANG".equalsIgnoreCase(roleCode)) {
            resp.sendRedirect(req.getContextPath() + "/index.jsp?msg=require_login");
            return;
        }

        String period = req.getParameter("period");
        if (!"day".equals(period) && !"month".equals(period) && !"quarter".equals(period) && !"year".equals(period)) period = "month";
        int year = parseInt(req.getParameter("year"), Year.now().getValue());
        int month = parseInt(req.getParameter("month"), LocalDate.now().getMonthValue());
        if (year < 2000 || year > 2200) year = Year.now().getValue();
        if (month < 1 || month > 12) month = LocalDate.now().getMonthValue();

        Map<String, Object> stats = dashboardRepository.loadStatistics();
        Map<String, Object> revenueReport = dashboardRepository.loadRevenueReport(period, year, month);
        String periodLabel = switch (period) {
            case "day" -> "Theo ngày";
            case "quarter" -> "Theo quý";
            case "year" -> "Theo năm";
            default -> "Theo tháng";
        };
        String rangeLabel = switch (period) {
            case "day" -> String.format("%02d/%d", month, year);
            case "year" -> revenueReport.get("reportYearMin") + "–" + revenueReport.get("reportYearMax");
            default -> String.valueOf(year);
        };
        if ("exportRevenue".equals(req.getParameter("action"))) {
            RevenueExcelExporter.export(resp, stats, revenueReport, periodLabel, rangeLabel);
            return;
        }
        for (Map.Entry<String, Object> entry : stats.entrySet()) {
            req.setAttribute(entry.getKey(), entry.getValue());
        }
        for (Map.Entry<String, Object> entry : revenueReport.entrySet()) {
            req.setAttribute(entry.getKey(), entry.getValue());
        }
        req.setAttribute("period", period);
        req.setAttribute("selectedYear", year);
        req.setAttribute("selectedMonth", month);
        req.setAttribute("periodLabel", periodLabel);
        req.setAttribute("rangeLabel", rangeLabel);
        req.setAttribute("tieuDe", "Tổng quan");
        req.setAttribute("menu", "dashboard");
        req.getRequestDispatcher("/trang-chu/dashboard.jsp").forward(req, resp);
    }

    private int parseInt(String value, int fallback) {
        try { return value == null ? fallback : Integer.parseInt(value); }
        catch (NumberFormatException ignored) { return fallback; }
    }
}
