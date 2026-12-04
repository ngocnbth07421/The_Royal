<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="tieuDe" value="Quỹ tiền mặt & Tài khoản"/>
<c:set var="menu" value="tai-chinh"/>
<c:set var="useBootstrap" value="true"/>
<%@ include file="/layout/header.jspf" %>
<div class="container-fluid legacy-page py-3">
    <c:if test="${not empty thongBao}"><div class="alert alert-success alert-dismissible fade show"><c:out value="${thongBao}"/><button class="btn-close" data-bs-dismiss="alert"></button></div></c:if>
    <c:if test="${not empty loi}"><div class="alert alert-danger alert-dismissible fade show"><c:out value="${loi}"/><button class="btn-close" data-bs-dismiss="alert"></button></div></c:if>
    <div class="mb-4">
        <h2 class="fw-bold"><i class="fa-solid fa-wallet text-success"></i> Quỹ tiền mặt &amp; Tài khoản</h2>
        <p class="text-muted mb-0">Theo dõi tiền mặt thu qua thanh toán thành công, các khoản thu chi tại quầy và số dư tài khoản ngân hàng.</p>
    </div>

    <div class="row g-3 mb-4">
        <div class="col-lg-6">
            <div class="card shadow-sm h-100">
                <div class="card-header fw-bold"><i class="fa-solid fa-money-bill-wave me-2 text-success"></i>Ghi nhận thu chi</div>
                <div class="card-body">
                    <form method="post" action="${pageContext.request.contextPath}/quan-ly-tai-chinh" class="row g-3">
                        <input type="hidden" name="action" value="ghiNhan">
                        <div class="col-md-6"><label class="form-label">Quỹ / tài khoản</label><select class="form-select" name="idTaiKhoan" required><option value="">Chọn tài khoản</option><c:forEach items="${taiKhoanTaiChinh}" var="a"><c:if test="${a.trangThai == 'HOAT_DONG'}"><option value="${a.id}"><c:out value="${a.tenTaiKhoan}"/></option></c:if></c:forEach></select></div>
                        <div class="col-md-6"><label class="form-label">Loại giao dịch</label><select class="form-select" name="loaiGiaoDich" required><option value="THU">Thu tiền</option><option value="CHI">Chi tiền</option></select></div>
                        <div class="col-md-6"><label class="form-label">Số tiền (VND)</label><input class="form-control" type="number" name="soTien" min="1" step="1" required></div>
                        <div class="col-md-6"><label class="form-label">Nội dung</label><input class="form-control" name="ghiChu" maxlength="255" placeholder="Ví dụ: mua vật tư, thu khác" required></div>
                        <div class="col-12 text-end"><button class="btn btn-success"><i class="fa-solid fa-floppy-disk me-1"></i>Ghi nhận</button></div>
                    </form>
                    <div class="small text-muted mt-3">Các khoản thanh toán tiền mặt thành công được cộng tự động vào quỹ tiền mặt; không cần nhập lại.</div>
                </div>
            </div>
        </div>
        <div class="col-lg-6">
            <div class="card shadow-sm h-100">
                <div class="card-header fw-bold"><i class="fa-solid fa-building-columns me-2 text-primary"></i>Thêm tài khoản ngân hàng</div>
                <div class="card-body">
                    <form method="post" action="${pageContext.request.contextPath}/quan-ly-tai-chinh" class="row g-3">
                        <input type="hidden" name="action" value="taoTaiKhoan">
                        <div class="col-md-6"><label class="form-label">Tên hiển thị</label><input class="form-control" name="tenTaiKhoan" maxlength="120" placeholder="Ví dụ: Tài khoản nhận VNPay" required></div>
                        <div class="col-md-6"><label class="form-label">Ngân hàng</label><input class="form-control" name="tenNganHang" maxlength="100" required></div>
                        <div class="col-md-6"><label class="form-label">Số tài khoản</label><input class="form-control" name="soTaiKhoan" maxlength="50" required></div>
                        <div class="col-md-6"><label class="form-label">Số dư đầu kỳ (VND)</label><input class="form-control" type="number" name="soDuDauKy" min="0" step="1" value="0" required></div>
                        <div class="col-12 text-end"><button class="btn btn-primary"><i class="fa-solid fa-plus me-1"></i>Thêm tài khoản</button></div>
                    </form>
                </div>
            </div>
        </div>
    </div>

    <div class="card shadow-sm mb-4">
        <div class="card-header fw-bold"><i class="fa-solid fa-wallet me-2"></i>Quỹ và tài khoản đang quản lý</div>
        <div class="table-responsive"><table class="table table-hover align-middle mb-0"><thead class="table-light"><tr><th>Tài khoản</th><th>Ngân hàng / số tài khoản</th><th>Loại</th><th class="text-end">Số dư đầu kỳ</th><th class="text-end">Số dư hiện tại</th><th>Trạng thái</th><th></th></tr></thead><tbody>
        <c:forEach items="${taiKhoanTaiChinh}" var="a"><tr>
            <td><strong><c:out value="${a.tenTaiKhoan}"/></strong><div class="small text-muted"><c:out value="${a.maTaiKhoan}"/></div></td>
            <td><c:choose><c:when test="${not empty a.tenNganHang}"><c:out value="${a.tenNganHang}"/> · <c:out value="${a.soTaiKhoan}"/></c:when><c:otherwise>Quầy lễ tân</c:otherwise></c:choose></td>
            <td>${a.loaiTaiKhoan == 'TIEN_MAT' ? 'Tiền mặt' : 'Ngân hàng'}</td>
            <td class="text-end"><fmt:formatNumber value="${a.soDuDauKy}" groupingUsed="true"/> ₫</td>
            <td class="text-end fw-bold text-success"><fmt:formatNumber value="${a.soDuHienTai}" groupingUsed="true"/> ₫</td>
            <td><span class="badge ${a.trangThai == 'HOAT_DONG' ? 'bg-success' : 'bg-secondary'}">${a.trangThai == 'HOAT_DONG' ? 'Hoạt động' : 'Đã khóa'}</span></td>
            <td><c:if test="${a.loaiTaiKhoan == 'NGAN_HANG'}"><form method="post" action="${pageContext.request.contextPath}/quan-ly-tai-chinh"><input type="hidden" name="action" value="doiTrangThai"><input type="hidden" name="id" value="${a.id}"><input type="hidden" name="trangThai" value="${a.trangThai == 'HOAT_DONG' ? 'BI_KHOA' : 'HOAT_DONG'}"><button class="btn btn-sm btn-outline-secondary">${a.trangThai == 'HOAT_DONG' ? 'Khóa' : 'Mở khóa'}</button></form></c:if></td>
        </tr></c:forEach>
        </tbody></table></div>
    </div>

    <div class="card shadow-sm">
        <div class="card-header fw-bold"><i class="fa-solid fa-list me-2"></i>Lịch sử thu chi gần nhất <span class="badge bg-light text-dark">Tối đa 200 giao dịch</span></div>
        <div class="table-responsive"><table class="table table-striped align-middle mb-0"><thead class="table-dark"><tr><th>Mã</th><th>Thời gian</th><th>Tài khoản</th><th>Loại</th><th class="text-end">Số tiền</th><th>Nội dung</th></tr></thead><tbody>
        <c:forEach items="${giaoDichQuy}" var="g"><tr><td>${g.id}</td><td>${g.thoiGianHienThi}</td><td><c:out value="${g.taiKhoan.tenTaiKhoan}"/></td><td><span class="badge ${g.loaiGiaoDich == 'THU' ? 'bg-success' : 'bg-danger'}">${g.loaiGiaoDich == 'THU' ? 'Thu' : 'Chi'}</span></td><td class="text-end fw-bold"><fmt:formatNumber value="${g.soTien}" groupingUsed="true"/> ₫</td><td><c:out value="${g.ghiChu}"/></td></tr></c:forEach>
        <c:if test="${empty giaoDichQuy}"><tr><td colspan="6" class="text-center text-muted py-4">Chưa có khoản thu chi thủ công.</td></tr></c:if>
        </tbody></table></div>
    </div>
</div>
<%@ include file="/layout/footer.jspf" %>
