<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tieuDe" value="Quản lý đánh giá"/>
<c:set var="menu" value="danh-gia"/>
<c:set var="useBootstrap" value="true"/>
<%@ include file="/layout/header.jspf" %>
<style>
    .review-admin-page .btn-secondary { background: #6b9886; border-color: #6b9886; color: #fff; }
    .review-admin-page .btn-secondary:hover { background: #557e6d; border-color: #557e6d; color: #fff; }
    .review-admin-page .btn-primary, .review-admin-page .btn-success { background: #527f6e; border-color: #527f6e; color: #fff; }
    .review-admin-page .btn-primary:hover, .review-admin-page .btn-success:hover { background: #406b5b; border-color: #406b5b; color: #fff; }
    .review-admin-page .review-create-toggle { background: #f2e7d3; border-color: #e5d1ad; color: #263c36; }
    .review-admin-page .review-create-toggle:hover { background: #ead9bd; border-color: #d7bf98; }
    .review-admin-page .btn-light { background: #fff; border: 1px solid #d9e2dd; color: #536b62; }
    .review-admin-page .table thead th { background: #26383a; color: #fff; border-color: #394b4d; }
    .review-admin-page .table th, .review-admin-page .table td { text-align: center; vertical-align: middle; }
    .review-admin-page .table { width:100%; table-layout:fixed; margin-bottom:0; font-size:.84rem; }
    .review-admin-page .table-responsive { overflow-x:hidden; }
    .review-admin-page .table th, .review-admin-page .table td { padding:.9rem .7rem; overflow-wrap:anywhere; }
    .review-admin-page .table th + th, .review-admin-page .table td + td { border-left:1px solid #e5ebe8; }
    .review-admin-page .table thead th + th { border-left-color:#394b4d; }
    .review-admin-page .review-email { display:block; width:100%; max-width:100%; white-space:nowrap; overflow:hidden; text-overflow:ellipsis; line-height:1.45; }
    .review-admin-page .table thead th { white-space:normal; word-break:normal; overflow-wrap:normal; line-height:1.25; }
    .review-admin-page .review-phone { display:inline-block; white-space:nowrap; }
    .review-admin-page .review-hide-form { flex-direction:column; align-items:stretch !important; gap:6px !important; }
    .review-admin-page .review-hide-reason-display { white-space:normal; overflow-wrap:anywhere; word-break:break-word; line-height:1.4; }
    .review-admin-page .review-hide-button { white-space:normal; min-height:38px; padding:6px 8px; line-height:1.25; }
    .review-admin-page .review-hide-reason { width:100%; min-width:0; }
    .review-admin-page .customer-anonymous { color:#c62828 !important; }
    .review-admin-page .customer-public { color:#218838 !important; }
    .review-admin-page .review-reply-form { flex-wrap:wrap; }
    .review-admin-page .review-reply-form .form-control { min-width:0; }
    .review-admin-page .btn-outline-primary { color: #527f6e; border-color: #8aaa9d; }
    .review-admin-page .btn-outline-primary:hover { background: #527f6e; border-color: #527f6e; color: #fff; }
    .review-pagination { display:flex; justify-content:space-between; align-items:center; gap:12px; flex-wrap:wrap; padding:14px 4px 2px; color:#748293; }
    .review-pagination .page-actions { display:flex; align-items:center; gap:8px; }
    .review-pagination .page-number { min-width:38px; text-align:center; padding:7px 10px; border-radius:8px; background:#527f6e; color:#fff; font-weight:700; }
</style>
<div class="container-fluid legacy-page py-3 review-admin-page">
    <c:if test="${not empty thongBao}"><div class="alert alert-success"><c:out value="${thongBao}"/></div></c:if>
    <c:if test="${not empty loi}"><div class="alert alert-danger"><c:out value="${loi}"/></div></c:if>

    <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3">
        <form method="get" action="${pageContext.request.contextPath}/quan-ly-danh-gia/view" class="d-flex flex-wrap gap-2 align-items-center">
            <input class="form-control" style="width:260px" name="tuKhoa" value="<c:out value='${tuKhoa}'/>" placeholder="Tìm mã đơn, phòng, khách, bình luận">
            <select class="form-select" style="width:170px" name="diem">
                <option value="">Tất cả điểm</option>
                <option value="5" ${diem == 5 ? 'selected' : ''}>5 sao</option>
                <option value="4" ${diem == 4 ? 'selected' : ''}>4 sao</option>
                <option value="3" ${diem == 3 ? 'selected' : ''}>3 sao</option>
                <option value="2" ${diem == 2 ? 'selected' : ''}>2 sao</option>
                <option value="1" ${diem == 1 ? 'selected' : ''}>1 sao</option>
            </select>
            <button class="btn btn-secondary" type="submit"><i class="fa-solid fa-filter"></i> Lọc</button>
            <a class="btn btn-light" href="${pageContext.request.contextPath}/quan-ly-danh-gia/view">Xóa lọc</a>
        </form>
        <button class="btn review-create-toggle" type="button" data-bs-toggle="collapse" data-bs-target="#createReviewPanel" aria-expanded="false">
            <i class="fa-solid fa-plus"></i> Tạo đánh giá
        </button>
    </div>

    <div class="collapse mb-3" id="createReviewPanel">
        <div class="card shadow-sm">
            <div class="card-header bg-light fw-bold">Tạo đánh giá mới (đơn đã trả phòng)</div>
            <div class="card-body">
                <c:choose>
                    <c:when test="${empty checkedOutReviewBookings}">
                        <div class="text-muted">Hiện chưa có đơn đã trả phòng nào còn phòng chưa đánh giá.</div>
                    </c:when>
                    <c:otherwise>
                        <form method="post" action="${pageContext.request.contextPath}/quan-ly-danh-gia/add" class="row g-3 align-items-end">
                            <input type="hidden" name="source" value="management">
                            <div class="col-md-4">
                                <label class="form-label fw-semibold" for="reviewBookingSelect">Đơn đặt phòng đã trả phòng</label>
                                <select class="form-select" id="reviewBookingSelect" name="idDatPhong" required>
                                    <option value="">-- Chọn đơn đặt phòng --</option>
                                    <c:forEach var="b" items="${checkedOutReviewBookings}">
                                        <option value="${b.idDatPhong}"
                                                data-customer-id="${b.idKhachHang}"
                                                data-customer-name="<c:out value='${b.tenKhachHang}'/>"
                                                data-customer-email="<c:out value='${b.emailKhachHang}'/>"
                                                data-rooms="<c:forEach var='ct' items='${b.chiTiet}' varStatus='st'><c:if test='${!st.first}'>|</c:if>${ct.id}::${ct.phong.id}::${ct.phong.maPhong}</c:forEach>">
                                            <c:out value="${b.maDatPhong}"/> · <c:out value="${b.tenKhachHang}"/>
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="col-md-4">
                                <label class="form-label fw-semibold" for="reviewCustomerDisplay">Khách hàng</label>
                                <input type="hidden" id="reviewCustomerId" name="idKhachHang" required>
                                <input type="text" class="form-control bg-light" id="reviewCustomerDisplay" readonly placeholder="Tự động theo đơn">
                            </div>
                            <div class="col-md-4">
                                <label class="form-label fw-semibold" for="reviewRoomSelect">Phòng đánh giá</label>
                                <input type="hidden" id="reviewRoomId" name="idPhong">
                                <select class="form-select" id="reviewRoomSelect" name="idDatPhongChiTiet" required>
                                    <option value="">-- Chọn phòng --</option>
                                </select>
                            </div>
                            <div class="col-md-3">
                                <label class="form-label fw-semibold" for="reviewScore">Điểm đánh giá</label>
                                <select class="form-select" id="reviewScore" name="diemDanhGia" required>
                                    <option value="5">5 sao — Rất hài lòng</option>
                                    <option value="4">4 sao — Hài lòng</option>
                                    <option value="3">3 sao — Bình thường</option>
                                    <option value="2">2 sao — Chưa hài lòng</option>
                                    <option value="1">1 sao — Rất tệ</option>
                                </select>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label fw-semibold" for="reviewComment">Bình luận</label>
                                <input class="form-control" id="reviewComment" name="binhLuan" maxlength="1000" required placeholder="Nhập nhận xét của khách hàng...">
                            </div>
                            <div class="col-md-3">
                                <div class="form-check mb-2">
                                    <input class="form-check-input" type="checkbox" id="reviewAnonymous" name="anDanh" value="true">
                                    <label class="form-check-label" for="reviewAnonymous">Đánh giá ẩn danh</label>
                                </div>
                                <button class="btn btn-primary w-100" type="submit"><i class="fa-solid fa-paper-plane"></i> Lưu đánh giá</button>
                            </div>
                        </form>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>

    <div class="card"><div class="card-body"><div class="table-responsive">
        <table class="table table-striped table-hover align-middle text-center">
            <colgroup>
                <col style="width:10%"><col style="width:8%"><col style="width:9%"><col style="width:17%"><col style="width:10%">
                <col style="width:8%"><col style="width:5%"><col style="width:14%"><col style="width:9%"><col style="width:10%">
            </colgroup>
            <thead><tr>
                <th>Mã đơn</th>
                <th>Mã phòng</th>
                <th>Khách hàng</th>
                <th>Email</th>
                <th>Số điện thoại</th>
                <th>Ngày đánh giá</th>
                <th>Điểm</th>
                <th>Bình luận &amp; Phản hồi</th>
                <th>Trạng thái</th>
                <th>Hành động</th>
            </tr></thead><tbody>
            <c:forEach var="dg" items="${listdanh_gia}">
                <tr>
                    <td><c:out value="${dg.datPhong != null ? dg.datPhong.maDatPhong : '—'}"/></td>
                    <td><c:out value="${dg.phong.maPhong}"/></td>
                    <td>
                        <strong class="${dg.anDanh ? 'customer-anonymous' : 'customer-public'}"><c:out value="${dg.khachHang.hoTen}"/></strong>
                    </td>
                    <td><span class="review-email" title="<c:out value='${dg.khachHang.email}'/>"><c:out value="${not empty dg.khachHang.email ? dg.khachHang.email : '—'}"/></span></td>
                    <td><span class="review-phone"><c:out value="${not empty dg.khachHang.soDienThoai ? dg.khachHang.soDienThoai : '—'}"/></span></td>
                    <td class="text-nowrap"><c:out value="${dg.ngayDanhGiaHienThi}"/></td>
                    <td align="center"><span class="badge bg-warning text-dark">${dg.diemDanhGia} ★</span></td>
                    <td style="min-width:260px; max-width:380px; white-space:normal; word-break:break-word; overflow-wrap:anywhere; text-align:left; vertical-align:middle;">
                        <div style="white-space:normal; word-break:break-word; overflow-wrap:anywhere;"><c:out value="${dg.binhLuan}"/></div>
                        <c:if test="${not empty dg.phanHoi}">
                            <div class="mt-2 p-2 rounded bg-light border-start border-3 border-success small" style="white-space:normal; word-break:break-word; overflow-wrap:anywhere; text-align:left;">
                                <strong class="text-success">Phản hồi khách sạn:</strong> <c:out value="${dg.phanHoi}"/>
                            </div>
                        </c:if>
                        <c:if test="${empty dg.phanHoi}">
                            <form method="post" action="${pageContext.request.contextPath}/quan-ly-danh-gia/reply" class="review-reply-form d-none mt-2 d-flex gap-2">
                                <input type="hidden" name="id" value="${dg.idDanhGia}">
                                <input class="form-control form-control-sm" type="text" name="phanHoi" placeholder="Nhập phản hồi cho khách..." maxlength="1000" required>
                                <button class="btn btn-sm btn-primary text-nowrap" type="submit">Gửi</button>
                            </form>
                        </c:if>
                    </td>
                    <td align="center">
                        <span class="badge ${dg.biAn ? 'bg-secondary' : 'bg-success'}">${dg.biAn ? 'Bị ẩn' : 'Hiển thị'}</span>
                        <c:if test="${dg.biAn and not empty dg.lyDoAn}"><div class="review-hide-reason-display small text-muted mt-1"><c:out value="${dg.lyDoAn}"/></div></c:if>
                    </td>
                    <td>
                        <div class="d-flex flex-column gap-1">
                            <c:if test="${empty dg.phanHoi}"><button class="btn btn-sm btn-outline-primary review-reply-toggle" type="button">Phản hồi</button></c:if>
                            <form method="post" action="${pageContext.request.contextPath}/quan-ly-danh-gia/hide" class="review-hide-form d-flex gap-1 align-items-center">
                                <input type="hidden" name="id" value="${dg.idDanhGia}">
                                <input type="hidden" name="hidden" value="${not dg.biAn}">
                                <c:choose>
                                    <c:when test="${dg.biAn}">
                                        <button class="btn btn-sm btn-success w-100" type="submit">Hiện lại</button>
                                    </c:when>
                                    <c:otherwise>
                                        <input class="form-control form-control-sm review-hide-reason d-none" type="text" name="lyDoAn" placeholder="Nhập lý do ẩn" maxlength="255" required>
                                        <button class="btn btn-sm btn-warning review-hide-button w-100" type="button">Ẩn</button>
                                    </c:otherwise>
                                </c:choose>
                            </form>
                        </div>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty listdanh_gia}">
                <tr><td colspan="10" align="center">Chưa có dữ liệu đánh giá nào.</td></tr>
            </c:if>
            </tbody></table>
        <div class="review-pagination">
            <span>Trang ${reviewPage} / ${reviewTotalPages} · ${reviewTotal} đánh giá</span>
            <div class="page-actions">
                <c:choose>
                    <c:when test="${reviewPage gt 1}">
                        <c:url var="reviewPreviousUrl" value="/quan-ly-danh-gia/view">
                            <c:param name="tuKhoa" value="${tuKhoa}"/><c:param name="diem" value="${diem}"/><c:param name="page" value="${reviewPage - 1}"/>
                        </c:url>
                        <a class="btn btn-light btn-sm" href="${reviewPreviousUrl}">Trước</a>
                    </c:when>
                    <c:otherwise><button class="btn btn-light btn-sm" disabled>Trước</button></c:otherwise>
                </c:choose>
                <span class="page-number">${reviewPage}</span>
                <c:choose>
                    <c:when test="${reviewPage lt reviewTotalPages}">
                        <c:url var="reviewNextUrl" value="/quan-ly-danh-gia/view">
                            <c:param name="tuKhoa" value="${tuKhoa}"/><c:param name="diem" value="${diem}"/><c:param name="page" value="${reviewPage + 1}"/>
                        </c:url>
                        <a class="btn btn-light btn-sm" href="${reviewNextUrl}">Sau</a>
                    </c:when>
                    <c:otherwise><button class="btn btn-light btn-sm" disabled>Sau</button></c:otherwise>
                </c:choose>
            </div>
        </div>
    </div></div></div>
</div>
<script>
(() => {
    const bookingSelect = document.getElementById('reviewBookingSelect');
    const customerIdInput = document.getElementById('reviewCustomerId');
    const customerDisplay = document.getElementById('reviewCustomerDisplay');
    const roomSelect = document.getElementById('reviewRoomSelect');
    const roomIdInput = document.getElementById('reviewRoomId');
    if (bookingSelect && customerIdInput && customerDisplay && roomSelect) {
        bookingSelect.addEventListener('change', () => {
            const opt = bookingSelect.selectedOptions[0];
            roomSelect.innerHTML = '<option value="">-- Chọn phòng --</option>';
            if (!opt || !opt.value) {
                customerIdInput.value = '';
                customerDisplay.value = '';
                if (roomIdInput) roomIdInput.value = '';
                return;
            }
            customerIdInput.value = opt.dataset.customerId || '';
            customerDisplay.value = (opt.dataset.customerName || '') + (opt.dataset.customerEmail ? ' (' + opt.dataset.customerEmail + ')' : '');
            const rooms = (opt.dataset.rooms || '').split('|').filter(Boolean);
            rooms.forEach(pair => {
                const [detailId, roomId, code] = pair.split('::');
                const option = document.createElement('option');
                option.value = detailId;
                option.dataset.roomId = roomId;
                option.textContent = 'Phòng ' + code;
                roomSelect.appendChild(option);
            });
            if (rooms.length === 1) roomSelect.selectedIndex = 1;
            if (roomIdInput) roomIdInput.value = roomSelect.selectedOptions[0]?.dataset.roomId || '';
        });
        roomSelect.addEventListener('change', () => {
            if (roomIdInput) roomIdInput.value = roomSelect.selectedOptions[0]?.dataset.roomId || '';
        });
    }

    document.querySelectorAll('.review-reply-toggle').forEach(btn => {
        btn.addEventListener('click', () => {
            const row = btn.closest('tr');
            const form = row?.querySelector('.review-reply-form');
            if (!form) return;
            form.classList.toggle('d-none');
            if (!form.classList.contains('d-none')) form.querySelector('input[name="phanHoi"]')?.focus();
        });
    });

    document.querySelectorAll('.review-hide-button').forEach(function (button) {
        button.addEventListener('click', function () {
            const form = button.closest('.review-hide-form');
            const reason = form.querySelector('.review-hide-reason');
            reason.classList.remove('d-none');
            button.type = 'submit';
            button.textContent = 'Xác nhận ẩn';
            button.classList.remove('btn-warning');
            button.classList.add('btn-danger');
            reason.focus();
        });
    });
})();
</script>
<%@ include file="/layout/footer.jspf" %>
