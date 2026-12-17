package controller;

import entity.Tang;
import entity.ToaNha;
import entity.VaiTro;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import repository.KhuVucRepository;
import util.FlashMessage;
import util.RequestUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Servlet quản lý khu vực khách sạn ({@code /quan-ly-khu-vuc}) bao gồm tòa nhà và tầng:
 * hiển thị danh sách gộp có tìm kiếm/lọc/phân trang, thêm/cập nhật/xóa tòa nhà và tầng.
 * Chỉ dành cho vai trò {@code ADMIN} và {@code QUAN_LY}.
 */
@WebServlet("/quan-ly-khu-vuc")
public class KhuVucServlet extends HttpServlet {
    private final KhuVucRepository repo = new KhuVucRepository();
    private static final java.util.logging.Logger LOGGER = java.util.logging.Logger.getLogger(KhuVucServlet.class.getName());

    /** Dòng dữ liệu hiển thị chung cho cả bản ghi tòa nhà ({@code toa}) và tầng ({@code tang}) trên bảng khu vực. */
    public static class DongKhuVuc {
        private final String loai;
        private final Long id;
        private final Long idToa;
        private final String maToa;
        private final String tenToa;
        private final Integer soTang;
        DongKhuVuc(String loai, Long id, Long idToa, String maToa, String tenToa, Integer soTang) {
            this.loai=loai; this.id=id; this.idToa=idToa; this.maToa=maToa; this.tenToa=tenToa; this.soTang=soTang;
        }
        public String getLoai(){return loai;} public Long getId(){return id;} public Long getIdToa(){return idToa;}
        public String getMaToa(){return maToa;} public String getTenToa(){return tenToa;} public Integer getSoTang(){return soTang;}
    }

