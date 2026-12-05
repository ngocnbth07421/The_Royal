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
import java.sql.SQLException;

@WebServlet(name = "KhachHangServlet", value = {
        "/quan-ly-khach-hang/view",
        "/quan-ly-khach-hang/detail",
        "/quan-ly-khach-hang/delete",
        "/quan-ly-khach-hang/lock",
        "/quan-ly-khach-hang/cancel-card",
        "/quan-ly-khach-hang/view-update",
        "/quan-ly-khach-hang/update",
        "/quan-ly-khach-hang/add"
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
                case "/quan-ly-khach-hang/view-update" -> viewUpdate(req, resp);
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

    private void viewUpdate(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long id = RequestUtil.soLong(req, "id");
        if (id == null) throw new NghiepVuException("Thiếu ID khách hàng.");
        KhachHang kh = khachHangRepository.getOne(id);
        if (kh == null) throw new NghiepVuException("Không tìm thấy khách hàng.");
        req.setAttribute("kh", kh);
        req.getRequestDispatcher("/quan-ly-khach-hang/view-update.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String url = req.getServletPath();

        try {
            if ("/quan-ly-khach-hang/add".equals(url)) {
                KhachHang kh = new KhachHang();
                kh.setHoTen(RequestUtil.chuoi(req, "ho_ten"));
                kh.setSoDienThoai(RequestUtil.chuoi(req, "so_dien_thoai"));
                kh.setEmail(RequestUtil.chuoi(req, "email"));
                khachHangRepository.add(kh);
                FlashMessage.thanhCong(req, "Đã thêm khách hàng mới.");
                resp.sendRedirect(req.getContextPath() + "/quan-ly-khach-hang/view");
            } else if ("/quan-ly-khach-hang/lock".equals(url)) {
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
            } else if ("/quan-ly-khach-hang/update".equals(url)) {
                Long id = RequestUtil.soLong(req, "id");
                if (id == null) throw new NghiepVuException("Thiếu ID khách hàng.");
                KhachHang kh = khachHangRepository.getOne(id);
                if (kh == null) throw new NghiepVuException("Không tìm thấy khách hàng.");
                kh.setHoTen(RequestUtil.chuoi(req, "ho_ten"));
                kh.setSoDienThoai(RequestUtil.chuoi(req, "so_dien_thoai"));
                kh.setEmail(RequestUtil.chuoi(req, "email"));
                String trangThai = RequestUtil.chuoi(req, "trang_thai");
                if (trangThai != null) kh.setTrangThai(trangThai);
                khachHangRepository.update(kh);
                FlashMessage.thanhCong(req, "Đã cập nhật thông tin khách hàng.");
                resp.sendRedirect(req.getContextPath() + "/quan-ly-khach-hang/view");
            }
        } catch (NghiepVuException e) {
            FlashMessage.loi(req, e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/quan-ly-khach-hang/view");
        } catch (RuntimeException e) {
            boolean adding = "/quan-ly-khach-hang/add".equals(url);
            log("Không thể " + (adding ? "thêm" : "cập nhật") + " khách hàng trong SQL Server", e);
            FlashMessage.loi(req, thongBaoLoiLuuKhachHang(e, adding));
            resp.sendRedirect(req.getContextPath() + "/quan-ly-khach-hang/view");
        }
    }

    private String thongBaoLoiLuuKhachHang(Throwable error, boolean adding) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sqlException) {
                int code = sqlException.getErrorCode();
                if (code == 2601 || code == 2627) {
                    String detail = sqlException.getMessage();
                    if (detail != null && detail.toLowerCase(java.util.Locale.ROOT).contains("null")) {
                        return "Database đang còn ràng buộc UNIQUE cũ trên id_nguoi_dung, nên không thêm được khách vãng lai. Hãy chạy phần cập nhật khach_hang trong file the_royal_sqlserver.sql rồi thử lại.";
                    }
                    return "Email hoặc số điện thoại đã được sử dụng. Vui lòng kiểm tra lại thông tin khách hàng.";
                }
                if (code == 207 || code == 208) {
                    return "Cấu trúc bảng khách hàng trong SQL Server chưa đồng bộ. Hãy cập nhật database theo file SQL chuẩn rồi thử lại.";
                }
                String state = sqlException.getSQLState();
                if (state != null && state.startsWith("08")) {
                    return "Không kết nối được SQL Server khi lưu khách hàng. Hãy kiểm tra máy chủ/database rồi thử lại.";
                }
            }
            if (cause.getClass().getName().contains("LogicalConnectionManagedImpl")
                    || (cause.getMessage() != null && cause.getMessage().contains("LogicalConnectionManagedImpl")
                    && cause.getMessage().contains("closed"))) {
                return "Kết nối SQL Server/Hibernate đã bị đóng khi lưu khách hàng. Hãy khởi động lại ứng dụng Tomcat; nếu vẫn lỗi, kiểm tra log máy chủ.";
            }
        }
        return adding
                ? "Chưa thêm được khách hàng do lỗi khi ghi SQL Server. Kiểm tra log Tomcat để biết nguyên nhân chi tiết."
                : "Chưa cập nhật được khách hàng do lỗi khi ghi SQL Server. Kiểm tra log Tomcat để biết nguyên nhân chi tiết.";
    }
}
