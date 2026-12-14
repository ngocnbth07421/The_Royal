<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="useBootstrap" value="true" scope="request"/>
<c:set var="tieuDe" value="Khuyến mãi &amp; Ưu đãi" scope="request"/>
<c:set var="menu" value="ma-giam-gia" scope="request"/>
<%@ include file="/layout/header.jspf" %>
<main class="container-fluid legacy-page coupon-page coupon-editor-page py-4">
    <section class="coupon-editor-hero mb-3">
        <div>
            <span class="coupon-editor-eyebrow">DANH MỤC ƯU ĐÃI</span>
            <h1>Thêm mã giảm giá</h1>
            <p>Tạo mã ưu đãi và thiết lập điều kiện sử dụng.</p>
        </div>
        <a href="${pageContext.request.contextPath}/ma-giam-gia" class="btn btn-outline-secondary"><i class="fa-solid fa-arrow-left"></i> Về danh sách</a>
    </section>
    <section class="card coupon-editor-card">
        <div class="card-header coupon-editor-card-header">
            <h2 class="mb-0"><i class="fa-solid fa-plus"></i> Thông tin mã giảm giá</h2>
        </div>
        <div class="card-body">
                    <form action="${pageContext.request.contextPath}/ma-giam-gia" method="POST" id="couponForm" class="coupon-editor-form">
                        <input type="hidden" name="action" value="luu">
                        <div class="row g-4">
                            <div class="col-md-6">
                                <label class="form-label fw-bold">Mã giảm giá <span class="text-danger">*</span></label>
                                <input type="text" class="form-control" name="maGiamGia" required maxlength="30" style="text-transform:uppercase">
                            </div>
                            <div class="col-md-6">
                                <label class="form-label fw-bold">Loại giảm giá <span class="text-danger">*</span></label>
                                <select class="form-select" name="loaiGiamGia" id="loaiGiamGia" required>
                                    <option value="Phần trăm">Phần trăm (%)</option>
                                    <option value="Số tiền">Số tiền (VNĐ)</option>
                                </select>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label fw-bold">Áp dụng cho <span class="text-danger">*</span></label>
                                <select class="form-select" name="phamViApDung" required>
                                    <option value="TIEN_PHONG">Tiền phòng</option>
                                    <option value="TIEN_DICH_VU">Tiền dịch vụ</option>
                                </select>
                            </div>
                            <div class="col-md-6" id="giaTriToiDaField">
                                <label class="form-label fw-bold" for="giaTriToiDa">Giá trị giảm tối đa</label>
                                <div class="input-group"><input type="number" class="form-control" name="giaTriToiDa" id="giaTriToiDa" min="1000" step="1000"><span class="input-group-text">₫</span></div>
                                <div class="form-text" id="giaTriToiDaHint">Chỉ áp dụng với loại giảm theo phần trăm.</div>
                            </div>
                            <div class="col-12">
                                <label class="form-label fw-bold">Điều kiện sử dụng <span class="text-danger">*</span></label>
                                <div class="row g-3">
                                    <div class="col-lg-4">
                                        <label class="coupon-condition-option">
                                            <input class="form-check-input" type="radio" id="conditionTier" name="dieuKienSuDung" value="HANG" checked required>
                                            <span><i class="fa-solid fa-medal"></i> Theo hạng thành viên</span>
                                        </label>
                                    </div>
                                    <div class="col-lg-4">
                                        <label class="coupon-condition-option">
                                            <input class="form-check-input" type="radio" name="dieuKienSuDung" value="CAP_RIENG">
                                            <span><i class="fa-solid fa-user-check"></i> Chỉ khách được cấp mã</span>
                                        </label>
                                    </div>
                                    <div class="col-lg-4">
                                        <label class="coupon-condition-option">
                                            <input class="form-check-input" type="radio" name="dieuKienSuDung" value="TAI_KHOAN_MOI">
                                            <span><i class="fa-solid fa-user-clock"></i> Tài khoản tạo trong 30 ngày</span>
                                        </label>
                                    </div>
                                </div>
                                <div class="form-text mt-2">Chọn một điều kiện duy nhất. Mã theo hạng chỉ dùng được với đúng hạng đã chọn.</div>
                            </div>
                            <div class="col-md-6" id="tierField">
                                <label class="form-label fw-bold" for="idHangThanhVien">Hạng thành viên áp dụng</label>
                                <select class="form-select" name="idHangThanhVien" id="idHangThanhVien" aria-label="Hạng thành viên áp dụng">
                                    <option value="">Tất cả hạng</option>
                                    <option value="NULL">Chưa có hạng (NULL)</option>
                                    <c:forEach var="hang" items="${dsHangThanhVien}"><option value="${hang.idHangThanhVien}"><c:out value="${hang.tenHangThanhVien}"/></option></c:forEach>
                                </select>
                                <div class="form-text">Chọn đúng hạng được sử dụng. “Tất cả hạng” bao gồm khách chưa có hạng.</div>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label fw-bold">Giá trị giảm <span class="text-danger">*</span></label>
                                <input type="number" class="form-control" name="giaTri" id="giaTri" min="1" max="100" step="1" required>
                                <div class="form-text" id="giaTriHint">Phần trăm là số nguyên từ 1% đến 100%.</div>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label fw-bold">Bắt đầu từ ngày <span class="text-danger">*</span></label>
                                <input type="date" class="form-control" name="batDauLuc" id="batDauLuc" min="${ngayToiThieu}" required>
                                <div class="form-text">Chọn từ hôm nay trở đi; có hiệu lực từ 00:00 ngày đã chọn.</div>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label fw-bold">Đến hết ngày <span class="text-danger">*</span></label>
                                <input type="date" class="form-control" name="ketThucLuc" id="ketThucLuc" required>
                                <div class="form-text">Ngày kết thúc phải sau ngày bắt đầu; có hiệu lực đến hết ngày đã chọn.</div>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label fw-bold">Tổng đơn tối thiểu</label>
                                <div class="input-group"><input type="number" class="form-control" name="donHangToiThieu" min="0" step="1000" value="0"><span class="input-group-text">₫</span></div>
                                <div class="form-text">Nhập theo bội số 1.000 ₫. Đơn phải đạt ngưỡng mới áp dụng được mã.</div>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label fw-bold">Số lượng mã ban đầu <span class="text-danger">*</span></label>
                                <input type="number" class="form-control" name="soLuong" min="1" step="1" required>
                            </div>
                        </div>
                        <div class="coupon-editor-actions">
                            <a href="${pageContext.request.contextPath}/ma-giam-gia" class="btn btn-light">Hủy</a>
                            <button type="submit" class="btn btn-primary"><i class="fa-solid fa-floppy-disk"></i> Tạo mã giảm giá</button>
                        </div>
                    </form>
        </div>
    </section>
