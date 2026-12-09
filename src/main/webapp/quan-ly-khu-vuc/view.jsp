<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="tieuDe" value="Quản lý khu vực"/><c:set var="menu" value="khu-vuc"/><c:set var="useBootstrap" value="true"/>
<%@ include file="/layout/header.jspf" %>
<div class="container-fluid legacy-page py-3">
    <c:if test="${not empty thongBao}"><div class="alert alert-success"><c:out value="${thongBao}"/></div></c:if>
    <c:if test="${not empty loi}"><div class="alert alert-danger"><c:out value="${loi}"/></div></c:if>
    <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3"><div><h1 class="h3 mb-1">Quản lý khu vực</h1><p class="text-muted mb-0">Quản lý danh sách tòa nhà và tầng.</p></div><span class="badge bg-success">${totalRows} khu vực</span></div>

    <div class="row g-3 mb-4">
        <div class="col-xl-6">
            <section class="card shadow-sm h-100">
                <div class="card-header bg-light fw-bold"><c:choose><c:when test="${editType eq 'toa'}">Sửa tòa nhà</c:when><c:otherwise>Thêm tòa nhà</c:otherwise></c:choose></div>
                <div class="card-body">
                    <form method="post" action="${pageContext.request.contextPath}/quan-ly-khu-vuc" class="row g-3 align-items-end">
                        <input type="hidden" name="action" value="luuToa"><c:if test="${editType eq 'toa'}"><input type="hidden" name="id" value="${editToa.idToaNha}"></c:if>
                        <div class="col-md-4"><label class="form-label">Mã tòa</label><input class="form-control" name="maToa" maxlength="5" required value="<c:out value='${editToa.maToaNha}'/>" placeholder="VD: A"></div>
                        <div class="col-md-5"><label class="form-label">Tên tòa</label><input class="form-control" name="tenToa" maxlength="100" required value="<c:out value='${editToa.ten}'/>" placeholder="Tên tòa nhà"></div>
                        <div class="col-md-3 d-flex gap-2"><button class="btn btn-primary flex-grow-1" type="submit"><c:choose><c:when test="${editType eq 'toa'}">Lưu sửa</c:when><c:otherwise>Thêm tòa</c:otherwise></c:choose></button><c:if test="${editType eq 'toa'}"><a class="btn btn-light" href="${pageContext.request.contextPath}/quan-ly-khu-vuc">Hủy</a></c:if></div>
                    </form>
                </div>
            </section>
        </div>
        <div class="col-xl-6">
            <section class="card shadow-sm h-100">
                <div class="card-header bg-light fw-bold"><c:choose><c:when test="${editType eq 'tang'}">Sửa tầng</c:when><c:otherwise>Thêm tầng</c:otherwise></c:choose></div>
                <div class="card-body">
                    <form method="post" action="${pageContext.request.contextPath}/quan-ly-khu-vuc" class="row g-3 align-items-end">
                        <input type="hidden" name="action" value="luuTang"><c:if test="${editType eq 'tang'}"><input type="hidden" name="id" value="${editTang.idTang}"></c:if>
                        <div class="col-md-6"><label class="form-label">Tòa nhà</label><select class="form-select" name="idToa" required><option value="">-- Chọn tòa --</option><c:forEach items="${dsToaNha}" var="toa"><option value="${toa.idToaNha}" ${(editTang.toaNha.idToaNha eq toa.idToaNha) ? 'selected' : ''}><c:out value="${toa.maToaNha}"/> · <c:out value="${toa.ten}"/></option></c:forEach></select></div>
                        <div class="col-md-3"><label class="form-label">Số tầng</label><input class="form-control" type="number" name="soTang" min="0" max="200" required value="${editTang.soTang}" placeholder="VD: 1"></div>
                        <div class="col-md-3 d-flex gap-2"><button class="btn btn-primary flex-grow-1" type="submit"><c:choose><c:when test="${editType eq 'tang'}">Lưu sửa</c:when><c:otherwise>Thêm tầng</c:otherwise></c:choose></button><c:if test="${editType eq 'tang'}"><a class="btn btn-light" href="${pageContext.request.contextPath}/quan-ly-khu-vuc">Hủy</a></c:if></div>
                    </form>
                </div>
            </section>
        </div>
    </div>

    <form class="card shadow-sm mb-4" method="get" action="${pageContext.request.contextPath}/quan-ly-khu-vuc"><div class="card-body row g-2 align-items-end">
        <div class="col-lg-5"><label class="form-label fw-bold">Tìm khu vực</label><input class="form-control" name="tuKhoa" value="<c:out value='${tuKhoa}'/>" placeholder="Mã, tên tòa hoặc số tầng"></div>
        <div class="col-lg-3"><label class="form-label fw-bold">Tòa nhà</label><select class="form-select" name="idToa"><option value="">Tất cả tòa</option><c:forEach items="${dsToaNha}" var="toa"><option value="${toa.idToaNha}" ${idToaLoc eq toa.idToaNha ? 'selected' : ''}><c:out value="${toa.maToaNha}"/> · <c:out value="${toa.ten}"/></option></c:forEach></select></div>
        <div class="col-lg-2"><label class="form-label fw-bold">Loại khu vực</label><select class="form-select" name="loai"><option value="">Tòa và tầng</option><option value="toa" ${loaiLoc eq 'toa' ? 'selected' : ''}>Tòa nhà</option><option value="tang" ${loaiLoc eq 'tang' ? 'selected' : ''}>Tầng</option></select></div>
        <div class="col-lg-2 d-flex gap-2"><button class="btn btn-primary flex-grow-1">Lọc</button><a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/quan-ly-khu-vuc">Xóa</a></div>
    </div></form>

    <section class="card shadow-sm"><div class="card-header bg-secondary text-white fw-bold">Danh sách khu vực</div><div class="card-body"><div class="table-responsive"><table class="table table-hover align-middle"><thead class="table-dark"><tr><th>Loại</th><th>Mã tòa</th><th>Tên tòa</th><th>Tầng</th><th class="text-end">Thao tác</th></tr></thead><tbody>
        <c:forEach items="${dongKhuVuc}" var="row"><tr><td><span class="badge ${row.loai eq 'toa' ? 'bg-primary' : 'bg-info text-dark'}"><c:out value="${row.loai eq 'toa' ? 'Tòa nhà' : 'Tầng'}"/></span></td><td><c:out value="${row.maToa}"/></td><td><c:out value="${row.tenToa}"/></td><td><c:choose><c:when test="${row.loai eq 'tang'}">Tầng ${row.soTang}</c:when><c:otherwise>—</c:otherwise></c:choose></td><td class="text-end"><a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/quan-ly-khu-vuc?editType=${row.loai}&amp;editId=${row.id}">Sửa</a><form method="post" action="${pageContext.request.contextPath}/quan-ly-khu-vuc" class="d-inline" onsubmit="return confirm('Xóa khu vực này? Khu vực có phòng hoặc tầng đang dùng sẽ không thể xóa.')"><input type="hidden" name="action" value="xoa"><input type="hidden" name="id" value="${row.id}"><input type="hidden" name="loai" value="${row.loai}"><button class="btn btn-sm btn-outline-danger">Xóa</button></form></td></tr></c:forEach>
        <c:if test="${empty dongKhuVuc}"><tr><td colspan="5" class="text-center text-muted py-4">Không tìm thấy khu vực phù hợp.</td></tr></c:if>
    </tbody></table></div>
    <c:if test="${totalPages gt 1}"><nav aria-label="Phân trang khu vực"><ul class="pagination justify-content-end mb-0"><c:forEach begin="1" end="${totalPages}" var="p"><li class="page-item ${p eq page ? 'active' : ''}"><c:url var="pageUrl" value="/quan-ly-khu-vuc"><c:param name="page" value="${p}"/><c:param name="tuKhoa" value="${tuKhoa}"/><c:param name="idToa" value="${idToaLoc}"/><c:param name="loai" value="${loaiLoc}"/></c:url><a class="page-link" href="${pageUrl}">${p}</a></li></c:forEach></ul></nav></c:if>
    </div></section>
</div>
<%@ include file="/layout/footer.jspf" %>
