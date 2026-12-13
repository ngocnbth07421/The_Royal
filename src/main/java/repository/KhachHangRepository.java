package repository;

import controller.NghiepVuException;
import entity.DatPhong;
import entity.KhachHang;
import entity.TheThanhVien;
import entity.HangThanhVien;
import entity.NguoiDung;
import entity.VaiTro;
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
        return search(tuKhoa, trangThai, null);
    }

    public List<KhachHang> search(String tuKhoa, String trangThai, String hangFilter) {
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
            Long idHang = null;
            if (hangFilter != null && !hangFilter.isBlank()) {
                if ("NONE".equals(hangFilter)) {
                    hql.append(" AND NOT EXISTS (SELECT tv.id FROM TheThanhVien tv WHERE tv.khachHang.id = k.id AND tv.trangThai IN :activeCardStatuses AND tv.hangThanhVien IS NOT NULL)");
                } else {
                    try {
                        idHang = Long.valueOf(hangFilter.trim());
                        hql.append(" AND EXISTS (SELECT tv.id FROM TheThanhVien tv WHERE tv.khachHang.id = k.id AND tv.trangThai IN :activeCardStatuses AND tv.hangThanhVien.idHangThanhVien = :idHang)");
                    } catch (NumberFormatException ignored) { }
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
            if ("NONE".equals(hangFilter) || idHang != null) {
                q.setParameter("activeCardStatuses", List.of("Hoạt động", "HOAT_DONG"));
            }
            if (idHang != null) {
                q.setParameter("idHang", idHang);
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

    public Map<Long, String> layTenHangHienTaiTheoKhachHang() {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            List<Object[]> rows = session.createQuery("""
                    select t.khachHang.id, h.tenHangThanhVien
                    from TheThanhVien t left join t.hangThanhVien h
                    where t.trangThai in :activeStatuses
                    """, Object[].class)
                    .setParameter("activeStatuses", List.of("Hoạt động", "HOAT_DONG"))
                    .getResultList();
            Map<Long, String> tiers = new HashMap<>();
            for (Object[] row : rows) {
                if (row[0] instanceof Long customerId && row[1] instanceof String tierName) {
                    tiers.put(customerId, tierName);
                }
            }
            return tiers;
        }
    }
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
        add(kh, null);
    }

    /** Adds a customer, optionally setting the password only on a newly generated account. */
    public void add(KhachHang kh, String matKhauMacDinhTaiKhoanMoi) {
        chuanHoaVaKiemTraKhachMoi(kh);
        Transaction transaction = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            transaction = session.beginTransaction();
            if (kh.getSoDienThoai() != null && session.createQuery(
                            "select count(k.id) from KhachHang k where k.soDienThoai = :phone", Long.class)
                    .setParameter("phone", kh.getSoDienThoai()).getSingleResult() > 0)
                throw new NghiepVuException("Số điện thoại này đã được sử dụng cho khách hàng khác.");
            if (kh.getSoDienThoai() != null && session.createQuery(
                            "select count(nv.idNhanVien) from NhanVien nv where nv.soDienThoai = :phone", Long.class)
                    .setParameter("phone", kh.getSoDienThoai()).getSingleResult() > 0)
                throw new NghiepVuException("Số điện thoại này đã được sử dụng cho nhân viên.");
            if (kh.getEmail() != null && session.createQuery(
                            "select count(k.id) from KhachHang k where lower(k.email) = :email", Long.class)
                    .setParameter("email", kh.getEmail().toLowerCase(java.util.Locale.ROOT)).getSingleResult() > 0)
                throw new NghiepVuException("Email này đã được sử dụng cho khách hàng khác.");
            boolean canSetDefaultPassword = matKhauMacDinhTaiKhoanMoi != null
                    && kh.getNguoiDung() == null
                    && timTaiKhoanKhachHangChuaLienKet(session, kh.getEmail()) == null;
            ganHoacTaoTaiKhoanKhachHang(session, kh);
            if (kh.getNguoiDung() == null)
                throw new NghiepVuException("Không thể tạo hồ sơ khách hàng khi chưa có tài khoản người dùng.");
            if (canSetDefaultPassword) kh.getNguoiDung().setMatKhau(matKhauMacDinhTaiKhoanMoi);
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

    /** Creates the customer login and profile atomically during self-registration. */
    public void dangKyKhachHang(KhachHang customer, NguoiDung account) {
        chuanHoaVaKiemTraKhachMoi(customer);
        if (account == null || account.getEmail() == null || account.getEmail().isBlank())
            throw new NghiepVuException("Thiếu thông tin tài khoản khách hàng.");
        String email = account.getEmail().trim().toLowerCase(java.util.Locale.ROOT);
        if (!email.equals(customer.getEmail()))
            throw new NghiepVuException("Email tài khoản và email hồ sơ khách hàng phải trùng nhau.");
        account.setEmail(email);
        Transaction tx = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            tx = session.beginTransaction();
            if (session.createQuery("select count(k.id) from KhachHang k where k.soDienThoai=:phone", Long.class)
                    .setParameter("phone", customer.getSoDienThoai()).getSingleResult() > 0)
                throw new NghiepVuException("Số điện thoại này đã được sử dụng cho khách hàng khác.");
            if (session.createQuery("select count(nv.idNhanVien) from NhanVien nv where nv.soDienThoai=:phone", Long.class)
                    .setParameter("phone", customer.getSoDienThoai()).getSingleResult() > 0)
                throw new NghiepVuException("Số điện thoại này đã được sử dụng cho nhân viên.");
            if (session.createQuery("select count(k.id) from KhachHang k where lower(k.email)=:email", Long.class)
                    .setParameter("email", email).getSingleResult() > 0)
                throw new NghiepVuException("Email này đã được sử dụng cho hồ sơ khách hàng khác.");
            if (session.createQuery("select count(nd.idNguoiDung) from NguoiDung nd where lower(nd.email)=:email", Long.class)
                    .setParameter("email", email).getSingleResult() > 0)
                throw new NghiepVuException("Email này đã được đăng ký tài khoản.");
            VaiTro customerRole = session.createQuery("from VaiTro v where v.maVaiTro='KHACH_HANG'", VaiTro.class)
                    .setMaxResults(1).uniqueResult();
            if (customerRole == null) throw new NghiepVuException("Hệ thống chưa cấu hình vai trò khách hàng.");

            account.setVaiTro(customerRole);
            if (account.getTrangThai() == null || account.getTrangThai().isBlank()) account.setTrangThai("HOAT_DONG");
            customer.setNguoiDung(account);
            if (customer.getThoiGianTao() == null) customer.setThoiGianTao(java.time.LocalDateTime.now());
            session.persist(account);
            session.persist(customer);
            session.flush();
            taoTheHoiVienMacDinh(session, customer);
            tx.commit();
        } catch (NghiepVuException e) {
            rollbackSafely(tx, e);
            throw e;
        } catch (RuntimeException e) {
            rollbackSafely(tx, e);
            throw new RuntimeException("Không thể tạo tài khoản và hồ sơ khách hàng.", e);
        }
    }

    /** Backfills only an exact, unique email match to an unused KHACH_HANG account. */
    public int boSungTaiKhoanKhachHangTheoEmail() {
        Transaction tx = null;
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            tx = session.beginTransaction();
            List<KhachHang> customers = session.createQuery(
                    "select k from KhachHang k where k.nguoiDung is null and k.email is not null", KhachHang.class).list();
            int linked = 0;
            for (KhachHang customer : customers) {
                NguoiDung account = timTaiKhoanKhachHangChuaLienKet(session, customer.getEmail());
                if (account == null) continue;
                Long duplicateCustomerEmail = session.createQuery(
                                "select count(k.id) from KhachHang k where lower(k.email)=:email", Long.class)
                        .setParameter("email", customer.getEmail().trim().toLowerCase(java.util.Locale.ROOT)).getSingleResult();
                if (duplicateCustomerEmail != 1) continue;
                customer.setNguoiDung(account);
                linked++;
            }
            tx.commit();
            return linked;
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }

    /** Ensures every newly created guest profile is linked to a unique customer login account. */
    public static void ganHoacTaoTaiKhoanKhachHang(Session session, KhachHang customer) {
        if (customer == null || customer.getNguoiDung() != null) return;
        String email = customer.getEmail() == null ? "" : customer.getEmail().trim().toLowerCase(java.util.Locale.ROOT);
        if (email.isBlank()) throw new NghiepVuException("Cần email để tạo tài khoản cho khách hàng.");

        NguoiDung account = timTaiKhoanKhachHangChuaLienKet(session, email);
        if (account != null) {
            customer.setNguoiDung(account);
            return;
        }

        Long emailExists = session.createQuery("select count(nd.idNguoiDung) from NguoiDung nd where lower(nd.email)=:email", Long.class)
                .setParameter("email", email).getSingleResult();
        if (emailExists > 0) throw new NghiepVuException("Email đã được sử dụng cho một tài khoản khác.");

        VaiTro customerRole = session.createQuery("from VaiTro v where v.maVaiTro='KHACH_HANG'", VaiTro.class)
                .setMaxResults(1).uniqueResult();
        if (customerRole == null) throw new NghiepVuException("Hệ thống chưa cấu hình vai trò khách hàng.");

        NguoiDung newAccount = new NguoiDung();
        newAccount.setEmail(email);
        // Tạo mật khẩu ngẫu nhiên để khách đặt tại quầy có thể thiết lập mật khẩu qua luồng quên mật khẩu.
        newAccount.setMatKhau(java.util.UUID.randomUUID().toString());
        newAccount.setVaiTro(customerRole);
        newAccount.setTrangThai("HOAT_DONG");
        session.persist(newAccount);
        customer.setEmail(email);
        customer.setNguoiDung(newAccount);
    }

    private static NguoiDung timTaiKhoanKhachHangChuaLienKet(Session session, String email) {
        if (email == null || email.isBlank()) return null;
        List<NguoiDung> accounts = session.createQuery("""
                        select nd from NguoiDung nd join fetch nd.vaiTro vt
                        where lower(nd.email)=:email and vt.maVaiTro='KHACH_HANG'
                          and nd.nhanVien is null
                          and not exists (select k.id from KhachHang k where k.nguoiDung.idNguoiDung=nd.idNguoiDung)
                        """, NguoiDung.class)
                .setParameter("email", email.trim().toLowerCase(java.util.Locale.ROOT))
                .setMaxResults(2).list();
        return accounts.size() == 1 ? accounts.get(0) : null;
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
            if (khCu.getNguoiDung() == null && khCu.getSoDienThoai() != null && !khCu.getSoDienThoai().isBlank()) {
                Long duplicateCustomerPhone = session.createQuery(
                                "select count(k.id) from KhachHang k where k.soDienThoai=:phone and k.id<>:id", Long.class)
                        .setParameter("phone", khCu.getSoDienThoai().trim()).setParameter("id", khCu.getId()).getSingleResult();
                Long duplicateStaffPhone = session.createQuery(
                                "select count(nv.idNhanVien) from NhanVien nv where nv.soDienThoai=:phone", Long.class)
                        .setParameter("phone", khCu.getSoDienThoai().trim()).getSingleResult();
                if (duplicateCustomerPhone + duplicateStaffPhone > 0)
                    throw new NghiepVuException("Số điện thoại này đã được sử dụng; không thể tạo tài khoản khách hàng.");
            }
            ganHoacTaoTaiKhoanKhachHang(session, khCu);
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
