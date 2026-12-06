<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="tieuDe" value="Quản lý thanh toán"/>
<c:set var="menu" value="thanh-toan"/>
<c:set var="useBootstrap" value="true"/>
<%@ include file="/layout/header.jspf" %>
<div class="container-fluid legacy-page py-3">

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

    <div class="alert alert-info d-flex justify-content-between align-items-center flex-wrap gap-2 mb-4">
        <span><strong>Trang tra cứu chỉ đọc.</strong> Thanh toán đơn phòng được tạo trong chi tiết đơn đặt phòng.</span>
        <a class="btn btn-outline-primary btn-sm" href="${pageContext.request.contextPath}/khach-hang#the-thanh-vien">Nạp tiền thẻ hội viên</a>
    </div>

    <!-- TÌM KIẾM -->
    <form class="card shadow-sm mb-4" method="get" action="${pageContext.request.contextPath}/thanh-toan">
        <div class="card-body row g-2 align-items-end">
            <div class="col-md-4">
                <label class="form-label fw-bold">Mã đặt phòng / mã QR thẻ</label>
                <input type="text" class="form-control" name="tuKhoa" value="<c:out value='${tuKhoa}'/>" placeholder="VD: DP2026001 hoặc mã QR">
            </div>
            <div class="col-md-3">
                <label class="form-label fw-bold">Phương thức</label>
                <select class="form-select" name="phuongThucLoc">
                    <option value="">Tất cả</option>
                    <option value="Tiền mặt" ${phuongThucLoc == 'Tiền mặt' ? 'selected' : ''}>Tiền mặt</option>
                    <option value="VNPay" ${phuongThucLoc == 'VNPay' ? 'selected' : ''}>VNPay</option>
                    <option value="Thẻ" ${phuongThucLoc == 'Thẻ' ? 'selected' : ''}>Thẻ</option>
                </select>
            </div>
            <div class="col-md-3">
                <label class="form-label fw-bold">Trạng thái</label>
                <select class="form-select" name="trangThaiLoc">
                    <option value="">Tất cả</option>
                    <option value="Thành công" ${trangThaiLoc == 'Thành công' ? 'selected' : ''}>Thành công</option>
                    <option value="Chờ xử lý" ${trangThaiLoc == 'Chờ xử lý' ? 'selected' : ''}>Chờ xử lý</option>
                    <option value="Thất bại" ${trangThaiLoc == 'Thất bại' ? 'selected' : ''}>Thất bại</option>
                    <option value="Đã hoàn" ${trangThaiLoc == 'Đã hoàn' ? 'selected' : ''}>Đã hoàn</option>
                </select>
            </div>
            <div class="col-md-2 text-end">
                <button type="submit" class="btn btn-primary w-100"><i class="fa-solid fa-search"></i> Lọc</button>
            </div>
        </div>
    </form>

    <!-- BẢNG DANH SÁCH -->
    <div class="card shadow-sm">
        <div class="card-header bg-secondary text-white">
            <h5 class="mb-0">
                <i class="fa-solid fa-table-list"></i> Danh sách giao dịch thanh toán
                <span class="badge bg-light text-dark ms-2">${dsThanhToan.size()} giao dịch</span>
            </h5>
        </div>
        <div class="card-body">
            <div class="table-responsive">
                <table class="table table-bordered table-striped table-hover align-middle text-center">
                    <thead class="table-dark">
                    <tr>
                        <th>ID</th>
                        <th>Mã đặt phòng</th>
                        <th>Phương thức</th>
                        <th>Số tiền</th>
                        <th>Trạng thái</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="tt" items="${dsThanhToan}">
                        <tr>
                            <td>${tt.id}</td>
                            <td class="fw-bold">
                                <c:choose>
                                    <c:when test="${not empty tt.datPhong}">${tt.datPhong.maDatPhong}</c:when>
                                    <c:when test="${not empty tt.theThanhVien}">Thẻ ${tt.theThanhVien.maQr}</c:when>
                                    <c:otherwise>—</c:otherwise>
                                </c:choose>
                            </td>
                            <td>${tt.phuongThucThanhToan}</td>
                            <td class="text-danger fw-bold"><fmt:formatNumber value="${tt.tienThanhToan}" type="number"/> đ</td>
                            <td>
                                <span class="badge ${tt.trangThai == 'Thành công' ? 'bg-success' : (tt.trangThai == 'Chờ xử lý' ? 'bg-warning text-dark' : 'bg-danger')}">
                                    ${tt.trangThai}
                                </span>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty dsThanhToan}">
                        <tr><td colspan="5" class="text-muted">Chưa có giao dịch thanh toán nào.</td></tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>
<%@ include file="/layout/footer.jspf" %>
