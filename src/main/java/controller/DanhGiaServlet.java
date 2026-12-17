package controller;

import entity.KhachHang;
import entity.DanhGia;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import repository.DanhGiaRepository;

import java.io.IOException;

/**
 * Servlet quản lý đánh giá của khách hàng: xem danh sách, xem chi tiết,
 * gửi đánh giá sau khi trả phòng, ẩn/hiện đánh giá và phản hồi từ quản trị.
 */
@WebServlet(name = "danh_giaServlet",value = {
        "/quan-ly-danh-gia/view",
        "/quan-ly-danh-gia/add",
        "/quan-ly-danh-gia/hide",
        "/quan-ly-danh-gia/reply",
        "/quan-ly-danh-gia/detail"
})
public class DanhGiaServlet extends HttpServlet {
    DanhGiaRepository DanhGiaRepository = new DanhGiaRepository();

    /**
     * Điều phối các yêu cầu GET: xem danh sách/chi tiết (nhân viên quản trị)
     * hoặc mở form gửi đánh giá (khách hàng đã đăng nhập).
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        util.FlashMessage.nap(req);
        String dg = req.getRequestURI();
        if ((dg.contains("view") || dg.contains("detail")) && !coQuyenQuanTri(req, resp)) return;
        if (dg.contains("add") && req.getSession().getAttribute("currentKhachHang") == null) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Chỉ khách hàng đã đăng nhập mới được gửi đánh giá.");
            return;
        }
        if (dg.contains("view")){
            view(req,resp);
        }else if(dg.contains("add")){
            showAddForm(req,resp);
        }else if(dg.contains("hide")){
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }else if(dg.contains("detail")){
            detail(req,resp);
        }
    }
    /**
     * Hiển thị danh sách đánh giá có tìm kiếm theo từ khóa, lọc theo số sao và phân trang.
     */
    private void view(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String tuKhoa = util.RequestUtil.chuoi(req, "tuKhoa"); // Từ khóa tìm kiếm (có thể null/rỗng).
        String diemStr = util.RequestUtil.chuoi(req, "diem");// Điểm lọc, dạng chuỗi lấy từ request.
        Integer diem = null;
        if (diemStr != null) {
            try { diem = Integer.valueOf(diemStr); } catch (NumberFormatException ignored) {}
        }
        int pageSize = 10;// Số đánh giá hiển thị mỗi trang (cố định = 10).
        int page = 1;
        try { page = Math.max(1, Integer.parseInt(req.getParameter("page"))); }
        catch (RuntimeException ignored) { }
        long totalReviews = DanhGiaRepository.countSearch(tuKhoa, diem);
        // Math.max(1, ...) đảm bảo luôn có ít nhất 1 trang, kể cả khi không có dữ liệu.
        int totalPages = Math.max(1, (int) ((totalReviews + pageSize - 1) / pageSize));
        page = Math.min(page, totalPages);
        // Nếu người dùng truyền page vượt quá số trang thực tế -> ghim về trang cuối.
        req.setAttribute("tuKhoa", tuKhoa);
        req.setAttribute("diem", diem);
        req.setAttribute("listdanh_gia", DanhGiaRepository.search(tuKhoa, diem, page, pageSize));
        req.setAttribute("reviewPage", page);
        req.setAttribute("reviewTotalPages", totalPages);
        req.setAttribute("reviewTotal", totalReviews);
        req.setAttribute("checkedOutReviewBookings", DanhGiaRepository.getCheckedOutBookingsForReview());
        req.setAttribute("listPhong", DanhGiaRepository.getAllPhong());
        req.setAttribute("listkhach_hang", DanhGiaRepository.getAllKhachHang());
        req.getRequestDispatcher("/quan-ly-danh-gia/view.jsp").forward(req,resp);
    }

