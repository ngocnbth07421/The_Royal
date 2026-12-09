package repository;

import controller.NghiepVuException;
import entity.DatPhong;
import entity.KhachHang;
import entity.TheThanhVien;
import entity.HangThanhVien;
import entity.ThanhToan;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateConfig;

import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class KhachHangRepository {

    public List<KhachHang> getAll() {
        return search(null, null);
    }

    public List<KhachHang> search(String tuKhoa, String trangThai) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            StringBuilder hql = new StringBuilder(
                    "SELECT k FROM KhachHang k LEFT JOIN FETCH k.nguoiDung nd WHERE 1 = 1");
            if (tuKhoa != null && !tuKhoa.isBlank()) {
                hql.append(" AND (LOWER(k.hoTen) LIKE :kw OR k.soDienThoai LIKE :kw OR LOWER(k.email) LIKE :kw)");
            }
            if (trangThai != null && !trangThai.isBlank()) {
                if ("BI_KHOA".equals(trangThai) || "Bị khóa".equals(trangThai)) {
                    hql.append(" AND (k.trangThai IN (:lockedCode, :lockedLabel) OR nd.trangThai IN (:lockedCode, :lockedLabel))");
                } else if ("HOAT_DONG".equals(trangThai) || "Hoạt động".equals(trangThai)) {
                    hql.append(" AND k.trangThai NOT IN (:lockedCode, :lockedLabel) AND (nd IS NULL OR nd.trangThai IN (:activeCode, :activeLabel))");
                }
            }
            hql.append(" ORDER BY k.thoiGianTao DESC, k.id DESC");

            var q = session.createQuery(hql.toString(), KhachHang.class);
            if (tuKhoa != null && !tuKhoa.isBlank()) {
                q.setParameter("kw", "%" + tuKhoa.trim().toLowerCase() + "%");
            }
            if ("BI_KHOA".equals(trangThai) || "Bị khóa".equals(trangThai)) {
                q.setParameter("lockedCode", "BI_KHOA").setParameter("lockedLabel", "Bị khóa");
            } else if ("HOAT_DONG".equals(trangThai) || "Hoạt động".equals(trangThai)) {
                q.setParameter("lockedCode", "BI_KHOA").setParameter("lockedLabel", "Bị khóa")
                        .setParameter("activeCode", "HOAT_DONG").setParameter("activeLabel", "Hoạt động");
            }
            return q.list();
        }
    }

    public KhachHang getOne(Long id) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            List<KhachHang> list = session.createQuery(
                            "SELECT k FROM KhachHang k LEFT JOIN FETCH k.nguoiDung WHERE k.id = :id", KhachHang.class)
                    .setParameter("id", id)
                    .list();
            return list.isEmpty() ? null : list.get(0);
        }
    }

    public KhachHang findByEmail(String email) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.createQuery("FROM KhachHang WHERE email = :email", KhachHang.class)
                    .setParameter("email", email)
                    .uniqueResult();
        }
    }

    public KhachHang findBySoDienThoai(String soDienThoai) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.createQuery("FROM KhachHang WHERE soDienThoai = :soDienThoai", KhachHang.class)
                    .setParameter("soDienThoai", soDienThoai)
                    .uniqueResult();
        }
    }

    public List<DatPhong> layLichSuDatPhong(Long idKhachHang) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.createQuery(
                            "SELECT DISTINCT d FROM DatPhong d LEFT JOIN FETCH d.chiTiet WHERE d.khachHang.id = :id ORDER BY d.id DESC",
                            DatPhong.class)
                    .setParameter("id", idKhachHang)
                    .list();
        }
    }

    public TheThanhVien layTheThanhVien(Long idKhachHang) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            List<TheThanhVien> rs = session.createQuery(
                            "SELECT t FROM TheThanhVien t LEFT JOIN FETCH t.hangThanhVien WHERE t.khachHang.id = :id",
                            TheThanhVien.class)
                    .setParameter("id", idKhachHang)
                    .list();
            return rs.isEmpty() ? null : rs.get(0);
        }
    }

    /** Returns the tier id for each customer who currently has an active membership card. */
    public Map<Long, Long> layHangHienTaiTheoKhachHang() {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            List<Object[]> rows = session.createQuery("""
                    select t.khachHang.id, h.idHangThanhVien
                    from TheThanhVien t left join t.hangThanhVien h
                    where t.trangThai in ('Hoạt động', 'HOAT_DONG')
                    """, Object[].class).getResultList();
            Map<Long, Long> tiers = new HashMap<>();
            for (Object[] row : rows) {
                if (row[0] instanceof Long customerId) tiers.put(customerId, (Long) row[1]);
            }
            return tiers;
        }
    }

    public TheThanhVien layHoacTaoTheThanhVien(Long idKhachHang) {
        if (idKhachHang == null) return null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            Transaction tx = session.beginTransaction();
            List<TheThanhVien> existing = session.createQuery("""
                    select t from TheThanhVien t left join fetch t.hangThanhVien
                    where t.khachHang.id=:customerId
                    """, TheThanhVien.class).setParameter("customerId", idKhachHang).setMaxResults(1).list();
            if (!existing.isEmpty()) {
                HangThanhVienRepository.capNhatHangTheoNam(session, existing.get(0).getId());
                tx.commit();
                return existing.get(0);
            }
            TheThanhVien card = new TheThanhVien();
            card.setKhachHang(session.getReference(KhachHang.class, idKhachHang));
            card.setMaQr(java.util.UUID.randomUUID().toString().replace("-", "").toUpperCase(java.util.Locale.ROOT));
            card.setTrangThai(TheThanhVien.HOAT_DONG);
            card.setSoDu(java.math.BigDecimal.ZERO);
            card.setKichHoatLuc(java.time.LocalDateTime.now());
            session.persist(card);
            HangThanhVienRepository.capNhatHangTheoNam(session, card.getId());
            tx.commit();
            return card;
        }
    }

    public TheThanhVien taoTheThanhVien(Long idKhachHang) {
        if (idKhachHang == null) throw new NghiepVuException("Thiếu ID khách hàng.");
        Transaction tx = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            tx = session.beginTransaction();
            KhachHang customer = session.get(KhachHang.class, idKhachHang);
            if (customer == null) throw new NghiepVuException("Không tìm thấy khách hàng.");
            TheThanhVien existing = session.createQuery("from TheThanhVien t where t.khachHang.id=:id", TheThanhVien.class)
                    .setParameter("id", idKhachHang).setMaxResults(1).uniqueResult();
            if (existing != null) throw new NghiepVuException("Khách hàng đã có thẻ thành viên.");
            TheThanhVien card = new TheThanhVien();
            card.setKhachHang(customer);
            card.setMaQr(java.util.UUID.randomUUID().toString().replace("-", "").toUpperCase(java.util.Locale.ROOT));
            card.setTrangThai(TheThanhVien.HOAT_DONG);
            card.setSoDu(java.math.BigDecimal.ZERO);
            card.setKichHoatLuc(java.time.LocalDateTime.now());
            session.persist(card);
            tx.commit();
            return card;
        } catch (NghiepVuException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw new RuntimeException("Không thể tạo thẻ thành viên.", e);
        }
    }

    /** status=LOCK locks an active card; status=ACTIVATE reopens only a temporary lock. */
    public void capNhatTrangThaiThe(Long idKhachHang, String action) {
        if (idKhachHang == null) throw new NghiepVuException("Thiếu ID khách hàng.");
        Transaction tx = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            tx = session.beginTransaction();
            TheThanhVien card = session.createQuery("from TheThanhVien t where t.khachHang.id=:id", TheThanhVien.class)
                    .setParameter("id", idKhachHang).setLockMode(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
                    .setMaxResults(1).uniqueResult();
            if (card == null) throw new NghiepVuException("Khách hàng chưa có thẻ thành viên.");
            if ("LOCK".equals(action)) {
                if (!TheThanhVien.HOAT_DONG.equals(card.getTrangThai()) && !"HOAT_DONG".equalsIgnoreCase(card.getTrangThai()))
                    throw new NghiepVuException("Thẻ hiện không ở trạng thái hoạt động.");
                card.setTrangThai(TheThanhVien.NGUNG_HOAT_DONG);
                card.setDongTheLuc(null); // null distinguishes temporary lock from canceled/refunded card
            } else if ("ACTIVATE".equals(action)) {
                if (!TheThanhVien.NGUNG_HOAT_DONG.equals(card.getTrangThai()) || card.getDongTheLuc() != null)
                    throw new NghiepVuException("Chỉ có thể kích hoạt lại thẻ đang tạm khóa; thẻ đã hủy không thể mở lại.");
                card.setTrangThai(TheThanhVien.HOAT_DONG);
                card.setKichHoatLuc(java.time.LocalDateTime.now());
            } else {
                throw new NghiepVuException("Thao tác trạng thái thẻ không hợp lệ.");
            }
            tx.commit();
        } catch (NghiepVuException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw new RuntimeException("Không thể cập nhật trạng thái thẻ.", e);
        }
    }

    /** Hủy thẻ và chi trả số dư tại quầy; chỉ được gọi sau khi quản lý xác nhận. */
    public java.math.BigDecimal huyTheVaHoanSoDuBangTienMat(Long idKhachHang) {
        Transaction tx = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            tx = session.beginTransaction();
            TheThanhVien card = session.createQuery("from TheThanhVien t where t.khachHang.id=:customer", TheThanhVien.class)
                    .setParameter("customer", idKhachHang).setLockMode(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
                    .setMaxResults(1).uniqueResult();
            if (card == null) throw new NghiepVuException("Khách hàng chưa có thẻ thành viên.");
            if (!TheThanhVien.HOAT_DONG.equals(card.getTrangThai())) throw new NghiepVuException("Thẻ này đã được đóng trước đó.");
            java.math.BigDecimal payout = card.getSoDu() == null ? java.math.BigDecimal.ZERO : card.getSoDu();
            if (payout.signum() > 0) {
                ThanhToan transaction = new ThanhToan();
                transaction.setTheThanhVien(card);
                transaction.setPhuongThucThanhToan("Tiền mặt");
                transaction.setTienThanhToan(payout);
                transaction.setTrangThai("Đã hoàn");
                transaction.setThoiGianThanhToan(java.time.LocalDateTime.now());
                session.persist(transaction);
                card.setSoDu(java.math.BigDecimal.ZERO);
            }
            card.setTrangThai(TheThanhVien.NGUNG_HOAT_DONG);
            card.setDongTheLuc(java.time.LocalDateTime.now());
            tx.commit();
            return payout;
        } catch (NghiepVuException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw new RuntimeException("Không thể đóng thẻ thành viên.", e);
        }
    }

    public void add(KhachHang kh) {
        chuanHoaVaKiemTraKhachMoi(kh);
        Transaction transaction = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            transaction = session.beginTransaction();
            if (kh.getSoDienThoai() != null && session.createQuery(
                            "select count(k.id) from KhachHang k where k.soDienThoai = :phone", Long.class)
                    .setParameter("phone", kh.getSoDienThoai()).getSingleResult() > 0)
                throw new NghiepVuException("Số điện thoại này đã được sử dụng cho khách hàng khác.");
            if (kh.getEmail() != null && session.createQuery(
                            "select count(k.id) from KhachHang k where lower(k.email) = :email", Long.class)
                    .setParameter("email", kh.getEmail().toLowerCase(java.util.Locale.ROOT)).getSingleResult() > 0)
                throw new NghiepVuException("Email này đã được sử dụng cho khách hàng khác.");
            if (kh.getThoiGianTao() == null) kh.setThoiGianTao(java.time.LocalDateTime.now());
            session.persist(kh);
            session.flush();
            taoTheHoiVienMacDinh(session, kh);
            transaction.commit();
        } catch (NghiepVuException e) {
            rollbackSafely(transaction, e);
            throw e;
        } catch (RuntimeException e) {
            rollbackSafely(transaction, e);
            throw new RuntimeException("Lỗi thêm khách hàng", e);
        }
    }

    /** Mỗi hồ sơ khách mới có sẵn một thẻ chưa xếp hạng, số dư bằng 0. */
    private void taoTheHoiVienMacDinh(Session session, KhachHang customer) {
        TheThanhVien card = new TheThanhVien();
        card.setKhachHang(customer);
        card.setMaQr(java.util.UUID.randomUUID().toString().replace("-", "").toUpperCase(java.util.Locale.ROOT));
        card.setTrangThai(TheThanhVien.HOAT_DONG);
        card.setSoDu(java.math.BigDecimal.ZERO);
        card.setKichHoatLuc(java.time.LocalDateTime.now());
        session.persist(card);
    }

    private void chuanHoaVaKiemTraKhachMoi(KhachHang kh) {
        if (kh.getHoTen() == null || kh.getHoTen().isBlank())
            throw new NghiepVuException("Họ tên khách hàng không được để trống.");
        if (kh.getHoTen().trim().length() > 150)
            throw new NghiepVuException("Họ tên khách hàng tối đa 150 ký tự.");
        kh.setHoTen(kh.getHoTen().trim());
        if (kh.getSoDienThoai() == null || kh.getSoDienThoai().isBlank())
            throw new NghiepVuException("Vui lòng nhập số điện thoại khách hàng.");
        String phone = kh.getSoDienThoai().trim();
        if (phone.length() > 20) throw new NghiepVuException("Số điện thoại tối đa 20 ký tự.");
        kh.setSoDienThoai(phone);
        if (kh.getEmail() == null || kh.getEmail().isBlank())
            throw new NghiepVuException("Vui lòng nhập email khách hàng.");
        String email = kh.getEmail().trim().toLowerCase(java.util.Locale.ROOT);
        if (email.length() > 150) throw new NghiepVuException("Email tối đa 150 ký tự.");
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
            throw new NghiepVuException("Email khách hàng không đúng định dạng.");
        kh.setEmail(email);
    }

    private void rollbackSafely(Transaction transaction, RuntimeException original) {
        if (transaction == null) return;
        try {
            if (transaction.isActive()) transaction.rollback();
        } catch (RuntimeException rollbackError) {
            original.addSuppressed(rollbackError);
        }
    }

    public void update(KhachHang kh) {
        if (kh.getHoTen() == null || kh.getHoTen().isBlank()) {
            throw new NghiepVuException("Họ tên khách hàng không được để trống.");
        }
        Transaction transaction = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            transaction = session.beginTransaction();
            KhachHang khCu = session.find(KhachHang.class, kh.getId());
            if (khCu == null) {
                throw new NghiepVuException("Không tìm thấy khách hàng ID: " + kh.getId());
            }
            khCu.setHoTen(kh.getHoTen());
            khCu.setSoDienThoai(kh.getSoDienThoai());
            khCu.setEmail(kh.getEmail());
            if (kh.getTrangThai() != null && !kh.getTrangThai().isBlank()) khCu.setTrangThai(kh.getTrangThai());
            if (khCu.getNguoiDung() != null) session.merge(khCu.getNguoiDung());
            session.merge(khCu);
            transaction.commit();
        } catch (NghiepVuException e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw e;
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw new RuntimeException("Lỗi cập nhật khách hàng", e);
        }
    }

    public void capNhatTrangThai(Long id, String status) {
        if (id == null || !("HOAT_DONG".equals(status) || "BI_KHOA".equals(status)))
            throw new NghiepVuException("Trạng thái khách hàng không hợp lệ.");
        Transaction transaction = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            transaction = session.beginTransaction();
            KhachHang customer = session.find(KhachHang.class, id, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
            if (customer == null) throw new NghiepVuException("Không tìm thấy khách hàng.");
            customer.setTrangThai(status);
            // Khóa tài khoản khách hàng không đồng nghĩa hủy thẻ hoặc tịch thu số dư.
            transaction.commit();
        } catch (NghiepVuException e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw e;
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw new NghiepVuException("Không thể cập nhật trạng thái khách hàng.");
        }
    }
}
