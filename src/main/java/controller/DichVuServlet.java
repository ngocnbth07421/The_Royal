
package controller;

import entity.SuDungDichVu;
import entity.DichVu;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import repository.DichVuRepository;
import repository.SuDungDichVuRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.text.Normalizer;
import java.util.Locale;

/**
 * Servlet quản lý danh mục dịch vụ và lịch sử sử dụng dịch vụ của khách hàng:
 * xem/tìm kiếm dịch vụ, thêm/sửa/bật-tắt trạng thái dịch vụ và ghi nhận/cập nhật/xóa lượt sử dụng dịch vụ.
 */
public class DichVuServlet extends HttpServlet {

    private final DichVuRepository dichVuRepository =
            new DichVuRepository();

    private final SuDungDichVuRepository suDungDichVuRepository =
            new SuDungDichVuRepository();

    // =========================
    // LOAD DU LIEU CUA CA 2 BANG
    // =========================

    /**
     * Nạp dữ liệu cho trang chính quản lý dịch vụ theo tab đang chọn:
     * tab {@code usage} (lịch sử sử dụng có lọc & phân trang) hoặc tab danh mục dịch vụ mặc định.
     */
    private void loadData(HttpServletRequest req) {
        if (req.getAttribute("serviceTab") == null) {
            req.setAttribute("serviceTab", req.getParameter("tab"));
        }
        if ("usage".equals(req.getAttribute("serviceTab"))) {
            String keyword = util.RequestUtil.chuoi(req, "usageKeyword");
            String status = util.RequestUtil.chuoi(req, "usageStatus");
            Long serviceId = parseLong(req.getParameter("usageServiceId"));
            LocalDate fromDate = parseDate(req.getParameter("usageFrom"));
            LocalDate toDate = parseDate(req.getParameter("usageTo"));
            int page = Math.max(1, parseInt(req.getParameter("usagePage"), 1));
            int pageSize = 10;
            long total = suDungDichVuRepository.countUsageHistory(keyword, serviceId, status, fromDate, toDate);
            int totalPages = Math.max(1, (int) ((total + pageSize - 1) / pageSize));
            page = Math.min(page, totalPages);
            req.setAttribute("usageKeyword", keyword);
            req.setAttribute("usageStatus", status);
            req.setAttribute("usageServiceId", serviceId);
            req.setAttribute("usageFrom", req.getParameter("usageFrom"));
            req.setAttribute("usageTo", req.getParameter("usageTo"));
            req.setAttribute("usagePage", page);
            req.setAttribute("usagePageSize", pageSize);
            req.setAttribute("usageTotal", total);
            req.setAttribute("usageTotalPages", totalPages);
            req.setAttribute("listSuDungDichVu", suDungDichVuRepository.searchUsageHistory(keyword, serviceId, status, fromDate, toDate, page, pageSize));
            req.setAttribute("usageServiceOptions", dichVuRepository.getAllForUsageHistory());
        } else {
            String tuKhoa = util.RequestUtil.chuoi(req, "tuKhoa");
            String trangThai = util.RequestUtil.chuoi(req, "trangThai");
            req.setAttribute("tuKhoa", tuKhoa);
            req.setAttribute("trangThai", trangThai);
            req.setAttribute("listDichVu", dichVuRepository.search(tuKhoa, trangThai));
        }
    }

    /** Chuyển chuỗi sang {@link Long}, trả về {@code null} nếu rỗng hoặc không hợp lệ. */
    private Long parseLong(String value) {
        try { return value == null || value.isBlank() ? null : Long.valueOf(value); }
        catch (NumberFormatException ignored) { return null; }
    }

    /** Chuyển chuỗi sang số nguyên, trả về giá trị mặc định nếu rỗng hoặc không hợp lệ. */
    private int parseInt(String value, int fallback) {
        try { return value == null || value.isBlank() ? fallback : Integer.parseInt(value); }
        catch (NumberFormatException ignored) { return fallback; }
    }

