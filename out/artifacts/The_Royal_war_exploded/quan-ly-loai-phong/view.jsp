<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="tieuDe" value="Quản lý loại phòng"/>
<c:set var="menu" value="loai-phong"/>
<c:set var="useBootstrap" value="true"/>
<%@ include file="/layout/header.jspf" %>
<div class="container-fluid legacy-page py-3">

    <div class="d-flex align-items-center justify-content-between gap-3 mb-3">
        <h3 class="mb-0">Quản lý loại phòng</h3>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/loai-phong?action=them">
            <i class="fa-solid fa-plus"></i> Thêm loại phòng
        </a>
    </div>

    <c:if test="${not empty thongBao}">
        <div class="alert alert-success alert-dismissible fade show">
            <i class="fa-solid fa-check-circle"></i> ${thongBao}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    </c:if>
    <c:if test="${not empty loi}">
        <div class="alert alert-danger alert-dismissible fade show">
            <i class="fa-solid fa-circle-exclamation"></i> ${loi}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    </c:if>

    <!-- TÌM KIẾM -->
    <form class="card shadow-sm mb-4" method="get" action="${pageContext.request.contextPath}/loai-phong">
        <div class="card-body row g-3 align-items-end loai-phong-filter">
            <div class="col-lg-4 col-md-6">
                <label class="form-label fw-bold">Tìm kiếm loại phòng</label>
                <input type="text" class="form-control" name="tuKhoa" value="<c:out value='${tuKhoa}'/>" placeholder="Nhập tên loại phòng hoặc hạng phòng...">
            </div>
            <div class="col-lg-3 col-md-6">
                <label class="form-label fw-bold">Hạng phòng</label>
                <select class="form-select" name="idHangPhong">
                    <option value="">Tất cả hạng phòng</option>
                    <c:forEach var="hp" items="${dsHangPhong}">
                        <option value="${hp.id}" ${idHangPhongLoc == hp.id ? 'selected' : ''}><c:out value="${hp.moTa}"/></option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-lg-3 col-md-6">
                <label class="form-label fw-bold">Loại giường</label>
                <select class="form-select" name="idLoaiGiuong">
                    <option value="">Tất cả loại giường</option>
                    <c:forEach var="lg" items="${dsLoaiGiuong}">
                        <option value="${lg.id}" ${idLoaiGiuongLoc == lg.id ? 'selected' : ''}><c:out value="${lg.ten}"/></option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-lg-2 col-md-6">
                <div class="filter-actions">
                <button type="submit" class="btn btn-primary"><i class="fa-solid fa-search"></i> Tìm kiếm</button>
                <a href="${pageContext.request.contextPath}/loai-phong" class="btn btn-secondary">Xóa lọc</a>
                </div>
            </div>
        </div>
    </form>

    <!-- BẢNG DANH SÁCH -->
    <div class="card shadow-sm">
        <div class="card-header bg-secondary text-white">
            <h5 class="mb-0">
                <i class="fa-solid fa-table-list"></i> Danh sách loại phòng
                <span class="badge bg-light text-dark ms-2">${dsLoaiPhong.size()} loại</span>
            </h5>
        </div>
        <div class="card-body">
            <div class="table-responsive">
                <table class="table table-bordered table-striped table-hover align-middle text-center">
                    <thead class="table-dark">
                    <tr>
                        <th>ID</th>
                        <th>Tên loại phòng</th>
                        <th>Hạng phòng</th>
                        <th>Loại giường</th>
                        <th>Sức chứa</th>
                        <th>Giá/đêm</th>
                        <th>Mô tả</th>
                        <th>Thao tác</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="lp" items="${dsLoaiPhong}">
                        <tr>
                            <td>${lp.id}</td>
                            <td class="fw-bold text-start ps-3">${lp.ten}</td>
                            <td><span class="badge bg-info text-white">${lp.hangPhong.maHangPhong}</span></td>
                            <td>${lp.loaiGiuong.ten}</td>
                            <td>${lp.loaiGiuong.sucChua}</td>
                            <td class="text-danger fw-bold"><fmt:formatNumber value="${lp.giaMoiDem}" type="number"/> đ</td>
                            <td class="text-start">${lp.moTa}</td>
                            <td>
                                <a href="${pageContext.request.contextPath}/loai-phong?action=form&id=${lp.id}" class="btn btn-warning btn-sm" title="Sửa">
                                    <i class="fa-solid fa-pen"></i>
                                </a>
                                <form action="${pageContext.request.contextPath}/loai-phong" method="POST" class="d-inline"
                                      onsubmit="return confirm('Xóa loại phòng này? Hành động không thể hoàn tác!');">
                                    <input type="hidden" name="action" value="xoa">
                                    <input type="hidden" name="id" value="${lp.id}">
                                    <button type="submit" class="btn btn-danger btn-sm" title="Xóa">
                                        <i class="fa-solid fa-trash"></i>
                                    </button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty dsLoaiPhong}">
                        <tr><td colspan="8" class="text-muted">Chưa có loại phòng nào.</td></tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>
<style>
    .loai-phong-filter .form-control,.loai-phong-filter .form-select { min-height:48px; }
    .filter-actions { display:flex; min-height:48px; align-items:stretch; gap:8px; }
    .filter-actions .btn { flex:1 1 auto; white-space:nowrap; }
    @media(max-width:767px) { .filter-actions { justify-content:flex-start; } .filter-actions .btn { flex:0 1 auto; } }
</style>
<%@ include file="/layout/footer.jspf" %>
