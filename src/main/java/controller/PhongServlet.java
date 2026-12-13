package controller;

import entity.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import repository.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import entity.VaiTro;

@WebServlet(name = "controller.PhongServlet", value = {
        "/quan-ly-phong/view",
        "/quan-ly-phong/detail",
        "/quan-ly-phong/delete",
        "/quan-ly-phong/view-update",
        "/quan-ly-phong/update",
        "/quan-ly-phong/add",
        "/quan-ly-phong/check-ma-phong",
        "/quan-ly-phong/tien-nghi"
})
public class PhongServlet extends HttpServlet {
    private final PhongRepository phongRepository = new PhongRepository();
    private final TangRepository tangRepository = new TangRepository();
    private final ToaNhaRepository toaNhaRepository = new ToaNhaRepository();
    private final LoaiPhongRepository loaiPhongRepository = new LoaiPhongRepository();
    private final TienNghiPhongRepository tienNghiPhongRepository = new TienNghiPhongRepository();
    private final TienNghiRepository tienNghiRepository = new TienNghiRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String uri = req.getRequestURI();
        if (uri.endsWith("/check-ma-phong")) {
            checkMaPhong(req, resp);
        } else if (uri.endsWith("/add")) {
            addForm(req, resp);
        } else if (uri.contains("view-update")) {
            viewUpdate(req, resp);
        } else if (uri.contains("detail")) {
            detail(req, resp);
        } else if (uri.contains("delete")) {
            delete(req, resp);
        } else {
            view(req, resp);
        }
    }

    private void prepareMasterData(HttpServletRequest req) {
        List<ToaNha> listToaNha = toaNhaRepository.getAll();
        List<Tang> listTang = tangRepository.getAll();
        List<LoaiPhong> listLoaiPhong = loaiPhongRepository.getAll();

        Map<Long, ToaNha> mapToaNha = new HashMap<>();
        for (ToaNha tn : listToaNha) {
            mapToaNha.put(tn.getIdToaNha(), tn);
        }

        Map<Long, Tang> mapTang = new HashMap<>();
        for (Tang t : listTang) {
            mapTang.put(t.getIdTang(), t);
        }

        Map<Long, LoaiPhong> mapLoaiPhong = new HashMap<>();
        for (LoaiPhong lp : listLoaiPhong) {
            mapLoaiPhong.put(lp.getIdLoaiPhong(), lp);
        }

        req.setAttribute("listToaNha", listToaNha);
        req.setAttribute("listTang", listTang);
        req.setAttribute("listLoaiPhong", listLoaiPhong);
        req.setAttribute("mapToaNha", mapToaNha);
        req.setAttribute("mapTang", mapTang);
        req.setAttribute("mapLoaiPhong", mapLoaiPhong);
    }

    private void view(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        prepareMasterData(req);

        // Return the full room set; the shared table pager controls 10/50/100 rows consistently.
        phongRepository.dongBoTrangThaiPhong();
        List<Phong> listPhong = phongRepository.getAllForList();
        req.setAttribute("listPhong", listPhong);

        req.getRequestDispatcher("/quan-ly-phong/view.jsp").forward(req, resp);
    }

    private void addForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        prepareMasterData(req);
        req.getRequestDispatcher("/quan-ly-phong/add.jsp").forward(req, resp);
    }

    private void checkMaPhong(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String maPhong = req.getParameter("maPhong");
        boolean exists = maPhong != null && !maPhong.isBlank()
                && phongRepository.findByMaPhong(maPhong.trim().toUpperCase(java.util.Locale.ROOT)) != null;
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json");
        resp.getWriter().write("{\"exists\":" + exists + "}");
    }

    private void detail(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        phongRepository.dongBoTrangThaiPhong();
        String idParam = req.getParameter("id");
        if (idParam == null || idParam.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/quan-ly-phong/view");
            return;
        }

        Long id = Long.valueOf(idParam);
        Phong phong = phongRepository.getDetailed(id);
        if (phong == null) {
            resp.sendRedirect(req.getContextPath() + "/quan-ly-phong/view");
            return;
        }

        Tang tang = tangRepository.getOne(phong.getIdTang());
        ToaNha toaNha = (tang != null) ? toaNhaRepository.getOne(tang.getIdToaNha()) : null;
        LoaiPhong loaiPhong = phong.getIdLoaiPhong() == null ? null : loaiPhongRepository.getOne(phong.getIdLoaiPhong());
        List<TienNghi> listTienNghi = tienNghiPhongRepository.getTienNghiListByPhong(id);

        req.setAttribute("phong", phong);
        req.setAttribute("tang", tang);
        req.setAttribute("toaNha", toaNha);
        req.setAttribute("loaiPhong", loaiPhong);
        req.setAttribute("listTienNghi", listTienNghi);
        req.setAttribute("soLuongTienNghiPhong", tienNghiRepository.soLuongTienNghiCuaPhong(id));
        req.setAttribute("lichDatPhong", phongRepository.getBookingPeriods(id));
        DanhGiaRepository danhGiaRepository = new DanhGiaRepository();
        KhachHang currentCustomer = (KhachHang) req.getSession().getAttribute("currentKhachHang");
        req.setAttribute("coTheDanhGia", currentCustomer != null && danhGiaRepository.coLichSuTraPhong(currentCustomer.getId(), id));
        VaiTro currentRole = (VaiTro) req.getSession().getAttribute("currentRole");
        Object employeeSession = req.getSession().getAttribute("currentUser");
        if (currentRole == null && employeeSession instanceof NhanVien employee) {
            currentRole = employee.getVaiTro();
        }
        req.setAttribute("canQuickBook", coQuyenDatPhongNhanh(req.getSession(false)));
        String roleCode = currentRole == null ? "" : currentRole.getMaVaiTro();
        boolean nhanVienXemDanhTinh = java.util.Set.of("ADMIN", "QUAN_LY", "LE_TAN", "BUONG_PHONG", "KE_TOAN")
                .contains(roleCode.toUpperCase(java.util.Locale.ROOT));
        req.setAttribute("nhanVienXemDanhTinh", nhanVienXemDanhTinh);
        // Load identities for rendering; the public view masks only reviews explicitly marked anonymous.
        List<entity.DanhGia> listDanhGiaPhong = danhGiaRepository.getVisibleByRoom(id, true);
        req.setAttribute("listDanhGiaPhong", listDanhGiaPhong);
        double diemTrungBinhDanhGia = listDanhGiaPhong.stream()
                .map(entity.DanhGia::getDiemDanhGia)
                .filter(java.util.Objects::nonNull)
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0.0);
        req.setAttribute("diemTrungBinhDanhGia", String.format(java.util.Locale.ROOT, "%.1f", diemTrungBinhDanhGia));

        req.getRequestDispatcher("/quan-ly-phong/detail.jsp").forward(req, resp);
    }

    private boolean coQuyenDatPhongNhanh(HttpSession session) {
        Object roleValue = session == null ? null : session.getAttribute("currentRole");
        if (roleValue instanceof VaiTro role && laVaiTroDatPhongNhanh(role)) return true;
        Object accountValue = session == null ? null : session.getAttribute("currentNguoiDung");
        if (accountValue instanceof NguoiDung account && laVaiTroDatPhongNhanh(account.getVaiTro())) return true;
        Object employeeValue = session == null ? null : session.getAttribute("currentUser");
        return employeeValue instanceof NhanVien employee && laVaiTroDatPhongNhanh(employee.getVaiTro());
    }

    private boolean laVaiTroDatPhongNhanh(VaiTro role) {
        if (role == null) return false;
        Set<String> allowed = Set.of("ADMIN", "QUAN_LY", "LE_TAN");
        String code = role.getMaVaiTro();
        String name = role.getTenVaiTro();
        return (code != null && allowed.contains(code.trim().toUpperCase(java.util.Locale.ROOT)))
                || (name != null && allowed.contains(name.trim().toUpperCase(java.util.Locale.ROOT)));
    }

    private void viewUpdate(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        phongRepository.dongBoTrangThaiPhong();
        String idParam = req.getParameter("id");
        if (idParam == null || idParam.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/quan-ly-phong/view");
            return;
        }

        Long id = Long.valueOf(idParam);
        Phong phong = phongRepository.getOne(id);
        if (phong == null) {
            resp.sendRedirect(req.getContextPath() + "/quan-ly-phong/view");
            return;
        }

        prepareMasterData(req);
        if (phong.getLoaiPhong() == null) phong.setTrangThai(Phong.BAO_TRI);
        req.setAttribute("phong", phong);
        req.setAttribute("allTienNghi", tienNghiRepository.danhSachTatCa());
        req.setAttribute("idTienNghiDaGan", tienNghiRepository.idTienNghiCuaPhong(id));
        req.setAttribute("soPhongDaGan", tienNghiRepository.thongKeSoPhongDaGan());
        req.setAttribute("soLuongTienNghiPhong", tienNghiRepository.soLuongTienNghiCuaPhong(id));

        req.getRequestDispatcher("/quan-ly-phong/view-update.jsp").forward(req, resp);
    }

    private void delete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idParam = req.getParameter("id");
        if (idParam != null && !idParam.isEmpty()) {
            boolean daThuHoiTienNghi = false;
            try {
                Long id = Long.valueOf(idParam);
                // Gỡ tiện nghi khỏi phòng để chúng tiếp tục nằm trong kho danh mục.
                // Cố ý thực hiện độc lập: nếu đơn đặt phòng còn tham chiếu phòng,
                // tiện nghi vẫn được thu hồi và dữ liệu đặt phòng không bị xóa.
                tienNghiPhongRepository.deleteByPhong(id);
                daThuHoiTienNghi = true;
                phongRepository.delete(id);
                resp.sendRedirect(req.getContextPath() + "/quan-ly-phong/view?success=delete");
                return;
            } catch (RuntimeException e) {
                log("Không thể xóa phòng đang có dữ liệu liên quan", e);
                String error = daThuHoiTienNghi ? "delete_related" : "delete_failed";
                resp.sendRedirect(req.getContextPath() + "/quan-ly-phong/view?error=" + error);
                return;
            }
        }
        resp.sendRedirect(req.getContextPath() + "/quan-ly-phong/view");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String uri = req.getRequestURI();
        if (uri.endsWith("/tien-nghi")) {
            capNhatTienNghi(req, resp);
        } else if (uri.contains("add")) {
            add(req, resp);
        } else if (uri.contains("update")) {
            update(req, resp);
        }
    }

    private void capNhatTienNghi(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long idPhong = null;
        try {
            idPhong = Long.valueOf(req.getParameter("idPhong"));
            tienNghiRepository.capNhatTienNghiChoPhong(idPhong, util.RequestUtil.danhSachLong(req, "idTienNghi"));
            resp.sendRedirect(req.getContextPath() + "/quan-ly-phong/detail?id=" + idPhong + "&amenitySaved=1");
        } catch (RuntimeException e) {
            log("Không thể cập nhật tiện nghi cho phòng " + idPhong, e);
            String message = e instanceof NghiepVuException ? e.getMessage() : "Không thể lưu tiện nghi. Hãy tải lại trang và thử lại.";
            String query = java.net.URLEncoder.encode(message, java.nio.charset.StandardCharsets.UTF_8);
            resp.sendRedirect(req.getContextPath() + (idPhong == null ? "/quan-ly-phong/view?amenityError=" : "/quan-ly-phong/detail?id=" + idPhong + "&amenityError=") + query);
        }
    }

    private void add(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String maPhong = req.getParameter("maPhong");
        String idTangStr = req.getParameter("idTang");
        String idLoaiPhongStr = req.getParameter("idLoaiPhong");
        String hinhAnhPhong = req.getParameter("hinhAnhPhong");
        String trangThai = req.getParameter("trangThai");
        String ghiChu = req.getParameter("ghiChu");

        if (maPhong == null || maPhong.trim().isEmpty() || maPhong.trim().length() > 10
                || idTangStr == null || idLoaiPhongStr == null) {
            showAddForm(req, resp, "Vui lòng nhập mã phòng tối đa 10 ký tự và chọn đúng tòa/tầng, loại phòng.");
            return;
        }

        try {
            maPhong = maPhong.trim().toUpperCase(java.util.Locale.ROOT);
            if (phongRepository.findByMaPhong(maPhong) != null) {
                showAddForm(req, resp, "Mã phòng " + maPhong + " đã tồn tại. Vui lòng chọn mã khác.");
                return;
            }

            Phong phong = new Phong();
            phong.setMaPhong(maPhong);
            phong.setIdTang(Long.valueOf(idTangStr));
            phong.setIdLoaiPhong(Long.valueOf(idLoaiPhongStr));
            phong.setHinhAnhPhong(hinhAnhPhong != null && !hinhAnhPhong.trim().isEmpty() ? hinhAnhPhong.trim() : "assets/rooms/default.jpg");
            phong.setTrangThai(trangThai != null && !trangThai.isEmpty() ? trangThai : "SAN_SANG");
            phong.setGhiChu(ghiChu != null ? ghiChu.trim() : "");

            phongRepository.add(phong);
            resp.sendRedirect(req.getContextPath() + "/quan-ly-phong/view?success=add");
        } catch (NumberFormatException e) {
            showAddForm(req, resp, "Thông tin tòa/tầng hoặc loại phòng không hợp lệ. Vui lòng kiểm tra lại.");
        } catch (RuntimeException e) {
            log("Không thể tạo phòng mới " + maPhong, e);
            showAddForm(req, resp, "Chưa tạo được phòng. Vui lòng kiểm tra dữ liệu rồi thử lại.");
        }
    }

    private void showAddForm(HttpServletRequest req, HttpServletResponse resp, String message)
            throws ServletException, IOException {
        req.setAttribute("loi", message);
        addForm(req, resp);
    }

    private void update(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idParam = req.getParameter("id");
        String maPhong = req.getParameter("maPhong");
        String idTangStr = req.getParameter("idTang");
        String idLoaiPhongStr = req.getParameter("idLoaiPhong");
        String hinhAnhPhong = req.getParameter("hinhAnhPhong");
        String trangThai = req.getParameter("trangThai");
        String ghiChu = req.getParameter("ghiChu");

        if (idParam == null || maPhong == null || maPhong.trim().isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/quan-ly-phong/view?error=invalid_input");
            return;
        }

        Long id;
        Long idTang;
        Long idLoaiPhong;
        try {
            id = Long.valueOf(idParam);
            idTang = Long.valueOf(idTangStr);
            idLoaiPhong = idLoaiPhongStr == null || idLoaiPhongStr.isBlank() ? null : Long.valueOf(idLoaiPhongStr);
        } catch (RuntimeException e) {
            resp.sendRedirect(req.getContextPath() + "/quan-ly-phong/view?error=invalid_input");
            return;
        }
        Phong phong = phongRepository.getOne(id);
        if (phong == null) {
            resp.sendRedirect(req.getContextPath() + "/quan-ly-phong/view");
            return;
        }
        Phong trungMa = phongRepository.findByMaPhong(maPhong.trim().toUpperCase());
        if (trungMa != null && !trungMa.getId().equals(id)) {
            resp.sendRedirect(req.getContextPath() + "/quan-ly-phong/view-update?id=" + id + "&error=duplicate_maphong");
            return;
        }

        Map<Long, Integer> soLuongTienNghi;
        try {
            soLuongTienNghi = util.RequestUtil.danhSachSoLuong(req, "idTienNghi", "soLuongTienNghi_");
        } catch (NghiepVuException e) {
            resp.sendRedirect(req.getContextPath() + "/quan-ly-phong/view-update?id=" + id + "&error=amenity&message="
                    + java.net.URLEncoder.encode(e.getMessage(), java.nio.charset.StandardCharsets.UTF_8));
            return;
        }

        phong.setMaPhong(maPhong.trim().toUpperCase());
        phong.setIdTang(idTang);
        phong.setIdLoaiPhong(idLoaiPhong);
        if (hinhAnhPhong != null && !hinhAnhPhong.trim().isEmpty()) {
            phong.setHinhAnhPhong(hinhAnhPhong.trim());
        }
        phong.setTrangThai(idLoaiPhong == null ? Phong.BAO_TRI : trangThai);
        phong.setGhiChu(ghiChu != null ? ghiChu.trim() : "");

        try {
            phongRepository.update(phong);
            tienNghiRepository.capNhatTienNghiChoPhong(id, soLuongTienNghi);
            resp.sendRedirect(req.getContextPath() + "/quan-ly-phong/view?success=update");
        } catch (RuntimeException e) {
            log("Không thể cập nhật phòng " + id, e);
            if (e instanceof NghiepVuException) {
                resp.sendRedirect(req.getContextPath() + "/quan-ly-phong/view-update?id=" + id + "&error=amenity&message="
                        + java.net.URLEncoder.encode(e.getMessage(), java.nio.charset.StandardCharsets.UTF_8));
                return;
            }
            resp.sendRedirect(req.getContextPath() + "/quan-ly-phong/view-update?id=" + id + "&error=update");
        }
    }
}
