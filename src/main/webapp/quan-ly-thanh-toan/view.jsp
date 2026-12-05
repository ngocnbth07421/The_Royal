<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="tieuDe" value="Quản lý thanh toán"/>
<c:set var="menu" value="thanh-toan"/>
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
    <form class="card shadow-sm mb-4" method="get" action="${pageContext.request.contextPath}/thanh-toan">
        <div class="card-body row g-2 align-items-end">
            <div class="col-md-4">
                <label class="form-label fw-bold">Mã đặt phòng / mã QR thẻ</label>
                <input type="text" class="form-control" name="tuKhoa" value="<c:out value='${tuKhoa}'/>" placeholder="VD: DP2026001 hoặc mã QR">
            </div>
            <div class="col-md-3">
                <label class="form-label fw-bold">Phương thức</label>
                <select class="form-select" name="phuongThuc">
                    <option value="">Tất cả</option>
                    <option value="Tiền mặt" ${phuongThucLoc == 'Tiền mặt' ? 'selected' : ''}>Tiền mặt</option>
                    <option value="VNPay" ${phuongThucLoc == 'VNPay' ? 'selected' : ''}>VNPay</option>
                    <option value="Thẻ" ${phuongThucLoc == 'Thẻ' ? 'selected' : ''}>Thẻ</option>
                </select>
            </div>
            <div class="col-md-3">
                <label class="form-label fw-bold">Trạng thái</label>
                <select class="form-select" name="trangThai">
                    <option value="">Tất cả</option>
                    <option value="Thành công" ${trangThaiLoc == 'Thành công' ? 'selected' : ''}>Thành công</option>
                    <option value="Chờ xử lý" ${trangThaiLoc == 'Chờ xử lý' ? 'selected' : ''}>Chờ xử lý</option>
                    <option value="Thất bại" ${trangThaiLoc == 'Thất bại' ? 'selected' : ''}>Thất bại</option>
                    <option value="Đã hoàn" ${trangThaiLoc == 'Đã hoàn' ? 'selected' : ''}>Đã hoàn</option>
                </select>
            </div>
            <div class="col-md-2 text-end">
                <button type="submit" class="btn btn-primary w-100"><i class="fa-solid fa-search"></i> Lọc</button>
            </div>
        </div>
    </form>

    <!-- FORM THÊM THANH TOÁN -->
    <div class="card shadow-sm mb-4">
        <div class="card-header bg-primary text-white">
            <h5 class="mb-0"><i class="fa-solid fa-plus-circle"></i> Tạo giao dịch thanh toán mới</h5>
        </div>
        <div class="card-body">
            <form action="${pageContext.request.contextPath}/thanh-toan" method="POST">
                <input type="hidden" name="action" value="luu">
                <div class="row">
                    <div class="col-md-4 mb-3">
                        <label class="form-label fw-bold">Đơn đặt phòng <span class="text-danger">*</span></label>
                        <select class="form-select" name="idDatPhong" required>
                            <option value="">-- Chọn đơn đặt phòng --</option>
                            <c:forEach var="dp" items="${dsDatPhong}">
                                <option value="${dp.id}" ${idDatPhongChon eq dp.id ? 'selected' : ''}>${dp.maDatPhong} - ${dp.trangThai}</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="col-md-4 mb-3">
                        <label class="form-label fw-bold">Phương thức <span class="text-danger">*</span></label>
                        <select class="form-select" name="phuongThuc" id="phuongThuc" required onchange="toggleTheThanhVien()">
                            <option value="Tiền mặt">Tiền mặt</option>
                            <option value="VNPay">VNPay</option>
                            <option value="Thẻ">Thẻ thành viên</option>
                        </select>
                    </div>
                    <div class="col-md-4 mb-3">
                        <label class="form-label fw-bold">Số tiền (VNĐ) <span class="text-danger">*</span></label>
                        <input type="number" min="1" step="1" class="form-control" name="soTien" value="<c:out value='${soTienGoiY}'/>" placeholder="Nhập số tiền" required>
                    </div>
                </div>
                <div class="row">
                    <div class="col-md-4 mb-3" id="theThanhVienDiv" style="display:none;">
                        <label class="form-label fw-bold">Thẻ thành viên</label>
                        <select class="form-select" name="idTheThanhVien">
                            <option value="">-- Chọn thẻ --</option>
                            <c:forEach var="ttv" items="${dsTheThanhVien}">
                                <option value="${ttv.id}" data-qr="${ttv.maQr}">QR: ${ttv.maQr} - Số dư: <fmt:formatNumber value="${ttv.soDu}" type="number"/> đ</option>
                            </c:forEach>
                        </select>
                        <button type="button" class="btn btn-outline-secondary btn-sm mt-2" id="scanMemberCard">Quét QR bằng camera</button>
                        <video id="memberCardCamera" class="mt-2" style="display:none;width:100%;max-width:320px;border-radius:12px" playsinline></video>
                        <small id="memberCardScanMessage" class="d-block text-muted mt-1"></small>
                    </div>
                    <div class="col-md-4 mb-3">
                        <label class="form-label fw-bold">Trạng thái</label>
                        <select class="form-select" name="trangThai">
                            <option value="Thành công">Thành công</option>
                            <option value="Chờ xử lý">Chờ xử lý</option>
                            <option value="Thất bại">Thất bại</option>
                        </select>
                    </div>
                </div>
                <div class="text-end">
                    <button type="submit" class="btn btn-success"><i class="fa-solid fa-floppy-disk"></i> Tạo thanh toán</button>
                </div>
            </form>
        </div>
    </div>

    <!-- BẢNG DANH SÁCH -->
    <div class="card shadow-sm">
        <div class="card-header bg-secondary text-white">
            <h5 class="mb-0">
                <i class="fa-solid fa-table-list"></i> Danh sách giao dịch thanh toán
                <span class="badge bg-light text-dark ms-2">${dsThanhToan.size()} giao dịch</span>
            </h5>
        </div>
        <div class="card-body">
            <div class="table-responsive">
                <table class="table table-bordered table-striped table-hover align-middle text-center">
                    <thead class="table-dark">
                    <tr>
                        <th>ID</th>
                        <th>Mã đặt phòng</th>
                        <th>Phương thức</th>
                        <th>Số tiền</th>
                        <th>Trạng thái</th>
                        <th>Thao tác</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="tt" items="${dsThanhToan}">
                        <tr>
                            <td>${tt.id}</td>
                            <td class="fw-bold">
                                <c:choose>
                                    <c:when test="${not empty tt.datPhong}">${tt.datPhong.maDatPhong}</c:when>
                                    <c:when test="${not empty tt.theThanhVien}">Thẻ ${tt.theThanhVien.maQr}</c:when>
                                    <c:otherwise>—</c:otherwise>
                                </c:choose>
                            </td>
                            <td>${tt.phuongThucThanhToan}</td>
                            <td class="text-danger fw-bold"><fmt:formatNumber value="${tt.tienThanhToan}" type="number"/> đ</td>
                            <td>
                                <span class="badge ${tt.trangThai == 'Thành công' ? 'bg-success' : (tt.trangThai == 'Chờ xử lý' ? 'bg-warning text-dark' : 'bg-danger')}">
                                    ${tt.trangThai}
                                </span>
                            </td>
                            <td>
                                <a href="${pageContext.request.contextPath}/thanh-toan?action=detail&id=${tt.id}" class="btn btn-info btn-sm text-white" title="Chi tiết">
                                    <i class="fa-solid fa-eye"></i>
                                </a>
                                <form action="${pageContext.request.contextPath}/thanh-toan" method="POST" class="d-inline">
                                    <input type="hidden" name="action" value="doiTrangThai">
                                    <input type="hidden" name="id" value="${tt.id}">
                                    <select name="trangThaiMoi" class="form-select form-select-sm d-inline-block" style="width:auto;" onchange="this.form.submit()">
                                        <option value="">Đổi...</option>
                                        <option value="Thành công">Thành công</option>
                                        <option value="Chờ xử lý">Chờ xử lý</option>
                                        <option value="Thất bại">Thất bại</option>
                                        <option value="Đã hoàn">Đã hoàn</option>
                                    </select>
                                </form>
                                <form action="${pageContext.request.contextPath}/thanh-toan" method="POST" class="d-inline"
                                      onsubmit="return confirm('Bạn có chắc chắn muốn xóa giao dịch này?');">
                                    <input type="hidden" name="action" value="xoa">
                                    <input type="hidden" name="id" value="${tt.id}">
                                    <button type="submit" class="btn btn-danger btn-sm" title="Xóa"><i class="fa-solid fa-trash"></i></button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty dsThanhToan}">
                        <tr><td colspan="6" class="text-muted">Chưa có giao dịch thanh toán nào.</td></tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>
