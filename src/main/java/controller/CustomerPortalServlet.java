package controller;

import entity.KhachHang;
import entity.LoaiPhong;
import entity.VaiTro;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.hibernate.Session;
import repository.DichVuRepository;
import repository.LoaiPhongRepository;
import util.HibernateConfig;
import util.FlashMessage;

import java.io.IOException;
import java.util.List;

@WebServlet("/khach-hang")
public class CustomerPortalServlet extends HttpServlet {
    private final LoaiPhongRepository loaiPhongRepository = new LoaiPhongRepository();
    private final DichVuRepository dichVuRepository = new DichVuRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Cache-Control", "no-store, max-age=0");
        FlashMessage.nap(req);

        HttpSession session = req.getSession(false);
        KhachHang customer = session == null ? null : (KhachHang) session.getAttribute("currentKhachHang");
        List<LoaiPhong> roomTypes = loaiPhongRepository.getAll();
        req.setAttribute("roomTypes", roomTypes);
        req.setAttribute("services", dichVuRepository.getAll().stream().limit(6).toList());

        if (customer != null) {
            req.setAttribute("membershipCard", new repository.KhachHangRepository().layHoacTaoTheThanhVien(customer.getId()));
            try (Session db = HibernateConfig.getFACTORY().openSession()) {
                req.setAttribute("bookings", db.createQuery("""
                        select dp from DatPhong dp join fetch dp.khachHang kh
                        where kh.id = :customerId order by dp.thoiGianNhanPhong desc
                        """, entity.DatPhong.class)
                        .setParameter("customerId", customer.getId()).getResultList());
            }
        }
        VaiTro role = session == null ? null : (VaiTro) session.getAttribute("currentRole");
        req.setAttribute("isCustomer", customer != null && role != null
                && "KHACH_HANG".equalsIgnoreCase(role.getMaVaiTro()));
        req.getRequestDispatcher("/khach-hang/index.jsp").forward(req, resp);
    }
}
