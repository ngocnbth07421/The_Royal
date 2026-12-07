
package controller;

import entity.SuDungDichVu;
import entity.MaGiamGia;
import entity.DichVu;
import entity.DatPhongChiTiet;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import repository.DichVuRepository;
import repository.SuDungDichVuRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@WebServlet(name = "DichVuServlet", value = {
        "/quan-ly-dich-vu/view",
        "/quan-ly-dich-vu/detail",
        "/quan-ly-dich-vu/delete",
        "/quan-ly-dich-vu/view-update",
        "/quan-ly-dich-vu/update",
        "/quan-ly-dich-vu/add",

        "/quan-ly-dich-vu/sddv-delete",
        "/quan-ly-dich-vu/sddv-view-update",
        "/quan-ly-dich-vu/sddv-update",
        "/quan-ly-dich-vu/sddv-add"
})
public class DichVuServlet extends HttpServlet {

    private final DichVuRepository dichVuRepository =
            new DichVuRepository();

    private final SuDungDichVuRepository suDungDichVuRepository =
            new SuDungDichVuRepository();
    private final repository.MaGiamGiaRepository maGiamGiaRepository =
            new repository.MaGiamGiaRepository();

    // =========================
    // LOAD DU LIEU CUA CA 2 BANG
    // =========================

    private void loadData(HttpServletRequest req) {
        if (req.getAttribute("serviceTab") == null) {
            req.setAttribute("serviceTab", req.getParameter("tab"));
        }
        String tuKhoa = util.RequestUtil.chuoi(req, "tuKhoa");
        String trangThai = util.RequestUtil.chuoi(req, "trangThai");
        req.setAttribute("tuKhoa", tuKhoa);
        req.setAttribute("trangThai", trangThai);
        req.setAttribute("listDichVu", dichVuRepository.search(tuKhoa, trangThai));
        req.setAttribute("listSuDungDichVu", suDungDichVuRepository.getAll());
        req.setAttribute("listBookings", suDungDichVuRepository.getBookingOptions());
        req.setAttribute("listServiceCoupons", maGiamGiaRepository.findCurrentlyUsable());
    }

    private BigDecimal calculateServiceDiscount(Long couponId, BigDecimal subtotal, Long idKhachHang) {
        int tierPercent = new repository.HangThanhVienRepository().phanTramGiamDichVuCuaKhach(idKhachHang);
        BigDecimal tierDiscount = subtotal.multiply(BigDecimal.valueOf(tierPercent))
                .divide(BigDecimal.valueOf(100), 0, java.math.RoundingMode.HALF_UP);
        if (couponId == null || couponId == 0) return tierDiscount.min(subtotal);
        MaGiamGia coupon = maGiamGiaRepository.findById(couponId);
        if (coupon == null || coupon.getSoLuotConDung() == null || coupon.getSoLuotConDung() <= 0
                || coupon.getBatDauLuc().isAfter(LocalDateTime.now())
                || coupon.getKetThucLuc().isBefore(LocalDateTime.now())
                || !("Hoạt động".equalsIgnoreCase(coupon.getTrangThai()) || "HOAT_DONG".equalsIgnoreCase(coupon.getTrangThai()))) {
            throw new IllegalArgumentException("Mã giảm giá không còn hiệu lực.");
        }
        BigDecimal couponDiscount = coupon.getLoaiGiamGia().toUpperCase().contains("PHAN_TRAM")
                || coupon.getLoaiGiamGia().toLowerCase().contains("phần trăm")
                ? subtotal.multiply(coupon.getGiaTri()).divide(new BigDecimal("100"), 0, java.math.RoundingMode.HALF_UP)
                : coupon.getGiaTri();
        // Quyền lợi hạng và mã ưu đãi không cộng dồn; chỉ lấy mức giảm cao hơn.
        return tierDiscount.max(couponDiscount).min(subtotal).max(BigDecimal.ZERO);
    }

    private void showPage(HttpServletRequest req,
                          HttpServletResponse resp)
            throws ServletException, IOException {

        loadData(req);

        req.getRequestDispatcher("/quan-ly-dich-vu/view.jsp")
                .forward(req, resp);
    }

    private void redirectView(HttpServletRequest req,
                              HttpServletResponse resp)
            throws IOException {

        resp.sendRedirect(req.getContextPath() + "/quan-ly-dich-vu/view");
    }

