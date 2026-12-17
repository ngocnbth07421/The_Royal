package controller;

import entity.MaGiamGia;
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
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashSet;

/**
 * Servlet quản lý mã giảm giá ({@code /ma-giam-gia}):
 * tra cứu/lọc mã giảm giá, tạo mã mới, bật/tắt trạng thái, cấp mã riêng cho khách hàng,
 * xem lịch sử cấp quyền và thu hồi quyền sử dụng mã.
 */
@WebServlet("/ma-giam-gia")
public class MaGiamGiaServlet extends HttpServlet {
    private static final String VIEW = "/quan-ly-ma-giam-gia/";
    private final MaGiamGiaRepository service = new MaGiamGiaRepository();
    private final HangThanhVienRepository hangRepo = new HangThanhVienRepository();
    private final KhachHangRepository khachHangRepo = new KhachHangRepository();
    private final KhachHangMaGiamGiaRepository capQuyenRepo = new KhachHangMaGiamGiaRepository();
    private final VaiTroRepository vaiTroRepo = new VaiTroRepository();

    /**
     * Điều phối yêu cầu GET sau khi kiểm tra quyền quản trị:
     * xem danh sách mã (mặc định), mở form tạo mã, mở form cấp quyền hoặc xem lịch sử cấp quyền.
     */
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
            case "lichSuCapQuyen" -> hienLichSuCapQuyen(req, resp);
            default -> hienDanhSach(req, resp);
        }
    }

    /**
     * Xử lý yêu cầu POST: tạo mã mới ({@code luu}), đổi trạng thái ({@code doiTrangThai}),
     * cấp quyền cho khách ({@code capQuyen}), thu hồi ({@code thuHoi}) hoặc chặn xóa ({@code xoa}).
     */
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

    /**
     * Hiển thị danh sách mã giảm giá có lọc theo từ khóa, trạng thái, hạng thành viên và khoảng ngày hiệu lực.
     */
    private void hienDanhSach(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String tuKhoa = RequestUtil.chuoi(req, "tuKhoa");
        String trangThai = RequestUtil.chuoi(req, "trangThai");
        String hangStr = RequestUtil.chuoi(req, "idHangThanhVien");
        String tuNgayStr = RequestUtil.chuoi(req, "tuNgay");
        String denNgayStr = RequestUtil.chuoi(req, "denNgay");
        LocalDate ngayBatDau = null;
        LocalDate ngayKetThuc = null;
        LocalDateTime tuLuc = null;
        LocalDateTime denLuc = null;
        try {
            if (hangStr != null && !hangStr.isBlank() && !"NULL".equals(hangStr)) Long.parseLong(hangStr);
            if (tuNgayStr != null && !tuNgayStr.isBlank()) ngayBatDau = LocalDate.parse(tuNgayStr);
            if (denNgayStr != null && !denNgayStr.isBlank()) ngayKetThuc = LocalDate.parse(denNgayStr);
            if (ngayBatDau != null && ngayKetThuc != null && ngayKetThuc.isBefore(ngayBatDau)) {
                throw new IllegalArgumentException("Ngày kết thúc phải bằng hoặc sau ngày bắt đầu.");
            }
            if (ngayBatDau != null) tuLuc = ngayBatDau.atStartOfDay();
            if (ngayKetThuc != null) denLuc = ngayKetThuc.plusDays(1).atStartOfDay();
        } catch (RuntimeException e) {
            req.setAttribute("loi", e instanceof IllegalArgumentException && e.getMessage() != null
                    ? e.getMessage() : "Bộ lọc hạng hoặc thời gian không hợp lệ.");
            hangStr = null;
            tuLuc = null;
            denLuc = null;
        }
        req.setAttribute("tuKhoa", tuKhoa);
        req.setAttribute("trangThai", trangThai);
        req.setAttribute("idHangThanhVienLoc", hangStr);
        req.setAttribute("tuNgay", tuNgayStr);
        req.setAttribute("denNgay", denNgayStr);
        req.setAttribute("dsMaGiamGia", service.layDanhSachTheoHang(tuKhoa, trangThai, hangStr, tuLuc, denLuc));
        req.setAttribute("dsHangThanhVien", hangRepo.getAll());
        req.getRequestDispatcher(VIEW + "view.jsp").forward(req, resp);
    }

    /** Hiển thị form cấp mã giảm giá riêng cho từng khách hàng kèm hạng thành viên hiện tại của khách. */
    private void hienFormCapQuyen(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("dsMaGiamGia", service.findCurrentlyUsable());
        req.setAttribute("dsKhachHang", khachHangRepo.getAll());
        req.setAttribute("dsHangThanhVien", hangRepo.getAll());
        req.setAttribute("hangTheoKhach", khachHangRepo.layHangHienTaiTheoKhachHang());
        req.getRequestDispatcher(VIEW + "view-cap-quyen.jsp").forward(req, resp);
    }

    /** Hiển thị lịch sử cấp mã giảm giá riêng cho khách hàng có lọc theo khách, mã, hạng, trạng thái và ngày cấp. */
    private void hienLichSuCapQuyen(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String khach = RequestUtil.chuoi(req, "khach");
        String ma = RequestUtil.chuoi(req, "maGiamGia");
        String hang = RequestUtil.chuoi(req, "hang");
        String trangThai = RequestUtil.chuoi(req, "trangThaiCap");
        String tuNgay = RequestUtil.chuoi(req, "tuNgayCap");
        String denNgay = RequestUtil.chuoi(req, "denNgayCap");
        LocalDate tuLuc = null;
        LocalDate denLuc = null;
        try {
            if (hang != null && !hang.isBlank() && !"NONE".equals(hang)) Long.parseLong(hang);
            if (tuNgay != null && !tuNgay.isBlank()) tuLuc = LocalDate.parse(tuNgay);
            if (denNgay != null && !denNgay.isBlank()) denLuc = LocalDate.parse(denNgay);
            if (tuLuc != null && denLuc != null && denLuc.isBefore(tuLuc))
                throw new IllegalArgumentException("Ngày kết thúc phải bằng hoặc sau ngày bắt đầu.");
        } catch (RuntimeException e) {
            req.setAttribute("loi", e instanceof IllegalArgumentException && e.getMessage() != null
                    ? e.getMessage() : "Hạng hoặc thời gian tìm kiếm không hợp lệ.");
            hang = null;
            tuLuc = null;
            denLuc = null;
        }
        req.setAttribute("khachLoc", khach);
        req.setAttribute("maLoc", ma);
        req.setAttribute("hangLoc", hang);
        req.setAttribute("trangThaiCapLoc", trangThai);
        req.setAttribute("tuNgayCap", tuNgay);
        req.setAttribute("denNgayCap", denNgay);
        req.setAttribute("dsMaCapRieng", service.findCurrentlyUsable());
        req.setAttribute("dsHangThanhVien", hangRepo.getAll());
        req.setAttribute("hangTheoKhach", khachHangRepo.layHangHienTaiTheoKhachHang());
        req.setAttribute("dsCapQuyen", capQuyenRepo.searchHistory(khach, ma, hang, trangThai, tuLuc, denLuc));
        req.getRequestDispatcher(VIEW + "view-lich-su-cap-quyen.jsp").forward(req, resp);
    }

    /** Hiển thị form tạo mã giảm giá mới với ngày tối thiểu tính theo múi giờ Việt Nam. */
    private void hienForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("dsHangThanhVien", hangRepo.getAll());
        req.setAttribute("ngayToiThieu", LocalDate.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh")).toString());
        req.getRequestDispatcher(VIEW + "view-update.jsp").forward(req, resp);
    }

    /**
     * Kiểm tra dữ liệu và tạo mới mã giảm giá (điều kiện áp dụng theo hạng, tài khoản mới hoặc cấp riêng).
     * Mã giảm giá đã tạo không được chỉnh sửa để đảm bảo tính nhất quán với các đơn đã áp dụng.
     */
    private void luu(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = RequestUtil.soLong(req, "id");
        if (id != null) throw new NghiepVuException("Mã giảm giá đã tạo chỉ được xem, không thể chỉnh sửa.");
        String maCode = RequestUtil.chuoi(req, "maGiamGia");
        String loaiGiamGia = RequestUtil.chuoi(req, "loaiGiamGia");
        String giaTriStr = RequestUtil.chuoi(req, "giaTri");
        String batDauStr = RequestUtil.chuoi(req, "batDauLuc");
        String ketThucStr = RequestUtil.chuoi(req, "ketThucLuc");
        String soLuotStr = RequestUtil.chuoi(req, "soLuong");
        String donToiThieuStr = RequestUtil.chuoi(req, "donHangToiThieu");
        String phamVi = RequestUtil.chuoi(req, "phamViApDung");
        String trangThai = RequestUtil.chuoi(req, "trangThai");
        String dieuKienSuDung = RequestUtil.chuoi(req, "dieuKienSuDung");
        if (!"HANG".equals(dieuKienSuDung) && !"CAP_RIENG".equals(dieuKienSuDung)
                && !"TAI_KHOAN_MOI".equals(dieuKienSuDung))
            throw new NghiepVuException("Hãy chọn đúng một điều kiện sử dụng mã giảm giá.");
        String hangInput = RequestUtil.chuoi(req, "idHangThanhVien");
        boolean chiKhachChuaCoHang = "HANG".equals(dieuKienSuDung) && "NULL".equals(hangInput);
        Long idHang = "HANG".equals(dieuKienSuDung) && !chiKhachChuaCoHang ? RequestUtil.soLong(req, "idHangThanhVien") : null;
        var hang = idHang == null ? null : hangRepo.getOne(idHang);
        if (idHang != null && hang == null) throw new NghiepVuException("Hạng thành viên đã chọn không tồn tại.");

        BigDecimal giaTri;
        try {
            giaTri = giaTriStr != null ? new BigDecimal(giaTriStr) : null;
        } catch (NumberFormatException e) {
            throw new NghiepVuException("Giá trị giảm không hợp lệ.");
        }

        LocalDate ngayBatDau, ngayKetThuc;
        try {
            ngayBatDau = batDauStr != null && !batDauStr.isBlank() ? LocalDate.parse(batDauStr) : null;
            ngayKetThuc = ketThucStr != null && !ketThucStr.isBlank() ? LocalDate.parse(ketThucStr) : null;
        } catch (DateTimeParseException e) {
            throw new NghiepVuException("Ngày bắt đầu hoặc ngày kết thúc không hợp lệ.");
        }
        LocalDate homNay = LocalDate.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh"));
        if (ngayBatDau == null || ngayKetThuc == null)
            throw new NghiepVuException("Vui lòng chọn ngày bắt đầu và ngày kết thúc.");
        if (ngayBatDau.isBefore(homNay))
            throw new NghiepVuException("Ngày bắt đầu phải là hôm nay hoặc một ngày trong tương lai.");
        if (!ngayKetThuc.isAfter(ngayBatDau))
            throw new NghiepVuException("Ngày kết thúc phải sau ngày bắt đầu.");

        LocalDateTime batDau = ngayBatDau.atStartOfDay();
        LocalDateTime ketThuc;
        try {
            // Dùng đầu ngày kế tiếp làm mốc hết hạn để ngày kết thúc có hiệu lực trọn đến 23:59:59.
            ketThuc = ngayKetThuc.plusDays(1).atStartOfDay();
        } catch (RuntimeException e) {
            throw new NghiepVuException("Ngày kết thúc không hợp lệ.");
        }

        Integer soLuot = 0;
        try {
            if (soLuotStr != null) soLuot = Integer.parseInt(soLuotStr);
        } catch (NumberFormatException e) {
            throw new NghiepVuException("Số lượng mã ban đầu không hợp lệ.");
        }
        BigDecimal donToiThieu;
        try { donToiThieu = donToiThieuStr == null || donToiThieuStr.isBlank() ? BigDecimal.ZERO : new BigDecimal(donToiThieuStr); }
        catch (NumberFormatException e) { throw new NghiepVuException("Tổng đơn tối thiểu không hợp lệ."); }
        String giaTriToiDaStr = RequestUtil.chuoi(req, "giaTriToiDa");
        BigDecimal giaTriToiDa;
        try { giaTriToiDa = giaTriToiDaStr == null || giaTriToiDaStr.isBlank() ? null : new BigDecimal(giaTriToiDaStr); }
        catch (NumberFormatException e) { throw new NghiepVuException("Giá trị giảm tối đa không hợp lệ."); }

        MaGiamGia mgg = new MaGiamGia();
        mgg.setId(id);
        mgg.setMaGiamGia(maCode);
        mgg.setLoaiGiamGia(loaiGiamGia);
        mgg.setGiaTri(giaTri);
        mgg.setBatDauLuc(batDau);
        mgg.setKetThucLuc(ketThuc);
        mgg.setSoLuong(soLuot);
        mgg.setSoLuotConDung(soLuot);
        mgg.setDonHangToiThieu(donToiThieu);
        mgg.setGiaTriToiDa(giaTriToiDa);
        mgg.setPhamViApDung(phamVi);
        mgg.setTrangThai(trangThai != null ? trangThai : MaGiamGia.HOAT_DONG);
        mgg.setHangThanhVien("HANG".equals(dieuKienSuDung) ? hang : null);
        mgg.setYeuCauTaiKhoanMoi("TAI_KHOAN_MOI".equals(dieuKienSuDung));
        mgg.setChiDanhChoKhachDuocCap("CAP_RIENG".equals(dieuKienSuDung));
        mgg.setChiDanhChoKhachChuaCoHang(chiKhachChuaCoHang);

        service.luuMaGiamGia(mgg);
        FlashMessage.thanhCong(req, id == null ? "Đã thêm mã giảm giá mới." : "Đã cập nhật mã giảm giá.");
        resp.sendRedirect(req.getContextPath() + "/ma-giam-gia");
    }

    /** Kiểm tra quyền truy cập nghiệp vụ mã giảm giá (ADMIN, QUAN_LY, LE_TAN, KE_TOAN); trả 403 nếu không đủ quyền. */
    private boolean coQuyenQuanTri(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        var role = req.getSession().getAttribute("currentRole");
        String code = role instanceof entity.VaiTro vaiTro ? vaiTro.getMaVaiTro() : "";
        if (java.util.Set.of("ADMIN", "QUAN_LY", "LE_TAN", "KE_TOAN").contains(code.toUpperCase(java.util.Locale.ROOT))) return true;
        resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền quản lý mã giảm giá.");
        return false;
    }

    /** Cấp quyền sử dụng một mã giảm giá cho danh sách khách hàng được chọn (loại bỏ ID trùng lặp). */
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

    /** Thu hồi quyền sử dụng mã giảm giá đã cấp cho khách hàng theo {@code idCapQuyen}. */
    private void thuHoi(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = RequestUtil.soLong(req, "idCapQuyen");
        if (id == null) throw new NghiepVuException("Lượt cấp quyền không hợp lệ.");
        capQuyenRepo.thuHoi(id);
        FlashMessage.thanhCong(req, "Đã thu hồi quyền sử dụng mã.");
        resp.sendRedirect(req.getContextPath() + "/ma-giam-gia");
    }

    /** Chuyển đổi trạng thái hoạt động/tạm ngưng của mã giảm giá theo {@code id}. */
    private void doiTrangThai(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = RequestUtil.soLong(req, "id");
        service.doiTrangThai(id);
        FlashMessage.thanhCong(req, "Đã cập nhật trạng thái mã giảm giá.");
        resp.sendRedirect(req.getContextPath() + "/ma-giam-gia");
    }

    /** Chính sách nghiệp vụ không cho phép xóa mã giảm giá; chỉ thông báo lỗi và quay lại danh sách. */
    private void xoa(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        FlashMessage.loi(req, "Mã giảm giá không thể xóa.");
        resp.sendRedirect(req.getContextPath() + "/ma-giam-gia");
    }
}