    /** Chuyển chuỗi ISO (yyyy-MM-dd) sang {@link LocalDate}, trả về {@code null} nếu không hợp lệ. */
    private LocalDate parseDate(String value) {
        try { return value == null || value.isBlank() ? null : LocalDate.parse(value); }
        catch (java.time.format.DateTimeParseException ignored) { return null; }
    }

    /**
     * Hiển thị trang chi tiết một dịch vụ kèm danh sách đơn đang hoạt động và mã giảm giá dịch vụ khả dụng.
     */
    private void showServiceDetail(HttpServletRequest req, HttpServletResponse resp, Long serviceId)
            throws ServletException, IOException {
        DichVu service = dichVuRepository.getOne(serviceId);
        if (service == null) {
            showError(req, resp, "Không tìm thấy dịch vụ!");
            return;
        }
        req.setAttribute("dv", service);
        var bookingOptions = suDungDichVuRepository.getBookingOptions();
        req.setAttribute("listBookings", bookingOptions);
        var couponRepo = new repository.MaGiamGiaRepository();
        req.setAttribute("serviceCoupons", couponRepo.findCurrentlyUsableServiceCoupons());
        req.setAttribute("bookingCouponHints", couponRepo.layThongTinMaDichVuTheoDon(
                bookingOptions.stream().map(entity.DatPhong::getId).toList()));
        req.setAttribute("tieuDe", "Chi tiết dịch vụ");
        req.setAttribute("menu", "dich-vu");
        req.getRequestDispatcher("/quan-ly-dich-vu/service-detail.jsp").forward(req, resp);
    }

    /**
     * Hiển thị màn hình thêm dịch vụ nhanh cho một đơn/phòng đang lưu trú.
     */
    private void showBookingUsage(HttpServletRequest req, HttpServletResponse resp, Long bookingId, Long roomId)
            throws ServletException, IOException {
        repository.DatPhongRepository bookingRepository = new repository.DatPhongRepository();
        entity.DatPhong booking = bookingRepository.layDonDangLuuTru(bookingId, roomId);
        if (booking == null && roomId != null)
            booking = bookingRepository.layDonDangLuuTruTheoPhong(roomId);
        req.setAttribute("booking", booking);
        req.setAttribute("bookingId", bookingId);
        req.setAttribute("roomId", roomId);
        req.setAttribute("activeServices", dichVuRepository.search(null, "Hoạt động"));
        var couponRepo = new repository.MaGiamGiaRepository();
        req.setAttribute("serviceCoupons", couponRepo.findCurrentlyUsableServiceCoupons());
        if (booking != null) {
            req.setAttribute("bookingCouponHint", couponRepo.layThongTinMaDichVuTheoDon(java.util.List.of(booking.getId())).get(booking.getId()));
        }
        req.setAttribute("tieuDe", "Thêm dịch vụ cho khách đang lưu trú");
        req.setAttribute("menu", "dich-vu");
        req.getRequestDispatcher("/quan-ly-dich-vu/booking-use.jsp").forward(req, resp);
    }

    /**
     * Tính số tiền giảm giá dịch vụ tự động theo hạng thành viên hiện tại của khách hàng.
     */
    private BigDecimal calculateServiceDiscount(BigDecimal subtotal, Long idKhachHang) {
        int tierPercent = new repository.HangThanhVienRepository().phanTramGiamDichVuCuaKhach(idKhachHang);
        BigDecimal tierDiscount = subtotal.multiply(BigDecimal.valueOf(tierPercent))
                .divide(BigDecimal.valueOf(100), 0, java.math.RoundingMode.HALF_UP);
        return tierDiscount.min(subtotal).max(BigDecimal.ZERO);
    }

