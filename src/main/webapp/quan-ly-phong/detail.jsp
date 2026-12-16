<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Chi Tiết Phòng ${phong.maPhong} — The Royal Hotel</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/main.css?v=20261129-1">
    <link href="https://unpkg.com/boxicons@2.1.4/css/boxicons.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/boxicons@2.1.4/css/boxicons.min.css" rel="stylesheet">

    <style>
        .content > .card { background:#fff; border:1px solid #e5ebe7; border-radius:14px; box-shadow:0 3px 12px rgba(34,40,49,.05); }
        .detail-layout > .card { background:#fff; border:1px solid #e5ebe7; border-radius:14px; padding:20px; box-shadow:0 3px 12px rgba(34,40,49,.05); }
        .view-pill { display:inline-flex; align-items:center; gap:6px; padding:7px 12px; border:1px solid transparent; border-radius:999px; font-size:13px; font-weight:600; }
        .view-ocean { background:#e0f7fa; color:#006064; border-color:#b2ebf2; }
        .view-mountain { background:#f1f8e9; color:#33691e; border-color:#c5e1a5; }
        .view-city { background:#ede7f6; color:#4527a0; border-color:#d1c4e9; }
        .heading-actions { display:flex; align-items:center; justify-content:flex-end; flex-wrap:wrap; gap:10px; }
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
        .detail-layout {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 24px;
        }
        @media (max-width: 900px) {
            .detail-layout { grid-template-columns: 1fr; }
        }
        .info-row {
            display: flex;
            justify-content: space-between;
            padding: 12px 0;
            border-bottom: 1px solid #f0f4f2;
            font-size: 14px;
        }
        .info-label {
            color: #6b7a70;
            font-weight: 500;
        }
        .info-val {
            font-weight: 700;
            color: #222831;
            text-align: right;
        }
        .amenity-chip {
            display: inline-flex;
            align-items: center;
            gap: 8px;
            padding: 8px 14px;
            background: #f8faf9;
            border: 1px solid #e2ebe5;
            border-radius: 8px;
            font-size: 13px;
            color: #2b3a33;
            font-weight: 600;
        }
        .amenity-chip i {
            color: #557c56;
            font-size: 18px;
        }
        .room-calendar { margin-top:24px; padding:20px; }
        .room-calendar-toolbar { display:flex; justify-content:space-between; align-items:center; gap:12px; flex-wrap:wrap; margin-bottom:16px; }
        .room-calendar-title { margin:0; color:#222831; font-size:18px; }
        .room-calendar-actions,.room-calendar-views { display:flex; align-items:center; gap:6px; flex-wrap:wrap; }
        .room-calendar button { border:1px solid #d9e2dc; border-radius:7px; background:#fff; color:#34423a; padding:7px 11px; font:600 12px 'DM Sans',sans-serif; cursor:pointer; }
        .room-calendar button:hover,.room-calendar button.active { background:#557c56; border-color:#557c56; color:#fff; }
        .room-calendar-period { min-width:190px; text-align:center; color:#26352d; font-weight:700; font-size:14px; }
        .room-calendar-clock { color:#64746b; font-size:12px; white-space:nowrap; }
        .room-calendar-legend { display:flex; flex-wrap:wrap; gap:8px 16px; margin-bottom:14px; color:#526259; font-size:12px; }
        .room-calendar-legend span { display:inline-flex; align-items:center; gap:6px; }
        .room-calendar-dot { width:10px; height:10px; border-radius:3px; display:inline-block; }
        .room-calendar-board { min-height:160px; }
        .room-calendar-schedule-scroll { overflow:auto; max-height:680px; border-radius:14px; background:#fff; }
        .room-calendar-schedule { --calendar-day-count:7; display:grid; grid-template-columns:68px repeat(var(--calendar-day-count),minmax(120px,1fr)); min-width:calc(68px + var(--calendar-day-count) * 120px); }
        .room-calendar-corner,.room-calendar-day-heading { position:sticky; top:0; z-index:4; height:62px; box-sizing:border-box; background:#f8fafc; border-bottom:1px solid #d8e0e9; }
        .room-calendar-corner { left:0; display:flex; align-items:flex-end; justify-content:center; padding-bottom:8px; color:#536273; font-size:11px; }
        .room-calendar-day-heading { display:flex; flex-direction:column; align-items:center; justify-content:center; border-left:1px solid #d8e0e9; color:#1e293b; }
        .room-calendar-day-heading span { font-size:11px; text-transform:uppercase; color:#64748b; }
        .room-calendar-day-heading strong { margin-top:2px; font-size:20px; font-weight:500; }
        .room-calendar-day-heading.is-today strong { display:grid; place-items:center; width:34px; height:34px; border-radius:50%; background:#2563eb; color:white; }
        .room-calendar-hour-labels { position:sticky; left:0; z-index:2; background:#fff; height:1152px; }
        .room-calendar-hour-label { height:48px; box-sizing:border-box; padding:3px 9px 0 0; text-align:right; color:#64748b; font-size:11px; }
        .room-calendar-day-column { height:1152px; position:relative; border-left:1px solid #d8e0e9; background-image:repeating-linear-gradient(to bottom,transparent 0,transparent 47px,#d8e0e9 47px,#d8e0e9 48px); }
        .room-calendar-timeline-event { position:absolute; left:4px; right:4px; z-index:1; box-sizing:border-box; min-height:24px; padding:5px 7px; border-radius:7px; color:#fff; overflow:hidden; font-size:11px; line-height:1.3; font-weight:700; cursor:default; }
        .room-calendar-timeline-event small { display:block; font-size:10px; font-weight:500; }
        .room-calendar-now-line { position:absolute; z-index:3; left:0; right:0; height:2px; background:#ea4335; pointer-events:none; }
        .room-calendar-now-line:before { content:""; position:absolute; left:-5px; top:-4px; width:10px; height:10px; background:#ea4335; border-radius:50%; }
        .room-calendar-month { display:grid; grid-template-columns:repeat(7,minmax(0,1fr)); border-top:1px solid #e5ebe7; border-left:1px solid #e5ebe7; }
        .room-calendar-weekday,.room-calendar-day { border-right:1px solid #e5ebe7; border-bottom:1px solid #e5ebe7; }
        .room-calendar-weekday { padding:9px 6px; text-align:center; color:#718078; background:#f8faf9; font-size:11px; font-weight:700; }
        .room-calendar-day { min-height:105px; padding:7px; overflow:hidden; }
        .room-calendar-day.other-month { background:#fafbfa; color:#a5ada8; }
        .room-calendar-day-number { font-size:12px; font-weight:700; margin-bottom:5px; }
        .room-calendar-event { display:block; width:100%; box-sizing:border-box; margin:3px 0; padding:4px 6px; border:0!important; border-radius:4px!important; text-align:left; overflow:hidden; white-space:nowrap; text-overflow:ellipsis; color:#fff!important; font:600 10px 'DM Sans',sans-serif!important; cursor:default!important; }
        .room-calendar-more { color:#65746a; font-size:10px; padding:2px 4px; }
        .room-calendar-year { display:grid; grid-template-columns:repeat(3,minmax(0,1fr)); gap:12px; }
        .room-calendar-year-month { border:1px solid #e5ebe7; border-radius:8px; padding:12px; background:#fff; }
        .room-calendar-year-month h4 { margin:0 0 8px; font-size:13px; color:#26352d; }
        .room-calendar-mini-grid { display:grid; grid-template-columns:repeat(7,1fr); gap:3px; text-align:center; font-size:10px; }
        .room-calendar-mini-day { position:relative; padding:3px 0; color:#425166; }
        .room-calendar-mini-day.has-event:after { content:""; position:absolute; width:4px; height:4px; border-radius:50%; background:#2563eb; bottom:0; left:calc(50% - 2px); }
        .room-calendar-empty { padding:22px; text-align:center; color:#738078; border:1px dashed #d9e2dc; border-radius:8px; }
        @media(max-width:700px) { .room-calendar { padding:14px; } .room-calendar-year { grid-template-columns:repeat(2,minmax(0,1fr)); } .room-calendar-period { min-width:0; } }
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
                <jsp:param name="pageTitle" value="Hồ Sơ Chi Tiết Phòng ${phong.maPhong}" />
            </jsp:include>

            <section class="content" style="padding: 28px;">
                <div class="page-heading">
                    <div>
                        <div class="eyebrow" style="font-size: 11px; font-weight: 700; color: #557c56; letter-spacing: 2px;">HỒ SƠ PHÒNG NGHỈ HOÀNG GIA</div>
                        <h1 style="font-size: 24px; font-weight: 800; color: #222831; margin: 4px 0;">Phòng ${phong.maPhong}</h1>
                        <p style="color: #6b7a70; font-size: 13px; margin: 0;">Thông tin chi tiết về không gian, tầm nhìn, phân loại phòng và danh mục tiện nghi trang bị.</p>
                    </div>
                    <div class="heading-actions">
                        <a href="${pageContext.request.contextPath}/quan-ly-phong/view" class="btn btn-ghost">
                            <i class='bx bx-arrow-back'></i> Quay lại
                        </a>
                        <a href="${pageContext.request.contextPath}/dat-phong?action=timPhong&amp;idPhong=${phong.id}" class="btn btn-success">
                            <i class='bx bx-calendar-plus'></i> Tạo đặt phòng
                        </a>
                        <a href="${pageContext.request.contextPath}/quan-ly-phong/view-update?id=${phong.id}" class="btn btn-primary">
                            <i class='bx bx-edit-alt'></i> Sửa thông tin
                        </a>
                    </div>
                </div>

                <div class="detail-layout">
                    <!-- Cột 1: Thông số phòng -->
                    <div class="card">
                        <h3 style="font-size: 16px; font-weight: 700; color: #222831; margin-bottom: 16px; display: flex; align-items: center; gap: 8px;">
                            <i class='bx bx-info-circle' style="color: #557c56;"></i> Thông Số Cơ Bản
                        </h3>

                        <div class="info-row">
                            <span class="info-label">Mã số phòng:</span>
                            <span class="info-val">${phong.maPhong}</span>
                        </div>
                        <div class="info-row">
                            <span class="info-label">Tòa nhà:</span>
                            <c:set var="tenToaNhaHienThi" value="${toaNha != null ? toaNha.ten : 'Chưa phân bổ'}"/>
                            <c:if test="${fn:startsWith(tenToaNhaHienThi, 'Tòa ')}">
                                <c:set var="tenToaNhaHienThi" value="${fn:substring(tenToaNhaHienThi, 4, fn:length(tenToaNhaHienThi))}"/>
                            </c:if>
                            <span class="info-val">Tòa <c:out value="${tenToaNhaHienThi}"/> (<c:out value="${toaNha != null ? toaNha.maToaNha : ''}"/>)</span>
                        </div>
                        <div class="info-row">
                            <span class="info-label">Tầng:</span>
                            <span class="info-val">Tầng ${tang != null ? tang.soTang : 'N/A'}</span>
                        </div>
                        <div class="info-row">
                            <span class="info-label">Loại phòng:</span>
                            <span class="info-val">${loaiPhong != null ? loaiPhong.ten : 'Chưa phân loại'}</span>
                        </div>
                        <div class="info-row">
                            <span class="info-label">Giá niêm yết mỗi đêm:</span>
                            <span class="info-val" style="color: #b78103; font-size: 16px;">
                                <c:choose><c:when test="${loaiPhong != null}"><fmt:formatNumber value="${loaiPhong.giaMoiDem}" type="currency" currencySymbol="₫" maxFractionDigits="0"/></c:when><c:otherwise>—</c:otherwise></c:choose>
                            </span>
                        </div>
                        <div class="info-row">
                            <span class="info-label">Đánh giá trung bình:</span>
                            <span class="info-val" style="color:#c8102e;">
                                <c:choose>
                                    <c:when test="${not empty listDanhGiaPhong}">
                                        <strong><c:out value="${diemTrungBinhDanhGia}"/> / 5</strong>
                                        <span aria-label="5 sao" style="letter-spacing:2px;">★★★★★</span>
                                        <small class="text-muted">(${fn:length(listDanhGiaPhong)} đánh giá)</small>
                                    </c:when>
                                    <c:otherwise><span class="text-muted">Chưa có đánh giá</span></c:otherwise>
                                </c:choose>
                            </span>
                        </div>
                        <div class="info-row">
                            <span class="info-label">Tầm nhìn (View):</span>
                            <c:choose>
                                <c:when test="${phong.ghiChu == 'Mountain View' || phong.ghiChu == 'Hướng núi (Mountain View)' || phong.ghiChu == 'Hướng núi'}"><span class="view-pill view-mountain"><i class='bx bx-landscape'></i> Hướng núi</span></c:when>
                                <c:when test="${phong.ghiChu == 'City View' || phong.ghiChu == 'Hướng thành phố (City View)' || phong.ghiChu == 'Hướng phố'}"><span class="view-pill view-city"><i class='bx bx-buildings'></i> Hướng thành phố</span></c:when>
                                <c:when test="${phong.ghiChu == 'Ocean View' || phong.ghiChu == 'Hướng biển (Ocean View)' || phong.ghiChu == 'Hướng biển'}"><span class="view-pill view-ocean"><i class='bx bx-water'></i> Hướng biển</span></c:when>
                                <c:otherwise><span class="info-val">${phong.ghiChu}</span></c:otherwise>
                            </c:choose>
                        </div>
                        <div class="info-row" style="border-bottom: none;">
                            <span class="info-label">Trạng thái hiện tại:</span>
                            <span class="info-val">
                                <c:choose>
                                    <c:when test="${phong.trangThai == 'SAN_SANG' || phong.trangThai == 'Sẵn sàng'}"><span style="color:#2e7d32;">● Sẵn sàng đón khách</span></c:when>
                                    <c:when test="${phong.trangThai == 'GIU_CHO' || phong.trangThai == 'Giữ chỗ'}"><span style="color:#8e24aa;">● Giữ chỗ (Đã đặt trước)</span></c:when>
                                    <c:when test="${phong.trangThai == 'DANG_O' || phong.trangThai == 'Đang ở'}"><span style="color:#1565c0;">● Khách đang lưu trú</span></c:when>
                                    <c:when test="${phong.trangThai == 'CAN_DON' || phong.trangThai == 'Cần dọn'}"><span style="color:#f57f17;">● Chờ dọn phòng</span></c:when>
                                    <c:when test="${phong.trangThai == 'BAO_TRI' || phong.trangThai == 'Bảo trì'}"><span style="color:#c62828;">● Đang bảo trì</span></c:when>
                                    <c:otherwise><span>${phong.trangThai}</span></c:otherwise>
                                </c:choose>
                            </span>
                        </div>
                    </div>

                    <!-- Cột 2: Tiện nghi setup đi kèm -->
                    <div class="card">
                        <h3 style="font-size: 16px; font-weight: 700; color: #222831; margin-bottom: 16px; display: flex; align-items: center; gap: 8px;">
                            <i class='bx bx-spa' style="color: #557c56;"></i> Tiện Nghi & Dịch Vụ Miễn Phí Đi Kèm
                        </h3>
                        <p style="font-size: 13px; color: #6b7a70; margin-bottom: 16px;">Số lượng tiện nghi đang được trang bị trong phòng.</p>

                        <div style="display: flex; flex-wrap: wrap; gap: 10px;">
                            <c:choose>
                                <c:when test="${not empty listTienNghi}">
                                    <c:forEach items="${listTienNghi}" var="tn">
                                        <div class="amenity-chip">
                                            <i class='bx bx-check-shield'></i> <c:out value="${tn.tenTienNghi}"/> (x${soLuongTienNghiPhong[tn.id] == null ? 1 : soLuongTienNghiPhong[tn.id]})
                                        </div>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise><p>Chưa có tiện nghi nào được gán cho phòng này trong cơ sở dữ liệu.</p></c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </div>

                <div class="card room-calendar" id="roomBookingCalendar">
                    <div class="room-calendar-toolbar">
                        <div>
                            <h3 class="room-calendar-title">Lịch đặt phòng · Phòng <c:out value="${phong.maPhong}"/></h3>
                            <div style="margin-top:4px;color:#718078;font-size:12px">Lịch chỉ xem; di chuột lên một đơn để xem mã và thông tin cơ bản.</div>
                        </div>
                        <div class="room-calendar-actions">
                            <button type="button" data-calendar-nav="prev" aria-label="Kỳ trước"><i class='bx bx-chevron-left'></i></button>
                            <button type="button" data-calendar-nav="today">Hôm nay</button>
                            <button type="button" data-calendar-nav="next" aria-label="Kỳ tiếp"><i class='bx bx-chevron-right'></i></button>
                            <span class="room-calendar-period" id="roomCalendarPeriod"></span>
                            <span class="room-calendar-clock" id="roomCalendarClock" aria-live="off"></span>
                        </div>
                        <div class="room-calendar-views" role="group" aria-label="Chế độ xem lịch">
                            <button type="button" data-calendar-view="week" class="active">Tuần</button>
                            <button type="button" data-calendar-view="day">Ngày</button>
                            <button type="button" data-calendar-view="month">Tháng</button>
                            <button type="button" data-calendar-view="year">Năm</button>
                        </div>
                    </div>
                    <div class="room-calendar-legend" aria-label="Chú giải trạng thái">
                        <span><i class="room-calendar-dot" style="background:#9333ea"></i>Tạm giữ</span>
                        <span><i class="room-calendar-dot" style="background:#2563eb"></i>Đã xác nhận</span>
                        <span><i class="room-calendar-dot" style="background:#0f766e"></i>Khách đang lưu trú</span>
                        <span><i class="room-calendar-dot" style="background:#64748b"></i>Đã trả phòng</span>
                        <span><i class="room-calendar-dot" style="background:#dc2626"></i>Đã hủy / Không thành công</span>
                        <span><i class="room-calendar-dot" style="background:#f97316"></i>Không đến</span>
                    </div>
                    <div class="room-calendar-board" id="roomCalendarBoard" aria-live="polite"></div>
                    <div id="roomCalendarData" hidden>
                        <c:forEach items="${lichDatPhong}" var="ct">
                            <span class="room-calendar-source"
                                  data-code="${fn:escapeXml(ct.datPhong.maDatPhong)}"
                                  data-customer="${fn:escapeXml(ct.datPhong.khachHang.hoTen)}"
                                  data-start="${ct.thoiGianCheckIn != null ? ct.thoiGianCheckIn : ct.datPhong.thoiGianNhanPhong}"
                                  data-end="${ct.thoiGianCheckOut != null ? ct.thoiGianCheckOut : ct.datPhong.thoiGianTraPhong}"
                                  data-status="${fn:escapeXml(ct.trangThaiHienThi)}"
                                  data-total="${ct.datPhong.tongTien}"></span>
                        </c:forEach>
                    </div>
                </div>

                <div class="card" style="margin-top:24px; padding:20px;">
                    <h3 style="margin-bottom:14px; color:#222831;">Lịch đặt phòng</h3>
                    <div style="overflow-x:auto"><table class="table" style="width:100%">
                        <thead><tr><th>Mã đơn</th><th>Khách hàng</th><th>Nhận phòng</th><th>Trả phòng</th><th>Trạng thái</th><th></th></tr></thead>
                        <tbody><c:forEach items="${lichDatPhong}" var="ct"><tr>
                            <td><c:out value="${ct.datPhong.maDatPhong}"/></td>
                            <td><c:out value="${ct.datPhong.khachHang.hoTen}"/></td>
                            <td><c:out value="${ct.nhanPhongLichHienThi}"/></td><td><c:out value="${ct.traPhongLichHienThi}"/></td>
                            <td><c:out value="${ct.trangThaiHienThi}"/></td>
                            <td><a class="btn btn-ghost" href="${pageContext.request.contextPath}/dat-phong?action=chiTiet&id=${ct.datPhong.id}">Chi tiết đơn</a></td>
                        </tr></c:forEach><c:if test="${empty lichDatPhong}"><tr><td colspan="6">Chưa có lịch đặt phòng.</td></tr></c:if></tbody>
                    </table></div>
                </div>

                <div class="card" style="margin-top:24px; padding:20px;">
                    <h3 style="margin-bottom:14px; color:#222831;">Đánh giá của khách</h3>
                    <c:forEach items="${listDanhGiaPhong}" var="dg"><article style="padding:12px 0; border-bottom:1px solid #eee">
                        <strong><c:choose><c:when test="${not dg.anDanh or nhanVienXemDanhTinh}"><c:out value="${dg.khachHang.hoTen}"/></c:when><c:otherwise>Khách hàng ẩn danh</c:otherwise></c:choose></strong>
                        · ${dg.diemDanhGia}/5 <span class="text-muted">· ${dg.ngayDanhGiaHienThi}</span>
                        <p style="margin:6px 0"><c:out value="${dg.binhLuan}"/></p>
                    </article></c:forEach>
                    <c:if test="${empty listDanhGiaPhong}"><p>Phòng chưa có đánh giá hiển thị.</p></c:if>
                    <c:if test="${coTheDanhGia}">
                        <form action="${pageContext.request.contextPath}/quan-ly-danh-gia/add" method="post" class="form-grid" style="margin-top:16px">
                            <input type="hidden" name="idPhong" value="${phong.id}">
                            <div class="form-group"><label>Điểm đánh giá</label><select class="form-control" name="diemDanhGia" required><option value="5">5 sao</option><option value="4">4 sao</option><option value="3">3 sao</option><option value="2">2 sao</option><option value="1">1 sao</option></select></div>
                            <div class="form-group"><label>Bình luận</label><input class="form-control" name="binhLuan" maxlength="1000" required></div>
                            <div class="form-group" style="align-self:end"><button class="btn btn-primary" type="submit">Gửi đánh giá</button></div>
                        </form>
                    </c:if>
                    <c:if test="${not empty sessionScope.currentKhachHang and not coTheDanhGia}"><p class="text-muted" style="margin-top:14px">Bạn chỉ có thể đánh giá sau khi đã check-out phòng này.</p></c:if>
                </div>
            </section>

            <!-- FOOTER DÙNG CHUNG -->
            <jsp:include page="/layout/footer.jsp" />
        </main>
    </div>
    <script src="${pageContext.request.contextPath}/js/room-booking-calendar.js?v=20261216-2"></script>
</body>
</html>
