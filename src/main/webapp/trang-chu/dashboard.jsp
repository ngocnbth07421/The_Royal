<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ include file="/layout/header.jspf" %>

<style>
    .dashboard-intro { margin-bottom: 20px; }
    .dashboard-intro h1 { margin: 0 0 5px; font-size: 25px; }
    .dashboard-intro p { margin: 0; color: var(--text-muted); }
    .dashboard-stats-grid { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 16px; }
    .dashboard-stat {
        min-width: 0; padding: 20px; background: var(--surface); border: 1px solid var(--border-color);
        border-radius: var(--radius-lg); box-shadow: var(--shadow-sm);
    }
    .dashboard-stat-head { display: flex; align-items: center; gap: 12px; margin-bottom: 14px; }
    .dashboard-stat-icon {
        width: 42px; height: 42px; display: grid; place-items: center; flex: 0 0 42px;
        border-radius: 11px; color: var(--color-primary-dark); background: var(--color-primary-light); font-size: 21px;
    }
    .dashboard-stat:nth-child(5) .dashboard-stat-icon { color: #9a7623; background: var(--color-gold-light); }
    .dashboard-stat-title { margin: 0; font: 700 14px 'DM Sans', sans-serif; color: var(--text-main); }
    .dashboard-stat-value { margin: 0; font-size: 27px; line-height: 1.2; font-weight: 700; color: var(--color-dark); font-variant-numeric: tabular-nums; }
    .dashboard-stat-caption { margin-top: 5px; font-size: 11px; color: var(--text-muted); }
    .dashboard-stat-details { display: grid; gap: 7px; margin-top: 14px; padding-top: 12px; border-top: 1px solid var(--border-light); }
    .dashboard-stat-detail { display: flex; justify-content: space-between; gap: 12px; font-size: 12px; color: var(--text-muted); }
    .dashboard-stat-detail b { color: var(--text-main); font-variant-numeric: tabular-nums; }
    .dashboard-stat-note { margin: 12px 0 0; font-size: 11px; line-height: 1.45; color: var(--text-muted); }
    .dashboard-revenue-chart { grid-column: 1 / -1; }
    .dashboard-booking-charts { grid-column: 1 / -1; display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 16px; }
    .dashboard-pie-layout { display: flex; align-items: center; gap: 22px; }
    .dashboard-pie { width: 150px; aspect-ratio: 1; flex: 0 0 150px; border-radius: 50%; display: grid; place-items: center; }
    .dashboard-pie-center { width: 57%; aspect-ratio: 1; border-radius: 50%; background: var(--surface); display: grid; place-content: center; text-align: center; color: var(--text-main); font-weight: 700; }
    .dashboard-pie-legend { flex: 1; min-width: 0; display: grid; gap: 8px; max-height: 245px; overflow-y: auto; }
    .dashboard-pie-row { display: grid; grid-template-columns: 10px minmax(0, 1fr) auto; gap: 8px; align-items: center; color: var(--text-muted); font-size: 12px; }
    .dashboard-pie-dot { width: 10px; height: 10px; border-radius: 50%; }
    .dashboard-pie-row b { color: var(--text-main); font-variant-numeric: tabular-nums; }
    @media (max-width: 900px) { .dashboard-booking-charts { grid-template-columns: 1fr; } }
    @media (max-width: 480px) { .dashboard-pie-layout { flex-direction: column; align-items: stretch; } .dashboard-pie { flex-basis: auto; align-self: center; } }
    .dashboard-revenue-chart .dashboard-stat-head { justify-content: space-between; }
    .dashboard-revenue-total { margin: 0 0 2px; font-size: 27px; line-height: 1.2; font-weight: 700; color: var(--color-dark); font-variant-numeric: tabular-nums; }
    .revenue-filter-form { display: flex; flex-wrap: nowrap; align-items: end; gap: 10px; margin: 8px 0 12px; }
    .revenue-filter-field { min-width: 90px; flex: 1 1 0; display: grid; gap: 5px; color: var(--text-muted); font: 500 12px 'DM Sans', sans-serif; }
    .revenue-date-field { min-width: 128px; }
    .revenue-filter-field select, .revenue-filter-field input { box-sizing: border-box; width: 100%; min-width: 0; height: 42px; padding: 8px 11px; border: 1px solid var(--border-color); border-radius: 9px; background: var(--surface); color: var(--text-main); font: 400 13px 'DM Sans', sans-serif; }
    .revenue-filter-field select:focus, .revenue-filter-field input:focus { outline: 0; border-color: var(--color-primary); box-shadow: 0 0 0 3px color-mix(in srgb, var(--color-primary) 14%, transparent); }
    .revenue-filter-actions { flex: 0 0 auto; display: flex; justify-content: flex-end; gap: 8px; margin-left: auto; }
    .dashboard-revenue-canvas-wrap { height: 330px; width: 100%; margin-top: 12px; }
    .dashboard-revenue-canvas-wrap canvas { width: 100%; height: 100%; display: block; }
    @media (max-width: 1100px) { .dashboard-stats-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); } }
    @media (max-width: 1250px) { .revenue-filter-form { flex-wrap: wrap; } .revenue-filter-field { flex: 1 1 calc(25% - 10px); } .revenue-filter-actions { margin-left: auto; } }
    @media (max-width: 900px) { .revenue-filter-field { flex: 1 1 calc(50% - 10px); } }
    @media (max-width: 650px) { .dashboard-stats-grid { grid-template-columns: 1fr; } .dashboard-stat { padding: 16px; } .revenue-filter-form { flex-wrap: wrap; } .revenue-filter-field { flex: 1 1 100%; min-width: 0; } .revenue-filter-actions { width: 100%; margin-left: 0; flex-wrap: wrap; } .revenue-filter-actions .btn { flex: 1 1 100%; } }
