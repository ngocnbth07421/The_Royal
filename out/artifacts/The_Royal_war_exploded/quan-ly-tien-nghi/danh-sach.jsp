<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="tieuDe" value="Tiện nghi phòng"/>
<c:set var="menu" value="tien-nghi"/>
<%@ include file="/layout/header.jspf" %>

<div class="page-heading amenity-page-heading">
    <div><div class="eyebrow">VẬN HÀNH KHÁCH SẠN</div><h1>Quản lý tiện nghi</h1><p>Quản lý danh mục và theo dõi số lượng tiện nghi được trang bị trong khách sạn.</p></div>
    <div class="heading-actions"><span class="date-chip" data-today></span><a class="btn btn-outline" href="${ctx}/tien-nghi?action=phong"><i class='bx bx-list-plus'></i> Thêm tiện nghi theo phòng</a><a class="btn btn-primary" href="${ctx}/tien-nghi?action=form"><i class='bx bx-plus'></i> Thêm tiện nghi</a></div>
</div>

<c:if test="${not empty thongBao}"><div class="alert alert-success"><c:out value="${thongBao}"/></div></c:if>
<c:if test="${not empty loi}"><div class="alert alert-danger"><c:out value="${loi}"/></div></c:if>

<section class="panel amenity-catalog-panel">
    <div class="panel-head">
        <div><h3>Danh mục tiện nghi</h3><div class="panel-sub">Mở chi tiết tiện nghi để xem thống kê và chọn các phòng được trang bị.</div></div>
        <form class="amenity-search" method="get" action="${ctx}/tien-nghi">
            <input type="search" name="tuKhoa" value="<c:out value='${tuKhoa}'/>" placeholder="Tìm tên tiện nghi..." aria-label="Tìm tiện nghi">
            <button class="btn btn-ghost" type="submit"><i class='bx bx-search'></i> Tìm</button>
            <c:if test="${not empty tuKhoa}"><a class="btn btn-ghost" href="${ctx}/tien-nghi">Xóa lọc</a></c:if>
        </form>
    </div>
    <div class="table-scroll">
        <table>
            <thead><tr><th>Mã</th><th>Tên tiện nghi</th><th class="num">Số lượng trong kho</th><th>Thao tác</th></tr></thead>
            <tbody>
            <c:forEach var="t" items="${dsTienNghi}">
                <tr>
                    <td>${t.id}</td><td><b><c:out value="${t.tenTienNghi}"/></b></td><td class="num">${t.soLuong}</td>
                    <td><div class="actions amenity-row-actions">
                        <a class="btn btn-primary btn-small" href="${ctx}/tien-nghi?action=chiTiet&id=${t.id}"><i class='bx bx-show'></i> Xem chi tiết</a>
                        <a class="btn btn-ghost btn-small" href="${ctx}/tien-nghi?action=form&id=${t.id}" title="Sửa"><i class='bx bx-edit'></i> Sửa</a>
                        <form class="inline-form" method="post" action="${ctx}/tien-nghi" onsubmit="return confirm('Xóa tiện nghi này?');">
                            <input type="hidden" name="action" value="xoa"><input type="hidden" name="id" value="${t.id}">
                            <button class="btn btn-danger btn-small" type="submit"><i class='bx bx-trash'></i> Xóa</button>
                        </form>
                    </div></td>
                </tr>
            </c:forEach>
            <c:if test="${empty dsTienNghi}"><tr><td colspan="4"><div class="amenity-empty-state"><i class='bx bx-spa'></i><b>Không tìm thấy tiện nghi</b><span>Thử từ khóa khác hoặc thêm tiện nghi mới.</span></div></td></tr></c:if>
            </tbody>
        </table>
    </div>
    <div class="table-footer"><span>${dsTienNghi.size()} tiện nghi</span></div>
</section>

<%@ include file="/layout/footer.jspf" %>
