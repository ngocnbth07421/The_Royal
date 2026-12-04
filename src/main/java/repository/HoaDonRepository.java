package repository;

import controller.NghiepVuException;
import entity.DatPhong;
import entity.HoaDon;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateConfig;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class HoaDonRepository {
    public HoaDon lapHoaDon(Long idDatPhong) {
        if (idDatPhong == null) throw new NghiepVuException("Thiếu đơn đặt phòng.");
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            Transaction tx = s.beginTransaction();
            DatPhong dp = s.createQuery("select d from DatPhong d join fetch d.khachHang where d.id = :id", DatPhong.class)
                    .setParameter("id", idDatPhong).uniqueResult();
            if (dp == null) throw new NghiepVuException("Không tìm thấy đơn đặt phòng.");
            BigDecimal dichVu = s.createQuery("""
                            select coalesce(sum(sd.thanh_tien - sd.tien_giam_gia), 0)
                            from SuDungDichVu sd where sd.datPhongChiTiet.datPhong.id = :id
                            """, BigDecimal.class).setParameter("id", idDatPhong).getSingleResult();
            BigDecimal daThu = s.createQuery("""
                            select coalesce(sum(t.tienThanhToan), 0) from ThanhToan t
                            where t.datPhong.id = :id and t.trangThai in ('Thành công', 'THANH_CONG')
                            """, BigDecimal.class).setParameter("id", idDatPhong).getSingleResult();
            BigDecimal totalServices = dichVu == null ? BigDecimal.ZERO : dichVu;
            BigDecimal paid = daThu == null ? BigDecimal.ZERO : daThu;
            BigDecimal bookingTotal = dp.getTongTien();
            BigDecimal total = bookingTotal.add(totalServices).max(BigDecimal.ZERO);
            // Persist the tax-free booking total too, so older records stop carrying VAT.
            dp.setTongTien(bookingTotal);
            dp.setTienThanhToan(paid);
            HoaDon invoice = s.createQuery("from HoaDon h where h.datPhong.id = :id", HoaDon.class)
                    .setParameter("id", idDatPhong).uniqueResult();
            if (invoice == null) {
                invoice = new HoaDon();
                invoice.setDatPhong(dp);
                invoice.setThoiGianLap(LocalDateTime.now());
                s.persist(invoice);
            }
            invoice.setTienPhong(dp.getTienPhong());
            invoice.setGiamGia(dp.getGiamGia());
            invoice.setPhiDichVu((dp.getPhiDichVu() == null ? BigDecimal.ZERO : dp.getPhiDichVu()).add(totalServices));
            invoice.setTongTien(total);
            invoice.setDaThanhToan(paid);
            invoice.setConPhaiTra(total.subtract(paid).max(BigDecimal.ZERO));
            invoice.setGhiChu("Hóa đơn không cộng thuế VAT 10%; tiền cọc và các khoản đã thanh toán được trừ khỏi tổng tiền.");
            tx.commit();
            return invoice;
        }
    }

    public boolean daLapHoaDon(Long idDatPhong) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return s.createQuery("select count(h.id) from HoaDon h where h.datPhong.id = :id", Long.class)
                    .setParameter("id", idDatPhong).getSingleResult() > 0;
        }
    }
}
