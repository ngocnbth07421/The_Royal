<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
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
                <c:if test="${param.error == 'duplicate_maphong'}"><div class="alert alert-danger">Mã phòng này đã được sử dụng cho phòng khác.</div></c:if>
                <c:if test="${param.success == 'amenity'}"><div class="alert alert-success">Đã lưu tiện nghi cho phòng.</div></c:if>
                <c:if test="${param.error == 'amenity'}"><div class="alert alert-danger">Chưa lưu được tiện nghi. Hãy kiểm tra danh mục và thử lại.</div></c:if>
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
                                    <option value="DANG_O" ${phong.trangThai == 'DANG_O' || phong.trangThai == 'Đang ở' ? 'selected' : ''}>Đang ở</option>
                                    <option value="CAN_DON" ${phong.trangThai == 'CAN_DON' || phong.trangThai == 'Cần dọn' ? 'selected' : ''}>Cần dọn</option>
                                    <option value="BAO_TRI" ${phong.trangThai == 'BAO_TRI' || phong.trangThai == 'Bảo trì' ? 'selected' : ''}>Bảo trì kỹ thuật</option>
                                </select>
                            </div>

                            <div class="form-group">
                                <label>Đường dẫn hình ảnh</label>
                                <input type="text" name="hinhAnhPhong" class="form-control" value="${phong.hinhAnhPhong}">
                            </div>
                        </div>

                        <div style="display: flex; justify-content: flex-end; gap: 12px; border-top: 1px solid #eef2ef; padding-top: 18px;">
                            <a href="${pageContext.request.contextPath}/quan-ly-phong/view" class="btn btn-ghost">Hủy bỏ</a>
                            <button type="submit" class="btn btn-primary"><i class='bx bx-save'></i> Lưu Cập Nhật</button>
                        </div>
                    </form>
                </div>

                <section class="card" style="margin-top:18px;padding:22px">
                    <h2 style="margin:0 0 6px;color:#17324d;font:700 19px Georgia,serif">Tiện nghi phòng ${phong.maPhong}</h2>
                    <p style="margin:0 0 16px;color:#718078;font-size:13px">Chọn các tiện nghi được trang bị trong phòng này. Bỏ chọn để gỡ tiện nghi khỏi phòng.</p>
                    <form method="post" action="${pageContext.request.contextPath}/quan-ly-phong/tien-nghi">
                        <input type="hidden" name="idPhong" value="${phong.id}">
                        <div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(190px,1fr));gap:10px;margin-bottom:16px">
                            <c:forEach items="${danhSachTienNghi}" var="amenity">
                                <label style="display:flex;align-items:center;gap:9px;padding:10px 12px;border:1px solid #e0e8e3;border-radius:9px;background:#fbfdfb">
                                    <input type="checkbox" name="idTienNghi" value="${amenity.id}" ${tienNghiDaGan.contains(amenity.id) ? 'checked' : ''}>
                                    <span><c:out value="${amenity.tenTienNghi}"/></span>
                                </label>
                            </c:forEach>
                            <c:if test="${empty danhSachTienNghi}"><span>Chưa có tiện nghi trong danh mục. Hãy tạo tiện nghi trước.</span></c:if>
                        </div>
                        <button class="btn btn-primary" type="submit"><i class='bx bx-save'></i> Lưu tiện nghi phòng</button>
                    </form>
                </section>
            </section>

            <!-- FOOTER DÙNG CHUNG -->
            <jsp:include page="/layout/footer.jsp" />
        </main>
    </div>
</body>
</html>
