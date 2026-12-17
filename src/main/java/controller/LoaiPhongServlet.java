package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import repository.LoaiPhongRepository;
import util.FlashMessage;
import util.RequestUtil;

import java.io.IOException;
import java.math.BigDecimal;

/**
 * Servlet quản lý danh mục loại phòng ({@code /loai-phong}):
 * tra cứu/lọc theo từ khóa, hạng phòng, loại giường và thực hiện thêm, cập nhật, xóa loại phòng.
 */
@WebServlet("/loai-phong")
public class LoaiPhongServlet extends HttpServlet {
    private static final String VIEW = "/quan-ly-loai-phong/";
    private final LoaiPhongRepository service = new LoaiPhongRepository();

    /**
     * Điều phối yêu cầu GET: hiển thị danh sách loại phòng (mặc định), trang thêm mới hoặc form chỉnh sửa.
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
resp.setCharacterEncoding("UTF-8");
        FlashMessage.nap(req);
        String action = req.getParameter("action") == null ? "danhSach" : req.getParameter("action");
        switch (action) {
            case "them" -> hienTrangThem(req, resp);
            case "form" -> hienForm(req, resp);
            default -> hienDanhSach(req, resp);
        }
    }

    /**
     * Xử lý yêu cầu POST lưu ({@code luu}) hoặc xóa ({@code xoa}) loại phòng.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
resp.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action") == null ? "" : req.getParameter("action");
        try {
            switch (action) {
                case "luu" -> luu(req, resp);
                case "xoa" -> xoa(req, resp);
                default -> resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "action không hợp lệ");
            }
        } catch (NghiepVuException e) {
            FlashMessage.loi(req, e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/loai-phong");
        }
    }

    /** Hiển thị danh sách loại phòng theo bộ lọc từ khóa, hạng phòng và loại giường. */
    private void hienDanhSach(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String tuKhoa = RequestUtil.chuoi(req, "tuKhoa");
        Long idHangPhong = RequestUtil.soLong(req, "idHangPhong");
        Long idLoaiGiuong = RequestUtil.soLong(req, "idLoaiGiuong");
        req.setAttribute("tuKhoa", tuKhoa);
        req.setAttribute("idHangPhongLoc", idHangPhong);
        req.setAttribute("idLoaiGiuongLoc", idLoaiGiuong);
        req.setAttribute("dsLoaiPhong", service.layDanhSach(tuKhoa, idHangPhong, idLoaiGiuong));
        req.setAttribute("dsHangPhong", service.layDanhSachHangPhong());
        req.setAttribute("dsLoaiGiuong", service.layDanhSachLoaiGiuong());
        req.getRequestDispatcher(VIEW + "view.jsp").forward(req, resp);
    }

    /** Hiển thị form chỉnh sửa loại phòng theo {@code id} cùng danh mục hạng phòng và loại giường. */
    private void hienForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long id = RequestUtil.soLong(req, "id");
        if (id != null) {
            req.setAttribute("loaiPhongSua", service.timTheoId(id));
        }
        req.setAttribute("dsHangPhong", service.layDanhSachHangPhong());
        req.setAttribute("dsLoaiGiuong", service.layDanhSachLoaiGiuong());
        req.getRequestDispatcher(VIEW + "view-update.jsp").forward(req, resp);
    }

    /** Hiển thị trang thêm mới loại phòng kèm danh mục hạng phòng và loại giường. */
    private void hienTrangThem(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("dsHangPhong", service.layDanhSachHangPhong());
        req.setAttribute("dsLoaiGiuong", service.layDanhSachLoaiGiuong());
        req.getRequestDispatcher(VIEW + "add.jsp").forward(req, resp);
    }

    /** Kiểm tra giá mỗi đêm hợp lệ và lưu mới hoặc cập nhật thông tin loại phòng. */
    private void luu(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = RequestUtil.soLong(req, "id");
        String ten = RequestUtil.chuoi(req, "ten");
        String giaMoiDemStr = RequestUtil.chuoi(req, "giaMoiDem");
        String moTa = RequestUtil.chuoi(req, "moTa");
        Long idHangPhong = RequestUtil.soLong(req, "idHangPhong");
        Long idLoaiGiuong = RequestUtil.soLong(req, "idLoaiGiuong");

        BigDecimal giaMoiDem;
        try {
            giaMoiDem = giaMoiDemStr != null ? new BigDecimal(giaMoiDemStr) : null;
        } catch (NumberFormatException e) {
            throw new NghiepVuException("Giá mỗi đêm không hợp lệ.");
        }

        service.luuLoaiPhong(id, ten, giaMoiDem, moTa, idHangPhong, idLoaiGiuong);
        FlashMessage.thanhCong(req, id == null ? "Đã thêm loại phòng mới." : "Đã cập nhật loại phòng.");
        resp.sendRedirect(req.getContextPath() + "/loai-phong");
    }

    /**
     * Xóa loại phòng theo {@code id} và thông báo số phòng bị ảnh hưởng được chuyển sang trạng thái chưa phân loại.
     */
    private void xoa(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = RequestUtil.soLong(req, "id");
        int soPhongChuyenChuaPhanLoai = service.xoaLoaiPhong(id);
        String thongBao = "Đã xóa loại phòng.";
        if (soPhongChuyenChuaPhanLoai > 0)
            thongBao += " " + soPhongChuyenChuaPhanLoai + " phòng đã chuyển sang trạng thái chưa phân loại.";
        FlashMessage.thanhCong(req, thongBao);
        resp.sendRedirect(req.getContextPath() + "/loai-phong");
    }
}
