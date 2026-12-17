package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import repository.ThanhToanRepository;
import util.FlashMessage;
import util.RequestUtil;

import java.io.IOException;
import java.math.BigDecimal;

/**
 * Servlet quản lý tra cứu giao dịch thanh toán và xác nhận thu tiền cọc bằng tiền mặt tại quầy.
 */
@WebServlet("/thanh-toan")
public class ThanhToanServlet extends HttpServlet {
    private static final String VIEW = "/quan-ly-thanh-toan/";
    private final ThanhToanRepository service = new ThanhToanRepository();

    /** Nạp thông báo flash và hiển thị danh sách giao dịch thanh toán theo bộ lọc. */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        FlashMessage.nap(req);
        hienDanhSach(req, resp);
    }

    /**
     * Xử lý yêu cầu POST: chỉ cho phép nhân viên xác nhận thu tiền cọc tiền mặt;
     * các thao tác thanh toán khác phải thực hiện trong chi tiết đơn đặt phòng.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action") == null ? "" : req.getParameter("action");
        if ("thuCocTienMat".equals(action)) {
            var session = req.getSession(false);
            if (!coQuyenThuTienMat(session)) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Chỉ nhân viên mới được xác nhận thu tiền cọc tại quầy.");
                return;
            }
            Long idDatPhong = RequestUtil.soLong(req, "idDatPhong");
            try {
                BigDecimal received = service.thuTienCocTienMat(idDatPhong);
                FlashMessage.thanhCong(req, "Đã xác nhận thu " + received.toPlainString() + " ₫ tiền cọc bằng tiền mặt.");
            } catch (NghiepVuException e) {
                FlashMessage.loi(req, e.getMessage());
            } catch (RuntimeException e) {
                log("Không thể ghi nhận tiền cọc tiền mặt", e);
                FlashMessage.loi(req, "Chưa ghi nhận được tiền cọc. Vui lòng kiểm tra log Tomcat.");
            }
            resp.sendRedirect(req.getContextPath() + (idDatPhong == null
                    ? "/thanh-toan" : "/dat-phong?action=chiTiet&id=" + idDatPhong));
            return;
        }
        resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                "Giao dịch thanh toán chỉ được tra cứu tại đây. Hãy thao tác thanh toán trong chi tiết đơn đặt phòng.");
    }

    /**
     * Kiểm tra phiên hiện tại có quyền xác nhận thu tiền cọc tại quầy hay không
     * (nhân viên đang đăng nhập hoặc vai trò thuộc ADMIN, QUAN_LY, LE_TAN, KE_TOAN).
     */
    private boolean coQuyenThuTienMat(jakarta.servlet.http.HttpSession session) {
        if (session == null) return false;
        if (session.getAttribute("currentUser") instanceof entity.NhanVien) return true;
        Object roleValue = session.getAttribute("currentRole");
        if (!(roleValue instanceof entity.VaiTro)) {
            Object accountValue = session.getAttribute("currentNguoiDung");
            if (accountValue instanceof entity.NguoiDung account) roleValue = account.getVaiTro();
        }
        if (!(roleValue instanceof entity.VaiTro role) || role.getMaVaiTro() == null) return false;
        return java.util.Set.of("ADMIN", "QUAN_LY", "LE_TAN", "KE_TOAN")
                .contains(role.getMaVaiTro().trim().toUpperCase(java.util.Locale.ROOT));
    }

    /** Truy vấn danh sách giao dịch thanh toán theo từ khóa, phương thức, trạng thái và chuyển tiếp sang JSP. */
    private void hienDanhSach(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String tuKhoa = RequestUtil.chuoi(req, "tuKhoa");
        String phuongThuc = RequestUtil.chuoi(req, "phuongThucLoc");
        String trangThai = RequestUtil.chuoi(req, "trangThaiLoc");
        req.setAttribute("tuKhoa", tuKhoa);
        req.setAttribute("phuongThucLoc", phuongThuc);
        req.setAttribute("trangThaiLoc", trangThai);
        req.setAttribute("dsThanhToan", service.search(tuKhoa, phuongThuc, trangThai));
        req.getRequestDispatcher(VIEW + "view.jsp").forward(req, resp);
    }
}
