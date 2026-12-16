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
        <div class="card-header fw-bold"><i class="fa-solid fa-plus me-2 text-success"></i>Nhập lương theo tháng</div>
        <div class="card-body">
            <form method="post" action="${pageContext.request.contextPath}/quan-ly-tai-chinh/bang-luong" class="row g-3 align-items-end" id="payrollEntryForm">
                <input type="hidden" name="action" value="ghiNhanBangLuong">
                <div class="col-xl-2 col-md-6"><label class="form-label" for="thangLuong">Tháng cấp lương</label><input class="form-control" type="month" id="thangLuong" name="thangLuong" min="2026-01" max="${thangHienTai}" value="${thangBaoCao}" data-current-month="${thangBaoCao}" required></div>
                <div class="col-xl-3 col-md-6">
                    <label class="form-label" for="nhanVienLuong">Nhân viên</label>
                    <select class="form-select" id="nhanVienLuong" name="idNhanVien" <c:if test="${daTongKetLuong}">disabled</c:if> required>
                        <option value=""><c:choose><c:when test="${daTongKetLuong}">Tháng đã tổng kết và khóa</c:when><c:when test="${empty danhSachNhanVien}">Chưa có nhân viên</c:when><c:otherwise>Chọn nhân viên</c:otherwise></c:choose></option>
                        <c:forEach items="${danhSachNhanVien}" var="nv">
                            <c:set var="bangLuongDaLuu" value="${bangLuongTheoNhanVien[nv.idNhanVien]}"/>
                            <c:choose>
                                <c:when test="${not empty nv.nguoiDung and (nv.nguoiDung.trangThai eq 'Hoạt động' or nv.nguoiDung.trangThai eq 'HOAT_DONG' or nv.nguoiDung.trangThai eq 'Đang hoạt động' or nv.nguoiDung.trangThai eq 'DANG_HOAT_DONG')}">
                                    <c:choose>
                                        <c:when test="${daTongKetLuong}">
                                            <option value="" disabled><c:out value="${nv.maNhanVien}"/> · <c:out value="${nv.hoTen}"/> (tháng đã tổng kết, khóa sửa)</option>
                                        </c:when>
                                        <c:when test="${not empty bangLuongDaLuu and (bangLuongDaLuu.trangThai eq 'Đã xác nhận' or bangLuongDaLuu.trangThai eq 'DA_XAC_NHAN')}">
                                            <option value="" disabled><c:out value="${nv.maNhanVien}"/> · <c:out value="${nv.hoTen}"/> (đã xác nhận, không thể sửa)</option>
                                        </c:when>
                                        <c:otherwise>
                                            <option value="${nv.idNhanVien}"
                                                    data-base="${not empty bangLuongDaLuu ? bangLuongDaLuu.luongCoBan : nv.luongCoBan}"
                                                    data-days="${not empty bangLuongDaLuu ? bangLuongDaLuu.soCong : 28}"
                                                    data-allowance="${not empty bangLuongDaLuu ? bangLuongDaLuu.phuCap : nv.phuCap}"
                                                    data-deduction="${not empty bangLuongDaLuu ? bangLuongDaLuu.khauTru : nv.khauTru}"
                                                    data-status="${not empty bangLuongDaLuu ? bangLuongDaLuu.trangThai : 'Chờ cập nhật'}"><c:out value="${nv.maNhanVien}"/> · <c:out value="${nv.hoTen}"/></option>
                                        </c:otherwise>
                                    </c:choose>
                                </c:when>
                                <c:otherwise>
                                    <option value="" disabled><c:out value="${nv.maNhanVien}"/> · <c:out value="${nv.hoTen}"/> (tài khoản bị khóa hoặc chưa kích hoạt)</option>
                                </c:otherwise>
                            </c:choose>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-xl-2 col-md-4"><label class="form-label" for="luongCoBan">Lương cơ bản (28 công) (₫)</label><input class="form-control" type="text" inputmode="numeric" id="luongCoBan" name="luongCoBan" data-payroll-amount <c:if test="${daTongKetLuong}">disabled</c:if> required placeholder="Nhập lương"></div>
                <div class="col-xl-1 col-md-4"><label class="form-label" for="soCong">Số công</label><input class="form-control" type="number" id="soCong" name="soCong" min="0" max="31" value="28" <c:if test="${daTongKetLuong}">disabled</c:if> required></div>
                <div class="col-xl-1 col-md-4"><label class="form-label" for="phuCap">Phụ cấp (₫)</label><input class="form-control" type="text" inputmode="numeric" id="phuCap" name="phuCap" data-payroll-amount <c:if test="${daTongKetLuong}">disabled</c:if> value="0"></div>
                <div class="col-xl-1 col-md-4"><label class="form-label" for="khauTru">Khấu trừ (₫)</label><input class="form-control" type="text" inputmode="numeric" id="khauTru" name="khauTru" data-payroll-amount <c:if test="${daTongKetLuong}">disabled</c:if> value="0"></div>
                <div class="col-xl-2 col-md-6"><label class="form-label" for="trangThaiLuong">Trạng thái</label><select class="form-select" id="trangThaiLuong" name="trangThaiLuong" <c:if test="${daTongKetLuong}">disabled</c:if> required><option value="Chờ cập nhật">Chờ cập nhật</option><option value="Đã xác nhận">Đã xác nhận</option></select></div>
                <div class="col-xl-3 col-md-5"><label class="form-label" for="luongCoBanTheoCong">Lương cơ bản theo công (₫)</label><input class="form-control" type="text" id="luongCoBanTheoCong" readonly value="0"></div>
                <div class="col-xl-3 col-md-5"><label class="form-label" for="luongTongDuKien">Thực nhận (₫)</label><input class="form-control fw-bold text-success" type="text" id="luongTongDuKien" readonly value="0"></div>
                <div class="col-xl-6 col-md-2 d-flex justify-content-end align-items-end"><button class="btn btn-success" type="submit" <c:if test="${daTongKetLuong}">disabled</c:if>><i class="fa-solid fa-floppy-disk me-1"></i>Lưu bảng lương</button></div>
                <div class="col-12"><small class="text-muted">Lương cơ bản tính theo mốc 28 công; số công từ 0 đến 31. Lương theo công = lương cơ bản × số công / 28. Sau khi xác nhận tổng kết, toàn bộ bảng lương tháng sẽ bị khóa.</small></div>
            </form>
        </div>
    </div>

    <div class="card shadow-sm">
        <div class="card-header fw-bold d-flex justify-content-between align-items-center flex-wrap gap-2"><span><i class="fa-solid fa-users me-2"></i>Bảng lương chờ cập nhật · <c:out value="${kyBaoCaoLabel}"/></span><span class="badge bg-light text-dark"><c:out value="${empty bangLuongThang ? 0 : bangLuongThang.size()}"/> nhân viên</span></div>
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light"><tr><th>Nhân viên</th><th>Trạng thái</th><th class="text-end">Số công</th><th class="text-end">Lương cơ bản theo công</th><th class="text-end">Phụ cấp</th><th class="text-end">Khấu trừ</th><th class="text-end">Thực nhận</th></tr></thead>
                <tbody>
                <c:forEach items="${bangLuongThang}" var="luong">
                    <tr><td><c:out value="${luong.nhanVien.hoTen}"/></td><td><span class="badge ${luong.trangThai eq 'Đã xác nhận' ? 'bg-success' : 'bg-warning text-dark'}"><c:out value="${luong.trangThai}"/></span></td><td class="text-end"><c:out value="${luong.soCong}"/></td><td class="text-end"><fmt:formatNumber value="${luong.luongCoBanTheoCong}" groupingUsed="true"/> ₫</td><td class="text-end"><fmt:formatNumber value="${luong.phuCap}" groupingUsed="true"/> ₫</td><td class="text-end"><fmt:formatNumber value="${luong.khauTru}" groupingUsed="true"/> ₫</td><td class="text-end fw-bold"><fmt:formatNumber value="${luong.luongTong}" groupingUsed="true"/> ₫</td></tr>
                </c:forEach>
                <c:if test="${empty bangLuongThang}"><tr><td colspan="7" class="text-center text-muted py-4">Không có bảng lương chờ cập nhật trong kỳ này.</td></tr></c:if>
                </tbody>
            </table>
        </div>
    </div>

    <div class="card shadow-sm mt-4">
        <div class="card-header fw-bold d-flex justify-content-between align-items-center flex-wrap gap-2">
            <span><i class="fa-solid fa-circle-check text-success me-2"></i>Danh sách đã chi trả · <c:out value="${kyBaoCaoLabel}"/></span>
            <span class="badge bg-light text-dark"><c:out value="${empty bangLuongDaChiTra ? 0 : bangLuongDaChiTra.size()}"/> nhân viên</span>
        </div>
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light"><tr><th>Nhân viên</th><th class="text-end">Số công</th><th class="text-end">Lương cơ bản theo công</th><th class="text-end">Phụ cấp</th><th class="text-end">Khấu trừ</th><th class="text-end">Đã chi trả</th><th>Trạng thái</th></tr></thead>
                <tbody>
                <c:forEach items="${bangLuongDaChiTra}" var="luong">
                    <tr><td><c:out value="${luong.nhanVien.hoTen}"/></td><td class="text-end"><c:out value="${luong.soCong}"/></td><td class="text-end"><fmt:formatNumber value="${luong.luongCoBanTheoCong}" groupingUsed="true"/> ₫</td><td class="text-end"><fmt:formatNumber value="${luong.phuCap}" groupingUsed="true"/> ₫</td><td class="text-end"><fmt:formatNumber value="${luong.khauTru}" groupingUsed="true"/> ₫</td><td class="text-end fw-bold text-success"><fmt:formatNumber value="${luong.luongTong}" groupingUsed="true"/> ₫</td><td><span class="badge bg-success">Đã xác nhận</span></td></tr>
                </c:forEach>
                <c:if test="${empty bangLuongDaChiTra}"><tr><td colspan="7" class="text-center text-muted py-4">Chưa có nhân viên được xác nhận đã chi trả trong tháng này.</td></tr></c:if>
                </tbody>
                <tfoot class="table-light fw-bold"><tr><td colspan="5" class="text-end">Tổng lương đã chi trả</td><td class="text-end text-success"><fmt:formatNumber value="${tongLuongThang}" groupingUsed="true"/> ₫</td><td></td></tr></tfoot>
            </table>
        </div>
        <div class="card-body d-flex justify-content-between align-items-center flex-wrap gap-2">
            <span class="text-muted"><c:choose><c:when test="${daTongKetLuong}">Bảng lương tháng này đã được tổng kết và khóa.</c:when><c:when test="${not thangLuongDaKetThuc}">Chỉ có thể tổng kết sau khi tháng lương kết thúc.</c:when><c:when test="${nhanVienChuaXacNhanLuong gt 0}">Còn <c:out value="${nhanVienChuaXacNhanLuong}"/> nhân viên đang hoạt động chưa có bảng lương được xác nhận.</c:when><c:otherwise>Xác nhận tổng kết để ghi tổng lương vào sổ thu chi. Sau đó bảng lương tháng sẽ bị khóa.</c:otherwise></c:choose></span>
            <form method="post" action="${pageContext.request.contextPath}/quan-ly-tai-chinh/bang-luong" class="m-0">
                <input type="hidden" name="action" value="xacNhanTongKetLuong">
                <input type="hidden" name="thangLuong" value="${thangBaoCao}">
                <button class="btn btn-success" type="submit" <c:if test="${empty bangLuongDaChiTra or daTongKetLuong or not thangLuongDaKetThuc or nhanVienChuaXacNhanLuong gt 0}">disabled</c:if>>
                    <i class="fa-solid fa-file-invoice-dollar me-1"></i><c:choose><c:when test="${daTongKetLuong}">Đã xác nhận tổng kết</c:when><c:otherwise>Xác nhận tổng kết lương</c:otherwise></c:choose>
                </button>
            </form>
        </div>
    </div>
