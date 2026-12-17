package controller;

import entity.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import repository.*;
import util.FlashMessage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.*;

/**
 * Servlet điều hành sơ đồ phòng trực quan ({@code /so-do-phong}):
 * hiển thị ma trận phòng theo tòa nhà/tầng, lọc phòng trống theo ngày, giữ/hủy giữ chỗ nhanh (AJAX),
 * tạo đặt phòng nhanh, kiểm tra khách hàng theo số điện thoại và đổi trạng thái phòng (check-in/check-out/dọn phòng).
 */
@WebServlet(name = "controller.HomeServlet", value = {
        "/so-do-phong",
        "/so-do-phong/dat-phong",
        "/so-do-phong/giu-cho",
        "/so-do-phong/kiem-tra-khach-hang",
        "/so-do-phong/doi-trang-thai"
})
public class HomeServlet extends HttpServlet {
    private final PhongRepository phongRepository = new PhongRepository();
    private final TangRepository tangRepository = new TangRepository();
    private final ToaNhaRepository toaNhaRepository = new ToaNhaRepository();
    private final LoaiPhongRepository loaiPhongRepository = new LoaiPhongRepository();
    private final TienNghiPhongRepository tienNghiPhongRepository = new TienNghiPhongRepository();
    private final DatPhongRepository datPhongRepository = new DatPhongRepository();
    private final KhachHangRepository khachHangRepository = new KhachHangRepository();

