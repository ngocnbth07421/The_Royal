
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<c:set var="tieuDe" value="Quản lý dịch vụ"/>
<c:set var="menu" value="dich-vu"/>
<c:set var="useBootstrap" value="true"/>

<%@ include file="/layout/header.jspf" %>

<div class="container-fluid legacy-page py-3">

    <!-- THONG BAO LOI -->
    <c:if test="${not empty errorMessage}">
        <div class="alert alert-danger alert-dismissible fade show">
            <i class="fa-solid fa-circle-exclamation"></i>
                ${errorMessage}

            <button type="button"
                    class="btn-close"
                    data-bs-dismiss="alert">
            </button>
        </div>
    </c:if>

    <!-- CHUYEN TAB -->
    <div class="d-flex justify-content-end gap-2 mb-3">

        <a class="btn ${serviceTab ne 'usage' ? 'btn-primary' : 'btn-outline-primary'}"
           href="${pageContext.request.contextPath}/quan-ly-dich-vu/view?tab=catalog">
            <i class="fa-solid fa-list"></i>
            Danh mục dịch vụ
        </a>

        <a class="btn ${serviceTab eq 'usage' ? 'btn-success' : 'btn-outline-success'}"
           href="${pageContext.request.contextPath}/quan-ly-dich-vu/view?tab=usage">
            <i class="fa-solid fa-clipboard-list"></i>
            Sử dụng dịch vụ
        </a>

    </div>

    <!-- ================================================== -->
    <!-- PHAN 1: QUAN LY DICH VU -->
    <!-- ================================================== -->

    <c:if test="${serviceTab ne 'usage'}">

        <div class="card shadow-sm mb-4">

            <div class="card-header bg-primary text-white">
                <h5 class="mb-0">
                    <i class="fa-solid fa-concierge-bell"></i>
                    1. QUẢN LÝ DỊCH VỤ
                </h5>
            </div>

            <div class="card-body">

                <c:set var="serviceAction"
                       value="${pageContext.request.contextPath}/quan-ly-dich-vu/add"/>

                <c:if test="${not empty dv}">
                    <c:set var="serviceAction"
                           value="${pageContext.request.contextPath}/quan-ly-dich-vu/update"/>
                </c:if>

                <!-- FORM THEM / SUA DICH VU -->
                <form action="${serviceAction}" method="POST">

                    <c:if test="${not empty dv}">
                        <input type="hidden"
                               name="id"
                               value="${dv.id_dich_vu}">
                    </c:if>

                    <h6 class="fw-bold text-primary mb-3">
                        <i class="fa-solid fa-pen-to-square"></i>
                            ${not empty dv ? "Cập nhật dịch vụ" : "Thêm dịch vụ mới"}
                    </h6>

                    <div class="row">

                        <div class="col-md-4 mb-3">
                            <label class="form-label fw-bold">Mã dịch vụ</label>
                            <input type="text"
                                   class="form-control"
                                   name="ma_dich_vu"
                                   value="${dv.ma_dich_vu}"
                                   placeholder="VD: DV001"
                                   required>
                        </div>

                        <div class="col-md-4 mb-3">
                            <label class="form-label fw-bold">Tên dịch vụ</label>
                            <input type="text"
                                   class="form-control"
                                   name="ten_dich_vu"
                                   value="${dv.ten_dich_vu}"
                                   placeholder="VD: Giặt ủi"
                                   required>
                        </div>

                        <div class="col-md-4 mb-3">
                            <label class="form-label fw-bold">Danh mục</label>
                            <input type="text"
                                   class="form-control"
                                   name="danh_muc"
                                   value="${dv.danh_muc}"
                                   placeholder="VD: Ăn uống">
                        </div>

                    </div>

                    <div class="row">

                        <div class="col-md-4 mb-3">
                            <label class="form-label fw-bold">Đơn vị tính</label>
                            <input type="text"
                                   class="form-control"
                                   name="don_vi_tinh"
                                   value="${dv.don_vi_tinh}"
                                   placeholder="VD: Lần, kg, suất"
                                   required>
                        </div>

                        <div class="col-md-4 mb-3">
                            <label class="form-label fw-bold">Đơn giá (VNĐ)</label>
                            <input type="number"
                                   min="0"
                                   step="1"
                                   class="form-control"
                                   name="don_gia"
                                   value="${dv.don_gia}"
                                   required>
                        </div>

                        <div class="col-md-4 mb-3">
                            <label class="form-label fw-bold">Trạng thái</label>

                            <select class="form-select"
                                    name="trang_thai"
                                    required>

                                <option value="HOAT_DONG"
                                    ${dv.trang_thai == 'HOAT_DONG' ? 'selected' : ''}>
                                    Hoạt động
                                </option>

                                <option value="NGUNG"
                                    ${dv.trang_thai == 'NGUNG' ? 'selected' : ''}>
                                    Ngừng hoạt động
                                </option>

                            </select>
                        </div>

                    </div>

                    <div class="text-end">

                        <c:if test="${not empty dv}">
                            <a href="${pageContext.request.contextPath}/quan-ly-dich-vu/view"
                               class="btn btn-secondary me-2">
                                <i class="fa-solid fa-xmark"></i>
                                Hủy sửa
                            </a>
                        </c:if>

                        <button type="submit" class="btn btn-success">
                            <i class="fa-solid fa-floppy-disk"></i>
                                ${not empty dv ? "Cập nhật dịch vụ" : "Thêm dịch vụ"}
                        </button>

                    </div>

                </form>

                <hr class="my-4">

                <!-- DANH SACH DICH VU -->
                <div class="d-flex justify-content-between align-items-center mb-3">

                    <h6 class="fw-bold mb-0">
                        <i class="fa-solid fa-list text-primary"></i>
                        Danh sách dịch vụ
                    </h6>

                    <span class="badge bg-primary">
                        ${listDichVu.size()} dịch vụ
                    </span>

                </div>
                <form action="${pageContext.request.contextPath}/quan-ly-dich-vu/view"
                      method="get"
                      class="row g-2 mb-3">

                    <input type="hidden" name="tab" value="catalog">

                    <div class="col-md-5">
                        <input type="text"
                               name="tuKhoa"
                               class="form-control"
                               placeholder="Tìm mã dịch vụ, tên dịch vụ, danh mục..."
                               value="${tuKhoa}">
                    </div>

                    <div class="col-md-3">
                        <select name="trangThai" class="form-select">
                            <option value="">-- Tất cả trạng thái --</option>
                            <option value="Ngưng"
                                ${trangThai == 'Ngưng' || trangThai == 'NGUNG' ? 'selected' : ''}>
                                Ngưng
                            </option>
                            <option value="Hoạt động"
                                ${trangThai == 'Hoạt động'  || trangThai == 'HOAT_DONG' ? 'selected' : ''}>
                                Hoạt động
                            </option>
                        </select>
                    </div>

                    <div class="col-md-2">
                        <button type="submit" class="btn btn-primary w-100">
                            Tìm kiếm
                        </button>
                    </div>

                    <div class="col-md-2">
                        <a href="${pageContext.request.contextPath}/quan-ly-dich-vu/view?tab=catalog"
                           class="btn btn-secondary w-100">
                            Làm mới
                        </a>
                    </div>
                </form>
                <div class="table-responsive">

                    <table class="table table-bordered table-striped table-hover align-middle text-center">

                        <thead class="table-dark">
                        <tr>
                            <th>ID</th>
                            <th>Mã DV</th>
                            <th>Tên dịch vụ</th>
                            <th>Danh mục</th>
                            <th>Đơn vị</th>
                            <th>Đơn giá</th>
                            <th>Trạng thái</th>
                            <th>Thao tác</th>
                        </tr>
                        </thead>

                        <tbody>

                        <c:forEach var="item" items="${listDichVu}">

                            <tr>

                                <td>${item.id_dich_vu}</td>

                                <td class="fw-bold">
                                        ${item.ma_dich_vu}
                                </td>

                                <td>${item.ten_dich_vu}</td>

                                <td>${item.danh_muc}</td>

                                <td>${item.don_vi_tinh}</td>

                                <td class="text-danger fw-bold">
                                    <fmt:formatNumber
                                            value="${item.don_gia}"
                                            type="number"/> đ
                                </td>

                                <td>
                                    <c:choose>
                                        <c:when test="${item.trang_thai == 'HOAT_DONG'}">
                                            <span class="badge bg-success">
                                                Hoạt động
                                            </span>
                                        </c:when>

                                        <c:otherwise>
                                            <span class="badge bg-danger">
                                                Ngừng hoạt động
                                            </span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>

                                <td>

                                    <a href="${pageContext.request.contextPath}/quan-ly-dich-vu/view-update?id=${item.id_dich_vu}"
                                       class="btn btn-warning btn-sm"
                                       title="Sửa">
                                        <i class="fa-solid fa-pen"></i>
                                    </a>

                                    <a href="${pageContext.request.contextPath}/quan-ly-dich-vu/detail?id=${item.id_dich_vu}"
                                       class="btn btn-info btn-sm text-white"
                                       title="Chi tiết">
                                        <i class="fa-solid fa-eye"></i>
                                    </a>

                                    <a href="${pageContext.request.contextPath}/quan-ly-dich-vu/delete?id=${item.id_dich_vu}"
                                       class="btn btn-danger btn-sm"
                                       onclick="return confirm('Bạn có chắc muốn xóa dịch vụ này?')"
                                       title="Xóa">
                                        <i class="fa-solid fa-trash"></i>
                                    </a>

                                </td>

                            </tr>

                        </c:forEach>

                        <c:if test="${empty listDichVu}">
                            <tr>
                                <td colspan="8" class="text-muted">
                                    Chưa có dữ liệu dịch vụ.
                                </td>
                            </tr>
                        </c:if>

                        </tbody>

                    </table>

                </div>

            </div>
        </div>

    </c:if>

    <!-- ================================================== -->
    <!-- PHAN 2: SU DUNG DICH VU -->
    <!-- ================================================== -->

    <c:if test="${serviceTab eq 'usage'}">

        <div class="card shadow-sm mb-4">

            <div class="card-header bg-success text-white">
                <h5 class="mb-0">
                    <i class="fa-solid fa-clipboard-list"></i>
                    2. QUẢN LÝ SỬ DỤNG DỊCH VỤ
                </h5>
            </div>

            <div class="card-body">

                <c:set var="usageAction"
                       value="${pageContext.request.contextPath}/quan-ly-dich-vu/sddv-add"/>

                <c:if test="${not empty sddv}">
                    <c:set var="usageAction"
                           value="${pageContext.request.contextPath}/quan-ly-dich-vu/sddv-update"/>
                </c:if>

                <!-- FORM THEM / SUA SU DUNG DICH VU -->
                <form action="${usageAction}" method="POST">

                    <c:if test="${not empty sddv}">
                        <input type="hidden"
                               name="id"
                               value="${sddv.id_su_dung_dich_vu}">
                    </c:if>

                    <h6 class="fw-bold text-success mb-3">
                        <i class="fa-solid fa-pen-to-square"></i>
                            ${not empty sddv ? "Cập nhật sử dụng dịch vụ" : "Thêm lượt sử dụng dịch vụ"}
                    </h6>

                    <div class="row">

                        <div class="col-md-4 mb-3">

                            <label class="form-label fw-bold">
                                ID đặt phòng
                            </label>

                            <select class="form-select"
                                    name="id_dat_phong"
                                    required>

                                <option value="">-- Chọn phòng --</option>

                                <c:forEach var="item" items="${listBookingRoomOptions}">
                                    <option value="${item[0]}"
                                        ${not empty sddv and sddv.id_dat_phong == item[0] ? 'selected' : ''}>
                                            ${item[1]} · ${item[2]} · ${item[3]}
                                    </option>
                                </c:forEach>

                            </select>

                        </div>

                        <div class="col-md-4 mb-3">

                            <label class="form-label fw-bold">
                                Chọn dịch vụ
                            </label>

                            <select class="form-select"
                                    name="id_dich_vu"
                                    required>

                                <option value="">-- Chọn dịch vụ --</option>

                                <c:forEach var="dvItem" items="${listDichVu}">
                                    <option value="${dvItem.id_dich_vu}"
                                        ${sddv.id_dich_vu == dvItem.id_dich_vu ? 'selected' : ''}>
                                            ${dvItem.ma_dich_vu} - ${dvItem.ten_dich_vu}
                                    </option>
                                </c:forEach>

                            </select>

                        </div>

                        <div class="col-md-4 mb-3">
                            <label class="form-label fw-bold">Số lượng</label>

                            <input type="number"
                                   min="0.01"
                                   step="0.01"
                                   class="form-control"
                                   name="so_luong"
                                   value="${sddv.so_luong}"
                                   required>
                        </div>

                    </div>

                    <div class="row">

                        <div class="col-md-4 mb-3">
                            <label class="form-label fw-bold">Thành tiền (VNĐ)</label>

                            <input type="number"
                                   min="0"
                                   step="1"
                                   class="form-control"
                                   name="thanh_tien"
                                   value="${sddv.thanh_tien}"
                                   required>
                        </div>

                        <div class="col-md-4 mb-3">
                            <label class="form-label fw-bold">Tiền giảm giá (VNĐ)</label>

                            <input type="number"
                                   min="0"
                                   step="1"
                                   class="form-control"
                                   name="tien_giam_gia"
                                   value="${not empty sddv ? sddv.tien_giam_gia : 0}"
                                   required>
                        </div>

                        <div class="col-md-4 mb-3">
                            <label class="form-label fw-bold">Thời gian sử dụng</label>

                            <input type="datetime-local"
                                   class="form-control"
                                   name="thoi_gian_su_dung"
                                   value="${not empty sddv ? sddv.thoi_gian_su_dung : ''}">
                        </div>

                    </div>

                    <div class="text-end">

                        <c:if test="${not empty sddv}">
                            <a href="${pageContext.request.contextPath}/quan-ly-dich-vu/view?tab=usage"
                               class="btn btn-secondary me-2">
                                <i class="fa-solid fa-xmark"></i>
                                Hủy sửa
                            </a>
                        </c:if>

                        <button type="submit" class="btn btn-success">
                            <i class="fa-solid fa-floppy-disk"></i>
                                ${not empty sddv ? "Cập nhật sử dụng dịch vụ" : "Thêm sử dụng dịch vụ"}
                        </button>

                    </div>

                </form>

                <hr class="my-4">

                <!-- DANH SACH SU DUNG DICH VU -->
                <div class="d-flex justify-content-between align-items-center mb-3">

                    <h6 class="fw-bold mb-0">
                        <i class="fa-solid fa-table-list text-success"></i>
                        Danh sách sử dụng dịch vụ
                    </h6>

                    <span class="badge bg-success">
                        ${totalUsageRecords} lượt sử dụng
                    </span>

                </div>

                <!-- TIM KIEM VA CHON SO DONG -->
                <form action="${pageContext.request.contextPath}/quan-ly-dich-vu/view"
                      method="GET"
                      class="row g-2 mb-3">

                    <input type="hidden" name="tab" value="usage">

                    <div class="col-md-6">
                        <input type="text"
                               name="tuKhoaSDDV"
                               class="form-control"
                               value="${tuKhoaSDDV}"
                               placeholder="Tìm mã đặt phòng, mã phòng, tên khách hàng, tên dịch vụ...">
                    </div>

                    <div class="col-md-4">

                        <button type="submit" class="btn btn-success">
                            <i class="fa-solid fa-magnifying-glass"></i>
                            Tìm kiếm
                        </button>

                        <a href="${pageContext.request.contextPath}/quan-ly-dich-vu/view?tab=usage"
                           class="btn btn-secondary">
                            <i class="fa-solid fa-rotate-left"></i>
                            Làm mới
                        </a>

                    </div>

                </form>

                <!-- BANG DU LIEU -->
                <div class="table-responsive">

                    <table class="table table-bordered table-striped table-hover align-middle text-center">

                        <thead class="table-dark">
                        <tr>
                            <th>ID</th>
                            <th>Mã đặt phòng / Phòng</th>
                            <th>Khách hàng</th>
                            <th>Mã dịch vụ</th>
                            <th>Tên dịch vụ</th>
                            <th>Số lượng</th>
                            <th>Thành tiền</th>
                            <th>Giảm giá</th>
                            <th>Thời gian sử dụng</th>
                            <th>Thao tác</th>
                        </tr>
                        </thead>

                        <tbody>

                        <c:forEach var="item" items="${listSuDungDichVu}">

                            <tr>

                                <td>${item.id_su_dung_dich_vu}</td>

                                <td>
                                    <div class="fw-bold">
                                            ${item.datPhongChiTiet.datPhong.maDatPhong}
                                    </div>

                                    <small class="text-muted">
                                        Phòng: ${item.datPhongChiTiet.phong.maPhong}
                                    </small>
                                </td>

                                <td>
                                        ${item.datPhongChiTiet.datPhong.khachHang.hoTen}
                                </td>

                                <td>
                                        ${item.dichVu.ma_dich_vu}
                                </td>

                                <td class="fw-bold">
                                        ${item.dichVu.ten_dich_vu}
                                </td>

                                <td>${item.so_luong}</td>

                                <td class="text-danger fw-bold">
                                    <fmt:formatNumber
                                            value="${item.thanh_tien}"
                                            type="number"/> đ
                                </td>

                                <td>
                                    <fmt:formatNumber
                                            value="${item.tien_giam_gia}"
                                            type="number"/> đ
                                </td>

                                <td>${item.thoi_gian_su_dung}</td>

                                <td>

                                    <a href="${pageContext.request.contextPath}/quan-ly-dich-vu/sddv-view-update?id=${item.id_su_dung_dich_vu}"
                                       class="btn btn-warning btn-sm"
                                       title="Sửa">
                                        <i class="fa-solid fa-pen"></i>
                                    </a>

                                    <a href="${pageContext.request.contextPath}/quan-ly-dich-vu/sddv-detail?id=${item.id_su_dung_dich_vu}"
                                       class="btn btn-info btn-sm text-white"
                                       title="Chi tiết">
                                        <i class="fa-solid fa-eye"></i>
                                    </a>

                                    <a href="${pageContext.request.contextPath}/quan-ly-dich-vu/sddv-delete?id=${item.id_su_dung_dich_vu}"
                                       class="btn btn-danger btn-sm"
                                       onclick="return confirm('Bạn có chắc muốn xóa lượt sử dụng này?')"
                                       title="Xóa">
                                        <i class="fa-solid fa-trash"></i>
                                    </a>

                                </td>

                            </tr>

                        </c:forEach>

                        <c:if test="${empty listSuDungDichVu}">
                            <tr>
                                <td colspan="10" class="text-muted">
                                    Không tìm thấy dữ liệu sử dụng dịch vụ.
                                </td>
                            </tr>
                        </c:if>

                        </tbody>

                    </table>

                </div>

                <!-- PHAN TRANG -->
                <c:if test="${totalUsageRecords > 0}">

                    <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mt-3">

                        <div class="text-muted">
                            Trang ${currentUsagePage} / ${totalUsagePages}
                            - Tổng ${totalUsageRecords} lượt sử dụng
                        </div>

                        <nav>
                            <ul class="pagination mb-0">

                                <!-- TRANG TRUOC -->
                                <c:if test="${currentUsagePage > 1}">

                                    <li class="page-item">

                                        <c:url var="previousPageUrl"
                                               value="/quan-ly-dich-vu/view">

                                            <c:param name="tab" value="usage"/>
                                            <c:param name="tuKhoaSDDV" value="${tuKhoaSDDV}"/>
                                            <c:param name="pageSize" value="${usagePageSize}"/>
                                            <c:param name="page" value="${currentUsagePage - 1}"/>

                                        </c:url>

                                        <a class="page-link"
                                           href="${pageContext.request.contextPath}${previousPageUrl}">
                                            Trước
                                        </a>

                                    </li>

                                </c:if>

                                <!-- CAC SO TRANG -->
                                <c:forEach begin="1"
                                           end="${totalUsagePages}"
                                           var="pageNum">

                                    <li class="page-item ${pageNum == currentUsagePage ? 'active' : ''}">

                                        <c:url var="numberPageUrl"
                                               value="/quan-ly-dich-vu/view">

                                            <c:param name="tab" value="usage"/>
                                            <c:param name="tuKhoaSDDV" value="${tuKhoaSDDV}"/>
                                            <c:param name="pageSize" value="${usagePageSize}"/>
                                            <c:param name="page" value="${pageNum}"/>

                                        </c:url>

                                        <a class="page-link"
                                           href="${pageContext.request.contextPath}${numberPageUrl}">
                                                ${pageNum}
                                        </a>

                                    </li>

                                </c:forEach>

                                <!-- TRANG SAU -->
                                <c:if test="${currentUsagePage < totalUsagePages}">

                                    <li class="page-item">

                                        <c:url var="nextPageUrl"
                                               value="/quan-ly-dich-vu/view">

                                            <c:param name="tab" value="usage"/>
                                            <c:param name="tuKhoaSDDV" value="${tuKhoaSDDV}"/>
                                            <c:param name="pageSize" value="${usagePageSize}"/>
                                            <c:param name="page" value="${currentUsagePage + 1}"/>

                                        </c:url>

                                        <a class="page-link"
                                           href="${pageContext.request.contextPath}${nextPageUrl}">
                                            Sau
                                        </a>

                                    </li>

                                </c:if>

                            </ul>
                        </nav>

                    </div>

                </c:if>

            </div>
        </div>

    </c:if>

</div>

<%@ include file="/layout/footer.jspf" %>
