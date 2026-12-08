package controller;

import entity.DatPhongChiTiet;
import entity.NhanVien;
import entity.NhiemVuDonPhong;
import entity.VaiTro;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import repository.NhiemVuDonPhongRepository;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "controller.NhiemVuDonPhongServlet", value = {
        "/quan-ly-nhiem-vu-don-phong",
        "/quan-ly-nhiem-vu-don-phong/view",
        "/quan-ly-nhiem-vu-don-phong/danh-sach",
        "/quan-ly-nhiem-vu-don-phong/detail",
        "/quan-ly-nhiem-vu-don-phong/delete",
        "/quan-ly-nhiem-vu-don-phong/view-update",
        "/quan-ly-nhiem-vu-don-phong/update",
        "/quan-ly-nhiem-vu-don-phong/add",
        "/quan-ly-nhiem-vu-don-phong/status"
})
public class NhiemVuDonPhongServlet extends HttpServlet {
    private static final String BASE = "/quan-ly-nhiem-vu-don-phong";
    private static final String VIEW = BASE + "/view.jsp";
    private static final List<String> STATUSES = List.of("CHO_XU_LY", "DANG_LAM", "HOAN_THANH");
    private final NhiemVuDonPhongRepository repository = new NhiemVuDonPhongRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if (!requireStaff(req, resp)) return;
        String path = req.getServletPath();
        if (isHousekeeping(req) && (path.endsWith("/add") || path.endsWith("/delete")
                || path.endsWith("/update") || path.endsWith("/view-update"))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        try {
            if (path.endsWith("/add")) {
                prepareForm(req);
                req.setAttribute("tieuDe", "Tạo nhiệm vụ dọn phòng");
                req.getRequestDispatcher(BASE + "/add.jsp").forward(req, resp);
            } else if (path.endsWith("/detail")) {
                showTask(req, resp, "detail.jsp");
            } else if (path.endsWith("/delete")) {
                showTask(req, resp, "delete.jsp");
            } else if (path.endsWith("/update") || path.endsWith("/view-update")) {
                showTask(req, resp, "view-update.jsp");
            } else {
                List<NhiemVuDonPhong> tasks = isHousekeeping(req)
                        ? repository.getForEmployee(currentEmployee(req).getIdNhanVien()) : repository.getAll();
                String q = trim(req.getParameter("q"));
                String status = trim(req.getParameter("trangThai"));
                if (q != null) tasks = tasks.stream().filter(t ->
                        t.getPhong().getMaPhong().toLowerCase().contains(q.toLowerCase())
                                || t.getDatPhongChiTiet().getDatPhong().getMaDatPhong().toLowerCase().contains(q.toLowerCase())
                                || (t.getNhanVien() != null && t.getNhanVien().getHoTen().toLowerCase().contains(q.toLowerCase())))
                        .toList();
                if (status != null) tasks = tasks.stream().filter(t -> status.equals(normalizeStatus(t.getTrangThai()))).toList();
                req.setAttribute("listNhiemVu", tasks);
                req.setAttribute("q", q);
                req.setAttribute("trangThai", status);
                req.setAttribute("trangThaiOptions", STATUSES);
                req.setAttribute("tieuDe", "Nhiệm vụ dọn phòng");
                req.setAttribute("menu", "nhiem-vu-don-phong");
                req.setAttribute("housekeepingMode", isHousekeeping(req));
                req.setAttribute("canManageTasks", canManageTasks(req));
                req.setAttribute("canUpdateTaskStatus", isHousekeeping(req) || canManageTasks(req));
                req.getRequestDispatcher(VIEW).forward(req, resp);
            }
        } catch (RuntimeException e) {
            req.setAttribute("loi", "Không tải được dữ liệu nhiệm vụ. Vui lòng kiểm tra kết nối cơ sở dữ liệu.");
            req.setAttribute("listNhiemVu", List.of());
            req.setAttribute("trangThaiOptions", STATUSES);
            req.setAttribute("tieuDe", "Nhiệm vụ dọn phòng");
            req.setAttribute("menu", "nhiem-vu-don-phong");
            req.getRequestDispatcher(VIEW).forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        if (!requireStaff(req, resp)) return;
        String path = req.getServletPath();
        try {
            if (path.endsWith("/status")) {
                NhanVien employee = currentEmployee(req);
                Long employeeId = employee == null ? null : employee.getIdNhanVien();
                repository.updateStatus(parseId(req.getParameter("id")), employeeId, req.getParameter("trangThai"), canManageTasks(req));
                resp.sendRedirect(req.getContextPath() + BASE + "/view?success=updated");
            } else if (isHousekeeping(req)) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            } else if (path.endsWith("/add")) {
                NhiemVuDonPhong task = readTask(req, null);
                repository.add(task);
                resp.sendRedirect(req.getContextPath() + BASE + "/view?success=add");
            } else if (path.endsWith("/update")) {
                Long id = parseId(req.getParameter("id"));
                if (id == null || repository.getOne(id) == null) {
                    resp.sendRedirect(req.getContextPath() + BASE + "/view?error=not_found");
                    return;
                }
                repository.update(readTask(req, id));
                resp.sendRedirect(req.getContextPath() + BASE + "/detail?id=" + id + "&updated=1");
            } else if (path.endsWith("/delete")) {
                Long id = parseId(req.getParameter("id"));
                if (id != null) repository.delete(id);
                resp.sendRedirect(req.getContextPath() + BASE + "/view?success=delete");
            } else {
                resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            }
        } catch (IllegalArgumentException e) {
            if (path.endsWith("/status")) {
                resp.sendRedirect(req.getContextPath() + BASE + "/view?error=status");
                return;
            }
            req.setAttribute("loi", e.getMessage());
            prepareForm(req);
            req.setAttribute("tieuDe", path.endsWith("/update") ? "Cập nhật nhiệm vụ" : "Tạo nhiệm vụ dọn phòng");
            req.setAttribute("menu", "nhiem-vu-don-phong");
            req.setAttribute("task", path.endsWith("/update") ? repository.getOne(parseId(req.getParameter("id"))) : null);
            req.getRequestDispatcher(path.endsWith("/update") ? BASE + "/view-update.jsp" : BASE + "/add.jsp").forward(req, resp);
        } catch (RuntimeException e) {
            if (path.endsWith("/status")) {
                resp.sendRedirect(req.getContextPath() + BASE + "/view?error=status");
                return;
            }
            resp.sendRedirect(req.getContextPath() + BASE + "/view?error=save");
        }
    }

