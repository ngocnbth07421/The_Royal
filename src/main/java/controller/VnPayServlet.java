package controller;

import entity.ThanhToan;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import repository.ThanhToanRepository;
import util.FlashMessage;
import util.RequestUtil;
import util.VnPayConfig;
import util.VnPayUtil;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * Servlet tích hợp cổng thanh toán VNPay Sandbox: khởi tạo URL thanh toán (/vnpay/create),
 * xử lý trang kết quả trả về cho người dùng (/vnpay/return) và webhook IPN (/vnpay/ipn).
 */
@WebServlet(urlPatterns = {"/vnpay/create", "/vnpay/return", "/vnpay/ipn"})
public class VnPayServlet extends HttpServlet {
    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final DateTimeFormatter VNPAY_TIME = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private final ThanhToanRepository payments = new ThanhToanRepository();

    /**
     * Xử lý yêu cầu POST: tiếp nhận IPN hoặc khởi tạo giao dịch VNPay cho đơn đặt phòng
     * sau khi kiểm tra đăng nhập và quyền sở hữu đơn.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String path = req.getServletPath();
        if ("/vnpay/ipn".equals(path)) {
            handleIpn(req, resp);
            return;
        }
        if (!"/vnpay/create".equals(path)) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        var session = req.getSession(false);
        boolean staff = session != null && session.getAttribute("currentUser") instanceof entity.NhanVien;
        boolean customer = session != null && session.getAttribute("currentKhachHang") instanceof entity.KhachHang;
        if (!staff && !customer) {
            resp.sendRedirect(req.getContextPath() + "/index.jsp?msg=require_login");
            return;
        }

        Long idDatPhong = RequestUtil.soLong(req, "idDatPhong");
        try {
            if (idDatPhong == null) throw new NghiepVuException("Thiếu mã đơn đặt phòng.");
            if (customer && !new repository.DatPhongRepository().laDonCuaKhachHang(idDatPhong,
                    ((entity.KhachHang) session.getAttribute("currentKhachHang")).getId()))
                throw new NghiepVuException("Bạn chỉ có thể thanh toán đơn đặt phòng của mình.");
            VnPayConfig config = VnPayConfig.load();
            config.validate();
            Long paymentId = payments.taoGiaoDichChoVnPay(idDatPhong);
            ThanhToan payment = payments.findById(paymentId);
            if (payment == null) throw new NghiepVuException("Không tải được giao dịch vừa tạo.");
            resp.sendRedirect(createPaymentUrl(req, config, payment));
        } catch (NghiepVuException e) {
            FlashMessage.loi(req, e.getMessage());
            redirectToBooking(req, resp, idDatPhong);
        } catch (IllegalStateException e) {
            log("Thiếu cấu hình VNPay Sandbox", e);
            FlashMessage.loi(req, e.getMessage());
            redirectToBooking(req, resp, idDatPhong);
        } catch (RuntimeException e) {
            log("Không thể khởi tạo thanh toán VNPay", e);
            FlashMessage.loi(req, "Không thể khởi tạo giao dịch VNPay. Vui lòng thử lại.");
            redirectToBooking(req, resp, idDatPhong);
        }
    }

    /** Xử lý yêu cầu GET cho callback kết quả người dùng (/vnpay/return) và IPN (/vnpay/ipn). */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String path = req.getServletPath();
        if ("/vnpay/ipn".equals(path)) {
            handleIpn(req, resp);
        } else if ("/vnpay/return".equals(path)) {
            handleReturn(req, resp);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /**
     * Xây dựng URL thanh toán VNPay có chữ ký HMAC-SHA512 cho giao dịch.
     * Lưu ý: VNPay yêu cầu số tiền nhân 100 (đơn vị xu) và thời hạn thanh toán 15 phút theo giờ Việt Nam.
     */
    public static String createPaymentUrl(HttpServletRequest req, VnPayConfig config, ThanhToan payment) {
        LocalDateTime now = LocalDateTime.now(VN_ZONE);
        Map<String, String> fields = new TreeMap<>();
        fields.put("vnp_Version", "2.1.0");
        fields.put("vnp_Command", "pay");
        fields.put("vnp_TmnCode", config.tmnCode());
        fields.put("vnp_Amount", payment.getTienThanhToan().multiply(BigDecimal.valueOf(100)).toBigIntegerExact().toString());
        fields.put("vnp_CurrCode", "VND");
        fields.put("vnp_TxnRef", payment.getId().toString());
        fields.put("vnp_OrderInfo", "Thanh toan VNP-" + payment.getId() + " don " + payment.getDatPhong().getMaDatPhong());
        fields.put("vnp_OrderType", "other");
        fields.put("vnp_Locale", "vn");
        fields.put("vnp_ReturnUrl", config.returnUrl());
        fields.put("vnp_IpAddr", req.getRemoteAddr());
        fields.put("vnp_CreateDate", VNPAY_TIME.format(now));
        fields.put("vnp_ExpireDate", VNPAY_TIME.format(now.plusMinutes(15)));
        return VnPayUtil.createPaymentUrl(config.paymentUrl(), fields, config.hashSecret());
    }

    /** Xác thực callback khi trình duyệt quay về từ VNPay và hiển thị trang kết quả thanh toán. */
    private void handleReturn(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        CallbackResult result = processCallback(req);
        req.setAttribute("paymentResult", result.message());
        req.setAttribute("paymentSuccess", result.success());
        if (result.paymentId() != null) req.setAttribute("payment", payments.findById(result.paymentId()));
        req.getRequestDispatcher("/vnpay-result.jsp").forward(req, resp);
    }

    /** Xử lý thông báo IPN server-to-server từ VNPay và trả JSON đúng chuẩn RspCode/Message. */
    private void handleIpn(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        CallbackResult result = processCallback(req);
        String code = result.responseCode();
        String message = "00".equals(code) ? "Confirm Success" : result.message();
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write("{\"RspCode\":\"" + json(code) + "\",\"Message\":\"" + json(message) + "\"}");
    }

    /**
     * Xác thực toàn bộ dữ liệu callback từ VNPay (tham số đơn trị, chữ ký, mã merchant,
     * mã giao dịch, số tiền) rồi cập nhật trạng thái thanh toán vào cơ sở dữ liệu.
     */
    private CallbackResult processCallback(HttpServletRequest req) {
        Map<String, String> fields = new HashMap<>();
        // Từ chối tham số lặp lại để tránh sai lệch khi kiểm tra chữ ký
        for (Map.Entry<String, String[]> entry : req.getParameterMap().entrySet()) {
            if (entry.getValue() == null || entry.getValue().length != 1) {
                return new CallbackResult(false, "Dữ liệu trả về không hợp lệ.", null, "97");
            }
            fields.put(entry.getKey(), entry.getValue()[0]);
        }

        VnPayConfig config;
        try {
            config = VnPayConfig.load();
            config.validate();
        } catch (RuntimeException e) {
            log("Không đọc được cấu hình VNPay khi nhận kết quả", e);
            return new CallbackResult(false, "Máy chủ chưa được cấu hình VNPay.", null, "99");
        }
        if (!VnPayUtil.verify(fields, config.hashSecret())
                || !config.tmnCode().equals(fields.get("vnp_TmnCode"))) {
            return new CallbackResult(false, "Chữ ký hoặc mã merchant không hợp lệ.", null, "97");
        }

        Long paymentId;
        try {
            paymentId = Long.valueOf(fields.get("vnp_TxnRef"));
        } catch (RuntimeException e) {
            return new CallbackResult(false, "Không tìm thấy giao dịch thanh toán.", null, "01");
        }
        ThanhToan payment = payments.findById(paymentId);
        if (payment == null) return new CallbackResult(false, "Không tìm thấy giao dịch thanh toán.", paymentId, "01");

        // Đối chiếu số tiền nhân 100 theo quy ước của VNPay trước khi chốt giao dịch
        String amount = fields.get("vnp_Amount");
        String expectedAmount = payment.getTienThanhToan().multiply(BigDecimal.valueOf(100)).toBigIntegerExact().toString();
        if (!expectedAmount.equals(amount)) return new CallbackResult(false, "Số tiền trả về không khớp giao dịch.", paymentId, "04");

        // Chỉ coi là thanh toán thành công khi cả mã phản hồi và trạng thái giao dịch đều là "00"
        boolean paid = "00".equals(fields.get("vnp_ResponseCode"))
                && "00".equals(fields.get("vnp_TransactionStatus"));
        boolean applied;
        try {
            applied = payments.capNhatKetQuaVnPay(paymentId, amount, paid, parsePayDate(fields.get("vnp_PayDate")));
        } catch (RuntimeException e) {
            log("Lỗi ghi nhận callback VNPay", e);
            return new CallbackResult(false, "Không thể cập nhật giao dịch vào cơ sở dữ liệu.", paymentId, "99");
        }
        if (!applied) return new CallbackResult(false, "Giao dịch đã đóng hoặc không khớp dữ liệu đặt phòng.", paymentId, "02");
        if (paid) return new CallbackResult(true, "Thanh toán VNPay thành công.", paymentId, "00");
        return new CallbackResult(false, "Thanh toán chưa thành công (mã " + fields.getOrDefault("vnp_ResponseCode", "99") + ").", paymentId, "00");
    }

    /** Chuyển chuỗi thời gian thanh toán định dạng yyyyMMddHHmmss của VNPay sang LocalDateTime. */
    private LocalDateTime parsePayDate(String value) {
        try { return value == null ? null : LocalDateTime.parse(value, VNPAY_TIME); }
        catch (RuntimeException ignored) { return null; }
    }

    /** Điều hướng về chi tiết đơn đặt phòng (hoặc danh sách đơn nếu thiếu id). */
    private void redirectToBooking(HttpServletRequest req, HttpServletResponse resp, Long id) throws IOException {
        resp.sendRedirect(req.getContextPath() + (id == null ? "/dat-phong" : "/dat-phong?action=chiTiet&id=" + id));
    }

    /** Escape ký tự đặc biệt để ghép chuỗi an toàn vào phản hồi JSON cho VNPay IPN. */
    private String json(String value) {
        return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\r", " ").replace("\n", " ");
    }

    private record CallbackResult(boolean success, String message, Long paymentId, String responseCode) {}
}
