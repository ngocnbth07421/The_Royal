package controller;

import entity.DatPhongChiTiet;
import entity.NhanVien;
import entity.NhiemVuDonPhong;
import entity.VaiTro;
import entity.Phong;
import entity.Tang;
import entity.ToaNha;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import repository.NhiemVuDonPhongRepository;
import repository.PhongRepository;
import repository.TangRepository;
import repository.ToaNhaRepository;
import util.RequestUtil;

import java.io.IOException;
import java.util.List;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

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
        if (path.endsWith("/add") || path.endsWith("/delete")) {
            resp.sendRedirect(req.getContextPath() + BASE + "/view?error=disabled");
            return;
        }
        if (isHousekeeping(req) && (path.endsWith("/update") || path.endsWith("/view-update"))) {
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
                repository.phanCongNhiemVuChuaPhanCong();
                List<NhiemVuDonPhong> tasks = isHousekeeping(req)
                        ? repository.getForEmployee(currentEmployee(req).getIdNhanVien()) : repository.getAll();
                String q = trim(req.getParameter("q"));
                String status = trim(req.getParameter("trangThai"));
                String type = trim(req.getParameter("loaiNhiemVu"));
                String employee = trim(req.getParameter("idNhanVien"));
                Long buildingId = parseId(req.getParameter("idToa"));
                Long floorId = parseId(req.getParameter("idTang"));
                Long roomId = parseId(req.getParameter("idPhong"));
                LocalDate fromDate = parseDate(req.getParameter("tuNgay"));
                LocalDate toDate = parseDate(req.getParameter("denNgay"));
                if (q != null) tasks = tasks.stream().filter(t ->
                        t.getPhong().getMaPhong().toLowerCase().contains(q.toLowerCase())
                                || (t.getNhanVien() != null && t.getNhanVien().getHoTen().toLowerCase().contains(q.toLowerCase())))
                        .toList();
                if (status != null) tasks = tasks.stream().filter(t -> status.equals(normalizeStatus(t.getTrangThai()))).toList();
                if (type != null) tasks = tasks.stream().filter(t -> type.equalsIgnoreCase(t.getLoaiNhiemVu())).toList();
                if (employee != null) tasks = tasks.stream().filter(t -> "CHUA_PHAN_CONG".equals(employee)
                        ? t.getIdNhanVien() == null : java.util.Objects.equals(parseId(employee), t.getIdNhanVien())).toList();
                if (buildingId != null) tasks = tasks.stream().filter(t -> t.getPhong() != null && t.getPhong().getTang() != null
                        && java.util.Objects.equals(buildingId, t.getPhong().getTang().getIdToaNha())).toList();
                if (floorId != null) tasks = tasks.stream().filter(t -> t.getPhong() != null && t.getPhong().getTang() != null
                        && java.util.Objects.equals(floorId, t.getPhong().getTang().getIdTang())).toList();
                if (roomId != null) tasks = tasks.stream().filter(t -> java.util.Objects.equals(roomId, t.getIdPhong())).toList();
                if (fromDate != null || toDate != null) tasks = tasks.stream().filter(t -> {
                    LocalDateTime requestedAt = requestTime(t);
                    if (requestedAt == null) return false;
                    LocalDate date = requestedAt.toLocalDate();
                    return (fromDate == null || !date.isBefore(fromDate)) && (toDate == null || !date.isAfter(toDate));
                }).toList();

                LocalDateTime sortNow = LocalDateTime.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh"));
                tasks = tasks.stream().sorted(java.util.Comparator
                        .comparingInt((NhiemVuDonPhong task) -> "YEU_CAU_DON_PHONG".equalsIgnoreCase(task.getLoaiNhiemVu()) ? 0 : 1)
                        .thenComparingInt(task -> taskStatusOrder(task, sortNow))
                        .thenComparing(NhiemVuDonPhong::getIdNhiemVu, java.util.Comparator.nullsLast(Long::compareTo)))
                        .toList();

                int pageSize = 10;
                int totalTasks = tasks.size();
                int totalPages = Math.max(1, (totalTasks + pageSize - 1) / pageSize);
                int page = Math.min(Math.max(1, RequestUtil.soInt(req, "page", 1)), totalPages);
                int start = (page - 1) * pageSize;
                List<NhiemVuDonPhong> pageTasks = new ArrayList<>(tasks.subList(start, Math.min(start + pageSize, totalTasks)));
                req.setAttribute("listNhiemVu", pageTasks);
                req.setAttribute("totalTasks", totalTasks);
                req.setAttribute("page", page);
                req.setAttribute("totalPages", totalPages);
                req.setAttribute("housekeepingEmployees", repository.getEmployees().stream()
                        .filter(nv -> nv.getVaiTro() != null && "BUONG_PHONG".equalsIgnoreCase(nv.getVaiTro().getMaVaiTro())).toList());
                req.setAttribute("buildings", new ToaNhaRepository().getAll());
                req.setAttribute("floors", new TangRepository().getAll());
                req.setAttribute("rooms", new PhongRepository().getAll());
                req.setAttribute("q", q);
                req.setAttribute("trangThai", status);
                req.setAttribute("loaiNhiemVu", type);
                req.setAttribute("idNhanVienLoc", employee);
                req.setAttribute("idToaLoc", buildingId);
                req.setAttribute("idTangLoc", floorId);
                req.setAttribute("idPhongLoc", roomId);
                req.setAttribute("tuNgay", req.getParameter("tuNgay"));
                req.setAttribute("denNgay", req.getParameter("denNgay"));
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
            } else if (path.endsWith("/delete") || path.endsWith("/add")) {
                resp.sendRedirect(req.getContextPath() + BASE + "/view?error=disabled");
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

    private static LocalDate parseDate(String value) {
        try { return value == null || value.isBlank() ? null : LocalDate.parse(value); }
        catch (DateTimeParseException ignored) { return null; }
    }

    private static LocalDateTime requestTime(NhiemVuDonPhong task) {
        if (task.getThoiGianYeuCau() != null) return task.getThoiGianYeuCau();
        if (task.getDatPhongChiTiet() != null && task.getDatPhongChiTiet().getThoiGianCheckOut() != null)
            return task.getDatPhongChiTiet().getThoiGianCheckOut();
        LocalDateTime legacyServiceTime = task.getSuDungDichVu() == null
                ? null : task.getSuDungDichVu().getThoi_gian_su_dung();
        return legacyServiceTime != null && !legacyServiceTime.isAfter(LocalDateTime.now()) ? legacyServiceTime : null;
    }

    private static int taskStatusOrder(NhiemVuDonPhong task, LocalDateTime now) {
        String status = normalizeStatus(task.getTrangThai());
        if ("DANG_LAM".equals(status)) return 0;
        if ("CHO_XU_LY".equals(status)) {
            LocalDateTime created = requestTime(task);
            return created != null && !created.isBefore(now.minusHours(24)) ? 2 : 1;
        }
        if ("HOAN_THANH".equals(status)) return 3;
        return 4;
    }
}
