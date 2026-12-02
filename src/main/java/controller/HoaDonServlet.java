package controller;

import entity.KhachHang;
import entity.NhanVien;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import repository.DatPhongRepository;
import repository.HoaDonRepository;

import java.io.IOException;

@WebServlet("/hoa-don")
public class HoaDonServlet extends HttpServlet {
    private final HoaDonRepository invoices = new HoaDonRepository();
    private final DatPhongRepository bookings = new DatPhongRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        var session = req.getSession(false);
        boolean staff = session != null && session.getAttribute("currentUser") instanceof NhanVien;
        boolean customer = session != null && session.getAttribute("currentKhachHang") instanceof KhachHang;
        Long id = util.RequestUtil.soLong(req, "id");
        Long customerId = customer ? ((KhachHang) session.getAttribute("currentKhachHang")).getId() : null;
        if (!staff && !(customer && bookings.laDonCuaKhachHang(id, customerId))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        try {
            req.setAttribute("datPhong", bookings.layChiTiet(id));
            req.setAttribute("hoaDon", invoices.lapHoaDon(id));
            req.getRequestDispatcher("/quan-ly-thanh-toan/hoa-don.jsp").forward(req, resp);
        } catch (NghiepVuException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }
}
