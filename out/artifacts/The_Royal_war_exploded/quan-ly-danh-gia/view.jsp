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
        <th>Ngày đánh giá</th>
        <th>Điểm</th>
        <th>Bình luận</th>
        <th>Trạng thái</th>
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
        <td>${dg.ngayDanhGiaHienThi}</td>
        <td align="center">${dg.diemDanhGia} </td>
        <td>${dg.binhLuan}</td>
        <td align="center">
            <span class="badge ${dg.biAn ? 'bg-secondary' : 'bg-success'}">${dg.biAn ? 'Bị ẩn' : 'Hiển thị'}</span>
        </td>
        <td>${dg.biAn ? dg.lyDoAn : '—'}</td>
        <td>
            <form method="post" action="${pageContext.request.contextPath}/quan-ly-danh-gia/hide" class="review-hide-form d-flex gap-2 align-items-center">
                <input type="hidden" name="id" value="${dg.idDanhGia}">
                <input type="hidden" name="hidden" value="${not dg.biAn}">
                <c:choose>
                    <c:when test="${dg.biAn}">
                        <button class="btn btn-sm btn-success" type="submit">Hiện lại</button>
                    </c:when>
                    <c:otherwise>
                        <input class="form-control form-control-sm review-hide-reason d-none" type="text" name="lyDoAn" placeholder="Nhập lý do ẩn" maxlength="255" required>
                        <button class="btn btn-sm btn-warning review-hide-button" type="button">Ẩn</button>
                    </c:otherwise>
                </c:choose>
            </form>
        </td>
    </tr>
</c:forEach>
    <c:if test="${empty listdanh_gia}">
        <tr><td colspan="9" align="center">Chưa có dữ liệu đánh giá nào.</td></tr>
    </c:if>
</tbody></table>
</div></div></div>
</div>
<script>
document.querySelectorAll('.review-hide-button').forEach(function (button) {
    button.addEventListener('click', function () {
        const form = button.closest('.review-hide-form');
        const reason = form.querySelector('.review-hide-reason');
        reason.classList.remove('d-none');
        button.type = 'submit';
        button.textContent = 'Xác nhận ẩn';
        button.classList.remove('btn-warning');
        button.classList.add('btn-danger');
        reason.focus();
    });
});
</script>
<%@ include file="/layout/footer.jspf" %>
