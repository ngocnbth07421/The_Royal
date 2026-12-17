package repository;

import controller.NghiepVuException;
import entity.DatPhong;
import entity.ThanhToan;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateConfig;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository quản lý giao dịch thanh toán ({@link ThanhToan}):
 * tra cứu/lọc giao dịch, thu tiền cọc tiền mặt tại quầy, khởi tạo và xác nhận callback VNPay,
 * hết hạn giao dịch chờ quá 15 phút và luôn đồng bộ số liệu tài chính về {@link DatPhong}.
 */
public class ThanhToanRepository {
    private Session getSession() {
        return HibernateConfig.getFACTORY().openSession();
    }

    /** Lấy toàn bộ danh sách giao dịch thanh toán, mới nhất trước. */
    public List<ThanhToan> findAll() {
        return search(null, null, null);
    }

    /** Tìm kiếm giao dịch thanh toán theo từ khóa, phương thức và trạng thái. */
    public List<ThanhToan> search(String tuKhoa, String phuongThuc, String trangThai) {
        return search(tuKhoa, phuongThuc, trangThai, null, null);
    }

    /**
     * Tìm kiếm giao dịch thanh toán theo nhiều tiêu chí: từ khóa (mã đơn, khách hàng, thẻ thành viên/QR),
     * phương thức thanh toán, trạng thái, mã thẻ/QR và mã đơn đặt phòng.
     */
    public List<ThanhToan> search(String tuKhoa, String phuongThuc, String trangThai,
                                  String idTheOrQr, Long idDatPhong) {
        try (Session session = getSession()) {
            StringBuilder hql = new StringBuilder(
                    "SELECT tt FROM ThanhToan tt LEFT JOIN FETCH tt.datPhong dp LEFT JOIN FETCH dp.khachHang kh WHERE 1 = 1");
            Long keywordId = parseLong(tuKhoa);
            if (tuKhoa != null && !tuKhoa.isBlank()) {
                hql.append(" AND (LOWER(dp.maDatPhong) LIKE :kw OR LOWER(kh.hoTen) LIKE :kw OR LOWER(kh.email) LIKE :kw OR kh.soDienThoai LIKE :kw");
                if (keywordId != null) hql.append(" OR dp.id = :keywordId");
                hql.append(" OR EXISTS (SELECT card.id FROM TheThanhVien card JOIN card.khachHang owner WHERE (LOWER(card.maQr) LIKE :kw");
                if (keywordId != null) hql.append(" OR card.id = :keywordId");
                hql.append(") AND owner.id = kh.id)");
                hql.append(")");
            }
            if (phuongThuc != null && !phuongThuc.isBlank()) {
                hql.append(" AND tt.phuongThucThanhToan = :pt");
            }
            if (trangThai != null && !trangThai.isBlank()) {
                hql.append(" AND tt.trangThai = :tt");
            }
            Long memberId = parseLong(idTheOrQr);
            if (idTheOrQr != null && !idTheOrQr.isBlank()) {
                hql.append(" AND EXISTS (SELECT card.id FROM TheThanhVien card WHERE card.khachHang.id = kh.id AND (");
                if (memberId != null) hql.append("card.id = :memberId OR ");
                hql.append("LOWER(card.maQr) LIKE :cardKw))");
            }
            if (idDatPhong != null) hql.append(" AND dp.id = :bookingId");
            hql.append(" ORDER BY tt.thoiGianThanhToan DESC, tt.id DESC");
            var q = session.createQuery(hql.toString(), ThanhToan.class);
            if (tuKhoa != null && !tuKhoa.isBlank()) {
                q.setParameter("kw", "%" + tuKhoa.trim().toLowerCase() + "%");
                if (keywordId != null) q.setParameter("keywordId", keywordId);
            }
            if (phuongThuc != null && !phuongThuc.isBlank()) {
                q.setParameter("pt", phuongThuc);
            }
            if (trangThai != null && !trangThai.isBlank()) {
                q.setParameter("tt", trangThai);
            }
            if (idTheOrQr != null && !idTheOrQr.isBlank()) {
                if (memberId != null) q.setParameter("memberId", memberId);
                q.setParameter("cardKw", "%" + idTheOrQr.trim().toLowerCase(java.util.Locale.ROOT) + "%");
            }
            if (idDatPhong != null) q.setParameter("bookingId", idDatPhong);
            return q.list();
        }
    }

