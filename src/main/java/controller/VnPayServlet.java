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

/** Sandbox checkout entry point and signed VNPay return/IPN handlers. */
@WebServlet(urlPatterns = {"/vnpay/create", "/vnpay/return", "/vnpay/ipn"})
public class VnPayServlet extends HttpServlet {
    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final DateTimeFormatter VNPAY_TIME = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private final ThanhToanRepository payments = new ThanhToanRepository();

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
            Long cardId = RequestUtil.soLong(req, "idTheThanhVien");
            if (cardId != null) {
                if (!customer || !payments.laTheCuaKhach(cardId,
                        ((entity.KhachHang) session.getAttribute("currentKhachHang")).getId()))
                    throw new NghiepVuException("Bạn chỉ có thể nạp tiền vào thẻ thành viên của tài khoản mình.");
                BigDecimal amount;
                try { amount = new BigDecimal(req.getParameter("soTienNap")); }
                catch (RuntimeException e) { throw new NghiepVuException("Số tiền nạp không hợp lệ."); }
                VnPayConfig config = VnPayConfig.load();
                config.validate();
                Long paymentId = payments.taoGiaoDichNapTheVnPay(cardId,
                        ((entity.KhachHang) session.getAttribute("currentKhachHang")).getId(), amount);
                ThanhToan payment = payments.findById(paymentId);
                if (payment == null) throw new NghiepVuException("Không tải được giao dịch nạp thẻ vừa tạo.");
                resp.sendRedirect(createPaymentUrl(req, config, payment));
                return;
            }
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

    public static String createPaymentUrl(HttpServletRequest req, VnPayConfig config, ThanhToan payment) {
        LocalDateTime now = LocalDateTime.now(VN_ZONE);
        Map<String, String> fields = new TreeMap<>();
        fields.put("vnp_Version", "2.1.0");
        fields.put("vnp_Command", "pay");
        fields.put("vnp_TmnCode", config.tmnCode());
        fields.put("vnp_Amount", payment.getTienThanhToan().multiply(BigDecimal.valueOf(100)).toBigIntegerExact().toString());
        fields.put("vnp_CurrCode", "VND");
        fields.put("vnp_TxnRef", payment.getId().toString());
        fields.put("vnp_OrderInfo", payment.getDatPhong() == null
                ? "Nap the thanh vien CARD-" + payment.getTheThanhVien().getId()
                : "Thanh toan VNP-" + payment.getId() + " don " + payment.getDatPhong().getMaDatPhong());
        fields.put("vnp_OrderType", "other");
        fields.put("vnp_Locale", "vn");
        fields.put("vnp_ReturnUrl", config.returnUrl());
        fields.put("vnp_IpAddr", req.getRemoteAddr());
        fields.put("vnp_CreateDate", VNPAY_TIME.format(now));
        fields.put("vnp_ExpireDate", VNPAY_TIME.format(now.plusMinutes(15)));
        return VnPayUtil.createPaymentUrl(config.paymentUrl(), fields, config.hashSecret());
    }

    private void handleReturn(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        CallbackResult result = processCallback(req);
        req.setAttribute("paymentResult", result.message());
        req.setAttribute("paymentSuccess", result.success());
        if (result.paymentId() != null) req.setAttribute("payment", payments.findById(result.paymentId()));
        req.getRequestDispatcher("/vnpay-result.jsp").forward(req, resp);
    }

    private void handleIpn(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        CallbackResult result = processCallback(req);
        String code = result.responseCode();
        String message = "00".equals(code) ? "Confirm Success" : result.message();
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write("{\"RspCode\":\"" + json(code) + "\",\"Message\":\"" + json(message) + "\"}");
    }

    private CallbackResult processCallback(HttpServletRequest req) {
        Map<String, String> fields = new HashMap<>();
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

        String amount = fields.get("vnp_Amount");
        String expectedAmount = payment.getTienThanhToan().multiply(BigDecimal.valueOf(100)).toBigIntegerExact().toString();
        if (!expectedAmount.equals(amount)) return new CallbackResult(false, "Số tiền trả về không khớp giao dịch.", paymentId, "04");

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

    private LocalDateTime parsePayDate(String value) {
        try { return value == null ? null : LocalDateTime.parse(value, VNPAY_TIME); }
        catch (RuntimeException ignored) { return null; }
    }

    private void redirectToBooking(HttpServletRequest req, HttpServletResponse resp, Long id) throws IOException {
        if (req.getParameter("idTheThanhVien") != null) {
            resp.sendRedirect(req.getContextPath() + "/khach-hang#the-thanh-vien");
            return;
        }
        resp.sendRedirect(req.getContextPath() + (id == null ? "/dat-phong" : "/dat-phong?action=chiTiet&id=" + id));
    }

    private String json(String value) {
        return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\r", " ").replace("\n", " ");
    }

    private record CallbackResult(boolean success, String message, Long paymentId, String responseCode) {}
}
