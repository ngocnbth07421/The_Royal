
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
            <div class="col-md-4">
                <label class="form-label fw-bold">Tìm kiếm (Tên / SĐT / Email)</label>
                <input type="text" class="form-control" name="tuKhoa" value="<c:out value='${tuKhoa}'/>" placeholder="Nhập từ khóa...">
            </div>
            <div class="col-md-3">
                <label class="form-label fw-bold">Hạng thành viên</label>
                <select class="form-select" name="hangThanhVien">
                    <option value="">Tất cả hạng</option>
                    <option value="NONE" ${hangThanhVien == 'NONE' ? 'selected' : ''}>Chưa có hạng</option>
                    <c:forEach var="hang" items="${dsHangThanhVien}">
                        <option value="${hang.idHangThanhVien}" ${hangThanhVien == hang.idHangThanhVien.toString() ? 'selected' : ''}>
                            <c:out value="${hang.tenHangThanhVien}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-3">
                <label class="form-label fw-bold">Trạng thái</label>
                <select class="form-select" name="trangThai">
                    <option value="">Tất cả</option>
                    <option value="HOAT_DONG" ${trangThai == 'HOAT_DONG' ? 'selected' : ''}>Đang hoạt động</option>
                    <option value="BI_KHOA" ${trangThai == 'BI_KHOA' ? 'selected' : ''}>Khóa</option>
                </select>
            </div>
            <div class="col-md-2 text-end">
                <button type="submit" class="btn btn-primary"><i class="fa-solid fa-search"></i> Tìm</button>
                <a href="${pageContext.request.contextPath}/quan-ly-khach-hang/view" class="btn btn-secondary">Xóa lọc</a>
            </div>
        </div>
    </form>

    <!-- BẢNG DANH SÁCH KHÁCH HÀNG -->
    <div class="card shadow-sm">
        <div class="card-header bg-secondary text-white d-flex justify-content-between align-items-center flex-wrap gap-2">
            <h5 class="mb-0">
                <i class="fa-solid fa-table-list"></i> Danh Sách Khách Hàng
            </h5>
            <div class="d-flex flex-wrap gap-2">
                <a class="btn btn-light btn-sm fw-semibold" href="${pageContext.request.contextPath}/quan-ly-hang-thanh-vien"><i class="fa-solid fa-ranking-star"></i> Quản lý hạng thành viên</a>
                <button class="btn btn-light btn-sm fw-semibold" type="button" data-bs-toggle="modal" data-bs-target="#themKhachHangModal"><i class="fa-solid fa-user-plus"></i> Thêm khách hàng</button>
            </div>
        </div>

        <div class="card-body">
            <div class="table-responsive">

                <table class="table table-bordered table-striped table-hover align-middle text-center">

                    <thead class="table-dark">
                    <tr>
                        <th>ID</th>
                        <th>ID Người Dùng</th>
                        <th>Họ Tên</th>
                        <th>Số Điện Thoại</th>
                        <th>Email</th>
                        <th>Hạng Thành Viên</th>
                        <th>Trạng Thái</th>
                        <th>Thao Tác</th>
                    </tr>
                    </thead>

                    <tbody>

                    <c:forEach var="item" items="${listKhachHang}">
                        <tr>
                            <td>${item.id_khach_hang}</td>
                            <td>${item.idNguoiDung}</td>

                            <td class="fw-bold text-start ps-3">
                                    ${item.ho_ten}
                            </td>

                            <td>${item.so_dien_thoai}</td>

                            <td>${item.email}</td>

                            <td>
                                <c:set var="tierName" value="${tierNamesByCustomer[item.id_khach_hang]}"/>
                                <c:choose>
                                    <c:when test="${not empty tierName}">
                                        <span class="badge bg-info text-dark"><c:out value="${tierName}"/></span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="text-muted small">Chưa có hạng</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>

                            <td>
                                <span class="badge ${item.trang_thai == 'HOAT_DONG' ? 'bg-success' : 'bg-danger'}">
                                        ${item.trang_thai == 'HOAT_DONG' ? 'Đang hoạt động' : 'Khóa'}
                                </span>
                            </td>

                            <td>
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
                            <td colspan="8" class="text-muted">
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