</main>
<script>
    (() => {
        const start = document.getElementById('batDauLuc');
        const end = document.getElementById('ketThucLuc');
        if (!start || !end) return;
        const dayAfter = value => {
            if (!value) return '';
            const date = new Date(value + 'T00:00:00');
            date.setDate(date.getDate() + 1);
            return [date.getFullYear(), String(date.getMonth() + 1).padStart(2, '0'), String(date.getDate()).padStart(2, '0')].join('-');
        };
        const validateDates = () => {
            end.min = dayAfter(start.value);
            end.setCustomValidity(start.value && end.value && end.value <= start.value
                ? 'Ngày kết thúc phải sau ngày bắt đầu.' : '');
        };
        start.addEventListener('input', validateDates);
        start.addEventListener('change', validateDates);
        end.addEventListener('input', validateDates);
        end.addEventListener('change', validateDates);
        validateDates();
    })();
</script>
<script>
    (() => {
        const type = document.getElementById('loaiGiamGia');
        if (!type) return;
        const value = document.getElementById('giaTri');
        const hint = document.getElementById('giaTriHint');
        const maxField = document.getElementById('giaTriToiDaField');
        const maxValue = document.getElementById('giaTriToiDa');
        const maxHint = document.getElementById('giaTriToiDaHint');
        const sync = () => {
            const percent = type.value === 'Phần trăm';
            value.min = percent ? '1' : '1000';
            value.max = percent ? '100' : '';
            value.step = percent ? '1' : '1000';
            hint.textContent = percent ? 'Phần trăm là số nguyên từ 1% đến 100%.' : 'Số tiền giảm phải chia hết cho 1.000 ₫.';
            maxValue.disabled = !percent;
            maxValue.toggleAttribute('disabled', !percent);
            maxValue.tabIndex = percent ? 0 : -1;
            maxField.classList.toggle('is-disabled', !percent);
            if (!percent) maxValue.value = '';
            maxHint.textContent = percent
                ? 'Chỉ áp dụng với loại giảm theo phần trăm; để trống nếu không giới hạn.'
                : 'Không áp dụng với loại giảm bằng tiền.';
        };
        type.addEventListener('change', sync);
        sync();
    })();
</script>
<script>
    (() => {
        const tier = document.getElementById('idHangThanhVien');
        const radios = document.querySelectorAll('input[name="dieuKienSuDung"]');
        if (!tier || !radios.length) return;
        const syncCondition = () => {
            const tierMode = document.querySelector('input[name="dieuKienSuDung"]:checked')?.value === 'HANG';
            tier.disabled = !tierMode;
            tier.required = false;
            if (!tierMode) tier.value = '';
            radios.forEach(radio => radio.closest('.coupon-condition-option')?.classList.toggle('is-selected', radio.checked));
        };
        radios.forEach(radio => radio.addEventListener('change', syncCondition));
        syncCondition();
    })();
</script>
<%@ include file="/layout/footer.jspf" %>
