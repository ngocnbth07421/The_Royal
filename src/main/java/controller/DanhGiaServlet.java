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

@WebServlet(name = "danh_giaServlet",value = {
        "/quan-ly-danh-gia/view",
        "/quan-ly-danh-gia/add",
        "/quan-ly-danh-gia/hide",
        "/quan-ly-danh-gia/reply",
        "/quan-ly-danh-gia/detail"
})
public class DanhGiaServlet extends HttpServlet {
    DanhGiaRepository DanhGiaRepository = new DanhGiaRepository();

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
        }else if(dg.contains("update")){
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }else if(dg.contains("hide")){
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }else if(dg.contains("detail")){
            detail(req,resp);
        }
    }
    private void view(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String tuKhoa = util.RequestUtil.chuoi(req, "tuKhoa");
        String diemStr = util.RequestUtil.chuoi(req, "diem");
        Integer diem = null;
        if (diemStr != null) {
            try { diem = Integer.valueOf(diemStr); } catch (NumberFormatException ignored) {}
        }
        int pageSize = 10;
        int page = 1;
        try { page = Math.max(1, Integer.parseInt(req.getParameter("page"))); }
        catch (RuntimeException ignored) { }
        long totalReviews = DanhGiaRepository.countSearch(tuKhoa, diem);
        int totalPages = Math.max(1, (int) ((totalReviews + pageSize - 1) / pageSize));
        page = Math.min(page, totalPages);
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


    private void detail(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer id = Integer.parseInt(req.getParameter("id"));
        DanhGia dg = DanhGiaRepository.getOne(id);
        req.setAttribute("dg",dg);
        req.setAttribute("listPhong", DanhGiaRepository.getAllPhong());
        req.setAttribute("listkhach_hang", DanhGiaRepository.getAllKhachHang());
        req.getRequestDispatcher("/quan-ly-danh-gia/detail.jsp").forward(req,resp);
    }

    private void viewUpadate(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer id = Integer.parseInt(req.getParameter("id"));
        DanhGia dg = DanhGiaRepository.getOne(id);
        req.setAttribute("dg",dg);
        req.setAttribute("listPhong", DanhGiaRepository.getAllPhong());
        req.setAttribute("listkhach_hang", DanhGiaRepository.getAllKhachHang());
        req.getRequestDispatcher("/quan-ly-danh-gia/update.jsp").forward(req,resp);
    }
    private void update(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Integer id = Integer.parseInt(req.getParameter("id"));
        Long idPhong = Long.parseLong(req.getParameter("idPhong"));
        Integer idKhachHang = Integer.parseInt(req.getParameter("idKhachHang"));
        Integer diemDanhGia= Integer.parseInt(req.getParameter("diemDanhGia"));
        String binhLuan= req.getParameter("binhLuan");
        Boolean biAn = req.getParameter("biAn") !=null;
        String lyDoAn = req.getParameter("lyDoAn");

        DanhGia dg = new DanhGia();
        dg.setIdDanhGia(id);
        dg.setIdPhong(idPhong);
        dg.setIdKhachHang(idKhachHang);
        dg.setDiemDanhGia(diemDanhGia);
        dg.setBinhLuan(binhLuan);
        dg.setBiAn(biAn);
        dg.setLyDoAn(lyDoAn);

        resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED, "Đánh giá không được chỉnh sửa.");
    }

    private void add(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long idPhong = Long.parseLong(req.getParameter("idPhong"));
        Long idDatPhong = util.RequestUtil.soLong(req, "idDatPhong");
        KhachHang sessionCustomer = (KhachHang) req.getSession().getAttribute("currentKhachHang");
        boolean staff = laNhanVienQuanTri(req.getSession(false));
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
        dg.setIdDatPhong(idDatPhong);
        dg.setIdPhong(idPhong);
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

    private boolean coQuyenQuanTri(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        jakarta.servlet.http.HttpSession session = req.getSession(false);
        if (session == null) {
            resp.sendRedirect(req.getContextPath() + "/");
            return false;
        }
        Object roleValue = session.getAttribute("currentRole");
        if (!(roleValue instanceof entity.VaiTro role)) {
            // A restart/redeploy can invalidate the old login session. Send the
            // user to the home page instead of showing a misleading 403 page.
            resp.sendRedirect(req.getContextPath() + "/");
            return false;
        }
        if (laNhanVienQuanTri(req.getSession(false))) return true;
        resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền quản lý đánh giá.");
        return false;
    }

    private boolean laNhanVienQuanTri(jakarta.servlet.http.HttpSession session) {
        if (session == null) return false;
        Object roleValue = session.getAttribute("currentRole");
        if (!(roleValue instanceof entity.VaiTro role)) return false;
        String code = role.getMaVaiTro() == null ? "" : role.getMaVaiTro();
        return "ADMIN".equalsIgnoreCase(code) || "QUAN_LY".equalsIgnoreCase(code) || "LE_TAN".equalsIgnoreCase(code);
    }
}

