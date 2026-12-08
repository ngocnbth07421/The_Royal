<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Quản Lý Sơ Đồ Phòng — The Royal Hotel</title>

    <!-- Tập tin CSS chính của The Royal Hotel -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/main.css?v=20261129-1">
    <!-- Boxicons -->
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
            width: 100%; min-width: 0; padding: 24px 32px 48px;
            flex: 1;
            max-width: 100%;
            box-sizing: border-box;
            overflow-x: hidden;
        }
        .room-function-card {
            box-sizing: border-box; width: 100%; min-width: 0;
            background: #fff;
            border: 1px solid #e5ebe7;
            border-radius: 14px;
            box-shadow: 0 3px 12px rgba(34, 40, 49, .045);
        }
        .form-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
            gap: 16px;
            margin-bottom: 16px;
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
            padding: 9px 14px;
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
        .stats-banner {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
            gap: 16px;
            margin-bottom: 24px;
        }
        .stat-card {
            background: #fff;
            padding: 16px 20px;
            border-radius: 12px;
            border: 1px solid #e5ebe7;
            box-shadow: 0 2px 6px rgba(0,0,0,0.02);
            display: flex;
            align-items: center;
            gap: 14px;
        }
        .stat-icon {
            width: 44px;
            height: 44px;
            border-radius: 10px;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 22px;
        }
        .stat-icon.total { background: #eaf1ed; color: #557c56; }
        .stat-icon.ready { background: #e8f5e9; color: #2e7d32; }
        .stat-icon.occupied { background: #e3f2fd; color: #1565c0; }
        .stat-icon.cleaning { background: #fff8e1; color: #f57f17; }
        .stat-icon.maintain { background: #ffebee; color: #c62828; }
        .stat-info b { font-size: 20px; color: #222831; display: block; font-weight: 700; }
        .stat-info span { font-size: 12px; color: #6b7a70; font-weight: 500; }
        
        .badge-ready { background: #e8f5e9; color: #2e7d32; border: 1px solid #c8e6c9; }
        .badge-occupied { background: #e3f2fd; color: #1565c0; border: 1px solid #bbdefb; }
        .badge-cleaning { background: #fff8e1; color: #f57f17; border: 1px solid #ffe082; }
        .badge-maintain { background: #ffebee; color: #c62828; border: 1px solid #ffcdd2; }
        
        .view-pill {
            display: inline-flex;
            align-items: center;
            gap: 5px;
            padding: 6px 10px;
            border-radius: 999px;
            white-space: nowrap;
            font-size: 12px;
            font-weight: 600;
            border: 1px solid transparent;
        }
        .view-ocean { background: #e0f7fa; color: #006064; border-color: #b2ebf2; }
        .view-city { background: #ede7f6; color: #4527a0; border-color: #d1c4e9; }
        .view-mountain { background: #f1f8e9; color: #33691e; border-color: #c5e1a5; }
        
        .action-btns {
            display: flex;
            gap: 6px;
            align-items: center;
        }
        .action-btn {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            min-width: 32px;
            height: 32px;
            padding: 0 9px;
            border-radius: 6px;
            font-size: 15px;
            text-decoration: none;
            transition: all 0.2s;
        }
        .action-btn-edit { width: auto; gap: 5px; font-size: 12px; font-weight: 600; }
        .room-list-wrap { width: 100%; max-width: 100%; overflow-x: hidden; padding: 0 12px 14px; box-sizing: border-box; }
        .room-list-table { width: 100%; min-width: 0 !important; table-layout: fixed; border-collapse: collapse; }
        .room-list-table th, .room-list-table td { padding: 8px 5px !important; overflow-wrap: break-word; white-space: normal; font-size: 11px !important; }
        .room-list-table td { vertical-align: middle; }
        .room-list-table th:nth-child(1) { width: 5%; }
        .room-list-table th:nth-child(2) { width: 9%; }
        .room-list-table th:nth-child(3) { width: 16%; }
        .room-list-table th:nth-child(4) { width: 19%; }
        .room-list-table th:nth-child(5) { width: 9%; }
        .room-list-table th:nth-child(6) { width: 16%; }
        .room-list-table th:nth-child(7) { width: 14%; }
        .room-list-table th:nth-child(8) { width: 12%; }
        .room-list-table th:nth-child(7), .room-list-table th:nth-child(8) { white-space: nowrap; }
        .room-list-table .action-btns { flex-wrap: nowrap; justify-content: center; gap: 3px; }
        .room-list-table .action-btn { flex: 0 0 auto; min-width: 28px; height: 29px; padding: 0 6px; font-size: 13px; white-space: nowrap; overflow-wrap: normal; }
        .room-list-table .action-btn-edit { min-width: 45px; padding: 0 5px; font-size: 11px; }
        .room-list-table td:last-child { overflow: visible; white-space: nowrap; }
        .room-list-table td:nth-child(6), .room-list-table td:nth-child(7) { text-align: center; }
        .view-pill { box-sizing:border-box; width:100%; max-width:132px; min-height:34px; padding:5px 6px; justify-content:center; font-size:11px; gap:4px; }
        .room-status-pill { display:inline-flex; align-items:center; justify-content:center; width:100%; max-width:160px; min-height:34px; box-sizing:border-box; padding:5px 6px; border:1px solid transparent; border-radius:999px; font-size:10px; line-height:1.2; font-weight:700; white-space:nowrap; }
        .room-status-ready { background:#e8f5e9; color:#2e7d32; border-color:#c8e6c9; }
        .room-status-hold { background:#f3e5f5; color:#7b1fa2; border-color:#e1bee7; }
        .room-status-occupied { background:#e3f2fd; color:#1565c0; border-color:#bbdefb; }
        .room-status-cleaning { background:#fff8e1; color:#a65b00; border-color:#ffe082; }
        .room-status-maintain { background:#ffebee; color:#c62828; border-color:#ffcdd2; }
        .btn-view-detail { background: #f0f4f2; color: #557c56; }
        .btn-view-detail:hover { background: #557c56; color: #fff; }
        .btn-view-edit { background: #fff8e1; color: #f57f17; }
        .btn-view-edit:hover { background: #f57f17; color: #fff; }
        .btn-view-del { background: #ffebee; color: #c62828; }
        .btn-view-del:hover { background: #c62828; color: #fff; }
        
        .alert-msg {
            padding: 12px 18px;
            border-radius: 8px;
            margin-bottom: 16px;
            font-size: 13px;
            display: flex;
            align-items: center;
            gap: 10px;
        }
        .alert-success { background: #e8f5e9; color: #2e7d32; border: 1px solid #c8e6c9; }
        .alert-danger { background: #ffebee; color: #c62828; border: 1px solid #ffcdd2; }
        .room-toolbar { display:flex; align-items:center; justify-content:space-between; gap:12px; margin-bottom:14px; }
        .room-toolbar h1 { margin:0; color:#17324d; font:700 22px Georgia,serif; }
        .room-filter { display:grid; grid-template-columns:minmax(220px,2fr) repeat(5,minmax(125px,1fr)); gap:14px; padding:18px; margin-bottom:14px; border:1px solid #e5ebe7; border-radius:12px; background:#fff; align-items:start; }
        .room-filter label { display:block; min-height:18px; margin-bottom:7px; color:#55645d; font-size:12px; font-weight:700; line-height:1.4; }
        .room-price-range { grid-column:span 2; min-width:0; }
        .room-price-values { display:flex; align-items:center; gap:8px; margin-bottom:4px; color:#34423a; font-size:12px; font-weight:700; }
        .room-price-values output { flex:1; min-width:0; min-height:36px; display:flex; align-items:center; justify-content:flex-end; padding:6px 9px; border:1px solid #d4ddd7; border-radius:8px; background:#fff; text-align:right; white-space:nowrap; box-sizing:border-box; }
        .room-price-slider { position:relative; height:20px; margin:0 10px; }
        .room-price-track { position:absolute; top:7px; right:0; left:0; height:6px; border-radius:6px; background:#dce5df; }
        .room-price-slider input[type="range"] { position:absolute; inset:0; width:100%; height:20px; margin:0; padding:0; border:0; outline:0; appearance:none; pointer-events:none; background:transparent; box-shadow:none; }
        .room-price-slider input[type="range"]:focus { outline:0; box-shadow:none; }
        .room-price-slider input[type="range"]::-webkit-slider-runnable-track,.room-price-slider input[type="range"]::-moz-range-track { height:5px; background:transparent; }
        .room-price-slider input[type="range"]::-webkit-slider-thumb { width:18px; height:18px; margin-top:-6px; appearance:none; pointer-events:auto; border:2px solid #fff; border-radius:50%; background:#557c56; box-shadow:0 1px 5px #0003; cursor:pointer; }
        .room-price-slider input[type="range"]::-moz-range-thumb { width:16px; height:16px; pointer-events:auto; border:2px solid #fff; border-radius:50%; background:#557c56; box-shadow:0 1px 5px #0003; cursor:pointer; }
        .room-price-slider input[type="range"]:focus-visible::-webkit-slider-thumb { box-shadow:0 0 0 4px rgba(85,124,86,.2),0 1px 5px #0003; }
        .room-price-slider input[type="range"]:focus-visible::-moz-range-thumb { box-shadow:0 0 0 4px rgba(85,124,86,.2),0 1px 5px #0003; }
        .room-group-row td { padding:10px 12px!important; background:#f1f6f3; color:#416958; font-weight:700; }
        .room-list-pager { display:flex; justify-content:flex-end; align-items:center; gap:8px; padding:0 16px 16px; color:#68766f; font-size:12px; }
        .room-list-pager button,.room-list-pager select { padding:6px 9px; border:1px solid #d6dfda; border-radius:7px; background:#fff; color:#34423a; }
        .room-list-pager button:disabled { opacity:.5; }
        @media(max-width:1100px) { .room-filter { grid-template-columns:repeat(3,minmax(0,1fr)); } }
        @media(max-width:600px) { .room-filter { grid-template-columns:1fr; } .room-price-range { grid-column:span 1; } .room-toolbar { align-items:flex-start; flex-direction:column; } }
    </style>
</head>

<body>
    <div class="app-shell">
        <!-- 1. THANH MENU BÊN TRÁI CỐ ĐỊNH (TÁCH RIÊNG DÙNG CHUNG) -->
        <jsp:include page="/layout/sidebar.jsp">
            <jsp:param name="activeMenu" value="phong" />
        </jsp:include>

        <!-- 2. KHU VỰC CHÍNH -->
        <main class="main-area">
            <!-- THANH HEADER CỐ ĐỊNH (TÁCH RIÊNG DÙNG CHUNG) -->
            <jsp:include page="/layout/header.jsp">
                <jsp:param name="pageTitle" value="Quản Lý Sơ Đồ Phòng &amp; Tiện Nghi" />
            </jsp:include>

            <!-- Nội dung chính -->
            <section class="content" style="padding: 28px;">
                <div class="room-toolbar">
                    <h1>Quản lý phòng</h1>
                    <a class="btn btn-primary" href="${pageContext.request.contextPath}/quan-ly-phong/add"><i class='bx bx-plus'></i> Tạo phòng mới</a>
                </div>
                <!-- Thông báo -->
                <c:if test="${param.success == 'add'}">
                    <div class="alert-msg alert-success"><i class='bx bx-check-circle'></i> Thêm phòng mới thành công!</div>
                </c:if>
                <c:if test="${param.success == 'update'}">
                    <div class="alert-msg alert-success"><i class='bx bx-check-circle'></i> Cập nhật thông tin phòng thành công!</div>
                </c:if>
                <c:if test="${param.success == 'delete'}">
                    <div class="alert-msg alert-success"><i class='bx bx-check-circle'></i> Đã xóa phòng. Tiện nghi của phòng vẫn được giữ trong kho.</div>
                </c:if>
                <c:if test="${param.error == 'delete_related'}">
                    <div class="alert-msg alert-danger"><i class='bx bx-error-circle'></i> Tiện nghi đã được thu hồi về kho, nhưng phòng còn dữ liệu đặt phòng liên quan nên chưa thể xóa. Dữ liệu đặt phòng được giữ nguyên; vui lòng liên hệ quản lý để xử lý.</div>
                </c:if>
                <c:if test="${param.error == 'delete_failed'}">
                    <div class="alert-msg alert-danger"><i class='bx bx-error-circle'></i> Chưa thể thu hồi tiện nghi hoặc xóa phòng. Dữ liệu vẫn được giữ nguyên; vui lòng liên hệ quản lý để xử lý.</div>
                </c:if>
                <!-- BẢNG DANH SÁCH PHÒNG -->
                <div class="room-function-card" style="padding: 0; overflow: hidden;">
                    <div style="padding: 18px 20px; display: flex; justify-content: space-between; align-items: center; border-bottom: 1px solid #eef2ef;">
                        <div>
                            <h3 style="font-size: 16px; font-weight: 700; color: #222831; margin-bottom: 4px;">Danh Sách Phòng</h3>
                            <small style="color: #6b7a70;">Tổng cộng ${listPhong.size()} phòng</small>
                        </div>
                    </div>

                    <div class="room-filter" aria-label="Lọc và tìm phòng">
                        <div><label for="roomSearch">Tìm mã phòng hoặc loại phòng</label><input id="roomSearch" class="form-control" type="search" placeholder="Nhập mã phòng, loại phòng..."></div>
                        <div><label for="roomBuilding">Tòa nhà</label><select id="roomBuilding" class="form-control"><option value="">Tất cả tòa</option></select></div>
                        <div><label for="roomFloor">Tầng</label><select id="roomFloor" class="form-control"><option value="">Tất cả tầng</option></select></div>
                        <div><label for="roomStatus">Trạng thái</label><select id="roomStatus" class="form-control"><option value="">Tất cả trạng thái</option><option value="sẵn sàng">Sẵn sàng</option><option value="giữ chỗ">Giữ chỗ</option><option value="đang ở">Khách đang lưu trú</option><option value="cần dọn">Chờ dọn phòng</option><option value="bảo trì">Bảo trì</option></select></div>
                        <div class="room-price-range"><label>Giá phòng mỗi đêm</label><div class="room-price-values"><output id="roomMinPriceLabel">0 ₫</output><span>–</span><output id="roomMaxPriceLabel">Không giới hạn</output></div><div class="room-price-slider" id="roomPriceSlider"><div class="room-price-track"></div><input id="roomMinPrice" type="range" min="0" max="100000000" step="1000" value="0" aria-label="Giá tối thiểu"><input id="roomMaxPrice" type="range" min="0" max="100000000" step="1000" value="100000000" aria-label="Giá tối đa"></div></div>
                    </div>

                    <div class="room-list-wrap">
                        <table class="table room-list-table">
                            <thead>
                            <tr style="background: #f8faf9; border-bottom: 1px solid #e5ebe7; text-align: left;">
                                <th style="padding: 12px 16px; font-size: 12px; font-weight: 700; color: #49584e;">STT</th>
                                <th style="padding: 12px 16px; font-size: 12px; font-weight: 700; color: #49584e;">MÃ PHÒNG</th>
                                <th style="padding: 12px 16px; font-size: 12px; font-weight: 700; color: #49584e;">VỊ TRÍ (TÒA - TẦNG)</th>
                                <th style="padding: 12px 16px; font-size: 12px; font-weight: 700; color: #49584e;">LOẠI PHÒNG</th>
                                <th style="padding: 12px 16px; font-size: 12px; font-weight: 700; color: #49584e;">GIÁ / ĐÊM</th>
                                <th style="padding: 12px 16px; font-size: 12px; font-weight: 700; color: #49584e;">TẦM NHÌN (VIEW)</th>
                                <th style="padding: 12px 16px; font-size: 12px; font-weight: 700; color: #49584e;">TRẠNG THÁI</th>
                                <th style="padding: 12px 16px; font-size: 12px; font-weight: 700; color: #49584e; text-align: center;">THAO TÁC</th>
                            </tr>
                            </thead>
                            <tbody data-no-pagination="true" id="roomRows">
                            <c:forEach items="${listPhong}" var="p" varStatus="loop">
                                <c:set var="t" value="${mapTang[p.idTang]}" />
                                <c:set var="tn" value="${t != null ? mapToaNha[t.idToaNha] : null}" />
                                <c:set var="lp" value="${mapLoaiPhong[p.idLoaiPhong]}" />
                                <tr data-room="${p.maPhong} ${lp.ten}" data-building="${tn != null ? tn.ten : 'Chưa gán'}" data-floor="${t != null ? t.soTang : 'N/A'}" data-status="${p.trangThai}" data-price="${lp != null ? lp.giaMoiDem : ''}" data-id="${p.id}" style="border-bottom: 1px solid #f0f4f2; transition: background 0.15s;">
                                    <td style="padding: 12px 16px; font-size: 13px; color: #6b7a70;">
                                        ${loop.index + 1}
                                    </td>
                                    <td style="padding: 12px 16px; font-size: 13px; font-weight: 700; color: #222831;">
                                        ${p.maPhong}
                                    </td>
                                    <td style="padding: 12px 16px; font-size: 13px; color: #3d4a41;">
                                        <i class='bx bx-buildings' style="color: #557c56;"></i>
                                        Tòa ${tn != null ? tn.ten : 'Chưa gán'} — Tầng ${t != null ? t.soTang : 'N/A'}
                                    </td>
                                    <td style="padding: 12px 16px; font-size: 13px; font-weight: 600; color: #2b3a33;">
                                        ${lp != null ? lp.ten : 'Chưa phân loại'}
                                    </td>
                                    <td style="padding: 12px 16px; font-size: 13px; font-weight: 700; color: #b78103;">
                                        <c:choose><c:when test="${lp != null}"><fmt:formatNumber value="${lp.giaMoiDem}" type="currency" currencySymbol="₫" maxFractionDigits="0"/></c:when><c:otherwise>—</c:otherwise></c:choose>
                                    </td>
                                    <td style="padding: 12px 16px; font-size: 13px;">
                                        <c:choose>
                                            <c:when test="${p.ghiChu == 'Ocean View' || p.ghiChu == 'Hướng biển (Ocean View)' || p.ghiChu == 'Hướng biển'}">
                                                <span class="view-pill view-ocean"><i class='bx bx-water'></i> Hướng biển</span>
                                            </c:when>
                                            <c:when test="${p.ghiChu == 'City View' || p.ghiChu == 'Hướng thành phố (City View)' || p.ghiChu == 'Hướng phố'}">
                                                <span class="view-pill view-city"><i class='bx bx-buildings'></i> Hướng thành phố</span>
                                            </c:when>
                                            <c:when test="${p.ghiChu == 'Mountain View' || p.ghiChu == 'Hướng núi (Mountain View)' || p.ghiChu == 'Hướng núi'}">
                                                <span class="view-pill view-mountain"><i class='bx bx-landscape'></i> Hướng núi</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="view-pill" style="background:#eee; color:#555;">${p.ghiChu}</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td class="room-status-cell" style="padding: 12px 16px;">
                                        <c:choose>
                                            <c:when test="${p.trangThai == 'SAN_SANG' || p.trangThai == 'Sẵn sàng'}">
                                                <span class="room-status-pill room-status-ready">Sẵn sàng</span>
                                            </c:when>
                                            <c:when test="${p.trangThai == 'GIU_CHO' || p.trangThai == 'Giữ chỗ' || p.trangThai == 'TAM_GIU' || p.trangThai == 'Tạm giữ'}">
                                                <span class="room-status-pill room-status-hold">Giữ chỗ</span>
                                            </c:when>
                                            <c:when test="${p.trangThai == 'DANG_O' || p.trangThai == 'Đang ở'}">
                                                <span class="room-status-pill room-status-occupied">Khách đang lưu trú</span>
                                            </c:when>
                                            <c:when test="${p.trangThai == 'CAN_DON' || p.trangThai == 'Cần dọn'}">
                                                <span class="room-status-pill room-status-cleaning">Chờ dọn phòng</span>
                                            </c:when>
                                            <c:when test="${p.trangThai == 'BAO_TRI' || p.trangThai == 'Bảo trì'}">
                                                <span class="room-status-pill room-status-maintain" style="display:inline-flex;align-items:center;justify-content:center;min-width:145px;min-height:40px;padding:7px 12px;border:1px solid #ffcdd2;border-radius:999px;background:#ffebee;color:#c62828;font-weight:700;white-space:nowrap;">Đang bảo trì kỹ thuật</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="room-status-pill room-status-ready"><c:out value="${p.trangThai}"/></span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td style="padding: 12px 16px; text-align: center;">
                                        <div class="action-btns" style="justify-content: center;">
                                            <a href="${pageContext.request.contextPath}/quan-ly-phong/detail?id=${p.id}" class="action-btn btn-view-detail" title="Xem chi tiết & tiện nghi">
                                                <i class='bx bx-show'></i>
                                            </a>
                                            <a href="${pageContext.request.contextPath}/quan-ly-phong/view-update?id=${p.id}" class="action-btn action-btn-edit btn-view-edit" title="Cập nhật thông tin phòng">
                                                <i class='bx bx-edit-alt' aria-hidden="true"></i> Sửa
                                            </a>
                                            <a href="${pageContext.request.contextPath}/quan-ly-phong/delete?id=${p.id}" class="action-btn btn-view-del" title="Xóa phòng" onclick="return confirm('Bạn có chắc chắn muốn xóa phòng [${p.maPhong}] không?')">
                                                <i class='bx bx-trash'></i>
                                            </a>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                    <nav class="room-list-pager royal-table-pagination" id="roomPager" aria-label="Phân trang danh sách phòng"></nav>

                </div>
            </section>

            <!-- THANH FOOTER CỐ ĐỊNH (TÁCH RIÊNG DÙNG CHUNG) -->
            <jsp:include page="/layout/footer.jsp" />
        </main>
    </div>
    <script>
        (() => {
            const tbody = document.getElementById('roomRows');
            if (!tbody) return;
            const rooms = Array.from(tbody.querySelectorAll('tr[data-id]'));
            const building = document.getElementById('roomBuilding');
            const floor = document.getElementById('roomFloor');
            const unique = (values) => [...new Set(values)].sort((a,b) => a.localeCompare(b,'vi',{numeric:true}));
            unique(rooms.map(r => r.dataset.building)).forEach(v => building.add(new Option(v,v)));
            unique(rooms.map(r => r.dataset.floor)).sort((a,b)=>Number(a)-Number(b)).forEach(v => floor.add(new Option('Tầng '+v,v)));
            const search = document.getElementById('roomSearch'), status = document.getElementById('roomStatus'), pager = document.getElementById('roomPager');
            const minPrice = document.getElementById('roomMinPrice'), maxPrice = document.getElementById('roomMaxPrice');
            const minPriceLabel = document.getElementById('roomMinPriceLabel'), maxPriceLabel = document.getElementById('roomMaxPriceLabel');
            const priceTrack = document.querySelector('#roomPriceSlider .room-price-track');
            const roomPrices = rooms.map(r => Number(r.dataset.price || 0)).filter(price => price > 0);
            const observedPriceMax = Math.ceil(Math.max(0, ...roomPrices) / 1000) * 1000;
            const priceScaleMax = Math.max(1000, observedPriceMax);
            minPrice.max = maxPrice.max = String(priceScaleMax);
            maxPrice.value = String(priceScaleMax);
            minPrice.style.zIndex = '2';
            maxPrice.style.zIndex = '1';
            let page = 1, pageSize = 10;
            function renderPriceRange(changed) {
                if (Number(minPrice.value) > Number(maxPrice.value)) {
                    if (changed === minPrice) minPrice.value = maxPrice.value;
                    else maxPrice.value = minPrice.value;
                }
                const minPercent = Number(minPrice.value) / priceScaleMax * 100;
                const maxPercent = Number(maxPrice.value) / priceScaleMax * 100;
                minPriceLabel.value = Number(minPrice.value).toLocaleString('vi-VN') + ' ₫';
                maxPriceLabel.value = Number(maxPrice.value) >= priceScaleMax && observedPriceMax > 0
                    ? observedPriceMax.toLocaleString('vi-VN') + ' ₫'
                    : Number(maxPrice.value).toLocaleString('vi-VN') + ' ₫';
                priceTrack.style.background = `linear-gradient(to right, #dce5df ${minPercent}%, #557c56 ${minPercent}%, #557c56 ${maxPercent}%, #dce5df ${maxPercent}%)`;
            }
            function render() {
                const q = search.value.trim().toLocaleLowerCase('vi');
                const selectedBuilding = building.value, selectedFloor = floor.value, selectedStatus = status.value;
                const min = minPrice.value === '' ? null : Number(minPrice.value);
                const max = maxPrice.value === '' ? null : Number(maxPrice.value);
                const hasPriceFilter = (min !== null && min > 0)
                    || (max !== null && max < priceScaleMax);
                const visible = rooms.filter(r => {
                    const price = r.dataset.price === '' ? null : Number(r.dataset.price);
                    let normalizedStatus = r.dataset.status.toLocaleLowerCase('vi').replaceAll('_',' ');
                    normalizedStatus = normalizedStatus.replace('san sang','sẵn sàng').replace('giu cho','giữ chỗ').replace('tam giu','giữ chỗ').replace('dang o','đang ở').replace('can don','chờ dọn phòng').replace('bao tri','bảo trì');
                    return (!q || r.dataset.room.toLocaleLowerCase('vi').includes(q))
                    && (!selectedBuilding || r.dataset.building === selectedBuilding)
                    && (!selectedFloor || r.dataset.floor === selectedFloor)
                    && (!selectedStatus || normalizedStatus.includes(selectedStatus))
                    && (price === null ? !hasPriceFilter
                        : (min === null || price >= min) && (max === null || price <= max));
                });
                const groups = new Map();
                visible.forEach(r => { const key = r.dataset.building+'|'+r.dataset.floor; if (!groups.has(key)) groups.set(key,[]); groups.get(key).push(r); });
                const ordered = [...groups.entries()].sort((a,b)=>a[0].localeCompare(b[0],'vi',{numeric:true}));
                ordered.forEach(([, rows]) => rows.sort((a,b)=>Number(b.dataset.id)-Number(a.dataset.id)));
                const sorted = ordered.flatMap(([,rows])=>rows);
                const pages = Math.max(1,Math.ceil(sorted.length/pageSize)); page = Math.min(page,pages);
                const start=(page-1)*pageSize, end=start+pageSize, pageRows=new Set(sorted.slice(start,end));
                tbody.replaceChildren();
                let currentGroup = null;
                let visibleIndex = start;
                for (const row of sorted) {
                    if (!pageRows.has(row)) continue;
                    const key=row.dataset.building+'|'+row.dataset.floor;
                    if (key !== currentGroup) {
                        currentGroup=key;
                        const heading=document.createElement('tr'); heading.className='room-group-row';
                        const cell=document.createElement('td'); cell.colSpan=8; cell.textContent='Tòa '+row.dataset.building+' · Tầng '+row.dataset.floor;
                        heading.append(cell); tbody.append(heading);
                    }
                    row.cells[0].textContent = String(++visibleIndex);
                    tbody.append(row);
                }
                pager.replaceChildren();
                const summary=document.createElement('span'); summary.textContent=sorted.length ? (String(start+1)+'–'+String(Math.min(end,sorted.length))+' / '+String(sorted.length)+' phòng') : 'Không tìm thấy phòng'; pager.append(summary);
                const viewLabel=document.createElement('span'); viewLabel.textContent='Xem'; pager.append(viewLabel);
                const size=document.createElement('select'); [10,50,100].forEach(n=>size.add(new Option(String(n),n))); size.value=String(pageSize);
                size.addEventListener('change',()=>{pageSize=Number(size.value);page=1;render();}); pager.append(size);
                const itemLabel=document.createElement('span'); itemLabel.textContent='mục'; pager.append(itemLabel);
                const prev=document.createElement('button'); prev.type='button'; prev.textContent='Trước'; prev.disabled=page<=1; prev.onclick=()=>{page--;render();}; pager.append(prev);
                const pageButtons=document.createElement('span'); pageButtons.className='royal-page-buttons';
                const first=Math.max(1,Math.min(page-2,pages-4)), last=Math.min(pages,first+4);
                if (first>1) pageButtons.append(document.createTextNode('… '));
                for(let p=first;p<=last;p++){const button=document.createElement('button');button.type='button';button.textContent=String(p);if(p===page)button.classList.add('is-current');button.setAttribute('aria-current',p===page?'page':'false');button.onclick=()=>{page=p;render();};pageButtons.append(button);}
                if(last<pages) pageButtons.append(document.createTextNode(' …'));
                pager.append(pageButtons);
                const next=document.createElement('button'); next.type='button'; next.textContent='Tiếp'; next.disabled=page>=pages; next.onclick=()=>{page++;render();}; pager.append(next);
            }
            search.addEventListener('input',()=>{page=1;render();});
            minPrice.addEventListener('pointerdown',()=>{minPrice.style.zIndex='3';maxPrice.style.zIndex='2';});
            maxPrice.addEventListener('pointerdown',()=>{maxPrice.style.zIndex='3';minPrice.style.zIndex='2';});
            minPrice.addEventListener('input',()=>{renderPriceRange(minPrice);page=1;render();});
            maxPrice.addEventListener('input',()=>{renderPriceRange(maxPrice);page=1;render();});
            [building,floor,status].forEach(el=>el.addEventListener('change',()=>{page=1;render();}));
            renderPriceRange();
            render();
        })();
    </script>
</body>
</html>
