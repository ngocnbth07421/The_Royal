package controller;

import entity.Phong;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import repository.DanhGiaRepository;
import repository.PhongRepository;
import repository.TienNghiPhongRepository;
import repository.ToaNhaRepository;
import repository.TangRepository;
import repository.LoaiPhongRepository;
import repository.DatPhongRepository;
import util.RequestUtil;

import java.io.IOException;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Servlet công khai cho khách hàng tìm kiếm, lọc danh sách phòng nghỉ (/phong-nghi)
 * và xem chi tiết một phòng kèm tiện nghi, đánh giá (/phong-nghi/chi-tiet).
 */
@WebServlet(urlPatterns = {"/phong-nghi", "/phong-nghi/chi-tiet"})
public class PublicRoomServlet extends HttpServlet {
    private final PhongRepository rooms = new PhongRepository();
    private static final int PAGE_SIZE = 25;

    /**
     * Xử lý xem chi tiết phòng hoặc tìm kiếm/lọc danh sách phòng công khai.
     * Khi khách chọn ngày nhận/trả phòng, lọc thêm theo tình trạng phòng trống thực tế.
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        if ("/phong-nghi/chi-tiet".equals(req.getServletPath())) {
            Long id;
            try {
                id = Long.valueOf(req.getParameter("id"));
            } catch (NumberFormatException ex) {
                resp.sendRedirect(req.getContextPath() + "/phong-nghi");
                return;
            }
            Phong room = rooms.getDetailed(id);
            if (room == null) {
                resp.sendRedirect(req.getContextPath() + "/phong-nghi");
                return;
            }
            req.setAttribute("room", room);
            req.setAttribute("roomImageUrl", roomImageUrl(req.getContextPath(), room.getHinhAnhPhong()));
            req.setAttribute("amenities", new TienNghiPhongRepository().getTienNghiListByPhong(id));
            req.setAttribute("reviews", new DanhGiaRepository().getVisibleByRoom(id, true));
            req.getRequestDispatcher("/khach-hang/phong-chi-tiet.jsp").forward(req, resp);
            return;
        }
        String keyword = req.getParameter("q");
        keyword = keyword == null ? "" : keyword.trim();
        if (keyword.length() > 100) keyword = keyword.substring(0, 100);
        Long building = positiveId(req.getParameter("idToaNha"));
        Long floor = positiveId(req.getParameter("idTang"));
        Long grade = positiveId(req.getParameter("idHangPhong"));
        Long bed = positiveId(req.getParameter("idLoaiGiuong"));
        Long roomType = positiveId(req.getParameter("idLoaiPhong"));
        var roomTypes = new LoaiPhongRepository().getAll();
        var beds = new DatPhongRepository().layLoaiGiuong();
        int page = 1;
        try { page = Math.max(1, Integer.parseInt(req.getParameter("page"))); }
        catch (NumberFormatException ignored) { }
        String sort = req.getParameter("sort");
        if (!"price-asc".equals(sort) && !"price-desc".equals(sort)) sort = "";
        String checkIn = req.getParameter("nhanPhong");
        String checkOut = req.getParameter("traPhong");
        String guestValue = req.getParameter("soNguoi");
        boolean datesSelected = (checkIn != null && !checkIn.isBlank()) || (checkOut != null && !checkOut.isBlank());
        PhongRepository.PublicRoomPage result;
        try {
            // Kiểm tra số lượng khách hợp lệ và đối chiếu với sức chứa tối đa của loại phòng / loại giường đã chọn
            Integer guests = guestValue == null || guestValue.isBlank() ? null : RequestUtil.soInt(req, "soNguoi", 1);
            if (guests != null && (guests < 1 || guests > 4))
                throw new NghiepVuException("Số khách phải từ 1 đến 4.");
            Integer capacity = null;
            if (roomType != null) {
                var selectedType = roomTypes.stream().filter(t -> roomType.equals(t.getId())).findFirst()
                        .orElseThrow(() -> new NghiepVuException("Loại phòng không hợp lệ."));
                capacity = selectedType.getLoaiGiuong().getSucChuaNguoiLon();
            }
            if (bed != null) {
                var selectedBed = beds.stream().filter(b -> bed.equals(b.getId())).findFirst()
                        .orElseThrow(() -> new NghiepVuException("Loại giường không hợp lệ."));
                capacity = capacity == null ? selectedBed.getSucChuaNguoiLon() : Math.min(capacity, selectedBed.getSucChuaNguoiLon());
            }
            if (guests != null && capacity != null && guests > capacity)
                throw new NghiepVuException("Loại phòng hoặc giường đã chọn chỉ nhận tối đa " + capacity + " khách.");
            if (datesSelected) {
                // Có chọn ngày: tra cứu phòng trống trong khoảng lưu trú rồi lọc và phân trang trên bộ nhớ
                var arrival = RequestUtil.ngay(req, "nhanPhong");
                var departure = RequestUtil.ngay(req, "traPhong");
                var session = req.getSession(false);
                List<Phong> available = new DatPhongRepository().traCuuPhongTrong(arrival, departure, grade, bed,
                        1, session == null ? null : session.getId());
                Stream<Phong> filtered = available.stream()
                        .filter(p -> roomType == null || roomType.equals(p.getLoaiPhong().getId()))
                        .filter(p -> guests == null || p.getLoaiPhong().getLoaiGiuong().getSucChuaNguoiLon() >= guests)
                        .filter(p -> building == null || building.equals(p.getTang().getIdToaNha()))
                        .filter(p -> floor == null || floor.equals(p.getTang().getIdTang()));
                if (!keyword.isBlank()) {
                    String term = keyword.toLowerCase(Locale.ROOT);
                    filtered = filtered.filter(p -> contains(p.getMaPhong(), term)
                            || contains(p.getLoaiPhong().getTen(), term)
                            || contains(p.getLoaiPhong().getHangPhong().getMaHangPhong(), term)
                            || contains(p.getTang().getToaNha().getTen(), term));
                }
                Comparator<Phong> order = Comparator.comparing((Phong p) -> p.getTang().getIdToaNha())
                        .thenComparing(p -> p.getTang().getSoTang()).thenComparing(Phong::getMaPhong);
                if (!sort.isEmpty()) {
                    order = Comparator.comparing(p -> p.getLoaiPhong().getGiaMoiDem());
                    if ("price-desc".equals(sort)) order = order.reversed();
                }
                List<Phong> matches = filtered.sorted(order.thenComparing(Phong::getId)).toList();
                int pages = Math.max(1, (matches.size() + PAGE_SIZE - 1) / PAGE_SIZE);
                int current = Math.min(page, pages);
                int start = (current - 1) * PAGE_SIZE;
                result = new PhongRepository.PublicRoomPage(matches.subList(start, Math.min(start + PAGE_SIZE, matches.size())),
                        matches.size(), current, pages);
            } else {
                // Không chọn ngày: truy vấn danh sách phòng công khai có phân trang trực tiếp từ repository
                result = rooms.searchPublicRooms(keyword, building, floor, grade, bed, roomType, guests, sort, page, PAGE_SIZE);
            }
        } catch (NghiepVuException ex) {
            req.setAttribute("loi", ex.getMessage());
            result = new PhongRepository.PublicRoomPage(List.of(), 0, 1, 1);
        }
        req.setAttribute("datesSelected", datesSelected && req.getAttribute("loi") == null);
        req.setAttribute("nhanPhong", checkIn);
        req.setAttribute("traPhong", checkOut);
        req.setAttribute("soNguoi", guestValue);
        req.setAttribute("bedId", bed);
        req.setAttribute("roomTypeId", roomType);
        req.setAttribute("roomTypes", roomTypes);
        req.setAttribute("beds", beds);
        req.setAttribute("rooms", result.rooms());
        Map<Long, String> roomImageUrls = new HashMap<>();
        for (Phong r : result.rooms()) {
            String url = roomImageUrl(req.getContextPath(), r.getHinhAnhPhong());
            if (url != null) roomImageUrls.put(r.getId(), url);
        }
        req.setAttribute("roomImageUrls", roomImageUrls);
        req.setAttribute("roomCount", result.total());
        req.setAttribute("currentPage", result.page());
        req.setAttribute("totalPages", result.totalPages());
        req.setAttribute("pageStart", Math.max(1, Math.min(result.page() - 2, result.totalPages() - 4)));
        req.setAttribute("pageEnd", Math.min(result.totalPages(), Math.max(result.page() + 2, 5)));
        req.setAttribute("keyword", keyword);
        req.setAttribute("buildingId", building);
        req.setAttribute("floorId", floor);
        req.setAttribute("gradeId", grade);
        req.setAttribute("sort", sort);
        req.setAttribute("buildings", new ToaNhaRepository().getAll());
        req.setAttribute("floors", new TangRepository().getAll());
        req.setAttribute("grades", new LoaiPhongRepository().getHangPhong());
        req.getRequestDispatcher("/khach-hang/danh-sach-phong.jsp").forward(req, resp);
    }

    /** Chuyển chuỗi sang ID dương hợp lệ; trả về null nếu không hợp lệ hoặc <= 0. */
    private static Long positiveId(String value) {
        try {
            long id = Long.parseLong(value);
            return id > 0 ? id : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /** Kiểm tra chuỗi có chứa từ khóa tìm kiếm (không phân biệt hoa thường) hay không. */
    private static boolean contains(String value, String term) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(term);
    }

    /**
     * Chuẩn hóa đường dẫn ảnh phòng để hiển thị an toàn trên trình duyệt:
     * bỏ qua ảnh mặc định và chặn các đường dẫn chứa ký tự traversal/scheme không hợp lệ.
     */
    private static String roomImageUrl(String contextPath, String value) {
        if (value == null || value.isBlank()) return null;
        String path = value.trim();
        if (path.replaceFirst("^/+", "").equalsIgnoreCase("assets/rooms/default.jpg")) return null;
        if (path.matches("(?i)^https?://[^\\s]+$")) return path;
        if (path.startsWith("//") || path.contains(":") || path.contains("..") || path.contains("\\")) return null;
        return contextPath + "/" + path.replaceFirst("^/+", "");
    }
}