    /** Xử lý endpoint "detail": hiển thị chi tiết đầy đủ của 1 đánh giá theo id truyền vào trên URL. */
    private void detail(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer id = Integer.parseInt(req.getParameter("id"));
        DanhGia dg = DanhGiaRepository.getOne(id);
        req.setAttribute("dg",dg);
        req.setAttribute("listPhong", DanhGiaRepository.getAllPhong());
        req.setAttribute("listkhach_hang", DanhGiaRepository.getAllKhachHang());
        req.getRequestDispatcher("/quan-ly-danh-gia/detail.jsp").forward(req,resp);
    }

    /**
     * Lưu đánh giá mới từ khách hàng (hoặc do nhân viên quản trị nhập thay trên trang quản lý).
     */
    private void add(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long idPhong = util.RequestUtil.soLong(req, "idPhong");
        Long idDatPhongChiTiet = util.RequestUtil.soLong(req, "idDatPhongChiTiet");
        KhachHang sessionCustomer = (KhachHang) req.getSession().getAttribute("currentKhachHang");
        boolean staff = laNhanVienQuanTri(req.getSession(false)); // Kiểm tra người đang thao tác có phải nhân viên không.

        Long customerId = staff && util.RequestUtil.soLong(req, "idKhachHang") != null
                ? util.RequestUtil.soLong(req, "idKhachHang")
                : (sessionCustomer != null ? sessionCustomer.getId() : null);

        if (customerId == null) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Chỉ khách hàng đã đăng nhập hoặc nhân viên mới được tạo đánh giá.");
            return;
        }

        Integer idKhachHang = Math.toIntExact(customerId);
        Integer diemDanhGia = Integer.parseInt(req.getParameter("diemDanhGia"));
        String binhLuan = req.getParameter("binhLuan");
        boolean anDanh = req.getParameter("anDanh") != null;

        DanhGia dg = new DanhGia();
        dg.setIdDatPhongChiTiet(idDatPhongChiTiet);
        if (idPhong != null) dg.setIdPhong(idPhong);
        dg.setIdKhachHang(idKhachHang);
        dg.setDiemDanhGia(diemDanhGia);
        dg.setBinhLuan(binhLuan);
        dg.setAnDanh(anDanh);
        dg.setBiAn(false);
        dg.setLyDoAn(null);