<style>
    body.customer-create-open .modal-backdrop.show { opacity:.28 !important; }
    #themKhachHangModal .modal-content { background:#fff !important; color:#26352e !important; border:1px solid #dce4de; border-radius:14px; box-shadow:0 16px 48px rgba(28,45,36,.18); }
    #themKhachHangModal .customer-modal-header { background:#f3f7f4; color:#244a3b; border-bottom:1px solid #e2e9e4; }
    #themKhachHangModal .modal-title, #themKhachHangModal .form-label { color:#26352e !important; }
    #themKhachHangModal .modal-body, #themKhachHangModal .modal-footer { background:#fff; color:#26352e; }
    #themKhachHangModal .form-control { background:#fff !important; color:#26352e !important; border-color:#cfdad2 !important; }
    #themKhachHangModal .form-control::placeholder { color:#89958e !important; opacity:1; }
    #themKhachHangModal .btn-close { filter:none; }
</style>
<div class="modal fade" id="themKhachHangModal" tabindex="-1" aria-labelledby="themKhachHangTitle" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content customer-create-modal">
            <form action="${pageContext.request.contextPath}/quan-ly-khach-hang/create" method="post">
                <div class="modal-header customer-modal-header">
                    <h5 class="modal-title" id="themKhachHangTitle"><i class="fa-solid fa-user-plus me-2"></i>Thêm khách hàng</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Đóng"></button>
                </div>
                <div class="modal-body">
                    <div class="mb-3"><label class="form-label fw-semibold" for="khHoTen">Họ và tên <span class="text-danger">*</span></label><input class="form-control" id="khHoTen" name="hoTen" required maxlength="150" autocomplete="name" value="<c:out value='${khachHangMoiDraft.hoTen}'/>" placeholder="Nhập họ tên khách hàng"></div>
                    <div class="mb-3"><label class="form-label fw-semibold" for="khSoDienThoai">Số điện thoại <span class="text-danger">*</span></label><input class="form-control" id="khSoDienThoai" name="soDienThoai" type="tel" required maxlength="20" autocomplete="tel" value="<c:out value='${khachHangMoiDraft.soDienThoai}'/>" placeholder="Nhập số điện thoại"></div>
                    <div class="mb-3"><label class="form-label fw-semibold" for="khEmail">Email <span class="text-danger">*</span></label><input class="form-control" id="khEmail" name="email" type="email" required maxlength="150" autocomplete="email" value="<c:out value='${khachHangMoiDraft.email}'/>" placeholder="email@example.com"></div>
                </div>
                <div class="modal-footer"><button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Hủy</button><button type="submit" class="btn btn-primary"><i class="fa-solid fa-floppy-disk me-1"></i>Lưu khách hàng</button></div>
            </form>
        </div>
    </div>
</div>
<script>
    (function () {
        var modal = document.getElementById('themKhachHangModal');
        if (!modal) return;
        // Modal nằm trong vùng nội dung có stacking context; đưa trực tiếp ra body
        // để backdrop không phủ lên hộp thoại và chặn thao tác nhập liệu.
        document.body.appendChild(modal);
        modal.addEventListener('show.bs.modal', function () { document.body.classList.add('customer-create-open'); });
        modal.addEventListener('hidden.bs.modal', function () { document.body.classList.remove('customer-create-open'); });
    }());
</script>
<c:if test="${not empty khachHangMoiDraft}"><script>document.addEventListener('DOMContentLoaded',function(){var m=document.getElementById('themKhachHangModal');if(m&&window.bootstrap)bootstrap.Modal.getOrCreateInstance(m).show();});</script></c:if>

<%@ include file="/layout/footer.jspf" %>
