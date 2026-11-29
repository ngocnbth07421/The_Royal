<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tieuDe" value="Chi tiết đánh giá"/>
<c:set var="menu" value="danh-gia"/>
<c:set var="useBootstrap" value="true"/>
<%@ include file="/layout/header.jspf" %>
<div class="container-fluid legacy-page py-3"><div class="card"><div class="card-header bg-primary text-white"><h2 class="mb-0">Chi tiết đánh giá #${dg.idDanhGia}</h2></div><div class="card-body">
<table class="table table-bordered">
    <tr>
        <th>ID Đánh giá</th>
        <td>${dg.idDanhGia}</td>
    </tr>
    <tr>
        <th>Mã phòng</th>
        <td>${dg.phong.maPhong}</td>
    </tr>
    <tr>
        <th>Email khách hàng</th>
        <td>
            <c:forEach var="kh" items="${listkhach_hang}">
                <c:if test="${kh.idKhachHang == dg.idKhachHang}">${kh.email}</c:if>
            </c:forEach>
        </td>
    </tr>
    <tr>
        <th>Điểm đánh giá</th>
        <td>${dg.diemDanhGia} / 5</td>
    </tr>
    <tr>
        <th>Bình luận</th>
        <td>${dg.binhLuan}</td>
    </tr>
    <tr>
        <th>Trạng thái hiển thị</th>
        <td>${dg.biAn ? 'Đang ẩn' : 'Hiển thị công khai'}</td>
    </tr>
    <tr>
        <th>Lý do ẩn</th>
        <td>${empty dg.lyDoAn ? 'Không có' : dg.lyDoAn}</td>
    </tr>
</table>
<a class="btn btn-primary" href="${pageContext.request.contextPath}/quan-ly-danh-gia/update?id=${dg.idDanhGia}">Sửa đánh giá này</a>
<a class="btn btn-secondary" href="${pageContext.request.contextPath}/quan-ly-danh-gia/view">Quay lại danh sách</a>
</div></div></div>
<%@ include file="/layout/footer.jspf" %>
