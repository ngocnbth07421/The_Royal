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
                            <option value="${m.id}"><c:out value="${m.maGiamGia}"/> — Chỉ khách được cấp (${m.trangThai}, còn ${m.soLuotConDung}/${m.soLuong} lượt)</option>
                        </c:forEach>
                    </select>
                    <c:if test="${empty dsMaGiamGia}"><div class="form-text text-danger">Không có mã nào ở chế độ “Chỉ khách được cấp mã” còn hiệu lực và còn lượt. Mã theo hạng hoặc tài khoản mới không hiện ở đây vì mọi khách đủ điều kiện đều dùng được, không cần cấp riêng. Muốn cấp riêng, hãy tạo mã mới và chọn đúng điều kiện đó.</div></c:if>
                </div>
                <div class="d-flex flex-wrap gap-2 align-items-center mb-2">
                    <input id="grantCustomerSearch" type="search" class="form-control" style="max-width:360px" placeholder="Tìm tên, số điện thoại hoặc email...">
                    <select id="grantTierFilter" class="form-select" style="max-width:220px" aria-label="Lọc khách theo hạng">
                        <option value="ALL">Tất cả hạng</option>
                        <option value="NONE">Chưa có hạng</option>
                        <c:forEach var="hang" items="${dsHangThanhVien}"><option value="${hang.idHangThanhVien}"><c:out value="${hang.tenHangThanhVien}"/></option></c:forEach>
                    </select>
                    <label class="form-check d-flex align-items-center gap-2 mb-0"><input id="grantSelectVisible" class="form-check-input mt-0" type="checkbox" onchange="toggleVisibleGrantCustomers(this)"><span>Chọn tất cả khách đang hiển thị</span></label>
                    <span class="text-muted small">Đã chọn: <b id="grantSelectedCount">0</b></span>
                </div>
                <div class="border rounded p-2 mb-3" style="max-height:360px;overflow:auto" id="grantCustomerList">
                    <c:forEach var="kh" items="${dsKhachHang}">
                        <label class="grant-customer-row form-check d-flex align-items-center gap-2 p-2 mb-0 border-bottom" data-tier="${empty hangTheoKhach[kh.id] ? 'NONE' : hangTheoKhach[kh.id]}">
                            <input class="form-check-input mt-0 grant-customer-check" type="checkbox" name="idKhachHang" value="${kh.id}" onchange="updateGrantSelection()">
                            <span><b><c:out value="${kh.hoTen}"/></b> <small class="text-muted">— <c:out value="${kh.soDienThoai}"/> — <c:out value="${kh.email}"/> — <c:choose><c:when test="${empty hangTheoKhach[kh.id]}">Chưa có hạng</c:when><c:otherwise><c:forEach var="hang" items="${dsHangThanhVien}"><c:if test="${hang.idHangThanhVien == hangTheoKhach[kh.id]}"><c:out value="${hang.tenHangThanhVien}"/></c:if></c:forEach></c:otherwise></c:choose></small></span>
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

</div>
<script>
    function grantRows() { return Array.from(document.querySelectorAll('.grant-customer-row')); }
    function updateGrantSelection() {
        const checks = document.querySelectorAll('.grant-customer-check');
        const selected = Array.from(checks).filter(c => c.checked).length;
        document.getElementById('grantSelectedCount').textContent = selected;
        const visible = Array.from(checks).filter(c => !c.closest('.grant-customer-row').classList.contains('grant-customer-hidden'));
        const selectAll = document.getElementById('grantSelectVisible');
        selectAll.checked = visible.length > 0 && visible.every(c => c.checked);
        selectAll.indeterminate = visible.some(c => c.checked) && !selectAll.checked;
    }
    function filterGrantCustomers() {
        const normalize = value => value.toLocaleLowerCase('vi').normalize('NFD').replace(/[\u0300-\u036f]/g, '').replace(/[đĐ]/g, 'd');
        const query = normalize(document.getElementById('grantCustomerSearch').value.trim());
        const tier = document.getElementById('grantTierFilter').value;
        grantRows().forEach(row => {
            const matchesText = normalize(row.textContent).includes(query);
            const matchesTier = tier === 'ALL' || row.dataset.tier === tier;
            row.classList.toggle('grant-customer-hidden', !(matchesText && matchesTier));
        });
        updateGrantSelection();
    }
    function toggleVisibleGrantCustomers(master) {
        grantRows().forEach(row => { if (!row.classList.contains('grant-customer-hidden')) row.querySelector('.grant-customer-check').checked = master.checked; });
        updateGrantSelection();
    }
    function validateGrantSelection() {
        if (document.querySelectorAll('.grant-customer-check:checked').length) return true;
        alert('Vui lòng tích chọn ít nhất một khách hàng.');
        return false;
    }
    document.getElementById('grantCustomerSearch').addEventListener('input', filterGrantCustomers);
    document.getElementById('grantTierFilter').addEventListener('change', filterGrantCustomers);
    filterGrantCustomers();
</script>
<%@ include file="/layout/footer.jspf" %>
