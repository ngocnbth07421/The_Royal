
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="tieuDe" value="Quản lý dịch vụ"/>
<c:set var="menu" value="dich-vu"/>
<c:set var="useBootstrap" value="true"/>
<%@ include file="/layout/header.jspf" %>
<div class="container-fluid legacy-page py-3">

    <!-- THONG BAO LOI -->
    <c:if test="${not empty errorMessage}">

        <div class="alert alert-danger alert-dismissible fade show">

            <i class="fa-solid fa-circle-exclamation"></i>
                ${errorMessage}

            <button type="button"
                    class="btn-close"
                    data-bs-dismiss="alert">
            </button>

        </div>

    </c:if>


    <div class="d-flex justify-content-end gap-2 mb-3">
        <a class="btn ${serviceTab ne 'usage' ? 'btn-primary' : 'btn-outline-primary'}"
           href="${pageContext.request.contextPath}/quan-ly-dich-vu/view?tab=catalog">
            <i class="fa-solid fa-list"></i> Danh mục dịch vụ
        </a>
        <a class="btn ${serviceTab eq 'usage' ? 'btn-success' : 'btn-outline-success'}"
           href="${pageContext.request.contextPath}/quan-ly-dich-vu/view?tab=usage">
            <i class="fa-solid fa-clipboard-list"></i> Sử dụng dịch vụ
        </a>
    </div>

    <c:if test="${serviceTab ne 'usage'}">
    <!-- ================================================== -->
    <!-- PHAN 1: QUAN LY DICH VU -->
    <!-- ================================================== -->

    <div class="card shadow-sm mb-4">

        <div class="card-header bg-primary text-white">

            <h5 class="mb-0">
                <i class="fa-solid fa-concierge-bell"></i>
                1. QUẢN LÝ DỊCH VỤ
            </h5>

        </div>

        <div class="card-body">

            <c:set var="serviceAction"
                   value="${pageContext.request.contextPath}/quan-ly-dich-vu/add"/>

            <c:if test="${not empty dv}">
                <c:set var="serviceAction"
                       value="${pageContext.request.contextPath}/quan-ly-dich-vu/update"/>
            </c:if>

            <!-- FORM DICH VU -->

            <form action="${serviceAction}" method="POST">

                <c:if test="${not empty dv}">
                    <input type="hidden"
                           name="id"
                           value="${dv.id_dich_vu}">
                </c:if>

                <h6 class="fw-bold text-primary mb-3">

                    <i class="fa-solid fa-pen-to-square"></i>

                    ${not empty dv ? "Cập nhật dịch vụ" : "Thêm dịch vụ mới"}

                </h6>

                <div class="row">

                    <div class="col-md-4 mb-3">

                        <label class="form-label fw-bold">
                            Mã dịch vụ
                        </label>

                        <input type="text"
                               class="form-control"
                               name="ma_dich_vu"
                               value="${dv.ma_dich_vu}"
                               placeholder="VD: DV001"
                               required>

                    </div>

                    <div class="col-md-4 mb-3">

                        <label class="form-label fw-bold">
                            Tên dịch vụ
                        </label>

                        <input type="text"
                               class="form-control"
                               name="ten_dich_vu"
                               value="${dv.ten_dich_vu}"
                               placeholder="VD: Giặt ủi"
                               required>

                    </div>

                    <div class="col-md-4 mb-3">

                        <label class="form-label fw-bold">
                            Danh mục
                        </label>

                        <select class="form-select" name="danh_muc" required>
                            <option value="">-- Chọn danh mục --</option>
                            <c:forEach var="category" items="${['Ẩm thực','Tiện ích','Thư giãn','Tham quan','Di chuyển','Khác']}">
                                <option value="${category}" ${dv.danh_muc eq category ? 'selected' : ''}>${category}</option>
                            </c:forEach>
                            <c:if test="${not empty dv.danh_muc and dv.danh_muc ne 'Ẩm thực' and dv.danh_muc ne 'Tiện ích' and dv.danh_muc ne 'Thư giãn' and dv.danh_muc ne 'Tham quan' and dv.danh_muc ne 'Di chuyển' and dv.danh_muc ne 'Khác'}">
                                <option value="${dv.danh_muc}" selected>${dv.danh_muc}</option>
                            </c:if>
                        </select>

                    </div>

                </div>

                <div class="row">

                    <div class="col-md-4 mb-3">

                        <label class="form-label fw-bold">
                            Đơn vị tính
                        </label>

                        <select class="form-select" name="don_vi_tinh" required>
                            <option value="">-- Chọn đơn vị --</option>
                            <c:forEach var="unit" items="${['Lần','Suất','Kg','Vé','Đêm','Giờ','Chai','Set']}">
                                <option value="${unit}" ${dv.don_vi_tinh eq unit ? 'selected' : ''}>${unit}</option>
                            </c:forEach>
                            <c:if test="${not empty dv.don_vi_tinh and dv.don_vi_tinh ne 'Lần' and dv.don_vi_tinh ne 'Suất' and dv.don_vi_tinh ne 'Kg' and dv.don_vi_tinh ne 'Vé' and dv.don_vi_tinh ne 'Đêm' and dv.don_vi_tinh ne 'Giờ' and dv.don_vi_tinh ne 'Chai' and dv.don_vi_tinh ne 'Set'}">
                                <option value="${dv.don_vi_tinh}" selected>${dv.don_vi_tinh}</option>
                            </c:if>
                        </select>

                    </div>

                    <div class="col-md-4 mb-3">

                        <label class="form-label fw-bold">
                            Đơn giá (VNĐ)
                        </label>

                        <select class="form-select mb-2" id="servicePricePreset">
                            <option value="">${not empty dv ? 'Nhập đơn giá khác…' : '-- Chọn đơn giá --'}</option>
                            <c:forEach var="price" begin="1" end="40">
                                <option value="${price * 50000}"><fmt:formatNumber value="${price * 50000}" type="number"/> đ</option>
                            </c:forEach>
                        </select>
                        <input type="number"
                               min="0"
                               step="1"
                               class="form-control"
                               name="don_gia"
                               id="servicePrice"
                               value="${dv.don_gia}"
                               placeholder="Nhập số tiền tùy chỉnh"
                               required>

                    </div>

                    <div class="col-md-4 mb-3">

                        <label class="form-label fw-bold">
                            Trạng thái
                        </label>

                        <select class="form-select"
                                name="trang_thai"
                                required>

                            <option value="HOAT_DONG"
                            ${dv.trang_thai == 'HOAT_DONG' ? 'selected' : ''}>
                                Hoạt động
                            </option>

                            <option value="NGUNG"
                            ${dv.trang_thai == 'NGUNG' ? 'selected' : ''}>
                                Ngừng hoạt động
                            </option>

                        </select>

                    </div>

                </div>

                <div class="text-end">

                    <c:if test="${not empty dv}">

                        <a href="${pageContext.request.contextPath}/quan-ly-dich-vu/view?tab=catalog"
                           class="btn btn-secondary me-2">

                            <i class="fa-solid fa-xmark"></i>
                            Hủy sửa

                        </a>

                    </c:if>

                    <button type="submit" class="btn btn-success">

                        <i class="fa-solid fa-floppy-disk"></i>

                        ${not empty dv ? "Cập nhật dịch vụ" : "Thêm dịch vụ"}

                    </button>

                </div>

            </form>

            <hr class="my-4">

            <!-- BANG DICH VU -->

            <div class="d-flex justify-content-between align-items-center mb-3">

                <h6 class="fw-bold mb-0">

                    <i class="fa-solid fa-list text-primary"></i>
                    Danh sách dịch vụ

                </h6>

                <span class="badge bg-primary">
                    ${listDichVu.size()} dịch vụ
                </span>

            </div>

            <div class="table-responsive">

                <table class="table table-bordered table-striped table-hover align-middle text-center">

                    <thead class="table-dark">

                    <tr>
                        <th>ID</th>
                        <th>Mã DV</th>
                        <th>Tên dịch vụ</th>
                        <th>Danh mục</th>
                        <th>Đơn vị</th>
                        <th>Đơn giá</th>
                        <th>Trạng thái</th>
                        <th>Thao tác</th>
                    </tr>

                    </thead>

                    <tbody>

                    <c:forEach var="item" items="${listDichVu}">

                        <tr>

                            <td>${item.id_dich_vu}</td>

                            <td class="fw-bold">
                                    ${item.ma_dich_vu}
                            </td>

                            <td>
                                    ${item.ten_dich_vu}
                            </td>

                            <td>
                                    ${item.danh_muc}
                            </td>

                            <td>
                                    ${item.don_vi_tinh}
                            </td>

                            <td class="text-danger fw-bold">

                                <fmt:formatNumber
                                        value="${item.don_gia}"
                                        type="number"/> đ

                            </td>

                            <td>

                                <c:choose>

                                    <c:when test="${item.trang_thai == 'HOAT_DONG' || item.trang_thai == 'Hoạt động'}">

                                        <span class="badge bg-success">
                                            Hoạt động
                                        </span>

                                    </c:when>

                                    <c:otherwise>

                                        <span class="badge bg-danger">
                                            Ngừng hoạt động
                                        </span>

                                    </c:otherwise>

                                </c:choose>

                            </td>

                            <td>

                                <a href="${pageContext.request.contextPath}/quan-ly-dich-vu/view-update?id=${item.id_dich_vu}"
                                   class="btn btn-warning btn-sm"
                                   title="Sửa">

                                    <i class="fa-solid fa-pen"></i>

                                </a>

                                <a href="${pageContext.request.contextPath}/quan-ly-dich-vu/delete?id=${item.id_dich_vu}"
                                   class="btn btn-danger btn-sm"
                                   onclick="return confirm('Bạn có chắc muốn xóa dịch vụ này?')"
                                   title="Xóa">

                                    <i class="fa-solid fa-trash"></i>

                                </a>

                            </td>

                        </tr>

                    </c:forEach>

                    <c:if test="${empty listDichVu}">

                        <tr>
                            <td colspan="8" class="text-muted">
                                Chưa có dữ liệu dịch vụ.
                            </td>
                        </tr>

                    </c:if>

                    </tbody>

                </table>

            </div>

        </div>

    </div>


    </c:if>

    <script>
        (function () {
            const preset = document.getElementById('servicePricePreset');
            const price = document.getElementById('servicePrice');
            if (!preset || !price) return;
            preset.addEventListener('change', function () {
                if (this.value) price.value = this.value;
                else if (!price.value) price.focus();
            });
            if (price.value) {
                const matching = Array.from(preset.options).find(option => option.value === price.value);
                if (matching) preset.value = matching.value;
            }
        })();
    </script>

    <c:if test="${serviceTab eq 'usage'}">
    <!-- ================================================== -->
    <!-- PHAN 2: SU DUNG DICH VU -->
    <!-- ================================================== -->

    <div class="card shadow-sm mb-4">

        <div class="card-header bg-success text-white">

            <h5 class="mb-0">

                <i class="fa-solid fa-clipboard-list"></i>
                2. QUẢN LÝ SỬ DỤNG DỊCH VỤ

            </h5>

        </div>

        <div class="card-body">

            <c:set var="usageAction"
                   value="${pageContext.request.contextPath}/quan-ly-dich-vu/sddv-add"/>

            <c:if test="${not empty sddv}">
                <c:set var="usageAction"
                       value="${pageContext.request.contextPath}/quan-ly-dich-vu/sddv-update"/>
            </c:if>

            <!-- FORM SU DUNG DICH VU -->

            <form action="${usageAction}" method="POST">

                <c:if test="${not empty sddv}">

                    <input type="hidden"
                           name="id"
                           value="${sddv.id_su_dung_dich_vu}">

                </c:if>

                <h6 class="fw-bold text-success mb-3">

                    <i class="fa-solid fa-pen-to-square"></i>

                    ${not empty sddv ? "Cập nhật sử dụng dịch vụ" : "Thêm lượt sử dụng dịch vụ"}

                </h6>

                <div class="row">

                    <div class="col-md-4 mb-3">

                        <label class="form-label fw-bold">
                            ID đặt phòng
                        </label>

                        <select class="form-select" name="id_dat_phong_chi_tiet" required>
                            <option value="">-- Chọn mã đặt phòng / phòng --</option>
                            <c:forEach var="bookingRoom" items="${listBookingRooms}">
                                <option value="${bookingRoom.id}" ${sddv.id_dat_phong eq bookingRoom.id ? 'selected' : ''}>
                                    ${bookingRoom.datPhong.maDatPhong} · ${bookingRoom.phong.maPhong} · ${bookingRoom.datPhong.khachHang.hoTen}
                                </option>
                            </c:forEach>
                        </select>

                    </div>

                    <div class="col-md-4 mb-3">

                        <label class="form-label fw-bold">
                            Chọn dịch vụ
                        </label>

                        <select class="form-select"
                                name="id_dich_vu"
                                required>

                            <option value="">
                                -- Chọn dịch vụ --
                            </option>

                            <c:forEach var="dvItem" items="${listDichVu}">

                                <option value="${dvItem.id_dich_vu}"
                                    data-price="${dvItem.don_gia}"
                                    ${sddv.id_dich_vu == dvItem.id_dich_vu ? 'selected' : ''}>

                                        ${dvItem.ma_dich_vu}
                                    -
                                        ${dvItem.ten_dich_vu}

                                </option>

                            </c:forEach>

                        </select>

                    </div>

                    <div class="col-md-4 mb-3">

                        <label class="form-label fw-bold">
                            Số lượng
                        </label>

                        <input type="number"
                               min="1"
                               step="0.01"
                               class="form-control"
                               name="so_luong"
                               value="${not empty sddv ? sddv.so_luong : 1}"
                               required>

                    </div>

                </div>

                <div class="row">

                    <div class="col-md-4 mb-3">

                        <label class="form-label fw-bold">
                            Thành tiền (VNĐ)
                        </label>

                        <input type="number"
                               min="0"
                               step="1"
                               class="form-control"
                               name="thanh_tien"
                               value="${sddv.thanh_tien}"
                               id="serviceSubtotal"
                               readonly
                               required>

                    </div>

                    <div class="col-md-4 mb-3">

                        <label class="form-label fw-bold">
                            Tiền giảm giá (VNĐ)
                        </label>

                        <select class="form-select" name="id_ma_giam_gia" id="serviceCoupon">
                            <option value="0" data-kind="none" data-value="0">Không áp dụng mã giảm giá</option>
                            <c:forEach var="coupon" items="${listServiceCoupons}">
                                <option value="${coupon.id}" data-kind="${coupon.loaiGiamGia}" data-value="${coupon.giaTri}">
                                    ${coupon.maGiamGia} · ${coupon.loaiGiamGia} ${coupon.giaTri} · còn ${coupon.soLuotConDung} lượt
                                </option>
                            </c:forEach>
                        </select>
                        <input type="hidden" name="tien_giam_gia" id="serviceDiscount" value="0">

                    </div>

                    <div class="col-md-4 mb-3">

                        <label class="form-label fw-bold">
                            Thời gian sử dụng
                        </label>

                        <input type="datetime-local"
                               class="form-control"
                               name="thoi_gian_su_dung"
                               value="${sddv.thoi_gian_su_dung}">

                    </div>

                </div>

                <div class="text-end">

                    <c:if test="${not empty sddv}">

                        <a href="${pageContext.request.contextPath}/quan-ly-dich-vu/view?tab=usage"
                           class="btn btn-secondary me-2">

                            <i class="fa-solid fa-xmark"></i>
                            Hủy sửa

                        </a>

                    </c:if>

                    <button type="submit" class="btn btn-success">

                        <i class="fa-solid fa-floppy-disk"></i>

                        ${not empty sddv ? "Cập nhật sử dụng dịch vụ" : "Thêm sử dụng dịch vụ"}

                    </button>

                </div>

            </form>

            <hr class="my-4">

            <!-- BANG SU DUNG DICH VU -->

            <div class="d-flex justify-content-between align-items-center mb-3">

                <h6 class="fw-bold mb-0">

                    <i class="fa-solid fa-table-list text-success"></i>
                    Danh sách sử dụng dịch vụ

                </h6>

                <span class="badge bg-success">
                    ${listSuDungDichVu.size()} lượt sử dụng
                </span>

            </div>

            <div class="table-responsive">

                <table class="table table-bordered table-striped table-hover align-middle text-center">

                    <thead class="table-dark">

                    <tr>
                        <th>ID</th>
                        <th>ID đặt phòng</th>
                        <th>Mã dịch vụ</th>
                        <th>Tên dịch vụ</th>
                        <th>Số lượng</th>
                        <th>Thành tiền</th>
                        <th>Giảm giá</th>
                        <th>Thời gian sử dụng</th>
                        <th>Trạng thái</th>
                        <th>Thao tác</th>
                    </tr>

                    </thead>

                    <tbody>

                    <c:forEach var="item" items="${listSuDungDichVu}">

                        <tr>

                            <td>
                                    ${item.id_su_dung_dich_vu}
                            </td>

                            <td>
                                    ${item.id_dat_phong}
                            </td>

                            <!-- NOI ID DICH VU VOI BANG DICH VU -->

                            <td>

                                <c:forEach var="dvItem" items="${listDichVu}">

                                    <c:if test="${dvItem.id_dich_vu == item.id_dich_vu}">

                                        ${dvItem.ma_dich_vu}

                                    </c:if>

                                </c:forEach>

                            </td>

                            <td class="fw-bold">

                                <c:forEach var="dvItem" items="${listDichVu}">

                                    <c:if test="${dvItem.id_dich_vu == item.id_dich_vu}">

                                        ${dvItem.ten_dich_vu}

                                    </c:if>

                                </c:forEach>

                            </td>

                            <td>
                                    ${item.so_luong}
                            </td>

                            <td class="text-danger fw-bold">

                                <fmt:formatNumber
                                        value="${item.thanh_tien}"
                                        type="number"/> đ

                            </td>

                            <td>

                                <fmt:formatNumber
                                        value="${item.tien_giam_gia}"
                                        type="number"/> đ

                            </td>

                            <td>
                                    ${item.thoi_gian_su_dung}
                            </td>

                            <td><span class="badge ${item.trang_thai eq 'DA_HOAN_THANH' ? 'bg-success' : 'bg-warning text-dark'}"><c:choose><c:when test="${item.trang_thai eq 'DA_HOAN_THANH'}">Đã sử dụng xong</c:when><c:otherwise>Đang chờ dọn phòng</c:otherwise></c:choose></span></td>

                            <td>

                                <a href="${pageContext.request.contextPath}/quan-ly-dich-vu/sddv-view-update?id=${item.id_su_dung_dich_vu}"
                                   class="btn btn-warning btn-sm"
                                   title="Sửa">

                                    <i class="fa-solid fa-pen"></i>

                                </a>

                                <a href="${pageContext.request.contextPath}/quan-ly-dich-vu/sddv-delete?id=${item.id_su_dung_dich_vu}"
                                   class="btn btn-danger btn-sm"
                                   onclick="return confirm('Bạn có chắc muốn xóa lượt sử dụng này?')"
                                   title="Xóa">

                                    <i class="fa-solid fa-trash"></i>

                                </a>

                            </td>

                        </tr>

                    </c:forEach>

                    <c:if test="${empty listSuDungDichVu}">

                        <tr>

                            <td colspan="10" class="text-muted">

                                Chưa có dữ liệu sử dụng dịch vụ.

                            </td>

                        </tr>

                    </c:if>

                    </tbody>

                </table>

            </div>

        </div>

    </div>
    </c:if>

    <script>
        (function () {
            const service = document.querySelector('select[name="id_dich_vu"]');
            const quantity = document.querySelector('input[name="so_luong"]');
            const subtotal = document.getElementById('serviceSubtotal');
            const coupon = document.getElementById('serviceCoupon');
            const discount = document.getElementById('serviceDiscount');
            if (!service || !quantity || !subtotal || !coupon || !discount) return;
            function recalculate() {
                const option = service.options[service.selectedIndex];
                const unitPrice = Number(option && option.dataset.price || 0);
                const amount = unitPrice * Math.max(1, Number(quantity.value || 1));
                subtotal.value = amount;
                const selectedCoupon = coupon.options[coupon.selectedIndex];
                const kind = (selectedCoupon.dataset.kind || '').toLowerCase();
                const value = Number(selectedCoupon.dataset.value || 0);
                let amountOff = kind.includes('phan_tram') || kind.includes('phần trăm')
                    ? Math.floor(amount * value / 100) : value;
                discount.value = Math.min(amount, amountOff);
            }
            service.addEventListener('change', recalculate);
            quantity.addEventListener('input', recalculate);
            coupon.addEventListener('change', recalculate);
            recalculate();
        })();
    </script>

</div>

<%@ include file="/layout/footer.jspf" %>
