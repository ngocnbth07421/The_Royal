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
        req.setAttribute("tuKhoa", tuKhoa);
        req.setAttribute("diem", diem);
        req.setAttribute("listdanh_gia", DanhGiaRepository.search(tuKhoa, diem));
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
        KhachHang khachHang = (KhachHang) req.getSession().getAttribute("currentKhachHang");
        if (khachHang == null || khachHang.getId() == null) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Chỉ khách hàng đã đăng nhập mới được gửi đánh giá.");
            return;
        }
        Integer idKhachHang = Math.toIntExact(khachHang.getId());
        Integer diemDanhGia = Integer.parseInt(req.getParameter("diemDanhGia"));
        String binhLuan = req.getParameter("binhLuan");
        Boolean biAn = false;
        String lyDoAn = null;

        DanhGia dg = new DanhGia();
        dg.setIdPhong(idPhong);
        dg.setIdKhachHang(idKhachHang);
        dg.setDiemDanhGia(diemDanhGia);
        dg.setBinhLuan(binhLuan);
        dg.setBiAn(biAn);
        dg.setLyDoAn(lyDoAn);

        DanhGiaRepository.add(dg);
        resp.sendRedirect(req.getContextPath() + "/quan-ly-phong/detail?id=" + idPhong + "&review=success");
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
        String code = role == null ? "" : role.getMaVaiTro();
        if ("ADMIN".equalsIgnoreCase(code) || "QUAN_LY".equalsIgnoreCase(code)) return true;
        resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền quản lý đánh giá.");
        return false;
    }
}

