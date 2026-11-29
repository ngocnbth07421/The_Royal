package controller;

import entity.DatPhongChiTiet;
import entity.NhanVien;
import entity.NhiemVuDonPhong;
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
        "/quan-ly-nhiem-vu-don-phong/add"
})
public class NhiemVuDonPhongServlet extends HttpServlet {
    private static final String BASE = "/quan-ly-nhiem-vu-don-phong";
    private static final String VIEW = BASE + "/view.jsp";
    private static final List<String> STATUSES = List.of("CHO_XU_LY", "DANG_THUC_HIEN", "HOAN_THANH");
    private final NhiemVuDonPhongRepository repository = new NhiemVuDonPhongRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if (!requireStaff(req, resp)) return;
        String path = req.getServletPath();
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
                List<NhiemVuDonPhong> tasks = repository.getAll();
                String q = trim(req.getParameter("q"));
                String status = trim(req.getParameter("trangThai"));
                if (q != null) tasks = tasks.stream().filter(t ->
                        t.getPhong().getMaPhong().toLowerCase().contains(q.toLowerCase())
                                || t.getDatPhongChiTiet().getDatPhong().getMaDatPhong().toLowerCase().contains(q.toLowerCase())
                                || (t.getNhanVien() != null && t.getNhanVien().getHoTen().toLowerCase().contains(q.toLowerCase())))
                        .toList();
                if (status != null) tasks = tasks.stream().filter(t -> status.equals(t.getTrangThai())).toList();
                req.setAttribute("listNhiemVu", tasks);
                req.setAttribute("q", q);
                req.setAttribute("trangThai", status);
                req.setAttribute("trangThaiOptions", STATUSES);
                req.setAttribute("tieuDe", "Nhiệm vụ dọn phòng");
                req.setAttribute("menu", "nhiem-vu-don-phong");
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
            if (path.endsWith("/add")) {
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
            req.setAttribute("loi", e.getMessage());
            prepareForm(req);
            req.setAttribute("tieuDe", path.endsWith("/update") ? "Cập nhật nhiệm vụ" : "Tạo nhiệm vụ dọn phòng");
            req.setAttribute("menu", "nhiem-vu-don-phong");
            req.setAttribute("task", path.endsWith("/update") ? repository.getOne(parseId(req.getParameter("id"))) : null);
            req.getRequestDispatcher(path.endsWith("/update") ? BASE + "/view-update.jsp" : BASE + "/add.jsp").forward(req, resp);
        } catch (RuntimeException e) {
            resp.sendRedirect(req.getContextPath() + BASE + "/view?error=save");
        }
    }

    private boolean requireStaff(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("currentUser") == null) {
            resp.sendRedirect(req.getContextPath() + "/index.jsp?msg=require_login");
            return false;
        }
        return true;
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
        if (task == null) {
            resp.sendRedirect(req.getContextPath() + BASE + "/view?error=not_found");
            return;
        }
        req.setAttribute("task", task);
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
}
