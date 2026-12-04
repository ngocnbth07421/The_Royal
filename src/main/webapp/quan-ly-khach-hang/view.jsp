
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tieuDe" value="Quản lý khách hàng"/>
<c:set var="menu" value="khach-hang"/>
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
    <form class="card shadow-sm mb-4" method="get" action="${pageContext.request.contextPath}/quan-ly-khach-hang/view">
        <div class="card-body row g-2 align-items-end">
            <div class="col-md-5">
                <label class="form-label fw-bold">Tìm kiếm (Tên / SĐT / Email)</label>
                <input type="text" class="form-control" name="tuKhoa" value="<c:out value='${tuKhoa}'/>" placeholder="Nhập từ khóa...">
            </div>
            <div class="col-md-4">
                <label class="form-label fw-bold">Trạng thái</label>
                <select class="form-select" name="trangThai">
                    <option value="">Tất cả</option>
                    <option value="HOAT_DONG" ${trangThai == 'HOAT_DONG' ? 'selected' : ''}>Đang hoạt động</option>
                    <option value="BI_KHOA" ${trangThai == 'BI_KHOA' ? 'selected' : ''}>Khóa</option>
                </select>
            </div>
            <div class="col-md-3 text-end">
                <button type="submit" class="btn btn-primary"><i class="fa-solid fa-search"></i> Tìm</button>
                <a href="${pageContext.request.contextPath}/quan-ly-khach-hang/view" class="btn btn-secondary">Xóa lọc</a>
            </div>
        </div>
    </form>

    <!-- FORM THÊM / SỬA KHÁCH HÀNG -->
    <div class="card shadow-sm mb-4">
        <div class="card-header bg-primary text-white">
            <h5 class="mb-0">
                <i class="fa-solid fa-user-pen"></i>
                ${kh != null ? "Cập nhật thông tin khách hàng" : "Thêm khách hàng mới"}
            </h5>
        </div>

        <div class="card-body">

            <c:choose>
            <c:when test="${kh != null}">
            <form action="${pageContext.request.contextPath}/quan-ly-khach-hang/update?id=${kh.id_khach_hang}" method="POST">
                </c:when>
                <c:otherwise>
                <form action="${pageContext.request.contextPath}/quan-ly-khach-hang/add" method="POST">
                    </c:otherwise>
                    </c:choose>

                    <div class="row">
                        <div class="col-md-6 mb-3">
                            <label class="form-label fw-bold">Họ Tên:</label>
                            <input type="text" class="form-control"
                                   name="ho_ten"
                                   value="${kh.ho_ten}"
                                   required
                                   placeholder="Nhập họ tên khách hàng...">
                        </div>

                        <div class="col-md-6 mb-3">
                            <label class="form-label fw-bold">Số Điện thoại:</label>
                            <input type="text" class="form-control"
                                   name="so_dien_thoai"
                                   value="${kh.so_dien_thoai}"
                                   required
                                   placeholder="Nhập số điện thoại...">
                        </div>
                    </div>

                    <div class="row">
                        <div class="col-md-6 mb-3">
                            <label class="form-label fw-bold">Email:</label>
                            <input type="email" class="form-control"
                                   name="email"
                                   value="${kh.email}"
                                   required
                                   placeholder="Nhập địa chỉ email...">
                        </div>

                        <div class="col-md-6 mb-3">
                            <label class="form-label fw-bold">Trạng Thái:</label>
                            <select class="form-select" name="trang_thai">
                                <option value="HOAT_DONG"
                                ${kh.trang_thai == 'HOAT_DONG' ? 'selected' : ''}>
                                    Đang hoạt động
                                </option>

                                <option value="BI_KHOA"
                                ${kh.trang_thai == 'BI_KHOA' ? 'selected' : ''}>
                                    Khóa
                                </option>
                            </select>

                        </div>
                    </div>

                    <div class="text-end">
                        <c:if test="${kh != null}">
                            <a href="${pageContext.request.contextPath}/quan-ly-khach-hang/view"
                               class="btn btn-secondary me-2">
                                Hủy
                            </a>
                        </c:if>

                        <button type="submit" class="btn btn-success">
                            <i class="fa-solid fa-floppy-disk"></i>
                            ${kh != null ? "Cập Nhật" : "Thêm Mới"}
                        </button>
                    </div>

                </form>

        </div>
    </div>

    <!-- BẢNG DANH SÁCH KHÁCH HÀNG -->
    <div class="card shadow-sm">
        <div class="card-header bg-secondary text-white">
            <h5 class="mb-0">
                <i class="fa-solid fa-table-list"></i> Danh Sách Khách Hàng
            </h5>
        </div>

        <div class="card-body">
            <div class="table-responsive">

                <table class="table table-bordered table-striped table-hover align-middle text-center">

                    <thead class="table-dark">
                    <tr>
                        <th>ID</th>
                        <th>Họ Tên</th>
                        <th>Số Điện Thoại</th>
                        <th>Email</th>
                        <th>Trạng Thái</th>
                        <th>Thao Tác</th>
                    </tr>
                    </thead>

                    <tbody>

                    <c:forEach var="item" items="${listKhachHang}">
                        <tr>
                            <td>${item.id_khach_hang}</td>

                            <td class="fw-bold text-start ps-3">
                                    ${item.ho_ten}
                            </td>

                            <td>${item.so_dien_thoai}</td>

                            <td>${item.email}</td>

                            <td>
                                <span class="badge ${item.trang_thai == 'HOAT_DONG' ? 'bg-success' : 'bg-danger'}">
                                        ${item.trang_thai == 'HOAT_DONG' ? 'Đang hoạt động' : 'Khóa'}
                                </span>
                            </td>

                            <td>
                                <a href="${pageContext.request.contextPath}/quan-ly-khach-hang/view-update?id=${item.id_khach_hang}"
                                   class="btn btn-warning btn-sm"
                                   title="Sửa">
                                    <i class="fa-solid fa-pen"></i>
                                </a>

                                <a href="${pageContext.request.contextPath}/quan-ly-khach-hang/detail?id=${item.id_khach_hang}"
                                   class="btn btn-info btn-sm text-white"
                                   title="Chi tiết">
                                    <i class="fa-solid fa-eye"></i>
                                </a>

                                <form action="${pageContext.request.contextPath}/quan-ly-khach-hang/lock" method="post" class="d-inline"
                                      onsubmit="return confirm('${item.trang_thai == 'HOAT_DONG' ? 'Khóa' : 'Mở khóa'} khách hàng này?');">
                                    <input type="hidden" name="id" value="${item.id_khach_hang}">
                                    <input type="hidden" name="trangThai" value="${item.trang_thai == 'HOAT_DONG' ? 'BI_KHOA' : 'HOAT_DONG'}">
                                    <button type="submit" class="btn btn-sm ${item.trang_thai == 'HOAT_DONG' ? 'btn-outline-danger' : 'btn-outline-success'}"
                                            title="${item.trang_thai == 'HOAT_DONG' ? 'Khóa khách hàng' : 'Mở khóa khách hàng'}">
                                        <i class="fa-solid ${item.trang_thai == 'HOAT_DONG' ? 'fa-lock' : 'fa-unlock'}"></i>
                                        ${item.trang_thai == 'HOAT_DONG' ? 'Khóa' : 'Mở khóa'}
                                    </button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>

                    <c:if test="${empty listKhachHang}">
                        <tr>
                            <td colspan="6" class="text-muted">
                                Không có dữ liệu khách hàng nào.
                            </td>
                        </tr>
                    </c:if>

                    </tbody>
                </table>

            </div>
        </div>
    </div>

</div>

<%@ include file="/layout/footer.jspf" %>
