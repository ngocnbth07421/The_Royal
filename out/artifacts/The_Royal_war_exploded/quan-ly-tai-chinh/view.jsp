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
            <a class="btn btn-outline-success" href="#soThuChi"><i class="fa-solid fa-list me-1"></i>Sổ thu chi</a>
            <a class="btn btn-outline-primary" href="${pageContext.request.contextPath}/quan-ly-tai-chinh/bang-luong"><i class="fa-solid fa-users me-1"></i>Bảng lương</a>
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
                <div class="col-xl col-md-4"><div class="border rounded p-3 h-100"><div class="text-muted">Chi phí nhập tay · <c:out value="${kyBaoCaoLabel}"/></div><strong><fmt:formatNumber value="${chiPhiThuCongThang}" groupingUsed="true"/> ₫</strong></div></div>
                <div class="col-xl col-md-4"><div class="border rounded p-3 h-100"><div class="text-muted">Lương đã xác nhận · <c:out value="${kyBaoCaoLabel}"/></div><strong><fmt:formatNumber value="${luongDaXacNhanThang}" groupingUsed="true"/> ₫</strong></div></div>
                <div class="col-xl col-md-4"><div class="border rounded p-3 h-100"><div class="text-muted">Tổng chi phí</div><strong><fmt:formatNumber value="${chiPhiThuCongThang + luongDaXacNhanThang}" groupingUsed="true"/> ₫</strong></div></div>
                <div class="col-xl col-md-4"><div class="border rounded p-3 h-100"><div class="text-muted">Chênh lệch thu − chi</div><strong><fmt:formatNumber value="${doanhThuThang - chiPhiThuCongThang - luongDaXacNhanThang}" groupingUsed="true"/> ₫</strong></div></div>
            </div>
        </div>
    </div>

    <div class="card shadow-sm" id="soThuChi">
        <div class="card-header fw-bold d-flex justify-content-between align-items-center flex-wrap gap-2"><div><i class="fa-solid fa-list me-2"></i>Sổ thu chi <span class="badge bg-light text-dark"><c:out value="${tongGiaoDichThuChi}"/> giao dịch</span></div><div class="d-flex gap-2"><button class="btn btn-sm btn-light" type="button" data-bs-toggle="modal" data-bs-target="#taoThuChiModal"><i class="fa-solid fa-plus me-1"></i>Tạo thu chi</button><button class="btn btn-sm btn-outline-light" type="button" data-bs-toggle="modal" data-bs-target="#taoDanhMucModal"><i class="fa-solid fa-folder-plus me-1"></i>Tạo danh mục</button></div></div>
        <div class="card-body border-bottom">
            <form method="get" action="${pageContext.request.contextPath}/quan-ly-tai-chinh" class="row g-3 align-items-end" id="giaoDichFilterForm">
                <input type="hidden" name="ky" value="${kyBaoCao}"><input type="hidden" name="ngay" value="${param.ngay}"><input type="hidden" name="thang" value="${param.thang}"><input type="hidden" name="quy" value="${param.quy}"><input type="hidden" name="namQuy" value="${param.namQuy}"><input type="hidden" name="nam" value="${param.nam}"><input type="hidden" name="tuNgay" value="${param.tuNgay}"><input type="hidden" name="denNgay" value="${param.denNgay}"><input type="hidden" name="trangThuChi" value="1">
                <div class="col-xl-3 col-md-6"><label class="form-label" for="tuKhoaThuChi">Tìm nội dung, danh mục hoặc mã</label><input class="form-control" id="tuKhoaThuChi" name="tuKhoaThuChi" value="<c:out value='${tuKhoaThuChi}'/>" placeholder="Nhập từ khóa hoặc mã giao dịch"></div>
                <div class="col-xl-2 col-md-6"><label class="form-label" for="loaiGiaoDichLoc">Loại giao dịch</label><select class="form-select" id="loaiGiaoDichLoc" name="loaiGiaoDichLoc"><option value="">Tất cả</option><option value="THU" ${loaiGiaoDichLoc == 'THU' ? 'selected' : ''}>Thu</option><option value="CHI" ${loaiGiaoDichLoc == 'CHI' ? 'selected' : ''}>Chi</option></select></div>
                <div class="col-xl-2 col-md-6"><label class="form-label" for="danhMucLoc">Danh mục</label><select class="form-select" id="danhMucLoc" name="danhMucLoc"><option value="">Tất cả danh mục</option><c:forEach items="${danhMucThuChi}" var="dm"><option value="${dm.idDanhMuc}" ${danhMucLoc == dm.idDanhMuc ? 'selected' : ''}><c:out value="${dm.tenDanhMuc}"/></option></c:forEach></select></div>
                <div class="col-xl-2 col-md-6"><label class="form-label" for="tuNgayThuChi">Từ ngày</label><input class="form-control" type="date" id="tuNgayThuChi" name="tuNgayThuChi" data-native-date-picker min="2026-01-01" value="${tuNgayThuChi}" max="${ngayMacDinh}"></div>
                <div class="col-xl-2 col-md-6"><label class="form-label" for="denNgayThuChi">Đến ngày</label><input class="form-control" type="date" id="denNgayThuChi" name="denNgayThuChi" data-native-date-picker min="2026-01-01" value="${denNgayThuChi}" max="${ngayMacDinh}"></div>
                <div class="col-xl-1 col-md-6"><label class="form-label" for="kichThuocThuChi">Số dòng</label><select class="form-select" id="kichThuocThuChi" name="kichThuocThuChi"><option value="10" ${kichThuocThuChi == 10 ? 'selected' : ''}>10</option><option value="20" ${kichThuocThuChi == 20 ? 'selected' : ''}>20</option><option value="50" ${kichThuocThuChi == 50 ? 'selected' : ''}>50</option></select></div>
                <div class="col-12 d-flex justify-content-end gap-2"><c:url var="xoaLocThuChiUrl" value="/quan-ly-tai-chinh"><c:param name="ky" value="${kyBaoCao}"/><c:if test="${not empty param.ngay}"><c:param name="ngay" value="${param.ngay}"/></c:if><c:if test="${not empty param.thang}"><c:param name="thang" value="${param.thang}"/></c:if><c:if test="${not empty param.quy}"><c:param name="quy" value="${param.quy}"/></c:if><c:if test="${not empty param.namQuy}"><c:param name="namQuy" value="${param.namQuy}"/></c:if><c:if test="${not empty param.nam}"><c:param name="nam" value="${param.nam}"/></c:if><c:if test="${not empty param.tuNgay}"><c:param name="tuNgay" value="${param.tuNgay}"/></c:if><c:if test="${not empty param.denNgay}"><c:param name="denNgay" value="${param.denNgay}"/></c:if></c:url><a class="btn btn-outline-secondary" href="${xoaLocThuChiUrl}"><i class="fa-solid fa-rotate-left me-1"></i>Xóa lọc</a><button class="btn btn-success" type="submit"><i class="fa-solid fa-filter me-1"></i>Lọc và tìm</button></div>
            </form>
        </div>
        <div class="table-responsive"><table class="table table-hover align-middle mb-0">
            <thead class="table-dark"><tr><th>Mã</th><th>Thời gian</th><th>Danh mục</th><th>Loại</th><th class="text-end">Số tiền</th><th>Nội dung</th></tr></thead>
            <tbody data-no-pagination="true">
            <c:forEach items="${giaoDichThuChi}" var="g"><tr>
                <td>${g.idThuChi}</td><td>${g.thoiGianHienThi}</td><td><c:out value="${g.danhMucChi.tenDanhMuc}"/></td>
                <td><span class="badge ${g.loaiGiaoDich == 'THU' ? 'bg-success' : 'bg-danger'}">${g.loaiGiaoDich == 'THU' ? 'Thu' : 'Chi'}</span></td>
                <td class="text-end fw-bold"><fmt:formatNumber value="${g.doanhThu}" groupingUsed="true"/> ₫</td><td><c:out value="${g.ghiChu}"/></td>
            </tr></c:forEach>
            <c:if test="${empty giaoDichThuChi}"><tr><td colspan="6" class="text-center text-muted py-4">Không tìm thấy giao dịch thu chi phù hợp.</td></tr></c:if>
            </tbody>
        </table></div>
        <div class="card-footer d-flex justify-content-between align-items-center flex-wrap gap-2"><span class="text-muted">Trang <c:out value="${trangThuChi}"/> / <c:out value="${soTrangThuChi}"/> · <c:out value="${tongGiaoDichThuChi}"/> giao dịch</span><nav aria-label="Phân trang sổ thu chi"><ul class="pagination pagination-sm mb-0"><li class="page-item ${trangThuChi <= 1 ? 'disabled' : ''}"><a class="page-link" href="<c:out value='${trangThuChiTruoc}'/>">Trước</a></li><c:forEach items="${trangThuChiLinks}" var="p"><li class="page-item ${p.number == trangThuChi ? 'active' : ''}"><a class="page-link" href="<c:out value='${p.url}'/>"><c:out value="${p.number}"/></a></li></c:forEach><li class="page-item ${trangThuChi >= soTrangThuChi ? 'disabled' : ''}"><a class="page-link" href="<c:out value='${trangThuChiSau}'/>">Sau</a></li></ul></nav></div>
    </div>
