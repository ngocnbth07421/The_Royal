<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="tieuDe" value="Quản lý thu chi"/>
<c:set var="menu" value="tai-chinh"/>
<c:set var="useBootstrap" value="true"/>
<%@ include file="/layout/header.jspf" %>
<div class="container-fluid legacy-page py-3">
    <c:if test="${not empty thongBao}"><div class="alert alert-success alert-dismissible fade show"><c:out value="${thongBao}"/><button class="btn-close" data-bs-dismiss="alert"></button></div></c:if>
    <c:if test="${not empty loi}"><div class="alert alert-danger alert-dismissible fade show"><c:out value="${loi}"/><button class="btn-close" data-bs-dismiss="alert"></button></div></c:if>

    <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-4">
        <h2 class="fw-bold"><i class="fa-solid fa-wallet text-success"></i> Quản lý thu chi</h2>
        <div class="d-flex flex-wrap gap-2">
            <a class="btn btn-success" href="${pageContext.request.contextPath}/quan-ly-tai-chinh/so-thu-chi"><i class="fa-solid fa-list me-1"></i>Sổ thu chi</a>
            <a class="btn btn-warning" href="${pageContext.request.contextPath}/quan-ly-tai-chinh/bang-luong"><i class="fa-solid fa-users me-1"></i>Bảng lương</a>
        </div>
    </div>

    <div class="row g-3 mb-4">
        <div class="col-xl-3 col-md-6"><div class="card shadow-sm h-100"><div class="card-body"><div class="text-muted">Tiền mặt đã thu · <c:out value="${kyBaoCaoLabel}"/></div><div class="fs-4 fw-bold text-success"><fmt:formatNumber value="${thongKeThanhToan.tienMat}" groupingUsed="true"/> ₫</div></div></div></div>
        <div class="col-xl-3 col-md-6"><div class="card shadow-sm h-100"><div class="card-body"><div class="text-muted">Chuyển khoản / VNPay · <c:out value="${kyBaoCaoLabel}"/></div><div class="fs-4 fw-bold text-primary"><fmt:formatNumber value="${thongKeThanhToan.chuyenKhoan}" groupingUsed="true"/> ₫</div></div></div></div>
        <div class="col-xl-3 col-md-6"><div class="card shadow-sm h-100"><div class="card-body"><div class="text-muted">Nạp thẻ thành viên · <c:out value="${kyBaoCaoLabel}"/></div><div class="fs-4 fw-bold"><fmt:formatNumber value="${thongKeThanhToan.the}" groupingUsed="true"/> ₫</div></div></div></div>
        <div class="col-xl-3 col-md-6"><div class="card shadow-sm h-100"><div class="card-body"><div class="text-muted">Tổng thanh toán thành công · <c:out value="${kyBaoCaoLabel}"/></div><div class="fs-4 fw-bold"><fmt:formatNumber value="${thongKeThanhToan.tong}" groupingUsed="true"/> ₫</div></div></div></div>
    </div>

    <div class="card shadow-sm mb-4">
        <div class="card-header fw-bold"><i class="fa-solid fa-calendar-check me-2 text-success"></i>Tổng kết tài chính theo kỳ</div>
        <div class="card-body">
            <form method="get" action="${pageContext.request.contextPath}/quan-ly-tai-chinh" class="row g-3 align-items-end mb-3" id="reportPeriodForm">
                <div class="col-lg-3 col-md-5"><label class="form-label" for="kyBaoCao">Khoảng thời gian</label><select class="form-select" id="kyBaoCao" name="ky"><option value="ALL" ${kyBaoCao == 'ALL' ? 'selected' : ''}>Từ trước đến nay</option><option value="DAY" ${kyBaoCao == 'DAY' ? 'selected' : ''}>Theo ngày</option><option value="MONTH" ${kyBaoCao == 'MONTH' ? 'selected' : ''}>Theo tháng</option><option value="QUARTER" ${kyBaoCao == 'QUARTER' ? 'selected' : ''}>Theo quý</option><option value="YEAR" ${kyBaoCao == 'YEAR' ? 'selected' : ''}>Theo năm</option><option value="CUSTOM" ${kyBaoCao == 'CUSTOM' ? 'selected' : ''}>Tùy chọn khoảng ngày</option></select></div>
                <div class="col-lg-3 col-md-5" data-period-control="DAY"><label class="form-label" for="ngayBaoCao">Ngày</label><input class="form-control" type="date" id="ngayBaoCao" name="ngay" data-native-date-picker min="2026-01-01" max="${ngayMacDinh}" value="${not empty param.ngay ? param.ngay : ngayMacDinh}" required></div>
                <div class="col-lg-3 col-md-5" data-period-control="MONTH"><label class="form-label" for="thangBaoCao">Tháng</label><input class="form-control" type="month" id="thangBaoCao" name="thang" min="2026-01" max="${thangBaoCao}" value="${not empty param.thang ? param.thang : thangBaoCao}" required></div>
                <div class="col-lg-3 col-md-5" data-period-control="QUARTER"><label class="form-label" for="quyBaoCao">Quý</label><select class="form-select" id="quyBaoCao" name="quy"><option value="1" ${param.quy == '1' or (empty param.quy and quyHienTai == 1) ? 'selected' : ''}>Quý 1</option><option value="2" ${param.quy == '2' or (empty param.quy and quyHienTai == 2) ? 'selected' : ''}>Quý 2</option><option value="3" ${param.quy == '3' or (empty param.quy and quyHienTai == 3) ? 'selected' : ''}>Quý 3</option><option value="4" ${param.quy == '4' or (empty param.quy and quyHienTai == 4) ? 'selected' : ''}>Quý 4</option></select></div>
                <div class="col-lg-2 col-md-3" data-period-control="QUARTER"><label class="form-label" for="namQuy">Năm</label><input class="form-control" type="number" id="namQuy" name="namQuy" min="2026" max="${namHienTai}" value="${not empty param.namQuy ? param.namQuy : namHienTai}" required></div>
                <div class="col-lg-2 col-md-3" data-period-control="YEAR"><label class="form-label" for="namBaoCao">Năm</label><input class="form-control" type="number" id="namBaoCao" name="nam" min="2026" max="${namHienTai}" value="${not empty param.nam ? param.nam : namHienTai}" required></div>
                <div class="col-lg-3 col-md-5" data-period-control="CUSTOM"><label class="form-label" for="tuNgay">Từ ngày</label><input class="form-control" type="date" id="tuNgay" name="tuNgay" data-native-date-picker min="2026-01-01" value="${param.tuNgay}" max="${ngayMacDinh}" required></div>
                <div class="col-lg-3 col-md-5" data-period-control="CUSTOM"><label class="form-label" for="denNgay">Đến ngày</label><input class="form-control" type="date" id="denNgay" name="denNgay" data-native-date-picker min="2026-01-01" value="${param.denNgay}" max="${ngayMacDinh}" required></div>
                <div class="col-lg-2 col-md-3"><button class="btn btn-outline-success" type="submit"><i class="fa-solid fa-filter me-1"></i>Xem báo cáo</button></div>
                <div class="col-12"><small class="text-muted">Doanh thu tháng đã kết thúc tự ghi tổng kết một lần vào sổ thu chi.</small></div>
            </form>
            <div class="row g-3">
                <div class="col-xl col-md-4"><div class="border rounded p-3 h-100"><div class="text-muted">Doanh thu · <c:out value="${kyBaoCaoLabel}"/></div><strong class="text-success"><fmt:formatNumber value="${doanhThuThang}" groupingUsed="true"/> ₫</strong></div></div>
                <div class="col-xl col-md-4"><div class="border rounded p-3 h-100"><div class="text-muted">Thu nhập nhập tay · <c:out value="${kyBaoCaoLabel}"/></div><strong class="text-success"><fmt:formatNumber value="${thuNhapThuCongThang}" groupingUsed="true"/> ₫</strong></div></div>
                <div class="col-xl col-md-4"><div class="border rounded p-3 h-100"><div class="text-muted">Chi phí nhập tay · <c:out value="${kyBaoCaoLabel}"/></div><strong><fmt:formatNumber value="${chiPhiThuCongThang}" groupingUsed="true"/> ₫</strong></div></div>
                <div class="col-xl col-md-4"><div class="border rounded p-3 h-100"><div class="text-muted">Lương đã xác nhận · <c:out value="${kyBaoCaoLabel}"/></div><strong><fmt:formatNumber value="${luongDaXacNhanThang}" groupingUsed="true"/> ₫</strong></div></div>
                <div class="col-xl col-md-4"><div class="border rounded p-3 h-100"><div class="text-muted">Tổng chi phí</div><strong><fmt:formatNumber value="${chiPhiThuCongThang + luongDaXacNhanThang}" groupingUsed="true"/> ₫</strong></div></div>
                <div class="col-xl col-md-4"><div class="border rounded p-3 h-100"><div class="text-muted">Chênh lệch thu − chi</div><strong><fmt:formatNumber value="${doanhThuThang - chiPhiThuCongThang - luongDaXacNhanThang}" groupingUsed="true"/> ₫</strong></div></div>
            </div>
        </div>
    </div>

</div>
<script>
(() => {
    const form = document.getElementById('reportPeriodForm');
    const period = document.getElementById('kyBaoCao');
    if (!form || !period) return;
    const update = () => form.querySelectorAll('[data-period-control]').forEach(group => {
        const active = group.dataset.periodControl === period.value;
        group.hidden = !active;
        group.querySelectorAll('input,select').forEach(input => input.disabled = !active);
    });
    period.addEventListener('change', update);
    update();
})();
</script>
<%@ include file="/layout/footer.jspf" %>
