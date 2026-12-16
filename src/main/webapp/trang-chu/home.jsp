<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Sơ đồ đặt phòng — The Royal Hotel</title>

    <!-- CSS chính chuẩn mực của The Royal Hotel -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/main.css?v=20261203-2">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/royal-jsp.css?v=20261203-1">
    <!-- Boxicons -->
    <link href="https://unpkg.com/boxicons@2.1.4/css/boxicons.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/boxicons@2.1.4/css/boxicons.min.css" rel="stylesheet">

    <style>
        html, body {
            margin: 0;
            padding: 0;
            width: 100%;
            overflow-x: hidden;
            font-family: 'DM Sans', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
            background: var(--bg-body);
        }

        .app-shell {
            display: flex;
            width: 100%;
            max-width: 100%;
            min-height: 100vh;
            overflow-x: hidden;
            background: var(--bg-body);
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
            background: var(--bg-body);
        }

        .content {
            padding: 20px 24px 48px;
            flex: 1;
            width: 100%;
            max-width: 100%;
            box-sizing: border-box;
            overflow-x: hidden;
        }

        /* Thẻ thống kê KPI Dashboard */
        .stats-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
            gap: 16px;
            margin-bottom: 24px;
            display: none;
        }

        .stat-card {
            background: #fff;
            padding: 18px 20px;
            border-radius: 12px;
            border: 1px solid #e5ebe7;
            box-shadow: 0 2px 8px rgba(0,0,0,0.02);
            display: flex;
            align-items: center;
            gap: 16px;
        }

        .stat-icon {
            width: 48px;
            height: 48px;
            border-radius: 10px;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 24px;
            flex-shrink: 0;
        }
        .icon-total { background: #eaf1ed; color: #557c56; }
        .icon-ready { background: #e8f5e9; color: #2e7d32; }
        .icon-reserved { background: #f3e5f5; color: #8e24aa; }
        .icon-occupied { background: #e3f2fd; color: #1565c0; }
        .icon-cleaning { background: #fff8e1; color: #f57f17; }
        .icon-maintain { background: #ffebee; color: #c62828; }

        .stat-val { font-size: 22px; font-weight: 800; color: #222831; margin-bottom: 2px; }
        .stat-name { font-size: 12px; font-weight: 600; color: #6b7a70; }

        /* Bộ lọc & Tìm kiếm */
        .filter-card {
            background: #fff;
            padding: 20px;
            border-radius: 12px;
            border: 1px solid #e5ebe7;
            margin-bottom: 24px;
            box-sizing: border-box;
        }

        .filter-grid {
            display: grid;
            grid-template-columns: repeat(5, minmax(0, 1fr));
            gap: 16px;
            align-items: start;
        }

        .filter-group {
            min-width: 0;
        }

        .filter-group label {
            display: block;
            font-size: 12px;
            font-weight: 700;
            color: #2b3a33;
            line-height: 1.4;
            margin-bottom: 8px;
            min-height: 18px;
        }

        .form-select, .form-input-sm {
            width: 100%;
            padding: 10px 12px;
            border: 1px solid #d4ddd7;
            border-radius: 8px;
            font-size: 13px;
            min-height: 42px;
            color: #222831;
            box-sizing: border-box;
            background: #fafcfb;
            outline: none;
        }

        .form-select:focus, .form-input-sm:focus {
            border-color: #557c56;
            background: #fff;
            box-shadow: 0 0 0 3px rgba(85, 124, 86, 0.12);
        }

        .filter-actions {
            display: flex;
            align-items: end;
            align-self: end;
            gap: 8px;
        }

        .filter-actions .btn-primary {
            flex: 1;
            justify-content: center;
            min-height: 42px;
        }

        .filter-actions .btn-ghost {
            width: 42px;
            min-width: 42px;
            min-height: 42px;
            justify-content: center;
        }

        .price-range-filter { grid-column: span 3; min-width:0; display:grid; grid-template-columns:minmax(0,1fr) 42px; column-gap:12px; align-items:end; }
        .price-range-filter > label, .price-range-values, .price-range-slider { grid-column:1; }
        .price-range-filter > label { grid-row:1; }
        .price-range-values { grid-row:2; }
        .price-range-slider { grid-row:3; }
        .price-range-filter .filter-actions { grid-column:2; grid-row:1 / 4; align-self:start; margin-top:26px; padding-bottom:0; }
        .price-range-values { display:flex; align-items:center; gap:8px; margin-bottom:4px; color:#222831; font-size:12px; font-weight:700; }
        .price-range-values output { flex:1; min-width:0; min-height:36px; display:flex; align-items:center; justify-content:flex-end; padding:6px 9px; border:1px solid #d4ddd7; border-radius:8px; background:#fff; text-align:right; white-space:nowrap; box-sizing:border-box; }
        .price-range-slider { position:relative; height:20px; margin:0 10px; }
        .price-range-track { position:absolute; top:7px; right:0; left:0; height:6px; border-radius:6px; background:#dce5df; }
        .price-range-slider input[type="range"] { position:absolute; inset:0; width:100%; height:20px; margin:0; padding:0; border:0; outline:0; appearance:none; pointer-events:none; background:transparent; box-shadow:none; }
        .price-range-slider input[type="range"]:focus { outline:0; box-shadow:none; }
        .price-range-slider input[type="range"]::-webkit-slider-runnable-track { height:5px; background:transparent; }
        .price-range-slider input[type="range"]::-moz-range-track { height:5px; background:transparent; }
        .price-range-slider input[type="range"]::-webkit-slider-thumb { width:18px; height:18px; margin-top:-6px; appearance:none; pointer-events:auto; border:2px solid #fff; border-radius:50%; background:#557c56; box-shadow:0 1px 5px #0003; cursor:pointer; }
        .price-range-slider input[type="range"]::-moz-range-thumb { width:16px; height:16px; pointer-events:auto; border:2px solid #fff; border-radius:50%; background:#557c56; box-shadow:0 1px 5px #0003; cursor:pointer; }
        .price-range-slider input[type="range"]:focus-visible::-webkit-slider-thumb { box-shadow:0 0 0 4px rgba(85,124,86,.2),0 1px 5px #0003; }
        .price-range-slider input[type="range"]:focus-visible::-moz-range-thumb { box-shadow:0 0 0 4px rgba(85,124,86,.2),0 1px 5px #0003; }

        @media (max-width: 1100px) {
            .filter-grid {
                grid-template-columns: repeat(2, minmax(0, 1fr));
            }
            .price-range-filter { grid-column:span 2; }
        }

        @media (max-width: 768px) {
            .main-area {
                margin-left: 0;
                width: 100%;
                max-width: 100%;
            }

            .filter-grid {
                grid-template-columns: 1fr;
                gap: 12px;
            }

            .price-range-filter { grid-column:span 1; grid-template-columns:minmax(0,1fr) 42px; }

            .filter-card {
                padding: 16px;
            }
        }

        /* Chuyển đổi tòa nhà Tabs */
        .building-tabs {
            display: flex;
            gap: 8px;
            background: #eef2ef;
            padding: 4px;
            border-radius: 10px;
            margin-bottom: 16px;
            width: fit-content;
        }

        .b-tab {
            padding: 8px 18px;
            border-radius: 8px;
            font-size: 13px;
            font-weight: 700;
            color: #49584e;
            text-decoration: none;
            transition: all 0.2s ease;
            display: flex;
            align-items: center;
            gap: 6px;
        }

        .b-tab.active {
            background: #557c56;
            color: #ffffff;
            box-shadow: 0 2px 6px rgba(85, 124, 86, 0.3);
        }

        /* Ma trận sơ đồ phòng */
        .matrix-container {
            background: #fff;
            border-radius: 14px;
            border: 1px solid #e5ebe7;
            padding: 18px 20px;
            margin-bottom: 28px;
            width: 100%;
            max-width: 100%;
            box-sizing: border-box;
            box-shadow: 0 2px 10px rgba(0, 0, 0, 0.02);
        }

        .matrix-legend {
            display: flex;
            gap: 20px;
            margin-bottom: 20px;
            flex-wrap: wrap;
            font-size: 12.5px;
            color: #49584e;
            font-weight: 600;
            padding-bottom: 14px;
            border-bottom: 1px solid #f0f4f2;
        }

        .legend-item { display: flex; align-items: center; gap: 7px; }
        .legend-dot { width: 12px; height: 12px; border-radius: 3px; display: inline-block; flex-shrink: 0; }
        .dot-ready { background: #2e7d32; }
        .dot-reserved { background: #8e24aa; }
        .dot-occupied { background: #1565c0; }
        .dot-cleaning { background: #f57f17; }
        .dot-maintain { background: #c62828; }

        /* Quick Floor Filter Tabs */
        .floor-tabs-bar {
            display: flex;
            gap: 8px;
            flex-wrap: wrap;
            padding-bottom: 12px;
            margin-bottom: 16px;
            border-bottom: 1px dashed #e5ebe7;
            width: 100%;
            box-sizing: border-box;
        }

        .floor-tab-btn {
            padding: 6px 13px;
            border-radius: 8px;
            font-size: 12px;
            font-weight: 700;
            background: #f4f7f5;
            color: #49584e;
            border: 1px solid #dce5df;
            cursor: pointer;
            white-space: nowrap;
            transition: all 0.2s ease;
        }

        .floor-tab-btn:hover {
            background: #eaf1ed;
            color: #2b3a33;
            border-color: #557c56;
        }

        .floor-tab-btn.active {
            background: #557c56;
            color: #ffffff;
            border-color: #557c56;
            box-shadow: 0 2px 6px rgba(85, 124, 86, 0.3);
        }

        .floor-row {
            display: flex;
            align-items: stretch;
            gap: 10px;
            padding: 8px 0;
            border-bottom: 1px solid #f0f4f2;
            transition: all 0.2s ease;
            width: 100%;
            min-width: 0;
            box-sizing: border-box;
        }

        .floor-row[hidden], .room-box[hidden] {
            display: none !important;
        }

        .floor-row:last-child {
            border-bottom: none;
        }

        .floor-label {
            width: 72px;
            min-width: 72px;
            font-size: 11.5px;
            font-weight: 800;
            color: #222831;
            background: #f4f7f5;
            padding: 8px 4px;
            border-radius: 10px;
            text-align: center;
            flex-shrink: 0;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            gap: 3px;
            border: 1px solid #e2ece5;
            box-sizing: border-box;
        }

        .floor-label i {
            font-size: 16px;
            color: #557c56;
        }

        .floor-rooms {
            display: grid;
            grid-template-columns: repeat(5, minmax(0, 1fr));
            gap: 8px;
            flex: 1;
            min-width: 0;
            width: 100%;
            box-sizing: border-box;
        }

        .room-box {
            padding: 8px 10px;
            border-radius: 9px;
            border: 1px solid #dce5df;
            background: #ffffff;
            cursor: pointer;
            transition: all 0.25s cubic-bezier(0.16, 1, 0.3, 1);
            position: relative;
            display: flex;
            flex-direction: column;
            justify-content: space-between;
            min-height: 74px;
            box-sizing: border-box;
            min-width: 0;
            overflow: hidden;
        }

        .room-box:hover {
            transform: translateY(-2px);
            box-shadow: 0 4px 14px rgba(0,0,0,0.08);
            border-color: #557c56;
        }

        .room-box.st-ready {
            border-left: 4px solid #2e7d32;
            background: #ffffff;
        }
        .room-box.st-ready:hover {
            background: #f9fdfa;
        }

        .room-box.st-reserved {
            border-left: 4px solid #8e24aa;
            background: #fdfaff;
        }
        .room-box.st-reserved:hover {
            background: #f8f0fc;
        }

        .room-box.st-occupied {
            border-left: 4px solid #1565c0;
            background: #f8fbff;
        }
        .room-box.st-occupied:hover {
            background: #f0f6ff;
        }

        .room-box.st-cleaning {
            border-left: 4px solid #f57f17;
            background: #fffdf7;
        }
        .room-box.st-cleaning:hover {
            background: #fff8e8;
        }

        .room-box.st-maintain {
            border-left: 4px solid #c62828;
            background: #fff9f9;
        }
        .room-box.st-maintain:hover {
            background: #fff0f0;
        }

        .r-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 3px;
            gap: 4px;
            min-width: 0;
        }

        .r-code {
            font-size: 13px;
            font-weight: 800;
            color: #222831;
            letter-spacing: 0.3px;
            white-space: nowrap;
        }

        .r-badge {
            font-size: 9px;
            font-weight: 700;
            padding: 2px 5px;
            border-radius: 8px;
            display: inline-flex;
            align-items: center;
            gap: 2px;
            white-space: nowrap;
            flex-shrink: 0;
        }
        .badge-ready { background: #e8f5e9; color: #2e7d32; }
        .badge-reserved { background: #f3e5f5; color: #8e24aa; }
        .badge-occupied { background: #e3f2fd; color: #1565c0; }
        .badge-cleaning { background: #fff8e1; color: #f57f17; }
        .badge-maintain { background: #ffebee; color: #c62828; }

        .r-type {
            font-size: 10.5px;
            color: #49584e;
            font-weight: 500;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
            margin-bottom: 4px;
            min-width: 0;
        }

        .r-footer {
            display: flex;
            justify-content: space-between;
            align-items: center;
            font-size: 10px;
            padding-top: 4px;
            border-top: 1px dashed rgba(0,0,0,0.06);
            min-width: 0;
            gap: 4px;
        }

        .r-view {
            font-weight: 600;
            color: #006064;
            display: inline-flex;
            align-items: center;
            gap: 2px;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
            min-width: 0;
            flex: 1;
        }

        .r-price {
            font-weight: 800;
            color: #b78103;
            white-space: nowrap;
            flex-shrink: 0;
            font-size: 10.5px;
        }

        /* ================================================================= */
        /* RIGHT SIDE PANEL (DRAWER CHI TIẾT PHÒNG BÊN PHẢI MÀN HÌNH)        */
        /* ================================================================= */
        .drawer-backdrop {
            display: none;
            position: fixed;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            background: rgba(0, 0, 0, 0.4);
            z-index: 1040;
            transition: opacity 0.3s ease;
        }

        .drawer-backdrop.open {
            display: block;
        }

        .right-drawer {
            position: fixed;
            top: 0;
            right: 0;
            bottom: 0;
            width: 440px;
            max-width: 90vw;
            height: 100vh;
            background: #ffffff;
            box-shadow: -8px 0 35px rgba(0, 0, 0, 0.18);
            z-index: 1050;
            transform: translateX(100%);
            transition: transform 0.3s cubic-bezier(0.16, 1, 0.3, 1);
            display: flex;
            flex-direction: column;
            box-sizing: border-box;
            overflow: hidden;
        }

        .right-drawer.open {
            transform: translateX(0);
        }

        .drawer-header {
            padding: 20px 24px;
            background: #222831;
            color: #ffffff;
            display: flex;
            justify-content: space-between;
            align-items: center;
            border-bottom: 2px solid #557c56;
        }

        .drawer-title {
            font-size: 16px;
            font-weight: 800;
            letter-spacing: 0.5px;
            margin: 0;
            display: flex;
            align-items: center;
            gap: 8px;
        }

        /* Global heading styles set a dark color, which disappears on this dark header. */
        .drawer-header .drawer-title {
            color: #ffffff;
        }

        .drawer-close {
            background: none;
            border: none;
            color: #aeb8b3;
            font-size: 24px;
            cursor: pointer;
            padding: 4px;
            display: flex;
            align-items: center;
            justify-content: center;
            transition: color 0.2s;
        }

        .drawer-close:hover {
            color: #ffffff;
        }

        .drawer-body {
            padding: 24px;
            overflow-y: auto;
            flex: 1;
            display: flex;
            flex-direction: column;
            gap: 18px;
        }

        .drawer-card {
            background: #f8faf9;
            border: 1px solid #e2ebe5;
            border-radius: 10px;
            padding: 16px;
        }

        .drawer-info-row {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 6px 0;
            font-size: 13px;
            border-bottom: 1px solid #edf2ef;
        }

        .drawer-info-row:last-child {
            border-bottom: none;
        }

        .drawer-info-label {
            color: #6b7a70;
            font-weight: 500;
        }

        .drawer-info-val {
            color: #222831;
            font-weight: 700;
        }

        .amenity-pill-list {
            display: flex;
            flex-wrap: wrap;
            gap: 6px;
            margin-top: 8px;
        }

        .amenity-pill-item {
            background: #ffffff;
            border: 1px solid #d4ddd7;
            padding: 4px 10px;
            border-radius: 16px;
            font-size: 11px;
            font-weight: 600;
            color: #3d4a41;
            display: inline-flex;
            align-items: center;
            gap: 4px;
        }

        /* Phân trang chuẩn */
        .pagination-container {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 14px 20px;
            border-top: 1px solid #eef2ef;
            background: #ffffff;
            flex-wrap: wrap;
            gap: 10px;
        }

        .page-link-btn {
            padding: 6px 12px;
            border: 1px solid #d4ddd7;
            border-radius: 6px;
            text-decoration: none;
            color: #333333;
            font-size: 12px;
            font-weight: 600;
            background: #ffffff;
            transition: all 0.2s;
        }

        .page-link-btn:hover {
            border-color: #557c56;
            color: #557c56;
        }

        .page-link-btn.active {
            background: #557c56;
            border-color: #557c56;
            color: #ffffff;
        }

        /* Keep the room map and its detail drawer readable in dark mode. */
        body.dark-mode .filter-card,
        body.dark-mode .matrix-container {
            background: var(--surface, #393e46) !important;
            color: var(--text-main, #eeeeee);
            border-color: var(--border-color, #6d9886) !important;
        }

        body.dark-mode .filter-group label,
        body.dark-mode .matrix-container h2,
        body.dark-mode .matrix-container h3,
        body.dark-mode .matrix-legend,
        body.dark-mode .price-range-values {
            color: var(--text-main, #eeeeee) !important;
        }

        body.dark-mode .form-input-sm,
        body.dark-mode .form-select,
        body.dark-mode .right-drawer input:not([type="checkbox"]),
        body.dark-mode .right-drawer select,
        body.dark-mode .right-drawer textarea {
            background-color: #222831 !important;
            color: #eeeeee !important;
            border-color: #6d9886 !important;
        }

        body.dark-mode .building-tabs {
            background: #222831;
        }

        body.dark-mode .b-tab:not(.active),
        body.dark-mode .floor-tab-btn:not(.active) {
            background: #303740;
            color: #eeeeee;
            border-color: #56645e;
        }

        body.dark-mode .b-tab:not(.active):hover,
        body.dark-mode .floor-tab-btn:not(.active):hover {
            background: #414b54;
            color: #ffffff;
        }

        body.dark-mode .matrix-legend,
        body.dark-mode .floor-tabs-bar,
        body.dark-mode .floor-row,
        body.dark-mode .r-footer {
            border-color: #4b5651;
        }

        body.dark-mode .floor-label {
            background: #303740;
            color: #eeeeee;
            border-color: #56645e;
        }

        body.dark-mode .room-box,
        body.dark-mode .room-box.st-ready {
            background: #2d3932;
            border-color: #53645a;
            border-left-color: #2e7d32;
        }

        body.dark-mode .room-box.st-reserved {
            background: #382e40;
            border-left-color: #ab47bc;
        }

        body.dark-mode .room-box.st-occupied {
            background: #29394b;
            border-left-color: #42a5f5;
        }

        body.dark-mode .room-box.st-cleaning {
            background: #433a2b;
            border-left-color: #ffb74d;
        }

        body.dark-mode .room-box.st-maintain {
            background: #432d32;
            border-left-color: #ef5350;
        }

        body.dark-mode .room-box.st-ready:hover { background: #34463a; }
        body.dark-mode .room-box.st-reserved:hover { background: #473653; }
        body.dark-mode .room-box.st-occupied:hover { background: #31465d; }
        body.dark-mode .room-box.st-cleaning:hover { background: #51432d; }
        body.dark-mode .room-box.st-maintain:hover { background: #52343a; }

        body.dark-mode .r-code,
        body.dark-mode .r-type {
            color: #eeeeee;
        }

        body.dark-mode .r-view { color: #80cbc4; }

        body.dark-mode .right-drawer {
            background: #222831;
            color: #eeeeee;
            border-left: 1px solid #4b5651;
        }

        body.dark-mode .drawer-body {
            background: #222831;
            color: #eeeeee;
        }

        body.dark-mode .right-drawer .drawer-card,
        body.dark-mode #bookingFormSection,
        body.dark-mode #otherStatusSection,
        body.dark-mode #drawerServiceFormPanel,
        body.dark-mode .right-drawer .drawer-body > div[style*="background: #fdfbf7"],
        body.dark-mode .right-drawer .drawer-body > div[style*="background:#fdfbf7"] {
            background: #303740 !important;
            color: #eeeeee !important;
            border-color: #56645e !important;
        }

        body.dark-mode .drawer-info-row { border-color: #4b5651; }
        body.dark-mode .drawer-info-label,
        body.dark-mode .right-drawer label,
        body.dark-mode .right-drawer .field-hint,
        body.dark-mode #otherStatusMsg {
            color: #c1ccc6 !important;
        }

        body.dark-mode .drawer-info-val,
        body.dark-mode .right-drawer .drawer-card b,
        body.dark-mode #drawerServiceFormPanel > div:first-child {
            color: #eeeeee !important;
        }

        body.dark-mode .amenity-pill-item {
            background: #222831;
            color: #eeeeee;
            border-color: #56645e;
        }

        body.dark-mode .right-drawer .policy-banner,
        body.dark-mode .right-drawer #drawerHoldNotice,
        body.dark-mode .right-drawer form > div[style*="background: #fafcfb"],
        body.dark-mode .right-drawer form > div[style*="background:#fafcfb"] {
            background: #293a34 !important;
            color: #c1ccc6 !important;
            border-color: #526a5d !important;
        }

        body.dark-mode .pagination-container,
        body.dark-mode .page-link-btn:not(.active) {
            background: #303740;
            color: #eeeeee;
            border-color: #56645e;
        }
    </style>
</head>

<body>
    <div class="app-shell">
        <!-- 1. THANH MENU BÊN TRÁI CHUẨN GIAO DIỆN MẪU -->
        <jsp:include page="/layout/sidebar.jsp">
            <jsp:param name="activeMenu" value="so-do" />
        </jsp:include>

        <!-- 2. KHU VỰC CHÍNH (MAIN AREA) -->
        <main class="main-area">
            <!-- THANH HEADER CỐ ĐỊNH -->
            <jsp:include page="/layout/header.jsp">
                <jsp:param name="pageTitle" value="Sơ đồ đặt phòng" />
            </jsp:include>

            <!-- Nội dung chính Dashboard -->
            <section class="content">
                <c:if test="${not empty thongBao}"><div class="alert alert-success" role="status" style="margin:0 0 16px;padding:12px 16px;border:1px solid #6d9886;border-radius:10px;background:#e8f1ec;color:#222831;"><c:out value="${thongBao}"/></div></c:if>
                <c:if test="${not empty loi}"><div class="alert alert-danger" role="alert" style="margin:0 0 16px;padding:12px 16px;border:1px solid #c62828;border-radius:10px;background:#ffebee;color:#222831;"><c:out value="${loi}"/></div></c:if>
                <div class="page-heading" style="margin-bottom: 22px;">
                    <div>
                        <div class="eyebrow" style="font-size: 11px; font-weight: 700; color: #557c56; letter-spacing: 2px;">THE ROYAL HOTEL · 2 TÒA (CLARENCE &amp; WINDSOR)</div>
                        <h1 style="font-size: 24px; font-weight: 800; color: #222831; margin: 4px 0;">Sơ đồ đặt phòng trực tuyến</h1>
                        <p style="color: #6b7a70; font-size: 13px; margin: 0;">Sơ đồ trực quan 300 phòng 2 tòa nhà. Bấm vào bất kỳ phòng nào để xem chi tiết bên phải và thao tác nhanh chóng.</p>
                    </div>
                </div>

                <!-- Thông báo thành công nếu có -->
                <c:if test="${param.success == 'booking_success'}">
                    <div style="background: #e8f5e9; color: #2e7d32; padding: 12px 18px; border-radius: 8px; margin-bottom: 20px; display: flex; align-items: center; gap: 8px; border: 1px solid #c8e6c9;">
                        <i class='bx bx-check-circle' style="font-size: 19px;"></i> Đặt phòng thành công! Trạng thái phòng đã chuyển sang Đang Ở.
                    </div>
                </c:if>
                <c:if test="${param.success == 'status_updated'}">
                    <div style="background: #e8f5e9; color: #2e7d32; padding: 12px 18px; border-radius: 8px; margin-bottom: 20px; display: flex; align-items: center; gap: 8px; border: 1px solid #c8e6c9;">
                        <i class='bx bx-check-circle' style="font-size: 19px;"></i> Cập nhật trạng thái phòng thành công!
                    </div>
                </c:if>

                <!-- 1. DASHBOARD KPI CARDS -->
                <div class="stats-grid">
                    <div class="stat-card">
                        <div class="stat-icon icon-total"><i class='bx bx-buildings'></i></div>
                        <div>
                            <div class="stat-val">${totalRooms}</div>
                            <div class="stat-name">Tổng Số Phòng (2 Tòa)</div>
                        </div>
                    </div>

                    <div class="stat-card">
                        <div class="stat-icon icon-ready"><i class='bx bx-check-circle'></i></div>
                        <div>
                            <div class="stat-val" style="color: #2e7d32;">${countReady}</div>
                            <div class="stat-name">Phòng Sẵn Sàng (Trống)</div>
                        </div>
                    </div>

                    <div class="stat-card">
                        <div class="stat-icon icon-reserved"><i class='bx bx-time-five'></i></div>
                        <div>
                            <div class="stat-val" style="color: #8e24aa;">${countReserved}</div>
                            <div class="stat-name">Giữ Chỗ (Đã Đặt Trước)</div>
                        </div>
                    </div>

                    <div class="stat-card">
                        <div class="stat-icon icon-occupied"><i class='bx bx-user-check'></i></div>
                        <div>
                            <div class="stat-val" style="color: #1565c0;">${countOccupied}</div>
                            <div class="stat-name">Khách Đang Lưu Trú</div>
                        </div>
                    </div>

                    <div class="stat-card">
                        <div class="stat-icon icon-cleaning"><i class='bx bx-brush'></i></div>
                        <div>
                            <div class="stat-val" style="color: #f57f17;">${countCleaning}</div>
                            <div class="stat-name">Phòng Chờ Dọn Dẹp</div>
                        </div>
                    </div>

                    <div class="stat-card">
                        <div class="stat-icon icon-maintain"><i class='bx bx-wrench'></i></div>
                        <div>
                            <div class="stat-val" style="color: #c62828;">${countMaintain}</div>
                            <div class="stat-name">Phòng Đang Bảo Trì</div>
                        </div>
                    </div>
                </div>

                <!-- 2. BỘ LỌC, TÌM KIẾM & CHECK TRẠNG THÁI THEO THỜI GIAN -->
                <div class="filter-card">
                    <div style="margin-bottom: 14px; font-size: 15px; font-weight: 700; color: #222831; display: flex; align-items: center; gap: 8px;">
                        <i class='bx bx-filter-alt' style="color: #557c56;"></i> Bộ Lọc &amp; Tra Cứu Trạng Thái Phòng Theo Thời Gian
                    </div>

                    <form action="${pageContext.request.contextPath}/so-do-phong" method="get" id="filterForm">
                        <input type="hidden" name="building" value="${selectedBuildingCode}">
                        <c:if test="${not empty filterError}"><div class="alert alert-danger" role="alert" style="grid-column:1/-1;margin:0 0 8px"><c:out value="${filterError}"/></div></c:if>

                        <div class="filter-grid">
                            <div class="filter-group">
                                <label><i class='bx bx-calendar-event'></i> Ngày nhận (Check-in)</label>
                                <input type="date" id="filterCheckInDate" name="checkInDate" class="form-input-sm" value="${checkInDate}">
                            </div>

                            <div class="filter-group">
                                <label><i class='bx bx-calendar-check'></i> Ngày trả (Check-out)</label>
                                <input type="date" id="filterCheckOutDate" name="checkOutDate" class="form-input-sm" value="${checkOutDate}">
                            </div>
                            <script>
                            (function() {
                                const inEl = document.getElementById('filterCheckInDate');
                                const outEl = document.getElementById('filterCheckOutDate');
                                if (!inEl || !outEl) return;
                                const pad = n => String(n).padStart(2, '0');
                                const toIso = d => d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate());
                                const addDays = (iso, days) => {
                                    const d = new Date(iso + 'T00:00:00');
                                    d.setDate(d.getDate() + days);
                                    return toIso(d);
                                };
                                const today = toIso(new Date());
                                inEl.min = today;
                                function syncOutMin() {
                                    const base = inEl.value && inEl.value >= today ? inEl.value : today;
                                    const minOut = addDays(base, 1);
                                    outEl.min = minOut;
                                    if (inEl.value && (!outEl.value || outEl.value <= inEl.value)) {
                                        outEl.value = minOut;
                                    }
                                }
                                inEl.addEventListener('change', syncOutMin);
                                syncOutMin();
                            })();
                            </script>

                            <div class="filter-group">
                                <label>Tầng</label>
                                <select name="tang" class="form-select">
                                    <option value="ALL">Tất cả tầng</option>
                                    <c:forEach items="${selectedBuildingFloors}" var="tg">
                                        <option value="${tg}" ${not empty filterTang and filterTang ne 'ALL' and filterTang == tg ? 'selected' : ''}>Tầng ${tg}</option>
                                    </c:forEach>
                                </select>
                            </div>

                            <div class="filter-group">
                                <label>Hạng &amp; Loại phòng</label>
                                <select name="loaiPhong" class="form-select">
                                    <option value="ALL">Tất cả loại phòng</option>
                                    <c:forEach items="${listLoaiPhong}" var="lp">
                                        <option value="${lp.idLoaiPhong}" ${not empty filterLoaiPhong and filterLoaiPhong ne 'ALL' and filterLoaiPhong == lp.idLoaiPhong ? 'selected' : ''}>${lp.ten}</option>
                                    </c:forEach>
                                </select>
                            </div>

                            <div class="filter-group">
                                <label>Tầm nhìn (View)</label>
                                <select name="view" class="form-select">
                                    <option value="ALL">Tất cả View</option>
                                    <option value="Ocean" ${filterView == 'Ocean' ? 'selected' : ''}>🌊 Ocean View</option>
                                    <option value="City" ${filterView == 'City' ? 'selected' : ''}>🏙️ City View</option>
                                    <option value="Mountain" ${filterView == 'Mountain' ? 'selected' : ''}>⛰️ Mountain View</option>
                                </select>
                            </div>

                            <div class="filter-group">
                                <label>Trạng thái</label>
                                <select name="trangThai" class="form-select">
                                    <option value="ALL">Tất cả trạng thái</option>
                                    <option value="SAN_SANG" ${filterTrangThai == 'SAN_SANG' ? 'selected' : ''}>Sẵn sàng (Trống)</option>
                                    <option value="GIU_CHO" ${filterTrangThai == 'GIU_CHO' ? 'selected' : ''}>Giữ chỗ (Đã đặt trước)</option>
                                    <option value="DANG_O" ${filterTrangThai == 'DANG_O' ? 'selected' : ''}>Khách đang lưu trú</option>
                                    <option value="CAN_DON" ${filterTrangThai == 'CAN_DON' ? 'selected' : ''}>Chờ dọn phòng</option>
                                    <option value="BAO_TRI" ${filterTrangThai == 'BAO_TRI' ? 'selected' : ''}>Bảo trì</option>
                                </select>
                            </div>

                            <div class="filter-group">
                                <label>Tìm mã phòng</label>
                                <input type="text" name="search" class="form-input-sm" placeholder="VD: CL-0101..." value="${searchKeyword}">
                            </div>

                            <div class="filter-group price-range-filter">
                                <label>Giá phòng mỗi đêm</label>
                                <div class="price-range-values"><output id="mapMinPriceLabel">0 ₫</output><span>–</span><output id="mapMaxPriceLabel">Không giới hạn</output></div>
                                <div class="price-range-slider" id="mapPriceSlider">
                                    <div class="price-range-track"></div>
                                    <input type="range" name="minPrice" id="mapMinPrice" min="0" max="100000000" step="1000" value="${empty minPrice ? 0 : minPrice}" aria-label="Giá tối thiểu">
                                    <input type="range" name="maxPrice" id="mapMaxPrice" min="0" max="100000000" step="1000" value="${empty maxPrice ? 100000000 : maxPrice}" aria-label="Giá tối đa">
                                </div>
                                <div class="filter-actions">
                                    <button type="button" id="resetMapFilters" class="btn btn-ghost" title="Đặt lại bộ lọc tại chỗ, giữ nguyên ngày nhận/trả phòng">
                                        <i class='bx bx-reset'></i>
                                    </button>
                                </div>
                            </div>
                        </div>
                    </form>
                </div>

                <!-- 3. SƠ ĐỒ KHU VỰC PHÒNG THEO TÒA NHÀ & TẦNG -->
                <div class="matrix-container" id="so-do-phong">
                    <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; flex-wrap: wrap; gap: 12px;">
                        <div>
                            <h2 style="font-size: 18px; font-weight: 800; color: #222831; margin: 0 0 4px 0;">
                                <i class='bx bx-map-pin' style="color: #557c56;"></i> Sơ Đồ Khu Vực Tòa Nhà &amp; Trạng Thái Phòng
                            </h2>
                            <small style="color: #6b7a70;">Bấm vào bất kỳ phòng nào để hiển thị toàn bộ chi tiết và thao tác ở thanh bên phải</small>
                        </div>

                        <!-- Hai nút chuyển tòa nhà hoạt động trơn tru -->
                        <div class="building-tabs" style="margin-bottom: 0;">
                            <c:forEach items="${listToaNha}" var="buildingItem">
                                <a href="${pageContext.request.contextPath}/so-do-phong?building=${buildingItem.maToaNha}#so-do-phong"
                                   class="b-tab ${selectedBuildingCode == buildingItem.maToaNha ? 'active' : ''}">
                                    <i class='bx bx-buildings'></i> <c:out value="${buildingItem.ten}"/>
                                </a>
                            </c:forEach>
                        </div>
                    </div>

                    <div class="matrix-legend">
                        <div class="legend-item"><span class="legend-dot dot-ready"></span> Sẵn sàng (Trống - Bấm để đặt)</div>
                        <div class="legend-item"><span class="legend-dot dot-reserved"></span> Giữ chỗ (Đã đặt trước / Tác vụ)</div>
                        <div class="legend-item"><span class="legend-dot dot-occupied"></span> Khách đang lưu trú</div>
                        <div class="legend-item"><span class="legend-dot dot-cleaning"></span> Chờ dọn phòng</div>
                        <div class="legend-item"><span class="legend-dot dot-maintain"></span> Đang bảo trì kỹ thuật</div>
                    </div>

                    <!-- THANH CHỌN TẦNG NHANH: Xem rõ ràng, không bị kéo dọc quá dài -->
                    <div class="floor-tabs-bar">
                        <button type="button" class="floor-tab-btn active" onclick="filterFloorTab('ALL', this)">
                            <i class='bx bx-grid-alt'></i> Tất cả các tầng
                        </button>
                        <c:forEach begin="1" end="${maxBuildingFloor}" step="5" var="rangeStart">
                            <c:set var="rangeEnd" value="${rangeStart + 4 gt maxBuildingFloor ? maxBuildingFloor : rangeStart + 4}" />
                            <button type="button" class="floor-tab-btn" onclick="filterFloorTab('${rangeStart}-${rangeEnd}', this)">Tầng ${rangeStart} - ${rangeEnd}</button>
                        </c:forEach>
                    </div>

                    <!-- KHU VỰC CÁC TẦNG & PHÒNG (CHIỀU CAO TỰ NHIÊN, KHÔNG CÓ CUỘN DỌC CỤC BỘ) -->
                    <div class="matrix-floors-wrapper" id="matrixFloorsList" data-can-quick-book="${canQuickBook}"
                         data-hold-url="${pageContext.request.contextPath}/so-do-phong/giu-cho">
                        <c:forEach items="${matrixFloors}" var="entry">
                            <div class="floor-row" data-floor="${entry.key}">
                                <div class="floor-label">
                                    <i class='bx bx-layer'></i>
                                    <span>Tầng ${entry.key < 10 ? '0' : ''}${entry.key}</span>
                                </div>
                                <div class="floor-rooms">
                                    <c:forEach items="${entry.value}" var="room">
                                        <c:set var="lpInfo" value="${mapLoaiPhong[room.idLoaiPhong]}" />
                                        <c:set var="roomTypeName" value="${lpInfo != null ? lpInfo.ten : 'Chưa phân loại'}" />
                                        <c:set var="roomDescription" value="${lpInfo != null ? lpInfo.moTa : ''}" />
                                        <c:set var="stClass" value="st-ready" />
                                        <c:set var="stBadge" value="badge-ready" />
                                        <c:set var="stIcon" value="bx-check-circle" />
                                        <c:set var="stText" value="Trống" />
                                        <c:choose>
                                            <c:when test="${room.trangThai == 'GIU_CHO' || room.trangThai == 'Giữ chỗ' || room.trangThai == 'TAM_GIU' || room.trangThai == 'Tạm giữ'}">
                                                <c:set var="stClass" value="st-reserved" />
                                                <c:set var="stBadge" value="badge-reserved" />
                                                <c:set var="stIcon" value="bx-time-five" />
                                                <c:set var="stText" value="Giữ chỗ" />
                                            </c:when>
                                            <c:when test="${room.trangThai == 'DANG_O' || room.trangThai == 'Đang ở'}">
                                                <c:set var="stClass" value="st-occupied" />
                                                <c:set var="stBadge" value="badge-occupied" />
                                                <c:set var="stIcon" value="bx-user" />
                                                <c:set var="stText" value="Khách đang lưu trú" />
                                            </c:when>
                                            <c:when test="${room.trangThai == 'CAN_DON' || room.trangThai == 'Cần dọn'}">
                                                <c:set var="stClass" value="st-cleaning" />
                                                <c:set var="stBadge" value="badge-cleaning" />
                                                <c:set var="stIcon" value="bx-brush" />
                                                <c:set var="stText" value="Chờ dọn phòng" />
                                            </c:when>
                                            <c:when test="${room.trangThai == 'BAO_TRI' || room.trangThai == 'Bảo trì'}">
                                                <c:set var="stClass" value="st-maintain" />
                                                <c:set var="stBadge" value="badge-maintain" />
                                                <c:set var="stIcon" value="bx-wrench" />
                                                <c:set var="stText" value="Đang bảo trì kỹ thuật" />
                                            </c:when>
                                        </c:choose>

                                        <c:set var="stayBookingId" value="${inStayBookingByRoom[room.id]}" />
                                        <c:set var="stayCouponHint" value="${stayBookingId != null ? inStayCouponHints[stayBookingId] : null}" />
                                        <!-- Thẻ phòng sang trọng, thông thoáng -->
                                        <div class="room-box ${stClass}"
                                             data-room-id="${room.id}"
                                             data-room-code="<c:out value='${room.maPhong}'/>"
                                             data-room-type-id="${room.idLoaiPhong}"
                                             data-room-type="<c:out value='${roomTypeName}'/>"
                                             data-room-description="<c:out value='${roomDescription}'/>"
                                             data-room-view="<c:out value='${room.ghiChu}'/>"
                                             data-room-price="${lpInfo != null ? lpInfo.giaMoiDem : 0}"
                                             data-room-status="${room.trangThai}"
                                             data-room-booking-id="${stayBookingId}"
                                             data-room-booking-code="<c:out value='${inStayBookingCodeByRoom[room.id]}'/>"
                                             data-room-tier-percent="${stayCouponHint != null ? stayCouponHint.tierServicePercent : 0}"
                                             data-room-base-total="${stayCouponHint != null ? stayCouponHint.baseOrderTotal : 0}"
                                             data-room-eligible-coupons="${stayCouponHint != null ? stayCouponHint.eligibleCouponCodesJoined : ''}"
                                             data-room-hold-mine="${sessionHoldRoomIds[room.id] == true}"
                                             data-room-adult-capacity="${lpInfo != null ? lpInfo.loaiGiuong.sucChuaNguoiLon : 1}"
                                             data-room-floor="${entry.key}"
                                             data-room-building="<c:out value='${selectedBuildingName}'/>"
                                             data-room-amenities="<c:forEach items='${room.tienNghis}' var='amenity' varStatus='amenityLoop'><c:if test='${!amenityLoop.first}'>|</c:if><c:out value='${amenity.tenTienNghi}'/></c:forEach>"
                                             role="button" tabindex="0"
                                             title="Nhấp để xem chi tiết phòng ${room.maPhong}">
                                            <div class="r-header">
                                                <span class="r-code">${room.maPhong}</span>
                                                <span class="r-badge ${stBadge}">
                                                    <i class='bx ${stIcon}'></i> ${stText}
                                                </span>
                                            </div>
                                            <div class="r-type" title="${lpInfo != null ? lpInfo.ten : 'Phòng Tiêu Chuẩn'}">
                                                ${lpInfo != null ? lpInfo.ten : 'Tiêu Chuẩn'}
                                            </div>
                                            <div class="r-footer">
                                                <span class="r-view" title="${room.ghiChu}">
                                                    <c:choose>
                                                        <c:when test="${room.ghiChu != null && room.ghiChu.contains('Ocean')}">🌊 Hướng biển</c:when>
                                                        <c:when test="${room.ghiChu != null && room.ghiChu.contains('City')}">🏙️ Hướng phố</c:when>
                                                        <c:when test="${room.ghiChu != null && room.ghiChu.contains('Mountain')}">⛰️ Hướng núi</c:when>
                                                        <c:otherwise>${room.ghiChu}</c:otherwise>
                                                    </c:choose>
                                                </span>
                                                <span class="r-price">
                                                    <fmt:formatNumber value="${lpInfo != null ? lpInfo.giaMoiDem : 0}" type="currency" currencySymbol="₫" maxFractionDigits="0"/>
                                                </span>
                                            </div>
                                        </div>
                                    </c:forEach>
                                </div>
                            </div>
                        </c:forEach>
                        <div id="mapNoResults" style="display:none;padding:40px;text-align:center;color:#8b9990;">
                                <i class='bx bx-search' style="font-size: 36px; display: block; margin-bottom: 8px;"></i>
                                Không tìm thấy phòng nào phù hợp với bộ lọc hiện tại.
                        </div>
                    </div>
                </div>

            </section>

            <!-- THANH FOOTER CỐ ĐỊNH -->
            <jsp:include page="/layout/footer.jsp" />
        </main>
    </div>

    <!-- ========================================================================= -->
    <!-- 5. RIGHT SIDE PANEL: DRAWER CHI TIẾT PHÒNG BÊN PHẢI (THEO YÊU CẦU CỦA USER) -->
    <!-- ========================================================================= -->
    <div class="drawer-backdrop" id="drawerBackdrop" onclick="closeRoomDrawer()"></div>

    <aside class="right-drawer" id="roomDrawer">
        <!-- Header Drawer -->
        <div class="drawer-header">
            <div>
                <div style="font-size: 11px; color: #aeb8b3; text-transform: uppercase; letter-spacing: 1px;">THÔNG TIN CHI TIẾT PHÒNG</div>
                <h3 class="drawer-title" id="drawerRoomCode">
                    <i class='bx bx-hotel' style="color: #6d9886;"></i> Phòng ...
                </h3>
            </div>
            <button type="button" class="drawer-close" onclick="closeRoomDrawer()" title="Đóng panel">&times;</button>
        </div>

        <!-- Body Drawer -->
        <div class="drawer-body">
            <!-- Thông số cơ bản của phòng -->
            <div class="drawer-card">
                <div class="drawer-info-row">
                    <span class="drawer-info-label">Vị trí:</span>
                    <span class="drawer-info-val" id="drawerLocation">Tòa Clarence — Tầng 01</span>
                </div>
                <div class="drawer-info-row">
                    <span class="drawer-info-label">Mô tả:</span>
                    <span class="drawer-info-val" id="drawerDescription">Thông tin loại phòng</span>
                </div>
                <div class="drawer-info-row">
                    <span class="drawer-info-label">Hạng &amp; Loại phòng:</span>
                    <span class="drawer-info-val" id="drawerType" style="color: #557c56;">Deluxe Room</span>
                </div>
                <div class="drawer-info-row">
                    <span class="drawer-info-label">Tầm nhìn (View):</span>
                    <span class="drawer-info-val" id="drawerView" style="color: #006064;">City View</span>
                </div>
                <div class="drawer-info-row">
                    <span class="drawer-info-label">Đơn giá niêm yết:</span>
                    <span class="drawer-info-val" id="drawerPrice" style="color: #b78103; font-size: 15px;">0 ₫ / đêm</span>
                </div>
                <div class="drawer-info-row">
                    <span class="drawer-info-label">Trạng thái hiện tại:</span>
                    <span id="drawerStatusBadge"></span>
                </div>
            </div>

            <!-- Chính sách phụ thu trẻ em The Royal Hotel -->
            <div style="background: #fdfbf7; border: 1px solid #f4e8d3; border-radius: 10px; padding: 14px; font-size: 12px; color: #5a4b32; line-height: 1.5;">
                <b style="display: flex; align-items: center; gap: 6px; color: #875a13; margin-bottom: 4px;">
                    <i class='bx bx-child'></i> Chính Sách Phụ Thu Trẻ Em Đi Kèm:
                </b>
                Trẻ dưới 6 tuổi ở chung giường với bố mẹ được miễn phí (tối đa 2 trẻ/phòng). Trẻ 6–11 tuổi ở chung giường, phụ thu 150.000 ₫/trẻ/đêm. Khách từ 12 tuổi tính như người lớn và theo sức chứa loại giường.
            </div>

            <!-- Tiện nghi phòng trang bị -->
            <div class="drawer-card">
                <b style="font-size: 12px; color: #222831; display: flex; align-items: center; gap: 6px;">
                    <i class='bx bx-spa' style="color: #557c56;"></i> Tiện Nghi &amp; Dịch Vụ Đi Kèm:
                </b>
                <div class="amenity-pill-list" id="drawerAmenities"><span class="amenity-pill-item">Chưa khai báo tiện nghi cho phòng này.</span></div>
            </div>

            <!-- KHỐI 1: FORM ĐẶT PHÒNG NHANH (NẾU PHÒNG LÀ SẴN SÀNG) -->
            <div id="bookingFormSection" style="display: none; background: #ffffff; border: 1px solid #c8e6c9; border-radius: 10px; padding: 18px;">
                <h4 style="margin: 0 0 12px 0; font-size: 14px; font-weight: 800; color: #2e7d32; display: flex; align-items: center; gap: 6px;">
                    <i class='bx bx-calendar-plus'></i> Đặt Phòng Nhanh Trực Tuyến
                </h4>

                <form action="${pageContext.request.contextPath}/so-do-phong/dat-phong" method="post" id="drawerAvailabilityForm">
                    <input type="hidden" name="action" value="dat">
                    <input type="hidden" name="idPhong" id="drawerFormIdPhong">
                    <input type="hidden" name="building" value="${selectedBuildingCode}">

                    <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;margin-bottom:12px;">
                        <div><label style="display:block;font-size:12px;font-weight:700;margin-bottom:4px;">Ngày nhận phòng</label><input type="date" name="nhanPhong" id="bookingCheckIn" class="form-input-sm" required></div>
                        <div><label style="display:block;font-size:12px;font-weight:700;margin-bottom:4px;">Ngày trả phòng</label><input type="date" name="traPhong" id="bookingCheckOut" class="form-input-sm" required></div>
                    </div>

                    <div style="margin-bottom:10px;">
                        <label style="display:block;font-size:12px;font-weight:700;color:#2b3a33;margin-bottom:4px;">Họ tên khách hàng <span style="color:red">*</span></label>
                        <input type="text" name="tenKhach" class="form-input-sm" placeholder="Nguyễn Văn A" required>
                    </div>

                    <div style="margin-bottom:10px;">
                        <label style="display:block;font-size:12px;font-weight:700;color:#2b3a33;margin-bottom:4px;">Số điện thoại <span style="color:red">*</span></label>
                        <input type="text" name="sdtKhach" id="drawerCustomerPhone" class="form-input-sm" placeholder="090xxxxxxx" required autocomplete="tel">
                    </div>

                    <div id="drawerCustomerEmailGroup" style="display:none;margin-bottom:10px;">
                        <label id="drawerCustomerEmailLabel" for="drawerCustomerEmail" style="display:block;font-size:12px;font-weight:700;color:#2b3a33;margin-bottom:4px;">Email khách hàng mới <span style="color:red">*</span></label>
                        <input type="email" name="emailKhach" id="drawerCustomerEmail" class="form-input-sm" placeholder="email@example.com" maxlength="150" autocomplete="email">
                        <small id="drawerCustomerLookupMessage" class="field-hint"></small>
                    </div>

                    <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;margin-bottom:12px;">
                        <div><label style="display:block;font-size:12px;font-weight:700;margin-bottom:4px;">Người lớn</label>
                            <select name="nguoiLon" class="form-select"><option value="1" selected>1 người</option><option value="2">2 người</option><option value="3">3 người</option><option value="4">4 người</option></select>
                        </div>
                        <div><label style="display:block;font-size:12px;font-weight:700;margin-bottom:4px;">Trẻ em (&lt;6t)</label>
                            <select name="treEm" class="form-select"><option value="0" selected>0 trẻ</option><option value="1">1 trẻ (0đ)</option><option value="2">2 trẻ (miễn phí)</option></select>
                        </div>
                        <div><label style="display:block;font-size:12px;font-weight:700;margin-bottom:4px;">Trẻ 6–11 tuổi</label>
                            <select name="treEm6_11" class="form-select"><option value="0" selected>0 trẻ</option><option value="1">1 trẻ (+150.000 ₫/đêm)</option><option value="2">2 trẻ (+300.000 ₫/đêm)</option></select>
                        </div>
                    </div>

                    <div id="drawerOccupants" class="guest-occupants" style="margin-bottom:14px"></div>
                    <div id="drawerHoldNotice" class="policy-banner" style="display:none;margin:0 0 12px;padding:10px;font-size:12px"></div>
                    <%@ include file="/layout/dieu-khoan-dat-phong.jspf" %>

                    <div style="font-size:11px;color:#6b7a70;background:#fafcfb;padding:8px 10px;border-radius:6px;margin-bottom:14px;border:1px dashed #d4ddd7;">
                        Đơn đặt phòng được tạo ở trạng thái chờ cọc. Phòng được giữ tạm trong 15 phút để hoàn tất thông tin.
                    </div>

                    <div style="display:grid;grid-template-columns:1fr 1.25fr;gap:10px;">
                        <button type="button" class="btn btn-ghost" onclick="closeRoomDrawer()" style="width:100%;padding:11px;font-size:13px;font-weight:700;">
                            <i class='bx bx-arrow-back'></i> Hủy / quay lại
                        </button>
                        <button type="submit" id="drawerCreateBooking" class="btn btn-primary" disabled style="width:100%;padding:11px;font-size:13px;font-weight:700;display:flex;align-items:center;justify-content:center;gap:6px;opacity:.6;">
                            <i class='bx bx-bookmark-plus'></i> Tạo đơn đặt phòng
                        </button>
                    </div>
                </form>
            </div>

            <!-- KHỐI 2: HÀNH ĐỘNG KHI PHÒNG KHÔNG Ở TRẠNG THÁI SẴN SÀNG -->
            <div id="otherStatusSection" style="display: none; background: #ffffff; border: 1px solid #e0e6e2; border-radius: 10px; padding: 16px;">
                <div id="otherStatusMsg" style="font-size: 13px; color: #49584e; margin-bottom: 14px; line-height: 1.5;"></div>

                <form action="${pageContext.request.contextPath}/so-do-phong/doi-trang-thai" method="post" id="statusChangeForm">
                    <input type="hidden" name="idPhong" id="drawerStatusIdPhong">
                    <input type="hidden" name="trangThaiMoi" id="drawerStatusNewVal">
                    <input type="hidden" name="building" value="${selectedBuildingCode}">

                    <div id="statusActionButtons" style="display: flex; flex-direction: column; gap: 8px;"></div>
                </form>
            </div>

            <div id="drawerServiceAction" style="display:none;margin-top:12px;">
                <button id="drawerAddServiceLink" type="button" class="btn btn-primary" onclick="toggleDrawerServiceForm(true)" style="width:100%;padding:11px;font-size:13px;font-weight:700;display:flex;align-items:center;justify-content:center;gap:7px;">
                    <i class='bx bx-plus-circle'></i> Thêm dịch vụ cho khách đang lưu trú
                </button>
                <section id="drawerServiceFormPanel" style="display:none;max-height:48vh;overflow-y:auto;margin-top:10px;padding:12px;background:#fff;border:1px solid #dce5df;border-radius:10px;">
                    <div style="font-weight:700;font-size:14px;color:#183b32;margin-bottom:10px;">Thêm sử dụng dịch vụ</div>
                    <form method="post" action="${pageContext.request.contextPath}/quan-ly-dich-vu/sddv-add" id="drawerServiceUsageForm">
                        <input type="hidden" name="roomMapReturn" value="true">
                        <input type="hidden" name="id_dat_phong" id="drawerServiceBookingId">
                        <input type="hidden" name="roomId" id="drawerServiceRoomId">
                        <input type="hidden" name="tien_giam_gia" value="0">
                        <div style="margin-bottom:9px;">
                            <label for="drawerServiceBookingPreview" style="display:block;font-size:12px;font-weight:700;margin-bottom:4px;">Đơn đặt phòng</label>
                            <input id="drawerServiceBookingPreview" class="form-input-sm" readonly value="Tự động theo phòng đang lưu trú">
                        </div>
                        <div style="margin-bottom:9px;">
                            <label for="drawerServiceSelect" style="display:block;font-size:12px;font-weight:700;margin-bottom:4px;">Dịch vụ</label>
                            <select id="drawerServiceSelect" name="id_dich_vu" class="form-select" required>
                                <option value="">-- Chọn dịch vụ --</option>
                                <c:forEach var="service" items="${drawerActiveServices}">
                                    <option value="${service.id_dich_vu}" data-price="${service.don_gia}"><c:out value="${service.ma_dich_vu}"/> · <c:out value="${service.ten_dich_vu}"/> · <fmt:formatNumber value="${service.don_gia}" groupingUsed="true"/> ₫ / <c:out value="${service.don_vi_tinh}"/></option>
                                </c:forEach>
                            </select>
                        </div>
                        <div style="display:grid;grid-template-columns:1fr 1fr;gap:8px;margin-bottom:9px;">
                            <div><label for="drawerServiceQuantity" style="display:block;font-size:12px;font-weight:700;margin-bottom:4px;">Số lượng</label><input id="drawerServiceQuantity" class="form-input-sm" type="number" name="so_luong" min="1" step="1" value="1" required></div>
                            <div><label for="drawerServiceSubtotal" style="display:block;font-size:12px;font-weight:700;margin-bottom:4px;">Thành tiền</label><input id="drawerServiceSubtotal" class="form-input-sm" type="number" name="thanh_tien" value="0" readonly></div>
                        </div>
                        <div style="margin-bottom:9px;">
                            <label for="drawerServiceCoupon" style="display:block;font-size:12px;font-weight:700;margin-bottom:4px;">Mã giảm giá dịch vụ</label>
                            <select id="drawerServiceCoupon" class="form-select" name="maGiamGiaDichVu">
                                <option value="">Không áp dụng mã</option>
                                <c:forEach var="coupon" items="${drawerServiceCoupons}">
                                    <option value="${coupon.maGiamGia}"
                                            data-type="${coupon.loaiGiamGia}"
                                            data-value="${coupon.giaTri}"
                                            data-max="${coupon.giaTriToiDa != null ? coupon.giaTriToiDa : 0}"
                                            data-min-order="${coupon.donHangToiThieu != null ? coupon.donHangToiThieu : 0}"><c:out value="${coupon.maGiamGia}"/> · <c:out value="${coupon.loaiGiamGia}"/> <fmt:formatNumber value="${coupon.giaTri}" groupingUsed="true"/><c:if test="${coupon.loaiGiamGia eq 'Phần trăm' or coupon.loaiGiamGia eq 'PHAN_TRAM'}">%</c:if><c:if test="${coupon.loaiGiamGia ne 'Phần trăm' and coupon.loaiGiamGia ne 'PHAN_TRAM'}"> ₫</c:if> · còn <c:out value="${coupon.soLuotConDung}"/> lượt</option>
                                </c:forEach>
                            </select>
                            <div id="drawerServiceCouponHint" style="font-size:11.5px;color:#5a6b62;margin-top:4px;"></div>
                        </div>
                        <div style="margin-bottom:10px;">
                            <label for="drawerServiceTime" style="display:block;font-size:12px;font-weight:700;margin-bottom:4px;">Thời gian sử dụng</label>
                            <input id="drawerServiceTime" class="form-input-sm" type="datetime-local" name="thoi_gian_su_dung">
                        </div>
                        <div style="display:grid;grid-template-columns:1fr 1fr;gap:8px;">
                            <button type="button" class="btn btn-ghost" onclick="toggleDrawerServiceForm(false)" style="padding:9px;">Hủy</button>
                            <button type="submit" class="btn btn-primary" style="padding:9px;"><i class='bx bx-save'></i> Lưu dịch vụ</button>
                        </div>
                    </form>
                </section>
            </div>

            <!-- Nút điều hướng sang trang chi tiết phòng đầy đủ -->
            <div style="margin-top: auto; padding-top: 14px;">
                <a id="drawerFullDetailLink" href="#" class="btn btn-ghost" style="width: 100%; padding: 10px; font-size: 13px; text-align: center; display: block; box-sizing: border-box; text-decoration: none;">
                    <i class='bx bx-link-external'></i> Mở Trang Quản Lý &amp; Cấu Hình Phòng
                </a>
            </div>
        </div>
    </aside>

    <script src="${pageContext.request.contextPath}/js/booking-occupants.js?v=20261216-4"></script>
    <script src="${pageContext.request.contextPath}/js/coupon-suggest.js?v=20261210-1"></script>
    <!-- Script điều khiển Right Drawer & Tương tác -->
    <script>
        const drawerDateForm = document.getElementById('drawerAvailabilityForm');
        const drawerCheckIn = document.getElementById('bookingCheckIn');
        const drawerCheckOut = document.getElementById('bookingCheckOut');
        const drawerSubmit = document.getElementById('drawerCreateBooking');
        const drawerHoldNotice = document.getElementById('drawerHoldNotice');
        let heldRoomId = null;
        let heldCheckIn = null;
        let heldCheckOut = null;
        let holdExpiresAt = 0;
        let drawerHoldTimer = null;
        let holdRequestSequence = 0;
        let bookingSubmitting = false;
        let roomHoldDateDebounce = null;
        let activeHeldRoomCard = null;
        let customerLookupTimer = null;
        let customerLookupRequest = null;
        const customerLookupUrl = "${pageContext.request.contextPath}/so-do-phong/kiem-tra-khach-hang";
        const localDateValue = date => {
            const local = new Date(date.getTime() - date.getTimezoneOffset() * 60000);
            return local.toISOString().slice(0, 10);
        };
        const plusOneDay = value => {
            const date = new Date(value + 'T12:00:00');
            date.setDate(date.getDate() + 1);
            return localDateValue(date);
        };
        function earliestCheckInValue() {
            const earliest = new Date();
            if (earliest.getHours() >= 14) earliest.setDate(earliest.getDate() + 1);
            return localDateValue(earliest);
        }
        function updateDrawerDateLimits() {
            const earliest = earliestCheckInValue();
            drawerCheckIn.min = earliest;
            if (!drawerCheckIn.value || drawerCheckIn.value < earliest) drawerCheckIn.value = earliest;
            const earliestCheckout = plusOneDay(drawerCheckIn.value);
            drawerCheckOut.min = earliestCheckout;
            if (!drawerCheckOut.value || drawerCheckOut.value <= drawerCheckIn.value) drawerCheckOut.value = earliestCheckout;
            window.refreshLocalizedDateInput?.(drawerCheckIn);
            window.refreshLocalizedDateInput?.(drawerCheckOut);
        }
        function displayHoldCountdown() {
            const remaining = Math.max(0, Math.ceil((holdExpiresAt - Date.now()) / 1000));
            if (drawerHoldNotice) {
                drawerHoldNotice.style.display = 'block';
                drawerHoldNotice.textContent = remaining > 0
                    ? 'Phòng đang được giữ trong ' + String(Math.floor(remaining / 60)).padStart(2, '0') + ':' + String(remaining % 60).padStart(2, '0') + '.'
                    : 'Đã hết 15 phút giữ phòng. Hãy kiểm tra và giữ phòng lại.';
            }
            if (remaining <= 0 && heldRoomId) {
                if (drawerHoldTimer) clearInterval(drawerHoldTimer);
                drawerHoldTimer = null;
                heldRoomId = null;
                heldCheckIn = heldCheckOut = null;
                drawerSubmit.disabled = true;
                drawerSubmit.style.opacity = '.6';
                if (activeHeldRoomCard && activeHeldRoomCard.dataset.canToggleReadyHoldVisual === 'true') {
                    activeHeldRoomCard.dataset.roomHoldMine = 'false';
                    activeHeldRoomCard.dataset.roomStatus = 'Sẵn sàng';
                    activeHeldRoomCard.classList.remove('st-reserved');
                    activeHeldRoomCard.classList.add('st-ready');
                    const roomBadge = activeHeldRoomCard.querySelector('.r-badge');
                    if (roomBadge) { roomBadge.className = 'r-badge badge-ready'; roomBadge.innerHTML = "<i class='bx bx-check-circle'></i> Trống"; }
                }
            }
        }
        async function requestDrawerRoomHold() {
            if (!roomMap || roomMap.dataset.canQuickBook !== 'true' || !document.getElementById('bookingFormSection').dataset.roomId) return false;
            const requestId = ++holdRequestSequence;
            const roomId = document.getElementById('bookingFormSection').dataset.roomId;
            const checkIn = drawerCheckIn.value;
            const checkOut = drawerCheckOut.value;
            const nights = (Date.parse(checkOut + 'T12:00:00') - Date.parse(checkIn + 'T12:00:00')) / 86400000;
            if (!checkIn || !checkOut || nights < 1 || nights > 30) return false;
            drawerSubmit.disabled = true;
            drawerSubmit.style.opacity = '.6';
            drawerHoldNotice.style.display = 'block';
            drawerHoldNotice.textContent = 'Đang giữ phòng trong 15 phút...';
            try {
                const response = await fetch(roomMap.dataset.holdUrl, {
                    method: 'POST',
                    headers: {'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8', 'X-Requested-With': 'XMLHttpRequest'},
                    body: new URLSearchParams({action:'giuCho', idPhong:roomId, nhanPhong:checkIn, traPhong:checkOut})
                });
                const result = await response.json();
                if (!response.ok || !result.ok) throw new Error(result.message || 'Phòng không còn trống trong khoảng ngày đã chọn.');
                if (requestId !== holdRequestSequence || !document.getElementById('roomDrawer').classList.contains('open')) {
                    if (!document.getElementById('roomDrawer').classList.contains('open')
                            || !activeHeldRoomCard || activeHeldRoomCard.dataset.roomId !== roomId) {
                        fetch(roomMap.dataset.holdUrl, {method:'POST', keepalive:true,
                            headers:{'Content-Type':'application/x-www-form-urlencoded;charset=UTF-8'},
                            body:new URLSearchParams({action:'huyGiu', idPhong:roomId})}).catch(() => {});
                    }
                    return false;
                }
                heldRoomId = roomId;
                heldCheckIn = checkIn;
                heldCheckOut = checkOut;
                holdExpiresAt = new Date(result.expiresAt).getTime();
                if (!Number.isFinite(holdExpiresAt)) holdExpiresAt = Date.now() + 15 * 60 * 1000;
                drawerSubmit.disabled = false;
                drawerSubmit.style.opacity = '1';
                document.getElementById('bookingFormSection').style.display = 'block';
                if (document.getElementById('bookingFormSection').dataset.keepOtherStatus !== 'true') {
                    document.getElementById('otherStatusSection').style.display = 'none';
                }
                if (activeHeldRoomCard && activeHeldRoomCard.dataset.canToggleReadyHoldVisual === 'true') {
                    activeHeldRoomCard.dataset.roomHoldMine = 'true';
                    activeHeldRoomCard.dataset.roomStatus = 'Tạm giữ';
                    activeHeldRoomCard.classList.remove('st-ready');
                    activeHeldRoomCard.classList.add('st-reserved');
                    const roomBadge = activeHeldRoomCard.querySelector('.r-badge');
                    if (roomBadge) { roomBadge.className = 'r-badge badge-reserved'; roomBadge.innerHTML = "<i class='bx bx-time-five'></i> Giữ chỗ"; }
                }
                if (drawerHoldTimer) clearInterval(drawerHoldTimer);
                displayHoldCountdown();
                drawerHoldTimer = setInterval(displayHoldCountdown, 1000);
                return true;
            } catch (error) {
                if (requestId === holdRequestSequence) {
                    drawerHoldNotice.style.display = 'block';
                    drawerHoldNotice.textContent = error.message;
                    drawerSubmit.disabled = true;
                    drawerSubmit.style.opacity = '.6';
                }
                return false;
            }
        }
        async function releaseDrawerRoomHold() {
            if (!heldRoomId || bookingSubmitting || !roomMap) return;
            const roomId = heldRoomId;
            heldRoomId = null;
            heldCheckIn = heldCheckOut = null;
            if (activeHeldRoomCard && activeHeldRoomCard.dataset.roomHoldMine === 'true'
                    && activeHeldRoomCard.dataset.canToggleReadyHoldVisual === 'true') {
                activeHeldRoomCard.dataset.roomHoldMine = 'false';
                activeHeldRoomCard.dataset.roomStatus = 'Sẵn sàng';
                activeHeldRoomCard.classList.remove('st-reserved');
                activeHeldRoomCard.classList.add('st-ready');
                const roomBadge = activeHeldRoomCard.querySelector('.r-badge');
                if (roomBadge) { roomBadge.className = 'r-badge badge-ready'; roomBadge.innerHTML = "<i class='bx bx-check-circle'></i> Trống"; }
            }
            activeHeldRoomCard = null;
            if (drawerHoldTimer) clearInterval(drawerHoldTimer);
            drawerHoldTimer = null;
            try {
                await fetch(roomMap.dataset.holdUrl, {
                    method: 'POST', keepalive: true,
                    headers: {'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'},
                    body: new URLSearchParams({action:'huyGiu', idPhong:roomId})
                });
            } catch (_) { /* The database expiry still releases the hold automatically. */ }
        }
        function scheduleRoomHoldRefresh() {
            updateDrawerDateLimits();
            if (!document.getElementById('bookingFormSection').dataset.roomId) return;
            clearTimeout(roomHoldDateDebounce);
            roomHoldDateDebounce = setTimeout(requestDrawerRoomHold, 250);
        }
        drawerCheckIn.addEventListener('change', scheduleRoomHoldRefresh);
        drawerCheckOut.addEventListener('change', scheduleRoomHoldRefresh);
        drawerDateForm.addEventListener('submit', event => {
            updateDrawerDateLimits();
            const checkIn = drawerCheckIn.value;
            const checkOut = drawerCheckOut.value;
            const nights = (Date.parse(checkOut + 'T12:00:00') - Date.parse(checkIn + 'T12:00:00')) / 86400000;
            if (!checkIn || !checkOut || nights < 1 || nights > 30) {
                event.preventDefault();
                drawerCheckOut.setCustomValidity(nights > 30 ? 'Mỗi đơn đặt phòng tối đa 30 đêm.' : 'Ngày trả phòng phải sau ngày nhận phòng.');
                drawerCheckOut.reportValidity();
                return;
            }
            drawerCheckOut.setCustomValidity('');
            if (!heldRoomId || heldRoomId !== document.getElementById('bookingFormSection').dataset.roomId
                    || heldCheckIn !== drawerCheckIn.value || heldCheckOut !== drawerCheckOut.value) {
                event.preventDefault();
                requestDrawerRoomHold();
                return;
            }
            bookingSubmitting = true;
        });

        function showDrawerCustomerEmail(show, message, requireEmail, readOnly = false) {
            const group = document.getElementById('drawerCustomerEmailGroup');
            const email = document.getElementById('drawerCustomerEmail');
            group.style.display = show ? 'block' : 'none';
            email.required = !!requireEmail;
            email.readOnly = !!readOnly;
            document.getElementById('drawerCustomerEmailLabel').innerHTML = readOnly
                ? 'Email trong hồ sơ khách hàng'
                : requireEmail ? 'Email khách hàng mới <span style="color:red">*</span>' : 'Email khách hàng';
            document.getElementById('drawerCustomerLookupMessage').textContent = message || '';
        }
        async function checkDrawerCustomerPhone() {
            const phoneInput = document.getElementById('drawerCustomerPhone');
            const phone = phoneInput.value.trim();
            const email = document.getElementById('drawerCustomerEmail');
            if (!phone) { showDrawerCustomerEmail(false, '', false); email.value = ''; return; }
            if (customerLookupRequest) customerLookupRequest.abort();
            customerLookupRequest = new AbortController();
            showDrawerCustomerEmail(true, 'Đang kiểm tra số điện thoại trong hồ sơ khách hàng…', false);
            try {
                const url = new URL(customerLookupUrl, window.location.href);
                url.searchParams.set('soDienThoai', phone);
                const response = await fetch(url, {credentials:'same-origin', cache:'no-store', signal:customerLookupRequest.signal});
                if (!response.ok) throw new Error('lookup failed');
                const result = await response.json();
                if (phoneInput.value.trim() !== phone) return;
                if (result.exists) {
                    email.value = result.email || '';
                    showDrawerCustomerEmail(true, result.email ? 'Email đã được tự lấy từ hồ sơ khách hàng.' : 'Khách hàng đã có hồ sơ nhưng chưa lưu email.', false, true);
                } else {
                    email.value = '';
                    showDrawerCustomerEmail(true, 'Số điện thoại chưa có trong hồ sơ. Nhập email để tạo khách hàng mới.', true);
                }
            } catch (error) {
                if (error.name !== 'AbortError' && phoneInput.value.trim() === phone)
                    showDrawerCustomerEmail(true, 'Không kiểm tra được số điện thoại. Hãy thử lại trước khi lưu đơn.', false);
            }
        }
        document.getElementById('drawerCustomerPhone').addEventListener('blur', checkDrawerCustomerPhone);
        document.getElementById('drawerCustomerPhone').addEventListener('input', () => {
            clearTimeout(customerLookupTimer);
            customerLookupTimer = setTimeout(checkDrawerCustomerPhone, 450);
        });

        function renderDrawerGuests(roomId) {
            const adults = parseInt(document.querySelector('#bookingFormSection [name="nguoiLon"]').value || '1', 10);
            const children = parseInt(document.querySelector('#bookingFormSection [name="treEm"]').value || '0', 10);
            const children6To11 = parseInt(document.querySelector('#bookingFormSection [name="treEm6_11"]').value || '0', 10);
            window.renderBookingOccupants(document.getElementById('drawerOccupants'), [adults, children, children6To11], roomId);
        }
        document.querySelectorAll('#bookingFormSection select[name="nguoiLon"], #bookingFormSection select[name="treEm"], #bookingFormSection select[name="treEm6_11"]')
            .forEach(input => input.addEventListener('change', () => {
                const roomId = document.getElementById('drawerFormIdPhong').value;
                if (roomId) renderDrawerGuests(roomId);
            }));

        function toggleDrawerServiceForm(show) {
            const panel = document.getElementById('drawerServiceFormPanel');
            if (!panel) return;
            panel.style.display = show ? 'block' : 'none';
            if (show) panel.scrollIntoView({behavior: 'smooth', block: 'nearest'});
        }

        const refreshDrawerServiceCoupons = window.initServiceCouponSuggester?.({
            selectEl: document.getElementById('drawerServiceCoupon'),
            hintEl: document.getElementById('drawerServiceCouponHint'),
            getContext: () => ({
                subtotal: Number(document.getElementById('drawerServiceSubtotal')?.value || 0),
                tierPercent: Number(activeHeldRoomCard?.dataset.roomTierPercent || 0),
                baseOrderTotal: activeHeldRoomCard?.dataset.roomBookingId && activeHeldRoomCard?.dataset.roomBaseTotal !== ''
                    ? Number(activeHeldRoomCard.dataset.roomBaseTotal) : null,
                eligibleCodes: activeHeldRoomCard?.dataset.roomBookingId
                    ? (activeHeldRoomCard.dataset.roomEligibleCoupons ?? '') : null
            })
        });

        function updateDrawerServiceSubtotal() {
            const select = document.getElementById('drawerServiceSelect');
            const quantity = document.getElementById('drawerServiceQuantity');
            const subtotal = document.getElementById('drawerServiceSubtotal');
            if (!select || !quantity || !subtotal) return;
            const price = Number(select.selectedOptions[0]?.dataset.price || 0);
            const count = Math.max(1, Math.trunc(Number(quantity.value) || 1));
            subtotal.value = Math.round(price * count);
            refreshDrawerServiceCoupons?.();
        }
        document.getElementById('drawerServiceSelect')?.addEventListener('change', updateDrawerServiceSubtotal);
        document.getElementById('drawerServiceQuantity')?.addEventListener('input', updateDrawerServiceSubtotal);

        function openRoomDrawer(room) {
            if (activeHeldRoomCard && activeHeldRoomCard !== room) holdRequestSequence++;
            if (heldRoomId && heldRoomId !== room.dataset.roomId) releaseDrawerRoomHold();
            bookingSubmitting = false;
            activeHeldRoomCard = room;
            const {roomId:id, roomCode:code, roomType:type, roomDescription:description, roomView:view, roomPrice:price, roomStatus:status, roomFloor:floor, roomBuilding:building, roomAmenities:amenities} = room.dataset;
            const roomState = (status || '').trim().replace(/[đĐ]/g, ch => ch === 'đ' ? 'd' : 'D')
                .normalize('NFD').replace(/[\u0300-\u036f]/g, '')
                .toUpperCase().replace(/[^A-Z0-9]+/g, '_').replace(/^_|_$/g, '');
            const isOccupiedRoom = ['DANG_O', 'KHACH_DANG_O', 'DANG_LUU_TRU', 'KHACH_DANG_LUU_TRU'].includes(roomState);
            const drawer = document.getElementById('roomDrawer');
            const backdrop = document.getElementById('drawerBackdrop');
            drawer.classList.add('open');
            backdrop.classList.add('open');
            document.getElementById('drawerFormIdPhong').value = id;
            document.getElementById('drawerStatusIdPhong').value = id;
            document.getElementById('drawerRoomCode').innerHTML = "<i class='bx bx-hotel' style='color:#6d9886;'></i> Phòng " + code;
            document.getElementById('drawerLocation').innerText = "Tòa " + building + " — Tầng " + floor;
            document.getElementById('drawerType').innerText = type;
            document.getElementById('drawerView').innerText = view || "Chưa cập nhật";
            document.getElementById('drawerDescription').innerText = description || "Chưa có mô tả.";
            document.getElementById('drawerPrice').innerText = Number(price).toLocaleString('vi-VN') + " ₫ / đêm";
            const amenityBox = document.getElementById('drawerAmenities');
            amenityBox.replaceChildren();
            const amenityNames = (amenities || '').split('|').filter(Boolean);
            if (amenityNames.length === 0) {
                const empty = document.createElement('span'); empty.className = 'amenity-pill-item'; empty.textContent = 'Chưa khai báo tiện nghi cho phòng này.'; amenityBox.appendChild(empty);
            } else amenityNames.forEach(name => { const item = document.createElement('span'); item.className = 'amenity-pill-item'; item.textContent = name; amenityBox.appendChild(item); });
            drawerCheckIn.value = earliestCheckInValue();
            drawerCheckOut.value = plusOneDay(drawerCheckIn.value);
            window.refreshLocalizedDateInput?.(drawerCheckIn);
            window.refreshLocalizedDateInput?.(drawerCheckOut);
            updateDrawerDateLimits();
            document.querySelector('#bookingFormSection [name="tenKhach"]').value = '';
            document.getElementById('drawerCustomerPhone').value = '';
            document.getElementById('drawerCustomerEmail').value = '';
            showDrawerCustomerEmail(false, '', false);
            const adultSelect = document.querySelector('#bookingFormSection [name="nguoiLon"]');
            const adultCapacity = Math.max(1, Math.min(4, parseInt(room.dataset.roomAdultCapacity || '1', 10) || 1));
            [...adultSelect.options].forEach(option => {
                option.disabled = parseInt(option.value, 10) > adultCapacity;
                option.hidden = option.disabled;
            });
            if (parseInt(adultSelect.value, 10) > adultCapacity) adultSelect.value = String(adultCapacity);
            try { renderDrawerGuests(id); }
            catch (error) {
                console.error('Không thể tạo phần kê khai khách lưu trú:', error);
                document.getElementById('drawerOccupants').textContent = 'Không tải được phần kê khai khách lưu trú. Tải lại trang để thử lại.';
            }
            drawerHoldNotice.style.display = 'none';
            drawerSubmit.disabled = true;
            drawerSubmit.style.opacity = '.6';
            document.getElementById('drawerFullDetailLink').href = "${pageContext.request.contextPath}/quan-ly-phong/detail?id=" + id;

            // Render status badge
            const badgeEl = document.getElementById('drawerStatusBadge');
            const bookingSection = document.getElementById('bookingFormSection');
            const otherSection = document.getElementById('otherStatusSection');
            const otherMsg = document.getElementById('otherStatusMsg');
            const actionBtns = document.getElementById('statusActionButtons');
            bookingSection.dataset.roomId = '';
            bookingSection.dataset.keepOtherStatus = '';
            const drawerServiceAction = document.getElementById('drawerServiceAction');
            drawerServiceAction.style.display = 'none';
            document.getElementById('drawerServiceFormPanel').style.display = 'none';
            document.getElementById('drawerServiceBookingId').value = room.dataset.roomBookingId || '';
            document.getElementById('drawerServiceRoomId').value = id;
            document.getElementById('drawerServiceBookingPreview').value = room.dataset.roomBookingCode
                ? room.dataset.roomBookingCode
                : 'Tự động theo đơn lưu trú của phòng';
            document.getElementById('drawerServiceSelect').value = '';
            document.getElementById('drawerServiceQuantity').value = '1';
            document.getElementById('drawerServiceCoupon').value = '';
            updateDrawerServiceSubtotal();
            toggleDrawerServiceForm(false);

            const isReadyRoom = ['SAN_SANG', 'SAN_SANG_TRONG', 'TRONG', 'TRONG_PHONG', 'PHONG_TRONG', 'AVAILABLE'].includes(roomState)
                || room.classList.contains('st-ready');
            const isHeldRoom = ['GIU_CHO', 'DAT_TRUOC', 'TAM_GIU'].includes(roomState);
            const isDateCheckRoom = isHeldRoom || isOccupiedRoom || ['CAN_DON', 'CHO_DON', 'CHO_DON_DEP'].includes(roomState);
            const isMyTemporaryHold = isHeldRoom && room.dataset.roomHoldMine === 'true';
            room.dataset.canToggleReadyHoldVisual = (isReadyRoom || isMyTemporaryHold) ? 'true' : 'false';
            if (isMyTemporaryHold && roomMap.dataset.canQuickBook === 'true' && room.dataset.roomTypeId) {
                badgeEl.innerHTML = '<span class="badge" style="background:#f3e5f5;color:#8e24aa;padding:4px 10px;border-radius:12px;font-weight:700;"><i class="bx bx-time-five"></i> Giữ chỗ (đang tạm giữ)</span>';
                bookingSection.style.display = 'block';
                bookingSection.dataset.roomId = id;
                otherSection.style.display = 'none';
                requestDrawerRoomHold();
            } else if (isReadyRoom) {
                badgeEl.innerHTML = '<span class="badge" style="background:#e8f5e9; color:#2e7d32; padding:4px 10px; border-radius:12px; font-weight:700;">Sẵn sàng (Trống)</span>';
                if (!room.dataset.roomTypeId) {
                    bookingSection.style.display = 'none';
                    otherSection.style.display = 'block';
                    otherMsg.textContent = 'Phòng chưa được phân loại nên chưa thể tạo đặt phòng. Vui lòng gán loại phòng trước.';
                    actionBtns.replaceChildren();
                } else if (roomMap.dataset.canQuickBook === 'true') {
                    bookingSection.style.display = 'block';
                    bookingSection.dataset.roomId = id;
                    otherSection.style.display = 'none';
                    heldRoomId = null;
                    requestDrawerRoomHold();
                } else {
                    bookingSection.style.display = 'none';
                    otherSection.style.display = 'block';
                    otherMsg.textContent = 'Chức năng tạo đặt phòng trên sơ đồ dành cho Admin, Quản lý và Lễ tân.';
                    actionBtns.replaceChildren();
                }
            } else if (isDateCheckRoom && roomMap.dataset.canQuickBook === 'true') {
                badgeEl.innerHTML = isOccupiedRoom
                    ? '<span class="badge" style="background:#e3f2fd;color:#1565c0;padding:4px 10px;border-radius:12px;font-weight:700;">Khách đang lưu trú</span>'
                    : '<span class="badge" style="background:#fff8e1;color:#8a6100;padding:4px 10px;border-radius:12px;font-weight:700;">' + (status || 'Đang có trạng thái vận hành') + '</span>';
                if (!room.dataset.roomTypeId) {
                    bookingSection.style.display = 'none';
                    otherSection.style.display = 'block';
                    otherMsg.textContent = 'Phòng chưa được phân loại nên chưa thể tạo đặt phòng. Vui lòng gán loại phòng trước.';
                    actionBtns.replaceChildren();
                } else {
                    bookingSection.style.display = 'block';
                    bookingSection.dataset.roomId = id;
                    bookingSection.dataset.keepOtherStatus = 'true';
                    otherSection.style.display = 'block';
                    otherMsg.textContent = isOccupiedRoom
                        ? 'Phòng đang có khách lưu trú. Bạn có thể thêm dịch vụ, trả phòng, hoặc chọn ngày nhận/trả để đặt trước nếu khoảng thời gian đó còn trống.'
                        : 'Phòng hiện đang ' + (status || 'được sử dụng') + '. Chọn ngày nhận và trả phòng; nếu khoảng thời gian không trùng đơn khác và đủ thời gian dọn, hệ thống sẽ cho đặt.';
                    if (isHeldRoom && roomState !== 'TAM_GIU') {
                        actionBtns.innerHTML = `
                            <button type="button" class="btn" style="padding:10px;font-size:13px;font-weight:700;background:#1565c0;color:#fff;border:1px solid #1565c0;border-radius:8px;" onclick="submitStatusChange('DANG_O')"><i class='bx bx-log-in-circle'></i> Khách đến nhận phòng (Check-in)</button>
                            <button type="button" class="btn btn-ghost" style="padding:10px;font-size:13px;font-weight:700;color:#c62828;border:1px solid #ef9a9a;border-radius:8px;" onclick="if(confirm('Hủy giữ chỗ và trả phòng về trạng thái Sẵn sàng?')) submitStatusChange('SAN_SANG')"><i class='bx bx-x-circle'></i> Hủy giữ chỗ</button>`;
                    } else if (isOccupiedRoom) {
                        const payHref = room.dataset.roomBookingId
                            ? '${pageContext.request.contextPath}/hoa-don?id=' + encodeURIComponent(room.dataset.roomBookingId)
                            : '${pageContext.request.contextPath}/thanh-toan';
                        actionBtns.innerHTML =
                            '<a href="' + payHref + '" class="btn btn-success" style="padding:10px;font-size:13px;font-weight:700;text-align:center;text-decoration:none;display:inline-flex;align-items:center;justify-content:center;gap:6px;"><i class=\'bx bx-credit-card\'></i> Thanh toán hóa đơn</a>' +
                            '<button type="button" class="btn btn-warning" style="padding:10px;font-size:13px;font-weight:700;" onclick="submitStatusChange(\'CAN_DON\')"><i class=\'bx bx-log-out-circle\'></i> Khách trả phòng (Check-out)</button>';
                    } else if (['CAN_DON', 'CHO_DON', 'CHO_DON_DEP'].includes(roomState)) {
                        actionBtns.innerHTML = `<button type="button" class="btn btn-success" style="padding:10px;font-size:13px;font-weight:700;" onclick="submitStatusChange('SAN_SANG')"><i class='bx bx-check-double'></i> Đã dọn phòng xong</button>`;
                    } else {
                        actionBtns.replaceChildren();
                    }
                    requestDrawerRoomHold();
                }
            } else if (roomState === 'TAM_GIU') {
                badgeEl.innerHTML = '<span class="badge" style="background:#f3e5f5;color:#8e24aa;padding:4px 10px;border-radius:12px;font-weight:700;"><i class="bx bx-time-five"></i> Giữ chỗ (Tạm giữ)</span>';
                bookingSection.style.display = 'none';
                otherSection.style.display = 'block';
                otherMsg.textContent = 'Phòng đang được một phiên khác tạm giữ để tạo đơn. Phòng sẽ tự mở lại khi hết 15 phút hoặc người giữ phòng hủy thao tác.';
                actionBtns.replaceChildren();
            } else if (isHeldRoom) {
                badgeEl.innerHTML = '<span class="badge" style="background:#f3e5f5; color:#8e24aa; padding:4px 10px; border-radius:12px; font-weight:700;"><i class=\'bx bx-time-five\'></i> Giữ chỗ</span>';
                bookingSection.style.display = 'none';
                otherSection.style.display = 'block';
                otherMsg.innerHTML = `
                    <div style="background:#faf5fc; border:1px solid #e1bee7; border-radius:8px; padding:10px 12px; margin-bottom:12px; color:#6a1b9a;">
                        <div style="font-weight:700; display:flex; align-items:center; gap:6px; margin-bottom:4px;">
                            <i class='bx bx-lock-alt' style="font-size:16px;"></i> Phòng đang được giữ chỗ / đặt trước
                        </div>
                        <div style="font-size:12px; line-height:1.4;">
                            Phòng đang được đặt trước hoặc được một phiên khác tạm giữ để hoàn tất đặt phòng. Khung tạo đơn chỉ mở với phòng trống hoặc phòng do chính phiên này tạm giữ.
                        </div>
                    </div>
                    <span style="font-size:12.5px; font-weight:700; color:#2b3a33;">Thao tác khả dụng cho Lễ tân / Quản lý:</span>
                `;
                actionBtns.innerHTML = `
                    <button type="button" class="btn" style="padding:10px; font-size:13px; font-weight:700; background:#1565c0; color:#fff; border:1px solid #1565c0; border-radius:8px;" onclick="submitStatusChange('DANG_O')">
                        <i class='bx bx-log-in-circle'></i> Khách Đến Nhận Phòng (Check-in) -> Đang Ở
                    </button>
                    <button type="button" class="btn btn-ghost" style="padding:10px; font-size:13px; font-weight:700; color:#c62828; border:1px solid #ef9a9a; border-radius:8px;" onclick="if(confirm('Bạn có chắc muốn hủy phiên giữ chỗ và trả phòng về trạng thái Sẵn sàng?')) submitStatusChange('SAN_SANG')">
                        <i class='bx bx-x-circle'></i> Hủy Giữ Chỗ -> Trả Lại Sẵn Sàng (Trống)
                    </button>
                `;
            } else if (isOccupiedRoom) {
                badgeEl.innerHTML = '<span class="badge" style="background:#e3f2fd; color:#1565c0; padding:4px 10px; border-radius:12px; font-weight:700;">Khách đang lưu trú</span>';
                bookingSection.style.display = 'none';
                otherSection.style.display = 'block';
                otherMsg.innerHTML = "<b>Phòng đang có khách lưu trú.</b> Bạn có thể thực hiện trả phòng (Check-out) để chuyển trạng thái sang Chờ dọn phòng:";
                const payHref = room.dataset.roomBookingId
                    ? '${pageContext.request.contextPath}/hoa-don?id=' + encodeURIComponent(room.dataset.roomBookingId)
                    : '${pageContext.request.contextPath}/thanh-toan';
                actionBtns.innerHTML =
                    '<a href="' + payHref + '" class="btn btn-success" style="padding:10px; font-size:13px; font-weight:700; text-align:center; text-decoration:none; display:inline-flex; align-items:center; justify-content:center; gap:6px;">' +
                        '<i class=\'bx bx-credit-card\'></i> Thanh toán hóa đơn' +
                    '</a>' +
                    '<button type="button" class="btn btn-warning" style="padding:10px; font-size:13px; font-weight:700;" onclick="submitStatusChange(\'CAN_DON\')">' +
                        '<i class=\'bx bx-log-out-circle\'></i> Khách Trả Phòng (Check-out) -> Cần Dọn' +
                    '</button>';
            } else if (['CAN_DON', 'CHO_DON', 'CHO_DON_DEP'].includes(roomState)) {
                badgeEl.innerHTML = '<span class="badge" style="background:#fff8e1; color:#f57f17; padding:4px 10px; border-radius:12px; font-weight:700;">Chờ dọn phòng</span>';
                bookingSection.style.display = 'none';
                otherSection.style.display = 'block';
                otherMsg.innerHTML = "<b>Phòng vừa trả và đang chờ dọn vệ sinh.</b> Sau khi nhân viên buồng phòng dọn xong, bấm nút dưới để chuyển sang Sẵn sàng:";
                actionBtns.innerHTML = `
                    <button type="button" class="btn btn-success" style="padding:10px; font-size:13px; font-weight:700;" onclick="submitStatusChange('SAN_SANG')">
                        <i class='bx bx-check-double'></i> Đã Dọn Phòng Xong -> Sẵn Sàng Đón Khách
                    </button>
                `;
            } else if (['BAO_TRI', 'DANG_BAO_TRI'].includes(roomState)) {
                const chuaPhanLoai = !room.dataset.roomTypeId;
                badgeEl.innerHTML = '<span class="badge" style="background:#ffebee; color:#c62828; padding:4px 10px; border-radius:12px; font-weight:700;">Đang bảo trì kỹ thuật</span>';
                bookingSection.style.display = 'none';
                otherSection.style.display = 'block';
                if (chuaPhanLoai) {
                    otherMsg.innerHTML = '<b>Phòng chưa được phân loại.</b> Hệ thống tạm khóa phòng như đang bảo trì kỹ thuật. Hãy gán loại phòng trước khi mở lại để nhận đặt phòng.';
                    actionBtns.replaceChildren();
                } else {
                    otherMsg.innerHTML = "<b>Phòng đang trong quy trình bảo trì / sửa chữa thiết bị.</b> Khi hoàn tất kỹ thuật, bấm nút dưới để đưa vào hoạt động:";
                    actionBtns.innerHTML = `
                    <button type="button" class="btn btn-success" style="padding:10px; font-size:13px; font-weight:700;" onclick="submitStatusChange('SAN_SANG')">
                        <i class='bx bx-wrench'></i> Hoàn Tất Sửa Chữa -> Sẵn Sàng Đón Khách
                    </button>
                    `;
                }
            } else {
                badgeEl.innerHTML = '<span class="badge" style="background:#fff8e1;color:#8a6100;padding:4px 10px;border-radius:12px;font-weight:700;">Chưa xác định trạng thái</span>';
                bookingSection.style.display = 'none';
                otherSection.style.display = 'block';
                otherMsg.textContent = 'Phòng đang có mã trạng thái “' + (status || 'trống') + '” chưa được nhận diện. Chưa thể mở form đặt phòng; vui lòng nhờ quản lý kiểm tra trạng thái phòng.';
                actionBtns.replaceChildren();
            }

            if (isOccupiedRoom) {
                const bookingId = (room.dataset.roomBookingId || '').trim();
                const bookingQuery = bookingId ? "&bookingId=" + encodeURIComponent(bookingId) : '';
                document.getElementById('drawerAddServiceLink').href = "${pageContext.request.contextPath}/quan-ly-dich-vu/booking-use?roomId="
                    + encodeURIComponent(id) + bookingQuery;
                drawerServiceAction.style.display = 'block';
            }

        }

        const roomMap = document.getElementById('matrixFloorsList');
        document.addEventListener('click', event => {
            const room = event.target instanceof Element ? event.target.closest('.room-box') : null;
            if (room) openRoomDrawer(room);
        });
        document.addEventListener('keydown', event => {
            if (event.key !== 'Enter' && event.key !== ' ') return;
            const room = event.target instanceof Element ? event.target.closest('.room-box') : null;
            if (!room) return;
            event.preventDefault();
            openRoomDrawer(room);
        });

        function closeRoomDrawer() {
            holdRequestSequence++;
            releaseDrawerRoomHold();
            document.getElementById('bookingFormSection').dataset.roomId = '';
            if (!heldRoomId && activeHeldRoomCard && activeHeldRoomCard.dataset.roomHoldMine === 'true'
                    && activeHeldRoomCard.dataset.canToggleReadyHoldVisual === 'true') {
                activeHeldRoomCard.dataset.roomHoldMine = 'false';
                activeHeldRoomCard.dataset.roomStatus = 'Sẵn sàng';
                activeHeldRoomCard.classList.remove('st-reserved');
                activeHeldRoomCard.classList.add('st-ready');
                const roomBadge = activeHeldRoomCard.querySelector('.r-badge');
                if (roomBadge) { roomBadge.className = 'r-badge badge-ready'; roomBadge.innerHTML = "<i class='bx bx-check-circle'></i> Trống"; }
                activeHeldRoomCard = null;
            }
            drawerSubmit.disabled = true;
            drawerSubmit.style.opacity = '.6';
            document.getElementById('roomDrawer').classList.remove('open');
            document.getElementById('drawerBackdrop').classList.remove('open');
        }

        function submitStatusChange(newStatus) {
            document.getElementById('drawerStatusNewVal').value = newStatus;
            document.getElementById('statusChangeForm').submit();
        }

        let activeFloorRange = 'ALL';

        function normalizeRoomFilter(value) {
            return (value || '').toString().normalize('NFD').replace(/[\u0300-\u036f]/g, '')
                .replace(/đ/g, 'd').replace(/Đ/g, 'D').toUpperCase().replace(/[^A-Z0-9]+/g, '_');
        }

        function roomStatusMatches(filterValue, roomValue) {
            if (!filterValue || filterValue === 'ALL') return true;
            const status = normalizeRoomFilter(roomValue);
            const groups = {
                SAN_SANG: ['SAN_SANG', 'TRONG', 'TRONG_PHONG', 'AVAILABLE'],
                GIU_CHO: ['GIU_CHO', 'DAT_TRUOC', 'TAM_GIU'],
                DANG_O: ['DANG_O', 'KHACH_DANG_O', 'DANG_LUU_TRU'],
                CAN_DON: ['CAN_DON', 'CHO_DON', 'CHO_DON_DEP'],
                BAO_TRI: ['BAO_TRI', 'DANG_BAO_TRI', 'BAO_TRI_KY_THUAT']
            };
            return (groups[filterValue] || [normalizeRoomFilter(filterValue)]).includes(status);
        }

        function applyRoomMapFilters() {
            const form = document.getElementById('filterForm');
            if (!form) return;
            const value = name => form.elements[name] ? form.elements[name].value.trim() : '';
            const floor = value('tang');
            const type = value('loaiPhong');
            const view = value('view');
            const status = value('trangThai');
            const search = normalizeRoomFilter(value('search'));
            const minPriceValue = value('minPrice');
            const maxPriceValue = value('maxPrice');
            const minPrice = minPriceValue === '' ? null : Number(minPriceValue);
            const maxPrice = maxPriceValue === '' ? null : Number(maxPriceValue);
            const cards = document.querySelectorAll('.room-box');
            cards.forEach(card => {
                const cardFloor = parseInt(card.dataset.roomFloor || '0', 10);
                const floorRangeMatch = activeFloorRange === 'ALL' || (() => {
                    const [min, max] = activeFloorRange.split('-').map(Number);
                    return cardFloor >= min && cardFloor <= max;
                })();
                const price = Number(card.dataset.roomPrice || 0);
                const matches = floorRangeMatch
                    && (floor === 'ALL' || !floor || card.dataset.roomFloor === floor)
                    && (type === 'ALL' || !type || card.dataset.roomTypeId === type)
                    && (view === 'ALL' || !view || normalizeRoomFilter(card.dataset.roomView).includes(normalizeRoomFilter(view)))
                    && roomStatusMatches(status, card.dataset.roomStatus)
                    && (minPrice === null || price >= minPrice)
                    && (maxPrice === null || price <= maxPrice)
                    && (!search || normalizeRoomFilter(card.dataset.roomCode).includes(search));
                card.hidden = !matches;
            });

            let visibleCards = 0;
            document.querySelectorAll('.floor-row').forEach(row => {
                const visibleInRow = [...row.querySelectorAll('.room-box')].some(card => !card.hidden);
                row.hidden = !visibleInRow;
                if (visibleInRow) visibleCards++;
            });
            const emptyMessage = document.getElementById('mapNoResults');
            if (emptyMessage) emptyMessage.style.display = visibleCards ? 'none' : 'block';
        }

        // Lọc tầng hiển thị nhanh ở sơ đồ, kết hợp với các tiêu chí trong form.
        function filterFloorTab(range, btn) {
            document.querySelectorAll('.floor-tab-btn').forEach(b => b.classList.remove('active'));
            if (btn) btn.classList.add('active');
            activeFloorRange = range;
            applyRoomMapFilters();
        }

        // Lọc tiêu chí có sẵn ngay trên sơ đồ; ngày gửi lên cùng route để tính trống theo lịch.
        (() => {
            const form = document.getElementById('filterForm');
            if (!form) return;
            form.querySelectorAll('select[name="tang"], select[name="loaiPhong"], select[name="view"], select[name="trangThai"]')
                .forEach(control => control.addEventListener('change', applyRoomMapFilters));
            const checkIn = form.querySelector('[name="checkInDate"]');
            const checkOut = form.querySelector('[name="checkOutDate"]');
            [checkIn, checkOut].filter(Boolean).forEach(control => control.addEventListener('change', () => {
                if (checkIn.value && checkOut.value) form.requestSubmit();
            }));
            const search = form.querySelector('[name="search"]');
            if (search) search.addEventListener('input', applyRoomMapFilters);
            const minPrice = form.querySelector('[name="minPrice"]');
            const maxPrice = form.querySelector('[name="maxPrice"]');
            const minLabel = document.getElementById('mapMinPriceLabel');
            const maxLabel = document.getElementById('mapMaxPriceLabel');
            const priceTrack = document.querySelector('#mapPriceSlider .price-range-track');
            if (minPrice && maxPrice) {
                const prices = [...document.querySelectorAll('.room-box')]
                    .map(card => Number(card.dataset.roomPrice || 0)).filter(price => price > 0);
                const urlParams = new URLSearchParams(window.location.search);
                const selectedMax = Number(maxPrice.value || 0);
                const observedMax = Math.ceil(Math.max(0, ...prices) / 1000) * 1000;
                const scaleMax = observedMax > 0 ? Math.max(1000, observedMax) : 100000000;
                minPrice.max = maxPrice.max = String(scaleMax);
                if (!urlParams.has('maxPrice') || selectedMax > scaleMax || (observedMax > 1000 && selectedMax <= 1000)) {
                    maxPrice.value = String(scaleMax);
                }
                minPrice.value = String(Math.min(Number(minPrice.value || 0), Number(maxPrice.value)));
                minPrice.style.zIndex = '2';
                maxPrice.style.zIndex = '1';

                const formatPrice = value => Number(value).toLocaleString('vi-VN') + ' ₫';
                const renderPriceRange = changed => {
                    if (Number(minPrice.value) > Number(maxPrice.value)) {
                        if (changed === minPrice) minPrice.value = maxPrice.value;
                        else maxPrice.value = minPrice.value;
                    }
                    const minPercent = Number(minPrice.value) / scaleMax * 100;
                    const maxPercent = Number(maxPrice.value) / scaleMax * 100;
                    if (minLabel) minLabel.value = formatPrice(minPrice.value);
                    if (maxLabel) maxLabel.value = Number(maxPrice.value) >= scaleMax && observedMax > 0 ? formatPrice(observedMax) : formatPrice(maxPrice.value);
                    if (priceTrack) priceTrack.style.background = `linear-gradient(to right, #dce5df ${minPercent}%, #557c56 ${minPercent}%, #557c56 ${maxPercent}%, #dce5df ${maxPercent}%)`;
                    applyRoomMapFilters();
                };
                minPrice.addEventListener('pointerdown', () => { minPrice.style.zIndex = '3'; maxPrice.style.zIndex = '2'; });
                maxPrice.addEventListener('pointerdown', () => { maxPrice.style.zIndex = '3'; minPrice.style.zIndex = '2'; });
                minPrice.addEventListener('input', () => renderPriceRange(minPrice));
                maxPrice.addEventListener('input', () => renderPriceRange(maxPrice));
                renderPriceRange();
            }
            const resetButton = document.getElementById('resetMapFilters');
            if (resetButton) resetButton.addEventListener('click', () => {
                ['tang', 'loaiPhong', 'view', 'trangThai'].forEach(name => {
                    const control = form.elements[name];
                    if (control) control.value = 'ALL';
                });
                if (search) search.value = '';
                if (minPrice && maxPrice) {
                    minPrice.value = '0';
                    maxPrice.value = maxPrice.max;
                    minPrice.style.zIndex = '2';
                    maxPrice.style.zIndex = '1';
                    minPrice.dispatchEvent(new Event('input', { bubbles: true }));
                    maxPrice.dispatchEvent(new Event('input', { bubbles: true }));
                }
                activeFloorRange = 'ALL';
                document.querySelectorAll('.floor-tab-btn').forEach((button, index) => button.classList.toggle('active', index === 0));
                applyRoomMapFilters();
            });
            form.addEventListener('submit', event => {
                if ((checkIn.value && !checkOut.value) || (!checkIn.value && checkOut.value)) {
                    event.preventDefault();
                    applyRoomMapFilters();
                    (checkIn.value ? checkOut : checkIn).focus();
                } else if (!checkIn.value && !checkOut.value) {
                    event.preventDefault();
                    applyRoomMapFilters();
                }
            });
            applyRoomMapFilters();
        })();

        // Bấm phím Escape đóng drawer
        const openRoomIdOnLoad = '${openRoomId != null ? openRoomId : ""}';
        if (openRoomIdOnLoad) {
            const targetRoom = document.querySelector('.room-box[data-room-id="' + openRoomIdOnLoad + '"]');
            if (targetRoom) openRoomDrawer(targetRoom);
        }
        document.addEventListener('keydown', function(e) {
            if (e.key === 'Escape') {
                closeRoomDrawer();
            }
        });

    </script>
</body>
</html>
