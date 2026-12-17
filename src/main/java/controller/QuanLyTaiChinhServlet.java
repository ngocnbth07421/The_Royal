package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import repository.QuanLyTaiChinhRepository;
import repository.NhanVienRepository;
import util.FlashMessage;
import util.RequestUtil;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Servlet quản lý tài chính khách sạn (chỉ dành cho ADMIN, QUAN_LY, KE_TOAN):
 * báo cáo tổng quan doanh thu/chi phí (/quan-ly-tai-chinh),
 * sổ thu chi thủ công (/quan-ly-tai-chinh/so-thu-chi)
 * và quản lý/tổng kết bảng lương (/quan-ly-tai-chinh/bang-luong).
 */
@WebServlet(urlPatterns = {"/quan-ly-tai-chinh", "/quan-ly-tai-chinh/so-thu-chi", "/quan-ly-tai-chinh/bang-luong"})
public class QuanLyTaiChinhServlet extends HttpServlet {
    private static final LocalDate MIN_REPORT_DATE = LocalDate.of(2026, 1, 1);
    private static final ZoneId HOTEL_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private final QuanLyTaiChinhRepository repository = new QuanLyTaiChinhRepository();

    /** Kiểm tra quyền truy cập phân hệ tài chính (ADMIN, QUAN_LY, KE_TOAN). */
    private boolean allowed(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Object role = req.getSession(false) == null ? null : req.getSession(false).getAttribute("currentRole");
        String code = role instanceof entity.VaiTro r ? r.getMaVaiTro() : "";
        if ("ADMIN".equalsIgnoreCase(code) || "QUAN_LY".equalsIgnoreCase(code) || "KE_TOAN".equalsIgnoreCase(code)) return true;
        resp.sendRedirect(req.getContextPath() + "/");
        return false;
    }

