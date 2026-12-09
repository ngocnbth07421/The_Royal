<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="tieuDe" value="Quản lý mã giảm giá"/>
<c:set var="menu" value="ma-giam-gia"/>
<c:set var="useBootstrap" value="true"/>
<%@ include file="/layout/header.jspf" %>
<div class="container-fluid legacy-page coupon-page py-3">

    <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-3">
        <div>
            <h2 class="mb-1">Quản lý mã giảm giá</h2>
            <p class="text-muted mb-0">Tìm kiếm, theo dõi và quản lý các mã giảm giá.</p>
        </div>
        <div class="d-flex flex-wrap gap-2">
            <a class="btn btn-primary" href="${pageContext.request.contextPath}/ma-giam-gia?action=form">
                <i class="fa-solid fa-plus"></i> Tạo mã giảm giá
            </a>
            <a class="btn btn-success" href="${pageContext.request.contextPath}/ma-giam-gia?action=capQuyenForm">
                <i class="fa-solid fa-ticket"></i> Cấp mã giảm giá
            </a>
            <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/ma-giam-gia?action=lichSuCapQuyen">
                <i class="fa-solid fa-clock-rotate-left"></i> Lịch sử cấp mã
            </a>
        </div>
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
    <form class="card shadow-sm mb-4" method="get" action="${pageContext.request.contextPath}/ma-giam-gia">
        <div class="card-body row g-3 align-items-end">
            <div class="col-md-4">
                <label class="form-label fw-bold">Mã giảm giá</label>
                <input type="text" class="form-control" name="tuKhoa" value="<c:out value='${tuKhoa}'/>" placeholder="Nhập mã code...">
            </div>
            <div class="col-md-2">
                <label class="form-label fw-bold">Trạng thái</label>
                <select class="form-select" name="trangThai">
                    <option value="">Tất cả</option>
                    <option value="Hoạt động" ${trangThai == 'Hoạt động' ? 'selected' : ''}>Hoạt động</option>
                    <option value="Ngưng" ${trangThai == 'Ngưng' ? 'selected' : ''}>Ngưng</option>
                </select>
            </div>
            <div class="col-md-2">
                <label class="form-label fw-bold">Hạng áp dụng</label>
                <select class="form-select" name="idHangThanhVien">
                    <option value="">Tất cả hạng</option>
                    <option value="NULL" ${idHangThanhVienLoc == 'NULL' ? 'selected' : ''}>Chưa có hạng (NULL)</option>
                    <c:forEach var="hang" items="${dsHangThanhVien}">
                        <option value="${hang.idHangThanhVien}" ${idHangThanhVienLoc == hang.idHangThanhVien.toString() ? 'selected' : ''}><c:out value="${hang.tenHangThanhVien}"/></option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-2">
                <label class="form-label fw-bold">Hiệu lực từ</label>
                <input type="date" class="form-control" name="tuNgay" value="<c:out value='${tuNgay}'/>">
            </div>
            <div class="col-md-2">
                <label class="form-label fw-bold">Đến ngày</label>
                <input type="date" class="form-control" name="denNgay" value="<c:out value='${denNgay}'/>">
            </div>
            <div class="col-12 text-end">
                <button type="submit" class="btn btn-primary"><i class="fa-solid fa-search"></i> Tìm</button>
                <a href="${pageContext.request.contextPath}/ma-giam-gia" class="btn btn-secondary">Xóa lọc</a>
            </div>
        </div>
    </form>

    <!-- BẢNG DANH SÁCH -->
    <div class="card shadow-sm">
        <div class="card-header bg-secondary text-white">
            <h5 class="mb-0">
                <i class="fa-solid fa-table-list"></i> Danh sách mã giảm giá
                <span class="badge bg-light text-dark ms-2">${dsMaGiamGia.size()} mã</span>
            </h5>
        </div>
        <div class="card-body">
            <div class="table-responsive">
                <table class="table table-bordered table-striped table-hover align-middle text-center coupon-list-table">
                    <thead class="table-dark">
                    <tr>
                        <th>Mã code</th>
                        <th>Phạm vi</th>
                        <th>Đối tượng</th>
                        <th>Loại</th>
                        <th>Giá trị</th>
                        <th>Giảm tối đa</th>
                        <th>Đơn tối thiểu</th>
                        <th>Thời gian</th>
                        <th>Lượt (còn/tổng)</th>
                        <th>Trạng thái</th>
                        <th>Thao tác</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="mgg" items="${dsMaGiamGia}">
                        <tr>
                            <td class="fw-bold text-primary">${mgg.maGiamGia}</td>
                            <td>${mgg.phamViApDung == 'TIEN_DICH_VU' ? 'Tiền dịch vụ' : 'Tiền phòng'}</td>
                            <td class="coupon-audience-cell">
                                <c:choose>
                                    <c:when test="${mgg.yeuCauTaiKhoanMoi}">Tài khoản tạo trong 30 ngày</c:when>
                                    <c:when test="${mgg.chiDanhChoKhachChuaCoHang}">Chưa có hạng (NULL)</c:when>
                                    <c:when test="${not empty mgg.hangThanhVien}">Theo hạng: <c:out value="${mgg.hangThanhVien.tenHangThanhVien}"/></c:when>
                                    <c:when test="${mgg.chiDanhChoKhachDuocCap}">Chỉ khách được cấp mã</c:when>
                                    <c:otherwise>Tất cả hạng, kể cả khách chưa có hạng</c:otherwise>
                                </c:choose>
                            </td>
                            <td>${mgg.loaiGiamGia}</td>
                            <td class="fw-bold text-danger">
                                <c:choose>
                                    <c:when test="${mgg.loaiGiamGia == 'Phần trăm'}">${mgg.giaTri}%</c:when>
                                    <c:otherwise><fmt:formatNumber value="${mgg.giaTri}" type="number"/> đ</c:otherwise>
                                </c:choose>
                            </td>
                            <td><c:choose><c:when test="${not empty mgg.giaTriToiDa}"><fmt:formatNumber value="${mgg.giaTriToiDa}" type="number"/> ₫</c:when><c:otherwise>—</c:otherwise></c:choose></td>
                            <td><fmt:formatNumber value="${mgg.donHangToiThieu}" type="number"/> ₫</td>
                            <td><small>${mgg.ngayBatDauDinhDang} – ${mgg.ngayKetThucDinhDang}</small></td>
                            <td><b>${mgg.soLuotConDung}</b> / ${mgg.soLuong}</td>
                            <td>
                                <span class="badge ${mgg.trangThai == 'Hoạt động' ? 'bg-success' : 'bg-danger'}">${mgg.trangThai}</span>
                            </td>
                            <td>
                                <form action="${pageContext.request.contextPath}/ma-giam-gia" method="POST" class="d-inline" onsubmit="return confirm('${mgg.trangThai == 'Hoạt động' or mgg.trangThai == 'HOAT_DONG' ? 'Ngưng' : 'Kích hoạt'} mã ${mgg.maGiamGia}?')">
                                    <input type="hidden" name="action" value="doiTrangThai">
                                    <input type="hidden" name="id" value="${mgg.id}">
                                    <button type="submit" class="btn btn-sm ${mgg.trangThai == 'Hoạt động' or mgg.trangThai == 'HOAT_DONG' ? 'btn-outline-warning' : 'btn-outline-success'}" ${mgg.trangThai != 'Hoạt động' and mgg.trangThai != 'HOAT_DONG' and not mgg.coTheKichHoat ? 'disabled' : ''}>
                                        <i class="fa-solid ${mgg.trangThai == 'Hoạt động' or mgg.trangThai == 'HOAT_DONG' ? 'fa-pause' : 'fa-play'}"></i>
                                        ${mgg.trangThai == 'Hoạt động' or mgg.trangThai == 'HOAT_DONG' ? 'Ngưng' : 'Kích hoạt'}
                                    </button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty dsMaGiamGia}">
                        <tr><td colspan="11" class="text-muted">Chưa có mã giảm giá nào.</td></tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>
<%@ include file="/layout/footer.jspf" %>