<script>
    function toggleTheThanhVien() {
        var pt = document.getElementById('phuongThuc').value;
        document.getElementById('theThanhVienDiv').style.display = (pt === 'Thẻ') ? 'block' : 'none';
    }
    (function () {
        var button = document.getElementById('scanMemberCard');
        if (!button) return;
        button.addEventListener('click', async function () {
            var video = document.getElementById('memberCardCamera');
            var message = document.getElementById('memberCardScanMessage');
            if (!('BarcodeDetector' in window)) { message.textContent = 'Trình duyệt này chưa hỗ trợ quét QR bằng camera.'; return; }
            try {
                var detector = new BarcodeDetector({ formats: ['qr_code'] });
                var stream = await navigator.mediaDevices.getUserMedia({ video: { facingMode: 'environment' } });
                video.srcObject = stream; video.style.display = 'block'; await video.play();
                message.textContent = 'Đưa mã QR thẻ vào khung hình.';
                var scan = async function () {
                    if (!video.srcObject) return;
                    var codes = await detector.detect(video);
                    if (codes.length) {
                        var option = Array.from(document.querySelector('[name="idTheThanhVien"]').options).find(function (item) { return item.dataset.qr === codes[0].rawValue; });
                        if (option) { option.selected = true; message.textContent = 'Đã nhận diện thẻ thành viên.'; }
                        else message.textContent = 'Mã QR này chưa có thẻ hoạt động trong danh sách.';
                        video.srcObject.getTracks().forEach(function (track) { track.stop(); }); video.srcObject = null; video.style.display = 'none';
                        return;
                    }
                    requestAnimationFrame(scan);
                };
                scan();
            } catch (error) { message.textContent = 'Không mở được camera. Hãy cấp quyền camera cho trang web.'; }
        });
    })();
</script>
<%@ include file="/layout/footer.jspf" %>
