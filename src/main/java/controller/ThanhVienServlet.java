package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import service.ThanhVienService;
import util.FlashMessage;
import java.io.IOException;

@WebServlet("/thanh-vien")
public class ThanhVienServlet extends HttpServlet {
    private final ThanhVienService service=new ThanhVienService();
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        FlashMessage.nap(req);req.setAttribute("dsThanhVien",service.danhSachDanhGia());
        req.getRequestDispatcher("/WEB-INF/views/thanh-vien/danh-sach.jsp").forward(req,resp);
    }
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws IOException{
        try{
            Long nv=(Long)req.getSession().getAttribute("idNhanVien");String action=req.getParameter("action");
            if("guiYeuCau".equals(action))service.guiYeuCau(Long.parseLong(req.getParameter("idKhachHang")),nv);
            else if("xacNhan".equals(action)){
                String chapNhan=req.getParameter("chapNhan");
                if(!"true".equals(chapNhan)&&!"false".equals(chapNhan)) throw new IllegalArgumentException("Thiếu quyết định xác nhận/từ chối.");
                service.xacNhan(Long.parseLong(req.getParameter("idYeuCau")),nv,"true".equals(chapNhan),req.getParameter("ghiChu"));
            }
            else{resp.sendError(400);return;}
            FlashMessage.thanhCong(req,"Đã xử lý yêu cầu hạng thành viên.");
        }catch(RuntimeException ex){FlashMessage.loi(req,ex.getMessage()==null?"Không thể xử lý yêu cầu.":ex.getMessage());}
        resp.sendRedirect(req.getContextPath()+"/thanh-vien");
    }
}