    /**
     * Nạp dữ liệu sơ đồ phòng theo tòa nhà và bộ lọc ngày nhận/trả,
     * hoặc xử lý endpoint AJAX kiểm tra hồ sơ khách hàng theo số điện thoại.
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        // Sơ đồ phòng luôn phải phản ánh trạng thái phòng, tiện nghi và đơn đặt mới nhất (không cache).
        resp.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);

        HttpSession session = req.getSession(false);
        if (!laNhanVienDaDangNhap(session)) {
            resp.sendRedirect(req.getContextPath() + "/index.jsp?msg=require_login");
            return;
        }
        if (req.getRequestURI().endsWith("/so-do-phong/kiem-tra-khach-hang")) {
            if (!coQuyenDatPhongNhanh(session)) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            kiemTraKhachHangTheoSoDienThoai(req, resp);
            return;
        }
        FlashMessage.nap(req);

        // Giải phóng các phiên giữ chỗ quá hạn trước khi vẽ sơ đồ, đồng thời đánh dấu phòng đang được phiên hiện tại giữ.
        datPhongRepository.giaiPhongGiuChoHetHan();
        phongRepository.dongBoTrangThaiPhong();
        Map<Long, Boolean> sessionHoldRoomIds = new HashMap<>();
        for (Long id : datPhongRepository.layPhongGiuChoTheoPhien(session.getId())) sessionHoldRoomIds.put(id, true);
        req.setAttribute("sessionHoldRoomIds", sessionHoldRoomIds);
        Map<Long, Long> inStayBookingByRoom = datPhongRepository.layDonDangLuuTruTheoPhong();
        req.setAttribute("inStayBookingByRoom", inStayBookingByRoom);
        req.setAttribute("inStayBookingCodeByRoom", datPhongRepository.layMaDonDangLuuTruTheoPhong());
        req.setAttribute("drawerActiveServices", new DichVuRepository().search(null, "Hoạt động"));
        var couponRepo = new MaGiamGiaRepository();
        req.setAttribute("drawerServiceCoupons", couponRepo.findCurrentlyUsableServiceCoupons());
        req.setAttribute("inStayCouponHints", couponRepo.layThongTinMaDichVuTheoDon(inStayBookingByRoom.values()));

        // Lấy master data
        List<ToaNha> listToaNha = toaNhaRepository.getAll();
        List<Tang> listTang = tangRepository.getAll();
        List<LoaiPhong> listLoaiPhong = loaiPhongRepository.getAll();
        List<Phong> allRooms = phongRepository.getAll();
        List<TienNghiPhong> allTienNghi = tienNghiPhongRepository.getAll();

        Map<Long, ToaNha> mapToaNha = new HashMap<>();
        for (ToaNha tn : listToaNha) mapToaNha.put(tn.getIdToaNha(), tn);

        Map<Long, Tang> mapTang = new HashMap<>();
        for (Tang t : listTang) mapTang.put(t.getIdTang(), t);

        Map<Long, LoaiPhong> mapLoaiPhong = new HashMap<>();
        for (LoaiPhong lp : listLoaiPhong) mapLoaiPhong.put(lp.getIdLoaiPhong(), lp);

        // Đọc tham số trước khi tính trạng thái để ngày lọc cũng ảnh hưởng sơ đồ.
        String selectedBuildingCode = req.getParameter("building");
        Long openRoomId = null;
        try { openRoomId = Long.valueOf(req.getParameter("openRoomId")); }
        catch (RuntimeException ignored) { }
        if (openRoomId != null) {
            final Long targetId = openRoomId;
            Phong targetRoom = allRooms.stream().filter(room -> targetId.equals(room.getId())).findFirst().orElse(null);
            Tang targetFloor = targetRoom == null ? null : mapTang.get(targetRoom.getIdTang());
            ToaNha targetBuilding = targetFloor == null ? null : mapToaNha.get(targetFloor.getIdToaNha());
            if (targetBuilding != null) selectedBuildingCode = targetBuilding.getMaToaNha();
            req.setAttribute("openRoomId", targetId);
        }
        if (selectedBuildingCode == null || selectedBuildingCode.isEmpty()) {
            selectedBuildingCode = listToaNha.isEmpty() ? null : listToaNha.get(0).getMaToaNha();
        }
        String filterTangStr = req.getParameter("tang");
        String filterLoaiPhongStr = req.getParameter("loaiPhong");
        String filterTrangThai = req.getParameter("trangThai");
        String filterView = req.getParameter("view");
        String searchKeyword = req.getParameter("search");
        String minPrice = req.getParameter("minPrice");
        String maxPrice = req.getParameter("maxPrice");
        String checkInDate = req.getParameter("checkInDate");
        String checkOutDate = req.getParameter("checkOutDate");
        LocalDate selectedCheckIn = null;
        LocalDate selectedCheckOut = null;
        String filterError = null;
        if ((checkInDate != null && !checkInDate.isBlank()) || (checkOutDate != null && !checkOutDate.isBlank())) {
            try {
                if (checkInDate == null || checkInDate.isBlank() || checkOutDate == null || checkOutDate.isBlank()) {
                    filterError = "Vui lòng chọn cả ngày nhận và ngày trả để lọc tình trạng phòng theo thời gian.";
                } else {
                    selectedCheckIn = LocalDate.parse(checkInDate);
                    selectedCheckOut = LocalDate.parse(checkOutDate);
                    if (selectedCheckIn.isBefore(LocalDate.now())) {
                        filterError = "Ngày nhận phòng không được ở trong quá khứ.";
                        selectedCheckIn = null;
                        selectedCheckOut = null;
                    } else if (!selectedCheckOut.isAfter(selectedCheckIn)) {
                        filterError = "Ngày trả phòng phải sau ngày nhận phòng ít nhất 1 ngày.";
                        selectedCheckIn = null;
                        selectedCheckOut = null;
                    }
                }
            } catch (DateTimeParseException e) {
                filterError = "Ngày nhận hoặc ngày trả không hợp lệ.";
                selectedCheckIn = null;
                selectedCheckOut = null;
            }
        }
        Set<Long> bookableRoomIds = null;
        if (selectedCheckIn != null && selectedCheckOut != null) {
            try {
                bookableRoomIds = datPhongRepository
                        .traCuuPhongTrong(selectedCheckIn, selectedCheckOut, null, null, 1, session.getId())
                        .stream().map(Phong::getId).collect(java.util.stream.Collectors.toSet());
            } catch (NghiepVuException e) {
                filterError = e.getMessage();
                bookableRoomIds = Set.of();
            }
        }
        Map<Long, String> bookingRoomStatuses = selectedCheckIn != null
                ? phongRepository.getBookingRoomStatuses(selectedCheckIn, selectedCheckOut)
                : phongRepository.getBookingRoomStatuses();
        phongRepository.apDungTrangThaiDon(allRooms, bookingRoomStatuses);
        if (selectedCheckIn != null && selectedCheckOut != null) {
            for (Phong room : allRooms) {
                String state = room.getTrangThai();
                boolean waitingForCleaning = Phong.CAN_DON.equalsIgnoreCase(state)
                        || "Chờ dọn phòng".equalsIgnoreCase(state)
                        || "CHO_DON".equalsIgnoreCase(state)
                        || "CHO_DON_DEP".equalsIgnoreCase(state);
                if (waitingForCleaning && room.getLoaiPhong() != null
                        && datPhongRepository.phongDatDuoc(room.getId(), selectedCheckIn, selectedCheckOut, session.getId())) {
                    room.setTrangThai(Phong.SAN_SANG);
                }
            }
        }

        // Đếm trạng thái phòng
        long countReady = 0;
        long countReserved = 0;
        long countOccupied = 0;
        long countCleaning = 0;
        long countMaintain = 0;

        for (Phong p : allRooms) {
            String tt = p.getTrangThai();
            if ("SAN_SANG".equalsIgnoreCase(tt) || "Sẵn sàng".equalsIgnoreCase(tt)) countReady++;
            else if ("GIU_CHO".equalsIgnoreCase(tt) || "Giữ chỗ".equalsIgnoreCase(tt)
                    || "TAM_GIU".equalsIgnoreCase(tt) || "Tạm giữ".equalsIgnoreCase(tt)) countReserved++;
            else if ("DANG_O".equalsIgnoreCase(tt) || "Đang ở".equalsIgnoreCase(tt)) countOccupied++;
            else if ("CAN_DON".equalsIgnoreCase(tt) || "Cần dọn".equalsIgnoreCase(tt)) countCleaning++;
            else if ("BAO_TRI".equalsIgnoreCase(tt) || "Bảo trì".equalsIgnoreCase(tt)) countMaintain++;
        }

        // Đọc các tham số bộ lọc và tìm kiếm
        // Tìm id tòa nhà đang chọn
        Long selectedBuildingId = null;
        for (ToaNha tn : listToaNha) {
            if (selectedBuildingCode != null && tn.getMaToaNha().equalsIgnoreCase(selectedBuildingCode)) {
                selectedBuildingId = tn.getIdToaNha();
                break;
            }
        }
        if (selectedBuildingId == null && !listToaNha.isEmpty()) {
            selectedBuildingId = listToaNha.get(0).getIdToaNha();
            selectedBuildingCode = listToaNha.get(0).getMaToaNha();
        }
        List<Integer> selectedBuildingFloors = new ArrayList<>();
        for (Tang floor : listTang) {
            if (selectedBuildingId != null && selectedBuildingId.equals(floor.getIdToaNha())) {
                selectedBuildingFloors.add(floor.getSoTang());
            }
        }
        selectedBuildingFloors = selectedBuildingFloors.stream().distinct().sorted().toList();
        req.setAttribute("selectedBuildingFloors", selectedBuildingFloors);
        req.setAttribute("maxBuildingFloor", selectedBuildingFloors.stream().mapToInt(Integer::intValue).max().orElse(0));

        // Lọc danh sách phòng theo tòa nhà và các tiêu chí
        List<Phong> filteredRooms = new ArrayList<>();
        for (Phong p : allRooms) {
            Tang t = mapTang.get(p.getIdTang());
            if (t == null) continue;

            // Lọc tòa nhà
            if (selectedBuildingId != null && !selectedBuildingId.equals(t.getIdToaNha())) {
                continue;
            }
            // Khi lọc theo khoảng ngày nhận/trả: chỉ giữ các phòng thực sự đặt được trong khoảng ngày đó.
            if (bookableRoomIds != null && !bookableRoomIds.contains(p.getId())) {
                continue;
            }

            // Bộ lọc tầng/loại/view/trạng thái/từ khóa được áp dụng trên DOM
            // để sơ đồ giữ nguyên trang và có thể mở rộng kết quả ngay lập tức.
            filteredRooms.add(p);
        }

        // Phân trang danh sách phòng: ĐÚNG 10 DÒNG DỮ LIỆU / TRANG THEO YÊU CẦU
        int page = 1;
        int pageSize = 10;
        String pageStr = req.getParameter("page");
        if (pageStr != null && !pageStr.isEmpty()) {
            try {
                page = Math.max(1, Integer.parseInt(pageStr));
            } catch (NumberFormatException ignored) {}
        }

        int totalFiltered = filteredRooms.size();
        int totalPages = (int) Math.ceil((double) totalFiltered / pageSize);
        if (totalPages == 0) totalPages = 1;
        if (page > totalPages) page = totalPages;

        int fromIndex = (page - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, totalFiltered);
        List<Phong> pagedRooms = (fromIndex < totalFiltered) ? filteredRooms.subList(fromIndex, toIndex) : Collections.emptyList();

        // Chuẩn bị ma trận sơ đồ phòng theo Tầng (từ danh sách phòng đã lọc hoặc toàn bộ tòa nhà)
        Map<Integer, List<Phong>> matrixFloors = new TreeMap<>(Collections.reverseOrder());
        for (Phong p : filteredRooms) {
            Tang t = mapTang.get(p.getIdTang());
            if (t != null) {
                matrixFloors.computeIfAbsent(t.getSoTang(), k -> new ArrayList<>()).add(p);
            }
        }
        for (List<Phong> roomList : matrixFloors.values()) {
            roomList.sort(Comparator.comparing(Phong::getMaPhong));
        }

        // Đẩy dữ liệu ra view
        req.setAttribute("listToaNha", listToaNha);
        req.setAttribute("listTang", listTang);
        req.setAttribute("listLoaiPhong", listLoaiPhong);
        req.setAttribute("listTienNghi", allTienNghi);
        req.setAttribute("mapToaNha", mapToaNha);
        req.setAttribute("mapTang", mapTang);
        req.setAttribute("mapLoaiPhong", mapLoaiPhong);

        req.setAttribute("totalRooms", allRooms.size());
        req.setAttribute("countReady", countReady);
        req.setAttribute("countReserved", countReserved);
        req.setAttribute("countOccupied", countOccupied);
        req.setAttribute("countCleaning", countCleaning);
        req.setAttribute("countMaintain", countMaintain);

        req.setAttribute("selectedBuildingCode", selectedBuildingCode);
        req.setAttribute("selectedBuildingId", selectedBuildingId);
        req.setAttribute("selectedBuildingName", selectedBuildingId == null ? "" : mapToaNha.get(selectedBuildingId).getTen());
        req.setAttribute("filterTang", filterTangStr);
        req.setAttribute("filterLoaiPhong", filterLoaiPhongStr);
        req.setAttribute("filterTrangThai", filterTrangThai);
        req.setAttribute("filterView", filterView);
        req.setAttribute("searchKeyword", searchKeyword);
        req.setAttribute("minPrice", minPrice);
        req.setAttribute("maxPrice", maxPrice);
        req.setAttribute("checkInDate", checkInDate);
        req.setAttribute("checkOutDate", checkOutDate);
        req.setAttribute("filterError", filterError);

        req.setAttribute("pagedRooms", pagedRooms);
        req.setAttribute("matrixFloors", matrixFloors);
        req.setAttribute("currentPage", page);
        req.setAttribute("pageSize", pageSize);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("totalFiltered", totalFiltered);
        req.setAttribute("canQuickBook", coQuyenDatPhongNhanh(session));

        req.getRequestDispatcher("/trang-chu/home.jsp").forward(req, resp);
    }

    /**
     * Điều phối các yêu cầu POST từ sơ đồ phòng: giữ/hủy giữ chỗ tạm (JSON),
     * đặt phòng nhanh và cập nhật trạng thái phòng.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession(false);
        if (!laNhanVienDaDangNhap(session)) {
            resp.sendRedirect(req.getContextPath() + "/index.jsp?msg=require_login");
            return;
        }

        String uri = req.getRequestURI();
        if (uri.endsWith("/so-do-phong/giu-cho")) {
            resp.setCharacterEncoding("UTF-8");
            resp.setContentType("application/json;charset=UTF-8");
            if (!coQuyenDatPhongNhanh(session)) {
                resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
                ghiJsonLoi(resp, "Chỉ Admin, Quản lý và Lễ tân được giữ phòng trên sơ đồ.");
            } else if ("giuCho".equals(req.getParameter("action"))) {
                taoGiuChoNhanh(req, resp);
            } else if ("huyGiu".equals(req.getParameter("action"))) {
                huyGiuChoNhanh(req, resp);
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                ghiJsonLoi(resp, "Yêu cầu giữ phòng không hợp lệ. Tải lại trang rồi thử lại.");
            }
            return;
        }
        if (uri.contains("dat-phong")) {
            if (!coQuyenDatPhongNhanh(session)) {
                if ("giuCho".equals(req.getParameter("action"))) {
                    resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    resp.setContentType("application/json;charset=UTF-8");
                    resp.getWriter().write("{\"ok\":false,\"message\":\"Chỉ Admin, Quản lý và Lễ tân được giữ phòng trên sơ đồ.\"}");
                } else {
                    FlashMessage.loi(req, "Chỉ Admin, Quản lý và Lễ tân được tạo đặt phòng từ sơ đồ.");
                    redirectToMap(resp, req, req.getParameter("building"));
                }
                return;
            }
            String action = req.getParameter("action");
            if ("giuCho".equals(action)) taoGiuChoNhanh(req, resp);
            else if ("huyGiu".equals(action)) huyGiuChoNhanh(req, resp);
            else datPhongNhanh(req, resp);
        } else if (uri.contains("doi-trang-thai")) {
            doiTrangThaiPhong(req, resp);
        }
    }

    /**
     * Kiểm tra phiên hiện tại có quyền giữ chỗ và đặt phòng nhanh trên sơ đồ (ADMIN, QUAN_LY, LE_TAN) hay không.
     */
    private boolean coQuyenDatPhongNhanh(HttpSession session) {
        Object roleValue = session == null ? null : session.getAttribute("currentRole");
        if (roleValue instanceof VaiTro role && laVaiTroDatPhongNhanh(role)) return true;

        // Dự phòng đọc vai trò từ tài khoản/nhân viên nếu thuộc tính currentRole trong session chưa được nạp lại.
        Object userValue = session == null ? null : session.getAttribute("currentNguoiDung");
        if (userValue instanceof NguoiDung user && laVaiTroDatPhongNhanh(user.getVaiTro())) return true;

        Object employeeValue = session == null ? null : session.getAttribute("currentUser");
        return employeeValue instanceof NhanVien employee && laVaiTroDatPhongNhanh(employee.getVaiTro());
    }

