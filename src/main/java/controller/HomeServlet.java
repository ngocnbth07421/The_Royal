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

@WebServlet(name = "controller.HomeServlet", value = {
        "/so-do-phong",
        "/so-do-phong/dat-phong",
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

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        // The room map must always reflect the latest room, amenity, and booking state.
        resp.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("currentUser") == null) {
            resp.sendRedirect(req.getContextPath() + "/index.jsp?msg=require_login");
            return;
        }
        FlashMessage.nap(req);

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
        if (selectedBuildingCode == null || selectedBuildingCode.isEmpty()) {
            selectedBuildingCode = listToaNha.isEmpty() ? null : listToaNha.get(0).getMaToaNha();
        }
        String filterTangStr = req.getParameter("tang");
        String filterLoaiPhongStr = req.getParameter("loaiPhong");
        String filterTrangThai = req.getParameter("trangThai");
        String filterView = req.getParameter("view");
        String searchKeyword = req.getParameter("search");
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
                    if (!selectedCheckOut.isAfter(selectedCheckIn)) {
                        filterError = "Ngày trả phải sau ngày nhận phòng.";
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
        Map<Long, String> bookingRoomStatuses = selectedCheckIn != null
                ? phongRepository.getBookingRoomStatuses(selectedCheckIn, selectedCheckOut)
                : phongRepository.getBookingRoomStatuses();

        // Đếm trạng thái phòng
        long countReady = 0;
        long countReserved = 0;
        long countOccupied = 0;
        long countCleaning = 0;
        long countMaintain = 0;

        for (Phong p : allRooms) {
            String bookingStatus = bookingRoomStatuses.get(p.getId());
            // Keep maintenance/cleaning flags managed by staff; derive ready/reserved/occupied
            // from active booking rows so a newly saved booking immediately updates the map.
            if (bookingStatus != null && !Phong.BAO_TRI.equalsIgnoreCase(p.getTrangThai())
                    && !Phong.CAN_DON.equalsIgnoreCase(p.getTrangThai())) {
                p.setTrangThai(bookingStatus);
            } else if (bookingStatus == null && !Phong.BAO_TRI.equalsIgnoreCase(p.getTrangThai())
                    && !Phong.CAN_DON.equalsIgnoreCase(p.getTrangThai())
                    && ("GIU_CHO".equalsIgnoreCase(p.getTrangThai()) || "Giữ chỗ".equalsIgnoreCase(p.getTrangThai())
                    || Phong.DANG_O.equalsIgnoreCase(p.getTrangThai()) || "Đang ở".equalsIgnoreCase(p.getTrangThai()))) {
                // Avoid stale reservation/occupancy states from hiding an available room in filters.
                p.setTrangThai(Phong.SAN_SANG);
            }
            String tt = p.getTrangThai();
            if ("SAN_SANG".equalsIgnoreCase(tt) || "Sẵn sàng".equalsIgnoreCase(tt)) countReady++;
            else if ("GIU_CHO".equalsIgnoreCase(tt) || "Giữ chỗ".equalsIgnoreCase(tt)) countReserved++;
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

        // Lọc danh sách phòng theo tòa nhà và các tiêu chí
        List<Phong> filteredRooms = new ArrayList<>();
        for (Phong p : allRooms) {
            Tang t = mapTang.get(p.getIdTang());
            if (t == null) continue;

            // Lọc tòa nhà
            if (selectedBuildingId != null && !selectedBuildingId.equals(t.getIdToaNha())) {
                continue;
            }

            // Lọc tầng
            if (filterTangStr != null && !filterTangStr.isEmpty() && !filterTangStr.equals("ALL")) {
                try {
                    int ft = Integer.parseInt(filterTangStr);
                    if (t.getSoTang() != ft) continue;
                } catch (NumberFormatException ignored) {}
            }

            // Lọc loại phòng
            if (filterLoaiPhongStr != null && !filterLoaiPhongStr.isEmpty() && !filterLoaiPhongStr.equals("ALL")) {
                try {
                    Long flp = Long.valueOf(filterLoaiPhongStr);
                    if (!flp.equals(p.getIdLoaiPhong())) continue;
                } catch (NumberFormatException ignored) {}
            }

            // Lọc trạng thái
            if (filterTrangThai != null && !filterTrangThai.isEmpty() && !filterTrangThai.equals("ALL")) {
                String tt = p.getTrangThai();
                boolean match = false;
                if ("SAN_SANG".equalsIgnoreCase(filterTrangThai) && ("SAN_SANG".equalsIgnoreCase(tt) || "Sẵn sàng".equalsIgnoreCase(tt))) match = true;
                else if ("GIU_CHO".equalsIgnoreCase(filterTrangThai) && ("GIU_CHO".equalsIgnoreCase(tt) || "Giữ chỗ".equalsIgnoreCase(tt))) match = true;
                else if ("DANG_O".equalsIgnoreCase(filterTrangThai) && ("DANG_O".equalsIgnoreCase(tt) || "Đang ở".equalsIgnoreCase(tt))) match = true;
                else if ("CAN_DON".equalsIgnoreCase(filterTrangThai) && ("CAN_DON".equalsIgnoreCase(tt) || "Cần dọn".equalsIgnoreCase(tt))) match = true;
                else if ("BAO_TRI".equalsIgnoreCase(filterTrangThai) && ("BAO_TRI".equalsIgnoreCase(tt) || "Bảo trì".equalsIgnoreCase(tt))) match = true;
                else if (filterTrangThai.equalsIgnoreCase(tt)) match = true;
                if (!match) continue;
            }

            // Lọc view
            if (filterView != null && !filterView.isEmpty() && !filterView.equals("ALL")) {
                if (p.getGhiChu() == null || !p.getGhiChu().toLowerCase().contains(filterView.toLowerCase())) {
                    continue;
                }
            }

            // Tìm kiếm mã phòng
            if (searchKeyword != null && !searchKeyword.trim().isEmpty()) {
                if (!p.getMaPhong().toLowerCase().contains(searchKeyword.trim().toLowerCase())) {
                    continue;
                }
            }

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
        req.setAttribute("checkInDate", checkInDate);
        req.setAttribute("checkOutDate", checkOutDate);
        req.setAttribute("filterError", filterError);

        req.setAttribute("pagedRooms", pagedRooms);
        req.setAttribute("matrixFloors", matrixFloors);
        req.setAttribute("currentPage", page);
        req.setAttribute("pageSize", pageSize);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("totalFiltered", totalFiltered);

        req.getRequestDispatcher("/trang-chu/home.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("currentUser") == null) {
            resp.sendRedirect(req.getContextPath() + "/index.jsp?msg=require_login");
            return;
        }

        String uri = req.getRequestURI();
        if (uri.contains("dat-phong")) {
            if ("giuCho".equals(req.getParameter("action"))) taoGiuChoNhanh(req, resp);
            else datPhongNhanh(req, resp);
        } else if (uri.contains("doi-trang-thai")) {
            doiTrangThaiPhong(req, resp);
        }
    }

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
        } catch (RuntimeException e) {
            resp.setStatus(HttpServletResponse.SC_CONFLICT);
            String message = e.getMessage() == null ? "Không thể giữ phòng." : e.getMessage();
            resp.getWriter().write("{\"ok\":false,\"message\":\"" + message.replace("\\", "\\\\").replace("\"", "\\\"").replace("\r", " ").replace("\n", " ") + "\"}");
        }
    }

    private void datPhongNhanh(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String building = req.getParameter("building");
        try {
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
                khach = new KhachHang();
                khach.setHoTen(hoTen.trim());
                khach.setSoDienThoai(soDienThoai.trim());
                khachHangRepository.add(khach);
                khach = khachHangRepository.findBySoDienThoai(soDienThoai.trim());
            }
            if (khach == null) throw new NghiepVuException("Không lưu được hồ sơ khách hàng. Vui lòng thử lại.");

            int adults = parseInt(req.getParameter("nguoiLon"), 1);
            int children = parseInt(req.getParameter("treEm"), 0);
            List<KhachLuuTruYeuCau> guests = new ArrayList<>();
            for (int i = 0; i < adults + children; i++) {
                String prefix = "khachLuuTru_" + idPhong + "_" + i + "_";
                String guestName = req.getParameter(prefix + "hoTen");
                String birthText = req.getParameter(prefix + "ngaySinh");
                String nationality = req.getParameter(prefix + "quocTich");
                String documentType = req.getParameter(prefix + "loaiGiayTo");
                String documentNumber = req.getParameter(prefix + "soGiayTo");
                if (guestName == null || guestName.isBlank() || birthText == null || birthText.isBlank()
                        || nationality == null || nationality.isBlank() || documentType == null || documentType.isBlank())
                    throw new NghiepVuException("Vui lòng kê khai thông tin từng người lưu trú trước khi tạo đơn.");
                LocalDate birthDate = LocalDate.parse(birthText);
                guests.add(new KhachLuuTruYeuCau(guestName.trim(), birthDate, nationality.trim(), documentType,
                        documentNumber == null ? null : documentNumber.trim()));
            }
            DatPhong booking = datPhongRepository.datPhong(new YeuCauDatPhong(
                    khach.getId(), null, nhan, tra,
                    List.of(new PhongYeuCau(idPhong, adults, children, 0, guests)),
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

    private int parseInt(String value, int fallback) {
        try { return value == null || value.isBlank() ? fallback : Integer.parseInt(value); }
        catch (NumberFormatException e) { throw e; }
    }

    private void redirectToMap(HttpServletResponse resp, HttpServletRequest req, String building) throws IOException {
        String target = req.getContextPath() + "/so-do-phong";
        if (building != null && !building.isBlank()) target += "?building=" + java.net.URLEncoder.encode(building, java.nio.charset.StandardCharsets.UTF_8);
        resp.sendRedirect(target);
    }

    private void doiTrangThaiPhong(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String idPhongStr = req.getParameter("idPhong");
        String trangThaiMoi = req.getParameter("trangThaiMoi");
        String building = req.getParameter("building");

        Set<String> allowedStatuses = Set.of("SAN_SANG", "GIU_CHO", "DANG_O", "CAN_DON", "BAO_TRI");
        if (idPhongStr != null && !idPhongStr.isEmpty() && allowedStatuses.contains(trangThaiMoi)) {
            Long idPhong = Long.valueOf(idPhongStr);
            Phong phong = phongRepository.getOne(idPhong);
            if (phong != null) {
                phong.setTrangThai(trangThaiMoi.trim());
                phongRepository.update(phong);
            }
        }

        String redirectUrl = req.getContextPath() + "/so-do-phong?success=status_updated";
        if (building != null && !building.isEmpty()) {
            redirectUrl += "&building=" + building;
        }
        resp.sendRedirect(redirectUrl);
    }
}
