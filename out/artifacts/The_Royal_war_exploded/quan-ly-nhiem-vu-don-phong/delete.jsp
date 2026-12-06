<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tieuDe" value="Xóa nhiệm vụ dọn phòng"/>
<c:set var="menu" value="nhiem-vu-don-phong"/>
<c:set var="useBootstrap" value="true"/>
<%@ include file="/layout/header.jspf" %>

<main class="container py-3" style="max-width:800px">
    <section class="panel">
        <div class="panel-head"><div><h3><i class="bx bx-trash"></i> Xác nhận xóa nhiệm vụ</h3><p class="panel-sub">Thao tác này sẽ xóa bản ghi nhiệm vụ khỏi cơ sở dữ liệu.</p></div></div>
        <p>Bạn có chắc muốn xóa nhiệm vụ <strong>#<c:out value="${task.idNhiemVu}"/></strong> cho phòng <strong><c:out value="${task.phong.maPhong}"/></strong> không?</p>
        <p class="text-muted">Đặt phòng liên quan: <c:out value="${task.datPhongChiTiet.datPhong.maDatPhong}"/></p>
        <form method="post" action="${pageContext.request.contextPath}/quan-ly-nhiem-vu-don-phong/delete">
            <input type="hidden" name="id" value="${task.idNhiemVu}">
            <div class="d-flex justify-content-end gap-2 mt-4">
                <a class="btn btn-ghost" href="${pageContext.request.contextPath}/quan-ly-nhiem-vu-don-phong/detail?id=${task.idNhiemVu}">Hủy</a>
                <button class="btn btn-danger" type="submit"><i class="bx bx-trash"></i> Xóa nhiệm vụ</button>
            </div>
        </form>
    </section>
</main>
<%@ include file="/layout/footer.jspf" %>
