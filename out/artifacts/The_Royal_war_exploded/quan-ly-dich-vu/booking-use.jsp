<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="useBootstrap" value="true"/>
<%@ include file="/layout/header.jspf" %>
<main class="container-fluid legacy-page py-4" style="max-width:1120px">
    <div class="d-flex justify-content-between align-items-center gap-3 flex-wrap mb-4">
        <div><div class="text-uppercase small fw-semibold text-success mb-1">Sơ đồ đặt phòng</div><h1 class="h3 mb-0">Thêm dịch vụ cho khách đang lưu trú</h1>
            <c:if test="${not empty booking}"><p class="text-muted mb-0 mt-2">Đơn <strong><c:out value="${booking.maDatPhong}"/></strong> · <c:out value="${booking.khachHang.hoTen}"/></p></c:if>
        </div>
        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/so-do-phong?openRoomId=${roomId}"><i class="fa-solid fa-arrow-left"></i> Quay lại sơ đồ phòng</a>
    </div>
    <c:if test="${not empty errorMessage}"><div class="alert alert-danger"><c:out value="${errorMessage}"/></div></c:if>
    <c:choose>
        <c:when test="${empty booking}"><div class="alert alert-warning">Đơn hoặc phòng không còn ở trạng thái lưu trú. Hãy quay lại sơ đồ và tải lại dữ liệu.</div></c:when>
        <c:otherwise>
            <section class="card border-0 shadow-sm rounded-4">
                <div class="card-header bg-light border-bottom py-3 px-4"><h2 class="h5 mb-0"><i class="fa-solid fa-concierge-bell text-success me-2"></i>Thông tin sử dụng dịch vụ</h2></div>
                <div class="card-body p-4">
                    <form method="post" action="${pageContext.request.contextPath}/quan-ly-dich-vu/sddv-add" class="row g-3 align-items-end">
                        <input type="hidden" name="roomMapReturn" value="true">
                        <input type="hidden" name="id_dat_phong" value="${booking.id}">
                        <input type="hidden" name="roomId" value="${roomId}">
                        <div class="col-lg-6 col-md-6"><label class="form-label fw-semibold" for="serviceId">Dịch vụ</label>
                            <select class="form-select" name="id_dich_vu" id="serviceId" required><option value="">-- Chọn dịch vụ --</option>
                                <c:forEach var="service" items="${activeServices}"><option value="${service.id_dich_vu}" data-price="${service.don_gia}"><c:out value="${service.ma_dich_vu}"/> · <c:out value="${service.ten_dich_vu}"/> · <fmt:formatNumber value="${service.don_gia}" groupingUsed="true"/> ₫ / <c:out value="${service.don_vi_tinh}"/></option></c:forEach>
                            </select>
                        </div>
                        <div class="col-lg-2 col-md-3"><label class="form-label fw-semibold" for="usageQuantity">Số lượng</label><input class="form-control" type="number" name="so_luong" id="usageQuantity" min="1" step="1" value="1" required></div>
                        <div class="col-lg-4 col-md-3"><label class="form-label fw-semibold" for="usageSubtotal">Thành tiền</label><div class="input-group"><input class="form-control" type="number" name="thanh_tien" id="usageSubtotal" value="0" readonly><span class="input-group-text">₫</span></div></div>
                        <input type="hidden" name="tien_giam_gia" value="0">
                        <div class="col-lg-6"><label class="form-label fw-semibold" for="serviceCoupon">Mã giảm giá dịch vụ</label>
                            <select class="form-select" id="serviceCoupon" name="maGiamGiaDichVu"
                                    data-tier-percent="${bookingCouponHint != null ? bookingCouponHint.tierServicePercent : 0}"
                                    data-base-total="${bookingCouponHint != null ? bookingCouponHint.baseOrderTotal : 0}"
                                    data-eligible-coupons="${bookingCouponHint != null ? bookingCouponHint.eligibleCouponCodesJoined : ''}">
                                <option value="">Không áp dụng mã</option>
                                <c:forEach var="coupon" items="${serviceCoupons}">
                                    <option value="${coupon.maGiamGia}"
                                            data-type="${coupon.loaiGiamGia}"
                                            data-value="${coupon.giaTri}"
                                            data-max="${coupon.giaTriToiDa != null ? coupon.giaTriToiDa : 0}"
                                            data-min-order="${coupon.donHangToiThieu != null ? coupon.donHangToiThieu : 0}"><c:out value="${coupon.maGiamGia}"/> · <c:out value="${coupon.loaiGiamGia}"/> <fmt:formatNumber value="${coupon.giaTri}" groupingUsed="true"/><c:if test="${coupon.loaiGiamGia eq 'Phần trăm' or coupon.loaiGiamGia eq 'PHAN_TRAM'}">%</c:if><c:if test="${coupon.loaiGiamGia ne 'Phần trăm' and coupon.loaiGiamGia ne 'PHAN_TRAM'}"> ₫</c:if> · còn ${coupon.soLuotConDung} lượt</option>
                                </c:forEach>
                            </select>
                            <div id="serviceCouponHint" class="form-text text-muted mt-1"></div>
                        </div>
                        <div class="col-lg-6"><label class="form-label fw-semibold" for="usageTime">Thời gian sử dụng</label><input class="form-control" type="datetime-local" id="usageTime" name="thoi_gian_su_dung"></div>
                        <div class="col-12 d-flex justify-content-end pt-2"><button class="btn btn-primary" type="submit"><i class="fa-solid fa-floppy-disk me-1"></i> Lưu sử dụng dịch vụ</button></div>
                    </form>
                </div>
            </section>
        </c:otherwise>
    </c:choose>
</main>
<script src="${pageContext.request.contextPath}/js/coupon-suggest.js?v=20261210-1"></script>
<script>
(() => {
    const service = document.getElementById('serviceId');
    const quantity = document.getElementById('usageQuantity');
    const subtotal = document.getElementById('usageSubtotal');
    const couponSelect = document.getElementById('serviceCoupon');
    const couponHint = document.getElementById('serviceCouponHint');
    if (!service || !quantity || !subtotal) return;
    const refreshCoupons = couponSelect ? window.initServiceCouponSuggester?.({
        selectEl: couponSelect,
        hintEl: couponHint,
        getContext: () => ({
            subtotal: Number(subtotal.value) || 0,
            tierPercent: Number(couponSelect.dataset.tierPercent || 0),
            baseOrderTotal: couponSelect.dataset.baseTotal === '' ? null : Number(couponSelect.dataset.baseTotal),
            eligibleCodes: couponSelect.dataset.eligibleCoupons
        })
    }) : null;
    const updateTotal = () => {
        const price = Number(service.selectedOptions[0]?.dataset.price || 0);
        const count = Math.max(1, Math.trunc(Number(quantity.value) || 1));
        subtotal.value = Math.round(price * count);
        refreshCoupons?.();
    };
    service.addEventListener('change', updateTotal);
    quantity.addEventListener('input', updateTotal);
    updateTotal();
})();
</script>
<%@ include file="/layout/footer.jspf" %>
