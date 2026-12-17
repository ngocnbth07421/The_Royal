package controller;

import entity.TienNghi;
import entity.Phong;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import repository.TienNghiRepository;
import util.FlashMessage;
import util.RequestUtil;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servlet quản lý danh mục tiện nghi, tồn kho tiện nghi và phân bổ tiện nghi cho từng phòng.
 * <p>URL: /tien-nghi
 * <ul>
 *   <li>GET ?action=danhSach (mặc định) [&amp;tuKhoa=] - danh sách tiện nghi</li>
 *   <li>GET ?action=form [&amp;id=] - form thêm mới hoặc cập nhật tiện nghi</li>
 *   <li>GET ?action=chiTiet&amp;id= - tồn kho và danh sách phòng đang dùng tiện nghi</li>
 *   <li>GET ?action=phong [&amp;idPhong=] - màn hình gán tiện nghi cho một phòng</li>
 *   <li>POST action=luu / xoa / capNhatPhongChoTienNghi / capNhatTienNghiChoPhong</li>
 * </ul>
 */
@WebServlet("/tien-nghi")
public class TienNghiServlet extends HttpServlet {
    private static final String VIEW = "/quan-ly-tien-nghi/";
    private final TienNghiRepository service = new TienNghiRepository();

    /** Điều phối các màn hình xem danh sách, form nhập, chi tiết tiện nghi và gán phòng. */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        FlashMessage.nap(req);
        String action = req.getParameter("action") == null ? "danhSach" : req.getParameter("action");
        try {
            switch (action) {
                case "form"  -> hienForm(req, resp);
                case "phong" -> hienGanPhong(req, resp);
                case "chiTiet" -> hienChiTiet(req, resp);
                default      -> hienDanhSach(req, resp);
            }
        } catch (NghiepVuException e) {
            FlashMessage.loi(req, e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/tien-nghi");
        }
    }

