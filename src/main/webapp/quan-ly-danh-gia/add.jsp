<%--
  Created by IntelliJ IDEA.
  User: HACHI
  Date: 15/11/2026
  Time: 5:54 CH
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tieuDe" value="Thêm đánh giá"/>
<c:set var="menu" value="danh-gia"/>
<c:set var="useBootstrap" value="true"/>
<%@ include file="/layout/header.jspf" %>
<div class="container-fluid legacy-page py-3"><div class="card"><div class="card-header bg-primary text-white"><h2 class="mb-0">Thêm đánh giá mới</h2></div><div class="card-body">

<form class="row g-3" action="${pageContext.request.contextPath}/quan-ly-danh-gia/add" method="post">
    Phòng:
    <select class="form-select" name="idPhong" required>
        <option value="">-- Chọn phòng --</option>
        <c:forEach var="phong" items="${listPhong}">
            <option value="${phong.id}">${phong.maPhong}</option>
        </c:forEach>
    </select><br><br>

    ID khách hàng:
    <select class="form-select" name="idKhachHang" required>
        <option value="">-- Chọn email khách hàng --</option>
        <c:forEach var="kh" items="${listkhach_hang}">
            <option value="${kh.idKhachHang}">${kh.email}</option>
        </c:forEach>
    </select><br><br>
    Điểm đánh giá (1-5): <input class="form-control" type="number" name="diemDanhGia" min="1" max="5" required>
    Bình luận: <input class="form-control" type="text" name="binhLuan">
    Ẩn đánh giá: <input class="form-check-input" type="checkbox" name="biAn">
    Lý do ẩn: <input class="form-control" type="text" name="lyDoAn">

    <button class="btn btn-primary" type="submit">Lưu</button>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/quan-ly-danh-gia/view">Hủy</a>
</form>
</div></div></div>
<%@ include file="/layout/footer.jspf" %>
