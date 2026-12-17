package controller;

import entity.NguoiDung;
import entity.NhanVien;
import entity.VaiTro;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import repository.NguoiDungRepository;
import repository.NhanVienRepository;
import repository.VaiTroRepository;
import util.FlashMessage;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Servlet quản lý hồ sơ nhân viên và tài khoản đăng nhập đi kèm:
 * xem danh sách có lọc/phân trang, xem chi tiết, thêm mới, cập nhật và khóa/mở khóa nhân viên.
 * Áp dụng phân cấp quyền: ẩn tài khoản ADMIN và không cho QUAN_LY tác động lên QUAN_LY khác.
 */
@WebServlet(name = "controller.NhanVienServlet", value = {
        "/quan-ly-nhan-vien/view",
        "/quan-ly-nhan-vien/detail",
        "/quan-ly-nhan-vien/view-update",
        "/quan-ly-nhan-vien/update",
        "/quan-ly-nhan-vien/add",
        "/quan-ly-nhan-vien/toggle-status"
})
public class NhanVienServlet extends HttpServlet {
    private final NhanVienRepository nhanVienRepository = new NhanVienRepository();
    private final VaiTroRepository vaiTroRepository = new VaiTroRepository();
    private final NguoiDungRepository nguoiDungRepository = new NguoiDungRepository();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    /** Điều phối các yêu cầu GET sau khi kiểm tra quyền quản trị/quản lý. */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        if (!coQuyenQuanLy(req, resp)) return;
        FlashMessage.nap(req);