    /** Chuyển chuỗi sang số nguyên {@link Long} an toàn để hỗ trợ tìm kiếm theo ID, trả về null nếu không phải số. */
    private Long parseLong(String value) {
        if (value == null || value.isBlank()) return null;
        try { return Long.valueOf(value.trim()); } catch (NumberFormatException ignored) { return null; }
    }

    /** Tìm chi tiết một giao dịch thanh toán theo mã, nạp sẵn đơn đặt phòng và khách hàng. */
    public ThanhToan findById(Long id) {
        try (Session session = getSession()) {
            List<ThanhToan> rs = session.createQuery(
                            "SELECT tt FROM ThanhToan tt LEFT JOIN FETCH tt.datPhong dp LEFT JOIN FETCH dp.khachHang WHERE tt.id = :id",
                            ThanhToan.class)
                    .setParameter("id", id)
                    .list();
            return rs.isEmpty() ? null : rs.get(0);
        }
    }

    /** Lấy danh sách giao dịch thanh toán của một đơn đặt phòng (trả về rỗng nếu id null). */
    public List<ThanhToan> layTheoDatPhong(Long idDatPhong) {
        if (idDatPhong == null) return List.of();
        try (Session session = getSession()) {
            return session.createQuery("""
                            SELECT tt FROM ThanhToan tt
                            WHERE tt.datPhong.id=:id
                            ORDER BY tt.thoiGianThanhToan DESC, tt.id DESC
                            """, ThanhToan.class)
                    .setParameter("id", idDatPhong).getResultList();
        }
    }

    /** Lấy danh sách giao dịch thanh toán theo mã đơn đặt phòng, mới nhất trước. */
    public List<ThanhToan> findByBookingId(Long bookingId) {
        try (Session session = getSession()) {
            return session.createQuery("""
                    select tt from ThanhToan tt
                    where tt.datPhong.id = :bookingId
                    order by tt.thoiGianThanhToan desc, tt.id desc
                    """, ThanhToan.class).setParameter("bookingId", bookingId).list();
        }
    }

    /** Đồng bộ tổng tiền, tiền cọc và số dư còn phải thu trên đơn đặt phòng. */
    private void dongBoTienThanhToanDatPhong(Session session, Long idDatPhong) {
        TaiChinhDatPhong.dongBo(session, idDatPhong);
    }

