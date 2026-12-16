<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
    <title>The Royal Hotel | Nghỉ dưỡng theo cách của bạn</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/customer-site.css?v=20261215-5">
    <link rel="stylesheet" href="https://unpkg.com/boxicons@2.1.4/css/boxicons.min.css">
</head>
<body>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<%@ include file="/layout/customer-header.jspf" %>
<main>
    <c:if test="${not empty thongBao}"><div class="site-notice"><c:out value="${thongBao}"/></div></c:if><c:if test="${not empty loi}"><div class="site-notice site-error"><c:out value="${loi}"/></div></c:if>
    <section class="hero"><div class="hero-shade"></div><div class="hero-content"><span class="eyebrow">CHÀO MỪNG ĐẾN VỚI THE ROYAL</span><h1>Một kỳ nghỉ<br><em>đáng nhớ</em> bắt đầu từ đây</h1><p>Không gian thanh lịch, dịch vụ tận tâm và trải nghiệm nghỉ dưỡng giữa lòng thành phố.</p></div></section>
    <section class="booking-search" id="tim-phong"><div><span class="eyebrow">LÊN KẾ HOẠCH CHO CHUYẾN ĐI</span><h2>Tìm phòng phù hợp</h2></div><form action="${ctx}/dat-phong" method="get" class="search-form"><input type="hidden" name="action" value="timPhong"><label>Ngày nhận phòng<input type="date" name="nhanPhong" required></label><label>Ngày trả phòng<input type="date" name="traPhong" required></label><label>Số khách<input type="number" name="soNguoi" min="1" value="2" required></label><button class="btn btn-green" type="submit"><i class="bx bx-search"></i> Tìm phòng</button></form></section>
    <section class="section" id="phong"><div class="section-heading"><div><span class="eyebrow">LỰA CHỌN CỦA BẠN</span><h2>Giới thiệu hạng phòng</h2></div></div>
        <div class="room-grid">
            <c:forEach var="grade" items="${roomGrades}">
                <article class="room-card">
                    <div class="room-visual"><span><i class="bx bx-bed"></i></span></div>
                    <div class="room-body">
                        <h3><c:out value="${grade.moTa}" default="${grade.maHangPhong}"/></h3>
                        <c:choose>
                            <c:when test="${grade.maHangPhong eq 'STANDARD'}"><p>Lựa chọn cơ bản cho kỳ nghỉ và chuyến công tác.</p></c:when>
                            <c:when test="${grade.maHangPhong eq 'DELUXE'}"><p>Hạng phòng cao cấp dành cho kỳ nghỉ thoải mái.</p></c:when>
                            <c:when test="${grade.maHangPhong eq 'SUITE'}"><p>Hạng thượng hạng cho những kỳ nghỉ cần sự riêng tư.</p></c:when>
                            <c:when test="${grade.maHangPhong eq 'PRESIDENTIAL'}"><p>Hạng phòng cao nhất dành cho những kỳ nghỉ đặc biệt.</p></c:when>
                        </c:choose>
                    </div>
                </article>
            </c:forEach>
        </div>
    </section>
    <section class="section services" id="dich-vu">
        <div class="section-heading"><div><span class="eyebrow">THÊM CHO KỲ NGHỈ CỦA BẠN</span><h2>Giới thiệu dịch vụ</h2></div></div>
        <div class="service-grid">
            <c:forEach var="service" items="${services}">
                <article><i class="bx bx-check-circle"></i><span><b><c:out value="${service.ten_dich_vu}"/></b>
                    <c:if test="${not empty service.danh_muc}"><small><c:out value="${service.danh_muc}"/></small></c:if>
                </span></article>
            </c:forEach>
        </div>
    </section>
        <section class="section" id="danh-gia">
            <div class="section-heading"><div><span class="eyebrow">CHIA SẺ TỪ KHÁCH HÀNG</span><h2>Đánh giá gần đây</h2></div></div>
            <c:choose>
            <c:when test="${not empty featuredReviews}">
            <div class="review-grid">
                <c:forEach var="review" items="${featuredReviews}">
                    <article class="public-review">
                        <div class="review-score" aria-label="${review.score} trên 5 sao">
                            <c:forEach var="star" begin="1" end="5"><i class="bx ${star le review.score ? 'bxs-star' : 'bx-star'}" aria-hidden="true"></i></c:forEach>
                        </div>
                        <p><c:out value="${review.comment}"/></p>
                        <small><b><c:out value="${review.name}"/></b> · <c:out value="${review.date}"/></small>
                    </article>
                </c:forEach>
            </div>
            </c:when>
            <c:otherwise><p class="empty-bookings">Hiện chưa có đánh giá công khai để hiển thị.</p></c:otherwise>
            </c:choose>
        </section>
</main><%@ include file="/layout/customer-footer.jspf" %>
</body></html>
