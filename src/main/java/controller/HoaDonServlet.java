package controller;

import entity.KhachHang;
import entity.NhanVien;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import repository.DatPhongRepository;
import repository.HoaDonRepository;
import entity.VaiTro;
import repository.ThanhToanRepository;
import util.FlashMessage;
import util.RequestUtil;

import java.io.IOException;
import java.math.BigDecimal;

/**
 * Servlet quản lý hóa đơn của đơn đặt phòng ({@code /hoa-don}):
 * hiển thị chi tiết hóa đơn, gợi ý/áp dụng mã giảm giá và ghi nhận giao dịch thanh toán tại quầy.
 */
@WebServlet("/hoa-don")
public class HoaDonServlet extends HttpServlet {
    private final HoaDonRepository invoices = new HoaDonRepository();
    private final DatPhongRepository bookings = new DatPhongRepository();
    private final ThanhToanRepository payments = new ThanhToanRepository();

    /**
     * Hiển thị hóa đơn và lịch sử thanh toán của một đơn đặt phòng.
     * Chỉ cho phép nhân viên có thẩm quyền hoặc chính khách hàng sở hữu đơn truy cập.
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        FlashMessage.nap(req);
        var session = req.getSession(false);
        boolean staff = coQuyenNhanVien(session);
        req.setAttribute("laNhanVien", staff);
        boolean customer = session != null && session.getAttribute("currentKhachHang") instanceof KhachHang;
        Long id = RequestUtil.soLong(req, "id");
        Long customerId = customer ? ((KhachHang) session.getAttribute("currentKhachHang")).getId() : null;
        if (!staff && !(customer && bookings.laDonCuaKhachHang(id, customerId))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        try {
            req.setAttribute("datPhong", bookings.layChiTiet(id));
            var booking = (entity.DatPhong) req.getAttribute("datPhong");
            var maRepo = new repository.MaGiamGiaRepository();
            if (booking != null && booking.getIdMaGiamGia() != null)
                req.setAttribute("maGiamGiaApDung", maRepo.findById(booking.getIdMaGiamGia()));
            else if (staff && booking != null)
                req.setAttribute("suggestedInvoiceCoupons", maRepo.goiYMaChoHoaDon(id));
            req.setAttribute("hoaDon", invoices.lapHoaDon(id));
            req.setAttribute("dsThanhToan", payments.layTheoDatPhong(id));
            req.getRequestDispatcher("/quan-ly-thanh-toan/hoa-don.jsp").forward(req, resp);
        } catch (NghiepVuException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }

    /**
     * Xử lý thao tác của nhân viên trên hóa đơn: áp dụng mã giảm giá ({@code apDungMaGiamGia})
     * hoặc ghi nhận thanh toán tiền mặt/chuyển khoản ({@code ghiNhanThanhToan}).
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        var session = req.getSession(false);
        if (!coQuyenNhanVien(session)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Chỉ nhân viên được ghi nhận thanh toán tại hóa đơn.");
            return;
        }
        Long id = RequestUtil.soLong(req, "idDatPhong");
        try {
            String action = req.getParameter("action");
            if ("apDungMaGiamGia".equals(action)) {
                invoices.apDungMaGiamGia(id, RequestUtil.chuoi(req, "maGiamGia"));
                FlashMessage.thanhCong(req, "Đã áp dụng mã giảm giá cho hóa đơn. Số lượt mã đã được cập nhật.");
            } else if (!"ghiNhanThanhToan".equals(action)) {
                throw new NghiepVuException("Thao tác hóa đơn không hợp lệ.");
            } else {
                String method = RequestUtil.chuoi(req, "phuongThuc");
                if (!"Tiền mặt".equals(method) && !"Chuyển khoản".equals(method))
                    throw new NghiepVuException("Chọn Tiền mặt hoặc Chuyển khoản.");
                String rawAmount = RequestUtil.chuoi(req, "soTien");
                BigDecimal amount;
                try { amount = new BigDecimal(rawAmount); }
                catch (RuntimeException e) { throw new NghiepVuException("Số tiền thanh toán không hợp lệ."); }
                BigDecimal received = payments.taoGiaoDichThanhToan(id, method, amount, "Thành công");
                String roundingNote = received.compareTo(amount) > 0 ? " (đã làm tròn lên 1.000 đ)" : "";
                FlashMessage.thanhCong(req, "Đã ghi nhận thanh toán " + received.toPlainString() + " ₫ bằng " + method + roundingNote + ".");
            }
        } catch (NghiepVuException e) {
            FlashMessage.loi(req, e.getMessage());
        } catch (RuntimeException e) {
            log("Không thể ghi nhận thanh toán hóa đơn", e);
            FlashMessage.loi(req, "Không thể ghi nhận thanh toán. Vui lòng thử lại hoặc kiểm tra log máy chủ.");
        }
        resp.sendRedirect(req.getContextPath() + (id == null ? "/dat-phong" : "/hoa-don?id=" + id));
    }

    /**
     * Kiểm tra quyền nhân viên xử lý hóa đơn (ADMIN, QUAN_LY, LE_TAN, KE_TOAN),
     * bao gồm cả tài khoản quản trị không có bản ghi trong bảng nhân viên.
     */
    private boolean coQuyenNhanVien(jakarta.servlet.http.HttpSession session) {
        if (session == null) return false;
        if (session.getAttribute("currentUser") instanceof NhanVien) return true;
        Object roleValue = session.getAttribute("currentRole");
        if (!(roleValue instanceof VaiTro)) {
            Object userValue = session.getAttribute("currentNguoiDung");
            if (userValue instanceof entity.NguoiDung user) roleValue = user.getVaiTro();
        }
        if (!(roleValue instanceof VaiTro role) || role.getMaVaiTro() == null) return false;
        return java.util.Set.of("ADMIN", "QUAN_LY", "LE_TAN", "KE_TOAN")
                .contains(role.getMaVaiTro().trim().toUpperCase(java.util.Locale.ROOT));
    }
}
