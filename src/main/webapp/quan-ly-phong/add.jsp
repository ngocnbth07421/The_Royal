<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="tieuDe" value="Tạo phòng mới"/>
<c:set var="menu" value="phong"/>
<c:set var="useBootstrap" value="true"/>
<%@ include file="/layout/header.jspf" %>

<main class="container py-3" style="max-width:1200px">
    <div class="page-heading mb-3">
        <div>
            <div class="eyebrow">VẬN HÀNH KHÁCH SẠN</div>
            <h1>Tạo phòng mới</h1>
            <p>Khai báo thông tin phòng, kiểm tra mã phòng và xem trước ảnh trước khi lưu.</p>
        </div>
        <a class="btn btn-ghost" href="${pageContext.request.contextPath}/quan-ly-phong/view"><i class="bx bx-arrow-back"></i> Quay lại danh sách</a>
    </div>

    <c:if test="${not empty loi}"><div class="alert alert-danger" role="alert"><c:out value="${loi}"/></div></c:if>

    <section class="panel">
        <div class="panel-head">
            <div><h3><i class="bx bx-plus-circle"></i> Thêm phòng mới vào hệ thống</h3><p class="panel-sub">Trường có dấu * cần được nhập đầy đủ.</p></div>
        </div>
        <form id="roomCreateForm" class="room-create-form" action="${pageContext.request.contextPath}/quan-ly-phong/add" method="post">
            <div class="row g-3">
                <div class="col-md-6 col-xl-4">
                    <label class="form-label fw-semibold" for="maPhong">Mã phòng <span class="text-danger">*</span></label>
                    <input id="maPhong" name="maPhong" class="form-control" maxlength="10" required autocomplete="off" placeholder="Ví dụ: C0101, W0205" value="<c:out value='${param.maPhong}'/>" aria-describedby="maPhongStatus">
                    <div class="form-text" id="maPhongStatus" aria-live="polite">Nhập mã phòng để kiểm tra mã đã được sử dụng chưa.</div>
                </div>
                <div class="col-md-6 col-xl-4">
                    <label class="form-label fw-semibold" for="idTang">Tòa nhà và tầng <span class="text-danger">*</span></label>
                    <select id="idTang" name="idTang" class="form-select" required>
                        <c:forEach items="${listTang}" var="tang">
                            <c:set var="tNha" value="${mapToaNha[tang.idToaNha]}"/>
                            <option value="${tang.idTang}" ${param.idTang eq tang.idTang ? 'selected' : ''}>Tòa <c:out value="${tNha != null ? tNha.ten : 'Chung'}"/> — Tầng <c:out value="${tang.soTang}"/></option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-6 col-xl-4">
                    <label class="form-label fw-semibold" for="idLoaiPhong">Hạng và loại phòng <span class="text-danger">*</span></label>
                    <select id="idLoaiPhong" name="idLoaiPhong" class="form-select" required>
                        <c:forEach items="${listLoaiPhong}" var="lp">
                            <option value="${lp.idLoaiPhong}" ${param.idLoaiPhong eq lp.idLoaiPhong ? 'selected' : ''}><c:out value="${lp.ten}"/> (<fmt:formatNumber value="${lp.giaMoiDem}" groupingUsed="true"/> ₫/đêm)</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-6 col-xl-4">
                    <label class="form-label fw-semibold" for="ghiChu">Tầm nhìn <span class="text-danger">*</span></label>
                    <select id="ghiChu" name="ghiChu" class="form-select" required>
                        <option value="Ocean View" ${empty param.ghiChu or param.ghiChu eq 'Ocean View' ? 'selected' : ''}>🌊 Hướng biển</option>
                        <option value="City View" ${param.ghiChu eq 'City View' ? 'selected' : ''}>🏙️ Hướng thành phố</option>
                        <option value="Mountain View" ${param.ghiChu eq 'Mountain View' ? 'selected' : ''}>⛰️ Hướng núi</option>
                    </select>
                </div>
                <div class="col-md-6 col-xl-4">
                    <label class="form-label fw-semibold" for="trangThai">Trạng thái ban đầu</label>
                    <select id="trangThai" name="trangThai" class="form-select">
                        <option value="SAN_SANG" ${empty param.trangThai or param.trangThai eq 'SAN_SANG' ? 'selected' : ''}>Sẵn sàng đón khách</option>
                        <option value="GIU_CHO" ${param.trangThai eq 'GIU_CHO' ? 'selected' : ''}>Giữ chỗ</option>
                        <option value="DANG_O" ${param.trangThai eq 'DANG_O' ? 'selected' : ''}>Khách đang lưu trú</option>
                        <option value="CAN_DON" ${param.trangThai eq 'CAN_DON' ? 'selected' : ''}>Chờ dọn phòng</option>
                        <option value="BAO_TRI" ${param.trangThai eq 'BAO_TRI' ? 'selected' : ''}>Bảo trì</option>
                    </select>
                </div>
                <div class="col-md-6 col-xl-4">
                    <label class="form-label fw-semibold" for="hinhAnhPhong">Đường dẫn ảnh phòng</label>
                    <input id="hinhAnhPhong" name="hinhAnhPhong" class="form-control" type="text" value="<c:out value='${param.hinhAnhPhong}'/>" placeholder="Dán URL ảnh hoặc nhập đường dẫn ảnh">
                    <div class="form-text">Có thể dùng URL bắt đầu bằng https:// hoặc đường dẫn ảnh trong ứng dụng.</div>
                </div>
                <div class="col-12">
                    <div class="border rounded-3 p-3 bg-light d-flex align-items-center gap-3 flex-wrap">
                        <img id="roomImagePreview" hidden alt="Xem trước ảnh phòng" style="width:180px;height:120px;object-fit:cover;border-radius:10px;border:1px solid #dce5df;background:#fff">
                        <span id="roomImageStatus" class="text-muted" aria-live="polite">Ảnh xem trước sẽ cập nhật khi nhập đường dẫn.</span>
                    </div>
                </div>
            </div>
            <div class="d-flex justify-content-end gap-2 mt-4">
                <button type="reset" class="btn btn-ghost"><i class="bx bx-reset"></i> Nhập lại</button>
                <button id="saveRoomButton" type="submit" class="btn btn-primary"><i class="bx bx-check"></i> Lưu phòng mới</button>
            </div>
        </form>
    </section>