</style>

<div class="dashboard-content">
    <c:if test="${param.error == 'pwd_update_failed'}">
        <div class="alert alert-danger" role="alert">Không lưu được mật khẩu mới vào cơ sở dữ liệu. Vui lòng thử lại.</div>
    </c:if>
    <c:if test="${param.error == 'empty_new_pwd'}">
        <div class="alert alert-warning" role="alert">Vui lòng nhập mật khẩu mới.</div>
    </c:if>
    <c:if test="${param.error == 'wrong_old_pwd'}">
        <div class="alert alert-danger" role="alert">Mật khẩu hiện tại không chính xác.</div>
    </c:if>
    <div class="dashboard-intro">
        <div class="eyebrow">THE ROYAL HOTEL · TỔNG QUAN VẬN HÀNH</div>
        <h1>Dashboard thống kê</h1>
        <p>Các số liệu được đọc từ cơ sở dữ liệu hiện tại.</p>
    </div>

    <div class="dashboard-stats-grid">
        <article class="dashboard-stat dashboard-revenue-chart">
            <div class="dashboard-stat-head">
                <div style="display:flex;align-items:center;gap:12px"><span class="dashboard-stat-icon"><i class='bx bx-wallet'></i></span><div><h2 class="dashboard-stat-title">Doanh thu đã thu</h2><div class="dashboard-stat-caption"><c:out value="${periodLabel}"/> · <c:out value="${rangeLabel}"/></div></div></div>
                <div style="text-align:right"><p class="dashboard-revenue-total"><fmt:formatNumber value="${reportRevenueCollected}" groupingUsed="true"/> ₫</p><div class="dashboard-stat-caption"><fmt:formatNumber value="${reportPaymentCount}" groupingUsed="true"/> giao dịch thành công trong kỳ</div></div>
            </div>
            <form method="get" action="${ctx}/trang-chu" class="revenue-filter-form">
                <label class="revenue-filter-field">Xem theo
                    <select name="period" id="revenuePeriod">
                        <option value="day" ${period eq 'day' ? 'selected' : ''}>Ngày</option>
                        <option value="month" ${period eq 'month' ? 'selected' : ''}>Tháng</option>
                        <option value="quarter" ${period eq 'quarter' ? 'selected' : ''}>Quý</option>
                        <option value="year" ${period eq 'year' ? 'selected' : ''}>Năm</option>
                        <option value="range" ${period eq 'range' ? 'selected' : ''}>Khoảng ngày</option>
                    </select>
                </label>
                <label id="revenueYearField" class="revenue-filter-field" style="display:${period eq 'year' or period eq 'range' ? 'none' : 'grid'}">Năm
                    <input type="number" name="year" min="2000" max="2200" value="${selectedYear}">
                </label>
                <label id="revenueMonthField" class="revenue-filter-field" style="display:${period eq 'day' ? 'grid' : 'none'}">Tháng
                    <select name="month">
                        <c:forEach begin="1" end="12" var="m"><option value="${m}" ${selectedMonth == m ? 'selected' : ''}>${m}</option></c:forEach>
                    </select>
                </label>
                <label id="revenueStartDateField" class="revenue-filter-field revenue-date-field" style="display:${period eq 'range' ? 'grid' : 'none'}">Từ ngày
                    <input type="date" name="startDate" value="${startDate}" ${period eq 'range' ? 'required' : ''}>
                </label>
                <label id="revenueEndDateField" class="revenue-filter-field revenue-date-field" style="display:${period eq 'range' ? 'grid' : 'none'}">Đến ngày
                    <input type="date" name="endDate" value="${endDate}" ${period eq 'range' ? 'required' : ''}>
                </label>
                <label class="revenue-filter-field">Tòa
                    <select name="towerId" id="revenueTower">
                        <option value="">Tất cả tòa</option>
                        <c:forEach var="building" items="${buildings}"><option value="${building.id}" ${selectedTowerId == building.id ? 'selected' : ''}><c:out value="${building.name}"/></option></c:forEach>
                    </select>
                </label>
                <label class="revenue-filter-field">Tầng
                    <select name="floorId" id="revenueFloor">
                        <option value="">Tất cả tầng</option>
                        <c:forEach var="floor" items="${floors}"><option value="${floor.id}" data-tower="${floor.towerId}" ${selectedFloorId == floor.id ? 'selected' : ''}>Tầng <c:out value="${floor.number}"/></option></c:forEach>
                    </select>
                </label>
                <label class="revenue-filter-field">Phòng
                    <select name="roomId" id="revenueRoom">
                        <option value="">Tất cả phòng</option>
                        <c:forEach var="room" items="${rooms}"><option value="${room.id}" data-tower="${room.towerId}" data-floor="${room.floorId}" ${selectedRoomId == room.id ? 'selected' : ''}><c:out value="${room.code}"/></option></c:forEach>
                    </select>
                </label>
                <div class="revenue-filter-actions">
                    <button class="btn btn-secondary" type="submit"><i class='bx bx-filter-alt'></i> Xem báo cáo</button>
                    <button class="btn btn-primary" type="submit" name="action" value="exportRevenue" formaction="${ctx}/trang-chu"><i class='bx bx-download'></i> Xuất Excel tổng quan</button>
                </div>
            </form>
            <c:if test="${not empty rangeError}"><div class="alert alert-warning py-2" role="alert"><c:out value="${rangeError}"/></div></c:if>
            <div class="dashboard-revenue-canvas-wrap" style="position:relative;"><canvas id="dashboardRevenueChart" role="img" aria-label="Biểu đồ cột doanh thu theo đơn đặt phòng"></canvas><div id="dashboardRevenueTooltip" style="display:none;position:absolute;z-index:10;pointer-events:none;background:#1f2d27;color:#fff;padding:6px 10px;border-radius:8px;font-size:12px;font-weight:600;white-space:nowrap;box-shadow:0 4px 12px rgba(0,0,0,.18);transform:translate(-50%,-110%);"></div></div>
            <div id="dashboardRevenueData" hidden><c:forEach var="point" items="${revenueRows}"><span data-label="${fn:escapeXml(point.label)}" data-value="${point.value}"></span></c:forEach></div>
        </article>

        <div class="dashboard-booking-charts">
            <c:forEach var="chart" items="${bookingCharts}">
                <article class="dashboard-stat">
                    <div class="dashboard-stat-head">
                        <span class="dashboard-stat-icon"><i class="bx bx-pie-chart-alt-2"></i></span>
                        <div><h2 class="dashboard-stat-title"><c:out value="${chart.title}"/></h2>
                            <div class="dashboard-stat-caption"><c:out value="${chartRangeLabel}" default="Toàn bộ thời gian"/> · <c:out value="${chart.unit}"/></div></div>
                    </div>
                    <c:choose>
                        <c:when test="${empty chart.data.items}"><p class="dashboard-stat-caption">Chưa có dữ liệu để thống kê.</p></c:when>
                        <c:otherwise>
                            <div class="dashboard-pie-layout">
                                <div class="dashboard-pie" style="background: <c:out value='${chart.data.background}'/>" role="img" aria-label="<c:out value='${chart.title}'/>">
                                    <div class="dashboard-pie-center"><fmt:formatNumber value="${chart.data.total}" maxFractionDigits="2"/></div>
                                </div>
                                <div class="dashboard-pie-legend">
                                    <c:forEach var="item" items="${chart.data.items}">
                                        <div class="dashboard-pie-row">
                                            <span class="dashboard-pie-dot" style="background: <c:out value='${item.color}'/>"></span>
                                            <span><c:out value="${item.label}"/></span>
                                            <b><fmt:formatNumber value="${item.value}" maxFractionDigits="2"/> · <fmt:formatNumber value="${item.percent}" maxFractionDigits="1"/>%</b>
                                        </div>
                                    </c:forEach>
                                </div>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </article>
            </c:forEach>
        </div>

        <article class="dashboard-stat">
            <div class="dashboard-stat-head"><span class="dashboard-stat-icon"><i class='bx bx-calendar-check'></i></span><h2 class="dashboard-stat-title">Đặt phòng</h2></div>
            <p class="dashboard-stat-value"><fmt:formatNumber value="${totalBookings}" groupingUsed="true"/></p>
            <div class="dashboard-stat-caption">Tổng số đơn đặt phòng trong hệ thống</div>
            <div class="dashboard-stat-details"><c:forEach var="item" items="${bookingStatusCounts}"><div class="dashboard-stat-detail"><span><c:out value="${item.key}"/></span><b><fmt:formatNumber value="${item.value}" groupingUsed="true"/></b></div></c:forEach></div>
        </article>

        <article class="dashboard-stat">
            <div class="dashboard-stat-head"><span class="dashboard-stat-icon"><i class='bx bx-hotel'></i></span><h2 class="dashboard-stat-title">Tình trạng phòng</h2></div>
            <p class="dashboard-stat-value"><fmt:formatNumber value="${totalRooms}" groupingUsed="true"/></p>
            <div class="dashboard-stat-caption">Tổng số phòng</div>
            <div class="dashboard-stat-details"><c:forEach var="item" items="${roomStatusCounts}"><div class="dashboard-stat-detail"><span><c:out value="${item.key}"/></span><b><fmt:formatNumber value="${item.value}" groupingUsed="true"/></b></div></c:forEach></div>
        </article>

        <article class="dashboard-stat">
            <div class="dashboard-stat-head"><span class="dashboard-stat-icon"><i class='bx bx-group'></i></span><h2 class="dashboard-stat-title">Khách hàng</h2></div>
            <p class="dashboard-stat-value"><fmt:formatNumber value="${totalCustomers}" groupingUsed="true"/></p>
            <div class="dashboard-stat-caption">Tổng hồ sơ khách hàng trong cơ sở dữ liệu</div>
        </article>

        <article class="dashboard-stat">
            <div class="dashboard-stat-head"><span class="dashboard-stat-icon"><i class='bx bx-credit-card'></i></span><h2 class="dashboard-stat-title">Thẻ thành viên</h2></div>
            <p class="dashboard-stat-value"><fmt:formatNumber value="${activeMemberCards}" groupingUsed="true"/></p>
            <div class="dashboard-stat-caption">Thẻ đang hoạt động</div>
        </article>

        <article class="dashboard-stat">
            <div class="dashboard-stat-head"><span class="dashboard-stat-icon"><i class='bx bx-id-card'></i></span><h2 class="dashboard-stat-title">Nhân viên</h2></div>
            <p class="dashboard-stat-value"><fmt:formatNumber value="${totalStaff}" groupingUsed="true"/></p>
            <div class="dashboard-stat-caption">Không tính tài khoản có vai trò ADMIN</div>
        </article>

        <article class="dashboard-stat">
            <div class="dashboard-stat-head"><span class="dashboard-stat-icon"><i class='bx bx-concierge-bell'></i></span><h2 class="dashboard-stat-title">Dịch vụ</h2></div>
            <p class="dashboard-stat-value"><fmt:formatNumber value="${totalServices}" groupingUsed="true"/></p>
            <div class="dashboard-stat-caption">Dịch vụ có trong danh mục</div>
            <div class="dashboard-stat-details"><div class="dashboard-stat-detail"><span>Lượt sử dụng dịch vụ</span><b><fmt:formatNumber value="${serviceUses}" groupingUsed="true"/></b></div></div>
        </article>
    </div>
