package controller;

import entity.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import repository.DatPhongRepository;
import repository.PhongRepository;
import util.FlashMessage;
import util.RequestUtil;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * URL: /dat-phong
 *   GET  ?action=danhSach (mặc định) [maDatPhong, tuKhoaKhach, trangThai, tuNgay, denNgay]  -> dat-phong/danh-sach.jsp   (TRA CỨU ĐẶT PHÒNG)
 *   GET  ?action=chiTiet&id=                                                                -> dat-phong/chi-tiet.jsp
 *   GET  ?action=timPhong [nhanPhong, traPhong, idHangPhong, idLoaiGiuong, soNguoi]         -> room booking flow
 *   GET  ?action=formDat&idPhong=..&idPhong=..&nhanPhong=..&traPhong=..                     -> dat-phong/form-dat.jsp
 *   POST action=dat   (idKhachHang, maGiamGia, nhanPhong, traPhong, idPhong[], soNguoiLon_{id}, soTreEmDuoi6_{id}, soTreEmTu6Tuoi_{id})
 *   POST action=huy   (id, loaiHuy = KHACH_HUY | KHACH_SAN_HUY, ghiChu)
 *   POST action=nhanPhong|traPhong (id, idChiTiet)                                  -> check-in/check-out từng phòng
 */
