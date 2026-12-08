<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="useBootstrap" value="true" scope="request"/>
<c:set var="tieuDe" value="Cấp mã giảm giá" scope="request"/>
<c:set var="menu" value="ma-giam-gia" scope="request"/>
<%@ include file="/layout/header.jspf" %>
<div class="container-fluid legacy-page coupon-page py-3">
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-3">
        <div>
            <h2 class="mb-1">Cấp mã giảm giá</h2>
            <p class="text-muted mb-0">Chọn mã và khách hàng sẽ được cấp quyền sử dụng.</p>
        </div>
        <a href="${pageContext.request.contextPath}/ma-giam-gia" class="btn btn-outline-secondary">
            <i class="fa-solid fa-arrow-left"></i> Quay lại danh sách
        </a>
    </div>

    <c:if test="${not empty thongBao}">
        <div class="alert alert-success alert-dismissible fade show"><c:out value="${thongBao}"/><button type="button" class="btn-close" data-bs-dismiss="alert"></button></div>
    </c:if>
    <c:if test="${not empty loi}">
        <div class="alert alert-danger alert-dismissible fade show"><c:out value="${loi}"/><button type="button" class="btn-close" data-bs-dismiss="alert"></button></div>
    </c:if>

    <div class="card shadow-sm mb-4">
        <div class="card-header bg-secondary text-white"><h5 class="mb-0">Chọn mã và khách hàng</h5></div>
        <div class="card-body">
            <form action="${pageContext.request.contextPath}/ma-giam-gia" method="post" onsubmit="return validateGrantSelection()">
                <input type="hidden" name="action" value="capQuyen">
                <div class="mb-3">
                    <label class="form-label fw-bold" for="idMaGiamGia">Mã giảm giá</label>
                    <select id="idMaGiamGia" name="idMaGiamGia" class="form-select" required>
                        <option value="">-- Chọn mã giảm giá --</option>
                        <c:forEach var="m" items="${dsMaGiamGia}">
                            <option value="${m.id}"><c:out value="${m.maGiamGia}"/> — <c:out value="${m.hangThanhVien.tenHangThanhVien}"/> (${m.trangThai})</option>
                        </c:forEach>
                    </select>
                    <c:if test="${empty dsMaGiamGia}"><div class="form-text text-danger">Chưa có mã giảm giá để cấp.</div></c:if>
                </div>
                <div class="d-flex flex-wrap gap-2 align-items-center mb-2">
                    <input id="grantCustomerSearch" type="search" class="form-control" style="max-width:360px" placeholder="Tìm tên, số điện thoại hoặc email..." oninput="filterGrantCustomers()">
                    <label class="form-check d-flex align-items-center gap-2 mb-0"><input id="grantSelectVisible" class="form-check-input mt-0" type="checkbox" onchange="toggleVisibleGrantCustomers(this)"><span>Chọn tất cả khách đang hiển thị</span></label>
                    <span class="text-muted small">Đã chọn: <b id="grantSelectedCount">0</b></span>
                </div>
                <div class="border rounded p-2 mb-3" style="max-height:360px;overflow:auto" id="grantCustomerList">
                    <c:forEach var="kh" items="${dsKhachHang}">
                        <label class="grant-customer-row form-check d-flex align-items-center gap-2 p-2 mb-0 border-bottom">
                            <input class="form-check-input mt-0 grant-customer-check" type="checkbox" name="idKhachHang" value="${kh.id}" onchange="updateGrantSelection()">
                            <span><b><c:out value="${kh.hoTen}"/></b> <small class="text-muted">— <c:out value="${kh.soDienThoai}"/> — <c:out value="${kh.email}"/></small></span>
                        </label>
                    </c:forEach>
                    <c:if test="${empty dsKhachHang}"><div class="text-muted p-2">Không có khách hàng.</div></c:if>
                </div>
                <div class="text-end">
                    <button class="btn btn-success" type="submit" ${empty dsMaGiamGia or empty dsKhachHang ? 'disabled' : ''}>
                        <i class="fa-solid fa-check-double"></i> Cấp mã cho khách đã chọn
                    </button>
                </div>
            </form>
        </div>
    </div>

    <div class="card shadow-sm">
        <div class="card-header bg-secondary text-white"><h5 class="mb-0">Lịch sử cấp mã</h5></div>
        <div class="card-body table-responsive">
            <table class="table table-bordered table-sm align-middle coupon-grant-table">
                <thead><tr><th>Khách hàng</th><th>Mã giảm giá</th><th>Hạng</th><th>Thời gian cấp</th><th>Trạng thái</th><th>Thao tác</th></tr></thead>
                <tbody>
                <c:forEach var="g" items="${dsCapQuyen}">
                    <tr>
                        <td><c:out value="${g.khachHang.hoTen}"/></td><td><c:out value="${g.maGiamGia.maGiamGia}"/></td>
                        <td><c:out value="${g.maGiamGia.hangThanhVien.tenHangThanhVien}"/></td><td><c:out value="${g.thoiGianCap}"/></td><td><c:out value="${g.trangThai}"/></td>
                        <td><c:if test="${g.trangThai == 'CHO_SU_DUNG'}"><form action="${pageContext.request.contextPath}/ma-giam-gia" method="post"><input type="hidden" name="action" value="thuHoi"><input type="hidden" name="idCapQuyen" value="${g.id}"><button class="btn btn-outline-danger btn-sm" type="submit">Thu hồi</button></form></c:if></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty dsCapQuyen}"><tr><td colspan="6" class="text-center text-muted">Chưa có mã được cấp riêng.</td></tr></c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>
<script>
    function grantRows() { return Array.from(document.querySelectorAll('.grant-customer-row')); }
    function updateGrantSelection() {
        const checks = document.querySelectorAll('.grant-customer-check');
        const selected = Array.from(checks).filter(c => c.checked).length;
        document.getElementById('grantSelectedCount').textContent = selected;
        const visible = Array.from(checks).filter(c => c.closest('.grant-customer-row').style.display !== 'none');
        const selectAll = document.getElementById('grantSelectVisible');
        selectAll.checked = visible.length > 0 && visible.every(c => c.checked);
        selectAll.indeterminate = visible.some(c => c.checked) && !selectAll.checked;
    }
    function filterGrantCustomers() {
        const query = document.getElementById('grantCustomerSearch').value.trim().toLocaleLowerCase('vi');
        grantRows().forEach(row => row.style.display = row.textContent.toLocaleLowerCase('vi').includes(query) ? '' : 'none');
        updateGrantSelection();
    }
    function toggleVisibleGrantCustomers(master) {
        grantRows().forEach(row => { if (row.style.display !== 'none') row.querySelector('.grant-customer-check').checked = master.checked; });
        updateGrantSelection();
    }
    function validateGrantSelection() {
        if (document.querySelectorAll('.grant-customer-check:checked').length) return true;
        alert('Vui lòng tích chọn ít nhất một khách hàng.');
        return false;
    }
</script>
<%@ include file="/layout/footer.jspf" %>
