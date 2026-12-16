<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="activeMenu" value="${not empty param.activeMenu ? param.activeMenu : menu}"/>
<c:set var="roleCode" value="${fn:toUpperCase(sessionScope.currentRole.maVaiTro)}"/>

<!-- ===================================================================== -->
<!-- 1. THANH ĐIỀU HƯỚNG BÊN TRÁI CHUẨN GIAO DIỆN MẪU (SIDEBAR NAVIGATION) -->
<!-- ===================================================================== -->
<aside class="sidebar" id="sidebar">
    <!-- Khu vực Logo khách sạn (Nền tròn #EEEEEE theo yêu cầu nhận diện hoàng gia) -->
    <div class="brand">
        <div class="brand-mark">
            <img src="${pageContext.request.contextPath}/assets/logo-royal.png" alt="The Royal Hotel Logo">
        </div>
        <div class="brand-info" style="white-space: nowrap; overflow: hidden;">
            <div class="brand-name">THE ROYAL</div>
            <div class="brand-sub">HOTEL MANAGEMENT</div>
        </div>
    </div>

    <!-- Nhãn nằm trong vùng cuộn nên di chuyển cùng danh sách menu -->
    <nav id="navigation">
        <c:choose>
            <c:when test="${roleCode == 'ADMIN' or roleCode == 'QUAN_LY'}">
                <div class="side-label">MENU CHÍNH</div>
                <a href="${pageContext.request.contextPath}/trang-chu" class="nav-item ${activeMenu == 'dashboard' ? 'active' : ''}"><i class='bx bx-grid-alt'></i><span>Tổng quan Dashboard</span></a>
                <div class="nav-label">VẬN HÀNH KHÁCH SẠN</div>
                <a href="${pageContext.request.contextPath}/so-do-phong" class="nav-item ${activeMenu == 'so-do' ? 'active' : ''}"><i class='bx bx-map-alt'></i><span>Sơ đồ đặt phòng</span></a>
                <a href="${pageContext.request.contextPath}/quan-ly-phong/view" class="nav-item ${activeMenu == 'phong' ? 'active' : ''}"><i class='bx bx-hotel'></i><span>Danh sách phòng</span></a>
                <a href="${pageContext.request.contextPath}/dat-phong" class="nav-item ${activeMenu == 'dat-phong' or activeMenu == 'don' ? 'active' : ''}"><i class='bx bx-calendar-check'></i><span>Đặt phòng &amp; Tra cứu</span></a>
                <a href="${pageContext.request.contextPath}/loai-phong" class="nav-item ${param.activeMenu == 'loai-phong' ? 'active' : ''}"><i class='bx bx-layer'></i><span>Danh mục loại phòng</span></a>
                <a href="${pageContext.request.contextPath}/quan-ly-khu-vuc" class="nav-item ${activeMenu == 'khu-vuc' ? 'active' : ''}"><i class='bx bx-buildings'></i><span>Quản lý khu vực</span></a>
                <a href="${pageContext.request.contextPath}/quan-ly-nhan-vien/view" class="nav-item ${activeMenu == 'nhan-vien' ? 'active' : ''}"><i class='bx bx-id-card'></i><span>Quản lý nhân viên</span></a>
                <a href="${pageContext.request.contextPath}/quan-ly-khach-hang/view" class="nav-item ${activeMenu == 'quan-ly-khach-hang' or activeMenu == 'khach-hang' ? 'active' : ''}"><i class='bx bx-user-pin'></i><span>Quản lý khách hàng</span></a>
                <a href="${pageContext.request.contextPath}/quan-ly-nhiem-vu-don-phong/view" class="nav-item ${activeMenu == 'nhiem-vu-don-phong' ? 'active' : ''}"><i class='bx bx-brush'></i><span>Quản lý dọn phòng</span></a>
                <div class="nav-label">DỊCH VỤ &amp; TÀI CHÍNH</div>
                <a href="${pageContext.request.contextPath}/quan-ly-dich-vu/view" class="nav-item ${activeMenu == 'quan-ly-dich-vu' or activeMenu == 'dich-vu' ? 'active' : ''}"><i class='bx bx-dish'></i><span>Quản lý dịch vụ</span></a>
                <a href="${pageContext.request.contextPath}/quan-ly-danh-gia/view" class="nav-item ${activeMenu == 'quan-ly-danh-gia' or activeMenu == 'danh-gia' ? 'active' : ''}"><i class='bx bx-star'></i><span>Đánh giá khách hàng</span></a>
                <a href="${pageContext.request.contextPath}/tien-nghi" class="nav-item ${param.activeMenu == 'tien-nghi' ? 'active' : ''}"><i class='bx bx-spa'></i><span>Quản lý tiện nghi</span></a>
                <a href="${pageContext.request.contextPath}/thanh-toan" class="nav-item ${param.activeMenu == 'thanh-toan' ? 'active' : ''}"><i class='bx bx-receipt'></i><span>Hóa đơn &amp; Thanh toán</span></a>
                <a href="${pageContext.request.contextPath}/quan-ly-tai-chinh" class="nav-item ${activeMenu == 'tai-chinh' ? 'active' : ''}"><i class='bx bx-wallet'></i><span>Quản lý thu chi</span></a>
                <a href="${pageContext.request.contextPath}/ma-giam-gia" class="nav-item ${param.activeMenu == 'ma-giam-gia' ? 'active' : ''}"><i class='bx bx-purchase-tag-alt'></i><span>Mã giảm giá</span></a>
            </c:when>
            <c:when test="${roleCode == 'LE_TAN'}">
                <div class="side-label">MENU CHÍNH</div>
                <a href="${pageContext.request.contextPath}/trang-chu" class="nav-item ${activeMenu == 'dashboard' ? 'active' : ''}"><i class='bx bx-grid-alt'></i><span>Tổng quan Dashboard</span></a>
                <a href="${pageContext.request.contextPath}/quan-ly-khach-hang/view" class="nav-item"><i class='bx bx-user-pin'></i><span>Quản lý khách hàng</span></a>
                <a href="${pageContext.request.contextPath}/thanh-toan" class="nav-item"><i class='bx bx-receipt'></i><span>Hóa đơn &amp; Thanh toán</span></a>
                <a href="${pageContext.request.contextPath}/dat-phong" class="nav-item"><i class='bx bx-calendar-check'></i><span>Đặt phòng và lưu trú</span></a>
                <a href="${pageContext.request.contextPath}/so-do-phong" class="nav-item"><i class='bx bx-map-alt'></i><span>Sơ đồ đặt phòng</span></a>
                <a href="${pageContext.request.contextPath}/quan-ly-phong/view" class="nav-item"><i class='bx bx-hotel'></i><span>Danh sách phòng</span></a>
                <a href="${pageContext.request.contextPath}/ma-giam-gia" class="nav-item"><i class='bx bx-purchase-tag-alt'></i><span>Mã giảm giá</span></a>
                <a href="${pageContext.request.contextPath}/quan-ly-dich-vu/view" class="nav-item"><i class='bx bx-dish'></i><span>Quản lý dịch vụ</span></a>
                <a href="${pageContext.request.contextPath}/quan-ly-danh-gia/view" class="nav-item"><i class='bx bx-star'></i><span>Đánh giá khách hàng</span></a>
            </c:when>
            <c:when test="${roleCode == 'BUONG_PHONG'}"
                <<div class="side-label">MENU CHÍNH</div>
                <a href="${pageContext.request.contextPath}/trang-chu" class="nav-item ${activeMenu == 'dashboard' ? 'active' : ''}"><i class='bx bx-grid-alt'></i><span>Tổng quan Dashboard</span></a>
                <a href="${pageContext.request.contextPath}/so-do-phong" class="nav-item ${activeMenu == 'so-do' ? 'active' : ''}"><i class='bx bx-map-alt'></i><span>Sơ đồ đặt phòng</span></a>
                <a href="${pageContext.request.contextPath}/dat-phong" class="nav-item"><i class='bx bx-calendar-check'></i><span>Đặt phòng và lưu trú</span></a>
                <a href="${pageContext.request.contextPath}/quan-ly-phong/view" class="nav-item"><i class='bx bx-hotel'></i><span>Danh sách phòng</span></a>
                <a href="${pageContext.request.contextPath}/quan-ly-nhiem-vu-don-phong/view" class="nav-item"><i class='bx bx-brush'></i><span>Quản lý dọn phòng</span></a>
                <a href="${pageContext.request.contextPath}/tien-nghi" class="nav-item"><i class='bx bx-spa'></i><span>Quản lý tiện nghi</span></a>
                <a href="${pageContext.request.contextPath}/quan-ly-dich-vu/view" class="nav-item"><i class='bx bx-dish'></i><span>Quản lý dịch vụ</span></a>
            </c:when>
            <c:when test="${roleCode == 'KE_TOAN'}">
                <div class="side-label">MENU CHÍNH</div>
                <a href="${pageContext.request.contextPath}/trang-chu" class="nav-item ${activeMenu == 'dashboard' ? 'active' : ''}"><i class='bx bx-grid-alt'></i><span>Tổng quan Dashboard</span></a>
                <a href="${pageContext.request.contextPath}/quan-ly-khach-hang/view" class="nav-item"><i class='bx bx-user-pin'></i><span>Quản lý khách hàng</span></a>
                <a href="${pageContext.request.contextPath}/dat-phong" class="nav-item"><i class='bx bx-calendar-check'></i><span>Đặt phòng &amp; Tra cứu</span></a>
                <a href="${pageContext.request.contextPath}/thanh-toan" class="nav-item"><i class='bx bx-receipt'></i><span>Hóa đơn &amp; Thanh toán</span></a>
                <a href="${pageContext.request.contextPath}/quan-ly-tai-chinh" class="nav-item"><i class='bx bx-wallet'></i><span>Quản lý thu chi</span></a>
                <a href="${pageContext.request.contextPath}/ma-giam-gia" class="nav-item"><i class='bx bx-purchase-tag-alt'></i><span>Mã giảm giá</span></a>
            </c:when>
            <c:when test="${roleCode == 'KHACH_HANG'}">
                <div class="side-label">KHÁCH HÀNG</div>
                <a href="${pageContext.request.contextPath}/khach-hang#tim-phong" class="nav-item"><i class='bx bx-search'></i><span>Đặt phòng / Tra cứu phòng</span></a>
                <a href="${pageContext.request.contextPath}/quan-ly-phong/view" class="nav-item"><i class='bx bx-hotel'></i><span>Danh sách phòng</span></a>
                <a href="${pageContext.request.contextPath}/khach-hang/thong-tin#don-cua-toi" class="nav-item"><i class='bx bx-calendar-check'></i><span>Đặt phòng và lưu trú</span></a>
                <a href="${pageContext.request.contextPath}/khach-hang/thong-tin#the-thanh-vien" class="nav-item"><i class='bx bx-id-card'></i><span>Thẻ thành viên</span></a>
                <a href="${pageContext.request.contextPath}/sua-thong-tin" class="nav-item"><i class='bx bx-user'></i><span>Quản lý tài khoản</span></a>
                <a href="${pageContext.request.contextPath}/khach-hang#dich-vu" class="nav-item"><i class='bx bx-dish'></i><span>Dịch vụ khách sạn</span></a>
                <a href="${pageContext.request.contextPath}/dieu-khoan-dat-phong.jsp" class="nav-item"><i class='bx bx-file'></i><span>Chính sách khách sạn</span></a>
                <a href="${pageContext.request.contextPath}/logout" class="nav-item"><i class='bx bx-log-out'></i><span>Đăng xuất</span></a>
            </c:when>
            <c:otherwise>
                <div class="side-label">THE ROYAL HOTEL</div>
                <a href="${pageContext.request.contextPath}/khach-hang" class="nav-item"><i class='bx bx-home'></i><span>Trang chủ</span></a>
                <a href="${pageContext.request.contextPath}/quan-ly-phong/view" class="nav-item"><i class='bx bx-hotel'></i><span>Danh sách phòng</span></a>
                <a href="${pageContext.request.contextPath}/dat-phong?action=timPhong" class="nav-item"><i class='bx bx-search'></i><span>Tra cứu phòng</span></a>
                <a href="${pageContext.request.contextPath}/khach-hang#dich-vu" class="nav-item"><i class='bx bx-dish'></i><span>Dịch vụ</span></a>
                <a href="${pageContext.request.contextPath}/dieu-khoan-dat-phong.jsp" class="nav-item"><i class='bx bx-file'></i><span>Chính sách khách sạn</span></a>
                <a href="${pageContext.request.contextPath}/login" class="nav-item"><i class='bx bx-log-in'></i><span>Đăng nhập / Đăng ký</span></a>
            </c:otherwise>
        </c:choose>
    </nav>

</aside>