    private void redirectUsageView(HttpServletRequest req,
                                   HttpServletResponse resp)
            throws IOException {
        resp.sendRedirect(req.getContextPath() + "/quan-ly-dich-vu/view?tab=usage");
    }

    private void showError(HttpServletRequest req,
                           HttpServletResponse resp,
                           String message)
            throws ServletException, IOException {

        req.setAttribute("errorMessage", message);
        showPage(req, resp);
    }

    // =========================
    // DO GET
    // =========================

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        util.FlashMessage.nap(req);
        String url = req.getServletPath();

        switch (url) {

            case "/quan-ly-dich-vu/view":
                showPage(req, resp);
                break;

            case "/quan-ly-dich-vu/view-update":
                Long idEdit = Long.valueOf(req.getParameter("id"));
                DichVu dvEdit = dichVuRepository.getOne(idEdit);
                if (dvEdit == null) {
                    showError(req, resp, "Không tìm thấy dịch vụ!");
                    return;
                }
                req.setAttribute("dv", dvEdit);
                showPage(req, resp);
                break;

            case "/quan-ly-dich-vu/detail":

                Long idDichVu = Long.valueOf(req.getParameter("id"));

                DichVu dv = dichVuRepository.getOne(idDichVu);

                if (dv == null) {
                    showError(req, resp, "Không tìm thấy dịch vụ!");
                    return;
                }

                req.setAttribute("dv", dv);
                showPage(req, resp);
                break;

            // XOA DICH VU
            case "/quan-ly-dich-vu/delete":

                try {
                    Long id = Long.valueOf(req.getParameter("id"));

                    dichVuRepository.delete(id);

                    redirectView(req, resp);

                } catch (Exception e) {
                    e.printStackTrace();

                    showError(req, resp,
                            "Không thể xóa dịch vụ đang được sử dụng!");
                }
                break;

            // SUA SU DUNG DICH VU
            case "/quan-ly-dich-vu/sddv-view-update":

                Long idSuDung = Long.valueOf(req.getParameter("id"));

                SuDungDichVu sddv =
                        suDungDichVuRepository.getOne(idSuDung);

                if (sddv == null) {
                    showError(req, resp,
                            "Không tìm thấy thông tin sử dụng dịch vụ!");
                    return;
                }

                req.setAttribute("sddv", sddv);
                req.setAttribute("serviceTab", "usage");
                showPage(req, resp);
                break;

            // XOA SU DUNG DICH VU
            case "/quan-ly-dich-vu/sddv-delete":

                try {
                    Long id = Long.valueOf(req.getParameter("id"));

                    suDungDichVuRepository.delete(id);

                    redirectUsageView(req, resp);

                } catch (Exception e) {
                    e.printStackTrace();

                    showError(req, resp,
                            "Không thể xóa thông tin sử dụng dịch vụ!");
                }
                break;

            default:
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                break;
        }
    }

    // =========================
    // DO POST
    // =========================

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String url = req.getServletPath();

        try {

            switch (url) {

                // =====================
                // THEM DICH VU
                // =====================

                case "/quan-ly-dich-vu/add":

                    DichVu dv = new DichVu();

                    dv.setMa_dich_vu(
                            req.getParameter("ma_dich_vu"));

                    dv.setTen_dich_vu(
                            req.getParameter("ten_dich_vu"));

                    dv.setDanh_muc(
                            req.getParameter("danh_muc"));

                    dv.setDon_vi_tinh(
                            req.getParameter("don_vi_tinh"));

                    dv.setDon_gia(
                            new BigDecimal(req.getParameter("don_gia")));

                    dv.setTrang_thai(
                            req.getParameter("trang_thai"));

                    dichVuRepository.add(dv);

                    redirectView(req, resp);
                    break;

                // =====================
                // CAP NHAT DICH VU
                // =====================

                case "/quan-ly-dich-vu/update":

                    Long id = Long.valueOf(
                            req.getParameter("id"));

                    DichVu dvUpdate = new DichVu();

                    dvUpdate.setId_dich_vu(id);

                    dvUpdate.setMa_dich_vu(
                            req.getParameter("ma_dich_vu"));

                    dvUpdate.setTen_dich_vu(
                            req.getParameter("ten_dich_vu"));

                    dvUpdate.setDanh_muc(
                            req.getParameter("danh_muc"));

                    dvUpdate.setDon_vi_tinh(
                            req.getParameter("don_vi_tinh"));

                    dvUpdate.setDon_gia(
                            new BigDecimal(req.getParameter("don_gia")));

                    dvUpdate.setTrang_thai(
                            req.getParameter("trang_thai"));

                    dichVuRepository.update(dvUpdate);

                    redirectView(req, resp);
                    break;

                // =====================
                // THEM SU DUNG DICH VU
                // =====================

                case "/quan-ly-dich-vu/sddv-add":

                    SuDungDichVu sddv = new SuDungDichVu();
                    populateServiceUsage(req, sddv);

                    String thoiGianThem =
                            req.getParameter("thoi_gian_su_dung");

                    if (thoiGianThem == null || thoiGianThem.isEmpty()) {
                        sddv.setThoi_gian_su_dung(LocalDateTime.now());
                    } else {
                        sddv.setThoi_gian_su_dung(
                                LocalDateTime.parse(thoiGianThem));
                    }

                    suDungDichVuRepository.add(sddv);

                    redirectUsageView(req, resp);
                    break;

                // =====================
                // CAP NHAT SU DUNG DICH VU
                // =====================

                case "/quan-ly-dich-vu/sddv-update":

                    Long idSddv = Long.valueOf(
                            req.getParameter("id"));

                    SuDungDichVu sddvUpdate = new SuDungDichVu();

                    sddvUpdate.setId_su_dung_dich_vu(idSddv);
                    populateServiceUsage(req, sddvUpdate);

                    String thoiGianSua =
                            req.getParameter("thoi_gian_su_dung");

                    if (thoiGianSua == null || thoiGianSua.isEmpty()) {
                        SuDungDichVu old =
                                suDungDichVuRepository.getOne(idSddv);

                        sddvUpdate.setThoi_gian_su_dung(
                                old != null
                                        ? old.getThoi_gian_su_dung()
                                        : LocalDateTime.now());
                    } else {
                        sddvUpdate.setThoi_gian_su_dung(
                                LocalDateTime.parse(thoiGianSua));
                    }

                    suDungDichVuRepository.update(sddvUpdate);

                    redirectUsageView(req, resp);
                    break;

                default:
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    break;
            }

        } catch (Exception e) {

            e.printStackTrace();

            if (url.startsWith("/quan-ly-dich-vu/sddv-")) {
                req.setAttribute("serviceTab", "usage");
            }
            String errorMessage = e instanceof NghiepVuException && e.getMessage() != null
                    ? e.getMessage()
                    : "Thao tác thất bại! Kiểm tra dữ liệu nhập và khóa ngoại trong database.";
            showError(req, resp, errorMessage);
        }
    }

    private void populateServiceUsage(HttpServletRequest req, SuDungDichVu usage) {
        Long bookingId = Long.valueOf(req.getParameter("id_dat_phong"));
        Long serviceId = Long.valueOf(req.getParameter("id_dich_vu"));
        BigDecimal quantity = new BigDecimal(req.getParameter("so_luong"));
        if (quantity.compareTo(BigDecimal.ONE) < 0) {
            throw new IllegalArgumentException("Số lượng phải từ 1 trở lên.");
        }

        repository.DatPhongRepository bookings = new repository.DatPhongRepository();
        entity.DatPhong booking = bookings.layChiTiet(bookingId);
        DichVu service = dichVuRepository.getOne(serviceId);
        if (booking == null || service == null) {
            throw new IllegalArgumentException("Vui lòng chọn đơn đặt phòng và dịch vụ hợp lệ.");
        }
        BigDecimal subtotal = service.getDon_gia().multiply(quantity)
                .setScale(0, java.math.RoundingMode.HALF_UP);
        String couponValue = req.getParameter("id_ma_giam_gia");
        Long couponId = couponValue == null || couponValue.isBlank()
                ? 0L : Long.valueOf(couponValue);

        usage.setId_dat_phong(bookingId);
        usage.setId_dich_vu(serviceId);
        usage.setSo_luong(quantity);
        usage.setThanh_tien(subtotal);
        usage.setTien_giam_gia(calculateServiceDiscount(couponId, subtotal,
                booking.getKhachHang().getId()));
    }
}
