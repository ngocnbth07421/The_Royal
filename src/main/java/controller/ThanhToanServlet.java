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

@WebServlet("/thanh-toan")
public class ThanhToanServlet extends HttpServlet {
    private static final String VIEW = "/quan-ly-thanh-toan/";
    private final ThanhToanRepository service = new ThanhToanRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        FlashMessage.nap(req);
        hienDanhSach(req, resp);
    }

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

    private boolean coQuyenThuTienMat(jakarta.servlet.http.HttpSession session) {
        if (session == null) return false;
        if (session.getAttribute("currentUser") instanceof entity.NhanVien) return true;
        Object roleValue = session.getAttribute("currentRole");
        if (!(roleValue instanceof entity.VaiTro)) {
            Object accountValue = session.getAttribute("currentNguoiDung");
            if (accountValue instanceof entity.NguoiDung account) roleValue = account.getVaiTro();
        }
        if (!(roleValue instanceof entity.VaiTro role) || role.getMaVaiTro() == null) return false;
        return java.util.Set.of("ADMIN", "QUAN_LY", "LE_TAN")
                .contains(role.getMaVaiTro().trim().toUpperCase(java.util.Locale.ROOT));
    }

    private void hienDanhSach(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String tuKhoa = RequestUtil.chuoi(req, "tuKhoa");
        String phuongThuc = RequestUtil.chuoi(req, "phuongThucLoc");
        String trangThai = RequestUtil.chuoi(req, "trangThaiLoc");
        String idTheLoc = RequestUtil.chuoi(req, "idTheLoc");
        Long idDatPhongLoc = RequestUtil.soLong(req, "idDatPhongLoc");
        req.setAttribute("tuKhoa", tuKhoa);
        req.setAttribute("phuongThucLoc", phuongThuc);
        req.setAttribute("trangThaiLoc", trangThai);
        req.setAttribute("idTheLoc", idTheLoc);
        req.setAttribute("idDatPhongLoc", idDatPhongLoc);
        req.setAttribute("dsThanhToan", service.search(tuKhoa, phuongThuc, trangThai, idTheLoc, idDatPhongLoc));
        req.getRequestDispatcher(VIEW + "view.jsp").forward(req, resp);
    }
}
