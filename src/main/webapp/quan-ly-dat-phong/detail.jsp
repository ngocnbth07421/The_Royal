<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="tieuDe" value="Đơn ${datPhong.maDatPhong}"/>
<c:set var="menu" value="don"/>
<%@ include file="/layout/header.jspf" %>
<fmt:setLocale value="vi_VN"/>

<div class="booking-detail-page">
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
    <c:if test="${loiLichThoiGian}"><div class="alert alert-warning">Đơn cũ có thời gian nhận phòng trước thời gian tạo đơn. Hãy đối chiếu chứng từ để sửa ngày nhận/trả; hệ thống không tự đoán lại thời gian lịch sử.</div></c:if>
    <div class="panel">
        <dl class="facts">
            <div><dt>Khách hàng</dt><dd><c:out value="${datPhong.khachHang.hoTen}"/></dd></div>
            <div><dt>Số điện thoại</dt><dd><c:out value="${datPhong.khachHang.soDienThoai}"/></dd></div>
            <div><dt>Thời gian đặt</dt><dd><c:out value="${thoiGianDatPhongHienThi}" default=""/></dd></div>
            <div><dt>Nhận phòng</dt><dd><c:out value="${thoiGianNhanPhongHienThi}"/></dd></div>
            <div><dt>Trả phòng</dt><dd><c:out value="${thoiGianTraPhongHienThi}"/></dd></div>
            <div><dt>Số đêm</dt><dd>${datPhong.soDem}</dd></div>
        </dl>
    </div>

    <c:if test="${not empty dsGiaoDich}">
        <div>
            <h3 class="section-title" style="margin-top:0">Giao dịch thanh toán</h3>
            <div class="table-panel"><div class="table-scroll"><table>
                <thead><tr><th>Mã thanh toán</th><th>Phương thức</th><th class="num">Số tiền</th><th>Thời gian</th><th>Trạng thái xác nhận</th></tr></thead>
                <tbody><c:forEach var="gd" items="${dsGiaoDich}"><tr>
                    <td><strong><c:choose><c:when test="${gd.phuongThucThanhToan eq 'VNPay'}">VNP-${gd.id}</c:when><c:otherwise>PAY-${gd.id}</c:otherwise></c:choose></strong></td>
                    <td><c:out value="${gd.phuongThucThanhToan}"/></td>
                    <td class="num"><fmt:formatNumber value="${gd.tienThanhToan}" groupingUsed="true"/> ₫</td>
                    <td><c:out value="${fn:substring(gd.thoiGianThanhToan, 0, 10)}"/> lúc <c:out value="${fn:substring(gd.thoiGianThanhToan.toLocalTime(), 0, 5)}"/></td>
                    <td><c:out value="${gd.trangThai}"/></td>
                </tr></c:forEach></tbody>
            </table></div></div>
        </div>
    </c:if>

    <div>
        <h3 class="section-title" style="margin-top:0">Phòng đã đặt</h3>
        <div class="table-panel">
            <div class="table-scroll">
                <table class="booking-rooms-table">
                    <thead><tr><th>Phòng</th><th>Loại phòng</th><th class="num">Người lớn (từ 12)</th><th class="num">Trẻ dưới 6</th><th class="num">Trẻ 6–11</th><th>Check-in thực tế</th><th>Check-out thực tế</th><th>Trạng thái</th><th>Thao tác</th></tr></thead>
                    <tbody>
                    <c:forEach var="ct" items="${datPhong.chiTiet}">
                        <tr>
                            <td><b><c:out value="${ct.phong.maPhong}"/></b></td>
                            <td><c:choose><c:when test="${not empty ct.phong.loaiPhong}"><c:out value="${ct.phong.loaiPhong.ten}"/></c:when><c:otherwise></c:otherwise></c:choose></td>
                            <td class="num">${ct.soNguoiLon}</td>
                            <td class="num">${ct.soTreEmDuoi6}</td>
                            <td class="num">${ct.soTreEmTu6Tuoi}</td>
                            <td><c:choose><c:when test="${not empty ct.thoiGianCheckIn}"><c:out value="${fn:substring(ct.thoiGianCheckIn, 0, 10)}"/> lúc <c:out value="${fn:substring(ct.thoiGianCheckIn.toLocalTime(), 0, 5)}"/></c:when><c:otherwise></c:otherwise></c:choose></td>
                            <td><c:choose><c:when test="${not empty ct.thoiGianCheckOut}"><c:out value="${fn:substring(ct.thoiGianCheckOut, 0, 10)}"/> lúc <c:out value="${fn:substring(ct.thoiGianCheckOut.toLocalTime(), 0, 5)}"/></c:when><c:otherwise></c:otherwise></c:choose></td>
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
                                <div class="booking-row-actions">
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
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <c:if test="${laNhanVien and datPhong.trangThai eq 'Khách đang ở'}">
        <section class="panel booking-stay-actions">
            <div class="panel-head"><div><h3>Thao tác lưu trú</h3><div class="panel-sub">Đổi phòng và gia hạn đều được kiểm tra trùng lịch trước khi cập nhật đơn.</div></div></div>
            <c:forEach var="ct" items="${datPhong.chiTiet}">
                <c:if test="${ct.trangThai eq 'Khách đang ở' or ct.trangThai eq 'DANG_LUU_TRU' or ct.trangThai eq 'KHACH_DANG_O'}">
                    <form class="stay-action-card" method="post" action="${ctx}/dat-phong" data-stay-precheck="room-change">
                        <input type="hidden" name="action" value="doiPhong"><input type="hidden" name="id" value="${datPhong.id}"><input type="hidden" name="idChiTiet" value="${ct.id}">
                        <div class="stay-action-intro"><h4>Đổi phòng <c:out value="${ct.phong.maPhong}"/></h4><p>Chỉ hiển thị phòng sẵn sàng, không có khách/đơn đặt từ bây giờ đến giờ trả phòng của đơn.</p></div>
                        <label class="stay-action-room-field">Phòng mới<select name="idPhongMoi" required><option value="">Chọn phòng mới</option><c:forEach var="room" items="${dsPhongDoiTheoChiTiet[ct.id]}"><option value="${room.id}"><c:out value="${room.maPhong}"/> · <c:out value="${room.loaiPhong.ten}"/></option></c:forEach></select></label>
                        <button class="btn btn-outline stay-action-check" type="button" data-check-button><i class='bx bx-search-alt'></i> Kiểm tra phòng</button>
                        <div class="stay-action-confirm" hidden><label>Lý do đổi phòng<input name="lyDo" maxlength="255" placeholder="Nhập lý do đổi phòng" disabled></label><button class="btn btn-outline" type="submit" disabled><i class='bx bx-transfer-alt'></i> Xác nhận đổi phòng</button></div>
                        <div class="stay-action-feedback" role="status" aria-live="polite"></div>
                    </form>
                </c:if>
            </c:forEach>
            <form class="stay-action-card stay-extension-panel" method="post" action="${ctx}/dat-phong" data-stay-precheck="extension">
                <input type="hidden" name="action" value="giaHan"><input type="hidden" name="id" value="${datPhong.id}">
                <div class="stay-action-intro"><h4>Gia hạn phòng</h4><p>Hệ thống kiểm tra các phòng trong đơn từ giờ trả cũ đến ngày trả mới. Nếu có đơn khác trong khoảng đó, thời gian sẽ không thay đổi.</p></div>
                <label class="stay-extension-date">Ngày trả mới<input class="form-control" type="date" name="ngayTraMoi" min="${ngayTraToiThieu}" required></label>
                <button class="btn btn-primary stay-action-check" type="button" data-check-button><i class='bx bx-search-alt'></i> Kiểm tra thời gian</button>
                <div class="stay-action-confirm" hidden><button class="btn btn-primary" type="submit" disabled><i class='bx bx-calendar-check'></i> Xác nhận gia hạn</button></div>
                <div class="stay-action-feedback" role="status" aria-live="polite"></div>
            </form>
        </section>
    </c:if>

    <div>
        <h3 class="section-title" style="margin-top:0">Thông tin khách lưu trú</h3>
        <div class="table-panel">
            <div class="table-scroll">
                <table class="staying-guests-table">
                    <thead><tr><th>Phòng</th><th>Họ tên</th><th>Ngày sinh</th><th>Quốc tịch</th><th>Loại giấy tờ</th><th>Số giấy tờ</th></tr></thead>
                    <tbody>
                    <c:forEach var="guest" items="${dsKhachLuuTru}">
                        <tr>
                            <td><b><c:out value="${guest.datPhongChiTiet.phong.maPhong}"/></b></td>
                            <td><c:out value="${guest.hoTen}"/><c:if test="${guest.laTreEm}"><span class="guest-type-tag">Trẻ em</span></c:if></td>
                            <td><c:out value="${guest.ngaySinh}" default=""/></td>
                            <td><c:out value="${guest.quocTich}" default=""/></td>
                            <td><c:out value="${guest.loaiGiayTo}" default=""/></td>
                            <td><c:choose><c:when test="${laNhanVien}"><c:out value="${guest.soGiayTo}" default=""/></c:when><c:otherwise>Ẩn với khách hàng</c:otherwise></c:choose></td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty dsKhachLuuTru}"><tr><td colspan="6" class="field-hint">Đơn này chưa có thông tin khách lưu trú được khai báo.</td></tr></c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <c:if test="${coTheXacNhanDon}">
        <form class="panel payment-panel" method="post" action="${ctx}/dat-phong"
              onsubmit="return confirm('Xác nhận bạn đã kiểm tra thông tin khách lưu trú và giấy tờ hợp lệ?');">
            <input type="hidden" name="action" value="xacNhanDon">
            <input type="hidden" name="id" value="${datPhong.id}">
            <div class="panel-head"><div><h3>Xác nhận thông tin đặt phòng</h3><div class="panel-sub">Tiền cọc đã đủ. Kiểm tra thông tin khách và giấy tờ trước khi xác nhận.</div></div></div>
            <button class="btn btn-primary" type="submit"><i class='bx bx-check-circle'></i> Xác nhận đơn</button>
        </form>
    </c:if>

    <c:if test="${not empty lichSuDoiPhong}">
        <div>
            <h3 class="section-title" style="margin-top:0">Lịch sử phòng lưu trú</h3>
            <div class="table-panel"><div class="table-scroll"><table>
                <thead><tr><th>Phòng</th><th>Bắt đầu lúc</th><th>Kết thúc lúc</th><th class="num">Chênh lệch giá</th><th>Lý do</th></tr></thead>
                <tbody><c:forEach var="history" items="${lichSuDoiPhong}"><tr>
                    <td><b><c:out value="${history.phong.maPhong}"/></b></td>
                    <td><c:out value="${fn:replace(fn:substring(history.batDauLuc, 0, 16), 'T', ' ')}"/></td>
                    <td><c:choose><c:when test="${not empty history.ketThucLuc}"><c:out value="${fn:replace(fn:substring(history.ketThucLuc, 0, 16), 'T', ' ')}"/></c:when><c:otherwise>Đang sử dụng</c:otherwise></c:choose></td>
                    <td class="num"><fmt:formatNumber value="${history.chenhLechGia}" groupingUsed="true"/> ₫</td>
                    <td><c:out value="${empty history.lyDo ? 'Nhận phòng ban đầu' : history.lyDo}"/></td>
                </tr></c:forEach></tbody>
            </table></div></div>
        </div>
    </c:if>

    <div>
        <h3 class="section-title" style="margin-top:0">Dịch vụ đã sử dụng trong đơn</h3>
        <div class="table-panel">
            <div class="table-scroll">
                <table>
                    <thead><tr><th>Mã đơn</th><th>Dịch vụ</th><th class="num">Số lượng</th><th class="num">Thành tiền (giá gốc)</th><th>Thời gian sử dụng</th></tr></thead>
                    <tbody>
                    <c:forEach var="sdv" items="${lichSuDichVu}">
                        <tr>
                            <td><c:out value="${sdv.datPhong.maDatPhong}"/></td>
                            <td><c:out value="${sdv.tenDichVuHienThi}"/></td>
                            <td class="num"><fmt:formatNumber value="${sdv.so_luong}" maxFractionDigits="0" groupingUsed="true"/></td>
                            <td class="num"><fmt:formatNumber value="${sdv.thanh_tien}" groupingUsed="true"/> ₫</td>
                            <td><c:out value="${sdv.thoi_gian_su_dung}"/></td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty lichSuDichVu}"><tr><td colspan="5" class="field-hint">Đơn này chưa ghi nhận dịch vụ đã sử dụng.</td></tr></c:if>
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
            <div class="calc-row"><span>Giảm giá</span><span>- <fmt:formatNumber value="${datPhong.giamGia + giamGiaDichVu}" groupingUsed="true"/> ₫</span></div>
            <div class="calc-row"><span>Phụ thu trẻ em / dịch vụ đặt trước</span><span><fmt:formatNumber value="${phiDichVuKhac}" groupingUsed="true"/> ₫</span></div>
            <c:if test="${phuThuThoiGian gt 0}"><div class="calc-row"><span>Phụ thu nhận/trả phòng sớm hoặc muộn</span><span><fmt:formatNumber value="${phuThuThoiGian}" groupingUsed="true"/> ₫</span></div></c:if>
            <div class="calc-row"><span>Đã thanh toán (gồm tiền cọc)</span><span><fmt:formatNumber value="${datPhong.tienCoc}" groupingUsed="true"/> ₫</span></div>
            <div class="calc-row"><span>Còn phải thanh toán</span><span><fmt:formatNumber value="${datPhong.tienThanhToan}" groupingUsed="true"/> ₫</span></div>
            <div class="calc-row total"><span>Tổng tiền đơn (đã thanh toán + còn phải trả)</span><strong><fmt:formatNumber value="${datPhong.tienCoc + datPhong.tienThanhToan}" groupingUsed="true"/> ₫</strong></div>
            <p class="field-hint">Không cộng VAT 10%. Check-in tiêu chuẩn 14:00, check-out tiêu chuẩn 12:00.</p>
        </div>
        <c:if test="${datPhong.trangThai eq 'Khách đang ở'}">
            <a class="btn btn-primary" href="${ctx}/hoa-don?id=${datPhong.id}"><i class='bx bx-receipt'></i> Lập / xem hóa đơn trước checkout</a>
            <p class="payment-guidance">Check-out thực hiện được khi số tiền còn phải thanh toán bằng 0.</p>
        </c:if>
        <c:if test="${datPhong.trangThai eq 'Đã xác nhận'}">
            <p class="payment-guidance is-paid">Đơn đã xác nhận thanh toán cọc, có thể check-in theo thời gian nhận phòng.</p>
        </c:if>
        <c:if test="${coTheThanhToanCoc}">
            <c:if test="${datPhong.trangThai eq 'Chưa xác nhận'}"><div class="policy-banner payment-countdown"><span>Thanh toán tiền cọc trong 30 phút. Còn lại:</span><strong data-payment-countdown="${paymentDeadlineAt}"><c:out value="${paymentCountdownInitial}" default="--:--"/></strong></div></c:if>
            <form class="panel payment-panel" method="post" action="${ctx}/vnpay/create">
                <input type="hidden" name="idDatPhong" value="${datPhong.id}">
                <div class="panel-head">
                    <div><h3>Thanh toán tiền cọc</h3><div class="panel-sub">Thanh toán bảo mật qua VNPay Sandbox.</div></div>
                    <strong><fmt:formatNumber value="${tienCocConThieu}" groupingUsed="true"/> ₫ còn cần thanh toán</strong>
                </div>
                <button class="btn btn-primary" type="submit"><i class='bx bx-credit-card'></i> Thanh toán qua VNPay</button>
            </form>
            <c:if test="${laNhanVien}">
                <form class="panel payment-panel" method="post" action="${ctx}/thanh-toan?action=thuCocTienMat"
                      onsubmit="return confirm('Xác nhận đã nhận đủ tiền cọc bằng tiền mặt tại quầy?');">
                    <input type="hidden" name="idDatPhong" value="${datPhong.id}">
                    <div class="panel-head">
                        <div><h3>Thu tiền cọc tại quầy</h3><div class="panel-sub">Chỉ xác nhận sau khi đã nhận tiền mặt từ khách.</div></div>
                        <strong><fmt:formatNumber value="${tienCocConThieu}" groupingUsed="true"/> ₫ cần thu</strong>
                    </div>
                    <button class="btn btn-outline" type="submit"><i class='bx bx-money'></i> Xác nhận đã thu tiền mặt</button>
                </form>
            </c:if>
        </c:if>
    </div>

    <c:if test="${not empty lichSuHuy}">
        <div class="policy-banner">
            <div class="policy-icon"><i class='bx bx-receipt'></i></div>
            <div class="policy-text">
                <b>Thông tin hủy đơn</b>
                <p>Thời gian đặt: <strong>${fn:replace(fn:substring(lichSuHuy.thoiGianDatPhong, 0, 16), 'T', ' ')}</strong>. Hoàn tiền mặt trực tiếp cho khách: <strong><fmt:formatNumber value="${lichSuHuy.soTienGiaoDich}" groupingUsed="true"/> ₫</strong>.
                    <c:if test="${not empty lichSuHuy.ghiChu}"> Lý do hủy: <c:out value="${lichSuHuy.ghiChu}"/></c:if></p>
            </div>
        </div>
    </c:if>

    <c:if test="${coTheHuy}">
        <form class="panel cancel-booking-panel" method="post" action="${ctx}/dat-phong"
              onsubmit="return confirm('Xác nhận hủy đơn này và hoàn tiền mặt trực tiếp cho khách? Phòng sẽ được nhả cho khách khác đặt.');">
            <input type="hidden" name="action" value="huy">
            <input type="hidden" name="id" value="${datPhong.id}">
            <div class="panel-head">
                <div>
                    <h3>Hủy đơn đặt phòng</h3>
                    <div class="panel-sub">Xác nhận hủy phòng đồng nghĩa với hoàn tiền mặt trực tiếp cho khách. Số tiền hoàn được tính tự động theo thời điểm hủy và số tiền đã thu.</div>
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
                    <label for="ghiChu">Lý do hủy đơn <span class="field-hint">(bắt buộc, tối đa 255 ký tự)</span></label>
                    <textarea id="ghiChu" name="ghiChu" maxlength="255" required placeholder="Nêu rõ lý do hủy đơn đặt phòng"></textarea>
                </div>
            </div>
            <div class="action-bar end booking-cancel-actions" style="margin-top:18px">
                <button class="btn btn-danger" type="submit"><i class='bx bx-x-circle'></i> Hủy đơn đặt phòng</button>
            </div>
        </form>
    </c:if>
