<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="tieuDe" value="Kiểm tra thời gian đặt phòng"/>
<c:set var="menu" value="don"/>
<%@ include file="/layout/header.jspf" %>
<fmt:setLocale value="vi_VN"/>

<div class="page-heading">
    <div><div class="eyebrow">ĐẶT PHÒNG THEO YÊU CẦU</div>
        <h1>Kiểm tra thời gian lưu trú</h1>
        <p>Chọn ngày nhận và trả phòng. Hệ thống kiểm tra lịch trước khi mở form đặt phòng.</p>
    </div>
    <div class="heading-actions"><a class="btn btn-ghost" href="${ctx}/quan-ly-phong/detail?id=${idPhongChiDinh}">Quay lại chi tiết phòng</a></div>
</div>

<div class="booking-start-layout">
    <section class="panel booking-start-room">
        <div class="eyebrow">PHÒNG ĐANG CHỌN</div>
        <c:choose><c:when test="${not empty phongDuocChon}">
            <h2>Phòng <c:out value="${phongDuocChon.maPhong}"/></h2>
            <p><c:out value="${phongDuocChon.loaiPhong.ten}" default="Chưa phân loại"/></p>
            <div class="booking-start-price"><c:choose><c:when test="${not empty phongDuocChon.loaiPhong}"><fmt:formatNumber value="${phongDuocChon.loaiPhong.giaMoiDem}" groupingUsed="true"/> ₫ / đêm</c:when><c:otherwise>Chưa có giá</c:otherwise></c:choose></div>
        </c:when><c:otherwise><h2>Không tìm thấy phòng</h2><p>Phòng có thể đã bị xóa khỏi hệ thống.</p></c:otherwise></c:choose>
    </section>

    <form class="panel booking-start-form" method="get" action="${ctx}/dat-phong">
        <input type="hidden" name="action" value="timPhong"><input type="hidden" name="idPhong" value="${idPhongChiDinh}">
        <h2>Chọn thời gian</h2>
        <div class="form-grid">
            <div class="form-group"><label for="bookingStartCheckin">Ngày nhận phòng</label><input id="bookingStartCheckin" type="date" name="nhanPhong" min="${ngayNhoNhat}" value="<c:out value='${nhanPhong}'/>" required></div>
            <div class="form-group"><label for="bookingStartCheckout">Ngày trả phòng</label><input id="bookingStartCheckout" type="date" name="traPhong" min="${ngayNhoNhat}" value="<c:out value='${traPhong}'/>" required></div>
        </div>
        <button class="btn btn-success" type="submit"><i class='bx bx-calendar-check'></i> Kiểm tra ngày &amp; tiếp tục</button>
    </form>

    <section class="panel booking-start-policy">
        <h2>Chính sách đặt phòng</h2>
        <div class="policy-banner"><div class="policy-icon"><i class='bx bx-time-five'></i></div><div class="policy-text"><b>Giữ phòng 15 phút</b><p>Sau khi kiểm tra ngày thành công, phòng được giữ tạm 15 phút để hoàn tất thông tin đặt phòng. Hết giờ, giữ chỗ được giải phóng.</p></div></div>
        <div class="policy-banner"><div class="policy-icon"><i class='bx bx-child'></i></div><div class="policy-text"><b>Quy định khách lưu trú</b><p>Người từ 12 tuổi tính là người lớn và theo sức chứa giường. Trẻ dưới 6 tuổi ở chung giường miễn phí (tối đa 2 trẻ/phòng); trẻ 6–11 tuổi phụ thu 150.000 ₫/trẻ/đêm.</p></div></div>
        <div class="policy-banner"><div class="policy-icon"><i class='bx bx-credit-card'></i></div><div class="policy-text"><b>Đặt cọc và giờ lưu trú</b><p>Nhận phòng tiêu chuẩn lúc 14:00, trả phòng lúc 12:00. Đơn cần thanh toán đủ tiền cọc trong 30 phút kể từ khi tạo để được xác nhận.</p></div></div>
    </section>
</div>

<script>
(() => {
  const checkin = document.getElementById('bookingStartCheckin');
  const checkout = document.getElementById('bookingStartCheckout');
  checkin?.addEventListener('change', () => { checkout.min = checkin.value || checkout.min; if (checkout.value && checkout.value <= checkin.value) checkout.value = ''; window.refreshLocalizedDateInput?.(checkout); });
})();
</script>
<%@ include file="/layout/footer.jspf" %>
