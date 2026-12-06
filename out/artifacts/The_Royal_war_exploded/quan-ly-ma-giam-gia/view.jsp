<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="tieuDe" value="Quản lý mã giảm giá"/>
<c:set var="menu" value="ma-giam-gia"/>
<c:set var="useBootstrap" value="true"/>
<%@ include file="/layout/header.jspf" %>
<div class="container-fluid legacy-page coupon-page py-3">

    <c:if test="${not empty thongBao}">
        <div class="alert alert-success alert-dismissible fade show">
            <i class="fa-solid fa-check-circle"></i> ${thongBao}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    </c:if>
    <c:if test="${not empty loi}">
        <div class="alert alert-danger alert-dismissible fade show">
            <i class="fa-solid fa-circle-exclamation"></i> ${loi}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    </c:if>

    <!-- TÌM KIẾM -->
    <form class="card shadow-sm mb-4" method="get" action="${pageContext.request.contextPath}/ma-giam-gia">
        <div class="card-body row g-2 align-items-end">
            <div class="col-md-5">
                <label class="form-label fw-bold">Mã giảm giá</label>
                <input type="text" class="form-control" name="tuKhoa" value="<c:out value='${tuKhoa}'/>" placeholder="Nhập mã code...">
            </div>
            <div class="col-md-4">
                <label class="form-label fw-bold">Trạng thái</label>
                <select class="form-select" name="trangThai">
                    <option value="">Tất cả</option>
                    <option value="Hoạt động" ${trangThai == 'Hoạt động' ? 'selected' : ''}>Hoạt động</option>
                    <option value="Ngưng" ${trangThai == 'Ngưng' ? 'selected' : ''}>Ngưng</option>
                </select>
            </div>
            <div class="col-md-3 text-end">
                <button type="submit" class="btn btn-primary"><i class="fa-solid fa-search"></i> Tìm</button>
                <a href="${pageContext.request.contextPath}/ma-giam-gia" class="btn btn-secondary">Xóa lọc</a>
            </div>
        </div>
    </form>

    <!-- FORM THÊM MỚI -->
    <div class="card shadow-sm mb-4">
        <div class="card-header bg-primary text-white">
            <h5 class="mb-0"><i class="fa-solid fa-plus-circle"></i> Thêm mã giảm giá mới</h5>
        </div>
        <div class="card-body">
            <form action="${pageContext.request.contextPath}/ma-giam-gia" method="POST">
                <input type="hidden" name="action" value="luu">
                <div class="row">
                    <div class="col-md-3 mb-3">
                        <label class="form-label fw-bold">Mã giảm giá <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" name="maGiamGia" placeholder="VD: SUMMER20" required style="text-transform: uppercase;">
                    </div>
                    <div class="col-md-3 mb-3">
                        <label class="form-label fw-bold">Loại giảm giá <span class="text-danger">*</span></label>
                        <select class="form-select" name="loaiGiamGia" required>
                            <option value="Phần trăm">Phần trăm (%)</option>
                            <option value="Số tiền">Số tiền (VNĐ)</option>
                        </select>
                    </div>
                    <div class="col-md-3 mb-3">
                        <label class="form-label fw-bold">Giá trị <span class="text-danger">*</span></label>
                        <input type="number" min="0.01" step="0.01" class="form-control" name="giaTri" required>
                    </div>
                    <div class="col-md-3 mb-3">
                        <label class="form-label fw-bold">Trạng thái</label>
                        <select class="form-select" name="trangThai">
                            <option value="Hoạt động">Hoạt động</option>
                            <option value="Ngưng">Ngưng</option>
                        </select>
                    </div>
                </div>
                <div class="row">
                    <div class="col-md-4 mb-3">
                        <label class="form-label fw-bold">Hạng thành viên áp dụng <span class="text-danger">*</span></label>
                        <select class="form-select" name="idHangThanhVien" required>
                            <option value="">-- Chọn hạng --</option>
                            <c:forEach var="hang" items="${dsHangThanhVien}"><option value="${hang.idHangThanhVien}">${hang.tenHangThanhVien}</option></c:forEach>
                        </select>
                    </div>
                    <div class="col-md-4 mb-3 d-flex align-items-end">
                        <div class="form-check mb-2"><input class="form-check-input" type="checkbox" name="yeuCauTaiKhoanMoi" id="yeuCauTaiKhoanMoi"><label class="form-check-label" for="yeuCauTaiKhoanMoi">Chỉ dành cho tài khoản tạo trong 30 ngày</label></div>
                    </div>
                    <div class="col-md-4 mb-3 d-flex align-items-end">
                        <div class="form-check mb-2"><input class="form-check-input" type="checkbox" name="chiDanhChoKhachDuocCap" id="chiDanhChoKhachDuocCap"><label class="form-check-label" for="chiDanhChoKhachDuocCap">Chỉ khách được admin cấp mới dùng được</label></div>
                    </div>
                </div>
                <div class="row">
                    <div class="col-md-4 mb-3">
                        <label class="form-label fw-bold">Bắt đầu lúc <span class="text-danger">*</span></label>
                        <input type="datetime-local" class="form-control" name="batDauLuc" required>
                    </div>
                    <div class="col-md-4 mb-3">
                        <label class="form-label fw-bold">Kết thúc lúc <span class="text-danger">*</span></label>
                        <input type="datetime-local" class="form-control" name="ketThucLuc" required>
                    </div>
                    <div class="col-md-4 mb-3">
                        <label class="form-label fw-bold">Số lượt còn dùng</label>
                        <input type="number" min="0" class="form-control" name="soLuotDaDung" value="100">
                    </div>
                </div>
                <div class="text-end">
                    <button type="submit" class="btn btn-success"><i class="fa-solid fa-floppy-disk"></i> Thêm mới</button>
                </div>
            </form>
        </div>
    </div>

    <div class="card shadow-sm mb-4">
        <div class="card-header bg-secondary text-white"><h5 class="mb-0">Cấp mã giảm giá cho khách hàng</h5></div>
        <div class="card-body">
            <form action="${pageContext.request.contextPath}/ma-giam-gia" method="post" onsubmit="return validateGrantSelection()">
                <input type="hidden" name="action" value="capQuyen">
                <div class="row g-3 align-items-end mb-3">
                    <div class="col-md-8"><label class="form-label fw-bold">Mã giảm giá</label><select name="idMaGiamGia" class="form-select" required><option value="">-- Chọn mã --</option><c:forEach var="m" items="${dsMaGiamGia}"><option value="${m.id}">${m.maGiamGia} — ${m.hangThanhVien.tenHangThanhVien}</option></c:forEach></select></div>
                    <div class="col-md-4"><button class="btn btn-success w-100" type="submit"><i class="fa-solid fa-check-double"></i> Cấp cho khách đã chọn</button></div>
                </div>
                <div class="d-flex flex-wrap gap-2 align-items-center mb-2">
                    <input id="grantCustomerSearch" type="search" class="form-control" style="max-width:360px" placeholder="Tìm tên, số điện thoại hoặc email..." oninput="filterGrantCustomers()">
                    <label class="form-check d-flex align-items-center gap-2 mb-0"><input id="grantSelectVisible" class="form-check-input mt-0" type="checkbox" onchange="toggleVisibleGrantCustomers(this)"><span>Chọn tất cả khách đang hiển thị</span></label>
                    <span class="text-muted small">Đã chọn: <b id="grantSelectedCount">0</b></span>
                </div>
                <div class="border rounded p-2" style="max-height:260px;overflow:auto" id="grantCustomerList">
                    <c:forEach var="kh" items="${dsKhachHang}">
                        <label class="grant-customer-row form-check d-flex align-items-center gap-2 p-2 mb-0 border-bottom">
                            <input class="form-check-input mt-0 grant-customer-check" type="checkbox" name="idKhachHang" value="${kh.id}" onchange="updateGrantSelection()">
                            <span><b><c:out value="${kh.hoTen}"/></b> <small class="text-muted">— <c:out value="${kh.soDienThoai}"/> — <c:out value="${kh.email}"/></small></span>
                        </label>
                    </c:forEach>
                    <c:if test="${empty dsKhachHang}"><div class="text-muted p-2">Không có khách hàng.</div></c:if>
                </div>
            </form>
            <div class="table-responsive mt-3"><table class="table table-bordered table-sm align-middle coupon-grant-table"><thead><tr><th>Khách hàng</th><th>Mã</th><th>Hạng</th><th>Thời gian cấp</th><th>Trạng thái</th><th></th></tr></thead><tbody>
                <c:forEach var="g" items="${dsCapQuyen}"><tr><td><c:out value="${g.khachHang.hoTen}"/></td><td>${g.maGiamGia.maGiamGia}</td><td>${g.maGiamGia.hangThanhVien.tenHangThanhVien}</td><td>${g.thoiGianCap}</td><td>${g.trangThai}</td><td><c:if test="${g.trangThai == 'CHO_SU_DUNG'}"><form action="${pageContext.request.contextPath}/ma-giam-gia" method="post"><input type="hidden" name="action" value="thuHoi"><input type="hidden" name="idCapQuyen" value="${g.id}"><button class="btn btn-outline-danger btn-sm" type="submit">Thu hồi</button></form></c:if></td></tr></c:forEach>
                <c:if test="${empty dsCapQuyen}"><tr><td colspan="6" class="text-center text-muted">Chưa có mã được cấp riêng.</td></tr></c:if>
            </tbody></table></div>
        </div>
    </div>

    <!-- BẢNG DANH SÁCH -->
    <div class="card shadow-sm">
        <div class="card-header bg-secondary text-white">
            <h5 class="mb-0">
                <i class="fa-solid fa-table-list"></i> Danh sách mã giảm giá
                <span class="badge bg-light text-dark ms-2">${dsMaGiamGia.size()} mã</span>
            </h5>
        </div>
        <div class="card-body">
            <div class="table-responsive">
                <table class="table table-bordered table-striped table-hover align-middle text-center coupon-list-table">
                    <thead class="table-dark">
                    <tr>
                        <th>ID</th>
                        <th>Mã code</th>
                        <th>Hạng áp dụng</th>
                        <th>Điều kiện</th>
                        <th>Loại</th>
                        <th>Giá trị</th>
                        <th>Bắt đầu</th>
                        <th>Kết thúc</th>
                        <th>Lượt còn</th>
                        <th>Trạng thái</th>
                        <th>Thao tác</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="mgg" items="${dsMaGiamGia}">
                        <tr>
                            <td>${mgg.id}</td>
                            <td class="fw-bold text-primary">${mgg.maGiamGia}</td>
                            <td>${mgg.hangThanhVien.tenHangThanhVien}</td>
                            <td><c:choose><c:when test="${mgg.chiDanhChoKhachDuocCap}">Chỉ khách được cấp</c:when><c:when test="${mgg.yeuCauTaiKhoanMoi}">Tài khoản dưới 30 ngày</c:when><c:otherwise>Thẻ đúng hạng</c:otherwise></c:choose></td>
                            <td>${mgg.loaiGiamGia}</td>
                            <td class="fw-bold text-danger">
                                <c:choose>
                                    <c:when test="${mgg.loaiGiamGia == 'Phần trăm'}">${mgg.giaTri}%</c:when>
                                    <c:otherwise><fmt:formatNumber value="${mgg.giaTri}" type="number"/> đ</c:otherwise>
                                </c:choose>
                            </td>
                            <td><small>${mgg.batDauLuc}</small></td>
                            <td><small>${mgg.ketThucLuc}</small></td>
                            <td>${mgg.soLuotDaDung}</td>
                            <td>
                                <span class="badge ${mgg.trangThai == 'Hoạt động' ? 'bg-success' : 'bg-danger'}">${mgg.trangThai}</span>
                            </td>
                            <td>
                                <a href="${pageContext.request.contextPath}/ma-giam-gia?action=form&id=${mgg.id}" class="btn btn-warning btn-sm" title="Sửa">
                                    <i class="fa-solid fa-pen"></i>
                                </a>
                                <form action="${pageContext.request.contextPath}/ma-giam-gia" method="POST" class="d-inline">
                                    <input type="hidden" name="action" value="doiTrangThai">
                                    <input type="hidden" name="id" value="${mgg.id}">
                                    <button type="submit" class="btn btn-secondary btn-sm" title="Đổi trạng thái"><i class="fa-solid fa-rotate"></i></button>
                                </form>
                                <form action="${pageContext.request.contextPath}/ma-giam-gia" method="POST" class="d-inline"
                                      onsubmit="return confirm('Xóa mã giảm giá này?');">
                                    <input type="hidden" name="action" value="xoa">
                                    <input type="hidden" name="id" value="${mgg.id}">
                                    <button type="submit" class="btn btn-danger btn-sm" title="Xóa"><i class="fa-solid fa-trash"></i></button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty dsMaGiamGia}">
                        <tr><td colspan="11" class="text-muted">Chưa có mã giảm giá nào.</td></tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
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
        grantRows().forEach(row => {
            if (row.style.display !== 'none') row.querySelector('.grant-customer-check').checked = master.checked;
        });
        updateGrantSelection();
    }
    function validateGrantSelection() {
        if (document.querySelectorAll('.grant-customer-check:checked').length) return true;
        alert('Vui lòng tích chọn ít nhất một khách hàng.');
        return false;
    }
</script>
<%@ include file="/layout/footer.jspf" %>
