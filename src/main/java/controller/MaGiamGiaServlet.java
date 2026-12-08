package controller;

import entity.MaGiamGia;
import entity.NhanVien;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import repository.MaGiamGiaRepository;
import repository.HangThanhVienRepository;
import repository.KhachHangRepository;
import repository.KhachHangMaGiamGiaRepository;
import repository.VaiTroRepository;
import util.FlashMessage;
import util.RequestUtil;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

@WebServlet("/ma-giam-gia")
public class MaGiamGiaServlet extends HttpServlet {
    private static final String VIEW = "/quan-ly-ma-giam-gia/";
    private final MaGiamGiaRepository service = new MaGiamGiaRepository();
    private final HangThanhVienRepository hangRepo = new HangThanhVienRepository();
    private final KhachHangRepository khachHangRepo = new KhachHangRepository();
    private final KhachHangMaGiamGiaRepository capQuyenRepo = new KhachHangMaGiamGiaRepository();
    private final VaiTroRepository vaiTroRepo = new VaiTroRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        if (!coQuyenQuanTri(req, resp)) return;
        FlashMessage.nap(req);
        String action = req.getParameter("action") == null ? "danhSach" : req.getParameter("action");
        switch (action) {
            case "form" -> hienForm(req, resp);
            case "capQuyenForm" -> hienFormCapQuyen(req, resp);
            default -> hienDanhSach(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        if (!coQuyenQuanTri(req, resp)) return;
        String action = req.getParameter("action") == null ? "" : req.getParameter("action");
        try {
            switch (action) {
                case "luu" -> luu(req, resp);
                case "doiTrangThai" -> doiTrangThai(req, resp);
                case "xoa" -> xoa(req, resp);
                case "capQuyen" -> capQuyen(req, resp);
                case "thuHoi" -> thuHoi(req, resp);
                default -> resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "action không hợp lệ");
            }
        } catch (NghiepVuException e) {
            FlashMessage.loi(req, e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/ma-giam-gia");
        }
    }

    private void hienDanhSach(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String tuKhoa = RequestUtil.chuoi(req, "tuKhoa");
        String trangThai = RequestUtil.chuoi(req, "trangThai");
        String hangStr = RequestUtil.chuoi(req, "idHangThanhVien");
        String tuNgayStr = RequestUtil.chuoi(req, "tuNgay");
        String denNgayStr = RequestUtil.chuoi(req, "denNgay");
        Long idHang = null;
        LocalDateTime tuLuc = null;
        LocalDateTime denLuc = null;
        try {
            if (hangStr != null && !hangStr.isBlank()) idHang = Long.valueOf(hangStr);
            if (tuNgayStr != null && !tuNgayStr.isBlank()) tuLuc = LocalDate.parse(tuNgayStr).atStartOfDay();
            if (denNgayStr != null && !denNgayStr.isBlank()) denLuc = LocalDate.parse(denNgayStr).atTime(LocalTime.MAX);
            if (tuLuc != null && denLuc != null && denLuc.isBefore(tuLuc)) {
                throw new IllegalArgumentException("Ngày kết thúc phải bằng hoặc sau ngày bắt đầu.");
            }
        } catch (RuntimeException e) {
            req.setAttribute("loi", e instanceof IllegalArgumentException && e.getMessage() != null
                    ? e.getMessage() : "Bộ lọc hạng hoặc thời gian không hợp lệ.");
            idHang = null;
            tuLuc = null;
            denLuc = null;
        }
        req.setAttribute("tuKhoa", tuKhoa);
        req.setAttribute("trangThai", trangThai);
        req.setAttribute("idHangThanhVienLoc", idHang == null ? hangStr : idHang.toString());
        req.setAttribute("tuNgay", tuNgayStr);
        req.setAttribute("denNgay", denNgayStr);
        req.setAttribute("dsMaGiamGia", service.layDanhSach(tuKhoa, trangThai, idHang, tuLuc, denLuc));
        req.setAttribute("dsHangThanhVien", hangRepo.getAll());
        req.getRequestDispatcher(VIEW + "view.jsp").forward(req, resp);
    }

    private void hienFormCapQuyen(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("dsMaGiamGia", service.layDanhSach());
        req.setAttribute("dsKhachHang", khachHangRepo.getAll());
        req.setAttribute("dsCapQuyen", capQuyenRepo.getAll());
        req.getRequestDispatcher(VIEW + "view-cap-quyen.jsp").forward(req, resp);
    }

    private void hienForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long id = RequestUtil.soLong(req, "id");
        if (id != null) {
            req.setAttribute("mggSua", service.timTheoId(id));
        }
        req.setAttribute("dsHangThanhVien", hangRepo.getAll());
        req.getRequestDispatcher(VIEW + "view-update.jsp").forward(req, resp);
    }

