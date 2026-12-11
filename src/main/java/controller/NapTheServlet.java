package controller;

import entity.VaiTro;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import repository.ThanhToanRepository;
import util.FlashMessage;
import util.RequestUtil;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@WebServlet("/thanh-toan/nap-the")
public class NapTheServlet extends HttpServlet {
    private final ThanhToanRepository repo = new ThanhToanRepository();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!coQuyen(req.getSession(false))) { resp.sendError(403); return; }
        req.setCharacterEncoding("UTF-8"); FlashMessage.nap(req);
        String keyword = java.util.Optional.ofNullable(RequestUtil.chuoi(req, "tuKhoaThe")).orElse("");
        req.setAttribute("tuKhoaThe", keyword);
        req.setAttribute("dsTheNap", keyword.isBlank() ? List.of() : repo.timTheDeNap(keyword));
        req.setAttribute("tieuDe", "Nạp tiền thẻ thành viên");
        req.setAttribute("menu", "thanh-toan"); req.setAttribute("useBootstrap", true);
        req.getRequestDispatcher("/quan-ly-thanh-toan/nap-the.jsp").forward(req, resp);
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!coQuyen(req.getSession(false))) { resp.sendError(403); return; }
        req.setCharacterEncoding("UTF-8");
        try {
            Long cardId = RequestUtil.soLong(req, "idThe");
            String rawAmount = req.getParameter("soTien") == null ? "" : req.getParameter("soTien").replace(".", "").trim();
            BigDecimal amount = new BigDecimal(rawAmount);
            String method = RequestUtil.chuoi(req, "phuongThuc");
            if ("VNPay".equalsIgnoreCase(method)) {
                util.VnPayConfig config = util.VnPayConfig.load();
                config.validate();
                Long paymentId = repo.taoGiaoDichNapTheVnPay(cardId, null, amount);
                entity.ThanhToan payment = repo.findById(paymentId);
                if (payment == null) throw new NghiepVuException("Không tải được giao dịch nạp thẻ vừa tạo.");
                resp.sendRedirect(VnPayServlet.createPaymentUrl(req, config, payment));
                return;
            }
            repo.napTienTaiQuay(cardId, amount, method);
            FlashMessage.thanhCong(req, "Đã nạp " + amount.toPlainString() + " ₫ vào thẻ thành viên.");
        } catch (NghiepVuException | IllegalStateException e) {
            FlashMessage.loi(req, e.getMessage());
        } catch (NumberFormatException e) {
            FlashMessage.loi(req, "Số tiền nạp không hợp lệ.");
        } catch (RuntimeException e) {
            log("Không thể nạp tiền thẻ thành viên", e);
            FlashMessage.loi(req, "Chưa ghi nhận được giao dịch. Vui lòng kiểm tra log máy chủ.");
        }
        resp.sendRedirect(req.getContextPath() + "/thanh-toan/nap-the");
    }

    private boolean coQuyen(HttpSession session) {
        if (session == null) return false;
        if (session.getAttribute("currentUser") instanceof entity.NhanVien) return true;
        Object value = session.getAttribute("currentRole");
        if (!(value instanceof VaiTro role) || role.getMaVaiTro() == null) return false;
        return List.of("ADMIN", "QUAN_LY", "LE_TAN").contains(role.getMaVaiTro().trim().toUpperCase(Locale.ROOT));
    }
}
