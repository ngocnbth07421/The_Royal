<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Cập Nhật Thông Tin Phòng ${phong.maPhong} — The Royal Hotel</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/main.css?v=20261129-1">
    <link href="https://unpkg.com/boxicons@2.1.4/css/boxicons.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/boxicons@2.1.4/css/boxicons.min.css" rel="stylesheet">

    <style>
        html, body {
            margin: 0;
            padding: 0;
            width: 100%;
            overflow-x: hidden;
            background: #f7f9f8;
        }
        .app-shell {
            display: flex;
            width: 100%;
            max-width: 100%;
            min-height: 100vh;
            overflow-x: hidden;
            background: #f7f9f8;
            box-sizing: border-box;
        }
        .main-area {
            margin-left: 260px;
            min-height: 100vh;
            flex: 1;
            width: calc(100% - 260px);
            max-width: calc(100% - 260px);
            display: flex;
            flex-direction: column;
            overflow-x: hidden;
            box-sizing: border-box;
            background: #f7f9f8;
        }
        .content {
            padding: 24px 32px 48px;
            flex: 1;
            max-width: 100%;
            box-sizing: border-box;
            overflow-x: hidden;
        }
        .form-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
            gap: 20px;
            margin-bottom: 24px;
        }
        .form-group label {
            display: block;
            font-size: 13px;
            font-weight: 600;
            color: #2b3a33;
            margin-bottom: 6px;
        }
        .form-control {
            width: 100%;
            padding: 10px 14px;
            border: 1px solid #d4ddd7;
            border-radius: 8px;
            font-size: 13px;
            background: #fff;
            color: #222831;
            outline: none;
            transition: all 0.2s ease;
        }
        .form-control:focus {
            border-color: #557c56;
            box-shadow: 0 0 0 3px rgba(85, 124, 86, 0.15);
        }
        .room-amenity-edit { margin:6px 0 22px; padding:18px; border:1px solid #e2ebe5; border-radius:12px; background:#fbfcfb; }
        .room-amenity-edit-grid { display:grid; grid-template-columns:repeat(auto-fit,minmax(220px,1fr)); gap:10px; margin-top:14px; }
        .room-amenity-edit-option { display:flex; align-items:center; gap:10px; padding:11px 12px; border:1px solid #e2ebe5; border-radius:9px; background:#fff; cursor:pointer; }
        .room-amenity-edit-option:has(input:checked) { border-color:#83a98b; background:#f2f8f3; }
        .room-amenity-edit-option:has(input:disabled) { cursor:not-allowed; opacity:.58; background:#f4f6f4; }
        .room-amenity-edit-option span { display:grid; gap:3px; }
        .room-amenity-edit-option small { color:#718078; }
        .room-image-edit-preview { display:flex; align-items:center; gap:16px; margin:0 0 22px; padding:14px; border:1px solid #e2ebe5; border-radius:10px; background:#f8faf9; }
        .room-image-edit-preview img { width:220px; height:145px; object-fit:cover; border:1px solid #dce5df; border-radius:9px; background:#fff; }
        @media(max-width:520px) { .room-image-edit-preview { align-items:flex-start; flex-direction:column; }.room-image-edit-preview img { width:100%; height:190px; } }
    </style>
</head>

<body>
    <div class="app-shell">
        <!-- 1. SIDEBAR DÙNG CHUNG -->
        <jsp:include page="/layout/sidebar.jsp">
            <jsp:param name="activeMenu" value="phong" />
        </jsp:include>

        <!-- 2. MAIN AREA -->
        <main class="main-area">
            <!-- HEADER DÙNG CHUNG -->
            <jsp:include page="/layout/header.jsp">
                <jsp:param name="pageTitle" value="Cập Nhật Phòng ${phong.maPhong}" />
            </jsp:include>

            <section class="content" style="padding: 28px;">
                <c:if test="${param.error == 'update'}"><div class="alert alert-danger">Chưa cập nhật được phòng. Hãy kiểm tra mã phòng, tòa/tầng, loại phòng và trạng thái.</div></c:if>
                <c:if test="${param.error == 'amenity'}"><div class="alert alert-danger"><c:out value="${param.message}"/></div></c:if>
                <c:if test="${param.error == 'duplicate_maphong'}"><div class="alert alert-danger">Mã phòng này đã được sử dụng cho phòng khác.</div></c:if>
                <c:set var="roomImageUrl" value="${empty phong.hinhAnhPhong ? 'assets/rooms/default.jpg' : phong.hinhAnhPhong}"/>
                <c:if test="${not fn:startsWith(roomImageUrl, 'http') and not fn:startsWith(roomImageUrl, '/')}"><c:set var="roomImageUrl" value="${pageContext.request.contextPath}/${roomImageUrl}"/></c:if>
                <div class="page-heading">
                    <div>
                        <div class="eyebrow" style="font-size: 11px; font-weight: 700; color: #557c56; letter-spacing: 2px;">CHỈNH SỬA THÔNG TIN PHÒNG</div>
                        <h1 style="font-size: 24px; font-weight: 800; color: #222831; margin: 4px 0;">Cập Nhật Phòng ${phong.maPhong}</h1>
                        <p style="color: #6b7a70; font-size: 13px; margin: 0;">Cập nhật số phòng, vị trí tầng, phân loại tầm nhìn hoặc đổi trạng thái phòng vận hành.</p>
                    </div>
                    <div class="heading-actions">
                        <a href="${pageContext.request.contextPath}/quan-ly-phong/view" class="btn btn-ghost">
                            <i class='bx bx-arrow-back'></i> Quay lại danh sách
                        </a>
                    </div>
                </div>

                <div class="card">
                    <form action="${pageContext.request.contextPath}/quan-ly-phong/update" method="post">
                        <input type="hidden" name="id" value="${phong.id}">

                        <div class="form-grid">
                            <div class="form-group">
                                <label>Mã phòng <span style="color:red">*</span></label>
                                <input type="text" name="maPhong" class="form-control" value="${phong.maPhong}" required>
                            </div>

                            <div class="form-group">
                                <label>Tòa nhà & Tầng <span style="color:red">*</span></label>
                                <select name="idTang" class="form-control" required>
                                    <c:forEach items="${listTang}" var="tang">
                                        <c:set var="tNha" value="${mapToaNha[tang.idToaNha]}" />
                                        <option value="${tang.idTang}" ${tang.idTang == phong.idTang ? 'selected' : ''}>
                                            Tòa ${tNha != null ? tNha.ten : 'Chung'} — Tầng ${tang.soTang}
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>

                            <div class="form-group">
                                <label>Loại phòng & Đơn giá <span style="color:red">*</span></label>
                                <select name="idLoaiPhong" class="form-control">
                                    <option value="" ${empty phong.idLoaiPhong ? 'selected' : ''}>Chưa phân loại</option>
                                    <c:forEach items="${listLoaiPhong}" var="lp">
                                        <option value="${lp.idLoaiPhong}" ${lp.idLoaiPhong == phong.idLoaiPhong ? 'selected' : ''}>
                                            ${lp.ten} (<fmt:formatNumber value="${lp.giaMoiDem}" type="currency" currencySymbol="₫" maxFractionDigits="0"/>/đêm)
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>

                            <div class="form-group">
                                <label>Tầm nhìn (View) <span style="color:red">*</span></label>
                                <select name="ghiChu" class="form-control" required>
                                    <option value="Ocean View" ${phong.ghiChu == 'Ocean View' || phong.ghiChu == 'Hướng biển (Ocean View)' || phong.ghiChu == 'Hướng biển' ? 'selected' : ''}>🌊 Hướng biển</option>
                                    <option value="City View" ${phong.ghiChu == 'City View' || phong.ghiChu == 'Hướng thành phố (City View)' || phong.ghiChu == 'Hướng phố' ? 'selected' : ''}>🏙️ Hướng thành phố</option>
                                    <option value="Mountain View" ${phong.ghiChu == 'Mountain View' || phong.ghiChu == 'Hướng núi (Mountain View)' || phong.ghiChu == 'Hướng núi' ? 'selected' : ''}>⛰️ Hướng núi</option>
                                </select>
                            </div>

                            <div class="form-group">
                                <label>Trạng thái phòng</label>
                                <select name="trangThai" class="form-control">
                                    <option value="SAN_SANG" ${phong.trangThai == 'SAN_SANG' || phong.trangThai == 'Sẵn sàng' ? 'selected' : ''}>Sẵn sàng đón khách</option>
                                    <option value="GIU_CHO" ${phong.trangThai == 'GIU_CHO' || phong.trangThai == 'Giữ chỗ' ? 'selected' : ''}>Giữ chỗ (Đã đặt trước)</option>
                                    <option value="DANG_O" ${phong.trangThai == 'DANG_O' || phong.trangThai == 'Đang ở' ? 'selected' : ''}>Khách đang lưu trú</option>
                                    <option value="CAN_DON" ${phong.trangThai == 'CAN_DON' || phong.trangThai == 'Cần dọn' ? 'selected' : ''}>Chờ dọn phòng</option>
                                    <option value="BAO_TRI" ${phong.trangThai == 'BAO_TRI' || phong.trangThai == 'Bảo trì' ? 'selected' : ''}>Bảo trì kỹ thuật</option>
                                </select>
                            </div>

                            <div class="form-group">
                                <label>Đường dẫn hình ảnh</label>
                                <input type="text" id="hinhAnhPhong" name="hinhAnhPhong" class="form-control" value="<c:out value='${phong.hinhAnhPhong}'/>" placeholder="Dán URL ảnh hoặc nhập đường dẫn ảnh">
                            </div>
                        </div>

                        <div class="room-image-edit-preview">
                            <img id="roomImagePreview" src="<c:out value='${roomImageUrl}'/>" alt="Xem trước ảnh phòng ${phong.maPhong}" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/rooms/default.jpg'">
                            <div><strong>Xem trước ảnh</strong><div class="text-muted" id="roomImageStatus">Ảnh sẽ thay đổi khi cập nhật đường dẫn.</div></div>
                        </div>

                        <section class="room-amenity-edit">
                            <h3 style="margin:0 0 5px;font-size:17px">Tiện nghi &amp; dịch vụ miễn phí</h3>
                            <p style="margin:0;color:#718078;font-size:13px">Tích chọn tiện nghi có trong phòng. Những tiện nghi hết kho sẽ không thể chọn thêm.</p>
                            <div class="room-amenity-edit-grid">
                                <c:forEach items="${allTienNghi}" var="amenity">
                                    <c:set var="assignedCount" value="${soPhongDaGan[amenity.id] == null ? 0 : soPhongDaGan[amenity.id]}"/>
                                    <c:set var="alreadyAssigned" value="${idTienNghiDaGan.contains(amenity.id)}"/>
                                    <label class="room-amenity-edit-option">
                                        <input type="checkbox" name="idTienNghi" value="${amenity.id}" ${alreadyAssigned ? 'checked' : ''} ${not alreadyAssigned and assignedCount >= amenity.soLuong ? 'disabled' : ''}>
                                        <span><b><c:out value="${amenity.tenTienNghi}"/></b><small><c:choose><c:when test="${alreadyAssigned}">Đang trang bị · tồn kho ${assignedCount}/${amenity.soLuong}</c:when><c:when test="${assignedCount >= amenity.soLuong}">Hết kho (${assignedCount}/${amenity.soLuong})</c:when><c:otherwise>Còn ${amenity.soLuong - assignedCount} đơn vị</c:otherwise></c:choose></small><input type="number" name="soLuongTienNghi_${amenity.id}" min="1" max="${amenity.soLuong}" value="${soLuongTienNghiPhong[amenity.id] == null ? 1 : soLuongTienNghiPhong[amenity.id]}" aria-label="Số lượng ${amenity.tenTienNghi}" ${not alreadyAssigned ? 'disabled' : ''} style="width:92px;padding:5px 7px;border:1px solid #d5dfd9;border-radius:6px"></span>
                                    </label>
                                </c:forEach>
                                <c:if test="${empty allTienNghi}"><div class="text-muted">Chưa có tiện nghi trong kho.</div></c:if>
                            </div>
                        </section>

                        <div style="display: flex; justify-content: flex-end; gap: 12px; border-top: 1px solid #eef2ef; padding-top: 18px;">
                            <a href="${pageContext.request.contextPath}/quan-ly-phong/view" class="btn btn-ghost">Hủy bỏ</a>
                            <button type="submit" class="btn btn-primary"><i class='bx bx-save'></i> Lưu Cập Nhật</button>
                        </div>
                    </form>
                </div>

            </section>

            <!-- FOOTER DÙNG CHUNG -->
            <jsp:include page="/layout/footer.jsp" />
        </main>
    </div>
<script>
(() => {
    const context = '${pageContext.request.contextPath}';
    const input = document.getElementById('hinhAnhPhong');
    const image = document.getElementById('roomImagePreview');
    const status = document.getElementById('roomImageStatus');
    if (!input || !image) return;
    const fallback = context + '/assets/rooms/default.jpg';
    const updatePreview = () => {
        const value = input.value.trim();
        const source = !value ? fallback : /^(https?:|data:|blob:)/i.test(value) ? value : context + '/' + value.replace(/^\/+/, '');
        image.onerror = () => { image.onerror = null; image.src = fallback; status.textContent = 'Không tải được ảnh này; đang hiển thị ảnh mặc định.'; };
        image.src = source;
        if (status) status.textContent = value ? 'Đang xem trước ảnh theo đường dẫn vừa nhập.' : 'Đang dùng ảnh mặc định.';
    };
    input.addEventListener('input', updatePreview);
    document.querySelectorAll('.room-amenity-edit-option input[type="checkbox"]').forEach(box => box.addEventListener('change', () => {
        const quantity = box.closest('.room-amenity-edit-option').querySelector('input[type="number"]');
        quantity.disabled = !box.checked;
        if (box.checked && (!quantity.value || Number(quantity.value) < 1)) quantity.value = '1';
    }));
})();
</script>
</body>
</html>
