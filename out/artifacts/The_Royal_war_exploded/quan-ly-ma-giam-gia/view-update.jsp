<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="useBootstrap" value="true" scope="request"/>
<c:set var="tieuDe" value="Khuyến mãi &amp; Ưu đãi" scope="request"/>
<c:set var="menu" value="ma-giam-gia" scope="request"/>
<%@ include file="/layout/header.jspf" %>
<div class="container-fluid legacy-page py-3">
<div class="container py-2">
    <div class="card shadow-sm mx-auto" style="max-width: 800px;">
        <div class="card-header bg-warning text-dark">
            <h5 class="mb-0"><i class="fa-solid fa-pen-to-square"></i> ${not empty mggSua ? 'Cập nhật mã giảm giá' : 'Thêm mã giảm giá'}</h5>
        </div>
        <div class="card-body">
            <form action="${pageContext.request.contextPath}/ma-giam-gia" method="POST">
                <input type="hidden" name="action" value="luu">
                <c:if test="${not empty mggSua}"><input type="hidden" name="id" value="${mggSua.id}"></c:if>
                <div class="row">
                    <div class="col-md-6 mb-3">
                        <label class="form-label fw-bold">Mã giảm giá <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" name="maGiamGia" value="<c:out value='${mggSua.maGiamGia}'/>" required style="text-transform: uppercase;">
                    </div>
                    <div class="col-md-6 mb-3">
                        <label class="form-label fw-bold">Loại giảm giá <span class="text-danger">*</span></label>
                        <select class="form-select" name="loaiGiamGia" required>
                            <option value="Phần trăm" ${mggSua.loaiGiamGia == 'Phần trăm' ? 'selected' : ''}>Phần trăm (%)</option>
                            <option value="Số tiền" ${mggSua.loaiGiamGia == 'Số tiền' ? 'selected' : ''}>Số tiền (VNĐ)</option>
                        </select>
                    </div>
                </div>
                <div class="row">
                    <div class="col-md-4 mb-3"><label class="form-label fw-bold">Hạng thành viên áp dụng <span class="text-danger">*</span></label><select class="form-select" name="idHangThanhVien" required><option value="">-- Chọn hạng --</option><c:forEach var="hang" items="${dsHangThanhVien}"><option value="${hang.idHangThanhVien}" ${mggSua.hangThanhVien.idHangThanhVien == hang.idHangThanhVien ? 'selected' : ''}>${hang.tenHangThanhVien}</option></c:forEach></select></div>
                    <div class="col-md-4 mb-3 d-flex align-items-end"><div class="form-check mb-2"><input class="form-check-input" type="checkbox" name="yeuCauTaiKhoanMoi" id="yeuCauTaiKhoanMoi" ${mggSua.yeuCauTaiKhoanMoi ? 'checked' : ''}><label class="form-check-label" for="yeuCauTaiKhoanMoi">Tài khoản tạo trong 30 ngày</label></div></div>
                    <div class="col-md-4 mb-3 d-flex align-items-end"><div class="form-check mb-2"><input class="form-check-input" type="checkbox" name="chiDanhChoKhachDuocCap" id="chiDanhChoKhachDuocCap" ${mggSua.chiDanhChoKhachDuocCap ? 'checked' : ''}><label class="form-check-label" for="chiDanhChoKhachDuocCap">Chỉ khách được admin cấp</label></div></div>
                </div>
                <div class="row">
                    <div class="col-md-6 mb-3">
                        <label class="form-label fw-bold">Giá trị <span class="text-danger">*</span></label>
                        <input type="number" min="0.01" step="0.01" class="form-control" name="giaTri" value="${mggSua.giaTri}" required>
                    </div>
                    <div class="col-md-6 mb-3">
                        <label class="form-label fw-bold">Trạng thái</label>
                        <select class="form-select" name="trangThai">
                            <option value="Hoạt động" ${mggSua.trangThai == 'Hoạt động' ? 'selected' : ''}>Hoạt động</option>
                            <option value="Ngưng" ${mggSua.trangThai == 'Ngưng' ? 'selected' : ''}>Ngưng</option>
                        </select>
                    </div>
                </div>
                <div class="row">
                    <div class="col-md-4 mb-3">
                        <label class="form-label fw-bold">Bắt đầu lúc <span class="text-danger">*</span></label>
                        <input type="datetime-local" class="form-control" name="batDauLuc" value="${mggSua.batDauLuc}" required>
                    </div>
                    <div class="col-md-4 mb-3">
                        <label class="form-label fw-bold">Kết thúc lúc <span class="text-danger">*</span></label>
                        <input type="datetime-local" class="form-control" name="ketThucLuc" value="${mggSua.ketThucLuc}" required>
                    </div>
                    <div class="col-md-4 mb-3">
                        <label class="form-label fw-bold">Số lượt còn dùng</label>
                        <input type="number" min="0" class="form-control" name="soLuotDaDung" value="${not empty mggSua ? mggSua.soLuotDaDung : 0}">
                    </div>
                </div>
                <div class="text-end">
                    <a href="${pageContext.request.contextPath}/ma-giam-gia" class="btn btn-secondary me-2">Hủy</a>
                    <button type="submit" class="btn btn-success"><i class="fa-solid fa-floppy-disk"></i> Lưu thay đổi</button>
                </div>
            </form>
        </div>
    </div>
</div>
</div>
<%@ include file="/layout/footer.jspf" %>