    /**
     * Kiểm tra phiên đăng nhập có thuộc tài khoản nhân viên nội bộ (không phải KHACH_HANG) hay không.
     */
    private boolean laNhanVienDaDangNhap(HttpSession session) {
        if (session == null) return false;
        Object account = session.getAttribute("currentNguoiDung");
        Object roleValue = session.getAttribute("currentRole");
        VaiTro role = roleValue instanceof VaiTro currentRole ? currentRole :
                account instanceof NguoiDung user ? user.getVaiTro() : null;
        if (!(account instanceof NguoiDung) || role == null || role.getMaVaiTro() == null) return false;
        return !"KHACH_HANG".equalsIgnoreCase(role.getMaVaiTro());
    }

    /**
     * Kiểm tra đối tượng vai trò có thuộc nhóm được phép đặt phòng nhanh (ADMIN, QUAN_LY, LE_TAN) hay không.
     */
    private boolean laVaiTroDatPhongNhanh(VaiTro role) {
        if (role == null) return false;
        String code = role.getMaVaiTro();
        String name = role.getTenVaiTro();
        Set<String> allowed = Set.of("ADMIN", "QUAN_LY", "LE_TAN");
        return (code != null && allowed.contains(code.trim().toUpperCase(Locale.ROOT)))
                || (name != null && allowed.contains(name.trim().toUpperCase(Locale.ROOT)));
    }

