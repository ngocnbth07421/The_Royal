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
        "/quan-ly-khach-hang/create",
        "/quan-ly-khach-hang/detail",
        "/quan-ly-khach-hang/lock",
        "/quan-ly-khach-hang/cancel-card",
        "/quan-ly-khach-hang/create-card",
        "/quan-ly-khach-hang/card-status"
})
public class KhachHangServlet extends HttpServlet {

    private final KhachHangRepository khachHangRepository = new KhachHangRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if (!coQuyenQuanLyKhachHang(req, resp)) return;
        FlashMessage.nap(req);
        String url = req.getServletPath();

        try {
            switch (url) {
                case "/quan-ly-khach-hang/detail" -> detail(req, resp);
                default -> view(req, resp);
            }
        } catch (NghiepVuException e) {
            FlashMessage.loi(req, e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/quan-ly-khach-hang/view");
        }
    }

    private void view(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        repository.HangThanhVienRepository.capNhatTatCaHangTheoNam();
        String tuKhoa = RequestUtil.chuoi(req, "tuKhoa");
        String trangThai = RequestUtil.chuoi(req, "trangThai");
        String hangThanhVien = RequestUtil.chuoi(req, "hangThanhVien");
        req.setAttribute("tuKhoa", tuKhoa);
        req.setAttribute("trangThai", trangThai);
        req.setAttribute("hangThanhVien", hangThanhVien);
        req.setAttribute("dsHangThanhVien", new repository.HangThanhVienRepository().getAll());
        req.setAttribute("tierNamesByCustomer", khachHangRepository.layTenHangHienTaiTheoKhachHang());
        req.setAttribute("listKhachHang", khachHangRepository.search(tuKhoa, trangThai, hangThanhVien));
        Object draft = req.getSession().getAttribute("khachHangMoiDraft");
        if (draft != null) {
            req.setAttribute("khachHangMoiDraft", draft);
            req.getSession().removeAttribute("khachHangMoiDraft");
        }
        req.getRequestDispatcher("/quan-ly-khach-hang/view.jsp").forward(req, resp);
    }

    private void detail(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long id = RequestUtil.soLong(req, "id");
        if (id == null) throw new NghiepVuException("Thiếu ID khách hàng.");
        KhachHang kh = khachHangRepository.getOne(id);
        if (kh == null) throw new NghiepVuException("Không tìm thấy khách hàng.");
        repository.HangThanhVienRepository.capNhatTatCaHangTheoNam();
        req.setAttribute("kh", kh);
        req.setAttribute("dsDatPhong", khachHangRepository.layLichSuDatPhong(id));
        req.setAttribute("theThanhVien", khachHangRepository.layTheThanhVien(id));
        req.getRequestDispatcher("/quan-ly-khach-hang/detail.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if (!coQuyenQuanLyKhachHang(req, resp)) return;
        String url = req.getServletPath();

        try {
            if ("/quan-ly-khach-hang/create".equals(url)) {
                KhachHang kh = new KhachHang();
                kh.setHoTen(req.getParameter("hoTen"));
                kh.setSoDienThoai(req.getParameter("soDienThoai"));
                kh.setEmail(req.getParameter("email"));
                kh.setTrangThai("HOAT_DONG");
                khachHangRepository.add(kh, "123456");
                req.getSession().removeAttribute("khachHangMoiDraft");
                FlashMessage.thanhCong(req, "Đã thêm khách hàng, tạo/liên kết tài khoản người dùng và khởi tạo thẻ thành viên.");
                resp.sendRedirect(req.getContextPath() + "/quan-ly-khach-hang/view");
                return;
            }
            if (url.equals("/quan-ly-khach-hang/create-card") || url.equals("/quan-ly-khach-hang/card-status")) {
                if (!coQuyenQuanLyThe(req)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Chỉ quản trị viên hoặc quản lý được thao tác thẻ thành viên.");
                    return;
                }
                Long id = RequestUtil.soLong(req, "id");
                if (id == null) throw new NghiepVuException("Thiếu ID khách hàng.");
                if (url.endsWith("create-card")) {
                    khachHangRepository.taoTheThanhVien(id);
                    FlashMessage.thanhCong(req, "Đã tạo thẻ thành viên và mã QR.");
                } else {
                    khachHangRepository.capNhatTrangThaiThe(id, RequestUtil.chuoi(req, "action"));
                    FlashMessage.thanhCong(req, "Đã cập nhật trạng thái thẻ thành viên.");
                }
                resp.sendRedirect(req.getContextPath() + "/quan-ly-khach-hang/detail?id=" + id);
                return;
            }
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
            luuBanNhapKhachHang(req, url);
            FlashMessage.loi(req, e.getMessage());
            redirectSauThaoTacThe(req, resp, url);
        } catch (RuntimeException e) {
            log("Không thể cập nhật thao tác khách hàng trong SQL Server", e);
            luuBanNhapKhachHang(req, url);
            FlashMessage.loi(req, "Chưa cập nhật được thao tác khách hàng. Vui lòng kiểm tra log Tomcat.");
            redirectSauThaoTacThe(req, resp, url);
        }
    }

    private void luuBanNhapKhachHang(HttpServletRequest req, String url) {
        if (!"/quan-ly-khach-hang/create".equals(url)) return;
        java.util.Map<String, String> draft = new java.util.HashMap<>();
        draft.put("hoTen", req.getParameter("hoTen") == null ? "" : req.getParameter("hoTen"));
        draft.put("soDienThoai", req.getParameter("soDienThoai") == null ? "" : req.getParameter("soDienThoai"));
        draft.put("email", req.getParameter("email") == null ? "" : req.getParameter("email"));
        req.getSession().setAttribute("khachHangMoiDraft", draft);
    }

    private boolean coQuyenQuanLyThe(HttpServletRequest req) {
        entity.VaiTro role = (entity.VaiTro) req.getSession().getAttribute("currentRole");
        String code = role == null ? "" : role.getMaVaiTro();
        return "ADMIN".equalsIgnoreCase(code) || "QUAN_LY".equalsIgnoreCase(code);
    }

    private boolean coQuyenQuanLyKhachHang(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        jakarta.servlet.http.HttpSession session = req.getSession(false);
        Object roleValue = session == null ? null : session.getAttribute("currentRole");
        String roleCode = roleValue instanceof entity.VaiTro role ? role.getMaVaiTro() : "";
        if ("ADMIN".equalsIgnoreCase(roleCode) || "QUAN_LY".equalsIgnoreCase(roleCode)) return true;
        // Customer accounts and expired sessions must never open the internal CRM pages.
        resp.sendRedirect(req.getContextPath() + "/");
        return false;
    }

    private void redirectSauThaoTacThe(HttpServletRequest req, HttpServletResponse resp, String url) throws IOException {
        if (url.endsWith("create-card") || url.endsWith("card-status") || url.endsWith("cancel-card")) {
            String id = req.getParameter("id");
            if (id != null && id.matches("\\d+")) {
                resp.sendRedirect(req.getContextPath() + "/quan-ly-khach-hang/detail?id=" + id);
                return;
            }
        }
        resp.sendRedirect(req.getContextPath() + "/quan-ly-khach-hang/view");
    }
}