    /**
     * Hiển thị danh sách tòa nhà và tầng đã gộp, lọc theo từ khóa/loại/tòa/số tầng và phân trang (10 dòng/trang);
     * đồng thời nạp đối tượng đang sửa nếu có tham số {@code editType} và {@code editId}.
     */
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!coQuyen(req.getSession(false))) { resp.sendError(403); return; }
        req.setCharacterEncoding("UTF-8"); FlashMessage.nap(req);
        String keyword = java.util.Optional.ofNullable(RequestUtil.chuoi(req, "tuKhoa")).orElse("");
        String kind = RequestUtil.chuoi(req, "loai");
        Long buildingId = RequestUtil.soLong(req, "idToa");
        int requestedFloor = RequestUtil.soInt(req, "soTang", -1);
        Integer floorFilter = requestedFloor >= 0 && requestedFloor <= 200 ? requestedFloor : null;
        List<ToaNha> buildings = repo.layToaNha();
        List<Tang> floors = repo.layTang();
        List<DongKhuVuc> rows = new ArrayList<>();
        if (!"tang".equals(kind) && floorFilter == null) for (ToaNha b : buildings) {
            if (buildingId == null || buildingId.equals(b.getIdToaNha())) rows.add(new DongKhuVuc("toa", b.getIdToaNha(), b.getIdToaNha(), b.getMaToaNha(), b.getTen(), null));
        }
        if (!"toa".equals(kind)) for (Tang f : floors) {
            if ((buildingId == null || buildingId.equals(f.getToaNha().getIdToaNha()))
                    && (floorFilter == null || floorFilter.equals(f.getSoTang()))) {
                rows.add(new DongKhuVuc("tang", f.getIdTang(), f.getToaNha().getIdToaNha(), f.getToaNha().getMaToaNha(), f.getToaNha().getTen(), f.getSoTang()));
            }
        }
        String kw = keyword.toLowerCase(Locale.ROOT);
        if (!kw.isBlank()) rows.removeIf(r -> !(String.valueOf(r.getId()).contains(kw)
                || r.getMaToa().toLowerCase(Locale.ROOT).contains(kw)
                || r.getTenToa().toLowerCase(Locale.ROOT).contains(kw)
                || (r.getSoTang() != null && String.valueOf(r.getSoTang()).contains(kw))));
        rows.sort(Comparator.comparing(DongKhuVuc::getTenToa, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(DongKhuVuc::getLoai).thenComparing(r -> r.getSoTang() == null ? -1 : r.getSoTang()));
        int pageSize = 10;
        int totalPages = Math.max(1, (rows.size() + pageSize - 1) / pageSize);
        int page = Math.min(Math.max(1, RequestUtil.soInt(req, "page", 1)), totalPages);
        int from = (page - 1) * pageSize;
        req.setAttribute("dongKhuVuc", rows.subList(from, Math.min(from + pageSize, rows.size())));
        req.setAttribute("dsToaNha", buildings);
        req.setAttribute("tuKhoa", keyword); req.setAttribute("loaiLoc", kind); req.setAttribute("idToaLoc", buildingId);
        req.setAttribute("soTangLoc", floorFilter);
        req.setAttribute("page", page); req.setAttribute("totalPages", totalPages); req.setAttribute("totalRows", rows.size());
        String editType = RequestUtil.chuoi(req, "editType");
        Long editId = RequestUtil.soLong(req, "editId");
        req.setAttribute("editType", editType);
        req.setAttribute("editToa", "toa".equals(editType) && editId != null ? repo.layToa(editId) : null);
        req.setAttribute("editTang", "tang".equals(editType) && editId != null ? repo.layTang(editId) : null);
        req.setAttribute("tieuDe", "Quản lý khu vực"); req.setAttribute("menu", "khu-vuc"); req.setAttribute("useBootstrap", true);
        req.getRequestDispatcher("/quan-ly-khu-vuc/view.jsp").forward(req, resp);
    }

    /**
     * Xử lý các thao tác POST: lưu tòa nhà ({@code luuToa}), lưu tầng ({@code luuTang}) hoặc xóa khu vực ({@code xoa}).
     */
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!coQuyen(req.getSession(false))) { resp.sendError(403); return; }
        req.setCharacterEncoding("UTF-8");
        String action = RequestUtil.chuoi(req, "action");
        String back = req.getContextPath() + "/quan-ly-khu-vuc";
        try {
            Long id = RequestUtil.soLong(req, "id");
            switch (action) {
                case "luuToa" -> { repo.luuToa(id, req.getParameter("maToa"), req.getParameter("tenToa")); FlashMessage.thanhCong(req, id == null ? "Đã thêm tòa nhà." : "Đã cập nhật tòa nhà."); }
                case "luuTang" -> { repo.luuTang(id, RequestUtil.soLong(req,"idToa"), RequestUtil.soInt(req,"soTang",-1)); FlashMessage.thanhCong(req, id == null ? "Đã thêm tầng." : "Đã cập nhật tầng."); }
                case "xoa" -> { repo.xoa(RequestUtil.chuoi(req,"loai"), id); FlashMessage.thanhCong(req,"Đã xóa khu vực."); }
                default -> throw new NghiepVuException("Thao tác không hợp lệ.");
            }
        } catch (NghiepVuException e) { FlashMessage.loi(req, e.getMessage()); }
        catch (RuntimeException e) {
            LOGGER.log(java.util.logging.Level.SEVERE, "Không thể xử lý thao tác quản lý khu vực.", e);
            FlashMessage.loi(req, "Không thể lưu thay đổi khu vực lúc này. Dữ liệu chưa được cập nhật; vui lòng thử lại.");
        }
        resp.sendRedirect(back);
    }

    /** Kiểm tra quyền quản lý khu vực (chỉ ADMIN và QUAN_LY). */
    private boolean coQuyen(HttpSession session) {
        if (session == null) return false;
        Object v = session.getAttribute("currentRole");
        if (!(v instanceof VaiTro role) || role.getMaVaiTro() == null) return false;
        return List.of("ADMIN", "QUAN_LY").contains(role.getMaVaiTro().trim().toUpperCase(Locale.ROOT));
    }
}
