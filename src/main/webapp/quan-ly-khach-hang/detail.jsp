<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="tieuDe" value="Chi tiết khách hàng"/>
<c:set var="menu" value="khach-hang"/>
<c:set var="useBootstrap" value="true"/>
<%@ include file="/layout/header.jspf" %>
<div class="container-fluid legacy-page py-3">
    <c:if test="${not empty thongBao}"><div class="alert alert-success"><c:out value="${thongBao}"/></div></c:if>
    <c:if test="${not empty loi}"><div class="alert alert-danger"><c:out value="${loi}"/></div></c:if>
    <div class="d-flex justify-content-between align-items-center mb-4">
        <h2 class="text-primary fw-bold"><i class="fa-solid fa-user"></i> CHI TIẾT KHÁCH HÀNG</h2>
        <a href="${pageContext.request.contextPath}/quan-ly-khach-hang/view" class="btn btn-secondary"><i class="fa-solid fa-arrow-left"></i> Quay lại</a>
    </div>

    <div class="row">
        <div class="col-md-6 mb-4">
            <div class="card shadow-sm h-100">
                <div class="card-header bg-primary text-white"><h5 class="mb-0">Thông tin cá nhân</h5></div>
                <div class="card-body">
                    <table class="table table-borderless">
                        <tr><th>ID:</th><td>#${kh.id_khach_hang}</td></tr>
                        <tr><th>Họ tên:</th><td class="fw-bold">${kh.ho_ten}</td></tr>
                        <tr><th>Số điện thoại:</th><td>${kh.so_dien_thoai}</td></tr>
                        <tr><th>Email:</th><td>${kh.email}</td></tr>
                        <tr><th>Hạng thành viên:</th><td><c:choose><c:when test="${not empty theThanhVien and not empty theThanhVien.hangThanhVien}"><span class="badge bg-info text-dark"><c:out value="${theThanhVien.hangThanhVien.tenHangThanhVien}"/></span> <small class="text-muted">(Phòng ${theThanhVien.hangThanhVien.phanTramGiamGiaPhong}% · Dịch vụ ${theThanhVien.hangThanhVien.phanTramGiamGiaDichVu}%)</small></c:when><c:otherwise><span class="text-muted">Chưa có hạng</span></c:otherwise></c:choose></td></tr>
                        <tr><th>Trạng thái:</th><td><span class="badge ${kh.trang_thai == 'HOAT_DONG' ? 'bg-success' : 'bg-danger'}">${kh.trang_thai == 'HOAT_DONG' ? 'Đang hoạt động' : 'Khóa'}</span></td></tr>
                    </table>
                </div>
            </div>
        </div>
        <div class="col-md-6 mb-4">
            <div class="card shadow-sm h-100">
                <div class="card-header bg-warning text-dark"><h5 class="mb-0"><i class="fa-solid fa-id-card"></i> Thẻ thành viên</h5></div>
                <div class="card-body">
                    <c:choose>
                        <c:when test="${not empty theThanhVien}">
                            <div class="d-flex flex-wrap gap-4 align-items-center">
                                <div id="membership-card-qr" class="border rounded bg-white p-2" data-qr="${theThanhVien.maQr}" aria-label="Mã QR thẻ thành viên"></div>
                                <div class="flex-grow-1">
                                    <div class="text-muted small">MÃ THẺ THÀNH VIÊN</div>
                                    <div class="fw-bold fs-5 text-break"><c:out value="${theThanhVien.maQr}"/></div>
                                    <div class="mt-2">Hạng thành viên: <strong class="text-primary"><c:out value="${not empty theThanhVien.hangThanhVien ? theThanhVien.hangThanhVien.tenHangThanhVien : 'Chưa có hạng'}"/></strong></div>
                                    <div class="mt-2">Số dư: <strong class="text-danger"><fmt:formatNumber value="${theThanhVien.soDu}" type="number"/> đ</strong></div>
                                    <div class="mt-2">Trạng thái:
                                        <c:choose>
                                            <c:when test="${theThanhVien.trangThai == 'Hoạt động' or theThanhVien.trangThai == 'HOAT_DONG'}"><span class="badge bg-success">Đang hoạt động</span></c:when>
                                            <c:when test="${not empty theThanhVien.dongTheLuc}"><span class="badge bg-secondary">Đã hủy</span></c:when>
                                            <c:otherwise><span class="badge bg-warning text-dark">Tạm khóa</span></c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>
                            </div>
                            <c:if test="${sessionScope.currentRole.maVaiTro == 'ADMIN' or sessionScope.currentRole.maVaiTro == 'QUAN_LY'}">
                                <div class="d-flex flex-wrap gap-2 mt-3">
                                    <c:choose>
                                        <c:when test="${theThanhVien.trangThai == 'Hoạt động' or theThanhVien.trangThai == 'HOAT_DONG'}">
                                            <form method="post" action="${pageContext.request.contextPath}/quan-ly-khach-hang/card-status" onsubmit="return confirm('Tạm khóa thẻ này?');"><input type="hidden" name="id" value="${kh.id}"><input type="hidden" name="action" value="LOCK"><button class="btn btn-outline-warning" type="submit"><i class="fa-solid fa-lock"></i> Khóa thẻ</button></form>
                                            <form method="post" action="${pageContext.request.contextPath}/quan-ly-khach-hang/cancel-card" onsubmit="return confirm('Hủy thẻ và chi trả toàn bộ số dư bằng tiền mặt?');"><input type="hidden" name="id" value="${kh.id}"><input type="hidden" name="xacNhanQuanLy" value="true"><button class="btn btn-outline-danger" type="submit">Hủy thẻ &amp; chi trả số dư</button></form>
                                        </c:when>
                                        <c:when test="${empty theThanhVien.dongTheLuc}">
                                            <form method="post" action="${pageContext.request.contextPath}/quan-ly-khach-hang/card-status" onsubmit="return confirm('Kích hoạt lại thẻ này?');"><input type="hidden" name="id" value="${kh.id}"><input type="hidden" name="action" value="ACTIVATE"><button class="btn btn-outline-success" type="submit"><i class="fa-solid fa-unlock"></i> Kích hoạt thẻ</button></form>
                                        </c:when>
                                    </c:choose>
                                </div>
                            </c:if>
                        </c:when>
                        <c:otherwise>
                            <p class="text-muted">Khách hàng chưa có thẻ thành viên.</p>
                            <c:if test="${sessionScope.currentRole.maVaiTro == 'ADMIN' or sessionScope.currentRole.maVaiTro == 'QUAN_LY'}"><form method="post" action="${pageContext.request.contextPath}/quan-ly-khach-hang/create-card" onsubmit="return confirm('Tạo thẻ thành viên mới cho khách hàng này?');"><input type="hidden" name="id" value="${kh.id}"><button class="btn btn-success" type="submit"><i class="fa-solid fa-plus"></i> Tạo thẻ thành viên</button></form></c:if>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>
    </div>

    <div class="card shadow-sm">
        <div class="card-header bg-secondary text-white"><h5 class="mb-0"><i class="fa-solid fa-history"></i> Lịch sử đặt phòng (${dsDatPhong.size()})</h5></div>
        <div class="card-body">
            <table class="table table-bordered table-striped text-center">
                <thead class="table-dark">
                <tr><th>Mã đặt phòng</th><th>Nhận phòng thực tế</th><th>Trả phòng thực tế</th><th>Tổng tiền</th><th>Trạng thái</th></tr>
                </thead>
                <tbody>
                <c:forEach var="dp" items="${dsDatPhong}">
                    <tr>
                        <td class="fw-bold">${dp.maDatPhong}</td>
                        <td><c:out value="${dp.nhanPhongThucTeHienThi}"/></td>
                        <td><c:out value="${dp.traPhongThucTeHienThi}"/></td>
                        <td class="text-danger fw-bold"><fmt:formatNumber value="${dp.tongTien}" type="number"/> đ</td>
                        <td><span class="badge bg-info text-dark">${dp.trangThai}</span></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty dsDatPhong}">
                    <tr><td colspan="5" class="text-muted">Chưa có lịch sử đặt phòng.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>
<script src="https://cdnjs.cloudflare.com/ajax/libs/qrcodejs/1.0.0/qrcode.min.js" defer></script>
<script>
    window.addEventListener('load', function () {
        const box = document.getElementById('membership-card-qr');
        if (box && window.QRCode) new QRCode(box, { text: box.dataset.qr, width: 144, height: 144 });
    });
</script>
<%@ include file="/layout/footer.jspf" %>
