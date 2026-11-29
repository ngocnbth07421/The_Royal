<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tieuDe" value="Quản lý đánh giá"/>
<c:set var="menu" value="danh-gia"/>
<c:set var="useBootstrap" value="true"/>
<%@ include file="/layout/header.jspf" %>
<div class="container-fluid legacy-page py-3">
<div class="card"><div class="card-body"><div class="table-responsive">
<table class="table table-striped table-hover align-middle">
    <thead class="table-dark"><tr>
        <th>ID</th>
        <th>Mã phòng</th>
        <th>ID khách hàng</th>
        <th>Điểm</th>
        <th>Bình luận</th>
        <th>Bị ẩn</th>
        <th>Lý do ẩn</th>
        <th>Hành động</th>
    </tr></thead><tbody>
    <c:forEach var="dg" items="${listdanh_gia}">
    <tr>
        <td>${dg.idDanhGia}</td>
        <td>${dg.phong.maPhong}</td>
        <td>
            <c:forEach var="kh" items="${listkhach_hang}">
                <c:if test="${kh.idKhachHang == dg.idKhachHang}">${kh.email}</c:if>
            </c:forEach>
        </td>
        <td align="center">${dg.diemDanhGia} </td>
        <td>${dg.binhLuan}</td>
        <td align="center">${dg.biAn ? 'Đang ẩn' : 'Hiển thị'}</td>
        <td>${dg.lyDoAn}</td>
        <td>
            <form method="post" action="${pageContext.request.contextPath}/quan-ly-danh-gia/hide" style="display:inline-flex;gap:6px;align-items:center">
                <input type="hidden" name="id" value="${dg.idDanhGia}">
                <input type="hidden" name="hidden" value="${not dg.biAn}">
                <c:if test="${not dg.biAn}"><input type="text" name="lyDoAn" placeholder="Lý do ẩn" maxlength="255" required></c:if>
                <button class="btn btn-sm ${dg.biAn ? 'btn-success' : 'btn-warning'}" type="submit">${dg.biAn ? 'Hiện lại' : 'Ẩn'}</button>
            </form>
        </td>
    </tr>
</c:forEach>
    <c:if test="${empty listdanh_gia}">
        <tr><td colspan="8" align="center">Chưa có dữ liệu đánh giá nào.</td></tr>
    </c:if>
</tbody></table>
</div></div></div>
</div>
<%@ include file="/layout/footer.jspf" %>
