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
    .dashboard-revenue-chart .dashboard-stat-head { justify-content: space-between; }
    .dashboard-revenue-total { margin: 0 0 2px; font-size: 27px; line-height: 1.2; font-weight: 700; color: var(--color-dark); font-variant-numeric: tabular-nums; }
    .dashboard-revenue-canvas-wrap { height: 330px; width: 100%; margin-top: 12px; }
    .dashboard-revenue-canvas-wrap canvas { width: 100%; height: 100%; display: block; }
    @media (max-width: 1100px) { .dashboard-stats-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); } }
    @media (max-width: 650px) { .dashboard-stats-grid { grid-template-columns: 1fr; } .dashboard-stat { padding: 16px; } }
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
            <form method="get" action="${ctx}/trang-chu" style="display:flex;align-items:end;gap:10px;flex-wrap:wrap;margin:6px 0 12px">
                <label style="display:grid;gap:4px;font-size:11px;color:var(--text-muted)">Xem theo
                    <select name="period" id="revenuePeriod" style="min-width:130px;padding:8px 10px;border:1px solid var(--border-color);border-radius:8px;background:var(--surface);color:var(--text-main)">
                        <option value="day" ${period eq 'day' ? 'selected' : ''}>Ngày</option>
                        <option value="month" ${period eq 'month' ? 'selected' : ''}>Tháng</option>
                        <option value="quarter" ${period eq 'quarter' ? 'selected' : ''}>Quý</option>
                        <option value="year" ${period eq 'year' ? 'selected' : ''}>Năm</option>
                    </select>
                </label>
                <label id="revenueYearField" style="display:${period eq 'year' ? 'none' : 'grid'};gap:4px;font-size:11px;color:var(--text-muted)">Năm
                    <input type="number" name="year" min="2000" max="2200" value="${selectedYear}" style="width:110px;padding:8px 10px;border:1px solid var(--border-color);border-radius:8px;background:var(--surface);color:var(--text-main)">
                </label>
                <label id="revenueMonthField" style="display:${period eq 'day' ? 'grid' : 'none'};gap:4px;font-size:11px;color:var(--text-muted)">Tháng
                    <select name="month" style="min-width:110px;padding:8px 10px;border:1px solid var(--border-color);border-radius:8px;background:var(--surface);color:var(--text-main)">
                        <c:forEach begin="1" end="12" var="m"><option value="${m}" ${selectedMonth == m ? 'selected' : ''}>${m}</option></c:forEach>
                    </select>
                </label>
                <button class="btn btn-secondary" type="submit"><i class='bx bx-filter-alt'></i> Xem báo cáo</button>
                <button class="btn btn-primary" type="submit" name="action" value="exportRevenue" formaction="${ctx}/trang-chu"><i class='bx bx-download'></i> Xuất Excel tổng quan</button>
            </form>
            <div class="dashboard-revenue-canvas-wrap"><canvas id="dashboardRevenueChart" role="img" aria-label="Biểu đồ cột doanh thu theo đơn đặt phòng, trục tung chia mỗi 10 triệu đồng"></canvas></div>
            <div id="dashboardRevenueData" hidden><c:forEach var="point" items="${revenueRows}"><span data-label="${fn:escapeXml(point.label)}" data-value="${point.value}"></span></c:forEach></div>
        </article>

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
            <p class="dashboard-stat-value"><fmt:formatNumber value="${memberBalance}" groupingUsed="true"/> ₫</p>
            <div class="dashboard-stat-caption"><fmt:formatNumber value="${activeMemberCards}" groupingUsed="true"/> thẻ đang hoạt động · số dư hiện tại</div>
            <p class="dashboard-stat-note">Cơ sở dữ liệu chưa có bảng lưu lịch sử nạp tiền, nên đây là số dư đang còn trên thẻ, không phải tổng tiền đã nạp.</p>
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
        document.getElementById('revenueMonthField').style.display = period.value === 'day' ? 'grid' : 'none';
    });
    const canvas = document.getElementById('dashboardRevenueChart');
    const dataRoot = document.getElementById('dashboardRevenueData');
    if (!canvas || !dataRoot) return;
    const points = Array.from(dataRoot.children).map(el => ({
        label: el.dataset.label || '',
        value: Number(el.dataset.value) || 0
    }));
    const money = new Intl.NumberFormat('vi-VN', { maximumFractionDigits: 0 });
    const ctx = canvas.getContext('2d');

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
        const step = 10000000;
        const highestValue = Math.max(0, ...points.map(point => point.value));
        const maxY = Math.max(step, Math.ceil(highestValue / step) * step);
        const styles = getComputedStyle(document.body);
        const textColor = styles.getPropertyValue('--text-muted').trim() || '#6b7a70';
        const gridColor = styles.getPropertyValue('--border-light').trim() || '#e5ebe7';
        const barColor = styles.getPropertyValue('--color-primary').trim() || '#6d9886';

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
            ctx.fillStyle = barColor;
            ctx.fillRect(x, y, barWidth, barHeight);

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

    if ('ResizeObserver' in window) new ResizeObserver(drawRevenueChart).observe(canvas.parentElement);
    window.addEventListener('resize', drawRevenueChart);
    drawRevenueChart();
})();
</script>

<%@ include file="/layout/footer.jspf" %>
