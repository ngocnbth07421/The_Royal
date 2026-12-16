<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html><html lang="vi">
<head>
    <meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Danh sách phòng | The Royal Hotel</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/customer-site.css?v=20261216-1">
    <link rel="stylesheet" href="https://unpkg.com/boxicons@2.1.4/css/boxicons.min.css">
</head>
<body>
<%@ include file="/layout/customer-header.jspf" %>
<main class="booking-page public-catalog">
    <div class="booking-intro"><span class="eyebrow">THE ROYAL HOTEL</span><h1>Danh sách phòng</h1><p>Xem phòng và chọn ngày để tìm phòng còn trống.</p></div>
    <form class="booking-panel catalog-filters" method="get" action="${pageContext.request.contextPath}/phong-nghi">
        <label>Ngày nhận<input type="date" name="nhanPhong" value="<c:out value='${nhanPhong}'/>"></label>
        <label>Ngày trả<input type="date" name="traPhong" value="<c:out value='${traPhong}'/>"></label>
        <label>Số khách<input type="number" min="1" max="4" step="1" id="guestCount" name="soNguoi" placeholder="Tối đa 4 khách" value="<c:out value='${soNguoi}'/>"></label>
        <label>Tìm kiếm<input name="q" maxlength="100" placeholder="Mã hoặc tên phòng" value="<c:out value='${keyword}'/>"></label>
        <label>Khu vực / Tòa nhà<select name="idToaNha">
            <option value="">Tất cả khu vực</option>
            <c:forEach var="building" items="${buildings}"><option value="${building.idToaNha}" ${buildingId eq building.idToaNha ? 'selected' : ''}><c:out value="${building.ten}"/></option></c:forEach>
        </select></label>
        <label>Loại giường<select name="idLoaiGiuong" id="bedType">
            <option value="">Tất cả giường</option>
            <c:forEach var="bed" items="${beds}"><option value="${bed.id}" data-capacity="${bed.sucChuaNguoiLon}" ${bedId eq bed.id ? 'selected' : ''}><c:out value="${bed.ten}"/></option></c:forEach>
        </select></label>
        <label>Tầng<select name="idTang">
            <option value="">Tất cả tầng</option>
            <c:forEach var="floor" items="${floors}"><option value="${floor.idTang}" ${floorId eq floor.idTang ? 'selected' : ''}>Tầng ${floor.soTang} · <c:out value="${floor.toaNha.ten}"/></option></c:forEach>
        </select></label>
        <label>Hạng phòng<select name="idHangPhong" id="roomGrade">
            <option value="">Tất cả hạng</option>
            <c:forEach var="grade" items="${grades}"><option value="${grade.id}" ${gradeId eq grade.id ? 'selected' : ''}><c:out value="${grade.moTa}" default="${grade.maHangPhong}"/></option></c:forEach>
        </select></label>
        <label>Loại phòng<select name="idLoaiPhong" id="roomType">
            <option value="">Tất cả loại phòng</option>
            <c:forEach var="type" items="${roomTypes}">
                <option value="${type.id}" data-grade="${type.hangPhong.id}" data-bed="${type.loaiGiuong.id}" data-capacity="${type.loaiGiuong.sucChuaNguoiLon}" ${roomTypeId eq type.id ? 'selected' : ''}><c:out value="${type.ten}"/> · ${type.loaiGiuong.sucChuaNguoiLon} khách</option>
            </c:forEach>
        </select></label>
        <fieldset class="price-sort"><legend>Sắp xếp giá</legend>
            <label><input type="radio" name="sort" value="price-asc" ${sort eq 'price-asc' ? 'checked' : ''}><span>Thấp đến cao</span></label>
            <label><input type="radio" name="sort" value="price-desc" ${sort eq 'price-desc' ? 'checked' : ''}><span>Cao đến thấp</span></label>
        </fieldset>
        <button class="btn btn-green" type="submit">Tìm phòng</button>
        <a class="btn btn-outline" href="${pageContext.request.contextPath}/phong-nghi">Xóa lọc</a>
    </form>
    <c:if test="${not empty loi}"><p class="site-notice site-error"><c:out value="${loi}"/></p></c:if>
    <div class="catalog-count">${roomCount} phòng · Trang ${currentPage} / ${totalPages}</div>
    <div class="room-grid catalog-grid">
        <c:forEach var="room" items="${rooms}">
            <article class="room-card">
                <div class="room-visual">
                    <span><i class="bx bx-bed"></i></span>
                    <c:if test="${not empty roomImageUrls[room.id]}">
                        <img src="<c:out value='${roomImageUrls[room.id]}'/>"
                             alt="Ảnh phòng <c:out value='${room.maPhong}'/>"
                             onerror="this.remove()">
                    </c:if>
                </div>
                <div class="room-body">
                    <small><c:out value="${room.tang.toaNha.ten}"/> · Tầng <c:out value="${room.tang.soTang}"/></small>
                    <h3>Phòng <c:out value="${room.maPhong}"/></h3>
                    <p><c:out value="${room.loaiPhong.ten}" default="Chưa phân loại"/></p>
                    <c:if test="${not empty room.loaiPhong}">
                        <div class="room-bottom"><strong><fmt:formatNumber value="${room.loaiPhong.giaMoiDem}" pattern="#,##0"/> ₫ / đêm</strong></div>
                    </c:if>
                    <a class="btn btn-outline" href="${pageContext.request.contextPath}/phong-nghi/chi-tiet?id=${room.id}">Xem chi tiết</a>
                    <c:if test="${not empty room.loaiPhong}">
                        <c:choose>
                            <c:when test="${datesSelected}">
                                <form class="catalog-book" method="get" action="${pageContext.request.contextPath}/dat-phong">
                                    <input type="hidden" name="action" value="formDat">
                                    <input type="hidden" name="idPhong" value="${room.id}">
                                    <input type="hidden" name="nhanPhong" value="<c:out value='${nhanPhong}'/>">
                                    <input type="hidden" name="traPhong" value="<c:out value='${traPhong}'/>">
                                    <button class="btn btn-green" type="submit">Đặt phòng</button>
                                </form>
                            </c:when>
                            <c:otherwise>
                                <details class="catalog-date-picker">
                                    <summary class="btn btn-green">Chọn ngày đặt</summary>
                                    <form class="history-filters" method="get" action="${pageContext.request.contextPath}/dat-phong">
                                        <input type="hidden" name="action" value="timPhong">
                                        <input type="hidden" name="idPhong" value="${room.id}">
                                        <label>Ngày nhận<input type="date" name="nhanPhong" required></label>
                                        <label>Ngày trả<input type="date" name="traPhong" required></label>
                                        <button class="btn btn-green" type="submit">Kiểm tra và đặt</button>
                                    </form>
                                </details>
                            </c:otherwise>
                        </c:choose>
                    </c:if>
                </div>
            </article>
        </c:forEach>
    </div>
    <c:if test="${empty rooms}"><p class="empty-bookings">Không tìm thấy phòng phù hợp.</p></c:if>
    <c:url var="catalogUrl" value="/phong-nghi">
        <c:param name="q" value="${keyword}"/>
        <c:param name="idToaNha" value="${buildingId}"/>
        <c:param name="idTang" value="${floorId}"/>
        <c:param name="idHangPhong" value="${gradeId}"/>
        <c:param name="sort" value="${sort}"/>
        <c:param name="nhanPhong" value="${nhanPhong}"/>
        <c:param name="traPhong" value="${traPhong}"/>
        <c:param name="soNguoi" value="${soNguoi}"/>
        <c:param name="idLoaiGiuong" value="${bedId}"/>
        <c:param name="idLoaiPhong" value="${roomTypeId}"/>
    </c:url>
    <c:if test="${totalPages gt 1}">
        <nav class="catalog-pagination" aria-label="Phân trang danh sách phòng">
            <c:if test="${currentPage gt 1}"><a href="<c:out value='${catalogUrl}'/>&amp;page=${currentPage - 1}">Trước</a></c:if>
            <c:forEach var="n" begin="${pageStart}" end="${pageEnd}">
                <c:choose>
                    <c:when test="${n eq currentPage}"><span aria-current="page">${n}</span></c:when>
                    <c:otherwise><a href="<c:out value='${catalogUrl}'/>&amp;page=${n}">${n}</a></c:otherwise>
                </c:choose>
            </c:forEach>
            <c:if test="${currentPage lt totalPages}"><a href="<c:out value='${catalogUrl}'/>&amp;page=${currentPage + 1}">Sau</a></c:if>
        </nav>
    </c:if>
