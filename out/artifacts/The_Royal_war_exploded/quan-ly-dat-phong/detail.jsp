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
        <p><c:set var="tt" value="${datPhong.trangThai}"/><%@ include file="/layout/badge.jspf" %></p>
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
            <div><dt>Thời gian đặt</dt><dd><c:out value="${thoiGianDatPhongHienThi}" default="—"/></dd></div>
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
                <table>
                    <thead><tr><th>Phòng</th><th>Loại phòng</th><th class="num">Người lớn (từ 12)</th><th class="num">Trẻ dưới 6</th><th class="num">Trẻ 6–11</th><th>Check-in thực tế</th><th>Check-out thực tế</th><th>Trạng thái</th><th>Thao tác</th></tr></thead>
                    <tbody>
                    <c:forEach var="ct" items="${datPhong.chiTiet}">
                        <tr>
                            <td><b><c:out value="${ct.phong.maPhong}"/></b></td>
                            <td><c:choose><c:when test="${not empty ct.phong.loaiPhong}"><c:out value="${ct.phong.loaiPhong.ten}"/></c:when><c:otherwise>Chưa phân loại</c:otherwise></c:choose></td>
                            <td class="num">${ct.soNguoiLon}</td>
                            <td class="num">${ct.soTreEmDuoi6}</td>
                            <td class="num">${ct.soTreEmTu6Tuoi}</td>
                            <td><c:choose><c:when test="${not empty ct.thoiGianCheckIn}"><c:out value="${fn:substring(ct.thoiGianCheckIn, 0, 10)}"/> lúc <c:out value="${fn:substring(ct.thoiGianCheckIn.toLocalTime(), 0, 5)}"/></c:when><c:otherwise>—</c:otherwise></c:choose></td>
                            <td><c:choose><c:when test="${not empty ct.thoiGianCheckOut}"><c:out value="${fn:substring(ct.thoiGianCheckOut, 0, 10)}"/> lúc <c:out value="${fn:substring(ct.thoiGianCheckOut.toLocalTime(), 0, 5)}"/></c:when><c:otherwise>—</c:otherwise></c:choose></td>
                            <td>
                                <c:choose>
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
                                <c:if test="${laNhanVien and (ct.trangThai eq 'Khách đang ở' or ct.trangThai eq 'DANG_LUU_TRU' or ct.trangThai eq 'KHACH_DANG_O') and not empty dsPhongDoiTheoChiTiet[ct.id]}">
                                    <form class="inline-room-change" method="post" action="${ctx}/dat-phong">
                                        <input type="hidden" name="action" value="doiPhong"><input type="hidden" name="id" value="${datPhong.id}"><input type="hidden" name="idChiTiet" value="${ct.id}">
                                        <select name="idPhongMoi" required aria-label="Phòng mới"><option value="">Chọn phòng mới</option><c:forEach var="room" items="${dsPhongDoiTheoChiTiet[ct.id]}"><option value="${room.id}"><c:out value="${room.maPhong}"/> · <c:out value="${room.loaiPhong.ten}"/></option></c:forEach></select>
                                        <input name="lyDo" maxlength="255" required placeholder="Lý do đổi phòng"><button class="btn btn-outline btn-small" type="submit">Đổi phòng</button>
                                    </form>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <c:if test="${not empty lichSuDoiPhong}">
        <div>
            <h3 class="section-title" style="margin-top:0">Lịch sử đổi phòng</h3>
            <div class="table-panel"><div class="table-scroll"><table>
                <thead><tr><th>Thời gian</th><th>Phòng cũ</th><th>Phòng mới</th><th class="num">Chênh lệch giá</th><th>Lý do</th><th>Nhân viên</th></tr></thead>
                <tbody><c:forEach var="history" items="${lichSuDoiPhong}"><tr>
                    <td><c:out value="${fn:replace(fn:substring(history.doiLuc, 0, 16), 'T', ' ')}"/></td>
                    <td><c:out value="${history.phongCu.maPhong}"/></td><td><c:out value="${history.phongMoi.maPhong}"/></td>
                    <td class="num"><fmt:formatNumber value="${history.chenhLechGia}" groupingUsed="true"/> ₫</td>
                    <td><c:out value="${history.lyDo}"/></td><td><c:out value="${history.nguoiTao.hoTen}" default="—"/></td>
                </tr></c:forEach></tbody>
            </table></div></div>
        </div>
    </c:if>

    <c:if test="${laNhanVien and datPhong.trangThai eq 'Khách đang ở'}">
        <form class="panel stay-extension-panel" method="post" action="${ctx}/dat-phong" onsubmit="return confirm('Xác nhận gia hạn cho toàn bộ phòng trong đơn?');">
            <input type="hidden" name="action" value="giaHan"><input type="hidden" name="id" value="${datPhong.id}">
            <div class="panel-head"><div><h3>Gia hạn lưu trú</h3><div class="panel-sub">Gia hạn toàn bộ phòng trong đơn; hệ thống kiểm tra trùng lịch trước khi lưu và cộng tiền phòng vào hóa đơn.</div></div></div>
            <div class="d-flex flex-wrap align-items-end gap-3"><label>Ngày trả mới<input class="form-control" type="date" name="ngayTraMoi" min="${ngayTraToiThieu}" required></label><button class="btn btn-primary" type="submit">Gia hạn phòng</button></div>
        </form>
    </c:if>

    <div>
        <h3 class="section-title" style="margin-top:0">Dịch vụ đã sử dụng trong đơn</h3>
        <div class="table-panel">
            <div class="table-scroll">
                <table>
                    <thead><tr><th>Phòng</th><th>Dịch vụ</th><th class="num">Số lượng</th><th class="num">Thành tiền</th><th>Thời gian sử dụng</th></tr></thead>
                    <tbody>
                    <c:forEach var="sdv" items="${lichSuDichVu}">
                        <tr>
                            <td><c:out value="${sdv.datPhongChiTiet.phong.maPhong}"/></td>
                            <td><c:out value="${sdv.dichVu.ten_dich_vu}"/></td>
                            <td class="num"><c:out value="${sdv.so_luong}"/></td>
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
            <div class="calc-row"><span>Giảm giá</span><span>- <fmt:formatNumber value="${datPhong.giamGia}" groupingUsed="true"/> ₫</span></div>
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
        <c:if test="${datPhong.trangThai eq 'Chưa xác nhận'}">
            <p class="payment-guidance is-pending">Đơn đang chờ xác nhận. Cần thanh toán đủ tiền cọc trước hạn hiển thị để hệ thống xác nhận đơn và mở check-in.</p>
        </c:if>
        <c:if test="${datPhong.trangThai eq 'Đã xác nhận'}">
            <p class="payment-guidance is-paid">Đơn đã xác nhận thanh toán cọc, có thể check-in theo thời gian nhận phòng.</p>
        </c:if>
        <c:if test="${coTheThanhToanCoc}">
            <c:if test="${datPhong.trangThai eq 'Chưa xác nhận'}"><p class="policy-banner">Đơn cần thanh toán đủ tiền cọc trong 30 phút kể từ lúc tạo. Quá hạn, đơn tự chuyển thành <b>Không thành công</b> và phòng được giải phóng. Còn: <strong data-payment-deadline-ms="${paymentDeadlineEpoch}">đang tính…</strong></p></c:if>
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
                <p>Thời gian đặt: <strong>${fn:replace(fn:substring(lichSuHuy.thoiGianDatPhong, 0, 16), 'T', ' ')}</strong>. Số tiền giao dịch: <strong><fmt:formatNumber value="${lichSuHuy.soTienGiaoDich}" groupingUsed="true"/> ₫</strong>.
                    <c:if test="${not empty lichSuHuy.ghiChu}"> Lý do hủy: <c:out value="${lichSuHuy.ghiChu}"/></c:if></p>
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
(() => { const timer = document.querySelector('[data-payment-deadline-ms]'); if (!timer) return;
 const deadline = Number(timer.dataset.paymentDeadlineMs);
 if (!Number.isFinite(deadline)) { timer.textContent = 'không xác định'; return; }
 const tick = () => { const remaining = Math.max(0, Math.floor((deadline - Date.now()) / 1000));
   timer.textContent = remaining === 0 ? 'Đã hết hạn' : `${Math.floor(remaining / 60)} phút ${remaining % 60} giây`;
   if (remaining === 0) { window.setTimeout(() => window.location.reload(), 1200); return; }
   if (remaining > 0) setTimeout(tick, 1000);
 }; tick(); })();
</script>

<%@ include file="/layout/footer.jspf" %>

