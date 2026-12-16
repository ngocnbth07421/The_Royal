<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html><html lang="vi">
<head>
    <meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Chọn ngày đặt phòng | The Royal Hotel</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/customer-site.css?v=20261215-6">
</head>
<body>
<%@ include file="/layout/customer-header.jspf" %>
<main class="booking-page">
    <div class="booking-intro"><span class="eyebrow">ĐẶT PHÒNG</span><h1>Chọn ngày lưu trú</h1></div>
    <section class="booking-panel">
        <c:choose>
            <c:when test="${not empty phongDuocChon}">
                <h2>Phòng <c:out value="${phongDuocChon.maPhong}"/></h2>
                <c:if test="${not empty loi}"><p class="site-notice site-error"><c:out value="${loi}"/></p></c:if>
                <form class="history-filters" method="get" action="${pageContext.request.contextPath}/dat-phong">
                    <input type="hidden" name="action" value="timPhong">
                    <input type="hidden" name="idPhong" value="${phongDuocChon.id}">
                    <label>Ngày nhận<input type="date" name="nhanPhong" min="${ngayNhoNhat}" value="<c:out value='${nhanPhong}'/>" required></label>
                    <label>Ngày trả<input type="date" name="traPhong" min="${ngayNhoNhat}" value="<c:out value='${traPhong}'/>" required></label>
                    <button class="btn btn-green" type="submit">Kiểm tra và đặt phòng</button>
                </form>
            </c:when>
            <c:otherwise><p>Không tìm thấy phòng.</p></c:otherwise>
        </c:choose>
        <a class="btn btn-outline" href="${pageContext.request.contextPath}/phong-nghi">Danh sách phòng</a>
    </section>
</main>
<%@ include file="/layout/customer-footer.jspf" %>
</body></html>