    /** Điều phối các thao tác thêm/sửa, xóa tiện nghi và cập nhật phân bổ tiện nghi - phòng. */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action") == null ? "" : req.getParameter("action");
        try {
            switch (action) {
                case "luu" -> luu(req, resp);
                case "xoa" -> xoa(req, resp);
                case "capNhatPhongChoTienNghi" -> capNhatPhongChoTienNghi(req, resp);
                case "capNhatTienNghiChoPhong" -> capNhatTienNghiChoPhong(req, resp);
                default -> resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "action không hợp lệ");
            }
        } catch (NghiepVuException e) {
            // Lỗi nhập liệu: quay lại đúng form, giữ nguyên giá trị người dùng vừa nhập
            if ("luu".equals(action)) {
                TienNghi t = new TienNghi(req.getParameter("tenTienNghi"), null);
                t.setId(RequestUtil.soLong(req, "id"));
                req.setAttribute("tienNghi", t);
                req.setAttribute("soLuongNhap", req.getParameter("soLuong"));
                req.setAttribute("soLuongDaGan", t.getId() == null ? 0 : service.soLuongDaGan(t.getId()));
                req.setAttribute("loi", e.getMessage());
                req.getRequestDispatcher(VIEW + "view-update.jsp").forward(req, resp);
            } else {
                FlashMessage.loi(req, e.getMessage());
                resp.sendRedirect(req.getContextPath() + "/tien-nghi");
            }
        }
    }

    // ----------------------------------------------------------------- GET
    /** Hiển thị danh sách tiện nghi có lọc theo từ khóa. */
    private void hienDanhSach(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String tuKhoa = RequestUtil.chuoi(req, "tuKhoa");
        req.setAttribute("dsTienNghi", service.danhSach(tuKhoa));
        req.setAttribute("tuKhoa", tuKhoa);
        req.getRequestDispatcher(VIEW + "view.jsp").forward(req, resp);
    }

    /** Hiển thị chi tiết tồn kho tiện nghi và thống kê số lượng đã gán cho từng phòng. */
    private void hienChiTiet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long id = RequestUtil.soLong(req, "id");
        if (id == null) throw new NghiepVuException("Thiếu mã tiện nghi.");
        TienNghi amenity = service.layTheoId(id);
        List<Phong> rooms = service.danhSachPhong();
        List<Phong> assignedRooms = rooms.stream()
                .filter(room -> room.getTienNghis().stream().anyMatch(item -> id.equals(item.getId())))
                .toList();
        var quantitiesByRoom = service.soLuongTheoPhong(id);
        long assignedUnits = quantitiesByRoom.values().stream().mapToLong(Integer::longValue).sum();
        req.setAttribute("tienNghi", amenity);
        req.setAttribute("dsPhong", rooms);
        req.setAttribute("idPhongDaGan", assignedRooms.stream().map(Phong::getId).collect(Collectors.toSet()));
        req.setAttribute("soLuongTheoPhong", quantitiesByRoom);
        req.setAttribute("tongTrongKho", amenity.getSoLuong());
        req.setAttribute("tongDaGan", assignedUnits);
        req.setAttribute("tongConLai", Math.max(0, amenity.getSoLuong() - assignedUnits));
        req.setAttribute("soPhongDangDung", assignedRooms.size());
        req.setAttribute("soPhongChuaCoTienNghi", Math.max(0, rooms.size() - assignedRooms.size()));
        req.getRequestDispatcher(VIEW + "chi-tiet.jsp").forward(req, resp);
    }

    /** Hiển thị form thêm mới (khi không có id) hoặc chỉnh sửa tiện nghi kèm số lượng đã gán. */
    private void hienForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long id = RequestUtil.soLong(req, "id");
        req.setAttribute("tienNghi", id == null ? null : service.layTheoId(id));
        req.setAttribute("soLuongDaGan", id == null ? 0 : service.soLuongDaGan(id));
        req.getRequestDispatcher(VIEW + (id == null ? "add.jsp" : "view-update.jsp")).forward(req, resp);
    }

    /** Hiển thị màn hình gán tiện nghi và số lượng tương ứng cho một phòng cụ thể. */
    private void hienGanPhong(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long roomId = RequestUtil.soLong(req, "idPhong");
        List<Phong> rooms = service.danhSachPhong();
        var assignedQuantity = roomId == null ? java.util.Map.<Long, Integer>of() : service.soLuongTienNghiCuaPhong(roomId);
        req.setAttribute("dsPhong", rooms);
        req.setAttribute("dsTienNghi", service.danhSachTatCa());
        req.setAttribute("soPhongDaGan", service.thongKeSoPhongDaGan());
        req.setAttribute("idTienNghiDaGan", roomId == null ? java.util.Set.of() : service.idTienNghiCuaPhong(roomId));
        req.setAttribute("soLuongTienNghiPhong", assignedQuantity);
        req.setAttribute("idPhongChon", roomId);
        req.getRequestDispatcher(VIEW + "gan-phong.jsp").forward(req, resp);
    }

    // ----------------------------------------------------------------- POST
    /** Lưu mới hoặc cập nhật tên và tổng số lượng kho của tiện nghi. */
    private void luu(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = RequestUtil.soLong(req, "id");
        String ten = req.getParameter("tenTienNghi");
        String sl = RequestUtil.chuoi(req, "soLuong");
        Integer soLuong;
        try { soLuong = sl == null ? null : Integer.valueOf(sl); }
        catch (NumberFormatException e) { throw new NghiepVuException("Số lượng phải là số nguyên >= 0."); }

        if (id == null) {
            service.them(ten, soLuong);
            FlashMessage.thanhCong(req, "Đã thêm tiện nghi mới.");
        } else {
            service.capNhat(id, ten, soLuong);
            FlashMessage.thanhCong(req, "Đã cập nhật tiện nghi.");
        }
        resp.sendRedirect(req.getContextPath() + "/tien-nghi");
    }

    /** Xóa tiện nghi khỏi danh mục; báo lỗi thân thiện nếu còn dữ liệu phòng liên quan. */
    private void xoa(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            service.xoa(RequestUtil.soLong(req, "id"));
            FlashMessage.thanhCong(req, "Đã xóa tiện nghi.");
        } catch (NghiepVuException e) {
            FlashMessage.loi(req, e.getMessage());
        } catch (RuntimeException e) {
            getServletContext().log("Không thể xóa tiện nghi.", e);
            FlashMessage.loi(req, "Chưa thể xóa tiện nghi do dữ liệu liên quan. Hãy tải lại trang hoặc kiểm tra phòng đang sử dụng tiện nghi này.");
        }
        resp.sendRedirect(req.getContextPath() + "/tien-nghi");
    }

    /** Cập nhật danh sách phòng và số lượng được cấp cho một tiện nghi từ trang chi tiết. */
    private void capNhatPhongChoTienNghi(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long amenityId = RequestUtil.soLong(req, "idTienNghi");
        try {
            service.capNhatPhongChoTienNghi(amenityId, RequestUtil.danhSachSoLuong(req, "idPhong", "soLuongPhong_"));
            FlashMessage.thanhCong(req, "Đã lưu danh sách phòng được trang bị tiện nghi.");
        } catch (NghiepVuException e) {
            FlashMessage.loi(req, e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + (amenityId == null
                ? "/tien-nghi" : "/tien-nghi?action=chiTiet&id=" + amenityId));
    }

    /** Cập nhật danh sách tiện nghi và số lượng được trang bị cho một phòng. */
    private void capNhatTienNghiChoPhong(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long roomId = RequestUtil.soLong(req, "idPhong");
        try {
            service.capNhatTienNghiChoPhong(roomId, RequestUtil.danhSachSoLuong(req, "idTienNghi", "soLuongTienNghi_"));
            FlashMessage.thanhCong(req, "Đã lưu tiện nghi cho phòng.");
        } catch (NghiepVuException e) {
            FlashMessage.loi(req, e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + (roomId == null ? "/tien-nghi?action=phong" : "/tien-nghi?action=phong&idPhong=" + roomId));
    }
}
