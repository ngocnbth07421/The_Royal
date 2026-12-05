package controller;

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
import java.time.YearMonth;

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
        try {
            repository.tuDongTongKetDoanhThuThangDaDong();
            YearMonth month = parseMonth(req.getParameter("thang"));
            req.setAttribute("thangBaoCao", month.toString());
            req.setAttribute("doanhThuThang", repository.layDoanhThuThang(month));
            req.setAttribute("chiPhiThuCongThang", repository.layChiPhiThuCongThang(month));
            req.setAttribute("luongDaXacNhanThang", repository.layLuongDaXacNhanThang(month));
            req.setAttribute("bangLuongThang", repository.layBangLuongThang(month));
        } catch (java.time.format.DateTimeParseException e) {
            YearMonth month = YearMonth.now();
            req.setAttribute("thangBaoCao", month.toString());
            req.setAttribute("doanhThuThang", repository.layDoanhThuThang(month));
            req.setAttribute("chiPhiThuCongThang", repository.layChiPhiThuCongThang(month));
            req.setAttribute("luongDaXacNhanThang", repository.layLuongDaXacNhanThang(month));
            req.setAttribute("bangLuongThang", repository.layBangLuongThang(month));
        }
        req.setAttribute("danhMucThuChi", repository.layDanhMucChiPhiNhapTay());
        req.setAttribute("giaoDichThuChi", repository.layGiaoDich());
        req.setAttribute("thongKeThanhToan", repository.layThongKeThanhToan());
        req.getRequestDispatcher("/quan-ly-tai-chinh/view.jsp").forward(req, resp);
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        if (!allowed(req, resp)) return;
        try {
            String action = RequestUtil.chuoi(req, "action");
            if ("ghiNhanChiPhi".equals(action)) {
                Long id = RequestUtil.soLong(req, "idDanhMuc");
                BigDecimal amount = new BigDecimal(RequestUtil.chuoi(req, "soTien"));
                YearMonth month = YearMonth.parse(RequestUtil.chuoi(req, "thang"));
                boolean updated = repository.ghiNhanChiPhi(id, month, amount, RequestUtil.chuoi(req, "ghiChu"));
                FlashMessage.thanhCong(req, updated
                        ? "Đã cập nhật tổng chi phí tháng cho danh mục này."
                        : "Đã ghi nhận khoản chi phí theo tháng.");
            } else throw new NghiepVuException("Thao tác không hợp lệ.");
        } catch (NghiepVuException | NumberFormatException e) {
            FlashMessage.loi(req, e instanceof NghiepVuException ? e.getMessage() : "Số tiền hoặc số dư không hợp lệ.");
        } catch (java.time.format.DateTimeParseException e) {
            FlashMessage.loi(req, "Vui lòng chọn tháng hợp lệ.");
        } catch (RuntimeException e) {
            log("Không ghi được thông tin tài chính", e);
            FlashMessage.loi(req, "Không ghi được thông tin. Kiểm tra kết nối cơ sở dữ liệu và thử lại.");
        }
        resp.sendRedirect(req.getContextPath() + "/quan-ly-tai-chinh");
    }

    private YearMonth parseMonth(String value) {
        return value == null || value.isBlank() ? YearMonth.now() : YearMonth.parse(value);
    }
}