</div>

<script>
(() => {
    const period = document.getElementById('revenuePeriod');
    if (period) period.addEventListener('change', () => {
        document.getElementById('revenueYearField').style.display = period.value === 'year' ? 'none' : 'grid';
        if (period.value === 'range') document.getElementById('revenueYearField').style.display = 'none';
        document.getElementById('revenueMonthField').style.display = period.value === 'day' ? 'grid' : 'none';
        document.getElementById('revenueStartDateField').style.display = period.value === 'range' ? 'grid' : 'none';
        document.getElementById('revenueEndDateField').style.display = period.value === 'range' ? 'grid' : 'none';
        document.querySelector('input[name="startDate"]').required = period.value === 'range';
        document.querySelector('input[name="endDate"]').required = period.value === 'range';
    });
    const tower = document.getElementById('revenueTower');
    const floor = document.getElementById('revenueFloor');
    const room = document.getElementById('revenueRoom');
    function updateLocationFilters(changed) {
        const towerId = tower.value;
        const floorId = floor.value;
        Array.from(floor.options).forEach((option, index) => {
            if (index === 0) return;
            option.hidden = !!towerId && option.dataset.tower !== towerId;
            if (option.hidden && option.selected) floor.value = '';
        });
        const selectedFloor = floor.value;
        Array.from(room.options).forEach((option, index) => {
            if (index === 0) return;
            option.hidden = (!!towerId && option.dataset.tower !== towerId) || (!!selectedFloor && option.dataset.floor !== selectedFloor);
            if (option.hidden && option.selected) room.value = '';
        });
        if (changed === 'tower') {
            floor.value = '';
            room.value = '';
            updateLocationFilters('cascade');
        } else if (changed === 'floor') room.value = '';
    }
    if (tower && floor && room) {
        tower.addEventListener('change', () => updateLocationFilters('tower'));
        floor.addEventListener('change', () => updateLocationFilters('floor'));
        updateLocationFilters('initial');
    }
    const canvas = document.getElementById('dashboardRevenueChart');
    const dataRoot = document.getElementById('dashboardRevenueData');
    if (!canvas || !dataRoot) return;
    const points = Array.from(dataRoot.children).map(el => ({
        label: el.dataset.label || '',
        value: Number(el.dataset.value) || 0
    }));
    const money = new Intl.NumberFormat('vi-VN', { maximumFractionDigits: 0 });
    const ctx = canvas.getContext('2d');
    const tooltip = document.getElementById('dashboardRevenueTooltip');
    let barRects = [];
    let hoveredIndex = -1;

    function drawRevenueChart() {
        const rect = canvas.getBoundingClientRect();
        if (!rect.width || !rect.height) return;
        const dpr = window.devicePixelRatio || 1;
        canvas.width = Math.round(rect.width * dpr);
        canvas.height = Math.round(rect.height * dpr);
        ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
        ctx.clearRect(0, 0, rect.width, rect.height);

        const left = 112, right = 20, top = 14, bottom = 68;
        const plotWidth = Math.max(0, rect.width - left - right);
        const plotHeight = Math.max(0, rect.height - top - bottom);
        const highestValue = Math.max(0, ...points.map(point => point.value));
        const step = highestValue > 100000000 ? 100000000 : 10000000;
        const maxY = Math.max(step, Math.ceil(highestValue / step) * step);
        const styles = getComputedStyle(document.body);
        const textColor = styles.getPropertyValue('--text-muted').trim() || '#6b7a70';
        const gridColor = styles.getPropertyValue('--border-light').trim() || '#e5ebe7';
        const barColor = styles.getPropertyValue('--color-primary').trim() || '#6d9886';
        const barHoverColor = '#4f7a68';

        ctx.font = '11px "DM Sans", sans-serif';
        ctx.textBaseline = 'middle';
        ctx.textAlign = 'right';
        for (let tick = 0; tick <= maxY; tick += step) {
            const y = top + plotHeight - (tick / maxY) * plotHeight;
            ctx.beginPath();
            ctx.strokeStyle = gridColor;
            ctx.lineWidth = 1;
            ctx.moveTo(left, y);
            ctx.lineTo(left + plotWidth, y);
            ctx.stroke();
            ctx.fillStyle = textColor;
            ctx.fillText(money.format(tick) + ' ₫', left - 10, y);
        }

        barRects = [];
        if (!points.length) {
            ctx.textAlign = 'center';
            ctx.fillStyle = textColor;
            ctx.fillText('Chưa có giao dịch thành công để hiển thị', left + plotWidth / 2, top + plotHeight / 2);
            return;
        }

        const slotWidth = plotWidth / points.length;
        const barWidth = Math.max(3, Math.min(52, slotWidth * 0.62));
        points.forEach((point, index) => {
            const x = left + slotWidth * index + (slotWidth - barWidth) / 2;
            const barHeight = Math.max(0, (point.value / maxY) * plotHeight);
            const y = top + plotHeight - barHeight;
            ctx.fillStyle = index === hoveredIndex ? barHoverColor : barColor;
            ctx.fillRect(x, y, barWidth, barHeight);
            barRects.push({
                x: x,
                y: y,
                width: barWidth,
                height: barHeight,
                slotX: left + slotWidth * index,
                slotWidth: slotWidth,
                top: top,
                bottom: top + plotHeight,
                label: point.label,
                value: point.value
            });

            ctx.save();
            ctx.translate(left + slotWidth * (index + 0.5), top + plotHeight + 12);
            ctx.rotate(-Math.PI / 4);
            ctx.textAlign = 'right';
            ctx.textBaseline = 'middle';
            ctx.fillStyle = textColor;
            ctx.fillText(point.label, 0, 0);
            ctx.restore();
        });
    }

    canvas.addEventListener('mousemove', event => {
        const rect = canvas.getBoundingClientRect();
        const mx = event.clientX - rect.left;
        const my = event.clientY - rect.top;
        let hitIndex = -1;
        for (let i = 0; i < barRects.length; i++) {
            const b = barRects[i];
            if (mx >= b.slotX && mx <= b.slotX + b.slotWidth && my >= b.top && my <= b.bottom) {
                hitIndex = i;
                break;
            }
        }
        if (hitIndex !== hoveredIndex) {
            hoveredIndex = hitIndex;
            drawRevenueChart();
        }
        if (hitIndex >= 0 && tooltip) {
            const b = barRects[hitIndex];
            tooltip.textContent = b.label + ': ' + money.format(b.value) + ' ₫';
            tooltip.style.left = (b.x + b.width / 2) + 'px';
            tooltip.style.top = Math.max(24, b.y) + 'px';
            tooltip.style.display = 'block';
            canvas.style.cursor = 'pointer';
        } else if (tooltip) {
            tooltip.style.display = 'none';
            canvas.style.cursor = 'default';
        }
    });

    canvas.addEventListener('mouseleave', () => {
        if (hoveredIndex !== -1) {
            hoveredIndex = -1;
            drawRevenueChart();
        }
        if (tooltip) tooltip.style.display = 'none';
        canvas.style.cursor = 'default';
    });

    if ('ResizeObserver' in window) new ResizeObserver(drawRevenueChart).observe(canvas.parentElement);
    window.addEventListener('resize', drawRevenueChart);
    drawRevenueChart();
})();
</script>

<%@ include file="/layout/footer.jspf" %>