        String uri = req.getRequestURI();
        if (uri.contains("view-update")) {
            viewUpdate(req, resp);
        } else if (uri.contains("detail")) {
            detail(req, resp);
        } else if (uri.endsWith("/add")) {
            addForm(req, resp);
        } else {
            view(req, resp);
        }
    }

    /** Hiển thị form thêm nhân viên mới kèm danh sách vai trò được phép gán. */
    private void addForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        prepareMasterData(req);
        req.getRequestDispatcher("/quan-ly-nhan-vien/add.jsp").forward(req, resp);
    }

    /**
     * Nạp danh sách và map vai trò được phép thao tác theo cấp bậc người dùng hiện tại
     * (luôn loại ADMIN; nếu là QUAN_LY thì loại thêm QUAN_LY).
     */
    private void prepareMasterData(HttpServletRequest req) {
        List<VaiTro> listVaiTro = vaiTroRepository.getAll();
        boolean laQuanLy = "QUAN_LY".equalsIgnoreCase(maVaiTroHienTai(req));
        listVaiTro.removeIf(v -> laVaiTroAdmin(v) || (laQuanLy && laVaiTroQuanLy(v)));
        Map<Long, VaiTro> mapVaiTro = new HashMap<>();
        for (VaiTro vt : listVaiTro) {
            mapVaiTro.put(vt.getIdVaiTro(), vt);
        }
        req.setAttribute("listVaiTro", listVaiTro);
        req.setAttribute("mapVaiTro", mapVaiTro);
    }

    /** Hiển thị danh sách nhân viên theo bộ lọc từ khóa, vai trò, trạng thái và phân trang. */
    private void view(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        prepareMasterData(req);
        @SuppressWarnings("unchecked")
        List<VaiTro> filterRoles = new ArrayList<>((List<VaiTro>) req.getAttribute("listVaiTro"));
        filterRoles.removeIf(this::laVaiTroKhachHang);
        req.setAttribute("listVaiTroFilter", filterRoles);

        List<NhanVien> allStaff = nhanVienRepository.getAll();
        allStaff.removeIf(this::laNhanVienAdmin);
        if ("QUAN_LY".equalsIgnoreCase(maVaiTroHienTai(req))) {
            allStaff.removeIf(this::laNhanVienQuanLy);
        }

        String keyword = Optional.ofNullable(req.getParameter("q")).orElse("").trim();
        String roleParam = Optional.ofNullable(req.getParameter("roleId")).orElse("").trim();
        String statusParam = Optional.ofNullable(req.getParameter("status")).orElse("").trim();
        Long roleId = null;
        try { if (!roleParam.isEmpty()) roleId = Long.valueOf(roleParam); }
        catch (NumberFormatException ignored) { roleParam = ""; }
        final Long selectedRoleId = roleId;
        final String normalizedKeyword = keyword.toLowerCase(Locale.ROOT);
        allStaff.removeIf(nv -> {
            boolean matchesKeyword = normalizedKeyword.isEmpty()
                    || containsIgnoreCase(nv.getMaNhanVien(), normalizedKeyword)
                    || containsIgnoreCase(nv.getHoTen(), normalizedKeyword)
                    || containsIgnoreCase(nv.getSoDienThoai(), normalizedKeyword);
            boolean matchesRole = selectedRoleId == null || Objects.equals(nv.getIdVaiTro(), selectedRoleId);
            String employeeStatus = nv.getTrangThai();
            boolean active = employeeStatus != null
                    && (employeeStatus.equalsIgnoreCase("Hoạt động") || employeeStatus.equalsIgnoreCase("HOAT_DONG"));
            boolean matchesStatus = statusParam.isEmpty()
                    || ("active".equals(statusParam) && active)
                    || ("locked".equals(statusParam) && !active);
            return !matchesKeyword || !matchesRole || !matchesStatus;
        });

        // Phân trang chuẩn 10 dòng / trang
        int page = 1;
        int pageSize = kichThuocTrang(req.getParameter("pageSize"));
        String pageParam = req.getParameter("page");
        if (pageParam != null && !pageParam.isEmpty()) {
            try {
                page = Math.max(1, Integer.parseInt(pageParam));
            } catch (NumberFormatException ignored) {}
        }

        int totalStaff = allStaff.size();
        int totalPages = (int) Math.ceil((double) totalStaff / pageSize);
        if (totalPages == 0) totalPages = 1;
        if (page > totalPages) page = totalPages;

        int fromIndex = (page - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, totalStaff);
        List<NhanVien> pagedStaff = (fromIndex < totalStaff) ? allStaff.subList(fromIndex, toIndex) : Collections.emptyList();

        req.setAttribute("listNhanVien", pagedStaff);
        req.setAttribute("totalStaff", totalStaff);
        req.setAttribute("keyword", keyword);
        req.setAttribute("selectedRoleId", roleParam);
        req.setAttribute("selectedStatus", statusParam);
        req.setAttribute("currentPage", page);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("pageSize", pageSize);

        req.getRequestDispatcher("/quan-ly-nhan-vien/view.jsp").forward(req, resp);
    }

    private boolean containsIgnoreCase(String value, String keyword) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(keyword);
    }

    /** Chuẩn hóa kích thước trang hợp lệ (10, 50 hoặc 100 dòng; mặc định 10). */
    private int kichThuocTrang(String value) {
        try {
            int size = Integer.parseInt(value);
            return size == 50 || size == 100 ? size : 10;
        } catch (NumberFormatException ignored) {
            return 10;
        }
    }

    /** Hiển thị chi tiết một nhân viên nếu thuộc phạm vi quyền quản lý của người dùng hiện tại. */
    private void detail(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idParam = req.getParameter("id");
        if (idParam == null || idParam.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/quan-ly-nhan-vien/view");
            return;
        }

        Long id = Long.valueOf(idParam);
        NhanVien nhanVien = nhanVienRepository.getOne(id);
        if (nhanVien == null || khongDuocQuanLyNhanVien(req, nhanVien)) {
            resp.sendRedirect(req.getContextPath() + "/quan-ly-nhan-vien/view");
            return;
        }

        VaiTro vaiTro = vaiTroRepository.getOne(nhanVien.getIdVaiTro());
        req.setAttribute("nhanVien", nhanVien);
        req.setAttribute("vaiTro", vaiTro);

        req.getRequestDispatcher("/quan-ly-nhan-vien/detail.jsp").forward(req, resp);
    }

    /** Nạp hồ sơ nhân viên và email tài khoản liên kết để hiển thị màn hình cập nhật. */
    private void viewUpdate(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idParam = req.getParameter("id");
        if (idParam == null || idParam.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/quan-ly-nhan-vien/view");
            return;
        }

        Long id = Long.valueOf(idParam);
        NhanVien nhanVien = nhanVienRepository.getOne(id);
        if (nhanVien == null || khongDuocQuanLyNhanVien(req, nhanVien)) {
            resp.sendRedirect(req.getContextPath() + "/quan-ly-nhan-vien/view");
            return;
        }

        prepareMasterData(req);
        req.setAttribute("nhanVien", nhanVien);
        try {
            NguoiDung nd = nguoiDungRepository.findByNhanVien(nhanVien.getIdNhanVien());
            if (nd != null) {
                req.setAttribute("accountEmail", nd.getEmail());
            }
        } catch (Exception ignored) {}

        req.getRequestDispatcher("/quan-ly-nhan-vien/view-update.jsp").forward(req, resp);
    }

    /** Điều phối các yêu cầu POST: thêm mới, cập nhật hồ sơ và bật/tắt trạng thái hoạt động. */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        if (!coQuyenQuanLy(req, resp)) return;

        String uri = req.getRequestURI();
        try {
            if (uri.contains("add")) {
                add(req, resp);
            } else if (uri.contains("update")) {
                update(req, resp);
            } else if (uri.contains("toggle-status")) {
                toggleStatus(req, resp);
            }
        } catch (NghiepVuException e) {
            FlashMessage.loi(req, e.getMessage());
            resp.sendRedirect(req.getContextPath() + (uri.contains("add")
                    ? "/quan-ly-nhan-vien/add" : "/quan-ly-nhan-vien/view"));
        }
    }

    /** Đảo trạng thái Hoạt động / Bị khóa của nhân viên (đồng bộ với tài khoản đăng nhập). */
    private void toggleStatus(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id;
        try { id = Long.valueOf(req.getParameter("id")); }
        catch (RuntimeException e) {
            FlashMessage.loi(req, "Mã nhân viên không hợp lệ.");
            resp.sendRedirect(req.getContextPath() + "/quan-ly-nhan-vien/view");
            return;
        }
        NhanVien employee = nhanVienRepository.getOne(id);
        if (employee == null || khongDuocQuanLyNhanVien(req, employee)) {
            FlashMessage.loi(req, "Không tìm thấy nhân viên hoặc bạn không có quyền thay đổi trạng thái.");
        } else {
            try {
                String status = nhanVienRepository.toggleStatus(id);
                FlashMessage.thanhCong(req, "Đã chuyển nhân viên sang trạng thái "
                        + ("Hoạt động".equals(status) ? "hoạt động." : "bị khóa."));
            } catch (NghiepVuException e) {
                FlashMessage.loi(req, e.getMessage());
            } catch (RuntimeException e) {
                log("Không thể đổi trạng thái nhân viên id=" + id, e);
                FlashMessage.loi(req, "Không thể đổi trạng thái nhân viên lúc này. Vui lòng thử lại.");
            }
        }
        int page = 1;
        try { page = Math.max(1, Integer.parseInt(req.getParameter("page"))); }
        catch (RuntimeException ignored) { }
        resp.sendRedirect(req.getContextPath() + "/quan-ly-nhan-vien/view?page=" + page);
    }

    /**
     * Kiểm tra dữ liệu đầu vào (lương chia hết cho 1.000, mã NV, email, SĐT không trùng, vai trò hợp lệ)
     * rồi tạo mới đồng thời hồ sơ nhân viên và tài khoản đăng nhập.
     */
    private void add(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String maNhanVien = req.getParameter("maNhanVien");
        String hoTen = req.getParameter("hoTen");
        String soDienThoai = req.getParameter("soDienThoai");
        String idVaiTroStr = req.getParameter("idVaiTro");
        String ngayVaoLamStr = req.getParameter("ngayVaoLam");
        String luongCoBanStr = req.getParameter("luongCoBan");
        String phuCapStr = req.getParameter("phuCap");
        String khauTruStr = req.getParameter("khauTru");
        String trangThai = req.getParameter("trangThai");
        String email = req.getParameter("email");
        String matKhau = req.getParameter("matKhau");

        if (!luongHopLe(luongCoBanStr, true) || !luongHopLe(phuCapStr, false) || !luongHopLe(khauTruStr, false)) {
            resp.sendRedirect(req.getContextPath() + "/quan-ly-nhan-vien/add?error=invalid_salary");
            return;
        }

        if (maNhanVien == null || maNhanVien.trim().isEmpty() || hoTen == null || hoTen.trim().isEmpty() || idVaiTroStr == null) {
            resp.sendRedirect(req.getContextPath() + "/quan-ly-nhan-vien/add?error=invalid_input");
            return;
        }
        VaiTro vaiTroMoi = vaiTroRepository.getOne(Long.valueOf(idVaiTroStr));
        boolean laQuanLy = "QUAN_LY".equalsIgnoreCase(maVaiTroHienTai(req));
        if (vaiTroMoi == null || laVaiTroAdmin(vaiTroMoi) || (laQuanLy && laVaiTroQuanLy(vaiTroMoi))) {
            resp.sendRedirect(req.getContextPath() + "/quan-ly-nhan-vien/add?error=invalid_role");
            return;
        }

        maNhanVien = maNhanVien.trim().toUpperCase();
        if (nhanVienRepository.findByMaNhanVien(maNhanVien) != null) {
            resp.sendRedirect(req.getContextPath() + "/quan-ly-nhan-vien/add?error=duplicate_manv");
            return;
        }
        if (email == null || email.trim().isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/quan-ly-nhan-vien/add?error=email_required");
            return;
        }
        email = email.trim().toLowerCase(Locale.ROOT);
        if (email.length() > 150 || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            resp.sendRedirect(req.getContextPath() + "/quan-ly-nhan-vien/add?error=email_invalid");
            return;
        }
        if (nguoiDungRepository.findByEmail(email) != null) {
            resp.sendRedirect(req.getContextPath() + "/quan-ly-nhan-vien/add?error=email_exists");
            return;
        }
        if (soDienThoai != null && !soDienThoai.trim().isEmpty()) {
            String phone = soDienThoai.trim();
            if (nhanVienRepository.findBySoDienThoai(phone) != null
                    || new repository.KhachHangRepository().findBySoDienThoai(phone) != null) {
                resp.sendRedirect(req.getContextPath() + "/quan-ly-nhan-vien/add?error=phone_exists");
                return;
            }
        }

        // Chuẩn hóa trạng thái tiếng Việt
        if (trangThai == null || trangThai.trim().isEmpty() || "HOAT_DONG".equalsIgnoreCase(trangThai)) {
            trangThai = "Hoạt động";
        } else if ("BI_KHOA".equalsIgnoreCase(trangThai)) {
            trangThai = "Bị khóa";
        }

        NhanVien nv = new NhanVien();
        nv.setMaNhanVien(maNhanVien);
        nv.setHoTen(hoTen.trim());
        nv.setSoDienThoai(soDienThoai != null ? soDienThoai.trim() : "");
        nv.setIdVaiTro(Long.valueOf(idVaiTroStr));

        if (ngayVaoLamStr != null && !ngayVaoLamStr.trim().isEmpty()) {
            try {
                nv.setNgayVaoLam(dateFormat.parse(ngayVaoLamStr.trim()));
            } catch (ParseException e) {
                nv.setNgayVaoLam(new Date());
            }
        } else {
            nv.setNgayVaoLam(new Date());
        }

        nv.setLuongCoBan(parseBigDecimal(luongCoBanStr, BigDecimal.ZERO));
        nv.setPhuCap(parseBigDecimal(phuCapStr, BigDecimal.ZERO));
        nv.setKhauTru(parseBigDecimal(khauTruStr, BigDecimal.ZERO));
        nv.setTrangThai(trangThai);

        // Mật khẩu mặc định khi tạo nhân viên mới mà không nhập mật khẩu
        if (matKhau == null || matKhau.trim().isEmpty()) matKhau = "123456";
        NguoiDung account = new NguoiDung();
        account.setEmail(email);
        account.setMatKhau(matKhau.trim());
        account.setTrangThai(trangThai);
        nhanVienRepository.addWithAccount(nv, account);

        resp.sendRedirect(req.getContextPath() + "/quan-ly-nhan-vien/view?success=add");
    }

    /** Kiểm tra quyền, dữ liệu nhập và cập nhật hồ sơ nhân viên kèm email/trạng thái tài khoản. */
    private void update(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idParam = req.getParameter("id");
        String maNhanVien = req.getParameter("maNhanVien");
        String hoTen = req.getParameter("hoTen");
        String soDienThoai = req.getParameter("soDienThoai");
        String idVaiTroStr = req.getParameter("idVaiTro");
        String ngayVaoLamStr = req.getParameter("ngayVaoLam");
        String luongCoBanStr = req.getParameter("luongCoBan");
        String phuCapStr = req.getParameter("phuCap");
        String khauTruStr = req.getParameter("khauTru");
        String trangThai = req.getParameter("trangThai");
        String email = req.getParameter("email");

        if (!luongHopLe(luongCoBanStr, true) || !luongHopLe(phuCapStr, false) || !luongHopLe(khauTruStr, false)) {
            FlashMessage.loi(req, "Lương, phụ cấp và khấu trừ phải là số nguyên không âm, chia hết cho 1.000.");
            resp.sendRedirect(req.getContextPath() + "/quan-ly-nhan-vien/view-update?id=" + idParam);
            return;
        }

        if (idParam == null || maNhanVien == null || maNhanVien.trim().isEmpty() || hoTen == null || hoTen.trim().isEmpty()) {
            FlashMessage.loi(req, "Vui lòng nhập mã nhân viên và họ tên.");
            resp.sendRedirect(req.getContextPath() + "/quan-ly-nhan-vien/view-update?id=" + idParam);
            return;
        }

        Long id = Long.valueOf(idParam);
        NhanVien nv = nhanVienRepository.getOne(id);
        if (nv == null || khongDuocQuanLyNhanVien(req, nv)) {
            resp.sendRedirect(req.getContextPath() + "/quan-ly-nhan-vien/view");
            return;
        }
        NhanVien existingCode = nhanVienRepository.findByMaNhanVien(maNhanVien.trim().toUpperCase(Locale.ROOT));
        if (existingCode != null && !id.equals(existingCode.getIdNhanVien())) {
            FlashMessage.loi(req, "Mã nhân viên đã được sử dụng. Vui lòng chọn mã khác.");
            resp.sendRedirect(req.getContextPath() + "/quan-ly-nhan-vien/view-update?id=" + id);
            return;
        }
        if (idVaiTroStr == null || idVaiTroStr.isBlank()) {
            FlashMessage.loi(req, "Vui lòng chọn vai trò nhân viên.");
            resp.sendRedirect(req.getContextPath() + "/quan-ly-nhan-vien/view-update?id=" + id);
            return;
        }
        VaiTro vaiTroMoi;
        try { vaiTroMoi = vaiTroRepository.getOne(Long.valueOf(idVaiTroStr)); }
        catch (NumberFormatException e) { vaiTroMoi = null; }
        boolean laQuanLy = "QUAN_LY".equalsIgnoreCase(maVaiTroHienTai(req));
        if (vaiTroMoi == null || laVaiTroAdmin(vaiTroMoi) || (laQuanLy && laVaiTroQuanLy(vaiTroMoi))) {
            FlashMessage.loi(req, "Vai trò được chọn không hợp lệ hoặc bạn không có quyền cấp vai trò này.");
            resp.sendRedirect(req.getContextPath() + "/quan-ly-nhan-vien/view-update?id=" + id);
            return;
        }

        // Chuẩn hóa trạng thái tiếng Việt
        if (trangThai == null || trangThai.trim().isEmpty() || "HOAT_DONG".equalsIgnoreCase(trangThai)) {
            trangThai = "Hoạt động";
        } else if ("BI_KHOA".equalsIgnoreCase(trangThai)) {
            trangThai = "Bị khóa";
        }

        nv.setMaNhanVien(maNhanVien.trim().toUpperCase());
        nv.setHoTen(hoTen.trim());
        nv.setSoDienThoai(soDienThoai != null ? soDienThoai.trim() : "");
        nv.setIdVaiTro(Long.valueOf(idVaiTroStr));

        if (ngayVaoLamStr != null && !ngayVaoLamStr.trim().isEmpty()) {
            try {
                SimpleDateFormat strictDateFormat = new SimpleDateFormat("yyyy-MM-dd");
                strictDateFormat.setLenient(false);
                nv.setNgayVaoLam(strictDateFormat.parse(ngayVaoLamStr.trim()));
            } catch (ParseException e) {
                FlashMessage.loi(req, "Ngày vào làm không hợp lệ.");
                resp.sendRedirect(req.getContextPath() + "/quan-ly-nhan-vien/view-update?id=" + id);
                return;
            }
        }

        nv.setLuongCoBan(parseBigDecimal(luongCoBanStr, nv.getLuongCoBan()));
        nv.setPhuCap(parseBigDecimal(phuCapStr, nv.getPhuCap()));
        nv.setKhauTru(parseBigDecimal(khauTruStr, nv.getKhauTru()));
        try {
            nhanVienRepository.updateWithAccount(nv, email, trangThai);
            FlashMessage.thanhCong(req, "Đã cập nhật hồ sơ nhân viên.");
            resp.sendRedirect(req.getContextPath() + "/quan-ly-nhan-vien/view-update?id=" + id);
        } catch (NghiepVuException e) {
            FlashMessage.loi(req, e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/quan-ly-nhan-vien/view-update?id=" + id);
        } catch (RuntimeException e) {
            log("Không thể cập nhật hồ sơ nhân viên " + id, e);
            FlashMessage.loi(req, "Không thể cập nhật nhân viên lúc này. Vui lòng thử lại.");
            resp.sendRedirect(req.getContextPath() + "/quan-ly-nhan-vien/view-update?id=" + id);
        }
    }

    /** Chuyển chuỗi số tiền (có hoặc không có dấu chấm phân cách nghìn) sang BigDecimal. */
    private BigDecimal parseBigDecimal(String val, BigDecimal defaultVal) {
        if (val == null || val.trim().isEmpty()) {
            return defaultVal;
        }
        try {
            String normalized = chuanHoaSoTien(val);
            return normalized == null ? defaultVal : new BigDecimal(normalized);
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }

    /** Loại bỏ dấu chấm ngăn cách hàng nghìn để thu về chuỗi chữ số thuần túy. */
    private String chuanHoaSoTien(String value) {
        if (value == null || value.isBlank()) return null;
        String trimmed = value.trim();
        if (trimmed.matches("\\d+")) return trimmed;
        if (trimmed.matches("\\d{1,3}(?:\\.\\d{3})+")) return trimmed.replace(".", "");
        return null;
    }

    /** Kiểm tra giá trị lương/phụ cấp/khấu trừ là số nguyên không âm và chia hết cho 1.000. */
    private boolean luongHopLe(String value, boolean batBuoc) {
        if (value == null || value.isBlank()) return !batBuoc;
        try {
            String normalized = chuanHoaSoTien(value);
            if (normalized == null) return false;
            BigDecimal amount = new BigDecimal(normalized);
            return amount.signum() >= 0
                    && amount.stripTrailingZeros().scale() <= 0
                    && amount.remainder(new BigDecimal("1000")).signum() == 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean laVaiTroAdmin(VaiTro vaiTro) {
        return vaiTro != null && "ADMIN".equalsIgnoreCase(vaiTro.getMaVaiTro());
    }

    private boolean laVaiTroQuanLy(VaiTro vaiTro) {
        return vaiTro != null && "QUAN_LY".equalsIgnoreCase(vaiTro.getMaVaiTro());
    }

    private boolean laVaiTroKhachHang(VaiTro vaiTro) {
        return vaiTro != null && "KHACH_HANG".equalsIgnoreCase(vaiTro.getMaVaiTro());
    }

    private boolean laNhanVienAdmin(NhanVien nhanVien) {
        return nhanVien != null && laVaiTroAdmin(vaiTroRepository.getOne(nhanVien.getIdVaiTro()));
    }

    private boolean laNhanVienQuanLy(NhanVien nhanVien) {
        return nhanVien != null && laVaiTroQuanLy(vaiTroRepository.getOne(nhanVien.getIdVaiTro()));
    }

    private String maVaiTroHienTai(HttpServletRequest req) {
        VaiTro role = (VaiTro) req.getSession().getAttribute("currentRole");
        return role == null || role.getMaVaiTro() == null ? "" : role.getMaVaiTro();
    }

    /** Kiểm tra người dùng hiện tại có thuộc vai trò ADMIN hoặc QUAN_LY; nếu không thì chuyển về trang chủ. */
    private boolean coQuyenQuanLy(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String role = maVaiTroHienTai(req);
        if ("ADMIN".equalsIgnoreCase(role) || "QUAN_LY".equalsIgnoreCase(role)) return true;
        resp.sendRedirect(req.getContextPath() + "/");
        return false;
    }

    /** Trả về true nếu nhân viên mục tiêu nằm ngoài phạm vi quản lý (ADMIN, hoặc QUAN_LY khi người thao tác là QUAN_LY). */
    private boolean khongDuocQuanLyNhanVien(HttpServletRequest req, NhanVien nhanVien) {
        if (laNhanVienAdmin(nhanVien)) return true;
        return "QUAN_LY".equalsIgnoreCase(maVaiTroHienTai(req)) && laNhanVienQuanLy(nhanVien);
    }
}
