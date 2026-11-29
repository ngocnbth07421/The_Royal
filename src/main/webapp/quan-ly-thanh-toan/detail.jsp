<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="useBootstrap" value="true" scope="request"/>
<c:set var="tieuDe" value="Chi tiết thanh toán" scope="request"/>
<c:set var="menu" value="thanh-toan" scope="request"/>
<%@ include file="/layout/header.jspf" %>
<div class="container-fluid legacy-page py-3">
<div class="container py-2">
    <div class="card shadow-sm mx-auto" style="max-width: 700px;">
        <div class="card-header bg-info text-white d-flex justify-content-between align-items-center">
            <h5 class="mb-0"><i class="fa-solid fa-receipt"></i> Chi tiết giao dịch #${tt.id}</h5>
            <a href="${pageContext.request.contextPath}/thanh-toan" class="btn btn-light btn-sm"><i class="fa-solid fa-arrow-left"></i> Quay lại</a>
        </div>
        <div class="card-body">
            <table class="table table-bordered">
                <tr><th>Mã giao dịch</th><td>#${tt.id}</td></tr>
                <tr><th>Mã đặt phòng</th><td class="fw-bold">${tt.datPhong.maDatPhong}</td></tr>
                <tr><th>Phương thức</th><td>${tt.phuongThucThanhToan}</td></tr>
                <tr><th>Số tiền</th><td class="text-danger fw-bold"><fmt:formatNumber value="${tt.tienThanhToan}" type="number"/> đ</td></tr>
                <tr><th>Trạng thái</th><td><span class="badge bg-primary">${tt.trangThai}</span></td></tr>
                <c:if test="${not empty tt.theThanhVien}">
                    <tr><th>Thẻ thành viên</th><td>${tt.theThanhVien.maQr}</td></tr>
                </c:if>
            </table>
        </div>
    </div>
</div>
</div>
<%@ include file="/layout/footer.jspf" %>