</div>

<div class="modal fade" id="taoThuChiModal" tabindex="-1" aria-hidden="true"><div class="modal-dialog modal-dialog-centered"><div class="modal-content"><form method="post" action="${pageContext.request.contextPath}/quan-ly-tai-chinh" id="taoThuChiForm"><input type="hidden" name="action" value="taoThuChi"><div class="modal-header"><h5 class="modal-title"><i class="fa-solid fa-money-bill-transfer me-2"></i>Tạo thu chi</h5><button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Đóng"></button></div><div class="modal-body"><div class="mb-3"><label class="form-label" for="giaoDichType">Loại giao dịch</label><select class="form-select" name="loaiGiaoDich" id="giaoDichType" required><option value="CHI">Chi</option><option value="THU">Thu</option></select></div><div class="mb-3"><label class="form-label" for="giaoDichTime">Thời gian</label><input class="form-control" type="datetime-local" id="giaoDichTime" name="thoiGian" data-native-date-picker value="${thoiGianMacDinh}" required></div><div class="mb-3"><label class="form-label" for="giaoDichCategory">Danh mục</label><select class="form-select" name="idDanhMuc" id="giaoDichCategory" required><option value="">Chọn danh mục</option><c:forEach items="${danhMucThuChi}" var="dm"><option value="${dm.idDanhMuc}"><c:out value="${dm.tenDanhMuc}"/> · <c:out value="${dm.loaiChiPhi}"/></option></c:forEach></select></div><div class="mb-3"><label class="form-label" for="giaoDichAmount">Số tiền (đ)</label><input class="form-control" type="text" inputmode="numeric" id="giaoDichAmount" name="soTien" data-money-amount required placeholder="Tối thiểu 1.000, theo bội số 1.000"></div><div><label class="form-label" for="giaoDichNote">Nội dung <span class="text-danger">*</span></label><textarea class="form-control" id="giaoDichNote" name="ghiChu" rows="3" maxlength="255" required></textarea></div></div><div class="modal-footer"><button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Hủy</button><button type="submit" class="btn btn-success"><i class="fa-solid fa-floppy-disk me-1"></i>Lưu giao dịch</button></div></form></div></div></div>

