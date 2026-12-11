<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="tieuDe" value="Quản lý khu vực"/><c:set var="menu" value="khu-vuc"/><c:set var="useBootstrap" value="true"/>
<%@ include file="/layout/header.jspf" %>

<style>
    .location-heading-actions { display:flex; align-items:center; justify-content:flex-end; gap:10px; flex-wrap:wrap; }
    .location-filters { display:grid; grid-template-columns:minmax(220px,2fr) minmax(180px,1.2fr) minmax(145px,1fr) minmax(105px,.65fr) auto; gap:14px; align-items:end; }
    .location-table th:last-child,.location-table td:last-child { width:180px; text-align:right; }
    .location-row-actions { display:flex; justify-content:flex-end; align-items:center; gap:8px; white-space:nowrap; }
    .location-row-actions form { margin:0; }
    .location-list-footer { display:flex; justify-content:space-between; align-items:center; gap:12px; flex-wrap:wrap; padding:14px 20px; border-top:1px solid var(--border-color,#e2e8e4); color:var(--text-muted,#718096); font-size:13px; }
    .location-pagination { display:flex; align-items:center; gap:6px; margin:0; padding:0; list-style:none; }
    .location-pagination a,.location-pagination span { display:inline-flex; min-width:34px; height:34px; align-items:center; justify-content:center; padding:0 10px; border:1px solid #d8e1dc; border-radius:8px; background:#fff; color:#4f7868; text-decoration:none; }
    .location-pagination .active a { border-color:#557c56; background:#557c56; color:#fff; }
    .location-pagination .disabled span { color:#a0aaa4; background:#f7f9f7; }
    .location-dialog { position:fixed; inset:0; z-index:2200; display:none; align-items:center; justify-content:center; overflow-y:auto; padding:20px; background:rgba(28,38,34,.58); }
    .location-dialog.is-open { display:flex; }
    .location-dialog-card { width:min(520px,100%); max-height:calc(100vh - 40px); overflow:auto; border:1px solid #dce5df; border-radius:16px; background:#fff; box-shadow:0 18px 48px rgba(26,45,36,.2); }
    .location-dialog-header { display:flex; align-items:center; justify-content:space-between; gap:16px; padding:18px 22px; border-bottom:1px solid #e5ece7; background:#f7f9f7; }
    .location-dialog-title { margin:0; color:#173a2f; font-family:Georgia,serif; font-size:23px; }
    .location-dialog-body { padding:22px; }
    .location-dialog-footer { display:flex; justify-content:flex-end; gap:10px; padding:14px 22px; border-top:1px solid #e5ece7; }
    .location-dialog .form-label { color:#34443b; font-weight:700; }
    .location-dialog .form-control,.location-dialog .form-select { min-height:44px; border-color:#d5dfd8; border-radius:9px; }
    @media(max-width:900px) { .location-filters { grid-template-columns:repeat(2,minmax(0,1fr)); } }
    @media(max-width:560px) { .location-filters { grid-template-columns:1fr; } .location-heading-actions { width:100%; justify-content:flex-start; } }
</style>

<c:if test="${not empty thongBao}"><div class="alert alert-success"><c:out value="${thongBao}"/></div></c:if>
<c:if test="${not empty loi}"><div class="alert alert-danger"><c:out value="${loi}"/></div></c:if>

<div class="page-heading">
    <div>
        <div class="eyebrow">CẤU HÌNH KHÁCH SẠN</div>
        <h1>Quản lý khu vực</h1>
        <p>Quản lý danh sách tòa nhà và tầng.</p>
    </div>
    <div class="location-heading-actions">
        <button class="btn btn-success" type="button" data-location-open="modalToa"><i class='bx bx-buildings'></i> Thêm tòa nhà</button>
        <button class="btn btn-success" type="button" data-location-open="modalTang"><i class='bx bx-layer-plus'></i> Thêm tầng</button>
    </div>
</div>

<form class="panel" method="get" action="${pageContext.request.contextPath}/quan-ly-khu-vuc" style="margin-bottom:18px">
    <div class="location-filters">
        <div class="field"><label for="tuKhoa">Tìm khu vực</label><input id="tuKhoa" class="form-control" name="tuKhoa" value="<c:out value='${tuKhoa}'/>" placeholder="Mã, tên tòa hoặc số tầng"></div>
        <div class="field"><label for="idToa">Tòa nhà</label><select id="idToa" class="form-select" name="idToa"><option value="">Tất cả tòa</option><c:forEach items="${dsToaNha}" var="toa"><option value="${toa.idToaNha}" ${idToaLoc eq toa.idToaNha ? 'selected' : ''}><c:out value="${toa.maToaNha}"/> · <c:out value="${toa.ten}"/></option></c:forEach></select></div>
        <div class="field"><label for="loai">Loại khu vực</label><select id="loai" class="form-select" name="loai"><option value="">Tòa và tầng</option><option value="toa" ${loaiLoc eq 'toa' ? 'selected' : ''}>Tòa nhà</option><option value="tang" ${loaiLoc eq 'tang' ? 'selected' : ''}>Tầng</option></select></div>
        <div class="field"><label for="soTang">Số tầng</label><input id="soTang" class="form-control" type="number" name="soTang" min="0" max="200" value="${soTangLoc}" placeholder="Tất cả"></div>
        <div class="d-flex gap-2"><button class="btn btn-success" type="submit"><i class='bx bx-search'></i> Lọc</button><a class="btn btn-ghost" href="${pageContext.request.contextPath}/quan-ly-khu-vuc">Xóa lọc</a></div>
    </div>
</form>

<div class="table-panel">
    <div class="table-scroll">
        <table class="location-table">
            <thead><tr><th>Loại</th><th>Mã tòa</th><th>Tên tòa</th><th>Tầng</th><th>Thao tác</th></tr></thead>
            <tbody>
            <c:forEach items="${dongKhuVuc}" var="row">
                <tr>
                    <td><span class="status ${row.loai eq 'toa' ? 'status-success' : 'status-warning'}"><span class="status-dot"></span><c:out value="${row.loai eq 'toa' ? 'Tòa nhà' : 'Tầng'}"/></span></td>
                    <td><c:out value="${row.maToa}"/></td>
                    <td><c:out value="${row.tenToa}"/></td>
                    <td><c:choose><c:when test="${row.loai eq 'tang'}">Tầng ${row.soTang}</c:when><c:otherwise>—</c:otherwise></c:choose></td>
                    <td><div class="location-row-actions">
                        <a class="btn btn-ghost btn-small" href="${pageContext.request.contextPath}/quan-ly-khu-vuc?editType=${row.loai}&amp;editId=${row.id}"><i class='bx bx-edit-alt'></i> Sửa</a>
                        <form method="post" action="${pageContext.request.contextPath}/quan-ly-khu-vuc" onsubmit="return confirm('Xóa khu vực này? Khu vực có phòng hoặc tầng đang dùng sẽ không thể xóa.')"><input type="hidden" name="action" value="xoa"><input type="hidden" name="id" value="${row.id}"><input type="hidden" name="loai" value="${row.loai}"><button class="btn btn-danger btn-small" type="submit"><i class='bx bx-trash'></i> Xóa</button></form>
                    </div></td>
                </tr>
            </c:forEach>
            <c:if test="${empty dongKhuVuc}"><tr><td colspan="5" class="text-center text-muted py-4">Không tìm thấy khu vực phù hợp.</td></tr></c:if>
            </tbody>
        </table>
    </div>
    <div class="location-list-footer">
        <span>Tổng cộng <strong>${totalRows}</strong> khu vực · Trang ${page}/${totalPages}</span>
        <c:if test="${totalPages gt 1}">
            <nav aria-label="Phân trang khu vực"><ul class="location-pagination">
                <c:url var="prevUrl" value="/quan-ly-khu-vuc"><c:param name="page" value="${page - 1}"/><c:param name="tuKhoa" value="${tuKhoa}"/><c:param name="idToa" value="${idToaLoc}"/><c:param name="loai" value="${loaiLoc}"/><c:param name="soTang" value="${soTangLoc}"/></c:url>
                <li class="${page le 1 ? 'disabled' : ''}"><c:choose><c:when test="${page le 1}"><span aria-disabled="true">‹</span></c:when><c:otherwise><a href="${prevUrl}" aria-label="Trang trước">‹</a></c:otherwise></c:choose></li>
                <c:forEach begin="1" end="${totalPages}" var="p"><c:url var="pageUrl" value="/quan-ly-khu-vuc"><c:param name="page" value="${p}"/><c:param name="tuKhoa" value="${tuKhoa}"/><c:param name="idToa" value="${idToaLoc}"/><c:param name="loai" value="${loaiLoc}"/><c:param name="soTang" value="${soTangLoc}"/></c:url><li class="${p eq page ? 'active' : ''}"><a href="${pageUrl}">${p}</a></li></c:forEach>
                <c:url var="nextUrl" value="/quan-ly-khu-vuc"><c:param name="page" value="${page + 1}"/><c:param name="tuKhoa" value="${tuKhoa}"/><c:param name="idToa" value="${idToaLoc}"/><c:param name="loai" value="${loaiLoc}"/><c:param name="soTang" value="${soTangLoc}"/></c:url>
                <li class="${page ge totalPages ? 'disabled' : ''}"><c:choose><c:when test="${page ge totalPages}"><span aria-disabled="true">›</span></c:when><c:otherwise><a href="${nextUrl}" aria-label="Trang sau">›</a></c:otherwise></c:choose></li>
            </ul></nav>
        </c:if>
    </div>
</div>

<div class="location-dialog" id="modalToa" role="dialog" aria-modal="true" aria-labelledby="modalToaTitle" aria-hidden="true">
    <div class="location-dialog-card">
        <form method="post" action="${pageContext.request.contextPath}/quan-ly-khu-vuc">
            <div class="location-dialog-header"><h2 class="location-dialog-title" id="modalToaTitle"><c:choose><c:when test="${editType eq 'toa'}">Sửa tòa nhà</c:when><c:otherwise>Thêm tòa nhà</c:otherwise></c:choose></h2><button type="button" class="btn-close" data-location-close aria-label="Đóng"></button></div>
            <div class="location-dialog-body"><input type="hidden" name="action" value="luuToa"><c:if test="${editType eq 'toa'}"><input type="hidden" name="id" value="${editToa.idToaNha}"></c:if>
                <div class="mb-3"><label class="form-label" for="maToa">Mã tòa</label><input id="maToa" class="form-control" name="maToa" maxlength="5" required value="<c:out value='${editToa.maToaNha}'/>" placeholder="VD: A"></div>
                <div><label class="form-label" for="tenToa">Tên tòa</label><input id="tenToa" class="form-control" name="tenToa" maxlength="100" required value="<c:out value='${editToa.ten}'/>" placeholder="Tên tòa nhà"></div>
            </div>
            <div class="location-dialog-footer"><button class="btn btn-ghost" type="button" data-location-close>Hủy</button><button class="btn btn-success" type="submit"><c:choose><c:when test="${editType eq 'toa'}">Lưu thay đổi</c:when><c:otherwise>Thêm tòa nhà</c:otherwise></c:choose></button></div>
        </form>
    </div>
</div>

<div class="location-dialog" id="modalTang" role="dialog" aria-modal="true" aria-labelledby="modalTangTitle" aria-hidden="true">
    <div class="location-dialog-card">
        <form method="post" action="${pageContext.request.contextPath}/quan-ly-khu-vuc">
            <div class="location-dialog-header"><h2 class="location-dialog-title" id="modalTangTitle"><c:choose><c:when test="${editType eq 'tang'}">Sửa tầng</c:when><c:otherwise>Thêm tầng</c:otherwise></c:choose></h2><button type="button" class="btn-close" data-location-close aria-label="Đóng"></button></div>
            <div class="location-dialog-body"><input type="hidden" name="action" value="luuTang"><c:if test="${editType eq 'tang'}"><input type="hidden" name="id" value="${editTang.idTang}"></c:if>
                <div class="mb-3"><label class="form-label" for="toaTang">Tòa nhà</label><select id="toaTang" class="form-select" name="idToa" required><option value="">-- Chọn tòa --</option><c:forEach items="${dsToaNha}" var="toa"><option value="${toa.idToaNha}" ${editTang.toaNha.idToaNha eq toa.idToaNha ? 'selected' : ''}><c:out value="${toa.maToaNha}"/> · <c:out value="${toa.ten}"/></option></c:forEach></select></div>
                <div><label class="form-label" for="soTang">Số tầng</label><input id="soTang" class="form-control" type="number" name="soTang" min="0" max="200" required value="${editTang.soTang}" placeholder="VD: 1"></div>
            </div>
            <div class="location-dialog-footer"><button class="btn btn-ghost" type="button" data-location-close>Hủy</button><button class="btn btn-success" type="submit"><c:choose><c:when test="${editType eq 'tang'}">Lưu thay đổi</c:when><c:otherwise>Thêm tầng</c:otherwise></c:choose></button></div>
        </form>
    </div>
</div>

<script>
    document.addEventListener('DOMContentLoaded', function () {
        var dialogs = ['modalToa', 'modalTang'].map(function (id) { return document.getElementById(id); }).filter(Boolean);
        dialogs.forEach(function (dialog) { document.body.appendChild(dialog); });
        function openDialog(id) {
            var dialog = document.getElementById(id);
            if (!dialog) return;
            dialog.classList.add('is-open');
            dialog.setAttribute('aria-hidden', 'false');
            var firstField = dialog.querySelector('input:not([type="hidden"]),select');
            if (firstField) firstField.focus();
        }
        function closeDialog(dialog) {
            dialog.classList.remove('is-open');
            dialog.setAttribute('aria-hidden', 'true');
        }
        document.querySelectorAll('[data-location-open]').forEach(function (button) {
            button.addEventListener('click', function () { openDialog(button.getAttribute('data-location-open')); });
        });
        dialogs.forEach(function (dialog) {
            dialog.addEventListener('click', function (event) {
                if (event.target === dialog || event.target.closest('[data-location-close]')) closeDialog(dialog);
            });
        });
        document.addEventListener('keydown', function (event) {
            if (event.key === 'Escape') dialogs.forEach(closeDialog);
        });
        var editDialog = '${editType eq "toa" ? "modalToa" : (editType eq "tang" ? "modalTang" : "")}';
        if (editDialog) openDialog(editDialog);
    });
</script>

<%@ include file="/layout/footer.jspf" %>
