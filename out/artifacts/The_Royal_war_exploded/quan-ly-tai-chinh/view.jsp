<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="tieuDe" value="Quản lý thu chi"/>
<c:set var="menu" value="tai-chinh"/>
<c:set var="useBootstrap" value="true"/>
<%@ include file="/layout/header.jspf" %>
<div class="container-fluid legacy-page py-3">
    <c:if test="${not empty thongBao}"><div class="alert alert-success alert-dismissible fade show"><c:out value="${thongBao}"/><button class="btn-close" data-bs-dismiss="alert"></button></div></c:if>
    <c:if test="${not empty loi}"><div class="alert alert-danger alert-dismissible fade show"><c:out value="${loi}"/><button class="btn-close" data-bs-dismiss="alert"></button></div></c:if>

    <div class="mb-4">
        <h2 class="fw-bold"><i class="fa-solid fa-wallet text-success"></i> Quản lý thu chi</h2>
    </div>

    <div class="row g-3 mb-4">
        <div class="col-xl-3 col-md-6"><div class="card shadow-sm h-100"><div class="card-body"><div class="text-muted">Tiền mặt đã thu</div><div class="fs-4 fw-bold text-success"><fmt:formatNumber value="${thongKeThanhToan.tienMat}" groupingUsed="true"/> ₫</div></div></div></div>
        <div class="col-xl-3 col-md-6"><div class="card shadow-sm h-100"><div class="card-body"><div class="text-muted">Chuyển khoản / VNPay</div><div class="fs-4 fw-bold text-primary"><fmt:formatNumber value="${thongKeThanhToan.chuyenKhoan}" groupingUsed="true"/> ₫</div></div></div></div>
        <div class="col-xl-3 col-md-6"><div class="card shadow-sm h-100"><div class="card-body"><div class="text-muted">Thẻ thành viên</div><div class="fs-4 fw-bold"><fmt:formatNumber value="${thongKeThanhToan.the}" groupingUsed="true"/> ₫</div></div></div></div>
        <div class="col-xl-3 col-md-6"><div class="card shadow-sm h-100"><div class="card-body"><div class="text-muted">Tổng thanh toán thành công</div><div class="fs-4 fw-bold"><fmt:formatNumber value="${thongKeThanhToan.tong}" groupingUsed="true"/> ₫</div></div></div></div>
    </div>

    <div class="card shadow-sm mb-4">
        <div class="card-header fw-bold"><i class="fa-solid fa-calendar-check me-2 text-success"></i>Tổng kết tài chính theo tháng</div>
        <div class="card-body">
            <form method="get" action="${pageContext.request.contextPath}/quan-ly-tai-chinh" class="row g-3 align-items-end mb-3">
                <div class="col-md-4"><label class="form-label" for="thangBaoCao">Tháng báo cáo</label><input class="form-control" type="month" id="thangBaoCao" name="thang" value="${thangBaoCao}" required></div>
                <div class="col-md-3"><button class="btn btn-outline-success" type="submit"><i class="fa-solid fa-filter me-1"></i>Xem tháng</button></div>
                <div class="col-md-5"><small class="text-muted">Doanh thu tháng đã kết thúc tự ghi tổng kết một lần vào sổ thu chi.</small></div>
            </form>
            <div class="row g-3">
                <div class="col-xl col-md-4"><div class="border rounded p-3 h-100"><div class="text-muted">Doanh thu tháng</div><strong class="text-success"><fmt:formatNumber value="${doanhThuThang}" groupingUsed="true"/> ₫</strong></div></div>
                <div class="col-xl col-md-4"><div class="border rounded p-3 h-100"><div class="text-muted">Chi phí nhập tay</div><strong><fmt:formatNumber value="${chiPhiThuCongThang}" groupingUsed="true"/> ₫</strong></div></div>
                <div class="col-xl col-md-4"><div class="border rounded p-3 h-100"><div class="text-muted">Lương đã xác nhận</div><strong><fmt:formatNumber value="${luongDaXacNhanThang}" groupingUsed="true"/> ₫</strong></div></div>
                <div class="col-xl col-md-4"><div class="border rounded p-3 h-100"><div class="text-muted">Tổng chi phí</div><strong><fmt:formatNumber value="${chiPhiThuCongThang + luongDaXacNhanThang}" groupingUsed="true"/> ₫</strong></div></div>
                <div class="col-xl col-md-4"><div class="border rounded p-3 h-100"><div class="text-muted">Chênh lệch thu − chi</div><strong><fmt:formatNumber value="${doanhThuThang - chiPhiThuCongThang - luongDaXacNhanThang}" groupingUsed="true"/> ₫</strong></div></div>
            </div>
        </div>
    </div>

    <div class="card shadow-sm mb-4">
        <div class="card-header fw-bold"><i class="fa-solid fa-users me-2 text-primary"></i>Bảng lương tháng <c:out value="${thangBaoCao}"/></div>
        <div class="table-responsive"><table class="table table-hover align-middle mb-0">
            <thead class="table-light"><tr><th>Nhân viên</th><th>Trạng thái</th><th class="text-end">Lương cơ bản</th><th class="text-end">Phụ cấp</th><th class="text-end">Khấu trừ</th><th class="text-end">Thực nhận</th></tr></thead>
            <tbody>
            <c:forEach items="${bangLuongThang}" var="l"><tr>
                <td><c:out value="${l.nhanVien.hoTen}"/></td><td><c:out value="${l.trangThai}"/></td>
                <td class="text-end"><fmt:formatNumber value="${l.luongCoBan}" groupingUsed="true"/> ₫</td>
                <td class="text-end"><fmt:formatNumber value="${l.phuCap}" groupingUsed="true"/> ₫</td>
                <td class="text-end"><fmt:formatNumber value="${l.khauTru}" groupingUsed="true"/> ₫</td>
                <td class="text-end fw-bold"><fmt:formatNumber value="${l.luongCoBan + l.phuCap - l.khauTru}" groupingUsed="true"/> ₫</td>
            </tr></c:forEach>
            <c:if test="${empty bangLuongThang}"><tr><td colspan="6" class="text-center text-muted py-4">Chưa có bảng lương trong tháng này.</td></tr></c:if>
            </tbody>
        </table></div>
    </div>

    <div class="card shadow-sm mb-4">
        <div class="card-header fw-bold"><i class="fa-solid fa-plus me-2 text-success"></i>Ghi nhận chi phí theo danh mục</div>
        <div class="card-body">
            <form method="post" action="${pageContext.request.contextPath}/quan-ly-tai-chinh" class="row g-3">
                <input type="hidden" name="action" value="ghiNhanChiPhi">
                <div class="col-lg-3 col-md-6"><label class="form-label" for="chiThang">Tháng</label><input class="form-control" type="month" id="chiThang" name="thang" value="${thangBaoCao}" required></div>
                <div class="col-lg-3 col-md-6"><label class="form-label">Danh mục chi</label><select class="form-select" name="idDanhMuc" required><option value="">Chọn danh mục</option><c:forEach items="${danhMucThuChi}" var="dm"><option value="${dm.idDanhMuc}"><c:out value="${dm.tenDanhMuc}"/> · <c:out value="${dm.loaiChiPhi}"/></option></c:forEach></select></div>
                <div class="col-lg-2 col-md-6"><label class="form-label">Tổng chi phí (VND)</label><input class="form-control" type="number" name="soTien" min="1" step="1" required></div>
                <div class="col-lg-4 col-md-6"><label class="form-label">Nội dung</label><input class="form-control" name="ghiChu" maxlength="255" required placeholder="Ghi chú khoản chi trong tháng"></div>
                <div class="col-12"><small class="text-muted">Điện/nước nhập tổng một lần mỗi tháng; nhập lại cùng danh mục sẽ cập nhật tổng tháng đó. Lương và doanh thu không nhập tại đây.</small></div>
                <div class="col-12 text-end"><button class="btn btn-success"><i class="fa-solid fa-floppy-disk me-1"></i>Ghi nhận</button></div>
            </form>
        </div>
    </div>

    <div class="card shadow-sm">
        <div class="card-header fw-bold"><i class="fa-solid fa-list me-2"></i>Sổ thu chi <span class="badge bg-light text-dark">Tối đa 200 giao dịch mới nhất</span></div>
        <div class="table-responsive"><table class="table table-hover align-middle mb-0">
            <thead class="table-dark"><tr><th>Mã</th><th>Thời gian</th><th>Danh mục</th><th>Loại</th><th class="text-end">Số tiền</th><th>Nội dung</th></tr></thead>
            <tbody>
            <c:forEach items="${giaoDichThuChi}" var="g"><tr>
                <td>${g.idThuChi}</td><td>${g.thoiGianHienThi}</td><td><c:out value="${g.danhMucChi.tenDanhMuc}"/></td>
                <td><span class="badge ${g.loaiGiaoDich == 'THU' ? 'bg-success' : 'bg-danger'}">${g.loaiGiaoDich == 'THU' ? 'Thu' : 'Chi'}</span></td>
                <td class="text-end fw-bold"><fmt:formatNumber value="${g.doanhThu}" groupingUsed="true"/> ₫</td><td><c:out value="${g.ghiChu}"/></td>
            </tr></c:forEach>
            <c:if test="${empty giaoDichThuChi}"><tr><td colspan="6" class="text-center text-muted py-4">Chưa có giao dịch thu chi.</td></tr></c:if>
            </tbody>
        </table></div>
    </div>
</div>
<%@ include file="/layout/footer.jspf" %>