    /** Điều phối hiển thị 3 màn hình: sổ thu chi, bảng lương và báo cáo tài chính tổng hợp. */
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!allowed(req, resp)) return;
        FlashMessage.nap(req);
        if ("/quan-ly-tai-chinh/so-thu-chi".equals(req.getServletPath())) {
            ReportPeriod ledgerPeriod;
            try {
                ledgerPeriod = parsePeriod(req);
            } catch (java.time.DateTimeException | IllegalArgumentException e) {
                FlashMessage.loi(req, "Khoảng thời gian không hợp lệ. Đã hiển thị toàn bộ sổ thu chi.");
                LocalDate today = LocalDate.now(HOTEL_ZONE);
                ledgerPeriod = new ReportPeriod("ALL", "Từ trước đến nay", LocalDate.of(2026, 1, 1), today.plusDays(1));
            }
            req.setAttribute("tieuDe", "Sổ thu chi");
            req.setAttribute("menu", "tai-chinh");
            req.setAttribute("useBootstrap", true);
            req.setAttribute("kyBaoCao", ledgerPeriod.type());
            req.setAttribute("kyBaoCaoLabel", ledgerPeriod.label());
            req.setAttribute("ngayMacDinh", LocalDate.now(HOTEL_ZONE).toString());
            req.setAttribute("danhMucLocOptions", repository.layDanhMuc());
            req.setAttribute("danhMucThuChi", repository.layDanhMucChiPhiNhapTay());
            loadTransactionList(req, ledgerPeriod);
            req.getRequestDispatcher("/quan-ly-tai-chinh/so-thu-chi.jsp").forward(req, resp);
            return;
        }
        if ("/quan-ly-tai-chinh/bang-luong".equals(req.getServletPath())) {
            ReportPeriod salaryPeriod;
            try {
                salaryPeriod = parsePeriod(req);
            } catch (java.time.DateTimeException | IllegalArgumentException e) {
                FlashMessage.loi(req, "Khoảng thời gian không hợp lệ. Đã hiển thị bảng lương tháng hiện tại.");
                YearMonth currentMonth = YearMonth.now(HOTEL_ZONE);
                salaryPeriod = monthPeriod(currentMonth, "MONTH", "Tháng " + currentMonth.format(DateTimeFormatter.ofPattern("MM/yyyy")));
            }
            loadSalaryReport(req, salaryPeriod);
            req.setAttribute("danhSachNhanVien", new NhanVienRepository().getAllForPayroll());
            req.setAttribute("tieuDe", "Bảng lương");
            req.setAttribute("menu", "tai-chinh");
            req.setAttribute("useBootstrap", true);
            req.getRequestDispatcher("/quan-ly-tai-chinh/bang-luong.jsp").forward(req, resp);
            return;
        }
        ReportPeriod period;
        try {
            repository.tuDongTongKetDoanhThuThangDaDong();
            period = parsePeriod(req);
        } catch (java.time.DateTimeException | IllegalArgumentException e) {
            FlashMessage.loi(req, "Khoảng thời gian không hợp lệ. Đã hiển thị báo cáo tháng hiện tại.");
            YearMonth currentMonth = YearMonth.now(HOTEL_ZONE);
            period = monthPeriod(currentMonth, "MONTH", "Tháng " + currentMonth.format(DateTimeFormatter.ofPattern("MM/yyyy")));
        }
        loadReport(req, period);
        req.getRequestDispatcher("/quan-ly-tai-chinh/view.jsp").forward(req, resp);
    }

    /**
     * Xử lý các thao tác ghi nhận tài chính: nhập/cập nhật bảng lương, tổng kết lương vào sổ thu chi,
     * tạo giao dịch thu chi thủ công, tạo danh mục và ghi nhận chi phí theo tháng.
     */
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        if (!allowed(req, resp)) return;
        String action = RequestUtil.chuoi(req, "action");
        String redirectPath = switch (action) {
            case "ghiNhanBangLuong" -> "/quan-ly-tai-chinh/bang-luong";
            case "xacNhanTongKetLuong" -> "/quan-ly-tai-chinh/bang-luong";
            case "taoThuChi", "taoDanhMuc" -> "/quan-ly-tai-chinh/so-thu-chi";
            default -> "/quan-ly-tai-chinh";
        };
        try {
            if ("ghiNhanBangLuong".equals(action)) {
                Long employeeId = RequestUtil.soLong(req, "idNhanVien");
                YearMonth month = YearMonth.parse(RequestUtil.chuoi(req, "thangLuong"));
                redirectPath = "/quan-ly-tai-chinh/bang-luong?ky=MONTH&thang=" + month;
                boolean created = repository.ghiNhanBangLuong(employeeId, month,
                        parsePayrollAmount(RequestUtil.chuoi(req, "luongCoBan"), true),
                        RequestUtil.soInt(req, "soCong", 28),
                        parsePayrollAmount(RequestUtil.chuoi(req, "phuCap"), false),
                        parsePayrollAmount(RequestUtil.chuoi(req, "khauTru"), false),
                        RequestUtil.chuoi(req, "trangThaiLuong"));
                FlashMessage.thanhCong(req, created ? "Đã nhập bảng lương cho nhân viên." : "Đã cập nhật bảng lương tháng cho nhân viên.");
            } else if ("xacNhanTongKetLuong".equals(action)) {
                YearMonth month = YearMonth.parse(RequestUtil.chuoi(req, "thangLuong"));
                redirectPath = "/quan-ly-tai-chinh/bang-luong?ky=MONTH&thang=" + month;
                boolean created = repository.tongKetLuongThang(month);
                FlashMessage.thanhCong(req, created
                        ? "Đã tổng kết lương đã chi trả vào sổ thu chi."
                        : "Đã cập nhật tổng kết lương tháng trong sổ thu chi.");
            } else if ("taoThuChi".equals(action)) {
                Long categoryId = RequestUtil.soLong(req, "idDanhMuc");
                String type = RequestUtil.chuoi(req, "loaiGiaoDich");
                // Dùng giờ địa phương thực tế của khách sạn thay vì giờ từ trình duyệt hay múi giờ UTC của máy chủ.
                LocalDateTime time = LocalDateTime.now(HOTEL_ZONE).withSecond(0).withNano(0);
                BigDecimal amount = parseAmount(RequestUtil.chuoi(req, "soTien"));
                repository.taoGiaoDichThuChi(categoryId, type, time, amount, RequestUtil.chuoi(req, "ghiChu"));
                FlashMessage.thanhCong(req, "Đã tạo giao dịch thu chi.");
            } else if ("taoDanhMuc".equals(action)) {
                repository.taoDanhMuc(RequestUtil.chuoi(req, "tenDanhMuc"), RequestUtil.chuoi(req, "loaiChiPhi"));
                FlashMessage.thanhCong(req, "Đã tạo danh mục thu chi.");
            } else if ("ghiNhanChiPhi".equals(action)) {
                Long id = RequestUtil.soLong(req, "idDanhMuc");
                BigDecimal amount = new BigDecimal(RequestUtil.chuoi(req, "soTien"));
                YearMonth month = YearMonth.parse(RequestUtil.chuoi(req, "thang"));
                boolean updated = repository.ghiNhanChiPhi(id, month, amount);
                FlashMessage.thanhCong(req, updated
                        ? "Đã cập nhật tổng chi phí tháng cho danh mục này."
                        : "Đã ghi nhận khoản chi phí theo tháng.");
            } else throw new NghiepVuException("Thao tác không hợp lệ.");
        } catch (NghiepVuException | NumberFormatException e) {
            FlashMessage.loi(req, e instanceof NghiepVuException ? e.getMessage() : "Số tiền hoặc số dư không hợp lệ.");
        } catch (java.time.format.DateTimeParseException e) {
            FlashMessage.loi(req, "Vui lòng chọn tháng hợp lệ.");
        } catch (RuntimeException e) {
            log("Không ghi được thông tin tài chính", e);
            FlashMessage.loi(req, "Không ghi được thông tin. Kiểm tra kết nối cơ sở dữ liệu và thử lại.");
        }
        resp.sendRedirect(req.getContextPath() + redirectPath);
    }

    private YearMonth parseMonth(String value) {
        return value == null || value.isBlank() ? YearMonth.now(HOTEL_ZONE) : YearMonth.parse(value);
    }

    private record ReportPeriod(String type, String label, LocalDate start, LocalDate endExclusive) {}

    /**
     * Phân tích tham số kỳ báo cáo (ALL, DAY, MONTH, QUARTER, YEAR, CUSTOM),
     * chặn mốc trước năm 2026 hoặc ở tương lai và cắt cận trên tại ngày hiện tại.
     */
    private ReportPeriod parsePeriod(HttpServletRequest req) {
        String type = req.getParameter("ky");
        if (type == null || type.isBlank())
            type = "/quan-ly-tai-chinh/so-thu-chi".equals(req.getServletPath()) ? "ALL" : "MONTH";
        LocalDate today = LocalDate.now(HOTEL_ZONE);
        ReportPeriod period = switch (type) {
            case "ALL" -> new ReportPeriod("ALL", "Từ trước đến nay", LocalDate.of(1900, 1, 1), today.plusDays(1));
            case "DAY" -> {
                LocalDate day = parseDateOrDefault(req.getParameter("ngay"), today);
                if (day.isBefore(MIN_REPORT_DATE)) throw new IllegalArgumentException("Ngày báo cáo phải từ năm 2026");
                yield new ReportPeriod(type, "Ngày " + day.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), day, day.plusDays(1));
            }
            case "MONTH" -> {
                YearMonth month = parseMonth(req.getParameter("thang"));
                if (month.getYear() < 2026) throw new IllegalArgumentException("Tháng báo cáo phải từ năm 2026");
                yield monthPeriod(month, type, "Tháng " + month.format(DateTimeFormatter.ofPattern("MM/yyyy")));
            }
            case "QUARTER" -> {
                int year = parseIntOrDefault(req.getParameter("namQuy"), YearMonth.now(HOTEL_ZONE).getYear());
                int quarter = parseIntOrDefault(req.getParameter("quy"), (YearMonth.now(HOTEL_ZONE).getMonthValue() - 1) / 3 + 1);
                if (year < 2026 || quarter < 1 || quarter > 4) throw new IllegalArgumentException("Quý hoặc năm không hợp lệ");
                LocalDate start = LocalDate.of(year, (quarter - 1) * 3 + 1, 1);
                yield new ReportPeriod(type, "Quý " + quarter + "/" + year, start, start.plusMonths(3));
            }
            case "YEAR" -> {
                int year = parseIntOrDefault(req.getParameter("nam"), YearMonth.now(HOTEL_ZONE).getYear());
                if (year < 2026) throw new IllegalArgumentException("Năm báo cáo phải từ 2026");
                LocalDate start = LocalDate.of(year, 1, 1);
                yield new ReportPeriod(type, "Năm " + year, start, start.plusYears(1));
            }
            case "CUSTOM" -> {
                LocalDate start = LocalDate.parse(requiredDate(req.getParameter("tuNgay")));
                LocalDate end = LocalDate.parse(requiredDate(req.getParameter("denNgay")));
                if (start.isBefore(MIN_REPORT_DATE) || end.isBefore(start) || end.isAfter(today)) throw new IllegalArgumentException("Khoảng ngày không hợp lệ");
                yield new ReportPeriod(type, "Từ " + start.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                        + " đến " + end.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), start, end.plusDays(1));
            }
            default -> throw new IllegalArgumentException("Kỳ báo cáo không hợp lệ");
        };
        if (period.start().isAfter(today)) throw new IllegalArgumentException("Kỳ báo cáo đang ở tương lai");
        LocalDate endExclusive = period.endExclusive().isAfter(today.plusDays(1)) ? today.plusDays(1) : period.endExclusive();
        return new ReportPeriod(period.type(), period.label(), period.start(), endExclusive);
    }

    /** Nạp các chỉ số doanh thu, thu nhập/chi phí thủ công, lương đã xác nhận và thống kê thanh toán cho kỳ báo cáo. */
    private void loadReport(HttpServletRequest req, ReportPeriod period) {
        req.setAttribute("kyBaoCao", period.type());
        req.setAttribute("kyBaoCaoLabel", period.label());
        req.setAttribute("tuNgayBaoCao", period.start().toString());
        req.setAttribute("denNgayBaoCao", period.endExclusive().minusDays(1).toString());
        req.setAttribute("doanhThuThang", repository.layDoanhThu(period.start().atStartOfDay(), period.endExclusive().atStartOfDay()));
        req.setAttribute("thuNhapThuCongThang", repository.layThuNhapThuCong(period.start().atStartOfDay(), period.endExclusive().atStartOfDay()));
        req.setAttribute("chiPhiThuCongThang", repository.layChiPhiThuCong(period.start().atStartOfDay(), period.endExclusive().atStartOfDay()));
        req.setAttribute("luongDaXacNhanThang", repository.layLuongDaXacNhan(period.start(), period.endExclusive().minusDays(1)));
        req.setAttribute("bangLuongThang", repository.layBangLuong(period.start(), period.endExclusive().minusDays(1)));
        req.setAttribute("thongKeThanhToan", repository.layThongKeThanhToan(period.start().atStartOfDay(), period.endExclusive().atStartOfDay()));
        YearMonth monthForExpenseEntry = "MONTH".equals(period.type()) ? YearMonth.from(period.start()) : YearMonth.now(HOTEL_ZONE);
        req.setAttribute("thangBaoCao", monthForExpenseEntry.toString());
        LocalDate today = LocalDate.now(HOTEL_ZONE);
        req.setAttribute("ngayMacDinh", today.toString());
        req.setAttribute("namHienTai", today.getYear());
        req.setAttribute("quyHienTai", (today.getMonthValue() - 1) / 3 + 1);
    }

    /** Nạp dữ liệu bảng lương tháng, tách nhóm chờ xác nhận / đã chi trả và tính tổng quỹ lương đã chi. */
    private void loadSalaryReport(HttpServletRequest req, ReportPeriod period) {
        LocalDate today = LocalDate.now(HOTEL_ZONE);
        YearMonth month = YearMonth.from(period.start());
        List<entity.BangLuong> payrollRows = repository.layBangLuong(month.atDay(1), month.atEndOfMonth());
        List<entity.BangLuong> paidRows = payrollRows.stream()
                .filter(row -> isPaidPayroll(row.getTrangThai())).toList();
        List<entity.BangLuong> pendingRows = payrollRows.stream()
                .filter(row -> !isPaidPayroll(row.getTrangThai())).toList();
        Map<Long, entity.BangLuong> payrollByEmployee = new LinkedHashMap<>();
        for (entity.BangLuong row : payrollRows) {
            if (row.getNhanVien() != null && row.getNhanVien().getIdNhanVien() != null) {
                Long employeeId = row.getNhanVien().getIdNhanVien();
                entity.BangLuong saved = payrollByEmployee.get(employeeId);
                if (saved == null || isPaidPayroll(row.getTrangThai())) payrollByEmployee.put(employeeId, row);
            }
        }
        req.setAttribute("kyBaoCao", period.type());
        req.setAttribute("kyBaoCaoLabel", period.label());
        req.setAttribute("bangLuongThang", pendingRows);
        req.setAttribute("bangLuongDaChiTra", paidRows);
        req.setAttribute("bangLuongTheoNhanVien", payrollByEmployee);
        req.setAttribute("tongLuongThang", paidRows.stream()
                .map(entity.BangLuong::getLuongTong)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        req.setAttribute("daTongKetLuong", repository.daTongKetLuongThang(month));
        req.setAttribute("thangLuongDaKetThuc", month.isBefore(YearMonth.now(HOTEL_ZONE)));
        req.setAttribute("nhanVienChuaXacNhanLuong", repository.demNhanVienDangHoatDongChuaXacNhanLuong(month));
        req.setAttribute("thangBaoCao", month.toString());
        req.setAttribute("thangHienTai", YearMonth.now(HOTEL_ZONE).toString());
        req.setAttribute("ngayMacDinh", today.toString());
        req.setAttribute("namHienTai", today.getYear());
        req.setAttribute("quyHienTai", (today.getMonthValue() - 1) / 3 + 1);
    }

    /** Kiểm tra trạng thái bảng lương đã được xác nhận chi trả hay chưa (hỗ trợ có/không dấu). */
    private boolean isPaidPayroll(String status) {
        if (status == null) return false;
        String normalized = status.trim().replaceAll("[\\s_-]+", "");
        return "Đãxácnhận".equalsIgnoreCase(normalized)
                || "DAXACNHAN".equalsIgnoreCase(normalized);
    }

    private ReportPeriod monthPeriod(YearMonth month, String type, String label) {
        LocalDate start = month.atDay(1);
        return new ReportPeriod(type, label, start, start.plusMonths(1));
    }

    private LocalDate parseDateOrDefault(String value, LocalDate fallback) {
        return value == null || value.isBlank() ? fallback : LocalDate.parse(value);
    }

    private String requiredDate(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Thiếu ngày");
        return value;
    }

    private int parseIntOrDefault(String value, int fallback) {
        return value == null || value.isBlank() ? fallback : Integer.parseInt(value);
    }

    /** Chuyển chuỗi số tiền thu chi sang BigDecimal dương (loại bỏ dấu phân cách hàng nghìn). */
    private BigDecimal parseAmount(String value) {
        if (value == null || value.isBlank() || !value.trim().matches("[0-9][0-9.,\\s\\u00A0\\u202F]*"))
            throw new NghiepVuException("Vui lòng nhập số tiền hợp lệ bằng đồng.");
        try {
            BigDecimal amount = new BigDecimal(value.replaceAll("[^0-9]", ""));
            if (amount.signum() <= 0)
                throw new NghiepVuException("Số tiền phải lớn hơn 0 đồng.");
            return amount;
        }
        catch (NghiepVuException e) { throw e; }
        catch (RuntimeException e) { throw new NghiepVuException("Số tiền không hợp lệ."); }
    }

    /** Chuyển chuỗi tiền lương/phụ cấp/khấu trừ sang BigDecimal và kiểm tra giới hạn lưu trữ (tối đa 14 chữ số). */
    private BigDecimal parsePayrollAmount(String value, boolean required) {
        if (value == null || value.isBlank()) {
            if (required) throw new NghiepVuException("Vui lòng nhập lương cơ bản.");
            return BigDecimal.ZERO;
        }
        if (!value.trim().matches("[0-9][0-9.,\\s\\u00A0\\u202F]*"))
            throw new NghiepVuException("Số tiền lương không hợp lệ.");
        try {
            BigDecimal amount = new BigDecimal(value.replaceAll("[^0-9]", ""));
            if (required && amount.signum() <= 0) throw new NghiepVuException("Lương cơ bản phải lớn hơn 0.");
            if (amount.precision() > 14) throw new NghiepVuException("Số tiền lương vượt giới hạn lưu trữ.");
            return amount;
        } catch (NghiepVuException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new NghiepVuException("Số tiền lương không hợp lệ.");
        }
    }

    /**
     * Tải danh sách giao dịch sổ thu chi theo bộ lọc ngày, từ khóa, loại thu/chi, danh mục và phân trang;
     * nếu bộ lọc không hợp lệ thì tự động quay về dữ liệu mặc định theo kỳ báo cáo.
     */
    private void loadTransactionList(HttpServletRequest req, ReportPeriod report) {
        try {
            LocalDate start = req.getParameter("tuNgayThuChi") == null || req.getParameter("tuNgayThuChi").isBlank()
                    ? report.start() : LocalDate.parse(req.getParameter("tuNgayThuChi"));
            boolean allLedgerDates = "ALL".equals(report.type());
            LocalDate reportEnd = report.endExclusive().minusDays(1);
            LocalDate end = req.getParameter("denNgayThuChi") == null || req.getParameter("denNgayThuChi").isBlank()
                    ? reportEnd : LocalDate.parse(req.getParameter("denNgayThuChi"));
            if ((req.getParameter("tuNgayThuChi") != null && !req.getParameter("tuNgayThuChi").isBlank() && start.isBefore(MIN_REPORT_DATE))
                    || (req.getParameter("denNgayThuChi") != null && !req.getParameter("denNgayThuChi").isBlank() && end.isBefore(MIN_REPORT_DATE))
                    || start.isAfter(end) || (!allLedgerDates && end.isAfter(LocalDate.now(HOTEL_ZONE)))) throw new IllegalArgumentException("Ngày lọc không hợp lệ");
            String keyword = req.getParameter("tuKhoaThuChi");
            if (keyword == null) keyword = "";
            String type = req.getParameter("loaiGiaoDichLoc");
            if (!"THU".equals(type) && !"CHI".equals(type)) type = "";
            Long categoryId = null;
            String rawCategory = req.getParameter("danhMucLoc");
            if (rawCategory != null && !rawCategory.isBlank()) categoryId = Long.valueOf(rawCategory);
            int pageSize = 10;
            LocalDateTime endExclusive = allLedgerDates
                    && (req.getParameter("denNgayThuChi") == null || req.getParameter("denNgayThuChi").isBlank())
                    ? null : end.plusDays(1).atStartOfDay();
            long total = repository.demGiaoDich(start.atStartOfDay(), endExclusive, keyword, type, categoryId);
            int pages = Math.max(1, (int) Math.ceil((double) total / pageSize));
            int page = Math.min(Math.max(1, parseIntOrDefault(req.getParameter("trangThuChi"), 1)), pages);
            req.setAttribute("giaoDichThuChi", repository.timGiaoDich(start.atStartOfDay(), endExclusive, keyword, type, categoryId, page, pageSize));
            req.setAttribute("tongGiaoDichThuChi", total);
            req.setAttribute("soTrangThuChi", pages);
            req.setAttribute("trangThuChi", page);
            req.setAttribute("tuNgayThuChi", req.getParameter("tuNgayThuChi") == null || req.getParameter("tuNgayThuChi").isBlank() ? "" : start.toString());
            req.setAttribute("denNgayThuChi", req.getParameter("denNgayThuChi") == null || req.getParameter("denNgayThuChi").isBlank() ? "" : end.toString());
            req.setAttribute("tuKhoaThuChi", keyword);
            req.setAttribute("loaiGiaoDichLoc", type);
            req.setAttribute("danhMucLoc", categoryId);
            req.setAttribute("thoiGianMacDinh", LocalDateTime.now(HOTEL_ZONE).withSecond(0).withNano(0).format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")));
            req.setAttribute("trangThuChiTruoc", pageUrl(req, Math.max(1, page - 1)));
            req.setAttribute("trangThuChiSau", pageUrl(req, Math.min(pages, page + 1)));
            List<Map<String, Object>> pageLinks = new ArrayList<>();
            int first = Math.max(1, page - 2), last = Math.min(pages, page + 2);
            for (int p = first; p <= last; p++) {
                Map<String, Object> link = new LinkedHashMap<>();
                link.put("number", p); link.put("url", pageUrl(req, p));
                pageLinks.add(link);
            }
            req.setAttribute("trangThuChiLinks", pageLinks);
        } catch (RuntimeException e) {
            FlashMessage.loi(req, "Bộ lọc sổ thu chi không hợp lệ; đang hiển thị dữ liệu theo kỳ báo cáo.");
            LocalDate start = report.start(), end = report.endExclusive().minusDays(1);
            LocalDateTime endExclusive = "ALL".equals(report.type()) ? null : end.plusDays(1).atStartOfDay();
            long total = repository.demGiaoDich(start.atStartOfDay(), endExclusive, "", "", null);
            int pageSize = 10, pages = Math.max(1, (int) Math.ceil((double) total / pageSize));
            req.setAttribute("giaoDichThuChi", repository.timGiaoDich(start.atStartOfDay(), endExclusive, "", "", null, 1, pageSize));
            req.setAttribute("tongGiaoDichThuChi", total);
            req.setAttribute("soTrangThuChi", pages);
            req.setAttribute("trangThuChi", 1);
            req.setAttribute("tuNgayThuChi", "");
            req.setAttribute("denNgayThuChi", "");
            req.setAttribute("tuKhoaThuChi", "");
            req.setAttribute("loaiGiaoDichLoc", "");
            req.setAttribute("danhMucLoc", "");
            req.setAttribute("thoiGianMacDinh", LocalDateTime.now(HOTEL_ZONE).withSecond(0).withNano(0).format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")));
            req.setAttribute("trangThuChiTruoc", pageUrl(req, 1));
            req.setAttribute("trangThuChiSau", pageUrl(req, Math.min(pages, 2)));
            List<Map<String, Object>> pageLinks = new ArrayList<>();
            for (int p = 1; p <= Math.min(5, pages); p++) {
                Map<String, Object> link = new LinkedHashMap<>();
                link.put("number", p); link.put("url", pageUrl(req, p));
                pageLinks.add(link);
            }
            req.setAttribute("trangThuChiLinks", pageLinks);
        }
    }

    /** Tạo URL phân trang cho sổ thu chi mà vẫn giữ nguyên toàn bộ tham số lọc hiện tại. */
    private String pageUrl(HttpServletRequest req, int page) {
        String[] names = {"ky", "ngay", "thang", "quy", "namQuy", "nam", "tuNgay", "denNgay",
                "tuKhoaThuChi", "loaiGiaoDichLoc", "danhMucLoc", "tuNgayThuChi", "denNgayThuChi"};
        String path = "/quan-ly-tai-chinh/so-thu-chi".equals(req.getServletPath())
                ? "/quan-ly-tai-chinh/so-thu-chi" : "/quan-ly-tai-chinh";
        StringBuilder url = new StringBuilder(req.getContextPath()).append(path).append('?');
        boolean first = true;
        for (String name : names) {
            String value = req.getParameter(name);
            if (value == null || value.isBlank()) continue;
            if (!first) url.append('&');
            url.append(URLEncoder.encode(name, StandardCharsets.UTF_8)).append('=')
                    .append(URLEncoder.encode(value, StandardCharsets.UTF_8));
            first = false;
        }
        if (!first) url.append('&');
        return url.append("trangThuChi=").append(page).toString();
    }
}
