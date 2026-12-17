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
import java.util.List;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Servlet trang tổng quan quản trị ({@code /trang-chu}): hiển thị chỉ số vận hành,
 * báo cáo doanh thu theo kỳ và vị trí phòng, biểu đồ phân bổ đặt phòng/dịch vụ và xuất báo cáo Excel.
 */
@WebServlet("/trang-chu")
public class DashboardServlet extends HttpServlet {
    private final DashboardRepository dashboardRepository = new DashboardRepository();

    /**
     * Nạp dữ liệu thống kê tổng quan theo bộ lọc thời gian và khu vực phòng;
     * nếu {@code action=exportRevenue} thì xuất trực tiếp file Excel doanh thu.
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        // Chỉ cho phép tài khoản nội bộ (khác vai trò KHACH_HANG) truy cập trang tổng quan.
        HttpSession session = req.getSession(false);
        Object account = session == null ? null : session.getAttribute("currentNguoiDung");
        Object roleValue = session == null ? null : session.getAttribute("currentRole");
        String roleCode = roleValue instanceof VaiTro role ? role.getMaVaiTro() :
                account instanceof NguoiDung user && user.getVaiTro() != null ? user.getVaiTro().getMaVaiTro() : null;
        if (!(account instanceof NguoiDung) || roleCode == null || "KHACH_HANG".equalsIgnoreCase(roleCode)) {
            resp.sendRedirect(req.getContextPath() + "/index.jsp?msg=require_login");
            return;
        }

        // Chuẩn hóa kỳ báo cáo và kiểm tra tính hợp lệ của năm, tháng, khoảng ngày tùy chọn.
        String period = req.getParameter("period");
        if (!"day".equals(period) && !"month".equals(period) && !"quarter".equals(period) && !"year".equals(period) && !"range".equals(period)) period = "month";
        int year = parseInt(req.getParameter("year"), Year.now().getValue());
        int month = parseInt(req.getParameter("month"), LocalDate.now().getMonthValue());
        if (year < 2000 || year > 2200) year = Year.now().getValue();
        if (month < 1 || month > 12) month = LocalDate.now().getMonthValue();

        Long towerId = parseLong(req.getParameter("towerId"));
        Long floorId = parseLong(req.getParameter("floorId"));
        Long roomId = parseLong(req.getParameter("roomId"));
        LocalDate startDate = "range".equals(period) ? parseDate(req.getParameter("startDate")) : null;
        LocalDate endDate = "range".equals(period) ? parseDate(req.getParameter("endDate")) : null;
        String rangeError = null;
        if ("range".equals(period) && (startDate == null || endDate == null)) {
            rangeError = "Chọn đầy đủ ngày bắt đầu và ngày kết thúc để xem doanh thu theo khoảng thời gian.";
        } else if ("range".equals(period) && endDate.isBefore(startDate)) {
            rangeError = "Ngày kết thúc phải bằng hoặc sau ngày bắt đầu.";
        }
        Map<String, Object> stats = dashboardRepository.loadStatistics();
        Map<String, Object> revenueReport = dashboardRepository.loadRevenueReport(period, year, month, towerId, floorId, roomId, startDate, endDate);
        String periodLabel = switch (period) {
            case "day" -> "Theo ngày";
            case "quarter" -> "Theo quý";
            case "year" -> "Theo năm";
            case "range" -> "Theo khoảng ngày";
            default -> "Theo tháng";
        };
        String rangeLabel = switch (period) {
            case "day" -> String.format("%02d/%d", month, year);
            case "year" -> revenueReport.get("reportYearMin") + "–" + revenueReport.get("reportYearMax");
            case "range" -> startDate == null || endDate == null ? "Chưa chọn khoảng ngày"
                    : startDate.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")) + " – "
                    + endDate.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            default -> String.valueOf(year);
        };
        // Nếu người dùng yêu cầu xuất báo cáo thì trả thẳng file Excel thay vì render JSP.
        if ("exportRevenue".equals(req.getParameter("action"))) {
            RevenueExcelExporter.export(resp, stats, revenueReport, periodLabel, rangeLabel);
            return;
        }
        Map<String, Object> distributions = dashboardRepository.loadBookingDistributions(
                period, year, month, towerId, floorId, roomId, startDate, endDate);
        String chartRangeLabel = "year".equals(period) ? "Toàn bộ thời gian" : periodLabel + " · " + rangeLabel;
        req.setAttribute("chartRangeLabel", chartRangeLabel);
        req.setAttribute("bookingCharts", List.of(
                Map.of("title", "Loại phòng đã đặt", "unit", "lượt đặt phòng", "data", distributions.get("roomDistribution")),
                Map.of("title", "Dịch vụ đã đặt", "unit", "số lượng dịch vụ", "data", distributions.get("serviceDistribution"))));
        for (Map.Entry<String, Object> entry : stats.entrySet()) {
            req.setAttribute(entry.getKey(), entry.getValue());
        }
        for (Map.Entry<String, Object> entry : revenueReport.entrySet()) {
            req.setAttribute(entry.getKey(), entry.getValue());
        }
        req.setAttribute("period", period);
        req.setAttribute("selectedYear", year);
        req.setAttribute("selectedMonth", month);
        req.setAttribute("selectedTowerId", towerId);
        req.setAttribute("selectedFloorId", floorId);
        req.setAttribute("selectedRoomId", roomId);
        req.setAttribute("startDate", req.getParameter("startDate"));
        req.setAttribute("endDate", req.getParameter("endDate"));
        req.setAttribute("rangeError", rangeError);
        // Gom danh sách tòa nhà, tầng và phòng từ kết quả phẳng để phục vụ bộ lọc liên cấp trên giao diện.
        List<Object[]> locationRows = dashboardRepository.loadRoomFilterRows();
        Map<Long, Map<String, Object>> buildingOptions = new LinkedHashMap<>();
        Map<Long, Map<String, Object>> floorOptions = new LinkedHashMap<>();
        List<Map<String, Object>> roomOptions = new ArrayList<>();
        for (Object[] row : locationRows) {
            Long currentTowerId = ((Number) row[0]).longValue();
            Long currentFloorId = ((Number) row[2]).longValue();
            buildingOptions.putIfAbsent(currentTowerId, Map.of("id", currentTowerId, "name", row[1]));
            floorOptions.putIfAbsent(currentFloorId, Map.of("id", currentFloorId, "towerId", currentTowerId, "number", row[3]));
            roomOptions.add(Map.of("id", ((Number) row[4]).longValue(), "towerId", currentTowerId,
                    "floorId", currentFloorId, "code", row[5]));
        }
        req.setAttribute("buildings", new ArrayList<>(buildingOptions.values()));
        req.setAttribute("floors", new ArrayList<>(floorOptions.values()));
        req.setAttribute("rooms", roomOptions);
        req.setAttribute("periodLabel", periodLabel);
        req.setAttribute("rangeLabel", rangeLabel);
        req.setAttribute("tieuDe", "Tổng quan");
        req.setAttribute("menu", "dashboard");
        req.getRequestDispatcher("/trang-chu/dashboard.jsp").forward(req, resp);
    }

    /** Chuyển chuỗi sang số nguyên, trả về giá trị mặc định nếu null hoặc sai định dạng. */
    private int parseInt(String value, int fallback) {
        try { return value == null ? fallback : Integer.parseInt(value); }
        catch (NumberFormatException ignored) { return fallback; }
    }

    /** Chuyển chuỗi sang {@link Long}, trả về {@code null} nếu rỗng hoặc không hợp lệ. */
    private Long parseLong(String value) {
        try { return value == null || value.isBlank() ? null : Long.valueOf(value); }
        catch (NumberFormatException ignored) { return null; }
    }

    /** Chuyển chuỗi ISO (yyyy-MM-dd) sang {@link LocalDate}, trả về {@code null} nếu không hợp lệ. */
    private LocalDate parseDate(String value) {
        try { return value == null || value.isBlank() ? null : LocalDate.parse(value); }
        catch (java.time.format.DateTimeParseException ignored) { return null; }
    }
}