    /**
     * Ghi nhận nhân viên đã thu toàn bộ phần tiền cọc còn thiếu bằng tiền mặt tại quầy;
     * khóa bi quan đơn đặt phòng và chặn thu tiền mặt nếu đang có giao dịch VNPay chờ kết quả trong 15 phút gần nhất.
     */
    public BigDecimal thuTienCocTienMat(Long idDatPhong) {
        if (idDatPhong == null) throw new NghiepVuException("Thiếu mã đơn đặt phòng.");
        new DatPhongRepository().giaiPhongDatChoHetHan();
        Transaction tx = null;
        try (Session session = getSession()) {
            tx = session.beginTransaction();
            DatPhong booking = session.find(DatPhong.class, idDatPhong,
                    jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
            if (booking == null) throw new NghiepVuException("Không tìm thấy đơn đặt phòng.");
            if (!DatPhong.CHUA_XAC_NHAN.equals(booking.getTrangThai())
                    && !DatPhong.DA_XAC_NHAN.equals(booking.getTrangThai()))
                throw new NghiepVuException("Chỉ thu tiền cọc cho đơn chưa xác nhận hoặc đã xác nhận.");
            kiemTraHanThanhToan(session, booking);

            TaiChinhDatPhong.dongBo(session, idDatPhong);
            BigDecimal due = booking.getTienCocYeuCau()
                    .subtract(booking.getTienCoc() == null ? BigDecimal.ZERO : booking.getTienCoc()).max(BigDecimal.ZERO);
            if (due.signum() <= 0) throw new NghiepVuException("Đơn đã thanh toán đủ tiền cọc.");

            Long pendingVnPay = session.createQuery("""
                            select count(t.id) from ThanhToan t
                            where t.datPhong.id = :id and t.phuongThucThanhToan in ('VNPay', 'VNPAY')
                              and t.trangThai in :pendingStatuses
                              and t.thoiGianThanhToan >= :cutoff
                            """, Long.class)
                    .setParameter("pendingStatuses", List.of("Chờ xử lý", "CHO_XU_LY"))
                    .setParameter("id", idDatPhong)
                    .setParameter("cutoff", LocalDateTime.now().minusMinutes(15)).getSingleResult();
            if (pendingVnPay > 0)
                throw new NghiepVuException("Đơn đang có giao dịch VNPay chờ kết quả. Hãy chờ giao dịch hoàn tất hoặc hết hạn trước khi thu tiền mặt.");

            ThanhToan receipt = new ThanhToan();
            receipt.setDatPhong(booking);
            receipt.setPhuongThucThanhToan("Tiền mặt");
            receipt.setTienThanhToan(due.setScale(0, java.math.RoundingMode.HALF_UP));
            receipt.setTrangThai("Thành công");
            receipt.setThoiGianThanhToan(LocalDateTime.now());
            session.persist(receipt);
            session.flush();
            dongBoTienThanhToanDatPhong(session, idDatPhong);
            tx.commit();
            return due;
        } catch (NghiepVuException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw new RuntimeException("Không thể ghi nhận tiền cọc tiền mặt.", e);
        }
    }

    /** Kiểm tra đơn chưa xác nhận còn trong thời hạn thanh toán 30 phút kể từ lúc đặt phòng hay không. */
    private void kiemTraHanThanhToan(Session session, DatPhong booking) {
        if (booking == null || !DatPhong.CHUA_XAC_NHAN.equals(booking.getTrangThai())) return;
        LocalDateTime createdAt = session.createQuery(
                        "select min(l.thoiGianDatPhong) from LichSuDatPhong l where l.datPhong.id = :id", LocalDateTime.class)
                .setParameter("id", booking.getId()).uniqueResult();
        if (createdAt != null && !createdAt.plusMinutes(30).isAfter(LocalDateTime.now()))
            throw new NghiepVuException("Đơn đã quá hạn thanh toán 30 phút và không thể nhận thêm thanh toán.");
    }

    /**
     * Tạo một giao dịch VNPay ở trạng thái "Chờ xử lý" cho phần tiền cọc còn thiếu trước khi chuyển khách sang cổng thanh toán;
     * khóa bi quan đơn đặt phòng, chặn tạo trùng nếu đã có phiên VNPay trong 15 phút và tự đánh dấu thất bại các phiên quá 15 phút.
     */
    public Long taoGiaoDichChoVnPay(Long idDatPhong) {
        if (idDatPhong == null) throw new NghiepVuException("Thiếu mã đơn đặt phòng.");
        new repository.DatPhongRepository().giaiPhongDatChoHetHan();
        Transaction tx = null;
        try (Session session = getSession()) {
            tx = session.beginTransaction();
            DatPhong dp = session.find(DatPhong.class, idDatPhong, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
            if (dp == null) throw new NghiepVuException("Không tìm thấy đơn đặt phòng.");
            if (DatPhong.DA_HUY.equals(dp.getTrangThai()) || DatPhong.KHONG_DEN.equals(dp.getTrangThai())
                    || DatPhong.KHONG_THANH_CONG.equals(dp.getTrangThai())) {
                throw new NghiepVuException("Đơn này không còn đủ điều kiện thanh toán.");
            }
            if (!DatPhong.CHUA_XAC_NHAN.equals(dp.getTrangThai()) && !DatPhong.DA_XAC_NHAN.equals(dp.getTrangThai()))
                throw new NghiepVuException("Đơn chưa ở trạng thái chờ thanh toán.");

            LocalDateTime now = LocalDateTime.now();
            LocalDateTime bookingCreated = session.createQuery(
                            "select min(l.thoiGianDatPhong) from LichSuDatPhong l where l.datPhong.id = :id", LocalDateTime.class)
                    .setParameter("id", idDatPhong).uniqueResult();
            if (DatPhong.CHUA_XAC_NHAN.equals(dp.getTrangThai()) && bookingCreated != null
                    && !bookingCreated.plusMinutes(30).isAfter(now))
                throw new NghiepVuException("Thời hạn thanh toán 30 phút của đơn đã hết.");

            TaiChinhDatPhong.dongBo(session, idDatPhong);
            BigDecimal daThu = dp.getTienCoc() == null ? BigDecimal.ZERO : dp.getTienCoc();
            BigDecimal conThieu = dp.getTienCocYeuCau().subtract(daThu).max(BigDecimal.ZERO);
            if (conThieu.signum() <= 0) throw new NghiepVuException("Đơn đã thanh toán đủ tiền cọc.");

            Long dangCho = session.createQuery("""
                            SELECT COUNT(tt.id) FROM ThanhToan tt
                            WHERE tt.datPhong.id = :id AND tt.phuongThucThanhToan IN ('VNPay', 'VNPAY')
                              AND tt.trangThai IN :pendingStatuses
                              AND tt.thoiGianThanhToan >= :cutoff
                            """, Long.class)
                    .setParameter("pendingStatuses", List.of("Chờ xử lý", "CHO_XU_LY"))
                    .setParameter("id", idDatPhong).setParameter("cutoff", now.minusMinutes(15)).getSingleResult();
            if (dangCho > 0) throw new NghiepVuException("Đơn đang có giao dịch VNPay chờ xử lý. Vui lòng hoàn tất hoặc đợi giao dịch hết hạn rồi thử lại.");

            // Đánh dấu thất bại các giao dịch VNPay chờ xử lý đã quá hạn 15 phút trước khi tạo giao dịch mới
            session.createQuery("""
                            UPDATE ThanhToan tt SET tt.trangThai = :failedStatus
                            WHERE tt.datPhong.id = :id AND tt.phuongThucThanhToan IN ('VNPay', 'VNPAY')
                              AND tt.trangThai IN :pendingStatuses
                              AND tt.thoiGianThanhToan < :cutoff
                            """)
                    .setParameter("failedStatus", "Thất bại")
                    .setParameter("pendingStatuses", List.of("Chờ xử lý", "CHO_XU_LY"))
                    .setParameter("id", idDatPhong).setParameter("cutoff", now.minusMinutes(15)).executeUpdate();

            ThanhToan tt = new ThanhToan();
            tt.setDatPhong(dp);
            tt.setPhuongThucThanhToan("VNPay");
            tt.setTienThanhToan(conThieu.setScale(0, java.math.RoundingMode.HALF_UP));
            tt.setTrangThai("Chờ xử lý");
            tt.setThoiGianThanhToan(now);
            session.persist(tt);
            session.flush();
            Long idThanhToan = tt.getId();
            tx.commit();
            return idThanhToan;
        } catch (NghiepVuException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw new RuntimeException("Không thể tạo giao dịch VNPay.", e);
        }
    }

    /**
     * Xử lý kết quả callback/IPN từ VNPay theo cơ chế idempotent với khóa bi quan:
     * đối chiếu số tiền (đơn vị VNPay = VND * 100), kiểm tra khung 15 phút của phiên VNPay và hạn 30 phút của đơn,
     * chỉ cập nhật một lần và đồng bộ lại tài chính đơn đặt phòng khi thành công.
     */
    public boolean capNhatKetQuaVnPay(Long idThanhToan, String amountVnp, boolean thanhCong,
                                      LocalDateTime thoiGianThanhToan) {
        if (idThanhToan == null || amountVnp == null) return false;
        Transaction tx = null;
        try (Session session = getSession()) {
            tx = session.beginTransaction();
            ThanhToan tt = session.find(ThanhToan.class, idThanhToan, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
            if (tt == null || tt.getTienThanhToan() == null
                    || !"vnpay".equalsIgnoreCase(tt.getPhuongThucThanhToan())) {
                tx.rollback();
                return false;
            }
            BigInteger expectedAmount = tt.getTienThanhToan().multiply(BigDecimal.valueOf(100)).toBigIntegerExact();
            if (!expectedAmount.toString().equals(amountVnp)) {
                tx.rollback();
                return false;
            }

            String target = thanhCong ? "Thành công" : "Thất bại";
            String current = tt.getTrangThai();
            if (target.equalsIgnoreCase(current)
                    || (thanhCong && "THANH_CONG".equalsIgnoreCase(current))
                    || (!thanhCong && "THAT_BAI".equalsIgnoreCase(current))) {
                tx.commit();
                return true;
            }
            if (!"Chờ xử lý".equalsIgnoreCase(current) && !"CHO_XU_LY".equalsIgnoreCase(current)) {
                tx.rollback();
                return false;
            }

            LocalDateTime initiatedAt = tt.getThoiGianThanhToan();
            LocalDateTime completedAt = thoiGianThanhToan == null ? LocalDateTime.now() : thoiGianThanhToan;
            // Bỏ qua callback nạp thẻ cũ do hệ thống đã bỏ cơ chế số dư thẻ thành viên
            if (tt.getDatPhong() == null) {
                tx.rollback();
                return false;
            }
            DatPhong booking = session.find(DatPhong.class, tt.getDatPhong().getId(), jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
            LocalDateTime bookingCreated = session.createQuery(
                            "select min(l.thoiGianDatPhong) from LichSuDatPhong l where l.datPhong.id = :id", LocalDateTime.class)
                    .setParameter("id", tt.getDatPhong().getId()).uniqueResult();
            // Từ chối ghi nhận thành công nếu quá hạn 15 phút VNPay, quá hạn 30 phút của đơn, hoặc đơn không còn ở trạng thái cho phép thanh toán
            if (thanhCong && ((initiatedAt != null && !completedAt.isBefore(initiatedAt.plusMinutes(15)))
                    || (bookingCreated != null && !completedAt.isBefore(bookingCreated.plusMinutes(30)))
                    || (booking != null && !DatPhong.CHUA_XAC_NHAN.equals(booking.getTrangThai())
                        && !DatPhong.DA_XAC_NHAN.equals(booking.getTrangThai())))) {
                tt.setTrangThai("Thất bại");
                session.flush();
                tx.commit();
                return false;
            }

            tt.setTrangThai(target);
            if (thanhCong) tt.setThoiGianThanhToan(completedAt);
            Long bookingId = tt.getDatPhong().getId();
            session.flush();
            if (thanhCong) {
                dongBoTienThanhToanDatPhong(session, bookingId);
            }
            tx.commit();
            return true;
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw new RuntimeException("Không thể ghi nhận kết quả VNPay.", e);
        }
    }

    /** Đánh dấu thất bại các giao dịch VNPay chờ xử lý quá 15 phút; đơn đặt phòng vẫn có thể thanh toán lại trong hạn 30 phút. */
    public int hetHanGiaoDichVnPay() {
        try (Session session = getSession()) {
            Transaction tx = session.beginTransaction();
            int changed = session.createQuery("""
                    update ThanhToan tt set tt.trangThai = :failedStatus
                    where tt.phuongThucThanhToan in ('VNPay', 'VNPAY')
                      and tt.trangThai in :pendingStatuses
                      and tt.thoiGianThanhToan < :cutoff
                    """)
                    .setParameter("failedStatus", "Thất bại")
                    .setParameter("pendingStatuses", List.of("Chờ xử lý", "CHO_XU_LY"))
                    .setParameter("cutoff", LocalDateTime.now().minusMinutes(15)).executeUpdate();
            tx.commit();
            return changed;
        }
    }

    /** Cập nhật thủ công trạng thái một giao dịch thanh toán và đồng bộ lại số liệu tài chính đơn đặt phòng. */
    public void capNhatTrangThai(Long id, String trangThaiMoi) {
        if (trangThaiMoi == null || trangThaiMoi.isBlank()) {
            throw new NghiepVuException("Vui lòng chọn trạng thái mới.");
        }
        Transaction transaction = null;
        try (Session session = getSession()) {
            transaction = session.beginTransaction();
            ThanhToan tt = session.find(ThanhToan.class, id);
            if (tt == null) {
                throw new NghiepVuException("Không tìm thấy giao dịch thanh toán.");
            }
            if ("Thành công".equalsIgnoreCase(trangThaiMoi) || "THANH_CONG".equalsIgnoreCase(trangThaiMoi))
                kiemTraHanThanhToan(session, tt.getDatPhong());
            tt.setTrangThai(trangThaiMoi);
            if ("Thành công".equalsIgnoreCase(trangThaiMoi) || "THANH_CONG".equalsIgnoreCase(trangThaiMoi)) {
                tt.setThoiGianThanhToan(LocalDateTime.now());
            }
            session.merge(tt);
            session.flush();
            dongBoTienThanhToanDatPhong(session, tt.getDatPhong().getId());
            transaction.commit();
        } catch (NghiepVuException e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw e;
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw new RuntimeException("Lỗi cập nhật trạng thái thanh toán", e);
        }
    }

    /** Xóa một giao dịch thanh toán và đồng bộ lại tài chính của đơn đặt phòng tương ứng. */
    public void delete(Long id) {
        Transaction transaction = null;
        try (Session session = getSession()) {
            transaction = session.beginTransaction();
            ThanhToan tt = session.find(ThanhToan.class, id);
            if (tt != null) {
                Long idDatPhong = tt.getDatPhong().getId();
                session.remove(tt);
                session.flush();
                dongBoTienThanhToanDatPhong(session, idDatPhong);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw new RuntimeException("Lỗi xóa thanh toán", e);
        }
    }

    /** Tên gọi tương đương {@link #findAll()} dùng cho tầng controller tiếng Việt. */
    public List<ThanhToan> layDanhSach() { return findAll(); }
    /** Tên gọi tương đương {@link #search(String, String, String)}. */
    public List<ThanhToan> layDanhSach(String tuKhoa, String phuongThuc, String trangThai) { return search(tuKhoa, phuongThuc, trangThai); }
    /**
     * Tạo mới giao dịch thanh toán (Tiền mặt hoặc VNPay) cho đơn đặt phòng với khóa bi quan;
     * làm tròn lên bội số 1.000 đ đối với tiền mặt, kiểm tra không vượt số dư còn phải thu và đồng bộ tài chính đơn.
     */
    public BigDecimal taoGiaoDichThanhToan(Long idDatPhong, String phuongThuc, BigDecimal soTien, String trangThai) {
        if (idDatPhong == null) {
            throw new NghiepVuException("Vui lòng chọn đơn đặt phòng cần thanh toán.");
        }
        if (!"Tiền mặt".equals(phuongThuc) && !"VNPay".equalsIgnoreCase(phuongThuc))
            throw new NghiepVuException("Phương thức thanh toán không hợp lệ.");
        if (soTien == null || soTien.compareTo(BigDecimal.ZERO) <= 0) {
            throw new NghiepVuException("Số tiền thanh toán phải lớn hơn 0.");
        }

        Transaction transaction = null;
        try (Session session = getSession()) {
            transaction = session.beginTransaction();
            DatPhong dp = session.find(DatPhong.class, idDatPhong, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
            if (dp == null) throw new NghiepVuException("Không tìm thấy đơn đặt phòng.");
            kiemTraHanThanhToan(session, dp);

            TaiChinhDatPhong.dongBo(session, idDatPhong);
            BigDecimal conPhaiThu = (dp.getTongTien() == null ? BigDecimal.ZERO : dp.getTongTien())
                    .subtract(dp.getTienCoc() == null ? BigDecimal.ZERO : dp.getTienCoc()).max(BigDecimal.ZERO);
            BigDecimal soTienThucThu = soTien;
            if ("Tiền mặt".equals(phuongThuc)) {
                soTienThucThu = soTienThucThu.divide(new BigDecimal("1000"), 0, java.math.RoundingMode.CEILING)
                        .multiply(new BigDecimal("1000"));
                BigDecimal gioiHanTienMat = conPhaiThu.divide(new BigDecimal("1000"), 0, java.math.RoundingMode.CEILING)
                        .multiply(new BigDecimal("1000"));
                if (soTienThucThu.compareTo(gioiHanTienMat) > 0)
                    throw new NghiepVuException("Số tiền mặt vượt số dư còn phải thu sau khi làm tròn lên 1.000 đ.");
            } else if (soTien.compareTo(conPhaiThu) > 0) {
                throw new NghiepVuException("Số tiền thanh toán vượt số dư còn phải thu: " + conPhaiThu.toPlainString() + " đ.");
            }

            ThanhToan tt = new ThanhToan();
            tt.setDatPhong(dp);
            String effectiveStatus = trangThai == null ? "Thành công" : trangThai;
            tt.setPhuongThucThanhToan(phuongThuc);
            tt.setTienThanhToan(soTienThucThu);
            tt.setTrangThai(effectiveStatus);
            if ("Thành công".equals(tt.getTrangThai()) || "THANH_CONG".equals(tt.getTrangThai()))
                tt.setThoiGianThanhToan(LocalDateTime.now());

            session.persist(tt);
            session.flush();
            dongBoTienThanhToanDatPhong(session, idDatPhong);
            transaction.commit();
            return soTienThucThu;
        } catch (NghiepVuException e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw e;
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            throw new RuntimeException("Lỗi tạo giao dịch thanh toán", e);
        }
    }

    /** Tên gọi tương đương {@link #capNhatTrangThai(Long, String)}. */
    public void doiTrangThai(Long idThanhToan, String trangThaiMoi) {
        capNhatTrangThai(idThanhToan, trangThaiMoi);
    }
}
