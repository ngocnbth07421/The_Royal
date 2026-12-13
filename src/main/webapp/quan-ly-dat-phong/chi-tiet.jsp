<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="tieuDe" value="Đơn ${datPhong.maDatPhong}"/>
<c:set var="menu" value="don"/>
<%@ include file="/layout/header.jspf" %>
<fmt:setLocale value="vi_VN"/>

<div class="page-heading">
    <div>
        <div class="eyebrow">CHI TIẾT ĐƠN ĐẶT PHÒNG</div>
        <h1><c:out value="${datPhong.maDatPhong}"/></h1>
        <p><c:set var="tt" value="${datPhong.trangThaiHienThi}"/><%@ include file="/layout/badge.jspf" %></p>
    </div>
    <div class="heading-actions">
        <a class="btn btn-ghost" href="${ctx}/dat-phong"><i class='bx bx-arrow-back'></i> Về danh sách</a>
    </div>
</div>

<div class="stack">
    <div class="panel">
        <dl class="facts">
            <div><dt>Khách hàng</dt><dd><c:out value="${datPhong.khachHang.hoTen}"/></dd></div>
            <div><dt>Số điện thoại</dt><dd><c:out value="${datPhong.khachHang.soDienThoai}"/></dd></div>
            <div><dt>Nhận phòng</dt><dd>${fn:substring(datPhong.thoiGianNhanPhong, 0, 10)} lúc ${fn:substring(datPhong.thoiGianNhanPhong.toLocalTime(), 0, 5)}</dd></div>
            <div><dt>Trả phòng</dt><dd>${fn:substring(datPhong.thoiGianTraPhong, 0, 10)} lúc ${fn:substring(datPhong.thoiGianTraPhong.toLocalTime(), 0, 5)}</dd></div>
            <div><dt>Số đêm</dt><dd>${datPhong.soDem}</dd></div>
        </dl>
    </div>

    <div>
        <h3 class="section-title" style="margin-top:0">Phòng đã đặt</h3>
        <div class="table-panel">
            <div class="table-scroll">
                <table>
                    <thead><tr><th>Phòng</th><th>Loại phòng</th><th class="num">Người lớn (từ 12)</th><th class="num">Trẻ dưới 6</th><th class="num">Trẻ 6–11</th><th>Trạng thái</th><th>Thao tác</th></tr></thead>
                    <tbody>
                    <c:forEach var="ct" items="${datPhong.chiTiet}">
                        <tr>
                            <td><b><c:out value="${ct.phong.maPhong}"/></b></td>
                            <td><c:choose><c:when test="${not empty ct.phong.loaiPhong}"><c:out value="${ct.phong.loaiPhong.ten}"/></c:when><c:otherwise>Chưa phân loại</c:otherwise></c:choose></td>
                            <td class="num">${ct.soNguoiLon}</td>
                            <td class="num">${ct.soTreEmDuoi6}</td>
                            <td class="num">${ct.soTreEmTu6Tuoi}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${ct.trangThaiHienThi eq 'Giữ chỗ'}"><span class="status status-warning"><span class="status-dot"></span>Giữ chỗ</span></c:when>
                                    <c:when test="${ct.trangThai eq 'Chưa xác nhận' or ct.trangThai eq 'CHUA_XAC_NHAN'}"><span class="status status-warning"><span class="status-dot"></span>Chưa xác nhận</span></c:when>
                                    <c:when test="${ct.trangThai eq 'Tạm giữ' or ct.trangThai eq 'CHO_COC' or ct.trangThai eq 'TAM_GIU'}"><span class="status status-warning"><span class="status-dot"></span>Tạm giữ</span></c:when>
                                    <c:when test="${ct.trangThai eq 'Đã xác nhận' or ct.trangThai eq 'HIEU_LUC' or ct.trangThai eq 'DA_XAC_NHAN'}"><span class="status status-success"><span class="status-dot"></span>Đã xác nhận</span></c:when>
                                    <c:when test="${ct.trangThai eq 'Khách đang ở' or ct.trangThai eq 'DANG_LUU_TRU' or ct.trangThai eq 'KHACH_DANG_O'}"><span class="status status-occupied"><span class="status-dot"></span>Khách đang ở</span></c:when>
                                    <c:when test="${ct.trangThai eq 'Đã hủy' or ct.trangThai eq 'DA_HUY' or ct.trangThai eq 'KHACH_HUY' or ct.trangThai eq 'KHACH_SAN_HUY'}"><span class="status status-danger"><span class="status-dot"></span>Đã hủy</span></c:when>
                                    <c:when test="${ct.trangThai eq 'Không đến' or ct.trangThai eq 'TU_HUY' or ct.trangThai eq 'KHONG_DEN'}"><span class="status status-danger"><span class="status-dot"></span>Không đến</span></c:when>
                                    <c:when test="${ct.trangThai eq 'Không thành công' or ct.trangThai eq 'KHONG_THANH_CONG'}"><span class="status status-danger"><span class="status-dot"></span>Không thành công</span></c:when>
                                    <c:when test="${ct.trangThai eq 'Đã trả phòng' or ct.trangThai eq 'DA_TRA_PHONG'}"><span class="status status-neutral"><span class="status-dot"></span>Đã trả phòng</span></c:when>
                                    <c:otherwise><span class="status status-neutral"><span class="status-dot"></span><c:out value="${ct.trangThai}"/></span></c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${ct.trangThai eq 'Đã xác nhận' or ct.trangThai eq 'HIEU_LUC' or ct.trangThai eq 'DA_XAC_NHAN'}">
                                        <form method="post" action="${ctx}/dat-phong" onsubmit="return confirm('Xác nhận khách đã nhận phòng ${ct.phong.maPhong}?')">
                                            <input type="hidden" name="action" value="nhanPhong"><input type="hidden" name="id" value="${datPhong.id}"><input type="hidden" name="idChiTiet" value="${ct.id}">
                                            <button class="btn btn-success btn-small" type="submit"><i class='bx bx-log-in'></i> Check-in</button>
                                        </form>
                                    </c:when>
                                    <c:when test="${ct.trangThai eq 'Khách đang ở' or ct.trangThai eq 'DANG_LUU_TRU' or ct.trangThai eq 'KHACH_DANG_O'}">
                                        <form method="post" action="${ctx}/dat-phong" onsubmit="return confirm('Xác nhận khách đã trả phòng ${ct.phong.maPhong}?')">
                                            <input type="hidden" name="action" value="traPhong"><input type="hidden" name="id" value="${datPhong.id}"><input type="hidden" name="idChiTiet" value="${ct.id}">
                                            <button class="btn btn-outline btn-small" type="submit"><i class='bx bx-log-out'></i> Check-out</button>
                                        </form>
                                    </c:when>
                                    <c:otherwise><span class="field-hint">—</span></c:otherwise>
                                </c:choose>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <div>
        <h3 class="section-title" style="margin-top:0">Chi phí</h3>
        <div class="pricing-calc-box">
            <div class="calc-row"><span>Tiền phòng</span><span><fmt:formatNumber value="${datPhong.tienPhong}" groupingUsed="true"/> ₫</span></div>
            <div class="calc-row"><span>Tiền dịch vụ đã sử dụng</span><span><fmt:formatNumber value="${tienDichVuDaSuDung}" groupingUsed="true"/> ₫</span></div>
            <div class="calc-row"><span>Giảm giá</span><span>- <fmt:formatNumber value="${datPhong.giamGia}" groupingUsed="true"/> ₫</span></div>
            <div class="calc-row"><span>Phí dịch vụ</span><span><fmt:formatNumber value="${datPhong.phiDichVu}" groupingUsed="true"/> ₫</span></div>
            <div class="calc-row"><span>Đã thanh toán (gồm tiền cọc)</span><span><fmt:formatNumber value="${datPhong.tienCoc}" groupingUsed="true"/> ₫</span></div>
            <div class="calc-row"><span>Còn phải thanh toán</span><span><fmt:formatNumber value="${datPhong.tienThanhToan}" groupingUsed="true"/> ₫</span></div>
            <div class="calc-row total"><span>Tổng tiền đơn (đã thanh toán + còn phải trả)</span><strong><fmt:formatNumber value="${datPhong.tienCoc + datPhong.tienThanhToan}" groupingUsed="true"/> ₫</strong></div>
        </div>
        <c:if test="${coTheThanhToanCoc}">
            <form class="panel payment-panel" method="post" action="${ctx}/vnpay/create">
                <input type="hidden" name="idDatPhong" value="${datPhong.id}">
                <div class="panel-head">
                    <div><h3>Thanh toán tiền cọc</h3><div class="panel-sub">Thanh toán bảo mật qua VNPay Sandbox.</div></div>
                    <strong><fmt:formatNumber value="${tienCocConThieu}" groupingUsed="true"/> ₫ còn cần thanh toán</strong>
                </div>
                <button class="btn btn-primary" type="submit"><i class='bx bx-credit-card'></i> Thanh toán qua VNPay</button>
            </form>
        </c:if>
    </div>

    <c:if test="${not empty lichSuHuy}">
        <div class="policy-banner">
            <div class="policy-icon"><i class='bx bx-receipt'></i></div>
            <div class="policy-text">
                <b>Thông tin hủy đơn</b>
                <p>Thời gian đặt: <strong>${fn:replace(fn:substring(lichSuHuy.thoiGianDatPhong, 0, 16), 'T', ' ')}</strong>. Số tiền giao dịch: <strong><fmt:formatNumber value="${lichSuHuy.soTienGiaoDich}" groupingUsed="true"/> ₫</strong>.
                    <c:if test="${not empty lichSuHuy.ghiChu}"> Ghi chú: <c:out value="${lichSuHuy.ghiChu}"/></c:if></p>
            </div>
        </div>
    </c:if>

    <c:if test="${coTheHuy}">
        <form class="panel cancel-booking-panel" method="post" action="${ctx}/dat-phong"
              onsubmit="return confirm('Hủy đơn này? Phòng sẽ được nhả cho khách khác đặt.');">
            <input type="hidden" name="action" value="huy">
            <input type="hidden" name="id" value="${datPhong.id}">
            <div class="panel-head">
                <div>
                    <h3>Hủy đơn đặt phòng</h3>
                    <div class="panel-sub">Số tiền hoàn được tính tự động theo thời điểm hủy và số tiền cọc đã thu.</div>
                </div>
            </div>
            <div class="form-grid">
                <div class="form-group">
                    <label for="loaiHuy">Người hủy</label>
                    <select id="loaiHuy" name="loaiHuy">
                        <option value="KHACH_HUY">Khách hủy</option>
                        <option value="KHACH_SAN_HUY">Khách sạn hủy</option>
                    </select>
                </div>
                <div class="form-group full">
                    <label for="ghiChu">Ghi chú <span class="field-hint">(tối đa 255 ký tự)</span></label>
                    <textarea id="ghiChu" name="ghiChu" maxlength="255"></textarea>
                </div>
            </div>
            <div class="action-bar end" style="margin-top:18px">
                <button class="btn btn-danger" type="submit"><i class='bx bx-x-circle'></i> Hủy đơn đặt phòng</button>
            </div>
        </form>
    </c:if>
</div>

<%@ include file="/layout/footer.jspf" %>

