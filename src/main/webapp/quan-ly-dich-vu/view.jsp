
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


    <div class="d-flex justify-content-end gap-2 mb-3">
        <c:choose>
            <c:when test="${serviceTab eq 'usage'}">
                <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/quan-ly-dich-vu/view?tab=catalog">
                    <i class="fa-solid fa-arrow-left"></i> Quay lại danh mục dịch vụ
                </a>
            </c:when>
            <c:otherwise>
                <a class="btn btn-outline-success" href="${pageContext.request.contextPath}/quan-ly-dich-vu/view?tab=usage">
                    <i class="fa-solid fa-clock-rotate-left"></i> Lịch sử sử dụng
                </a>
            </c:otherwise>
        </c:choose>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/quan-ly-dich-vu/create">
            <i class="fa-solid fa-plus"></i> Tạo dịch vụ
        </a>
    </div>

    <c:if test="${serviceTab ne 'usage'}">
        <section class="card shadow-sm mb-4">
            <div class="card-header bg-light d-flex justify-content-between align-items-center flex-wrap gap-3">
                <div><h2 class="h5 mb-0">Danh mục dịch vụ</h2></div>
            </div>
            <div class="card-body">
                <form method="get" class="row g-3 align-items-end mb-4">
                    <input type="hidden" name="tab" value="catalog">
                    <div class="col-md-6"><label class="form-label">Tìm dịch vụ</label><input class="form-control" name="tuKhoa" value="${tuKhoa}" placeholder="Mã, tên hoặc danh mục"></div>
                    <div class="col-md-3"><label class="form-label">Trạng thái</label><select class="form-select" name="trangThai"><option value="">Tất cả</option><option value="Hoạt động" ${trangThai eq 'Hoạt động' or trangThai eq 'HOAT_DONG' ? 'selected' : ''}>Hoạt động</option><option value="Ngưng" ${trangThai eq 'Ngưng' or trangThai eq 'NGUNG' ? 'selected' : ''}>Ngừng cung cấp</option></select></div>
                    <div class="col-md-3 d-flex gap-2"><button class="btn btn-secondary" type="submit"><i class="fa-solid fa-magnifying-glass"></i> Tìm</button><a class="btn btn-light" href="${pageContext.request.contextPath}/quan-ly-dich-vu/view">Xóa lọc</a></div>
                </form>
                <div class="table-responsive"><table class="table table-hover align-middle">
                    <thead><tr><th>Mã dịch vụ</th><th>Tên dịch vụ</th><th>Danh mục</th><th>Đơn vị</th><th>Đơn giá</th><th>Trạng thái</th><th>Thao tác</th></tr></thead>
                    <tbody>
                    <c:forEach var="item" items="${listDichVu}">
                        <tr><td class="fw-semibold"><c:out value="${item.ma_dich_vu}"/></td><td><c:out value="${item.ten_dich_vu}"/></td><td><c:out value="${item.danh_muc}"/></td><td><c:out value="${item.don_vi_tinh}"/></td><td><fmt:formatNumber value="${item.don_gia}" groupingUsed="true"/> đ</td>
                            <td><span class="badge ${item.trang_thai eq 'HOAT_DONG' or item.trang_thai eq 'Hoạt động' ? 'bg-success' : 'bg-secondary'}">${item.trang_thai eq 'HOAT_DONG' or item.trang_thai eq 'Hoạt động' ? 'Đang cung cấp' : 'Đã ngừng'}</span></td>
                            <td class="text-nowrap"><a class="btn btn-sm btn-outline-primary" title="Xem lịch sử" href="${pageContext.request.contextPath}/quan-ly-dich-vu/service-detail?id=${item.id_dich_vu}"><i class="fa-regular fa-eye"></i> Xem</a>
                                <c:choose>
                                    <c:when test="${usageCounts[item.id_dich_vu] gt 0}"><span class="badge bg-light text-secondary border" title="Dịch vụ đã có lịch sử sử dụng, hãy tạo dịch vụ mới để thay đổi thông tin."><i class="fa-solid fa-lock"></i> Đã khóa sửa</span></c:when>
                                    <c:otherwise><a class="btn btn-sm btn-outline-secondary" title="Sửa dịch vụ" href="${pageContext.request.contextPath}/quan-ly-dich-vu/view-update?id=${item.id_dich_vu}"><i class="fa-solid fa-pen"></i> Sửa</a></c:otherwise>
                                </c:choose>
                                <form class="d-inline" method="post" action="${pageContext.request.contextPath}/quan-ly-dich-vu/status"><input type="hidden" name="id" value="${item.id_dich_vu}"><button class="btn btn-sm ${item.trang_thai eq 'HOAT_DONG' or item.trang_thai eq 'Hoạt động' ? 'btn-outline-danger' : 'btn-outline-success'}" type="submit"><i class="fa-solid ${item.trang_thai eq 'HOAT_DONG' or item.trang_thai eq 'Hoạt động' ? 'fa-pause' : 'fa-play'}"></i> ${item.trang_thai eq 'HOAT_DONG' or item.trang_thai eq 'Hoạt động' ? 'Ngừng cung cấp' : 'Kích hoạt'}</button></form>
                            </td></tr>
                    </c:forEach>
                    <c:if test="${empty listDichVu}"><tr><td colspan="7" class="text-center text-muted py-4">Chưa có dịch vụ phù hợp.</td></tr></c:if>
                    </tbody></table></div>
            </div>
        </section>
    </c:if>
    <c:if test="${serviceTab eq 'usage'}">
        <section class="card shadow-sm mb-4">
            <div class="card-header bg-light d-flex justify-content-between align-items-center flex-wrap gap-2">
                <h2 class="h5 mb-0">Danh sách sử dụng dịch vụ</h2>
                <span class="badge bg-success">${usageTotal} lượt</span>
            </div>
            <div class="card-body">
                <form method="get" action="${pageContext.request.contextPath}/quan-ly-dich-vu/view" class="row g-3 align-items-end mb-4">
                    <input type="hidden" name="tab" value="usage">
                    <div class="col-lg-4 col-md-6"><label class="form-label">Tìm kiếm</label><input class="form-control" name="usageKeyword" value="${usageKeyword}" placeholder="Khách hàng, số điện thoại, email, đơn phòng, dịch vụ"></div>
                    <div class="col-lg-2 col-md-6"><label class="form-label">Dịch vụ</label><select class="form-select" name="usageServiceId"><option value="">Tất cả dịch vụ</option><c:forEach var="serviceOption" items="${usageServiceOptions}"><option value="${serviceOption.id_dich_vu}" ${usageServiceId eq serviceOption.id_dich_vu ? 'selected' : ''}><c:out value="${serviceOption.ma_dich_vu}"/> · <c:out value="${serviceOption.ten_dich_vu}"/></option></c:forEach></select></div>
                    <div class="col-lg-2 col-md-6"><label class="form-label">Trạng thái</label><select class="form-select" name="usageStatus"><option value="">Tất cả trạng thái</option><option value="DA_HOAN_THANH" ${usageStatus eq 'DA_HOAN_THANH' ? 'selected' : ''}>Đã hoàn thành</option><option value="CHO_XU_LY" ${usageStatus eq 'CHO_XU_LY' ? 'selected' : ''}>Chờ xử lý</option></select></div>
                    <div class="col-lg-2 col-md-6"><label class="form-label">Từ ngày</label><input type="date" class="form-control" name="usageFrom" value="${usageFrom}"></div>
                    <div class="col-lg-2 col-md-6"><label class="form-label">Đến ngày</label><input type="date" class="form-control" name="usageTo" value="${usageTo}"></div>
                    <div class="col-12 d-flex justify-content-end gap-2"><button class="btn btn-primary" type="submit"><i class="fa-solid fa-magnifying-glass"></i> Tìm kiếm</button><a class="btn btn-light" href="${pageContext.request.contextPath}/quan-ly-dich-vu/view?tab=usage">Xóa lọc</a></div>
                </form>
                <div class="table-responsive"><table class="table table-hover align-middle">
                    <thead><tr><th>Mã đặt phòng</th><th>Khách hàng</th><th>Điện thoại</th><th>Dịch vụ</th><th>Số lượng</th><th>Giá gốc</th><th>Giảm giá</th><th>Thành tiền</th><th>Thời gian sử dụng</th><th>Trạng thái</th></tr></thead>
                    <tbody>
                    <c:forEach var="item" items="${listSuDungDichVu}"><tr>
                        <td><c:out value="${item.datPhong.maDatPhong}"/></td>
                        <td><c:out value="${item.datPhong.khachHang.hoTen}"/></td>
                        <td><c:out value="${item.datPhong.khachHang.soDienThoai}"/></td>
                        <td><strong><c:out value="${item.dichVu.ma_dich_vu}"/></strong><br><span class="text-muted"><c:out value="${item.dichVu.ten_dich_vu}"/></span></td>
                        <td><c:out value="${item.so_luong}"/></td>
                        <td><fmt:formatNumber value="${item.thanh_tien}" groupingUsed="true"/> đ</td>
                        <td>− <fmt:formatNumber value="${item.tien_giam_gia}" groupingUsed="true"/> đ</td>
                        <td><fmt:formatNumber value="${item.thanh_tien - item.tien_giam_gia}" groupingUsed="true"/> đ</td>
                        <td><c:out value="${item.thoiGianHienThi}"/></td>
                        <td><span class="badge ${item.trang_thai eq 'DA_HOAN_THANH' ? 'bg-success' : 'bg-warning text-dark'}"><c:choose><c:when test="${item.trang_thai eq 'DA_HOAN_THANH'}">Đã hoàn thành</c:when><c:otherwise>Chờ xử lý</c:otherwise></c:choose></span></td>
                    </tr></c:forEach>
                    <c:if test="${empty listSuDungDichVu}"><tr><td colspan="10" class="text-center text-muted py-4">Không tìm thấy lịch sử sử dụng dịch vụ.</td></tr></c:if>
                    </tbody>
                </table></div>
                <c:if test="${usageTotalPages gt 1}">
                    <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 pt-2">
                        <span class="text-muted small">Trang ${usagePage} / ${usageTotalPages}</span>
                        <nav aria-label="Phân trang lịch sử sử dụng dịch vụ"><ul class="pagination pagination-sm mb-0">
                            <c:if test="${usagePage gt 1}"><c:url var="previousUsagePage" value="/quan-ly-dich-vu/view"><c:param name="tab" value="usage"/><c:param name="usagePage" value="${usagePage - 1}"/><c:param name="usageKeyword" value="${usageKeyword}"/><c:param name="usageServiceId" value="${usageServiceId}"/><c:param name="usageStatus" value="${usageStatus}"/><c:param name="usageFrom" value="${usageFrom}"/><c:param name="usageTo" value="${usageTo}"/></c:url><li class="page-item"><a class="page-link" href="${previousUsagePage}">Trước</a></li></c:if>
                            <c:if test="${usagePage lt usageTotalPages}"><c:url var="nextUsagePage" value="/quan-ly-dich-vu/view"><c:param name="tab" value="usage"/><c:param name="usagePage" value="${usagePage + 1}"/><c:param name="usageKeyword" value="${usageKeyword}"/><c:param name="usageServiceId" value="${usageServiceId}"/><c:param name="usageStatus" value="${usageStatus}"/><c:param name="usageFrom" value="${usageFrom}"/><c:param name="usageTo" value="${usageTo}"/></c:url><li class="page-item"><a class="page-link" href="${nextUsagePage}">Sau</a></li></c:if>
                        </ul></nav>
                    </div>
                </c:if>
            </div>
        </section>
    </c:if>

</div>

<%@ include file="/layout/footer.jspf" %>