@WebServlet("/dat-phong")
public class DatPhongServlet extends HttpServlet {
    private static final String VIEW = "/quan-ly-dat-phong/";
    private final DatPhongRepository service = new DatPhongRepository();
    private final PhongRepository phongRepository = new PhongRepository();
    private final repository.HoaDonRepository hoaDonRepository = new repository.HoaDonRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        FlashMessage.nap(req);
        String action = req.getParameter("action") == null ? "danhSach" : req.getParameter("action");
        var existingSession = req.getSession(false);
        boolean staff = coQuyenNhanVien(existingSession);
        boolean staffReadOnly = coQuyenTraCuu(existingSession);
        boolean customer = existingSession != null && existingSession.getAttribute("currentKhachHang") instanceof entity.KhachHang;
        Long requestedId = RequestUtil.soLong(req, "id");
        Long customerId = customer ? ((entity.KhachHang) existingSession.getAttribute("currentKhachHang")).getId() : null;
        boolean ownBooking = "chiTiet".equals(action) && service.laDonCuaKhachHang(requestedId, customerId);
        boolean actionAllowed = "timPhong".equals(action)
                || ("formDat".equals(action) ? (staff || customer) : (staffReadOnly || ownBooking));
        if (!actionAllowed) {
            resp.sendRedirect(req.getContextPath() + "/index.jsp?msg=require_login");
            return;
        }
        switch (action) {
            case "chiTiet" -> hienChiTiet(req, resp);
            case "timPhong" -> hienTimPhong(req, resp);
            case "formDat" -> hienFormDat(req, resp);
            default -> hienDanhSach(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action") == null ? "" : req.getParameter("action").trim();
        var session = req.getSession(false);
        if (session == null) {
            resp.sendRedirect(req.getContextPath() + "/index.jsp?msg=require_login");
            return;
        }
        boolean customer = session.getAttribute("currentKhachHang") instanceof entity.KhachHang;
        boolean staff = coQuyenNhanVien(session);
        Long bookingId = RequestUtil.soLong(req, "id");
        boolean customerOwnsBooking = customer && service.laDonCuaKhachHang(bookingId,
                ((entity.KhachHang) session.getAttribute("currentKhachHang")).getId());
        if ("dat".equals(action) ? (!customer && !staff)
                : "huy".equals(action) ? (!staff && !customerOwnsBooking)
                : !staff) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Tài khoản không có quyền thực hiện thao tác này.");
            return;
        }
        switch (action) {
            case "dat" -> dat(req, resp);
            case "huy" -> huy(req, resp);
            case "nhanPhong" -> capNhatTrangThaiPhong(req, resp, true);
            case "traPhong" -> capNhatTrangThaiPhong(req, resp, false);
            case "xacNhanDon" -> xacNhanDon(req, resp);
            case "doiPhong" -> doiPhong(req, resp);
            case "giaHan" -> giaHan(req, resp);
            case "kiemTraDoiPhong" -> kiemTraDoiPhong(req, resp);
            case "kiemTraGiaHan" -> kiemTraGiaHan(req, resp);
            default -> {
                if (action.startsWith("kiemTra"))
                    traJsonKiemTra(resp, false, "Thao tác kiểm tra không hợp lệ: " + (action.isBlank() ? "(trống)" : action));
                else resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "action không hợp lệ");
            }
        }
    }

    // ================================================================= TRA CỨU ĐẶT PHÒNG
    private void hienDanhSach(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("laNhanVien", coQuyenNhanVien(req.getSession(false)));
        String ma = RequestUtil.chuoi(req, "maDatPhong");
        String khach = RequestUtil.chuoi(req, "tuKhoaKhach");
        String tt = RequestUtil.chuoi(req, "trangThai");
        try {
            LocalDate tu = RequestUtil.ngay(req, "tuNgay");
            LocalDate den = RequestUtil.ngay(req, "denNgay");
            req.setAttribute("dsDatPhong", service.traCuuDatPhong(ma, khach, tt, tu, den));
        } catch (NghiepVuException e) {
            req.setAttribute("loi", e.getMessage());
            req.setAttribute("dsDatPhong", List.of());
        }
        // trả lại bộ lọc để JSP điền sẵn vào ô tìm kiếm
        for (String k : new String[]{"maDatPhong", "tuKhoaKhach", "trangThai", "tuNgay", "denNgay"})
            req.setAttribute(k, req.getParameter(k));
        req.getRequestDispatcher(VIEW + "view.jsp").forward(req, resp);
    }

    private void hienChiTiet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            phongRepository.dongBoTrangThaiPhong();
            Long id = RequestUtil.soLong(req, "id");
            if (id == null) throw new NghiepVuException("Thiếu mã đơn đặt phòng.");
            service.giaiPhongDatChoHetHan();
            service.capNhatDonKhongDen();
            DatPhong dp = service.layChiTiet(id);
            req.setAttribute("datPhong", dp);
            req.setAttribute("dsKhachLuuTru", service.layKhachLuuTruTheoDatPhong(id));
            req.setAttribute("lichSuDoiPhong", service.layLichSuDoiPhong(id));
            java.util.Map<Long, List<Phong>> dsPhongDoiTheoChiTiet = new java.util.HashMap<>();
            for (DatPhongChiTiet ct : dp.getChiTiet())
                if (DatPhongChiTiet.KHACH_DANG_O.equals(ct.getTrangThai()))
                    dsPhongDoiTheoChiTiet.put(ct.getId(), service.layPhongCoTheDoi(ct.getId()));
            req.setAttribute("dsPhongDoiTheoChiTiet", dsPhongDoiTheoChiTiet);
            java.time.format.DateTimeFormatter displayTime = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yy HH:mm");
            if (dp.getThoiGianNhanPhong() != null)
                req.setAttribute("thoiGianNhanPhongHienThi", dp.getThoiGianNhanPhong().format(displayTime));
            if (dp.getThoiGianTraPhong() != null)
                req.setAttribute("thoiGianTraPhongHienThi", dp.getThoiGianTraPhong().format(displayTime));
            if (dp.getThoiGianTraPhong() != null)
                req.setAttribute("ngayTraHienTai", dp.getThoiGianTraPhong().toLocalDate().toString());
            if (dp.getThoiGianTraPhong() != null)
                req.setAttribute("ngayTraToiThieu", dp.getThoiGianTraPhong().toLocalDate().plusDays(1).toString());
            LichSuDatPhong history = service.layLichSuDatPhong(id);
            req.setAttribute("lichSuDatPhong", history);
            if (history != null && history.getThoiGianDatPhong() != null) {
                req.setAttribute("loiLichThoiGian", dp.getThoiGianNhanPhong() != null
                        && dp.getThoiGianNhanPhong().isBefore(history.getThoiGianDatPhong()));
                java.time.LocalDateTime deadline = history.getThoiGianDatPhong().plusMinutes(30);
                req.setAttribute("paymentDeadlineAt", deadline.toString());
                long remainingSeconds = Math.max(0L,
                        java.time.Duration.between(java.time.LocalDateTime.now(), deadline).getSeconds());
                req.setAttribute("paymentCountdownInitial", remainingSeconds == 0 ? "Đã hết hạn"
                        : String.format(java.util.Locale.ROOT, "%02d:%02d", remainingSeconds / 60, remainingSeconds % 60));
                req.setAttribute("thoiGianDatPhongHienThi", history.getThoiGianDatPhong()
                        .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yy HH:mm")));
            }
            req.setAttribute("laNhanVien", coQuyenNhanVien(req.getSession(false)));
            req.setAttribute("coTheXacNhanDon", coQuyenNhanVien(req.getSession(false))
                    && (DatPhong.CHUA_XAC_NHAN.equals(dp.getTrangThai()) || DatPhong.TAM_GIU.equals(dp.getTrangThai()))
                    && dp.getTienCoc() != null && dp.getTienCoc().compareTo(dp.getTienCocYeuCau()) >= 0);
            java.util.List<entity.SuDungDichVu> lichSuDichVu = new repository.SuDungDichVuRepository().getBookingServiceHistory(id);
            req.setAttribute("lichSuDichVu", lichSuDichVu);
            BigDecimal tienDichVuDaSuDung = lichSuDichVu.stream()
                    .map(sd -> sd.getThanh_tien() == null ? BigDecimal.ZERO : sd.getThanh_tien())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            req.setAttribute("tienDichVuDaSuDung", tienDichVuDaSuDung);
            BigDecimal giamGiaDichVu = lichSuDichVu.stream()
                    .map(sd -> sd.getTien_giam_gia() == null ? BigDecimal.ZERO : sd.getTien_giam_gia())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            req.setAttribute("giamGiaDichVu", giamGiaDichVu);
            req.setAttribute("dsGiaoDich", new repository.ThanhToanRepository().findByBookingId(id));
            BigDecimal phuThuThoiGian = dp.getChiTiet().stream()
                    .map(ct -> (ct.getPhuThuNhanPhong() == null ? BigDecimal.ZERO : ct.getPhuThuNhanPhong())
                            .add(ct.getPhuThuTraPhong() == null ? BigDecimal.ZERO : ct.getPhuThuTraPhong()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            req.setAttribute("phuThuThoiGian", phuThuThoiGian);
            req.setAttribute("phiDichVuKhac", (dp.getPhiDichVu() == null ? BigDecimal.ZERO : dp.getPhiDichVu())
                    .subtract(phuThuThoiGian).max(BigDecimal.ZERO));
            BigDecimal daThanhToan = dp.getTienCoc() == null ? BigDecimal.ZERO : dp.getTienCoc();
            BigDecimal tienCocConThieu = dp.getTienCocYeuCau()
                    .subtract(daThanhToan).max(BigDecimal.ZERO);
            req.setAttribute("tienCocConThieu", tienCocConThieu);
            req.setAttribute("coTheThanhToanCoc", tienCocConThieu.signum() > 0
                    && (DatPhong.CHUA_XAC_NHAN.equals(dp.getTrangThai()) || DatPhong.DA_XAC_NHAN.equals(dp.getTrangThai())));
            req.setAttribute("lichSuHuy", service.layLichSuHuy(id));   // null nếu chưa hủy
            // nút "Hủy" chỉ hiện khi đơn còn hủy được
            req.setAttribute("coTheHuy", DatPhong.CHO_COC.equals(dp.getTrangThai())
                    || DatPhong.DA_XAC_NHAN.equals(dp.getTrangThai()));
            req.getRequestDispatcher(VIEW + "detail.jsp").forward(req, resp);
        } catch (NghiepVuException e) {
            FlashMessage.loi(req, e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/dat-phong");
        }
    }

    // ================================================================= TRA CỨU PHÒNG
    private void hienTimPhong(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        phongRepository.dongBoTrangThaiPhong();
        req.setAttribute("dsHangPhong", service.layHangPhong());
        req.setAttribute("dsLoaiGiuong", service.layLoaiGiuong());
        for (String k : new String[]{"nhanPhong", "traPhong", "idHangPhong", "idLoaiGiuong", "soNguoi"})
            req.setAttribute(k, req.getParameter(k));
        Long idPhongChiDinh = RequestUtil.soLong(req, "idPhong");
        req.setAttribute("idPhongChiDinh", idPhongChiDinh);

        // Luồng từ hồ sơ một phòng có màn hình riêng để đọc chính sách và chọn ngày,
        // không đưa người dùng qua trang tra cứu danh sách phòng chung.
        if (idPhongChiDinh != null) {
            List<Phong> requestedRooms = service.layPhongDeDat(List.of(idPhongChiDinh));
            req.setAttribute("phongDuocChon", requestedRooms.isEmpty() ? null : requestedRooms.get(0));
            req.setAttribute("ngayNhoNhat", LocalDate.now().toString());
            boolean daChonNgay = RequestUtil.chuoi(req, "nhanPhong") != null
                    || RequestUtil.chuoi(req, "traPhong") != null;
            if (daChonNgay) {
                try {
                    LocalDate nhan = RequestUtil.ngay(req, "nhanPhong");
                    LocalDate tra = RequestUtil.ngay(req, "traPhong");
                    List<Phong> available = service.traCuuPhongTrong(nhan, tra, null, null, 1,
                            req.getSession(false) == null ? null : req.getSession(false).getId());
                    boolean found = available.stream().anyMatch(p -> idPhongChiDinh.equals(p.getId()));
                    if (!found) throw new NghiepVuException("Phòng này đã có khách/đơn giữ hoặc đang bảo trì trong khoảng thời gian đã chọn. Vui lòng chọn thời gian khác.");
                    resp.sendRedirect(req.getContextPath() + "/dat-phong?action=formDat&idPhong="
                            + idPhongChiDinh + "&nhanPhong=" + nhan + "&traPhong=" + tra);
                    return;
                } catch (NghiepVuException e) {
                    req.setAttribute("loi", e.getMessage());
                    req.setAttribute("daKiemTraNgay", true);
                }
            }
            req.setAttribute("nhanPhong", req.getParameter("nhanPhong"));
            req.setAttribute("traPhong", req.getParameter("traPhong"));
            req.getRequestDispatcher(VIEW + "booking-start.jsp").forward(req, resp);
            return;
        }

        // Staff create bookings from a room's detail page so its dates are checked
        // before the booking form opens. Remove the old results-and-checkbox screen.
        if (coQuyenNhanVien(req.getSession(false))) {
            resp.sendRedirect(req.getContextPath() + "/so-do-phong");
            return;
        }

        // Chưa bấm "Tìm" (chưa có ngày) -> chỉ hiện form
        if (RequestUtil.chuoi(req, "nhanPhong") != null || RequestUtil.chuoi(req, "traPhong") != null) {
            try {
                var dsPhongTrong = service.traCuuPhongTrong(
                        RequestUtil.ngay(req, "nhanPhong"), RequestUtil.ngay(req, "traPhong"),
                        RequestUtil.soLong(req, "idHangPhong"), RequestUtil.soLong(req, "idLoaiGiuong"),
                        RequestUtil.soInt(req, "soNguoi", 1),
                        req.getSession(false) == null ? null : req.getSession(false).getId());
                req.setAttribute("dsPhongTrong", dsPhongTrong);
                req.setAttribute("daTim", true);
            } catch (NghiepVuException e) {
                req.setAttribute("loi", e.getMessage());
            }
        }
        var session = req.getSession(false);
        boolean staff = coQuyenNhanVien(session);
        req.getRequestDispatcher("/khach-hang/rooms.jsp").forward(req, resp);
    }

    // ================================================================= ĐẶT PHÒNG
    private void hienFormDat(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        phongRepository.dongBoTrangThaiPhong();
        var session = req.getSession(false);
        if (session == null || (session.getAttribute("currentKhachHang") == null
                && !coQuyenNhanVien(session))) {
            if (session == null) session = req.getSession(true);
            List<Long> pendingRooms = RequestUtil.danhSachLong(req, "idPhong");
            String pendingCheckIn = RequestUtil.chuoi(req, "nhanPhong");
            String pendingCheckOut = RequestUtil.chuoi(req, "traPhong");
            if (!pendingRooms.isEmpty() && pendingCheckIn != null && pendingCheckOut != null) {
                StringBuilder pending = new StringBuilder("/dat-phong?action=formDat&nhanPhong=")
                        .append(java.net.URLEncoder.encode(pendingCheckIn, java.nio.charset.StandardCharsets.UTF_8))
                        .append("&traPhong=")
                        .append(java.net.URLEncoder.encode(pendingCheckOut, java.nio.charset.StandardCharsets.UTF_8));
                for (Long roomId : pendingRooms) pending.append("&idPhong=").append(roomId);
                session.setAttribute("pendingCustomerBooking", pending.toString());
            }
            resp.sendRedirect(req.getContextPath() + "/index.jsp?msg=require_login");
            return;
        }
        try {
            List<Long> idPhong = RequestUtil.danhSachLong(req, "idPhong");
            LocalDate nhan = RequestUtil.ngay(req, "nhanPhong");
            LocalDate tra = RequestUtil.ngay(req, "traPhong");
            if (idPhong.isEmpty() || nhan == null || tra == null || !tra.isAfter(nhan))
                throw new NghiepVuException("Vui lòng chọn phòng và khoảng ngày hợp lệ trước khi đặt.");

            List<Phong> dsPhong = service.layPhongDeDat(idPhong);
            if (dsPhong.size() != idPhong.size())
                throw new NghiepVuException("Một số phòng đã bị xóa hoặc không còn tồn tại.");
            for (Long roomId : idPhong) {
                if (!service.phongDatDuoc(roomId, nhan, tra, session.getId()))
                    throw new NghiepVuException("Phòng " + roomId + " đã có đơn trùng ngày hoặc đang bảo trì. Vui lòng chọn ngày/phòng khác.");
            }
            java.time.LocalDateTime holdExpires = service.taoGiuChoPhong(session.getId(), idPhong, nhan, tra);
            long soDem = ChronoUnit.DAYS.between(nhan, tra);
            BigDecimal tamTinh = BigDecimal.ZERO;
            for (Phong p : dsPhong) tamTinh = tamTinh.add(p.getLoaiPhong().getGiaMoiDem());
            tamTinh = tamTinh.multiply(BigDecimal.valueOf(soDem));

            req.setAttribute("dsPhongChon", dsPhong);
            req.setAttribute("soDem", soDem);
            req.setAttribute("tienPhongTamTinh", tamTinh);   // chưa trừ giảm giá, chưa VAT - chỉ để tham khảo
            entity.KhachHang currentCustomer = (entity.KhachHang) session.getAttribute("currentKhachHang");
            req.setAttribute("currentCustomer", currentCustomer);
            if (currentCustomer == null) {
                req.setAttribute("dsKhachHang", service.timKhachHang(RequestUtil.chuoi(req, "tuKhoaKhach")));
            }
            req.setAttribute("nhanPhong", nhan.toString());
            req.setAttribute("traPhong", tra.toString());
            req.setAttribute("holdExpiresAt", holdExpires.toString());
            if (currentCustomer != null) req.getRequestDispatcher("/khach-hang/booking.jsp").forward(req, resp);
            else req.getRequestDispatcher(VIEW + "add.jsp").forward(req, resp);
        } catch (NghiepVuException e) {
            FlashMessage.loi(req, e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/dat-phong?action=timPhong");
        }
    }

    private void dat(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            if (!"true".equals(req.getParameter("xacNhanDieuKhoan")))
                throw new NghiepVuException("Vui lòng đọc và tích chọn đồng ý với điều khoản đặt phòng trước khi gửi đơn.");
            List<PhongYeuCau> phongs = new ArrayList<>();
            for (Long id : RequestUtil.danhSachLong(req, "idPhong")) {
                int nguoiLon = RequestUtil.soInt(req, "soNguoiLon_" + id, 1);
                int treDuoi6 = RequestUtil.soInt(req, "soTreEmDuoi6_" + id, 0);
                int treTu6 = RequestUtil.soInt(req, "soTreEmTu6Tuoi_" + id, 0);
                List<KhachLuuTruYeuCau> khachLuuTru = new ArrayList<>();
                for (int i = 0; i < nguoiLon + treDuoi6 + treTu6; i++) {
                    String prefix = "khachLuuTru_" + id + "_" + i + "_";
                    String hoTen = req.getParameter(prefix + "hoTen");
                    String ngaySinhText = req.getParameter(prefix + "ngaySinh");
                    String quocTich = req.getParameter(prefix + "quocTich");
                    String loaiGiayTo = req.getParameter(prefix + "loaiGiayTo");
                    String soGiayTo = req.getParameter(prefix + "soGiayTo");
                    String moTaGiayTo = req.getParameter(prefix + "moTaGiayTo");
                    if (hoTen == null || hoTen.isBlank() || ngaySinhText == null || ngaySinhText.isBlank()
                            || quocTich == null || quocTich.isBlank() || loaiGiayTo == null || loaiGiayTo.isBlank())
                        throw new NghiepVuException("Vui lòng kê khai họ tên, ngày sinh, quốc tịch và giấy tờ cho từng người ở phòng.");
                    java.time.LocalDate ngaySinh;
                    try { ngaySinh = java.time.LocalDate.parse(ngaySinhText); }
                    catch (java.time.format.DateTimeParseException e) {
                        throw new NghiepVuException("Ngày sinh của khách lưu trú không hợp lệ.");
                    }
                    if (ngaySinh.isAfter(java.time.LocalDate.now()))
                        throw new NghiepVuException("Ngày sinh không được ở trong tương lai.");
                    if (!Set.of("CCCD", "Hộ chiếu", "Khác", "Không có").contains(loaiGiayTo))
                        throw new NghiepVuException("Loại giấy tờ khách lưu trú không hợp lệ.");
                    if (!"Không có".equals(loaiGiayTo) && (soGiayTo == null || soGiayTo.isBlank()))
                        throw new NghiepVuException("Vui lòng nhập số giấy tờ.");
                    if ("Khác".equals(loaiGiayTo) && (moTaGiayTo == null || moTaGiayTo.isBlank()))
                        throw new NghiepVuException("Vui lòng ghi rõ tên giấy tờ khi chọn 'Khác'.");
                    khachLuuTru.add(new KhachLuuTruYeuCau(hoTen.trim(), ngaySinh, quocTich.trim(),
                            loaiGiayTo, soGiayTo == null ? null : soGiayTo.trim(),
                            moTaGiayTo == null ? null : moTaGiayTo.trim()));
                }
                phongs.add(new PhongYeuCau(id,
                        nguoiLon, treDuoi6, treTu6, khachLuuTru));
            }
            boolean customerSession = req.getSession(false) != null
                    && req.getSession(false).getAttribute("currentKhachHang") instanceof entity.KhachHang;
            String customerChoice = RequestUtil.chuoi(req, "idKhachHang");
            boolean newCustomer = !customerSession && "MOI".equalsIgnoreCase(customerChoice);
            Long selectedCustomerId = customerSession
                    ? ((entity.KhachHang) req.getSession(false).getAttribute("currentKhachHang")).getId()
                    : newCustomer ? null : RequestUtil.soLong(req, "idKhachHang");
            if (!customerSession && !newCustomer && selectedCustomerId == null)
                throw new NghiepVuException("Vui lòng chọn khách hàng hoặc chọn tạo khách hàng mới.");

            DatPhong dp = service.datPhong(new YeuCauDatPhong(
                    selectedCustomerId, RequestUtil.chuoi(req, "maGiamGia"),
                    RequestUtil.ngay(req, "nhanPhong"), RequestUtil.ngay(req, "traPhong"), phongs,
                    req.getSession(false) == null ? null : req.getSession(false).getId(),
                    newCustomer ? RequestUtil.chuoi(req, "khachHangMoiHoTen") : null,
                    newCustomer ? RequestUtil.chuoi(req, "khachHangMoiSoDienThoai") : null,
                    newCustomer ? RequestUtil.chuoi(req, "khachHangMoiEmail") : null));

            FlashMessage.thanhCong(req, "Đã tạo đơn " + dp.getMaDatPhong() + ". Thanh toán tiền cọc trong 30 phút; sau đó chờ lễ tân, quản lý hoặc admin kiểm tra và xác nhận.");
            resp.sendRedirect(req.getContextPath() + "/dat-phong?action=chiTiet&id=" + dp.getId());
        } catch (NghiepVuException e) {
            req.setAttribute("loi", e.getMessage());
            hienFormDat(req, resp);   // dựng lại form, các tham số người dùng nhập vẫn còn trong request
        }
    }

    /**
     * Tài khoản quản trị có thể không có hồ sơ trong bảng nhan_vien.
     * Các vai trò vận hành được xác định bằng vai trò đăng nhập; nhân viên khác
     * vẫn được nhận diện theo hồ sơ hiện có.
     */
    private boolean coQuyenNhanVien(jakarta.servlet.http.HttpSession session) {
        if (session == null) return false;
        if (session.getAttribute("currentUser") instanceof entity.NhanVien) return true;
        Object roleValue = session.getAttribute("currentRole");
        if (!(roleValue instanceof entity.VaiTro)) {
            Object userValue = session.getAttribute("currentNguoiDung");
            if (userValue instanceof entity.NguoiDung user) roleValue = user.getVaiTro();
        }
        if (!(roleValue instanceof entity.VaiTro role)) return false;
        String code = role.getMaVaiTro();
        return code != null && Set.of("ADMIN", "QUAN_LY", "LE_TAN").contains(code.trim().toUpperCase(java.util.Locale.ROOT));
    }

    private boolean coQuyenTraCuu(jakarta.servlet.http.HttpSession session) {
        if (coQuyenNhanVien(session)) return true;
        if (session == null) return false;
        Object roleValue = session.getAttribute("currentRole");
        if (!(roleValue instanceof entity.VaiTro)) {
            Object userValue = session.getAttribute("currentNguoiDung");
            if (userValue instanceof entity.NguoiDung user) roleValue = user.getVaiTro();
        }
        if (!(roleValue instanceof entity.VaiTro role) || role.getMaVaiTro() == null) return false;
        return Set.of("BUONG_PHONG", "KE_TOAN").contains(role.getMaVaiTro().trim().toUpperCase(java.util.Locale.ROOT));
    }

    // ================================================================= HỦY PHÒNG
    private void huy(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = null;
        try {
            id = RequestUtil.soLong(req, "id");
            boolean staff = coQuyenNhanVien(req.getSession(false));
            String loaiHuy = staff ? req.getParameter("loaiHuy") : "KHACH_HUY";
            var ls = service.huyDatPhong(id, loaiHuy, RequestUtil.chuoi(req, "ghiChu"));
            FlashMessage.thanhCong(req, "Đã hủy đơn đặt phòng. Số tiền giao dịch: " + ls.getSoTienGiaoDich().toPlainString() + " VNĐ.");
        } catch (NghiepVuException e) {
            FlashMessage.loi(req, e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + (id == null
                ? "/dat-phong" : "/dat-phong?action=chiTiet&id=" + id));
    }

    private void capNhatTrangThaiPhong(HttpServletRequest req, HttpServletResponse resp, boolean checkIn) throws IOException {
        Long id = null;
        try {
            id = RequestUtil.soLong(req, "id");
            Long idChiTiet = RequestUtil.soLong(req, "idChiTiet");
            if (id == null || idChiTiet == null) throw new NghiepVuException("Thiếu thông tin đơn hoặc phòng.");
            service.capNhatTrangThaiPhong(idChiTiet, checkIn);
            String message = checkIn ? "Đã nhận phòng thành công." : "Đã trả phòng thành công.";
            if (!checkIn && service.laDonDaHoanTat(id)) {
                boolean queued = hoaDonRepository.guiHoaDonQuaEmail(id);
                message += queued
                        ? " Hóa đơn đang được gửi tới email của khách hàng."
                        : " Chưa gửi được hóa đơn vì chưa cấu hình email gửi hoặc hồ sơ khách chưa có email.";
            }
            FlashMessage.thanhCong(req, message);
        } catch (NghiepVuException e) {
            FlashMessage.loi(req, e.getMessage());
        } catch (RuntimeException e) {
            log("Không thể cập nhật trạng thái nhận/trả phòng", e);
            FlashMessage.loi(req, "Không thể cập nhật nhận/trả phòng: " + loiGoc(e));
        }
        resp.sendRedirect(req.getContextPath() + (id == null
                ? "/dat-phong" : "/dat-phong?action=chiTiet&id=" + id));
    }

    private void xacNhanDon(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = null;
        try {
            id = RequestUtil.soLong(req, "id");
            service.xacNhanDonSauKiemTra(id);
            FlashMessage.thanhCong(req, "Đã xác nhận thông tin và chuyển đơn sang trạng thái Đã xác nhận.");
        } catch (NghiepVuException e) {
            FlashMessage.loi(req, e.getMessage());
        } catch (RuntimeException e) {
            log("Không thể xác nhận đơn sau khi kiểm tra", e);
            FlashMessage.loi(req, "Không thể xác nhận đơn. Vui lòng tải lại trang và thử lại.");
        }
        resp.sendRedirect(req.getContextPath() + (id == null ? "/dat-phong" : "/dat-phong?action=chiTiet&id=" + id));
    }

    private void doiPhong(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long bookingId = RequestUtil.soLong(req, "id");
        try {
            Long detailId = RequestUtil.soLong(req, "idChiTiet");
            Long roomId = RequestUtil.soLong(req, "idPhongMoi");
            if (bookingId == null || detailId == null || roomId == null)
                throw new NghiepVuException("Thiếu thông tin đơn hoặc phòng cần đổi.");
            Object currentUser = req.getSession(false).getAttribute("currentUser");
            Long staffId = currentUser instanceof NhanVien staff ? staff.getIdNhanVien() : null;
            service.doiPhong(detailId, roomId, staffId, RequestUtil.chuoi(req, "lyDo"));
            FlashMessage.thanhCong(req, "Đã đổi phòng và lưu lịch sử vào đơn.");
        } catch (NghiepVuException e) { FlashMessage.loi(req, e.getMessage()); }
        catch (RuntimeException e) { log("Không thể đổi phòng", e); FlashMessage.loi(req, "Không thể đổi phòng: " + loiGoc(e)); }
        resp.sendRedirect(req.getContextPath() + (bookingId == null ? "/dat-phong" : "/dat-phong?action=chiTiet&id=" + bookingId));
    }

    private void giaHan(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long bookingId = RequestUtil.soLong(req, "id");
        try {
            if (bookingId == null) throw new NghiepVuException("Thiếu đơn đặt phòng.");
            LocalDate newCheckout = RequestUtil.ngay(req, "ngayTraMoi");
            service.giaHanDatPhong(bookingId, newCheckout);
            FlashMessage.thanhCong(req, "Đã gia hạn lưu trú; số tiền phòng bổ sung đã được cộng vào hóa đơn.");
        } catch (NghiepVuException e) { FlashMessage.loi(req, e.getMessage()); }
        catch (RuntimeException e) { log("Không thể gia hạn đơn", e); FlashMessage.loi(req, "Không thể gia hạn: " + loiGoc(e)); }
        resp.sendRedirect(req.getContextPath() + (bookingId == null ? "/dat-phong" : "/dat-phong?action=chiTiet&id=" + bookingId));
    }

    private void kiemTraDoiPhong(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            service.kiemTraPhongDoi(RequestUtil.soLong(req, "idChiTiet"), RequestUtil.soLong(req, "idPhongMoi"));
            traJsonKiemTra(resp, true, "Phòng còn trống đến giờ trả phòng. Nhập lý do rồi xác nhận đổi phòng.");
        } catch (NghiepVuException e) { traJsonKiemTra(resp, false, e.getMessage()); }
        catch (RuntimeException e) { log("Không thể kiểm tra lịch đổi phòng", e); traJsonKiemTra(resp, false, loiGoc(e)); }
    }

    private void kiemTraGiaHan(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            service.kiemTraGiaHan(RequestUtil.soLong(req, "id"), RequestUtil.ngay(req, "ngayTraMoi"));
            traJsonKiemTra(resp, true, "Các phòng đều trống trong thời gian gia hạn. Xác nhận để cập nhật đơn.");
        } catch (NghiepVuException e) { traJsonKiemTra(resp, false, e.getMessage()); }
        catch (RuntimeException e) { log("Không thể kiểm tra lịch gia hạn", e); traJsonKiemTra(resp, false, loiGoc(e)); }
    }

    private void traJsonKiemTra(HttpServletResponse resp, boolean ok, String message) throws IOException {
        resp.setStatus(ok ? HttpServletResponse.SC_OK : HttpServletResponse.SC_CONFLICT);
        resp.setContentType("application/json;charset=UTF-8");
        String escaped = message == null ? "Không thể kiểm tra lịch." : message.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\r", " ");
        resp.getWriter().write("{\"ok\":" + ok + ",\"message\":\"" + escaped + "\"}");
    }

    private String loiGoc(Throwable error) {
        Throwable root = error;
        while (root.getCause() != null && root.getCause() != root) root = root.getCause();
        String message = root.getMessage();
        if (message == null || message.isBlank()) return "lỗi cơ sở dữ liệu không xác định.";
        // Keep the inline diagnostic short enough for the alert while retaining SQL Server's reason.
        message = message.replaceAll("\\s+", " ").trim();
        return message.length() > 240 ? message.substring(0, 240) + "…" : message;
    }
}
