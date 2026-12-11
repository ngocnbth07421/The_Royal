<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="tieuDe" value="Bảng lương"/>
<c:set var="menu" value="tai-chinh"/>
<c:set var="useBootstrap" value="true"/>
<%@ include file="/layout/header.jspf" %>
<div class="container-fluid legacy-page py-3">
    <c:if test="${not empty thongBao}"><div class="alert alert-success alert-dismissible fade show"><c:out value="${thongBao}"/><button class="btn-close" data-bs-dismiss="alert"></button></div></c:if>
    <c:if test="${not empty loi}"><div class="alert alert-danger alert-dismissible fade show"><c:out value="${loi}"/><button class="btn-close" data-bs-dismiss="alert"></button></div></c:if>

    <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-4">
        <h2 class="fw-bold"><i class="fa-solid fa-users text-success me-1"></i>Bảng lương</h2>
        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/quan-ly-tai-chinh"><i class="fa-solid fa-arrow-left me-1"></i>Quản lý thu chi</a>
    </div>

    <div class="card shadow-sm mb-4">
        <div class="card-header fw-bold"><i class="fa-solid fa-calendar-check me-2 text-success"></i>Lọc bảng lương theo kỳ</div>
        <div class="card-body">
            <form method="get" action="${pageContext.request.contextPath}/quan-ly-tai-chinh/bang-luong" class="row g-3 align-items-end" id="salaryPeriodForm">
                <div class="col-lg-3 col-md-5"><label class="form-label" for="kyBaoCao">Khoảng thời gian</label><select class="form-select" id="kyBaoCao" name="ky"><option value="ALL" ${kyBaoCao == 'ALL' ? 'selected' : ''}>Từ trước đến nay</option><option value="DAY" ${kyBaoCao == 'DAY' ? 'selected' : ''}>Theo ngày</option><option value="MONTH" ${kyBaoCao == 'MONTH' ? 'selected' : ''}>Theo tháng</option><option value="QUARTER" ${kyBaoCao == 'QUARTER' ? 'selected' : ''}>Theo quý</option><option value="YEAR" ${kyBaoCao == 'YEAR' ? 'selected' : ''}>Theo năm</option><option value="CUSTOM" ${kyBaoCao == 'CUSTOM' ? 'selected' : ''}>Tùy chọn khoảng ngày</option></select></div>
                <div class="col-lg-3 col-md-5" data-period-control="DAY"><label class="form-label" for="ngayBaoCao">Ngày</label><input class="form-control" type="date" id="ngayBaoCao" name="ngay" data-native-date-picker min="2026-01-01" max="${ngayMacDinh}" value="${not empty param.ngay ? param.ngay : ngayMacDinh}" required></div>
                <div class="col-lg-3 col-md-5" data-period-control="MONTH"><label class="form-label" for="thangBaoCao">Tháng</label><input class="form-control" type="month" id="thangBaoCao" name="thang" min="2026-01" max="${thangBaoCao}" value="${not empty param.thang ? param.thang : thangBaoCao}" required></div>
                <div class="col-lg-3 col-md-5" data-period-control="QUARTER"><label class="form-label" for="quyBaoCao">Quý</label><select class="form-select" id="quyBaoCao" name="quy"><option value="1" ${param.quy == '1' or (empty param.quy and quyHienTai == 1) ? 'selected' : ''}>Quý 1</option><option value="2" ${param.quy == '2' or (empty param.quy and quyHienTai == 2) ? 'selected' : ''}>Quý 2</option><option value="3" ${param.quy == '3' or (empty param.quy and quyHienTai == 3) ? 'selected' : ''}>Quý 3</option><option value="4" ${param.quy == '4' or (empty param.quy and quyHienTai == 4) ? 'selected' : ''}>Quý 4</option></select></div>
                <div class="col-lg-2 col-md-3" data-period-control="QUARTER"><label class="form-label" for="namQuy">Năm</label><input class="form-control" type="number" id="namQuy" name="namQuy" min="2026" max="${namHienTai}" value="${not empty param.namQuy ? param.namQuy : namHienTai}" required></div>
                <div class="col-lg-2 col-md-3" data-period-control="YEAR"><label class="form-label" for="namBaoCao">Năm</label><input class="form-control" type="number" id="namBaoCao" name="nam" min="2026" max="${namHienTai}" value="${not empty param.nam ? param.nam : namHienTai}" required></div>
                <div class="col-lg-3 col-md-5" data-period-control="CUSTOM"><label class="form-label" for="tuNgay">Từ ngày</label><input class="form-control" type="date" id="tuNgay" name="tuNgay" data-native-date-picker min="2026-01-01" value="${param.tuNgay}" max="${ngayMacDinh}" required></div>
                <div class="col-lg-3 col-md-5" data-period-control="CUSTOM"><label class="form-label" for="denNgay">Đến ngày</label><input class="form-control" type="date" id="denNgay" name="denNgay" data-native-date-picker min="2026-01-01" value="${param.denNgay}" max="${ngayMacDinh}" required></div>
                <div class="col-lg-2 col-md-3"><button class="btn btn-success" type="submit"><i class="fa-solid fa-filter me-1"></i>Xem bảng lương</button></div>
            </form>
        </div>
    </div>

    <div class="card shadow-sm mb-4">
        <div class="card-header fw-bold"><i class="fa-solid fa-plus me-2 text-success"></i>Nhập lương theo tháng</div>
        <div class="card-body">
            <form method="post" action="${pageContext.request.contextPath}/quan-ly-tai-chinh/bang-luong" class="row g-3 align-items-end" id="payrollEntryForm">
                <input type="hidden" name="action" value="ghiNhanBangLuong">
                <div class="col-xl-3 col-md-6"><label class="form-label" for="thangLuong">Tháng lương</label><input class="form-control" type="month" id="thangLuong" name="thangLuong" min="2026-01" max="${thangHienTai}" value="${thangHienTai}" required></div>
                <div class="col-xl-3 col-md-6"><label class="form-label" for="nhanVienLuong">Nhân viên</label><select class="form-select" id="nhanVienLuong" name="idNhanVien" required><option value="">Chọn nhân viên</option><c:forEach items="${danhSachNhanVien}" var="nv"><option value="${nv.idNhanVien}" data-base="${nv.luongCoBan}" data-allowance="${nv.phuCap}" data-deduction="${nv.khauTru}"><c:out value="${nv.maNhanVien}"/> · <c:out value="${nv.hoTen}"/></option></c:forEach></select></div>
                <div class="col-xl-2 col-md-4"><label class="form-label" for="luongCoBan">Lương cơ bản (₫)</label><input class="form-control" type="text" inputmode="numeric" id="luongCoBan" name="luongCoBan" data-payroll-amount required placeholder="Nhập lương"></div>
                <div class="col-xl-1 col-md-4"><label class="form-label" for="phuCap">Phụ cấp (₫)</label><input class="form-control" type="text" inputmode="numeric" id="phuCap" name="phuCap" data-payroll-amount value="0"></div>
                <div class="col-xl-1 col-md-4"><label class="form-label" for="khauTru">Khấu trừ (₫)</label><input class="form-control" type="text" inputmode="numeric" id="khauTru" name="khauTru" data-payroll-amount value="0"></div>
                <div class="col-xl-2 col-md-6"><label class="form-label" for="trangThaiLuong">Trạng thái</label><select class="form-select" id="trangThaiLuong" name="trangThaiLuong" required><option value="Chờ cập nhật">Chờ cập nhật</option><option value="Đã xác nhận">Đã xác nhận</option></select></div>
                <div class="col-12 d-flex justify-content-end"><button class="btn btn-success" type="submit"><i class="fa-solid fa-floppy-disk me-1"></i>Lưu bảng lương</button></div>
                <div class="col-12"><small class="text-muted">Mỗi nhân viên có một bảng lương trong tháng; lưu lại sẽ cập nhật bản ghi của tháng đó. Lương chỉ được tính vào chi phí sau khi xác nhận.</small></div>
            </form>
        </div>
    </div>

    <div class="card shadow-sm">
        <div class="card-header fw-bold d-flex justify-content-between align-items-center flex-wrap gap-2"><span><i class="fa-solid fa-users me-2"></i>Bảng lương · <c:out value="${kyBaoCaoLabel}"/></span><span class="badge bg-light text-dark"><c:out value="${empty bangLuongThang ? 0 : bangLuongThang.size()}"/> nhân viên</span></div>
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light"><tr><th>Nhân viên</th><th>Trạng thái</th><th class="text-end">Lương cơ bản</th><th class="text-end">Phụ cấp</th><th class="text-end">Khấu trừ</th><th class="text-end">Thực nhận</th></tr></thead>
                <tbody>
                <c:forEach items="${bangLuongThang}" var="luong">
                    <tr><td><c:out value="${luong.nhanVien.hoTen}"/></td><td><span class="badge ${luong.trangThai eq 'Đã xác nhận' ? 'bg-success' : 'bg-warning text-dark'}"><c:out value="${luong.trangThai}"/></span></td><td class="text-end"><fmt:formatNumber value="${luong.luongCoBan}" groupingUsed="true"/> ₫</td><td class="text-end"><fmt:formatNumber value="${luong.phuCap}" groupingUsed="true"/> ₫</td><td class="text-end"><fmt:formatNumber value="${luong.khauTru}" groupingUsed="true"/> ₫</td><td class="text-end fw-bold"><fmt:formatNumber value="${luong.luongTong}" groupingUsed="true"/> ₫</td></tr>
                </c:forEach>
                <c:if test="${empty bangLuongThang}"><tr><td colspan="6" class="text-center text-muted py-4">Chưa có bảng lương trong kỳ này.</td></tr></c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>