    private boolean requireStaff(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        Object user = session == null ? null : session.getAttribute("currentUser");
        Object role = session == null ? null : session.getAttribute("currentRole");
        String code = role instanceof VaiTro vaiTro ? vaiTro.getMaVaiTro() : "";
        boolean manager = "ADMIN".equalsIgnoreCase(code) || "QUAN_LY".equalsIgnoreCase(code);
        boolean housekeeping = "BUONG_PHONG".equalsIgnoreCase(code);
        boolean hasManagerSession = session != null && session.getAttribute("currentNguoiDung") instanceof entity.NguoiDung;
        if (!(manager && (user instanceof NhanVien || hasManagerSession))
                && !(housekeeping && user instanceof NhanVien)) {
            resp.sendRedirect(req.getContextPath() + "/index.jsp?msg=require_login");
            return false;
        }
        return true;
    }

    private boolean isHousekeeping(HttpServletRequest req) {
        Object role = req.getSession(false) == null ? null : req.getSession(false).getAttribute("currentRole");
        return role instanceof VaiTro vaiTro && "BUONG_PHONG".equals(vaiTro.getMaVaiTro());
    }

    private boolean canManageTasks(HttpServletRequest req) {
        Object role = req.getSession(false) == null ? null : req.getSession(false).getAttribute("currentRole");
        if (!(role instanceof VaiTro vaiTro)) return false;
        String code = vaiTro.getMaVaiTro();
        return "ADMIN".equalsIgnoreCase(code) || "QUAN_LY".equalsIgnoreCase(code);
    }

    private NhanVien currentEmployee(HttpServletRequest req) {
        Object user = req.getSession(false) == null ? null : req.getSession(false).getAttribute("currentUser");
        return user instanceof NhanVien employee ? employee : null;
    }

    private void prepareForm(HttpServletRequest req) {
        req.setAttribute("bookingDetails", repository.getBookingDetails());
        req.setAttribute("employees", repository.getEmployees());
        req.setAttribute("trangThaiOptions", STATUSES);
        req.setAttribute("menu", "nhiem-vu-don-phong");
    }

    private void showTask(HttpServletRequest req, HttpServletResponse resp, String page) throws ServletException, IOException {
        Long id = parseId(req.getParameter("id"));
        NhiemVuDonPhong task = id == null ? null : repository.getOne(id);
        if (task != null && isHousekeeping(req) && task.getIdNhanVien() != null
                && !task.getIdNhanVien().equals(currentEmployee(req).getIdNhanVien())) task = null;
        if (task == null) {
            resp.sendRedirect(req.getContextPath() + BASE + "/view?error=not_found");
            return;
        }
        req.setAttribute("task", task);
        req.setAttribute("housekeepingMode", isHousekeeping(req));
        req.setAttribute("canManageTasks", canManageTasks(req));
        req.setAttribute("canUpdateTaskStatus", isHousekeeping(req) || canManageTasks(req));
        req.setAttribute("tieuDe", "Chi tiết nhiệm vụ dọn phòng");
        req.setAttribute("menu", "nhiem-vu-don-phong");
        if (page.equals("view-update.jsp")) prepareForm(req);
        req.getRequestDispatcher(BASE + "/" + page).forward(req, resp);
    }

    private NhiemVuDonPhong readTask(HttpServletRequest req, Long id) {
        Long detailId = parseId(req.getParameter("idDatPhongChiTiet"));
        DatPhongChiTiet detail = detailId == null ? null : repository.getBookingDetail(detailId);
        if (detail == null) throw new IllegalArgumentException("Vui lòng chọn phòng gắn với một chi tiết đặt phòng hợp lệ.");
        String status = req.getParameter("trangThai");
        if (status == null || !STATUSES.contains(status)) throw new IllegalArgumentException("Trạng thái nhiệm vụ không hợp lệ.");

        NhiemVuDonPhong task = new NhiemVuDonPhong();
        task.setIdNhiemVu(id);
        task.setDatPhongChiTiet(detail);
        task.setPhong(detail.getPhong());
        task.setTrangThai(status);
        Long employeeId = parseId(req.getParameter("idNhanVien"));
        if (employeeId != null) {
            NhanVien employee = new NhanVien();
            employee.setIdNhanVien(employeeId);
            task.setNhanVien(employee);
        }
        return task;
    }

    private static Long parseId(String value) {
        try { return value == null || value.isBlank() ? null : Long.valueOf(value); }
        catch (NumberFormatException e) { return null; }
    }

    private static String trim(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static String normalizeStatus(String value) {
        if (value == null) return "";
        return switch (value.trim().toUpperCase(java.util.Locale.ROOT)) {
            case "CHỜ XỬ LÝ", "CHO_XU_LY" -> "CHO_XU_LY";
            case "ĐANG LÀM", "DANG_LAM", "DANG_THUC_HIEN" -> "DANG_LAM";
            case "HOÀN THÀNH", "HOAN_THANH" -> "HOAN_THANH";
            default -> value;
        };
    }
}
