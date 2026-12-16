<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="tieuDe" value="Quản lý đặt phòng"/>
<c:set var="menu" value="don"/>
<%@ include file="/layout/header.jspf" %>
<fmt:setLocale value="vi_VN"/>

<div class="page-heading">
    <div>
        <div class="eyebrow">VẬN HÀNH KHÁCH SẠN</div>
        <h1>Quản lý đặt phòng</h1>
        <p>Theo dõi, tra cứu và hủy các đơn đặt phòng của khách sạn.</p>
    </div>
    <div class="heading-actions">
        <span class="date-chip" data-today></span>
    </div>
</div>

<form class="panel" method="get" action="${ctx}/dat-phong" style="margin-bottom:18px">
    <div class="filter-bar">
        <div class="field">
            <label for="maDatPhong">Mã đơn</label>
            <input id="maDatPhong" type="text" name="maDatPhong" value="<c:out value='${maDatPhong}'/>" placeholder="DP2026001">
        </div>
        <div class="field">
            <label for="tuKhoaKhach">Khách hàng <span class="field-hint">(tên hoặc số điện thoại)</span></label>
            <input id="tuKhoaKhach" type="text" name="tuKhoaKhach" value="<c:out value='${tuKhoaKhach}'/>">
        </div>
        <div class="field">
            <label for="trangThai">Trạng thái</label>
            <select id="trangThai" name="trangThai">
                <option value="">Tất cả</option>
                <option value="CHUA_XAC_NHAN" ${trangThai eq 'CHUA_XAC_NHAN' ? 'selected' : ''}>Chưa xác nhận</option>
                <option value="CHO_XAC_NHAN" ${trangThai eq 'CHO_XAC_NHAN' ? 'selected' : ''}>Chờ xác nhận</option>
                <option value="DA_XAC_NHAN" ${trangThai eq 'DA_XAC_NHAN' ? 'selected' : ''}>Đã xác nhận</option>
                <option value="DANG_LUU_TRU" ${trangThai eq 'DANG_LUU_TRU' ? 'selected' : ''}>Đang lưu trú</option>
                <option value="DA_TRA_PHONG" ${trangThai eq 'DA_TRA_PHONG' ? 'selected' : ''}>Đã trả phòng</option>
                <option value="KHACH_HUY" ${trangThai eq 'KHACH_HUY' ? 'selected' : ''}>Khách hủy</option>
                <option value="KHACH_SAN_HUY" ${trangThai eq 'KHACH_SAN_HUY' ? 'selected' : ''}>Khách sạn hủy</option>
                <option value="KHONG_DEN" ${trangThai eq 'KHONG_DEN' ? 'selected' : ''}>Không đến</option>
                <option value="KHONG_THANH_CONG" ${trangThai eq 'KHONG_THANH_CONG' ? 'selected' : ''}>Không thành công</option>
            </select>
        </div>
        <div class="field">
            <label for="tuNgay">Nhận phòng từ ngày</label>
            <input id="tuNgay" type="date" name="tuNgay" value="<c:out value='${tuNgay}'/>">
        </div>
        <div class="field">
            <label for="denNgay">Đến ngày</label>
            <input id="denNgay" type="date" name="denNgay" value="<c:out value='${denNgay}'/>">
        </div>
        <button class="btn btn-success" type="submit"><i class='bx bx-search'></i> Tìm đơn</button>
        <a class="btn btn-ghost" href="${ctx}/dat-phong">Xóa bộ lọc</a>
    </div>
</form>

<div class="table-panel">
    <c:choose>
        <c:when test="${empty dsDatPhong}">
            <div class="empty-box">
                <div class="empty-icon"><i class='bx bx-calendar-x'></i></div>
                <div class="empty-title">Không có đơn đặt phòng nào khớp</div>
                <p class="empty-desc">Thử bỏ bớt điều kiện lọc rồi tìm lại.</p>
            </div>
        </c:when>
        <c:otherwise>
            <style>
                .booking-table-wrap { overflow-x: visible; }
                .booking-table-wrap table { width: 100%; min-width: 0; border-collapse: collapse; }
                .booking-table-wrap th,
                .booking-table-wrap td { padding: 10px 8px; font-size: 13px; white-space: normal; word-break: break-word; }
                .booking-table-wrap th { white-space: nowrap; font-size: 11.5px; }
                .booking-table-wrap td.num,
                .booking-table-wrap th.num { white-space: nowrap; }
                .booking-table-wrap .booking-actions-cell { white-space: nowrap; width: 1%; text-align: center; }
                .booking-table-wrap .booking-list-actions { justify-content: center; }
                .booking-table-wrap .booking-list-actions .btn { padding: 6px 10px; font-size: 12.5px; }
            </style>
            <div class="table-scroll booking-table-wrap">
                <table>
                    <thead><tr><th>Mã đặt</th><th>Phòng</th><th>Khách hàng</th><th>Số điện thoại</th><th>Nhận phòng</th><th>Trả phòng</th><th class="num">Số đêm</th><th class="num">Tổng tiền</th><th>Trạng thái</th><th class="booking-actions-cell">Hành động</th></tr></thead>
                    <tbody>
                    <c:forEach var="d" items="${dsDatPhong}">
                        <tr>
                            <td><a href="${ctx}/dat-phong?action=chiTiet&id=${d.id}"><b><c:out value="${d.maDatPhong}"/></b></a></td>
                            <td>
                                <c:choose>
                                    <c:when test="${empty d.chiTiet}"></c:when>
                                    <c:otherwise>
                                        <c:forEach var="ct" items="${d.chiTiet}" varStatus="st">
                                            <c:if test="${not st.first}">, </c:if><b><c:out value="${ct.phong.maPhong}"/></b>
                                        </c:forEach>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td><c:out value="${d.khachHang.hoTen}"/></td>
                            <td><c:out value="${d.khachHang.soDienThoai}"/></td>
                            <td><c:out value="${d.nhanPhongHienThi}"/></td>
                            <td><c:out value="${d.traPhongHienThi}"/></td>
                            <td class="num">${d.soDem}</td>
                            <td class="num"><b><fmt:formatNumber value="${d.tongTien}" groupingUsed="true"/> ₫</b></td>
                            <td><c:set var="tt" value="${d.trangThaiHienThi}"/><%@ include file="/layout/badge.jspf" %></td>
                            <td class="booking-actions-cell">
                                <div class="booking-list-actions">
                                    <a class="btn btn-ghost" href="${ctx}/dat-phong?action=chiTiet&amp;id=${d.id}" title="Xem chi tiết đơn ${d.maDatPhong}" aria-label="Xem chi tiết đơn ${d.maDatPhong}"><i class='bx bx-show' aria-hidden="true"></i> Xem</a>
                                    <c:if test="${laNhanVien and d.trangThaiHienThi eq 'Chờ xác nhận'}">
                                        <form method="post" action="${ctx}/dat-phong" onsubmit="return confirm('Xác nhận đã kiểm tra hồ sơ khách của đơn ${d.maDatPhong}?');">
                                            <input type="hidden" name="action" value="xacNhanDon">
                                            <input type="hidden" name="id" value="${d.id}">
                                            <button class="btn btn-primary btn-small" type="submit"><i class='bx bx-check-circle' aria-hidden="true"></i> Xác nhận</button>
                                        </form>
                                    </c:if>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
            <div class="table-footer"><span>Tổng cộng ${dsDatPhong.size()} đơn đặt phòng</span></div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/layout/footer.jspf" %>

