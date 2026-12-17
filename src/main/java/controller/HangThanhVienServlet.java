package controller;

import entity.HangThanhVien;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import repository.HangThanhVienRepository;
import util.FlashMessage;

import java.io.IOException;

/**
 * Servlet quản lý cấu hình hạng thành viên ({@code /quan-ly-hang-thanh-vien}):
 * hiển thị danh sách hạng, tạo/cập nhật mức ưu đãi và xóa hạng kèm xét lại thẻ thành viên.
 * Chỉ dành cho vai trò {@code ADMIN} và {@code QUAN_LY}.
 */
@WebServlet("/quan-ly-hang-thanh-vien")
public class HangThanhVienServlet extends HttpServlet {
    private final HangThanhVienRepository repository = new HangThanhVienRepository();

    /**
     * Hiển thị danh sách hạng thành viên và nạp thông tin hạng cần chỉnh sửa (nếu có tham số {@code edit}).
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        if (!coQuyenQuanTri(req, resp)) return;
        FlashMessage.nap(req);
        req.setAttribute("dsHang", repository.getAll());
        String edit = req.getParameter("edit");
        if (edit != null && !edit.isBlank()) {
            try {
                HangThanhVien hang = repository.getOne(Long.valueOf(edit));
                if (hang == null) throw new NumberFormatException();
                req.setAttribute("hangSua", hang);
            } catch (NumberFormatException e) {
                FlashMessage.loi(req, "Hạng thành viên cần sửa không hợp lệ.");
                resp.sendRedirect(req.getContextPath() + "/quan-ly-hang-thanh-vien");
                return;
            }
        }
        req.setAttribute("tieuDe", "Quản lý hạng thành viên");
        req.setAttribute("menu", "khach-hang");
        req.setAttribute("useBootstrap", true);
        req.getRequestDispatcher("/quan-ly-hang-thanh-vien/view.jsp").forward(req, resp);
    }

    /**
     * Xử lý thêm/cập nhật ({@code action=luu}) hoặc xóa hạng thành viên ({@code action=xoa}).
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        if (!coQuyenQuanTri(req, resp)) return;
        try {
            String action = req.getParameter("action");
            if ("luu".equals(action)) {
                HangThanhVien hang = new HangThanhVien();
                hang.setIdHangThanhVien(parseOptionalLong(req.getParameter("id")));
                hang.setMaHangThanhVien(required(req.getParameter("maHang"), "Vui lòng nhập mã hạng.").toUpperCase(java.util.Locale.ROOT));
                hang.setTenHangThanhVien(required(req.getParameter("tenHang"), "Vui lòng nhập tên hạng."));
                hang.setSoDemToiThieu(parseInteger(req.getParameter("soDem"), "Số đêm tối thiểu không hợp lệ."));
                hang.setPhanTramGiamGiaPhong(parsePercent(req.getParameter("giamPhong"), "Phần trăm giảm giá phòng"));
                hang.setPhanTramGiamGiaDichVu(parsePercent(req.getParameter("giamDichVu"), "Phần trăm giảm giá dịch vụ"));
                if (!hang.getMaHangThanhVien().matches("[A-Z]+(?:_[A-Z]+)*") || hang.getMaHangThanhVien().length() > 20)
                    throw new NghiepVuException("Mã hạng phải viết hoa, không dấu; các từ cách nhau bằng dấu gạch dưới, ví dụ KIM_CUONG.");
                if (hang.getIdHangThanhVien() != null) {
                    HangThanhVien current = repository.getOne(hang.getIdHangThanhVien());
                    if (current == null) throw new NghiepVuException("Không tìm thấy hạng thành viên cần sửa.");
                    // Bảo vệ mã hạng mặc định HOI_VIEN để không làm gãy logic cấp thẻ mặc định.
                    if ("HOI_VIEN".equalsIgnoreCase(current.getMaHangThanhVien())
                            && !"HOI_VIEN".equals(hang.getMaHangThanhVien()))
                        throw new NghiepVuException("Không thể đổi mã hạng Hội viên mặc định của hệ thống.");
                }
                if (hang.getTenHangThanhVien().length() > 50) throw new NghiepVuException("Tên hạng tối đa 50 ký tự.");
                if (hang.getSoDemToiThieu() < 0 || hang.getSoDemToiThieu() > 366)
                    throw new NghiepVuException("Số đêm tối thiểu phải từ 0 đến 366.");
                repository.luuHang(hang);
                FlashMessage.thanhCong(req, hang.getIdHangThanhVien() == null ? "Đã thiết lập hạng thành viên." : "Đã cập nhật hạng thành viên.");
            } else if ("xoa".equals(action)) {
                Long id = parseOptionalLong(req.getParameter("id"));
                if (id == null) throw new NghiepVuException("Thiếu ID hạng cần xóa.");
                int cardCount = repository.xoaHangVaXetLaiThe(id);
                FlashMessage.thanhCong(req, "Đã xóa hạng thành viên và xét lại hạng cho " + cardCount + " thẻ đang sử dụng hạng này.");
            } else {
                throw new NghiepVuException("Thao tác không hợp lệ.");
            }
        } catch (NghiepVuException e) {
            FlashMessage.loi(req, e.getMessage());
        } catch (RuntimeException e) {
            log("Không thể cập nhật hạng thành viên", e);
            FlashMessage.loi(req, "Không thể lưu hạng thành viên. Vui lòng kiểm tra mã hạng và dữ liệu nhập.");
        }
        resp.sendRedirect(req.getContextPath() + "/quan-ly-hang-thanh-vien");
    }

    /**
     * Kiểm tra quyền quản trị (chỉ ADMIN hoặc QUAN_LY); tự trả lỗi 403 nếu không đủ quyền.
     */
    private boolean coQuyenQuanTri(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Object value = req.getSession().getAttribute("currentRole");
        String code = value instanceof entity.VaiTro role ? role.getMaVaiTro() : "";
        if ("ADMIN".equalsIgnoreCase(code) || "QUAN_LY".equalsIgnoreCase(code)) return true;
        resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền quản lý hạng thành viên.");
        return false;
    }

    /** Kiểm tra chuỗi bắt buộc không rỗng và trả về giá trị đã cắt khoảng trắng. */
    private static String required(String value, String message) {
        if (value == null || value.isBlank()) throw new NghiepVuException(message);
        return value.trim();
    }

    /** Chuyển chuỗi ID tùy chọn sang {@link Long}; ném {@link NghiepVuException} nếu sai định dạng. */
    private static Long parseOptionalLong(String value) {
        if (value == null || value.isBlank()) return null;
        try { return Long.valueOf(value); }
        catch (RuntimeException e) { throw new NghiepVuException("ID hạng không hợp lệ."); }
    }

    /** Chuyển chuỗi sang số nguyên; ném {@link NghiepVuException} với thông báo tùy chỉnh nếu không hợp lệ. */
    private static Integer parseInteger(String value, String message) {
        try { return Integer.valueOf(value); } catch (RuntimeException e) { throw new NghiepVuException(message); }
    }

    /** Chuyển chuỗi phần trăm giảm giá sang {@link Short} và kiểm tra nằm trong khoảng 0..100%. */
    private static Short parsePercent(String value, String label) {
        try {
            int percent = Integer.parseInt(value);
            if (percent < 0 || percent > 100) throw new NumberFormatException();
            return (short) percent;
        } catch (RuntimeException e) {
            throw new NghiepVuException(label + " phải từ 0 đến 100%.");
        }
    }
}
