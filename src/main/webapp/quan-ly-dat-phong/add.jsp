<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="tieuDe" value="Đặt phòng"/>
<c:set var="menu" value="don"/>
<%@ include file="/layout/header.jspf" %>
<fmt:setLocale value="vi_VN"/>

<div class="page-heading">
    <div>
        <div class="eyebrow">VẬN HÀNH KHÁCH SẠN</div>
        <h1>Tạo đặt phòng mới</h1>
        <p>Nhập số người ở từng phòng và xác nhận thông tin đặt phòng.</p>
    </div>
    <div class="heading-actions">
        <a class="btn btn-ghost" href="${ctx}/dat-phong?action=timPhong&nhanPhong=${nhanPhong}&traPhong=${traPhong}"><i class='bx bx-arrow-back'></i> Chọn lại phòng</a>
    </div>
</div>

<form method="post" action="${ctx}/dat-phong" class="stack">
    <input type="hidden" name="action" value="dat">
    <input type="hidden" name="nhanPhong" value="<c:out value='${nhanPhong}'/>">
    <input type="hidden" name="traPhong" value="<c:out value='${traPhong}'/>">
    <div class="policy-banner" data-countdown="<c:out value='${holdExpiresAt}'/>" style="margin:16px 0"><div class="policy-icon"><i class='bx bx-time-five'></i></div><div class="policy-text">Phòng được giữ trong <b data-countdown-label>15:00</b> để hoàn tất đơn.</div></div>
    <div class="policy-banner"><div class="policy-icon"><i class='bx bx-credit-card'></i></div><div class="policy-text"><b>Chính sách đặt phòng</b><p>Nhận phòng tiêu chuẩn lúc 14:00, trả phòng lúc 12:00. Đơn cần thanh toán đủ tiền cọc trong 30 phút kể từ khi tạo để được xác nhận. Trẻ dưới 6 tuổi ở chung giường miễn phí (tối đa 2 trẻ/phòng); trẻ 6–11 tuổi phụ thu 150.000 ₫/trẻ/đêm.</p></div></div>

    <div class="panel">
        <dl class="facts">
            <div><dt>Nhận phòng</dt><dd><c:out value="${nhanPhong}"/> lúc 14:00</dd></div>
            <div><dt>Trả phòng</dt><dd><c:out value="${traPhong}"/> lúc 12:00</dd></div>
            <div><dt>Số đêm</dt><dd>${soDem}</dd></div>
        </dl>
        <div class="pricing-calc-box" style="margin-top:16px">
            <div class="calc-row"><span>Tiền phòng tạm tính (${soDem} đêm)</span><span><fmt:formatNumber value="${tienPhongTamTinh}" groupingUsed="true"/> ₫</span></div>
            <div class="calc-row"><span>Giảm giá</span><span>Tính khi xác nhận đặt phòng; hóa đơn không cộng VAT 10%</span></div>
        </div>
    </div>

    <div>
        <h3 class="section-title" style="margin-top:0">Số người ở từng phòng</h3>
        <div class="table-panel">
            <div class="table-scroll">
                <table>
                    <thead><tr><th>Phòng</th><th>Loại phòng</th><th class="num">Sức chứa</th><th>Người lớn (từ 12 tuổi)</th><th>Trẻ dưới 6 tuổi</th><th>Trẻ 6–11 tuổi</th></tr></thead>
                    <tbody>
                    <c:forEach var="p" items="${dsPhongChon}">
                        <c:set var="kNL" value="soNguoiLon_${p.id}"/>
                        <c:set var="kD6" value="soTreEmDuoi6_${p.id}"/>
                        <c:set var="kT6" value="soTreEmTu6Tuoi_${p.id}"/>
                        <tr class="guest-counts" data-room-id="${p.id}" data-capacity="${p.loaiPhong.loaiGiuong.sucChuaNguoiLon}">
                            <td><b><c:out value="${p.maPhong}"/></b><input type="hidden" name="idPhong" value="${p.id}"></td>
                            <td><c:out value="${p.loaiPhong.ten}"/></td>
                            <td class="num"><span class="tag-badge tag-capacity">${p.loaiPhong.loaiGiuong.sucChuaNguoiLon} người lớn</span></td>
                            <td><input class="table-input" type="number" name="${kNL}" min="1" max="${p.loaiPhong.loaiGiuong.sucChuaNguoiLon}" value="${empty param[kNL] ? 1 : param[kNL]}" aria-label="Người lớn phòng ${p.maPhong}"></td>
                            <td><input class="table-input" type="number" name="${kD6}" min="0" max="2" value="${empty param[kD6] ? 0 : param[kD6]}" aria-label="Trẻ dưới 6 tuổi phòng ${p.maPhong}"></td>
                            <td><input class="table-input" type="number" name="${kT6}" min="0" max="2" value="${empty param[kT6] ? 0 : param[kT6]}" aria-label="Trẻ từ 6 đến 11 tuổi phòng ${p.maPhong}"></td>
                        </tr>
                        <tr class="occupant-form-row"><td colspan="6"><div class="guest-occupants" data-room-id="${p.id}" style="padding:12px 4px"></div></td></tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
        <div class="policy-banner">
            <div class="policy-icon"><i class='bx bx-info-circle'></i></div>
            <div class="policy-text">
                <b>Quy định sức chứa</b>
                <p>Người từ 12 tuổi trở lên tính là người lớn và không vượt sức chứa theo loại giường. Trẻ dưới 6 tuổi ở chung giường miễn phí; trẻ 6–11 tuổi ở chung giường, phụ thu 150.000 ₫/trẻ/đêm. Tối đa 2 trẻ dưới 12 tuổi mỗi phòng; khai báo đúng ngày sinh theo nhóm tuổi.</p>
            </div>
        </div>
    </div>

    <div class="panel">
        <div class="panel-head"><h3>Khách hàng và mã giảm giá</h3></div>
        <div class="form-grid">
            <c:if test="${empty currentCustomer}"><div class="form-group">
                <label for="idKhachHang">Khách hàng</label>
                <select id="idKhachHang" name="idKhachHang" required>
                    <option value="">Chọn khách hàng</option>
                    <c:forEach var="k" items="${dsKhachHang}">
                        <option value="${k.id}" ${param.idKhachHang eq k.id ? 'selected' : ''}><c:out value="${k.hoTen}"/> — <c:out value="${k.soDienThoai}"/></option>
                    </c:forEach>
                    <option value="MOI" ${param.idKhachHang eq 'MOI' ? 'selected' : ''}>＋ Tạo khách hàng mới</option>
                </select>
            </div>
            <div id="newCustomerFields" class="form-grid full" ${param.idKhachHang eq 'MOI' ? '' : 'hidden'}>
                <div class="form-group">
                    <label for="khachHangMoiHoTen">Họ tên khách hàng mới <span class="required">*</span></label>
                    <input id="khachHangMoiHoTen" name="khachHangMoiHoTen" maxlength="150"
                           value="<c:out value='${param.khachHangMoiHoTen}'/>" placeholder="Nhập họ tên">
                </div>
                <div class="form-group">
                    <label for="khachHangMoiSoDienThoai">Số điện thoại <span class="required">*</span></label>
                    <input id="khachHangMoiSoDienThoai" name="khachHangMoiSoDienThoai" maxlength="20"
                           value="<c:out value='${param.khachHangMoiSoDienThoai}'/>" placeholder="Nhập số điện thoại">
                </div>
                <div class="form-group">
                    <label for="khachHangMoiEmail">Email khách hàng mới <span class="required">*</span></label>
                    <input id="khachHangMoiEmail" type="email" name="khachHangMoiEmail" maxlength="150"
                           required value="<c:out value='${param.khachHangMoiEmail}'/>" placeholder="Nhập email khách hàng">
                </div>
                <p class="field-hint">Nếu email hoặc số điện thoại đã có trong quản lý khách hàng, hãy chọn hồ sơ có sẵn.</p>
            </div></c:if>
            <c:if test="${not empty currentCustomer}"><div class="form-group"><label>Khách hàng</label><p><b><c:out value="${currentCustomer.hoTen}"/></b> · <c:out value="${currentCustomer.soDienThoai}"/></p></div></c:if>
            <div class="form-group">
                <label for="maGiamGia">Mã giảm giá <span class="field-hint">(nếu có)</span></label>
                <input id="maGiamGia" type="text" name="maGiamGia" value="<c:out value='${param.maGiamGia}'/>">
            </div>
        </div>
    </div>

    <div class="action-bar end">
        <a class="btn btn-ghost" href="${ctx}/dat-phong?action=timPhong&nhanPhong=${nhanPhong}&traPhong=${traPhong}">Hủy</a>
        <button class="btn btn-success" type="submit"><i class='bx bx-check'></i> Xác nhận đặt phòng</button>
    </div>
</form>

<script src="${ctx}/js/booking-occupants.js?v=20261203-2"></script>
<script>
(() => {
    const choice = document.getElementById('idKhachHang');
    const fields = document.getElementById('newCustomerFields');
    if (!choice || !fields) return;
    const name = document.getElementById('khachHangMoiHoTen');
    const phone = document.getElementById('khachHangMoiSoDienThoai');
    const email = document.getElementById('khachHangMoiEmail');
    const toggle = () => {
        const creating = choice.value === 'MOI';
        fields.hidden = !creating;
        name.required = creating;
        phone.required = creating;
        email.required = creating;
    };
    choice.addEventListener('change', toggle);
    toggle();
})();
</script>
<%@ include file="/layout/footer.jspf" %>

