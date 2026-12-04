package controller;

import entity.GiaoDichQuy;
import entity.TaiKhoanTaiChinh;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import repository.QuanLyTaiChinhRepository;
import util.FlashMessage;
import util.RequestUtil;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/quan-ly-tai-chinh")
public class QuanLyTaiChinhServlet extends HttpServlet {
    private final QuanLyTaiChinhRepository repository = new QuanLyTaiChinhRepository();

    private boolean allowed(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Object role = req.getSession(false) == null ? null : req.getSession(false).getAttribute("currentRole");
        String code = role instanceof entity.VaiTro r ? r.getMaVaiTro() : "";
        if ("ADMIN".equals(code) || "QUAN_LY".equals(code)) return true;
        resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Chỉ quản trị viên hoặc quản lý được sử dụng chức năng tài chính.");
        return false;
    }

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!allowed(req, resp)) return;
        FlashMessage.nap(req);
        req.setAttribute("taiKhoanTaiChinh", repository.layTaiKhoan());
        req.setAttribute("giaoDichQuy", repository.layGiaoDich());
        req.getRequestDispatcher("/quan-ly-tai-chinh/view.jsp").forward(req, resp);
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        if (!allowed(req, resp)) return;
        try {
            String action = RequestUtil.chuoi(req, "action");
            if ("taoTaiKhoan".equals(action)) {
                TaiKhoanTaiChinh a = new TaiKhoanTaiChinh();
                a.setTenTaiKhoan(RequestUtil.chuoi(req, "tenTaiKhoan"));
                a.setLoaiTaiKhoan("NGAN_HANG");
                a.setTenNganHang(RequestUtil.chuoi(req, "tenNganHang"));
                a.setSoTaiKhoan(RequestUtil.chuoi(req, "soTaiKhoan"));
                a.setSoDuDauKy(new BigDecimal(RequestUtil.chuoi(req, "soDuDauKy")));
                repository.taoTaiKhoan(a);
                FlashMessage.thanhCong(req, "Đã thêm tài khoản ngân hàng.");
            } else if ("ghiNhan".equals(action)) {
                Long id = RequestUtil.soLong(req, "idTaiKhoan");
                BigDecimal amount = new BigDecimal(RequestUtil.chuoi(req, "soTien"));
                repository.ghiNhan(id, RequestUtil.chuoi(req, "loaiGiaoDich"), amount, RequestUtil.chuoi(req, "ghiChu"));
                FlashMessage.thanhCong(req, "Đã ghi nhận khoản thu chi.");
            } else if ("doiTrangThai".equals(action)) {
                repository.doiTrangThai(RequestUtil.soLong(req, "id"), RequestUtil.chuoi(req, "trangThai"));
                FlashMessage.thanhCong(req, "Đã cập nhật trạng thái tài khoản.");
            } else throw new NghiepVuException("Thao tác không hợp lệ.");
        } catch (NghiepVuException | NumberFormatException e) {
            FlashMessage.loi(req, e instanceof NghiepVuException ? e.getMessage() : "Số tiền hoặc số dư không hợp lệ.");
        } catch (RuntimeException e) {
            log("Không ghi được thông tin tài chính", e);
            FlashMessage.loi(req, "Không ghi được thông tin. Kiểm tra kết nối cơ sở dữ liệu và thử lại.");
        }
        resp.sendRedirect(req.getContextPath() + "/quan-ly-tai-chinh");
    }
}