</main>

<script>
(() => {
    const context = '${pageContext.request.contextPath}';
    const code = document.getElementById('maPhong');
    const codeStatus = document.getElementById('maPhongStatus');
    const imagePath = document.getElementById('hinhAnhPhong');
    const image = document.getElementById('roomImagePreview');
    const imageStatus = document.getElementById('roomImageStatus');
    let checkTimer;
    let requestVersion = 0;

    code.addEventListener('input', () => {
        clearTimeout(checkTimer);
        const version = ++requestVersion;
        const value = code.value.trim();
        codeStatus.textContent = value ? 'Đang kiểm tra mã phòng…' : 'Nhập mã phòng để kiểm tra mã đã được sử dụng chưa.';
        codeStatus.className = 'form-text text-muted';
        if (!value) return;
        checkTimer = setTimeout(async () => {
            try {
                const response = await fetch(context + '/quan-ly-phong/check-ma-phong?maPhong=' + encodeURIComponent(value), {headers:{'Accept':'application/json'}});
                if (!response.ok) throw new Error('Không kiểm tra được mã phòng.');
                const result = await response.json();
                if (version !== requestVersion) return;
                if (result.exists) {
                    codeStatus.textContent = 'Mã phòng này đã tồn tại. Vui lòng nhập mã khác.';
                    codeStatus.className = 'form-text text-danger';
                } else {
                    codeStatus.textContent = 'Mã phòng còn có thể sử dụng.';
                    codeStatus.className = 'form-text text-success';
                }
            } catch (_) {
                if (version !== requestVersion) return;
                codeStatus.textContent = 'Chưa kiểm tra được ngay; hệ thống vẫn sẽ kiểm tra lại khi lưu.';
                codeStatus.className = 'form-text text-muted';
            }
        }, 300);
    });

    function updatePreview() {
        const value = imagePath.value.trim();
        if (!value) {
            image.hidden = true;
            image.removeAttribute('src');
            imageStatus.textContent = 'Nhập đường dẫn để xem trước ảnh.';
            return;
        }
        const src = /^https?:/i.test(value) ? value : context + '/' + value.replace(/^\/+/, '');
        imageStatus.textContent = 'Đang tải ảnh xem trước…';
        image.src = src;
    }
    imagePath.addEventListener('input', updatePreview);
    image.addEventListener('load', () => { image.hidden = false; imageStatus.textContent = 'Ảnh xem trước đã được tải.'; });
    image.addEventListener('error', () => { image.hidden = true; imageStatus.textContent = 'Không tải được ảnh. Kiểm tra lại URL hoặc đường dẫn.'; });
    updatePreview();
})();
</script>
<style>
    .room-create-form .form-label { display:block; min-height:24px; margin-bottom:7px; }
    .room-create-form .form-control, .room-create-form .form-select { box-sizing:border-box; width:100%; height:46px; border-radius:10px; }
    .room-create-form .form-text { min-height:18px; }
    .room-create-form .btn { min-height:44px; padding-inline:18px; }
    @media (max-width:767px) { .room-create-form .form-label { min-height:0; } }
</style>
<%@ include file="/layout/footer.jspf" %>
