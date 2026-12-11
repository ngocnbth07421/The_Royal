<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="tieuDe" value="Nạp tiền thẻ thành viên"/><c:set var="menu" value="thanh-toan"/><c:set var="useBootstrap" value="true"/>
<%@ include file="/layout/header.jspf" %>
<div class="container-fluid legacy-page py-3">
    <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3"><div><h1 class="h3 mb-1">Nạp tiền vào thẻ thành viên</h1><p class="text-muted mb-0">Quét mã thẻ hoặc tìm khách bằng tên, email, số điện thoại.</p></div><a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/thanh-toan"><i class="fa-solid fa-arrow-left"></i> Danh sách thanh toán</a></div>
    <c:if test="${not empty thongBao}"><div class="alert alert-success"><c:out value="${thongBao}"/></div></c:if><c:if test="${not empty loi}"><div class="alert alert-danger"><c:out value="${loi}"/></div></c:if>
    <section class="card shadow-sm mb-4"><div class="card-header bg-light fw-bold">Tìm thẻ thành viên</div><div class="card-body">
        <form id="memberSearchForm" method="get" action="${pageContext.request.contextPath}/thanh-toan/nap-the" class="row g-2 align-items-end">
            <div class="col-lg-8"><label class="form-label fw-semibold" for="tuKhoaThe">ID/mã QR thẻ, tên, email hoặc số điện thoại</label><input class="form-control" id="tuKhoaThe" name="tuKhoaThe" value="<c:out value='${tuKhoaThe}'/>" placeholder="Quét mã QR hoặc nhập thông tin khách" autocomplete="off"></div>
            <div class="col-lg-2"><button class="btn btn-primary w-100" type="submit"><i class="fa-solid fa-search"></i> Tìm thẻ</button></div>
            <div class="col-lg-2"><button class="btn btn-outline-success w-100" id="startQrScan" type="button"><i class="fa-solid fa-camera"></i> Quét QR</button></div>
        </form>
        <div id="qrScanPanel" class="mt-3" hidden><video id="qrVideo" playsinline style="width:min(100%,420px);border-radius:12px;background:#222"></video><div id="qrScanMessage" class="small text-muted mt-2">Đưa mã QR thẻ vào camera.</div><button class="btn btn-sm btn-outline-secondary mt-2" id="stopQrScan" type="button">Dừng camera</button></div>
    </div></section>

    <c:if test="${not empty tuKhoaThe}">
        <section class="card shadow-sm mb-4"><div class="card-header bg-secondary text-white fw-bold">Thẻ phù hợp <span class="badge bg-light text-dark">${dsTheNap.size()}</span></div><div class="card-body">
            <c:choose><c:when test="${empty dsTheNap}"><div class="text-center text-muted py-3">Không tìm thấy thẻ đang hoạt động phù hợp.</div></c:when><c:otherwise>
                <form method="post" action="${pageContext.request.contextPath}/thanh-toan/nap-the" class="row g-3 align-items-end">
                    <input type="hidden" name="action" value="napTien">
                    <div class="col-12"><label class="form-label fw-semibold" for="idThe">Chọn thẻ</label><select class="form-select" name="idThe" id="idThe" required><option value="">-- Chọn thẻ thành viên --</option><c:forEach items="${dsTheNap}" var="the"><option value="${the.id}" ${dsTheNap.size() == 1 ? 'selected' : ''} data-name="<c:out value='${the.khachHang.hoTen}'/>" data-phone="<c:out value='${the.khachHang.soDienThoai}'/>" data-email="<c:out value='${the.khachHang.email}'/>" data-tier="<c:out value='${the.hangThanhVien != null ? the.hangThanhVien.tenHangThanhVien : "Chưa xếp hạng"}'/>" data-balance="<fmt:formatNumber value='${the.soDu}' groupingUsed='true'/> ₫"><c:out value="${the.khachHang.hoTen}"/> · <c:out value="${the.khachHang.soDienThoai}"/></option></c:forEach></select></div>
                    <div class="col-12" id="selectedCardInfo" hidden><div class="alert alert-light border mb-0 small"><strong id="cardInfoName"></strong> · SĐT: <span id="cardInfoPhone"></span> · Email: <span id="cardInfoEmail"></span> · Hạng thành viên: <span id="cardInfoTier"></span> · Số dư thẻ: <strong class="text-success" id="cardInfoBalance"></strong></div></div>
                    <div class="col-md-4"><label class="form-label fw-semibold" for="soTien">Số tiền muốn nạp (VND)</label><input class="form-control" type="text" inputmode="numeric" data-money-input name="soTien" id="soTien" required placeholder="Ví dụ: 100.000"></div>
                    <div class="col-md-4"><label class="form-label fw-semibold" for="phuongThuc">Phương thức thanh toán</label><select class="form-select" name="phuongThuc" id="phuongThuc" required><option value="">-- Chọn phương thức --</option><option value="Tiền mặt">Tiền mặt</option><option value="VNPay">VNPay</option></select></div>
                    <div class="col-md-4"><button class="btn btn-primary w-100" type="submit" onclick="return confirm(document.getElementById('phuongThuc')?.value === 'VNPay' ? 'Chuyển sang cổng thanh toán VNPay để nạp tiền vào thẻ?' : 'Xác nhận đã nhận tiền và nạp vào thẻ đã chọn?')"><i class="fa-solid fa-wallet"></i> Xác nhận nạp tiền</button></div>
                </form>
            </c:otherwise></c:choose>
        </div></section>
    </c:if>
</div>
<script src="${pageContext.request.contextPath}/js/money-input.js?v=20261211-1"></script>
<script src="${pageContext.request.contextPath}/js/qr-scan.js?v=20261210-2"></script>
<script>
window.setupQrScan({inputId:'tuKhoaThe',buttonId:'startQrScan',panelId:'qrScanPanel',videoId:'qrVideo',messageId:'qrScanMessage',stopId:'stopQrScan',formId:'memberSearchForm'});
(() => {
    const select = document.getElementById('idThe');
    const info = document.getElementById('selectedCardInfo');
    if (!select || !info) return;
    const render = () => {
        const opt = select.selectedOptions[0];
        if (!opt || !opt.value) { info.hidden = true; return; }
        document.getElementById('cardInfoName').textContent = opt.dataset.name || '';
        document.getElementById('cardInfoTier').textContent = opt.dataset.tier || '';
        document.getElementById('cardInfoPhone').textContent = opt.dataset.phone || '—';
        document.getElementById('cardInfoEmail').textContent = opt.dataset.email || '—';
        document.getElementById('cardInfoBalance').textContent = opt.dataset.balance || '0 ₫';
        info.hidden = false;
    };
    select.addEventListener('change', render);
    render();
})();
</script>
<%@ include file="/layout/footer.jspf" %>
