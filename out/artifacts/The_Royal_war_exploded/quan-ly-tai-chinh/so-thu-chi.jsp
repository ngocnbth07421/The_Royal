<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="tieuDe" value="Sổ thu chi"/>
<c:set var="menu" value="tai-chinh"/>
<c:set var="useBootstrap" value="true"/>
<%@ include file="/layout/header.jspf" %>
<c:url var="ledgerUrl" value="/quan-ly-tai-chinh/so-thu-chi"/>
<div class="container-fluid legacy-page ledger-page py-3">
    <c:if test="${not empty thongBao}"><div class="alert alert-success alert-dismissible fade show"><c:out value="${thongBao}"/><button class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button></div></c:if>
    <c:if test="${not empty loi}"><div class="alert alert-danger alert-dismissible fade show"><c:out value="${loi}"/><button class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button></div></c:if>

    <div class="ledger-heading d-flex justify-content-between align-items-center flex-wrap gap-3 mb-4">
        <div><div class="ledger-eyebrow">TÀI CHÍNH</div><h2><i class="fa-solid fa-list me-2"></i>Sổ thu chi</h2><p>Tra cứu và quản lý các khoản thu, chi của khách sạn.</p></div>
        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/quan-ly-tai-chinh"><i class="fa-solid fa-arrow-left me-1"></i>Quản lý thu chi</a>
    </div>

    <section class="card ledger-card">
        <div class="card-header ledger-card-header d-flex justify-content-between align-items-center flex-wrap gap-2">
            <div class="fw-bold"><i class="fa-solid fa-receipt me-2"></i>Danh sách giao dịch <span class="badge ledger-count ms-1"><c:out value="${tongGiaoDichThuChi}"/> giao dịch</span></div>
            <div class="d-flex flex-wrap gap-2">
                <button class="btn btn-success" type="button" data-bs-toggle="modal" data-bs-target="#taoDanhMucModal"><i class="fa-solid fa-folder-plus me-1"></i>Tạo danh mục</button>
                <button class="btn btn-warning" type="button" data-bs-toggle="modal" data-bs-target="#taoThuChiModal"><i class="fa-solid fa-plus me-1"></i>Tạo thu chi</button>
            </div>
        </div>
        <div class="card-body ledger-filter-body">
            <form method="get" action="${ledgerUrl}" class="row g-3 align-items-end" id="giaoDichFilterForm">
                <input type="hidden" name="ky" value="${kyBaoCao}">
                <input type="hidden" name="trangThuChi" value="1">
                <div class="col-xl-3 col-md-6"><label class="form-label" for="tuKhoaThuChi">Tìm nội dung, danh mục hoặc mã</label><input class="form-control" id="tuKhoaThuChi" name="tuKhoaThuChi" value="<c:out value='${tuKhoaThuChi}'/>" placeholder="Nhập từ khóa hoặc mã giao dịch"></div>
                <div class="col-xl-2 col-md-6"><label class="form-label" for="loaiGiaoDichLoc">Loại giao dịch</label><select class="form-select" id="loaiGiaoDichLoc" name="loaiGiaoDichLoc"><option value="">Tất cả</option><option value="THU" ${loaiGiaoDichLoc == 'THU' ? 'selected' : ''}>Thu</option><option value="CHI" ${loaiGiaoDichLoc == 'CHI' ? 'selected' : ''}>Chi</option></select></div>
                <div class="col-xl-2 col-md-6"><label class="form-label" for="danhMucLoc">Danh mục</label><select class="form-select" id="danhMucLoc" name="danhMucLoc"><option value="">Tất cả danh mục</option><c:forEach items="${danhMucThuChi}" var="dm"><option value="${dm.idDanhMuc}" ${danhMucLoc == dm.idDanhMuc ? 'selected' : ''}><c:out value="${dm.tenDanhMuc}"/></option></c:forEach></select></div>
                <div class="col-xl-2 col-md-6"><label class="form-label" for="tuNgayThuChi">Từ ngày</label><input class="form-control" type="date" id="tuNgayThuChi" name="tuNgayThuChi" data-native-date-picker min="2026-01-01" value="${tuNgayThuChi}"></div>
                <div class="col-xl-2 col-md-6"><label class="form-label" for="denNgayThuChi">Đến ngày</label><input class="form-control" type="date" id="denNgayThuChi" name="denNgayThuChi" data-native-date-picker min="2026-01-01" value="${denNgayThuChi}"></div>
                <div class="col-xl-1 col-md-6"><label class="form-label" for="kichThuocThuChi">Số dòng</label><select class="form-select" id="kichThuocThuChi" name="kichThuocThuChi"><option value="10" ${kichThuocThuChi == 10 ? 'selected' : ''}>10</option><option value="20" ${kichThuocThuChi == 20 ? 'selected' : ''}>20</option><option value="50" ${kichThuocThuChi == 50 ? 'selected' : ''}>50</option></select></div>
                <div class="col-12 d-flex justify-content-end gap-2">
                    <c:url var="xoaLocThuChiUrl" value="/quan-ly-tai-chinh/so-thu-chi"><c:param name="ky" value="${kyBaoCao}"/></c:url>
                    <a class="btn btn-outline-secondary" href="${xoaLocThuChiUrl}"><i class="fa-solid fa-rotate-left me-1"></i>Xóa lọc</a>
                    <button class="btn btn-success" type="submit"><i class="fa-solid fa-filter me-1"></i>Lọc và tìm</button>
                </div>
            </form>
        </div>
        <div class="table-responsive ledger-table-wrap">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-dark"><tr><th>Mã</th><th>Thời gian</th><th>Danh mục</th><th>Loại</th><th class="text-end">Số tiền</th><th>Nội dung</th></tr></thead>
                <tbody data-no-pagination="true">
                    <c:forEach items="${giaoDichThuChi}" var="g"><tr>
                        <td class="fw-semibold">#<c:out value="${g.idThuChi}"/></td><td><c:out value="${g.thoiGianHienThi}"/></td><td><c:out value="${g.danhMucChi.tenDanhMuc}"/></td>
                        <td><span class="badge ${g.loaiGiaoDich == 'THU' ? 'ledger-badge-income' : 'ledger-badge-expense'}">${g.loaiGiaoDich == 'THU' ? 'Thu' : 'Chi'}</span></td>
                        <td class="text-end fw-bold"><fmt:formatNumber value="${g.doanhThu}" groupingUsed="true"/> ₫</td><td class="ledger-note"><c:out value="${g.ghiChu}"/></td>
                    </tr></c:forEach>
                    <c:if test="${empty giaoDichThuChi}"><tr><td colspan="6" class="text-center text-muted py-5">Không tìm thấy giao dịch thu chi phù hợp.</td></tr></c:if>
                </tbody>
            </table>
        </div>
        <div class="card-footer ledger-pagination d-flex justify-content-between align-items-center flex-wrap gap-2">
            <span class="text-muted">Trang <c:out value="${trangThuChi}"/> / <c:out value="${soTrangThuChi}"/> · <c:out value="${tongGiaoDichThuChi}"/> giao dịch</span>
            <nav aria-label="Phân trang sổ thu chi"><ul class="pagination pagination-sm mb-0">
                <li class="page-item ${trangThuChi <= 1 ? 'disabled' : ''}"><a class="page-link" href="<c:out value='${trangThuChiTruoc}'/>">Trước</a></li>
                <c:forEach items="${trangThuChiLinks}" var="p"><li class="page-item ${p.number == trangThuChi ? 'active' : ''}"><a class="page-link" href="<c:out value='${p.url}'/>"><c:out value="${p.number}"/></a></li></c:forEach>
                <li class="page-item ${trangThuChi >= soTrangThuChi ? 'disabled' : ''}"><a class="page-link" href="<c:out value='${trangThuChiSau}'/>">Sau</a></li>
            </ul></nav>
        </div>
    </section>