    /**
     * Tạo phiên giữ phòng tạm thời trên sơ đồ cho session nhân viên hiện tại và trả về thời điểm hết hạn dạng JSON.
     */
    private void taoGiuChoNhanh(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        try {
            Long roomId = Long.valueOf(req.getParameter("idPhong"));
            LocalDate checkIn = LocalDate.parse(req.getParameter("nhanPhong"));
            LocalDate checkOut = LocalDate.parse(req.getParameter("traPhong"));
            LocalDateTime expires = datPhongRepository.taoGiuChoPhong(req.getSession(false).getId(),
                    List.of(roomId), checkIn, checkOut);
            resp.getWriter().write("{\"ok\":true,\"expiresAt\":\"" + expires + "\"}");
        } catch (NghiepVuException e) {
            resp.setStatus(HttpServletResponse.SC_CONFLICT);
            ghiJsonLoi(resp, e.getMessage() == null ? "Không thể giữ phòng." : e.getMessage());
        } catch (RuntimeException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            ghiJsonLoi(resp, "Máy chủ chưa giữ được phòng. Vui lòng tải lại trang hoặc liên hệ quản lý.");
            log("Lỗi máy chủ khi tạo phiên giữ phòng", e);
        }
    }

    /** Ghi phản hồi JSON báo lỗi với thông điệp đã được escape ký tự đặc biệt. */
    private void ghiJsonLoi(HttpServletResponse resp, String message) throws IOException {
        String safe = message.replace("\\", "\\\\").replace("\"", "\\\"").replace("\r", " ").replace("\n", " ");
        resp.getWriter().write("{\"ok\":false,\"message\":\"" + safe + "\"}");
    }

