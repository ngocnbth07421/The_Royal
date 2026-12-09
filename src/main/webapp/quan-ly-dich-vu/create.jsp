<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="useBootstrap" value="true"/>
<%@ include file="/layout/header.jspf" %>
<main class="container-fluid legacy-page py-4" style="max-width:1180px">
    <div class="d-flex justify-content-between align-items-center gap-3 flex-wrap mb-4">
        <div><div class="text-uppercase small fw-semibold text-success mb-1">Danh mục dịch vụ</div>
            <h1 class="h3 mb-0">${not empty dv ? 'Cập nhật dịch vụ' : 'Tạo dịch vụ mới'}</h1></div>
        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/quan-ly-dich-vu/view"><i class="fa-solid fa-arrow-left"></i> Quay lại danh sách</a>
    </div>
    <c:if test="${not empty errorMessage}"><div class="alert alert-danger"><c:out value="${errorMessage}"/></div></c:if>
    <section class="card border-0 shadow-sm rounded-4">
        <div class="card-header bg-light border-bottom py-3 px-4"><h2 class="h5 mb-0"><i class="fa-solid fa-concierge-bell text-success me-2"></i>Thông tin dịch vụ</h2></div>
        <div class="card-body p-4">
            <form method="post" action="${pageContext.request.contextPath}/quan-ly-dich-vu/${not empty dv ? 'update' : 'add'}" class="row g-4">
                <c:if test="${not empty dv}"><input type="hidden" name="id" value="${dv.id_dich_vu}"></c:if>
                <div class="col-md-6"><label class="form-label fw-semibold">Tên dịch vụ <span class="text-danger">*</span></label><input class="form-control" name="ten_dich_vu" id="serviceName" value="${dv.ten_dich_vu}" maxlength="150" placeholder="Ví dụ: Dọn phòng" required></div>
                <div class="col-md-6"><label class="form-label fw-semibold">Mã dịch vụ</label><input class="form-control bg-light" id="serviceCode" value="${dv.ma_dich_vu}" readonly></div>
                <div class="col-md-6"><label class="form-label fw-semibold">Danh mục <span class="text-danger">*</span></label><select class="form-select" name="danh_muc" required><option value="">-- Chọn danh mục --</option><c:forEach var="category" items="${['Ẩm thực','Tiện ích','Thư giãn','Tham quan','Di chuyển','Khác']}"><option value="${category}" ${dv.danh_muc eq category ? 'selected' : ''}>${category}</option></c:forEach><c:if test="${not empty dv.danh_muc and dv.danh_muc ne 'Ẩm thực' and dv.danh_muc ne 'Tiện ích' and dv.danh_muc ne 'Thư giãn' and dv.danh_muc ne 'Tham quan' and dv.danh_muc ne 'Di chuyển' and dv.danh_muc ne 'Khác'}"><option value="${dv.danh_muc}" selected>${dv.danh_muc}</option></c:if></select></div>
                <div class="col-md-6"><label class="form-label fw-semibold">Đơn vị tính <span class="text-danger">*</span></label><select class="form-select" name="don_vi_tinh" required><option value="">-- Chọn đơn vị --</option><c:forEach var="unit" items="${['Lần','Suất','Kg','Vé','Đêm','Giờ','Chai','Set']}"><option value="${unit}" ${dv.don_vi_tinh eq unit ? 'selected' : ''}>${unit}</option></c:forEach><c:if test="${not empty dv.don_vi_tinh and dv.don_vi_tinh ne 'Lần' and dv.don_vi_tinh ne 'Suất' and dv.don_vi_tinh ne 'Kg' and dv.don_vi_tinh ne 'Vé' and dv.don_vi_tinh ne 'Đêm' and dv.don_vi_tinh ne 'Giờ' and dv.don_vi_tinh ne 'Chai' and dv.don_vi_tinh ne 'Set'}"><option value="${dv.don_vi_tinh}" selected>${dv.don_vi_tinh}</option></c:if></select></div>
                <div class="col-md-6"><label class="form-label fw-semibold">Đơn giá (VNĐ) <span class="text-danger">*</span></label><input class="form-control" type="number" name="don_gia" min="0" step="1000" value="${dv.don_gia}" placeholder="Nhập đơn giá" required></div>
                <c:if test="${not empty dv}"><div class="col-md-6"><label class="form-label fw-semibold">Trạng thái</label><select class="form-select" name="trang_thai"><option value="HOAT_DONG" ${dv.trang_thai eq 'HOAT_DONG' or dv.trang_thai eq 'Hoạt động' ? 'selected' : ''}>Đang cung cấp</option><option value="NGUNG" ${dv.trang_thai eq 'NGUNG' or dv.trang_thai eq 'Ngưng' ? 'selected' : ''}>Ngừng cung cấp</option></select></div></c:if>
                <div class="col-12 d-flex justify-content-end gap-2 border-top pt-3"><a class="btn btn-light" href="${pageContext.request.contextPath}/quan-ly-dich-vu/view">Hủy</a><button class="btn btn-primary" type="submit"><i class="fa-solid fa-floppy-disk me-1"></i>${not empty dv ? 'Lưu thay đổi' : 'Tạo dịch vụ'}</button></div>
            </form>
        </div>
    </section>
</main>
<script>
(() => {
    const name = document.getElementById('serviceName');
    const code = document.getElementById('serviceCode');
    if (!name || !code) return;
    const generate = value => {
        const normalized = value.normalize('NFD').replace(/[\u0300-\u036f]/g, '').replace(/đ/gi, 'd');
        const suffix = normalized.trim().replace(/[^a-zA-Z0-9]+/g, '_').replace(/^_+|_+$/g, '').toUpperCase();
        code.value = suffix ? 'DV_' + suffix : '';
    };
    name.addEventListener('input', () => generate(name.value));
    generate(name.value);
})();
</script>
<%@ include file="/layout/footer.jspf" %>

