<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="useBootstrap" value="true"/>
<%@ include file="/layout/header.jspf" %>
<main class="container-fluid legacy-page py-4" style="max-width:1320px">
    <div class="d-flex justify-content-between align-items-center gap-3 flex-wrap mb-4">
        <div><div class="text-uppercase small fw-semibold text-success mb-1">Danh mục dịch vụ</div><h1 class="h3 mb-0">Chi tiết dịch vụ</h1></div>
        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/quan-ly-dich-vu/view"><i class="fa-solid fa-arrow-left"></i> Quay lại danh sách</a>
    </div>
    <section class="card border-0 shadow-sm rounded-4 mb-4">
        <div class="card-header bg-light border-bottom py-3 px-4"><h2 class="h5 mb-0"><i class="fa-solid fa-concierge-bell text-success me-2"></i>Thông tin dịch vụ</h2></div>
        <div class="card-body p-4"><div class="row g-4">
            <div class="col-md-3"><div class="text-muted small">Mã dịch vụ</div><strong><c:out value="${dv.ma_dich_vu}"/></strong></div>
            <div class="col-md-3"><div class="text-muted small">Tên dịch vụ</div><strong><c:out value="${dv.ten_dich_vu}"/></strong></div>
            <div class="col-md-2"><div class="text-muted small">Danh mục</div><strong><c:out value="${dv.danh_muc}"/></strong></div>
            <div class="col-md-2"><div class="text-muted small">Đơn vị</div><strong><c:out value="${dv.don_vi_tinh}"/></strong></div>
            <div class="col-md-2"><div class="text-muted small">Đơn giá hiện tại</div><strong><fmt:formatNumber value="${dv.don_gia}" groupingUsed="true"/> đ</strong></div>
        </div></div>
    </section>
    <c:if test="${not empty errorMessage}"><div class="alert alert-danger"><c:out value="${errorMessage}"/></div></c:if>
    <section class="card border-0 shadow-sm rounded-4 mb-4">
        <div class="card-header bg-light border-bottom py-3 px-4"><h2 class="h5 mb-0"><i class="fa-solid fa-plus text-success me-2"></i>Thêm sử dụng dịch vụ</h2></div>
        <div class="card-body p-4">
            <form method="post" action="${pageContext.request.contextPath}/quan-ly-dich-vu/sddv-add" class="row g-3 align-items-end" id="serviceUsageForm">
                <input type="hidden" name="serviceDetailId" value="${dv.id_dich_vu}">
                <input type="hidden" name="id_dich_vu" value="${dv.id_dich_vu}">
                <input type="hidden" name="tien_giam_gia" value="0">
                <div class="col-lg-4 col-md-6"><label class="form-label fw-semibold">Đơn đặt phòng</label><select class="form-select" id="bookingSelect" name="id_dat_phong" required><option value="">-- Chọn đơn đặt phòng --</option><c:forEach var="booking" items="${listBookings}"><c:set var="hint" value="${bookingCouponHints[booking.id]}"/><option value="${booking.id}" data-tier-percent="${hint != null ? hint.tierServicePercent : 0}" data-base-total="${hint != null ? hint.baseOrderTotal : 0}" data-eligible-coupons="${hint != null ? hint.eligibleCouponCodesJoined : ''}"><c:out value="${booking.maDatPhong}"/> · <c:out value="${booking.khachHang.hoTen}"/></option></c:forEach></select></div>
                <div class="col-lg-3 col-md-6"><label class="form-label fw-semibold">Dịch vụ</label><input class="form-control bg-light" value="${dv.ma_dich_vu} · ${dv.ten_dich_vu}" readonly></div>
                <div class="col-lg-2 col-md-4"><label class="form-label fw-semibold">Số lượng</label><input class="form-control" type="number" name="so_luong" id="usageQuantity" min="1" step="1" value="1" required></div>
                <div class="col-lg-3 col-md-4"><label class="form-label fw-semibold">Thành tiền</label><div class="input-group"><input class="form-control" type="number" name="thanh_tien" id="usageSubtotal" value="${dv.don_gia}" readonly><span class="input-group-text">đ</span></div></div>
                <div class="col-lg-4 col-md-6"><label class="form-label fw-semibold" for="serviceCoupon">Mã giảm giá dịch vụ</label><select class="form-select" id="serviceCoupon" name="maGiamGiaDichVu"><option value="">Không áp dụng mã</option><c:forEach var="coupon" items="${serviceCoupons}"><option value="${coupon.maGiamGia}" data-type="${coupon.loaiGiamGia}" data-value="${coupon.giaTri}" data-max="${coupon.giaTriToiDa != null ? coupon.giaTriToiDa : 0}" data-min-order="${coupon.donHangToiThieu != null ? coupon.donHangToiThieu : 0}"><c:out value="${coupon.maGiamGia}"/> · <c:out value="${coupon.loaiGiamGia}"/> <fmt:formatNumber value="${coupon.giaTri}" groupingUsed="true"/><c:if test="${coupon.loaiGiamGia eq 'Phần trăm' or coupon.loaiGiamGia eq 'PHAN_TRAM'}">%</c:if><c:if test="${coupon.loaiGiamGia ne 'Phần trăm' and coupon.loaiGiamGia ne 'PHAN_TRAM'}"> đ</c:if> · còn ${coupon.soLuotConDung} lượt</option></c:forEach></select><div id="serviceCouponHint" class="form-text text-muted mt-1"></div></div>
                <div class="col-lg-4 col-md-4"><label class="form-label fw-semibold">Thời gian sử dụng</label><input class="form-control" type="datetime-local" name="thoi_gian_su_dung"></div>
                <div class="col-12 d-flex justify-content-end"><button class="btn btn-primary" type="submit"><i class="fa-solid fa-floppy-disk me-1"></i> Lưu sử dụng dịch vụ</button></div>
            </form>
        </div>
    </section>
</main>
<script src="${pageContext.request.contextPath}/js/coupon-suggest.js?v=20261210-1"></script>
<script>
(() => {
    const bookingSelect = document.getElementById('bookingSelect');
    const quantity = document.getElementById('usageQuantity');
    const subtotal = document.getElementById('usageSubtotal');
    const couponSelect = document.getElementById('serviceCoupon');
    const couponHint = document.getElementById('serviceCouponHint');
    if (!quantity || !subtotal) return;
    const unitPrice = Number('${dv.don_gia}') || 0;
    const refreshCoupons = couponSelect ? window.initServiceCouponSuggester?.({
        selectEl: couponSelect,
        hintEl: couponHint,
        getContext: () => {
            const selectedBooking = bookingSelect?.selectedOptions[0];
            const hasBooking = Boolean(bookingSelect && bookingSelect.value);
            return {
                subtotal: Number(subtotal.value) || 0,
                tierPercent: hasBooking ? Number(selectedBooking?.dataset.tierPercent || 0) : 0,
                baseOrderTotal: hasBooking && selectedBooking?.dataset.baseTotal !== '' ? Number(selectedBooking.dataset.baseTotal) : null,
                eligibleCodes: hasBooking ? (selectedBooking?.dataset.eligibleCoupons ?? '') : null
            };
        }
    }) : null;
    const updateTotal = () => {
        subtotal.value = Math.round(unitPrice * Math.max(1, Number(quantity.value) || 1));
        refreshCoupons?.();
    };
    bookingSelect?.addEventListener('change', () => refreshCoupons?.());
    quantity.addEventListener('input', updateTotal);
    updateTotal();
})();
</script>
<%@ include file="/layout/footer.jspf" %>


