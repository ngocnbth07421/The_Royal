package controller;

import entity.KhachHang;
import entity.DatPhong;
import entity.VaiTro;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import repository.DichVuRepository;
import repository.DanhGiaRepository;
import repository.KhachHangRepository;
import repository.LoaiPhongRepository;
import util.FlashMessage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

/**
 * Servlet phục vụ cổng thông tin khách hàng:
 * - {@code /khach-hang}: trang chủ hiển thị hạng phòng, dịch vụ nổi bật và đánh giá.
 * - {@code /khach-hang/thong-tin}: hồ sơ cá nhân, thẻ thành viên và lịch sử đặt phòng có lọc, phân trang.
 */
@WebServlet({"/khach-hang", "/khach-hang/thong-tin"})
public class CustomerPortalServlet extends HttpServlet {
    private static final int HISTORY_PAGE_SIZE = 10;
    private final LoaiPhongRepository loaiPhongRepository = new LoaiPhongRepository();
    private final DichVuRepository dichVuRepository = new DichVuRepository();

    /**
     * Hiển thị trang chủ khách hàng hoặc trang hồ sơ cá nhân kèm lịch sử đặt phòng.
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Cache-Control", "no-store, max-age=0");
        FlashMessage.nap(req);

        // Xác định phiên đăng nhập hiện tại có đúng vai trò khách hàng hay không.
        HttpSession session = req.getSession(false);
        Object current = session == null ? null : session.getAttribute("currentKhachHang");
        KhachHang customer = current instanceof KhachHang kh ? kh : null;
        Object currentRole = session == null ? null : session.getAttribute("currentRole");
        boolean isCustomer = customer != null && currentRole instanceof VaiTro role
                && "KHACH_HANG".equalsIgnoreCase(role.getMaVaiTro());
        if ("/khach-hang/thong-tin".equals(req.getServletPath())) {
            // Trang hồ sơ cá nhân chỉ dành cho khách hàng đã đăng nhập.
            if (!isCustomer) {
                resp.sendRedirect(req.getContextPath() + "/index.jsp");
                return;
            }
            KhachHangRepository customers = new KhachHangRepository();
            KhachHang profile = customers.getOne(customer.getId());
            if (profile == null) {
                resp.sendRedirect(req.getContextPath() + "/khach-hang");
                return;
            }
            req.setAttribute("customerProfile", profile);
            req.setAttribute("membershipCard", customers.layTheThanhVien(customer.getId()));
            List<DatPhong> history = customers.layLichSuDatPhong(customer.getId());
            String query = parameter(req, "q");
            String status = parameter(req, "trangThai");
            String dateFrom = parameter(req, "tuNgay");
            String dateTo = parameter(req, "denNgay");
            String dateField = "traPhong".equals(parameter(req, "theoNgay")) ? "traPhong" : "nhanPhong";
            LocalDate from = null;
            LocalDate to = null;
            String dateError = "";
            try {
                if (!dateFrom.isEmpty()) from = LocalDate.parse(dateFrom);
                if (!dateTo.isEmpty()) to = LocalDate.parse(dateTo);
                if (from != null && to != null && from.isAfter(to))
                    dateError = "Ngày kết thúc phải từ ngày bắt đầu trở đi.";
            } catch (DateTimeParseException ex) {
                dateError = "Ngày lọc không hợp lệ.";
            }
            final LocalDate startDate = from;
            final LocalDate endDate = to;
            final boolean filterDeparture = "traPhong".equals(dateField);
            final boolean validDates = dateError.isEmpty();
            String normalizedQuery = query.toLowerCase(Locale.ROOT);
            List<String> statuses = history.stream().map(DatPhong::getTrangThaiHienThi)
                    .filter(value -> value != null && !value.isBlank()).distinct().sorted().toList();
            if (!statuses.contains(status)) status = "";
            final String selectedStatus = status;
            // Lọc lịch sử đặt phòng theo mã đơn, trạng thái hiển thị và khoảng ngày nhận/trả.
            List<DatPhong> filtered = history.stream()
                    .filter(booking -> normalizedQuery.isEmpty() || (booking.getMaDatPhong() != null
                            && booking.getMaDatPhong().toLowerCase(Locale.ROOT).contains(normalizedQuery)))
                    .filter(booking -> selectedStatus.isEmpty() || selectedStatus.equals(booking.getTrangThaiHienThi()))
                    .filter(booking -> validDates && matchesDates(booking, filterDeparture, startDate, endDate))
                    .toList();
            // Phân trang danh sách đã lọc (mỗi trang HISTORY_PAGE_SIZE bản ghi) và tính dải nút trang hiển thị.
            int totalPages = Math.max(1, (filtered.size() + HISTORY_PAGE_SIZE - 1) / HISTORY_PAGE_SIZE);
            int page = Math.min(totalPages, pageNumber(req.getParameter("page")));
            int start = (page - 1) * HISTORY_PAGE_SIZE;
            req.setAttribute("bookings", filtered.subList(start, Math.min(start + HISTORY_PAGE_SIZE, filtered.size())));
            req.setAttribute("bookingStatuses", statuses);
            req.setAttribute("searchQuery", query);
            req.setAttribute("statusFilter", status);
            req.setAttribute("dateFrom", dateFrom);
            req.setAttribute("dateTo", dateTo);
            req.setAttribute("dateField", dateField);
            req.setAttribute("dateError", dateError);
            req.setAttribute("historyCount", filtered.size());
            req.setAttribute("currentPage", page);
            req.setAttribute("totalPages", totalPages);
            req.setAttribute("pageStart", Math.max(1, Math.min(page - 2, totalPages - 4)));
            req.setAttribute("pageEnd", Math.min(totalPages, Math.max(page + 2, 5)));
            req.getRequestDispatcher("/khach-hang/thong-tin.jsp").forward(req, resp);
            return;
        }
        // Trang chủ khách hàng công khai: nạp hạng phòng, tối đa 6 dịch vụ đang hoạt động và đánh giá nổi bật.
        req.setAttribute("roomGrades", loaiPhongRepository.getHangPhong());
        req.setAttribute("services", dichVuRepository.search(null, "Hoạt động").stream().limit(6).toList());
        req.setAttribute("featuredReviews", new DanhGiaRepository().getHomepageReviews());
        req.setAttribute("isCustomer", isCustomer);
        req.getRequestDispatcher("/khach-hang/index.jsp").forward(req, resp);
    }

    /**
     * Lấy tham số chuỗi an toàn từ request, cắt khoảng trắng và giới hạn tối đa 100 ký tự.
     */
    private static String parameter(HttpServletRequest req, String name) {
        String value = req.getParameter(name);
        if (value == null) return "";
        value = value.trim();
        return value.substring(0, Math.min(value.length(), 100));
    }

    /**
     * Kiểm tra một đơn đặt phòng có nằm trong khoảng ngày lọc (theo ngày nhận hoặc ngày trả) hay không.
     */
    private static boolean matchesDates(DatPhong booking, boolean departure, LocalDate from, LocalDate to) {
        if (from == null && to == null) return true;
        LocalDateTime time = departure ? booking.getThoiGianTraPhongHienThi() : booking.getThoiGianNhanPhongHienThi();
        if (time == null) return false;
        LocalDate date = time.toLocalDate();
        return (from == null || !date.isBefore(from)) && (to == null || !date.isAfter(to));
    }

    /**
     * Chuyển chuỗi tham số trang sang số nguyên dương, mặc định trả về trang 1 nếu không hợp lệ.
     */
    private static int pageNumber(String value) {
        try {
            return Math.max(1, Integer.parseInt(value));
        } catch (NumberFormatException ex) {
            return 1;
        }
    }
}
