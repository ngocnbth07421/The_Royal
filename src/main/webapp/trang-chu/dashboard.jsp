<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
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
        <article class="dashboard-stat">
            <div class="dashboard-stat-head"><span class="dashboard-stat-icon"><i class='bx bx-wallet'></i></span><h2 class="dashboard-stat-title">Doanh thu đã thu</h2></div>
            <p class="dashboard-stat-value"><fmt:formatNumber value="${revenueCollected}" groupingUsed="true"/> ₫</p>
            <div class="dashboard-stat-caption">Tổng giao dịch thanh toán thành công</div>
            <div class="dashboard-stat-details"><div class="dashboard-stat-detail"><span>Giao dịch thành công</span><b><fmt:formatNumber value="${successfulPayments}" groupingUsed="true"/></b></div></div>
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

<%@ include file="/layout/footer.jspf" %>
