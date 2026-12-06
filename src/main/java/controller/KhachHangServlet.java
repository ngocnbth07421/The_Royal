package controller;

import entity.KhachHang;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import repository.KhachHangRepository;
import util.FlashMessage;
import util.RequestUtil;

import java.io.IOException;

@WebServlet(name = "KhachHangServlet", value = {
        "/quan-ly-khach-hang/view",
        "/quan-ly-khach-hang/detail",
        "/quan-ly-khach-hang/delete",
        "/quan-ly-khach-hang/lock",
        "/quan-ly-khach-hang/cancel-card"
})
public class KhachHangServlet extends HttpServlet {

    private final KhachHangRepository khachHangRepository = new KhachHangRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        FlashMessage.nap(req);
        String url = req.getServletPath();

        try {
            switch (url) {
                case "/quan-ly-khach-hang/detail" -> detail(req, resp);
                case "/quan-ly-khach-hang/delete" -> resp.sendRedirect(req.getContextPath() + "/quan-ly-khach-hang/view");
                default -> view(req, resp);
            }
        } catch (NghiepVuException e) {
            FlashMessage.loi(req, e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/quan-ly-khach-hang/view");
        }
    }

    private void view(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String tuKhoa = RequestUtil.chuoi(req, "tuKhoa");
        String trangThai = RequestUtil.chuoi(req, "trangThai");
        req.setAttribute("tuKhoa", tuKhoa);
        req.setAttribute("trangThai", trangThai);
        req.setAttribute("listKhachHang", khachHangRepository.search(tuKhoa, trangThai));
        req.getRequestDispatcher("/quan-ly-khach-hang/view.jsp").forward(req, resp);
    }

    private void detail(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long id = RequestUtil.soLong(req, "id");
        if (id == null) throw new NghiepVuException("Thiếu ID khách hàng.");
        KhachHang kh = khachHangRepository.getOne(id);
        if (kh == null) throw new NghiepVuException("Không tìm thấy khách hàng.");
        req.setAttribute("kh", kh);
        req.setAttribute("dsDatPhong", khachHangRepository.layLichSuDatPhong(id));
        req.setAttribute("theThanhVien", khachHangRepository.layTheThanhVien(id));
        req.getRequestDispatcher("/quan-ly-khach-hang/detail.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String url = req.getServletPath();

        try {
            if ("/quan-ly-khach-hang/lock".equals(url)) {
                Long id = RequestUtil.soLong(req, "id");
                String status = RequestUtil.chuoi(req, "trangThai");
                if (id == null) throw new NghiepVuException("Thiếu ID khách hàng.");
                khachHangRepository.capNhatTrangThai(id, status);
                FlashMessage.thanhCong(req, "Đã cập nhật trạng thái khách hàng.");
                resp.sendRedirect(req.getContextPath() + "/quan-ly-khach-hang/view");
            } else if ("/quan-ly-khach-hang/cancel-card".equals(url)) {
                entity.VaiTro role = (entity.VaiTro) req.getSession().getAttribute("currentRole");
                String roleCode = role == null ? "" : role.getMaVaiTro();
                if (!"ADMIN".equalsIgnoreCase(roleCode) && !"QUAN_LY".equalsIgnoreCase(roleCode)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Chỉ quản trị viên hoặc quản lý mới được xác nhận hủy thẻ.");
                    return;
                }
                if (!"true".equals(req.getParameter("xacNhanQuanLy")))
                    throw new NghiepVuException("Quản lý phải xác nhận việc hủy thẻ trước khi chi trả số dư.");
                Long id = RequestUtil.soLong(req, "id");
                if (id == null) throw new NghiepVuException("Thiếu ID khách hàng.");
                java.math.BigDecimal payout = khachHangRepository.huyTheVaHoanSoDuBangTienMat(id);
                FlashMessage.thanhCong(req, "Đã đóng thẻ theo xác nhận của quản lý; số dư chi trả bằng tiền mặt: " + payout.toPlainString() + " ₫.");
                resp.sendRedirect(req.getContextPath() + "/quan-ly-khach-hang/detail?id=" + id);
            }
        } catch (NghiepVuException e) {
            FlashMessage.loi(req, e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/quan-ly-khach-hang/view");
        } catch (RuntimeException e) {
            log("Không thể cập nhật thao tác khách hàng trong SQL Server", e);
            FlashMessage.loi(req, "Chưa cập nhật được thao tác khách hàng. Vui lòng kiểm tra log Tomcat.");
            resp.sendRedirect(req.getContextPath() + "/quan-ly-khach-hang/view");
        }
    }
}