</div>

<div class="modal fade" id="taoThuChiModal" tabindex="-1" aria-hidden="true"><div class="modal-dialog modal-dialog-centered"><div class="modal-content"><form method="post" action="${pageContext.request.contextPath}/quan-ly-tai-chinh/so-thu-chi" id="taoThuChiForm"><input type="hidden" name="action" value="taoThuChi"><div class="modal-header"><h5 class="modal-title"><i class="fa-solid fa-money-bill-transfer me-2"></i>Tạo thu chi</h5><button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Đóng"></button></div><div class="modal-body"><div class="mb-3"><label class="form-label" for="giaoDichType">Loại giao dịch</label><select class="form-select" name="loaiGiaoDich" id="giaoDichType" required><option value="CHI">Chi</option><option value="THU">Thu</option></select></div><div class="mb-3"><label class="form-label" for="giaoDichTime">Thời gian</label><input class="form-control" type="datetime-local" id="giaoDichTime" name="thoiGian" data-native-date-picker value="${thoiGianMacDinh}" required></div><div class="mb-3"><label class="form-label" for="giaoDichCategory">Danh mục</label><select class="form-select" name="idDanhMuc" id="giaoDichCategory" required><option value="">Chọn danh mục</option><c:forEach items="${danhMucThuChi}" var="dm"><option value="${dm.idDanhMuc}"><c:out value="${dm.tenDanhMuc}"/> · <c:out value="${dm.loaiChiPhi}"/></option></c:forEach></select></div><div class="mb-3"><label class="form-label" for="giaoDichAmount">Số tiền (đ)</label><input class="form-control" type="text" inputmode="numeric" id="giaoDichAmount" name="soTien" data-money-amount required placeholder="Tối thiểu 1.000, theo bội số 1.000" aria-describedby="giaoDichAmountError"><div class="invalid-feedback" id="giaoDichAmountError">Số tiền phải từ 1.000 đ và là bội số của 1.000 đ.</div></div><div><label class="form-label" for="giaoDichNote">Nội dung <span class="text-danger">*</span></label><textarea class="form-control" id="giaoDichNote" name="ghiChu" rows="3" maxlength="255" required></textarea></div></div><div class="modal-footer"><button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Hủy</button><button type="submit" class="btn btn-success" id="saveTransactionButton" disabled><i class="fa-solid fa-floppy-disk me-1"></i>Lưu giao dịch</button></div></form></div></div></div>
<div class="modal fade" id="taoDanhMucModal" tabindex="-1" aria-hidden="true"><div class="modal-dialog modal-dialog-centered"><div class="modal-content"><form method="post" action="${pageContext.request.contextPath}/quan-ly-tai-chinh/so-thu-chi"><input type="hidden" name="action" value="taoDanhMuc"><div class="modal-header"><h5 class="modal-title"><i class="fa-solid fa-folder-plus me-2"></i>Tạo danh mục</h5><button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Đóng"></button></div><div class="modal-body"><div class="mb-3"><label class="form-label" for="tenDanhMucMoi">Tên danh mục</label><input class="form-control" id="tenDanhMucMoi" name="tenDanhMuc" maxlength="100" required></div><div class="mb-3"><label class="form-label" for="loaiChiPhiMoi">Nhóm danh mục</label><select class="form-select" id="loaiChiPhiMoi" name="loaiChiPhi" required><option value="">Chọn nhóm</option><option>Nhân sự</option><option>Vật tư</option><option>Khác</option><option>Vận hành</option></select></div><div><label class="form-label" for="ghiChuDanhMuc">Ghi chú</label><textarea class="form-control" id="ghiChuDanhMuc" name="ghiChuDanhMuc" maxlength="255" rows="2"></textarea></div></div><div class="modal-footer"><button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Hủy</button><button type="submit" class="btn btn-success"><i class="fa-solid fa-floppy-disk me-1"></i>Lưu danh mục</button></div></form></div></div></div>
<script>
(() => {
    document.querySelectorAll('#taoThuChiModal, #taoDanhMucModal').forEach(modal => document.body.appendChild(modal));
    const modal = document.getElementById('taoThuChiModal');
    const timeInput = document.getElementById('giaoDichTime');
    if (modal && timeInput) modal.addEventListener('show.bs.modal', () => {
        const now = new Date();
        const pad = value => String(value).padStart(2, '0');
        timeInput.value = now.getFullYear() + '-' + pad(now.getMonth() + 1) + '-' + pad(now.getDate())
            + 'T' + pad(now.getHours()) + ':' + pad(now.getMinutes());
    });
    const input = document.getElementById('giaoDichAmount');
    const form = document.getElementById('taoThuChiForm');
    if (!input || !form) return;
    const digitsOnly = value => value.replace(/\D/g, '');
    const format = value => value.replace(/\B(?=(\d{3})+(?!\d))/g, '.');
    const saveButton = document.getElementById('saveTransactionButton');
    const error = document.getElementById('giaoDichAmountError');
    const validate = () => {
        const digits = digitsOnly(input.value);
        const amount = Number(digits || 0);
        const valid = digits.length > 0 && Number.isSafeInteger(amount) && amount >= 1000 && amount % 1000 === 0;
        input.classList.toggle('is-invalid', digits.length > 0 && !valid);
        input.setCustomValidity(valid || !digits ? '' : 'Số tiền phải từ 1.000 đ và là bội số của 1.000 đ.');
        if (error) error.textContent = digits && !valid
            ? 'Số tiền phải từ 1.000 đ và là bội số của 1.000 đ.' : '';
        if (saveButton) saveButton.disabled = !valid;
        return valid;
    };
    input.addEventListener('focus', () => { input.value = digitsOnly(input.value); });
    input.addEventListener('input', () => { input.value = digitsOnly(input.value); validate(); });
    input.addEventListener('blur', () => { input.value = format(digitsOnly(input.value)); validate(); });
    form.addEventListener('submit', event => {
        if (!validate()) { event.preventDefault(); input.reportValidity(); return; }
        input.value = digitsOnly(input.value);
    });
})();
</script>
<%@ include file="/layout/footer.jspf" %>