        DanhGiaRepository.add(dg);
        util.FlashMessage.thanhCong(req, "Đã lưu đánh giá thành công.");
        if ("management".equals(req.getParameter("source"))) {
            resp.sendRedirect(req.getContextPath() + "/quan-ly-danh-gia/view");
        } else {
            resp.sendRedirect(req.getContextPath() + "/quan-ly-phong/detail?id=" + idPhong + "&review=success");
        }
    }
    /**
     * Hiển thị FORM thêm đánh giá (GET /quan-ly-danh-gia/add?idPhong=...).
     * Chỉ cho xem form nếu khách đã đăng nhập VÀ thực sự đã từng ở + trả phòng đó
     * (kiểm tra qua coLichSuTraPhong) -> tránh khách đánh giá "khống" phòng chưa từng ở.
     */
    private void showAddForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        KhachHang customer = (KhachHang) req.getSession().getAttribute("currentKhachHang");
        String roomParam = req.getParameter("idPhong");
        Long roomId;
        try { roomId = Long.valueOf(roomParam); }
        catch (Exception e) { resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Thiếu phòng cần đánh giá."); return; }
        if (customer == null || !DanhGiaRepository.coLichSuTraPhong(customer.getId(), roomId)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Chỉ khách đã check-out phòng này mới được đánh giá.");
            return;
        }
        req.setAttribute("idPhong", roomId);
        req.getRequestDispatcher("/quan-ly-danh-gia/add.jsp").forward(req, resp);
    }


    /**
     * Xử lý các request POST: add (lưu đánh giá), hide (ẩn/hiện), reply (phản hồi).
     * Toàn bộ logic được bọc trong 1 try/catch DÙNG CHUNG: nếu bất kỳ bước nào ném lỗi (validate, DB, ...),
     * sẽ nhảy xuống catch để lưu FlashMessage lỗi rồi redirect về trang phù hợp, tránh hiện trang lỗi 500 xấu xí.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        String dg = req.getRequestURI();
        try {
            if (dg.contains("add")) {
                add(req, resp);
            } else if (dg.contains("hide")) {
                if (!coQuyenQuanTri(req, resp)) return;
                Integer id = Integer.valueOf(req.getParameter("id"));
                boolean hidden = "true".equals(req.getParameter("hidden"));
                DanhGiaRepository.setVisibility(id, hidden, req.getParameter("lyDoAn"));
                resp.sendRedirect(req.getContextPath() + "/quan-ly-danh-gia/view");
            } else if (dg.contains("reply")) {
                if (!coQuyenQuanTri(req, resp)) return;
                Integer id = Integer.valueOf(req.getParameter("id"));
                DanhGiaRepository.reply(id, req.getParameter("phanHoi"));
                util.FlashMessage.thanhCong(req, "Đã gửi phản hồi đánh giá.");
                resp.sendRedirect(req.getContextPath() + "/quan-ly-danh-gia/view");
            }
        } catch (Exception e) {
            String message = e.getMessage();
            if (message == null || message.isBlank()) message = "Thao tác đánh giá thất bại.";
            util.FlashMessage.loi(req, message);
            String roomId = req.getParameter("idPhong");
            if (dg.contains("add") && roomId != null && roomId.matches("\\d+"))
                resp.sendRedirect(req.getContextPath() + "/quan-ly-phong/detail?id=" + roomId);
            else
                resp.sendRedirect(req.getContextPath() + "/quan-ly-danh-gia/view");
        }
    }
    /**
     * Kiểm tra quyền quản trị (dùng cho GET view/detail và POST hide/reply).
     * Trả về true nếu có quyền (cho phép tiếp tục xử lý).
     * Trả về false nếu KHÔNG có quyền -- đồng thời đã TỰ gửi response (redirect hoặc lỗi 403) bên trong hàm này,
     * nên nơi gọi hàm chỉ cần "return" ngay khi nhận false, không cần tự xử lý response thêm.
     */
    private boolean coQuyenQuanTri(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        jakarta.servlet.http.HttpSession session = req.getSession(false);// false = không tự tạo session mới nếu chưa có.
        if (session == null) {
            // Chưa có session nghĩa là chưa từng đăng nhập -> đưa về trang chủ.
            resp.sendRedirect(req.getContextPath() + "/");
            return false;
        }
        Object roleValue = session.getAttribute("currentRole");
        if (!(roleValue instanceof entity.VaiTro role)) {
            // Trường hợp đặc biệt: session tồn tại nhưng không có "currentRole" hợp lệ.
            // Comment gốc giải thích: có thể do server bị restart/redeploy làm session cũ không còn hợp lệ hoàn toàn.
            // Xử lý: đưa về trang chủ thay vì báo lỗi 403 (tránh gây hiểu lầm khó chịu cho người dùng).
            resp.sendRedirect(req.getContextPath() + "/");
            return false;
        }
        if (laNhanVienQuanTri(req.getSession(false))) return true;
        resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền quản lý đánh giá.");
        return false;
    }
    /**
     * Kiểm tra xem session hiện tại có thuộc về 1 trong các vai trò nhân viên quản trị không
     * (ADMIN, QUAN_LY - quản lý, hoặc LE_TAN - lễ tân). So sánh không phân biệt hoa/thường.
     */
    private boolean laNhanVienQuanTri(jakarta.servlet.http.HttpSession session) {
        if (session == null) return false;
        Object roleValue = session.getAttribute("currentRole");
        if (!(roleValue instanceof entity.VaiTro role)) return false;
        String code = role.getMaVaiTro() == null ? "" : role.getMaVaiTro();
        return "ADMIN".equalsIgnoreCase(code) || "QUAN_LY".equalsIgnoreCase(code) || "LE_TAN".equalsIgnoreCase(code);
    }
}