</div>
<script>
(() => {
    const employee = document.getElementById('nhanVienLuong');
    const form = document.getElementById('payrollEntryForm');
    const payrollMonth = document.getElementById('thangLuong');
    const payrollStatus = document.getElementById('trangThaiLuong');
    const workDays = document.getElementById('soCong');
    const amounts = [...document.querySelectorAll('[data-payroll-amount]')];
    const digitsOnly = value => value.replace(/\D/g, '');
    const format = value => String(value).replace(/\B(?=(\d{3})+(?!\d))/g, '.');
    if (!form) return;
    payrollMonth?.addEventListener('change', () => {
        const selectedMonth = payrollMonth.value;
        if (!selectedMonth || selectedMonth === payrollMonth.dataset.currentMonth) return;
        const url = new URL(window.location.href);
        url.searchParams.set('ky', 'MONTH');
        url.searchParams.set('thang', selectedMonth);
        window.location.assign(url.toString());
    });
    const updateTotal = () => {
        const values = amounts.map(input => BigInt(digitsOnly(input.value) || '0'));
        const enteredDays = Number(workDays?.value || 0);
        const days = BigInt(Number.isFinite(enteredDays) ? Math.min(31, Math.max(0, Math.trunc(enteredDays))) : 0);
        const proratedBase = (values[0] * days + 14n) / 28n;
        document.getElementById('luongCoBanTheoCong').value = format(proratedBase);
        document.getElementById('luongTongDuKien').value = format(proratedBase + values[1] - values[2]);
    };
    employee?.addEventListener('change', () => {
        const option = employee.selectedOptions[0];
        if (!option || !option.value) {
            document.getElementById('luongCoBan').value = '';
            workDays.value = '28';
            document.getElementById('phuCap').value = '0';
            document.getElementById('khauTru').value = '0';
            payrollStatus.value = 'Chờ cập nhật';
            updateTotal();
            return;
        }
        document.getElementById('luongCoBan').value = format(digitsOnly(option.dataset.base || ''));
        workDays.value = option.dataset.days || '28';
        document.getElementById('phuCap').value = format(digitsOnly(option.dataset.allowance || '0')) || '0';
        document.getElementById('khauTru').value = format(digitsOnly(option.dataset.deduction || '0')) || '0';
        payrollStatus.value = ['Đã xác nhận', 'DA_XAC_NHAN'].includes(option.dataset.status)
            ? 'Đã xác nhận' : 'Chờ cập nhật';
        updateTotal();
    });
    amounts.forEach(input => {
        input.addEventListener('focus', () => { input.value = digitsOnly(input.value); });
        input.addEventListener('input', () => { input.value = digitsOnly(input.value); updateTotal(); });
        input.addEventListener('blur', () => { input.value = format(digitsOnly(input.value)); });
    });
    workDays?.addEventListener('input', updateTotal);
    updateTotal();
    form.addEventListener('submit', () => amounts.forEach(input => { input.value = digitsOnly(input.value); }));
})();
</script>
<%@ include file="/layout/footer.jspf" %>