    /**
     * Giải phóng phiên giữ chỗ tạm thời của session hiện tại cho một phòng (hoặc toàn bộ phòng đang giữ) và trả JSON.
     */
    private void huyGiuChoNhanh(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        try {
            String roomText = req.getParameter("idPhong");
            Long roomId = roomText == null || roomText.isBlank() ? null : Long.valueOf(roomText);
            datPhongRepository.huyGiuChoPhong(req.getSession(false).getId(), roomId);
            resp.getWriter().write("{\"ok\":true}");
        } catch (RuntimeException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"ok\":false,\"message\":\"Không giải phóng được phòng. Hãy tải lại trang.\"}");
            log("Không thể giải phóng phiên giữ phòng trên sơ đồ", e);
        }
    }

    /**
     * Tạo đơn đặt phòng nhanh trực tiếp từ sơ đồ phòng; tự động tạo hồ sơ khách hàng mới nếu số điện thoại chưa tồn tại.
     */
    private void datPhongNhanh(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String building = req.getParameter("building");
        try {
            if (!"true".equals(req.getParameter("xacNhanDieuKhoan")))
                throw new NghiepVuException("Vui lòng đọc và tích chọn đồng ý với điều khoản đặt phòng trước khi gửi đơn.");
            String idPhongText = req.getParameter("idPhong");
            if (idPhongText == null || idPhongText.isBlank()) throw new NghiepVuException("Thiếu phòng cần đặt.");
            Long idPhong = Long.valueOf(idPhongText);
            String hoTen = req.getParameter("tenKhach");
            String soDienThoai = req.getParameter("sdtKhach");
            if (hoTen == null || hoTen.isBlank() || soDienThoai == null || soDienThoai.isBlank())
                throw new NghiepVuException("Vui lòng nhập họ tên và số điện thoại khách hàng.");

            LocalDate nhan = LocalDate.parse(req.getParameter("nhanPhong"));
            LocalDate tra = LocalDate.parse(req.getParameter("traPhong"));
            KhachHang khach = khachHangRepository.findBySoDienThoai(soDienThoai.trim());
            if (khach == null) {
                String email = req.getParameter("emailKhach");
                if (email == null || email.isBlank())
                    throw new NghiepVuException("Khách chưa có hồ sơ. Vui lòng nhập email để tạo khách hàng mới.");
                khach = new KhachHang();
                khach.setHoTen(hoTen.trim());
                khach.setSoDienThoai(soDienThoai.trim());
                khach.setEmail(email.trim());
                khachHangRepository.add(khach);
                khach = khachHangRepository.findBySoDienThoai(soDienThoai.trim());
            }
            if (khach == null) throw new NghiepVuException("Không lưu được hồ sơ khách hàng. Vui lòng thử lại.");

            int adults = parseInt(req.getParameter("nguoiLon"), 1);
            int children = parseInt(req.getParameter("treEm"), 0);
            int children6To11 = parseInt(req.getParameter("treEm6_11"), 0);
            List<KhachLuuTruYeuCau> guests = new ArrayList<>();
            for (int i = 0; i < adults + children + children6To11; i++) {
                String prefix = "khachLuuTru_" + idPhong + "_" + i + "_";
                String guestName = req.getParameter(prefix + "hoTen");
                String birthText = req.getParameter(prefix + "ngaySinh");
                String nationality = req.getParameter(prefix + "quocTich");
                String documentType = req.getParameter(prefix + "loaiGiayTo");
                String documentNumber = req.getParameter(prefix + "soGiayTo");
                String otherDocumentName = req.getParameter(prefix + "moTaGiayTo");
                if (guestName == null || guestName.isBlank() || birthText == null || birthText.isBlank()
                        || nationality == null || nationality.isBlank() || documentType == null || documentType.isBlank())
                    throw new NghiepVuException("Vui lòng kê khai thông tin từng người lưu trú trước khi tạo đơn.");
                LocalDate birthDate = LocalDate.parse(birthText);
                guests.add(new KhachLuuTruYeuCau(guestName.trim(), birthDate, nationality.trim(), documentType,
                        documentNumber == null ? null : documentNumber.trim(),
                        otherDocumentName == null ? null : otherDocumentName.trim()));
            }
            DatPhong booking = datPhongRepository.datPhong(new YeuCauDatPhong(
                    khach.getId(), null, nhan, tra,
                    List.of(new PhongYeuCau(idPhong, adults, children, children6To11, guests)),
                    req.getSession(false) == null ? null : req.getSession(false).getId()));
            FlashMessage.thanhCong(req, "Đã tạo đơn đặt phòng " + booking.getMaDatPhong() + " và lưu vào cơ sở dữ liệu.");
        } catch (NumberFormatException | DateTimeParseException e) {
            FlashMessage.loi(req, "Mã phòng, số điện thoại hoặc ngày đặt phòng không hợp lệ.");
        } catch (NghiepVuException e) {
            FlashMessage.loi(req, e.getMessage());
        } catch (RuntimeException e) {
            FlashMessage.loi(req, "Không thể lưu đặt phòng. Kiểm tra thông tin khách và kết nối cơ sở dữ liệu.");
            log("Không thể tạo đặt phòng từ sơ đồ phòng", e);
        }
        redirectToMap(resp, req, building);
    }

    /**
     * Endpoint AJAX kiểm tra số điện thoại đã có hồ sơ khách hàng hay chưa để tự động điền email trên modal đặt phòng nhanh.
     */
    private void kiemTraKhachHangTheoSoDienThoai(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        resp.setHeader("Cache-Control", "no-store");
        String phone = req.getParameter("soDienThoai");
        KhachHang customer = phone == null || phone.isBlank()
                ? null : khachHangRepository.findBySoDienThoai(phone.trim());
        String email = customer == null || customer.getEmail() == null ? "null"
                : "\"" + escapeJson(customer.getEmail()) + "\"";
        resp.getWriter().write("{\"exists\":" + (customer != null) + ",\"email\":" + email + "}");
    }

    /** Escape các ký tự đặc biệt trước khi ghép chuỗi vào JSON thủ công. */
    private String escapeJson(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\r", "\\r").replace("\n", "\\n").replace("\t", "\\t");
    }

    /** Chuyển chuỗi sang số nguyên, trả về giá trị mặc định nếu chuỗi rỗng. */
    private int parseInt(String value, int fallback) {
        try { return value == null || value.isBlank() ? fallback : Integer.parseInt(value); }
        catch (NumberFormatException e) { throw e; }
    }

    /** Chuyển hướng quay lại sơ đồ phòng và giữ nguyên tòa nhà đang xem (nếu có). */
    private void redirectToMap(HttpServletResponse resp, HttpServletRequest req, String building) throws IOException {
        String target = req.getContextPath() + "/so-do-phong";
        if (building != null && !building.isBlank()) target += "?building=" + java.net.URLEncoder.encode(building, java.nio.charset.StandardCharsets.UTF_8);
        resp.sendRedirect(target);
    }

    /**
     * Cập nhật nhanh trạng thái phòng từ sơ đồ:
     * - Chuyển sang {@code DANG_O} sẽ tự động check-in đơn đã xác nhận (nếu có).
     * - Chuyển sang {@code CAN_DON}/{@code SAN_SANG} khi phòng đang có khách sẽ thực hiện check-out.
     * - Chuyển sang {@code SAN_SANG} sẽ tự động hoàn tất các nhiệm vụ dọn phòng đang mở.
     */
    private void doiTrangThaiPhong(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String idPhongStr = req.getParameter("idPhong");
        String trangThaiMoi = req.getParameter("trangThaiMoi");
        String building = req.getParameter("building");

        Set<String> allowedStatuses = Set.of("SAN_SANG", "GIU_CHO", "DANG_O", "CAN_DON", "BAO_TRI");
        if (idPhongStr != null && !idPhongStr.isEmpty() && allowedStatuses.contains(trangThaiMoi)) {
            Long idPhong = Long.valueOf(idPhongStr);
            try {
                if ("DANG_O".equals(trangThaiMoi)) {
                    DatPhongChiTiet activeBooking = phongRepository.getBookingPeriods(idPhong).stream()
                            .filter(ct -> DatPhongChiTiet.DA_XAC_NHAN.equals(ct.getTrangThai())
                                    || "DA_XAC_NHAN".equalsIgnoreCase(ct.getTrangThai()))
                            .findFirst()
                            .orElse(null);
                    if (activeBooking != null) {
                        datPhongRepository.capNhatTrangThaiPhong(activeBooking.getId(), true);
                        FlashMessage.thanhCong(req, "Đã nhận phòng (check-in) thành công!");
                        redirectToMap(resp, req, building);
                        return;
                    }
                } else if ("CAN_DON".equals(trangThaiMoi) || "SAN_SANG".equals(trangThaiMoi)) {
                    DatPhongChiTiet stayingBooking = phongRepository.getBookingPeriods(idPhong).stream()
                            .filter(ct -> DatPhongChiTiet.KHACH_DANG_O.equals(ct.getTrangThai())
                                    || "KHACH_DANG_O".equalsIgnoreCase(ct.getTrangThai()))
                            .findFirst()
                            .orElse(null);
                    if (stayingBooking != null) {
                        datPhongRepository.capNhatTrangThaiPhong(stayingBooking.getId(), false);
                        FlashMessage.thanhCong(req, "Đã trả phòng (check-out) thành công!");
                        redirectToMap(resp, req, building);
                        return;
                    }
                }
                Phong phong = phongRepository.getOne(idPhong);
                if (phong != null) {
                    String nextStatus = phong.getLoaiPhong() == null ? Phong.BAO_TRI : trangThaiMoi.trim();
                    phong.setTrangThai(nextStatus);
                    phongRepository.update(phong);
                    if ("SAN_SANG".equalsIgnoreCase(nextStatus)) {
                        new repository.NhiemVuDonPhongRepository().completeOpenTasksForRoom(idPhong);
                    }
                }
            } catch (NghiepVuException e) {
                FlashMessage.loi(req, e.getMessage());
                redirectToMap(resp, req, building);
                return;
            }
        }

        String redirectUrl = req.getContextPath() + "/so-do-phong?success=status_updated";
        if (building != null && !building.isEmpty()) {
            redirectUrl += "&building=" + building;
        }
        resp.sendRedirect(redirectUrl);
    }
}