<script>
(() => {
    const form = document.getElementById('salaryPeriodForm');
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
(() => {
    const employee = document.getElementById('nhanVienLuong');
    const form = document.getElementById('payrollEntryForm');
    const amounts = [...document.querySelectorAll('[data-payroll-amount]')];
    const digitsOnly = value => value.replace(/\D/g, '');
    const format = value => value.replace(/\B(?=(\d{3})+(?!\d))/g, '.');
    if (!form) return;
    employee?.addEventListener('change', () => {
        const option = employee.selectedOptions[0];
        if (!option || !option.value) return;
        document.getElementById('luongCoBan').value = format(digitsOnly(option.dataset.base || ''));
        document.getElementById('phuCap').value = format(digitsOnly(option.dataset.allowance || '0')) || '0';
        document.getElementById('khauTru').value = format(digitsOnly(option.dataset.deduction || '0')) || '0';
    });
    amounts.forEach(input => {
        input.addEventListener('focus', () => { input.value = digitsOnly(input.value); });
        input.addEventListener('input', () => { input.value = digitsOnly(input.value); });
        input.addEventListener('blur', () => { input.value = format(digitsOnly(input.value)); });
    });
    form.addEventListener('submit', () => amounts.forEach(input => { input.value = digitsOnly(input.value); }));
})();
</script>
<%@ include file="/layout/footer.jspf" %>