<div class="modal fade" id="taoDanhMucModal" tabindex="-1" aria-hidden="true"><div class="modal-dialog modal-dialog-centered"><div class="modal-content"><form method="post" action="${pageContext.request.contextPath}/quan-ly-tai-chinh"><input type="hidden" name="action" value="taoDanhMuc"><div class="modal-header"><h5 class="modal-title"><i class="fa-solid fa-folder-plus me-2"></i>Tạo danh mục</h5><button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Đóng"></button></div><div class="modal-body"><div class="mb-3"><label class="form-label" for="tenDanhMucMoi">Tên danh mục</label><input class="form-control" id="tenDanhMucMoi" name="tenDanhMuc" maxlength="100" required></div><div class="mb-3"><label class="form-label" for="loaiChiPhiMoi">Nhóm danh mục</label><select class="form-select" id="loaiChiPhiMoi" name="loaiChiPhi" required><option value="">Chọn nhóm</option><option>Nhân sự</option><option>Vật tư</option><option>Khác</option><option>Vận hành</option></select></div><div><label class="form-label" for="ghiChuDanhMuc">Ghi chú</label><textarea class="form-control" id="ghiChuDanhMuc" name="ghiChuDanhMuc" maxlength="255" rows="2"></textarea></div></div><div class="modal-footer"><button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Hủy</button><button type="submit" class="btn btn-success"><i class="fa-solid fa-floppy-disk me-1"></i>Lưu danh mục</button></div></form></div></div></div>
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
(() => {
    document.querySelectorAll('#taoThuChiModal, #taoDanhMucModal').forEach(modal => document.body.appendChild(modal));
    const modal = document.getElementById('taoThuChiModal');
    const timeInput = document.getElementById('giaoDichTime');
    if (modal && timeInput) modal.addEventListener('show.bs.modal', () => {
        const now = new Date();
        const pad = value => String(value).padStart(2, '0');
        // Avoid JavaScript template interpolation here: JSP also treats ${...} as EL.
        timeInput.value = now.getFullYear() + '-' + pad(now.getMonth() + 1) + '-' + pad(now.getDate())
            + 'T' + pad(now.getHours()) + ':' + pad(now.getMinutes());
    });
    const input = document.getElementById('giaoDichAmount');
    const form = document.getElementById('taoThuChiForm');
    if (!input || !form) return;
    const digitsOnly = value => value.replace(/\D/g, '');
    const format = value => value.replace(/\B(?=(\d{3})+(?!\d))/g, '.');
    const validate = () => {
        const digits = digitsOnly(input.value);
        const amount = Number(digits || 0);
        input.setCustomValidity(digits && (amount < 1000 || amount % 1000 !== 0)
            ? 'Số tiền phải bắt đầu từ 1.000 đ và theo bội số 1.000 đ.' : '');
    };
    input.addEventListener('focus', () => { input.value = digitsOnly(input.value); });
    input.addEventListener('input', () => { input.value = digitsOnly(input.value); validate(); });
    input.addEventListener('blur', () => { input.value = format(digitsOnly(input.value)); validate(); });
    form.addEventListener('submit', () => { validate(); input.value = digitsOnly(input.value); });
})();
</script>
<%@ include file="/layout/footer.jspf" %>
