<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html><html lang="vi">
<head>
    <meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Chi tiết phòng | The Royal Hotel</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/customer-site.css?v=20261216-1">
    <link rel="stylesheet" href="https://unpkg.com/boxicons@2.1.4/css/boxicons.min.css">
</head>
<body>
<%@ include file="/layout/customer-header.jspf" %>
<main class="booking-page profile-page">
    <div class="booking-intro"><span class="eyebrow">THÔNG TIN PHÒNG</span><h1>Phòng <c:out value="${room.maPhong}"/></h1></div>
    <div class="public-room-overview">
        <div class="public-room-media">
            <div class="room-visual public-room-visual">
                <span><i class="bx bx-bed"></i></span>
                <c:if test="${not empty roomImageUrl}">
                    <img src="<c:out value='${roomImageUrl}'/>"
                         alt="Ảnh phòng <c:out value='${room.maPhong}'/>"
                         onerror="this.remove()">
                </c:if>
            </div>
        </div>
        <section class="booking-panel public-room-info">
            <h2>Thông tin cơ bản</h2>
            <div class="guest-profile">
                <div><small>TÒA NHÀ</small><b><c:out value="${room.tang.toaNha.ten}"/></b></div>
                <div><small>TẦNG</small><b><c:out value="${room.tang.soTang}"/></b></div>
                <div><small>LOẠI PHÒNG</small><b><c:out value="${room.loaiPhong.ten}" default="Chưa phân loại"/></b></div>
            </div>
            <c:if test="${not empty room.loaiPhong}">
                <p class="booking-hint">Loại giường <c:out value="${room.loaiPhong.loaiGiuong.ten}"/> · Tối đa ${room.loaiPhong.loaiGiuong.sucChua} khách</p>
                <p><strong><fmt:formatNumber value="${room.loaiPhong.giaMoiDem}" pattern="#,##0"/> ₫ / đêm</strong></p>
            </c:if>
            <div class="booking-actions">
                <a class="btn btn-outline" href="${pageContext.request.contextPath}/phong-nghi">Danh sách phòng</a>
                <c:if test="${not empty room.loaiPhong}">
                    <a class="btn btn-green" href="${pageContext.request.contextPath}/dat-phong?action=timPhong&amp;idPhong=${room.id}">Chọn ngày đặt phòng</a>
                </c:if>
            </div>
        </section>
    </div>
    <section class="booking-panel">
        <h2>Tiện nghi</h2>
        <c:forEach var="item" items="${amenities}"><p><c:out value="${item.tenTienNghi}"/></p></c:forEach>
        <c:if test="${empty amenities}"><p>Chưa có thông tin tiện nghi.</p></c:if>
    </section>
    <section class="booking-panel">
        <h2>Đánh giá của khách</h2>
        <c:forEach var="review" items="${reviews}">
            <article class="public-review">
                <b><c:choose><c:when test="${review.anDanh or empty review.khachHang}">Khách hàng ẩn danh</c:when><c:otherwise><c:out value="${review.khachHang.hoTen}"/></c:otherwise></c:choose></b>
                · <c:out value="${review.diemDanhGia}"/>/5 · <c:out value="${review.ngayDanhGiaHienThi}"/>
                <p><c:out value="${review.binhLuan}"/></p>
            </article>
        </c:forEach>
        <c:if test="${empty reviews}"><p>Phòng chưa có đánh giá công khai.</p></c:if>
    </section>
</main>
<%@ include file="/layout/customer-footer.jspf" %>
</body></html>
