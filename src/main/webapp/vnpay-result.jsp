<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="tieuDe" value="Kết quả thanh toán VNPay"/>
<c:set var="menu" value="don"/>
<%@ include file="/layout/header.jspf" %>
<fmt:setLocale value="vi_VN"/>

<div class="page-heading">
    <div><div class="eyebrow">CỔNG THANH TOÁN VNPAY SANDBOX</div><h1>Kết quả thanh toán</h1></div>
</div>

<section class="panel payment-result ${paymentSuccess ? 'is-success' : 'is-failed'}">
    <div class="payment-result-icon"><i class='bx ${paymentSuccess ? 'bx-check-circle' : 'bx-error-circle'}'></i></div>
    <h2><c:out value="${paymentSuccess ? 'Thanh toán thành công' : 'Thanh toán chưa thành công'}"/></h2>
    <p><c:out value="${paymentResult}"/></p>
    <c:if test="${not empty payment}">
        <dl class="facts payment-result-facts">
            <c:if test="${not empty payment.datPhong}"><div><dt>Mã đơn</dt><dd><c:out value="${payment.datPhong.maDatPhong}"/></dd></div></c:if>
            <c:if test="${empty payment.datPhong}"><div><dt>Thẻ thành viên</dt><dd><c:out value="${payment.theThanhVien.maQr}"/></dd></div></c:if>
            <div><dt>Mã thanh toán VNPay</dt><dd><strong>VNP-<c:out value="${payment.id}"/></strong></dd></div>
            <div><dt>Số tiền giao dịch</dt><dd><fmt:formatNumber value="${payment.tienThanhToan}" groupingUsed="true"/> ₫</dd></div>
            <div><dt>Trạng thái giao dịch</dt><dd><c:out value="${payment.trangThai}"/></dd></div>
        </dl>
        <div class="heading-actions">
            <c:choose><c:when test="${not empty payment.datPhong}"><a class="btn btn-primary" href="${ctx}/dat-phong?action=chiTiet&amp;id=${payment.datPhong.id}">Quay lại đơn đặt phòng / tiếp tục check-out</a></c:when><c:otherwise><a class="btn btn-primary" href="${ctx}/khach-hang/thong-tin#the-thanh-vien">Về thẻ thành viên</a></c:otherwise></c:choose>
        </div>
    </c:if>
    <c:if test="${empty payment}">
        <a class="btn btn-ghost" href="${ctx}/dat-phong">Về danh sách đặt phòng</a>
    </c:if>
</section>

<%@ include file="/layout/footer.jspf" %>
