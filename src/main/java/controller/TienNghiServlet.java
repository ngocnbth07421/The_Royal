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
 * URL: /tien-nghi
 *   GET  ?action=danhSach (mặc định) [&tuKhoa=]  -> views/tien-nghi/danh-sach.jsp
 *   GET  ?action=form [&id=]                      -> views/tien-nghi/form.jsp        (không id = thêm mới)
 *   GET  ?action=chiTiet&id=                       -> amenity inventory and room assignment
 *   POST action=luu   (id, tenTienNghi, soLuong)  -> thêm/sửa rồi redirect về danh sách
 *   POST action=xoa   (id)
 *   POST action=capNhatPhongChoTienNghi (idTienNghi, idPhong[])
 */
@WebServlet("/tien-nghi")
public class TienNghiServlet extends HttpServlet {
    private static final String VIEW = "/quan-ly-tien-nghi/";
    private final TienNghiRepository service = new TienNghiRepository();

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
    private void hienDanhSach(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String tuKhoa = RequestUtil.chuoi(req, "tuKhoa");
        req.setAttribute("dsTienNghi", service.danhSach(tuKhoa));
        req.setAttribute("tuKhoa", tuKhoa);
        req.getRequestDispatcher(VIEW + "view.jsp").forward(req, resp);
    }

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

    private void hienForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long id = RequestUtil.soLong(req, "id");
        req.setAttribute("tienNghi", id == null ? null : service.layTheoId(id));
        req.setAttribute("soLuongDaGan", id == null ? 0 : service.soLuongDaGan(id));
        req.getRequestDispatcher(VIEW + (id == null ? "add.jsp" : "view-update.jsp")).forward(req, resp);
    }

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