</main>
<%@ include file="/layout/customer-footer.jspf" %>
<script>
(() => {
    const guests = document.getElementById('guestCount');
    const bed = document.getElementById('bedType');
    const grade = document.getElementById('roomGrade');
    const type = document.getElementById('roomType');
    function updateCapacity() {
        for (const option of type.options) {
            if (!option.value) continue;
            const mismatch = (bed.value && option.dataset.bed !== bed.value)
                || (grade.value && option.dataset.grade !== grade.value);
            option.hidden = mismatch;
            option.disabled = mismatch;
            if (mismatch && option.selected) type.value = '';
        }
        const bedMax = Number(bed.selectedOptions[0]?.dataset.capacity) || 4;
        const typeMax = Number(type.selectedOptions[0]?.dataset.capacity) || 4;
        const max = Math.min(4, bedMax, typeMax);
        guests.max = String(max);
        if (guests.value && Number(guests.value) > max) guests.value = String(max);
    }
    bed.addEventListener('change', updateCapacity);
    grade.addEventListener('change', updateCapacity);
    type.addEventListener('change', updateCapacity);
    updateCapacity();
    document.querySelectorAll('.price-sort input').forEach(input => {
        input.addEventListener('change', () => input.form.requestSubmit());
    });
})();
</script>
</body></html>
