<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="tieuDe" value="Quản lý loại phòng"/>
<c:set var="menu" value="loai-phong"/>
<c:set var="useBootstrap" value="true"/>
<%@ include file="/layout/header.jspf" %>
<div class="container-fluid legacy-page py-3">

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
        <div class="card-body row g-2 align-items-end">
            <div class="col-md-8">
                <label class="form-label fw-bold">Tìm kiếm loại phòng</label>
                <input type="text" class="form-control" name="tuKhoa" value="<c:out value='${tuKhoa}'/>" placeholder="Nhập tên loại phòng hoặc hạng phòng...">
            </div>
            <div class="col-md-4 text-end">
                <button type="submit" class="btn btn-primary"><i class="fa-solid fa-search"></i> Tìm kiếm</button>
                <a href="${pageContext.request.contextPath}/loai-phong" class="btn btn-secondary">Xóa lọc</a>
            </div>
        </div>
    </form>

    <!-- FORM THÊM MỚI -->
    <div class="card shadow-sm mb-4">
        <div class="card-header bg-primary text-white">
            <h5 class="mb-0"><i class="fa-solid fa-plus-circle"></i> Thêm loại phòng mới</h5>
        </div>
        <div class="card-body">
            <form action="${pageContext.request.contextPath}/loai-phong" method="POST">
                <input type="hidden" name="action" value="luu">
                <div class="row">
                    <div class="col-md-4 mb-3">
                        <label class="form-label fw-bold">Tên loại phòng <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" name="ten" placeholder="VD: Phòng Deluxe - Giường Đôi" required>
                    </div>
                    <div class="col-md-4 mb-3">
                        <label class="form-label fw-bold">Hạng phòng <span class="text-danger">*</span></label>
                        <select class="form-select" name="idHangPhong" required>
                            <option value="">-- Chọn hạng --</option>
                            <c:forEach var="hp" items="${dsHangPhong}">
                                <option value="${hp.id}">${hp.moTa} (${hp.maHangPhong})</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="col-md-4 mb-3">
                        <label class="form-label fw-bold">Loại giường <span class="text-danger">*</span></label>
                        <select class="form-select" name="idLoaiGiuong" required>
                            <option value="">-- Chọn loại giường --</option>
                            <c:forEach var="lg" items="${dsLoaiGiuong}">
                                <option value="${lg.id}">${lg.ten} (sức chứa: ${lg.sucChua})</option>
                            </c:forEach>
                        </select>
                    </div>
                </div>
                <div class="row">
                    <div class="col-md-4 mb-3">
                        <label class="form-label fw-bold">Giá mỗi đêm (VNĐ) <span class="text-danger">*</span></label>
                        <select class="form-select" name="giaMoiDem" required>
                            <option value="" selected disabled>-- Chọn giá (mỗi bước 500.000 đ) --</option>
                            <c:forEach var="gia" begin="500000" end="20000000" step="500000">
                                <option value="${gia}"><fmt:formatNumber value="${gia}" groupingUsed="true"/> đ</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="col-md-8 mb-3">
                        <label class="form-label fw-bold">Mô tả</label>
                        <input type="text" class="form-control" name="moTa" placeholder="Mô tả ngắn (không bắt buộc)">
                    </div>
                </div>
                <div class="text-end">
                    <button type="submit" class="btn btn-success"><i class="fa-solid fa-floppy-disk"></i> Thêm mới</button>
                </div>
            </form>
        </div>
    </div>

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
<%@ include file="/layout/footer.jspf" %>