    private void luu(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = RequestUtil.soLong(req, "id");
        String maCode = RequestUtil.chuoi(req, "maGiamGia");
        String loaiGiamGia = RequestUtil.chuoi(req, "loaiGiamGia");
        String giaTriStr = RequestUtil.chuoi(req, "giaTri");
        String batDauStr = RequestUtil.chuoi(req, "batDauLuc");
        String ketThucStr = RequestUtil.chuoi(req, "ketThucLuc");
        String soLuotStr = RequestUtil.chuoi(req, "soLuotConDung");
        if (soLuotStr == null) soLuotStr = RequestUtil.chuoi(req, "soLuotDaDung");
        String trangThai = RequestUtil.chuoi(req, "trangThai");
        Long idHang = RequestUtil.soLong(req, "idHangThanhVien");
        var hang = idHang == null ? null : hangRepo.getOne(idHang);
        if (hang == null) throw new NghiepVuException("Vui lòng chọn hạng thành viên.");

        BigDecimal giaTri;
        try {
            giaTri = giaTriStr != null ? new BigDecimal(giaTriStr) : null;
        } catch (NumberFormatException e) {
            throw new NghiepVuException("Giá trị giảm không hợp lệ.");
        }

        LocalDateTime batDau, ketThuc;
        try {
            batDau = batDauStr != null ? LocalDateTime.parse(batDauStr) : null;
            ketThuc = ketThucStr != null ? LocalDateTime.parse(ketThucStr) : null;
        } catch (DateTimeParseException e) {
            throw new NghiepVuException("Thời gian không hợp lệ.");
        }

        Integer soLuot = 0;
        try {
            if (soLuotStr != null) soLuot = Integer.parseInt(soLuotStr);
        } catch (NumberFormatException e) {
            throw new NghiepVuException("Số lượt còn dùng không hợp lệ.");
        }

        MaGiamGia mgg = new MaGiamGia();
        mgg.setId(id);
        mgg.setMaGiamGia(maCode);
        mgg.setLoaiGiamGia(loaiGiamGia);
        mgg.setGiaTri(giaTri);
        mgg.setBatDauLuc(batDau);
        mgg.setKetThucLuc(ketThuc);
        mgg.setSoLuotConDung(soLuot);
        mgg.setTrangThai(trangThai != null ? trangThai : MaGiamGia.HOAT_DONG);
        mgg.setHangThanhVien(hang);
        mgg.setYeuCauTaiKhoanMoi(req.getParameter("yeuCauTaiKhoanMoi") != null);
        mgg.setChiDanhChoKhachDuocCap(req.getParameter("chiDanhChoKhachDuocCap") != null);

        service.luuMaGiamGia(mgg);
        FlashMessage.thanhCong(req, id == null ? "Đã thêm mã giảm giá mới." : "Đã cập nhật mã giảm giá.");
        resp.sendRedirect(req.getContextPath() + "/ma-giam-gia");
    }

    private boolean coQuyenQuanTri(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        var role = req.getSession().getAttribute("currentRole");
        String code = role instanceof entity.VaiTro vaiTro ? vaiTro.getMaVaiTro() : "";
        if ("ADMIN".equalsIgnoreCase(code) || "QUAN_LY".equalsIgnoreCase(code)) return true;
        resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền quản lý mã giảm giá.");
        return false;
    }

    private void capQuyen(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String[] selected = req.getParameterValues("idKhachHang");
        Long mgg = RequestUtil.soLong(req, "idMaGiamGia");
        if (selected == null || selected.length == 0 || mgg == null)
            throw new NghiepVuException("Vui lòng chọn ít nhất một khách hàng và một mã giảm giá.");
        LinkedHashSet<Long> customerIds = new LinkedHashSet<>();
        for (String value : selected) {
            try { customerIds.add(Long.valueOf(value)); }
            catch (NumberFormatException e) { throw new NghiepVuException("Danh sách khách hàng không hợp lệ."); }
        }
        capQuyenRepo.capQuyen(new ArrayList<>(customerIds), mgg);
        FlashMessage.thanhCong(req, "Đã cấp mã giảm giá cho " + customerIds.size() + " khách hàng.");
        resp.sendRedirect(req.getContextPath() + "/ma-giam-gia");
    }

    private void thuHoi(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = RequestUtil.soLong(req, "idCapQuyen");
        if (id == null) throw new NghiepVuException("Lượt cấp quyền không hợp lệ.");
        capQuyenRepo.thuHoi(id);
        FlashMessage.thanhCong(req, "Đã thu hồi quyền sử dụng mã.");
        resp.sendRedirect(req.getContextPath() + "/ma-giam-gia");
    }

    private void doiTrangThai(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = RequestUtil.soLong(req, "id");
        service.doiTrangThai(id);
        FlashMessage.thanhCong(req, "Đã cập nhật trạng thái mã giảm giá.");
        resp.sendRedirect(req.getContextPath() + "/ma-giam-gia");
    }

    private void xoa(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = RequestUtil.soLong(req, "id");
        service.xoaMaGiamGia(id);
        FlashMessage.thanhCong(req, "Đã xóa mã giảm giá.");
        resp.sendRedirect(req.getContextPath() + "/ma-giam-gia");
    }
}
