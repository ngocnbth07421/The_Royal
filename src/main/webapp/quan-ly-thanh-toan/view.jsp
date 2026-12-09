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
        <span><strong>Tra cứu giao dịch và lịch sử nạp thẻ.</strong> Có thể quét QR thẻ để lọc lịch sử giao dịch.</span>
        <a class="btn btn-primary btn-sm" href="${pageContext.request.contextPath}/thanh-toan/nap-the"><i class="fa-solid fa-wallet"></i> Nạp tiền thẻ thành viên</a>
    </div>

    <!-- TÌM KIẾM -->
    <form id="paymentFilterForm" class="card shadow-sm mb-4" method="get" action="${pageContext.request.contextPath}/thanh-toan">
        <div class="card-body row g-2 align-items-end">
            <div class="col-md-3">
                <label class="form-label fw-bold">Từ khóa</label>
                <input type="text" class="form-control" name="tuKhoa" value="<c:out value='${tuKhoa}'/>" placeholder="Tên khách, mã đơn hoặc mã thẻ">
            </div>
            <div class="col-md-2">
                <label class="form-label fw-bold" for="idTheLoc">ID thẻ / quét mã QR</label>
                <div class="input-group"><input id="idTheLoc" type="text" class="form-control" name="idTheLoc" value="<c:out value='${idTheLoc}'/>" placeholder="ID hoặc QR"><button class="btn btn-outline-secondary" id="startQrScan" type="button" title="Quét QR"><i class="fa-solid fa-camera"></i></button></div>
            </div>
            <div class="col-md-2">
                <label class="form-label fw-bold">ID đặt phòng</label>
                <input type="number" min="1" class="form-control" name="idDatPhongLoc" value="<c:out value='${idDatPhongLoc}'/>" placeholder="ID đơn">
            </div>
            <div class="col-md-2">
                <label class="form-label fw-bold">Phương thức</label>
                <select class="form-select" name="phuongThucLoc">
                    <option value="">Tất cả</option>
                    <option value="Tiền mặt" ${phuongThucLoc == 'Tiền mặt' ? 'selected' : ''}>Tiền mặt</option>
                    <option value="VNPay" ${phuongThucLoc == 'VNPay' ? 'selected' : ''}>VNPay</option>
                    <option value="Thẻ" ${phuongThucLoc == 'Thẻ' ? 'selected' : ''}>Thẻ</option>
                </select>
            </div>
            <div class="col-md-2">
                <label class="form-label fw-bold">Trạng thái</label>
                <select class="form-select" name="trangThaiLoc">
                    <option value="">Tất cả</option>
                    <option value="Thành công" ${trangThaiLoc == 'Thành công' ? 'selected' : ''}>Thành công</option>
                    <option value="Chờ xử lý" ${trangThaiLoc == 'Chờ xử lý' ? 'selected' : ''}>Chờ xử lý</option>
                    <option value="Thất bại" ${trangThaiLoc == 'Thất bại' ? 'selected' : ''}>Thất bại</option>
                    <option value="Đã hoàn" ${trangThaiLoc == 'Đã hoàn' ? 'selected' : ''}>Đã hoàn</option>
                </select>
            </div>
            <div class="col-md-1 text-end">
                <button type="submit" class="btn btn-primary w-100"><i class="fa-solid fa-search"></i> Lọc</button>
            </div>
        </div>
        <div id="qrScanPanel" class="px-3 pb-3" hidden><video id="qrVideo" playsinline style="width:min(100%,380px);border-radius:12px;background:#222"></video><div id="qrScanMessage" class="small text-muted mt-2"></div><button class="btn btn-sm btn-outline-secondary mt-2" id="stopQrScan" type="button">Dừng camera</button></div>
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
                        <th>ID thẻ / mã QR</th>
                        <th>ID đặt phòng / mã</th>
                        <th>Phương thức</th>
                        <th>Số tiền</th>
                        <th>Trạng thái</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="tt" items="${dsThanhToan}">
                        <tr>
                            <td>${tt.id}</td>
                            <td class="fw-bold"><c:choose><c:when test="${not empty tt.theThanhVien}">#${tt.theThanhVien.id} · <c:out value="${tt.theThanhVien.maQr}"/></c:when><c:otherwise>—</c:otherwise></c:choose></td>
                            <td class="fw-bold"><c:choose><c:when test="${not empty tt.datPhong}">#${tt.datPhong.id} · <c:out value="${tt.datPhong.maDatPhong}"/></c:when><c:otherwise>—</c:otherwise></c:choose></td>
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
                        <tr><td colspan="6" class="text-muted">Chưa có giao dịch thanh toán nào.</td></tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>
<script src="${pageContext.request.contextPath}/js/qr-scan.js?v=20261210-1"></script>
<script>window.setupQrScan({inputId:'idTheLoc',buttonId:'startQrScan',panelId:'qrScanPanel',videoId:'qrVideo',messageId:'qrScanMessage',stopId:'stopQrScan',formId:'paymentFilterForm'});</script>
<%@ include file="/layout/footer.jspf" %>
