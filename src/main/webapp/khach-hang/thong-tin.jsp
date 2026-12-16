<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Thông tin của tôi | The Royal Hotel</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/customer-site.css?v=20261215-4">
</head>
<body>
<%@ include file="/layout/customer-header.jspf" %>
<main class="booking-page profile-page">
    <div class="booking-intro"><span class="eyebrow">TÀI KHOẢN KHÁCH HÀNG</span><h1>Thông tin của tôi</h1><p>Thông tin cá nhân, thẻ thành viên và lịch sử đặt phòng của bạn.</p></div>
    <c:if test="${param.success eq 'profile_updated'}"><div class="site-notice">Đã cập nhật thông tin cá nhân.</div></c:if>
    <section class="booking-panel">
        <div class="section-heading"><h2>Thông tin cá nhân</h2></div>
        <div class="guest-profile">
            <div><small>HỌ VÀ TÊN</small><b><c:out value="${customerProfile.hoTen}"/></b></div>
            <div><small>SỐ ĐIỆN THOẠI</small><b><c:out value="${customerProfile.soDienThoai}" default="—"/></b></div>
            <div><small>EMAIL</small><b><c:out value="${customerProfile.email}" default="—"/></b></div>
        </div>
        <details class="profile-edit"><summary>Sửa thông tin</summary>
            <form method="post" action="${pageContext.request.contextPath}/sua-thong-tin" class="profile-edit-form">
                <label>Họ và tên<input name="hoTen" maxlength="150" required value="<c:out value='${customerProfile.hoTen}'/>"></label>
                <label>Số điện thoại<input name="soDienThoai" maxlength="20" required value="<c:out value='${customerProfile.soDienThoai}'/>"></label>
                <button class="btn btn-green" type="submit">Lưu thông tin</button>
            </form>
        </details>
    </section>
    <section class="booking-panel" id="the-thanh-vien">
        <h2>Thẻ thành viên</h2>
        <c:choose>
            <c:when test="${not empty membershipCard}">
                <div class="guest-profile">
                    <div><small>MÃ THẺ</small><b class="profile-card-code"><c:out value="${membershipCard.maQr}"/></b></div>
                    <div><small>HẠNG THÀNH VIÊN</small><b><c:out value="${membershipCard.hangThanhVien.tenHangThanhVien}" default="Chưa xếp hạng"/></b></div>
                    <div><small>TRẠNG THÁI</small><b><c:out value="${membershipCard.trangThai}"/></b></div>
                </div>
                <div class="profile-qr" id="member-qr" data-code="<c:out value='${membershipCard.maQr}'/>"></div>
                <c:if test="${not empty membershipCard.hangThanhVien}"><p class="booking-hint">Giảm giá phòng: <c:out value="${membershipCard.hangThanhVien.phanTramGiamGiaPhong}"/>% · Dịch vụ: <c:out value="${membershipCard.hangThanhVien.phanTramGiamGiaDichVu}"/>%</p></c:if>
            </c:when>
            <c:otherwise><p class="empty-bookings">Thẻ thành viên sẽ hiển thị sau khi khách sạn cấp thẻ cho bạn.</p></c:otherwise>
        </c:choose>
    </section>
    <section class="booking-panel" id="don-cua-toi">
        <h2>Lịch sử đặt phòng</h2>
        <form class="history-filters" method="get" action="${pageContext.request.contextPath}/khach-hang/thong-tin#don-cua-toi">
            <label>Mã đặt phòng
                <input name="q" maxlength="100" placeholder="Tìm mã đặt phòng" value="<c:out value='${searchQuery}'/>">
            </label>
            <label>Trạng thái
                <select name="trangThai">
                    <option value="">Tất cả trạng thái</option>
                    <c:forEach var="status" items="${bookingStatuses}">
                        <option value="<c:out value='${status}'/>" ${status eq statusFilter ? 'selected' : ''}><c:out value="${status}"/></option>
                    </c:forEach>
                </select>
            </label>
            <label>Lọc theo ngày
                <select name="theoNgay">
                    <option value="nhanPhong" ${dateField eq 'nhanPhong' ? 'selected' : ''}>Ngày nhận phòng</option>
                    <option value="traPhong" ${dateField eq 'traPhong' ? 'selected' : ''}>Ngày trả phòng</option>
                </select>
            </label>
            <label>Từ ngày
                <input type="date" name="tuNgay" value="<c:out value='${dateFrom}'/>">
            </label>
            <label>Đến ngày
                <input type="date" name="denNgay" value="<c:out value='${dateTo}'/>">
            </label>
            <button class="btn btn-green" type="submit">Tìm kiếm</button>
            <a class="btn history-reset" href="${pageContext.request.contextPath}/khach-hang/thong-tin#don-cua-toi">Xóa lọc</a>
        </form>
        <c:if test="${not empty dateError}"><p class="history-date-error" role="alert"><c:out value="${dateError}"/></p></c:if>
        <div class="history-table-wrap">
            <table class="history-table">
                <thead><tr><th scope="col">Mã đặt phòng</th><th scope="col">Nhận phòng</th><th scope="col">Trả phòng</th><th scope="col">Trạng thái</th><th scope="col">Tổng tiền</th></tr></thead>
                <tbody>
                <c:forEach var="booking" items="${bookings}">
                    <tr>
                        <td><b><c:out value="${booking.maDatPhong}"/></b></td>
                        <td><c:out value="${booking.nhanPhongHienThi}"/></td>
                        <td><c:out value="${booking.traPhongHienThi}"/></td>
                        <td><span class="history-status"><c:out value="${booking.trangThaiHienThi}"/></span></td>
                        <td><b><fmt:formatNumber value="${booking.tongTien}" pattern="#,##0"/> ₫</b></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty bookings}">
                    <tr><td colspan="5" class="history-empty">Không có đơn đặt phòng phù hợp.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
        <div class="history-pagination">
            <span>Trang ${currentPage} / ${totalPages} · ${historyCount} đơn</span>
            <nav aria-label="Phân trang lịch sử đặt phòng">
                <c:if test="${currentPage gt 1}">
                    <c:url var="previousUrl" value="/khach-hang/thong-tin"><c:param name="q" value="${searchQuery}"/><c:param name="trangThai" value="${statusFilter}"/><c:param name="theoNgay" value="${dateField}"/><c:param name="tuNgay" value="${dateFrom}"/><c:param name="denNgay" value="${dateTo}"/><c:param name="page" value="${currentPage - 1}"/></c:url>
                    <a href="<c:out value='${previousUrl}'/>#don-cua-toi">Trước</a>
                </c:if>
                <c:forEach var="number" begin="${pageStart}" end="${pageEnd}">
                    <c:url var="pageUrl" value="/khach-hang/thong-tin">
                        <c:param name="q" value="${searchQuery}"/>
                        <c:param name="trangThai" value="${statusFilter}"/>
                        <c:param name="theoNgay" value="${dateField}"/>
                        <c:param name="tuNgay" value="${dateFrom}"/>
                        <c:param name="denNgay" value="${dateTo}"/>
                        <c:param name="page" value="${number}"/>
                    </c:url>
                    <c:choose>
                        <c:when test="${number eq currentPage}"><span class="history-current" aria-current="page">${number}</span></c:when>
                        <c:otherwise><a href="<c:out value='${pageUrl}'/>#don-cua-toi">${number}</a></c:otherwise>
                    </c:choose>
                </c:forEach>
                <c:if test="${currentPage lt totalPages}">
                    <c:url var="nextUrl" value="/khach-hang/thong-tin"><c:param name="q" value="${searchQuery}"/><c:param name="trangThai" value="${statusFilter}"/><c:param name="theoNgay" value="${dateField}"/><c:param name="tuNgay" value="${dateFrom}"/><c:param name="denNgay" value="${dateTo}"/><c:param name="page" value="${currentPage + 1}"/></c:url>
                    <a href="<c:out value='${nextUrl}'/>#don-cua-toi">Sau</a>
                </c:if>
            </nav>
        </div>
    </section>
</main>
<%@ include file="/layout/customer-footer.jspf" %>
<c:if test="${not empty membershipCard}">
    <script src="https://cdnjs.cloudflare.com/ajax/libs/qrcodejs/1.0.0/qrcode.min.js" defer></script>
    <script>window.addEventListener('load', function () { const qr = document.getElementById('member-qr'); if (window.QRCode && qr.dataset.code) new QRCode(qr, {text: qr.dataset.code, width: 140, height: 140}); });</script>
</c:if>
</body>
</html>