    /** Nạp dữ liệu và chuyển tiếp tới trang giao diện quản lý dịch vụ chính. */
    private void showPage(HttpServletRequest req,
                          HttpServletResponse resp)
            throws ServletException, IOException {

        loadData(req);

        req.getRequestDispatcher("/quan-ly-dich-vu/view.jsp")
                .forward(req, resp);
    }

    /** Chuyển hướng về tab danh mục dịch vụ. */
    private void redirectView(HttpServletRequest req,
                              HttpServletResponse resp)
            throws IOException {

        resp.sendRedirect(req.getContextPath() + "/quan-ly-dich-vu/view");
    }

    /** Chuyển hướng về tab lịch sử sử dụng dịch vụ. */
    private void redirectUsageView(HttpServletRequest req,
                                   HttpServletResponse resp)
            throws IOException {
        resp.sendRedirect(req.getContextPath() + "/quan-ly-dich-vu/view?tab=usage");
    }

    /** Gắn thông báo lỗi và hiển thị lại trang quản lý dịch vụ. */
    private void showError(HttpServletRequest req,
                           HttpServletResponse resp,
                           String message)
            throws ServletException, IOException {

        req.setAttribute("errorMessage", message);
        showPage(req, resp);
    }

    // =========================
    // DO GET
    // =========================

    /**
     * Điều phối các yêu cầu GET cho danh mục dịch vụ, form thêm/sửa, chi tiết dịch vụ
     * và các thao tác xem/sửa/xóa lượt sử dụng dịch vụ.
     */
    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        util.FlashMessage.nap(req);
        String url = req.getServletPath();

