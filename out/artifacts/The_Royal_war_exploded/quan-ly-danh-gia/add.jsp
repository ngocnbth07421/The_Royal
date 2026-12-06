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
<div class="container-fluid legacy-page py-3"><div class="card"><div class="card-header bg-primary text-white"><h2 class="mb-0">Gửi đánh giá</h2></div><div class="card-body">

<form class="row g-3" action="${pageContext.request.contextPath}/quan-ly-danh-gia/add" method="post">
    <input type="hidden" name="idPhong" value="${idPhong}">
    Điểm đánh giá (1–5 sao): <input class="form-control" type="number" name="diemDanhGia" min="1" max="5" required>
    Bình luận: <input class="form-control" type="text" name="binhLuan" maxlength="1000" required>

    <button class="btn btn-primary" type="submit">Lưu</button>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/quan-ly-danh-gia/view">Hủy</a>
</form>
</div></div></div>
<%@ include file="/layout/footer.jspf" %>