</div>
</div>

<script>
(() => {
  document.querySelectorAll('[data-stay-precheck]').forEach(form => {
    const checkButton = form.querySelector('[data-check-button]');
    const confirmation = form.querySelector('.stay-action-confirm');
    const feedback = form.querySelector('.stay-action-feedback');
    checkButton?.addEventListener('click', async () => {
      if (!form.reportValidity()) return;
      checkButton.disabled = true;
      feedback.textContent = 'Đang kiểm tra lịch...';
      feedback.classList.remove('is-error', 'is-success');
      try {
        // Servlet request.getParameter() does not parse multipart bodies unless
        // the servlet is configured for multipart. These forms contain no files,
        // so send normal URL-encoded form data for reliable action/id parsing.
        const payload = new URLSearchParams();
        new FormData(form).forEach((value, key) => {
          if (typeof value === 'string') payload.append(key, value);
        });
        payload.set('action', form.dataset.stayPrecheck === 'room-change' ? 'kiemTraDoiPhong' : 'kiemTraGiaHan');
        // Read the literal attribute because the hidden input named "action"
        // shadows the form.action DOM property.
        const response = await fetch(form.getAttribute('action'), {
          method: 'POST',
          headers: {'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'},
          body: payload.toString(),
          credentials: 'same-origin'
        });
        const responseBody = await response.text();
        let result;
        try { result = JSON.parse(responseBody); }
        catch (_) {
          // Do not dump the HTML error page (especially its CSS) into the form.
          throw new Error('Máy chủ trả HTTP ' + response.status + '. Tải lại trang rồi thử lại; nếu còn lỗi, báo nhân viên quản trị kiểm tra log máy chủ.');
        }
        feedback.textContent = result.message || 'Không thể kiểm tra lịch.';
        feedback.classList.add(result.ok ? 'is-success' : 'is-error');
        confirmation.hidden = !result.ok;
        confirmation.querySelectorAll('input,button').forEach(el => {
          el.disabled = !result.ok;
          if (el.name === 'lyDo') el.required = result.ok;
        });
      } catch (error) {
        feedback.textContent = error?.message || 'Không kết nối được máy chủ để kiểm tra lịch. Vui lòng thử lại.';
        feedback.classList.add('is-error');
        confirmation.hidden = true;
      } finally { checkButton.disabled = false; }
    });
    form.addEventListener('submit', event => {
      if (confirmation.hidden) { event.preventDefault(); return; }
      const message = form.dataset.stayPrecheck === 'room-change' ? 'Xác nhận đổi phòng? Hệ thống sẽ kiểm tra lại lịch trước khi lưu.' : 'Xác nhận gia hạn? Hệ thống sẽ kiểm tra lại lịch trước khi cập nhật.';
      if (!confirm(message)) event.preventDefault();
    });
  });
})();
(() => { const timer = document.querySelector('[data-payment-countdown]'); if (!timer) return;
 const deadline = new Date(timer.dataset.paymentCountdown).getTime();
 if (Number.isNaN(deadline)) { timer.textContent = 'không xác định'; return; }
 const tick = () => {
   const remaining = Math.max(0, Math.floor((deadline - Date.now()) / 1000));
   timer.textContent = remaining === 0 ? 'Đã hết hạn' :
     String(Math.floor(remaining / 60)).padStart(2, '0') + ':' + String(remaining % 60).padStart(2, '0');
   if (remaining === 0) { window.setTimeout(() => window.location.reload(), 1200); return; }
   window.setTimeout(tick, 1000);
 }; tick(); })();
</script>

<%@ include file="/layout/footer.jspf" %>