        switch (url) {

            case "/quan-ly-dich-vu/view":
                showPage(req, resp);
                break;

            case "/quan-ly-dich-vu/create":
                req.setAttribute("tieuDe", "Tạo dịch vụ");
                req.setAttribute("menu", "dich-vu");
                req.getRequestDispatcher("/quan-ly-dich-vu/create.jsp").forward(req, resp);
                break;

            case "/quan-ly-dich-vu/view-update":
                Long idEdit = Long.valueOf(req.getParameter("id"));
                DichVu dvEdit = dichVuRepository.getOne(idEdit);
                if (dvEdit == null) {
                    showError(req, resp, "Không tìm thấy dịch vụ!");
                    return;
                }
                req.setAttribute("dv", dvEdit);
                req.setAttribute("tieuDe", "Cập nhật dịch vụ");
                req.setAttribute("menu", "dich-vu");
                req.getRequestDispatcher("/quan-ly-dich-vu/create.jsp").forward(req, resp);
                break;

            case "/quan-ly-dich-vu/detail":
            case "/quan-ly-dich-vu/service-detail":
                showServiceDetail(req, resp, Long.valueOf(req.getParameter("id")));
                break;

            case "/quan-ly-dich-vu/booking-use":
                showBookingUsage(req, resp, parseLong(req.getParameter("bookingId")), parseLong(req.getParameter("roomId")));
                break;

            // SUA SU DUNG DICH VU
            case "/quan-ly-dich-vu/sddv-view-update":

                Long idSuDung = Long.valueOf(req.getParameter("id"));

                SuDungDichVu sddv =
                        suDungDichVuRepository.getOne(idSuDung);

                if (sddv == null) {
                    showError(req, resp,
                            "Không tìm thấy thông tin sử dụng dịch vụ!");
                    return;
                }

                req.setAttribute("sddv", sddv);
                req.setAttribute("serviceTab", "usage");
                showPage(req, resp);
                break;

            // XOA SU DUNG DICH VU
            case "/quan-ly-dich-vu/sddv-delete":

                try {
                    Long id = Long.valueOf(req.getParameter("id"));

                    suDungDichVuRepository.delete(id);

                    redirectUsageView(req, resp);

                } catch (Exception e) {
                    e.printStackTrace();

                    showError(req, resp,
                            "Không thể xóa thông tin sử dụng dịch vụ!");
                }
                break;

            default:
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                break;
        }
    }

    // =========================
    // DO POST
    // =========================

    /**
     * Xử lý các yêu cầu POST: thêm/sửa/đổi trạng thái dịch vụ và thêm/sửa lượt sử dụng dịch vụ.
     * Bắt lỗi tập trung để quay lại đúng màn hình nguồn (sơ đồ phòng, chi tiết dịch vụ hoặc form tạo/sửa).
     */
    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String url = req.getServletPath();

        try {

            switch (url) {

                // =====================
                // THEM DICH VU
                // =====================

                case "/quan-ly-dich-vu/add":

                    DichVu dv = new DichVu();

                    dv.setTen_dich_vu(
                            req.getParameter("ten_dich_vu"));
                    dv.setMa_dich_vu(generateServiceCode(dv.getTen_dich_vu()));

                    dv.setDanh_muc(
                            req.getParameter("danh_muc"));

                    dv.setDon_vi_tinh(
                            req.getParameter("don_vi_tinh"));

                    dv.setDon_gia(
                            new BigDecimal(req.getParameter("don_gia")));

                    String createStatus = req.getParameter("trang_thai");
                    dv.setTrang_thai(createStatus == null || createStatus.isBlank() ? "HOAT_DONG" : createStatus);

                    dichVuRepository.add(dv);

                    redirectView(req, resp);
                    break;

                // =====================
                // CAP NHAT DICH VU
                // =====================

                case "/quan-ly-dich-vu/update":

                    Long id = Long.valueOf(
                            req.getParameter("id"));

                    DichVu dvUpdate = new DichVu();

                    dvUpdate.setId_dich_vu(id);

                    dvUpdate.setTen_dich_vu(
                            req.getParameter("ten_dich_vu"));
                    dvUpdate.setMa_dich_vu(generateServiceCode(dvUpdate.getTen_dich_vu()));

                    dvUpdate.setDanh_muc(
                            req.getParameter("danh_muc"));

                    dvUpdate.setDon_vi_tinh(
                            req.getParameter("don_vi_tinh"));

                    dvUpdate.setDon_gia(
                            new BigDecimal(req.getParameter("don_gia")));

                    dvUpdate.setTrang_thai(
                            req.getParameter("trang_thai"));

                    dichVuRepository.update(dvUpdate);

                    redirectView(req, resp);
                    break;

                case "/quan-ly-dich-vu/status":
                    dichVuRepository.toggleStatus(Long.valueOf(req.getParameter("id")));
                    redirectView(req, resp);
                    break;

                // =====================
                // THEM SU DUNG DICH VU
                // =====================

                case "/quan-ly-dich-vu/sddv-add":

                    SuDungDichVu sddv = new SuDungDichVu();
                    populateServiceUsage(req, sddv);

                    String thoiGianThem =
                            req.getParameter("thoi_gian_su_dung");

                    if (thoiGianThem == null || thoiGianThem.isEmpty()) {
                        sddv.setThoi_gian_su_dung(LocalDateTime.now());
                    } else {
                        sddv.setThoi_gian_su_dung(
                                LocalDateTime.parse(thoiGianThem));
                    }

                    Long roomIdForUsage = parseLong(req.getParameter("roomId"));
                    suDungDichVuRepository.add(sddv, util.RequestUtil.chuoi(req, "maGiamGiaDichVu"), roomIdForUsage);
                    String serviceDetailId = req.getParameter("serviceDetailId");
                    if (serviceDetailId != null && !serviceDetailId.isBlank()) {
                        resp.sendRedirect(req.getContextPath() + "/quan-ly-dich-vu/service-detail?id=" + serviceDetailId);
                    } else if ("true".equals(req.getParameter("roomMapReturn")) && roomIdForUsage != null) {
                        util.FlashMessage.thanhCong(req, "Đã thêm lượt sử dụng dịch vụ cho khách đang lưu trú.");
                        resp.sendRedirect(req.getContextPath() + "/so-do-phong?openRoomId=" + roomIdForUsage + "&serviceAdded=1");
                    } else {
                        redirectUsageView(req, resp);
                    }
                    break;

                // =====================
                // CAP NHAT SU DUNG DICH VU
                // =====================

                case "/quan-ly-dich-vu/sddv-update":

                    Long idSddv = Long.valueOf(
                            req.getParameter("id"));

                    SuDungDichVu sddvUpdate = new SuDungDichVu();

                    sddvUpdate.setId_su_dung_dich_vu(idSddv);
                    populateServiceUsage(req, sddvUpdate);

                    String thoiGianSua =
                            req.getParameter("thoi_gian_su_dung");

                    if (thoiGianSua == null || thoiGianSua.isEmpty()) {
                        SuDungDichVu old =
                                suDungDichVuRepository.getOne(idSddv);

                        sddvUpdate.setThoi_gian_su_dung(
                                old != null
                                        ? old.getThoi_gian_su_dung()
                                        : LocalDateTime.now());
                    } else {
                        sddvUpdate.setThoi_gian_su_dung(
                                LocalDateTime.parse(thoiGianSua));
                    }

                    suDungDichVuRepository.update(sddvUpdate);

                    redirectUsageView(req, resp);
                    break;

                default:
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    break;
            }

        } catch (Exception e) {

            e.printStackTrace();

            if ("/quan-ly-dich-vu/sddv-add".equals(url) && "true".equals(req.getParameter("roomMapReturn"))) {
                Long roomId = parseLong(req.getParameter("roomId"));
                util.FlashMessage.loi(req, e.getMessage() == null
                        ? "Không lưu được dịch vụ cho phòng này. Hãy tải lại sơ đồ rồi thử lại."
                        : e.getMessage());
                if (roomId != null)
                    resp.sendRedirect(req.getContextPath() + "/so-do-phong?openRoomId=" + roomId);
                else showError(req, resp, "Không lưu được dịch vụ cho phòng này. Tải lại sơ đồ rồi thử lại.");
            } else if ("/quan-ly-dich-vu/sddv-add".equals(url) && req.getParameter("serviceDetailId") != null) {
                req.setAttribute("errorMessage", e.getMessage());
                try {
                    showServiceDetail(req, resp, Long.valueOf(req.getParameter("serviceDetailId")));
                } catch (NumberFormatException ignored) {
                    showError(req, resp, "Không lưu được lượt sử dụng dịch vụ.");
                }
            } else if (url.startsWith("/quan-ly-dich-vu/sddv-")) {
                req.setAttribute("serviceTab", "usage");
                showError(req, resp, e.getMessage());
            } else if (url.endsWith("/add") || url.endsWith("/update")) {
                req.setAttribute("errorMessage", e instanceof NghiepVuException && e.getMessage() != null
                        ? e.getMessage() : "Không lưu được dịch vụ. Vui lòng kiểm tra thông tin và mã dịch vụ.");
                if (url.endsWith("/update")) {
                    try { req.setAttribute("dv", dichVuRepository.getOne(Long.valueOf(req.getParameter("id")))); }
                    catch (RuntimeException ignored) { }
                }
                req.setAttribute("tieuDe", "Thông tin dịch vụ");
                req.setAttribute("menu", "dich-vu");
                req.getRequestDispatcher("/quan-ly-dich-vu/create.jsp").forward(req, resp);
            } else if (url.endsWith("/status")) {
                showError(req, resp, "Không thể cập nhật trạng thái dịch vụ.");
            } else {
                showError(req, resp, e instanceof NghiepVuException && e.getMessage() != null
                        ? e.getMessage() : "Thao tác thất bại! Kiểm tra dữ liệu nhập và khóa ngoại trong database.");
            }
        }
    }

    /**
     * Tự động sinh mã dịch vụ chuẩn hóa theo định dạng {@code DV_<TEN_KHONG_DAU>} (tối đa 20 ký tự).
     */
    private String generateServiceCode(String name) {
        String normalized = Normalizer.normalize(name == null ? "" : name.trim().replace('đ', 'd').replace('Đ', 'D'), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .replaceAll("[^A-Za-z0-9]+", "_")
                .replaceAll("^_+|_+$", "")
                .toUpperCase(Locale.ROOT);
        if (normalized.isBlank()) throw new IllegalArgumentException("Vui lòng nhập tên dịch vụ hợp lệ.");
        String code = "DV_" + normalized;
        if (code.length() > 20) throw new IllegalArgumentException("Tên dịch vụ tạo mã vượt quá 20 ký tự. Hãy rút gọn tên.");
        return code;
    }

    /**
     * Kiểm tra dữ liệu đầu vào và điền thông tin lượt sử dụng dịch vụ (đơn đặt phòng, dịch vụ, số lượng, thành tiền, giảm giá hạng thành viên).
     */
    private void populateServiceUsage(HttpServletRequest req, SuDungDichVu usage) {
        Long bookingId = parseLong(req.getParameter("id_dat_phong"));
        Long serviceId = Long.valueOf(req.getParameter("id_dich_vu"));
        BigDecimal quantity = new BigDecimal(req.getParameter("so_luong"));
        if (quantity.compareTo(BigDecimal.ONE) < 0) {
            throw new IllegalArgumentException("Số lượng phải từ 1 trở lên.");
        }
        if (quantity.stripTrailingZeros().scale() > 0) {
            throw new IllegalArgumentException("Số lượng phải là số nguyên.");
        }

        repository.DatPhongRepository bookings = new repository.DatPhongRepository();
        entity.DatPhong booking;
        if ("true".equals(req.getParameter("roomMapReturn"))) {
            Long roomId = parseLong(req.getParameter("roomId"));
            // Ưu tiên xác thực theo mã đơn gửi từ sơ đồ phòng; nếu mã đơn cũ bị lệch thì dò lại theo phòng đang ở.
            booking = bookingId == null ? null : bookings.layDonDangLuuTru(bookingId, roomId);
            if (booking == null && roomId != null)
                booking = bookings.layDonDangLuuTruTheoPhong(roomId);
            // Nếu trình duyệt không gửi roomId nhưng mã đơn đang lưu trú hợp lệ thì vẫn cho gắn dịch vụ vào đơn đó.
            if (booking == null && bookingId != null)
                booking = bookings.layDonDangLuuTru(bookingId, null);
            if (booking == null)
                throw new IllegalArgumentException("Không tìm thấy đơn lưu trú còn hiệu lực cho phòng này. Hãy tải lại sơ đồ.");
            bookingId = booking.getId();
        } else {
            if (bookingId == null) throw new IllegalArgumentException("Vui lòng chọn đơn đặt phòng.");
            booking = bookings.layChiTiet(bookingId);
        }
        DichVu service = dichVuRepository.getOne(serviceId);
        if (booking == null || service == null) {
            throw new IllegalArgumentException("Vui lòng chọn đơn đặt phòng và dịch vụ hợp lệ.");
        }
        if (req.getServletPath().endsWith("/sddv-add")
                && !("HOAT_DONG".equalsIgnoreCase(service.getTrang_thai())
                || "Hoạt động".equalsIgnoreCase(service.getTrang_thai()))) {
            throw new IllegalArgumentException("Dịch vụ đã ngừng cung cấp, không thể thêm lượt sử dụng mới.");
        }
        BigDecimal subtotal = service.getDon_gia().multiply(quantity)
                .setScale(0, java.math.RoundingMode.HALF_UP);
        usage.setId_dat_phong(bookingId);
        usage.setId_dich_vu(serviceId);
        usage.setSo_luong(quantity);
        usage.setThanh_tien(subtotal);
        usage.setTien_giam_gia(calculateServiceDiscount(subtotal,
                booking.getKhachHang().getId()));
    }
}
