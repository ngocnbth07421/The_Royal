package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import service.HoaDonService;
import util.FlashMessage;
import java.io.IOException;

@WebServlet("/hoa-don")
public class HoaDonServlet extends HttpServlet {
    private final HoaDonService service=new HoaDonService();
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        req.setCharacterEncoding("UTF-8"); FlashMessage.nap(req);
        try{
            String action=req.getParameter("action");
            if("chiTiet".equals(action)){
                long id=Long.parseLong(req.getParameter("id")); req.setAttribute("hoaDon",service.chiTiet(id));req.setAttribute("dong",service.chiTietDong(id));
                req.getRequestDispatcher("/WEB-INF/views/hoa-don/chi-tiet.jsp").forward(req,resp);
            }else{
                req.setAttribute("dsHoaDon",service.danhSach(req.getParameter("tuKhoa"),req.getParameter("trangThai")));
                req.setAttribute("dsChoPhatHanh",service.danhSachChoPhatHanh());
                req.getRequestDispatcher("/WEB-INF/views/hoa-don/danh-sach.jsp").forward(req,resp);
            }
        }catch(RuntimeException ex){FlashMessage.loi(req,ex.getMessage()==null?"Dữ liệu không hợp lệ.":ex.getMessage());resp.sendRedirect(req.getContextPath()+"/hoa-don");}
    }
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws IOException{
        try{if(!"phatHanh".equals(req.getParameter("action"))){resp.sendError(400);return;}
            service.phatHanh(Long.parseLong(req.getParameter("idDatPhong")),(Long)req.getSession().getAttribute("idNhanVien"));
            FlashMessage.thanhCong(req,"Đã phát hành hóa đơn.");
        }catch(RuntimeException ex){FlashMessage.loi(req,ex.getMessage()==null?"Không thể phát hành hóa đơn.":ex.getMessage());}
        resp.sendRedirect(req.getContextPath()+"/hoa-don");
    }
}
