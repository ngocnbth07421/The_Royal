package repository;

import controller.NghiepVuException;
import entity.Tang;
import entity.ToaNha;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateConfig;

import java.util.List;

/**
 * Repository quản lý khu vực lưu trú gồm tòa nhà và tầng.
 * Hỗ trợ tra cứu, thêm/sửa và xóa có kiểm tra ràng buộc dữ liệu con.
 */
public class KhuVucRepository {
    /** Lấy toàn bộ danh sách tòa nhà, sắp xếp theo tên và mã ID. */
    public List<ToaNha> layToaNha() {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return s.createQuery("from ToaNha t order by t.ten, t.idToaNha", ToaNha.class).list();
        }
    }

    /** Lấy toàn bộ danh sách tầng kèm thông tin tòa nhà để hiển thị ngoài session. */
    public List<Tang> layTang() {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            return s.createQuery("select t from Tang t join fetch t.toaNha order by t.toaNha.ten, t.soTang", Tang.class).list();
        }
    }

    /** Tìm một tòa nhà theo ID. */
    public ToaNha layToa(Long id) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) { return s.find(ToaNha.class, id); }
    }

    /** Tìm một tầng theo ID kèm tòa nhà trực thuộc. */
    public Tang layTang(Long id) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            List<Tang> rows = s.createQuery("select t from Tang t join fetch t.toaNha where t.idTang=:id", Tang.class)
                    .setParameter("id", id).list();
            return rows.isEmpty() ? null : rows.get(0);
        }
    }

    /**
     * Thêm mới hoặc cập nhật tòa nhà.
     * Chuẩn hóa mã tòa in hoa, kiểm tra độ dài và chống trùng mã trong DB.
     */
    public void luuToa(Long id, String ma, String ten) {
        ma = ma == null ? "" : ma.trim().toUpperCase(java.util.Locale.ROOT);
        ten = ten == null ? "" : ten.trim();
        if (ma.isBlank() || ma.length() > 5 || ten.isBlank() || ten.length() > 100)
            throw new NghiepVuException("Mã tòa tối đa 5 ký tự và tên tòa tối đa 100 ký tự, không được để trống.");
        Transaction tx = null;
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            tx = s.beginTransaction();
            ToaNha toa = id == null ? new ToaNha() : s.find(ToaNha.class, id);
            if (toa == null) throw new NghiepVuException("Không tìm thấy tòa nhà.");
            Long duplicate = s.createQuery("select count(t.idToaNha) from ToaNha t where upper(t.maToaNha)=:code and (:id is null or t.idToaNha<>:id)", Long.class)
                    .setParameter("code", ma).setParameter("id", id).getSingleResult();
            if (duplicate > 0) throw new NghiepVuException("Mã tòa nhà đã tồn tại.");
            toa.setMaToaNha(ma);
            toa.setTen(ten);
            if (id == null) s.persist(toa); else s.merge(toa);
            tx.commit();
        } catch (NghiepVuException e) { rollbackQuietly(tx); throw e; }
        catch (RuntimeException e) { rollbackQuietly(tx); throw new NghiepVuException("Không lưu được tòa nhà. Hãy kiểm tra mã tòa và thử lại."); }
    }

    /**
     * Thêm mới hoặc cập nhật tầng thuộc một tòa nhà.
     * Kiểm tra số tầng hợp lệ (0-200) và không trùng số tầng trong cùng tòa.
     */
    public void luuTang(Long id, Long idToa, Integer soTang) {
        if (idToa == null || soTang == null || soTang < 0 || soTang > 200)
            throw new NghiepVuException("Hãy chọn tòa và nhập tầng từ 0 đến 200.");
        Transaction tx = null;
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            tx = s.beginTransaction();
            ToaNha toa = s.find(ToaNha.class, idToa);
            if (toa == null) throw new NghiepVuException("Tòa nhà không tồn tại.");
            Long duplicate = s.createQuery("select count(t.idTang) from Tang t where t.toaNha.idToaNha=:building and t.soTang=:floor and (:id is null or t.idTang<>:id)", Long.class)
                    .setParameter("building", idToa).setParameter("floor", soTang).setParameter("id", id).getSingleResult();
            if (duplicate > 0) throw new NghiepVuException("Tầng này đã có trong tòa được chọn.");
            Tang tang = id == null ? new Tang() : s.find(Tang.class, id);
            if (tang == null) throw new NghiepVuException("Không tìm thấy tầng.");
            tang.setToaNha(toa);
            tang.setSoTang(soTang);
            if (id == null) s.persist(tang); else s.merge(tang);
            tx.commit();
        } catch (NghiepVuException e) { rollbackQuietly(tx); throw e; }
        catch (RuntimeException e) { rollbackQuietly(tx); throw new NghiepVuException("Không lưu được tầng. Hãy kiểm tra tòa nhà và số tầng rồi thử lại."); }
    }

    /**
     * Xóa tầng hoặc tòa nhà theo loại ("tang" hoặc "toa").
     * Chặn xóa nếu tầng vẫn còn phòng hoặc tòa nhà vẫn còn tầng trực thuộc.
     */
    public void xoa(String loai, Long id) {
        if (id == null) throw new NghiepVuException("Thiếu ID khu vực.");
        Transaction tx = null;
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            tx = s.beginTransaction();
            if ("tang".equals(loai)) {
                Tang tang = s.find(Tang.class, id);
                if (tang != null) {
                    Long rooms = s.createQuery("select count(p.id) from Phong p where p.tang.idTang=:id", Long.class).setParameter("id", id).getSingleResult();
                    if (rooms > 0) throw new NghiepVuException("Không thể xóa tầng đang có phòng. Hãy chuyển hoặc xóa phòng trước.");
                    s.remove(tang);
                }
            } else if ("toa".equals(loai)) {
                ToaNha toa = s.find(ToaNha.class, id);
                if (toa != null) {
                    Long floors = s.createQuery("select count(t.idTang) from Tang t where t.toaNha.idToaNha=:id", Long.class).setParameter("id", id).getSingleResult();
                    if (floors > 0) throw new NghiepVuException("Không thể xóa tòa còn tầng. Hãy xóa các tầng trống trước.");
                    s.remove(toa);
                }
            } else throw new NghiepVuException("Loại khu vực không hợp lệ.");
            tx.commit();
        } catch (NghiepVuException e) { rollbackQuietly(tx); throw e; }
        catch (RuntimeException e) { rollbackQuietly(tx); throw new NghiepVuException("Không xóa được khu vực. Có thể khu vực đang được phòng sử dụng."); }
    }

    /** Rollback giao dịch an toàn, tránh che khuất ngoại lệ nghiệp vụ gốc. */
    private void rollbackQuietly(Transaction tx) {
        if (tx == null || !tx.isActive()) return;
        try { tx.rollback(); } catch (RuntimeException ignored) { /* Giữ nguyên thông báo lỗi thao tác cho người dùng. */ }
    }
}
