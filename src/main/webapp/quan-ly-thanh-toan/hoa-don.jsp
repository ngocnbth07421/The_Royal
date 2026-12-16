<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!doctype html><html lang="vi"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Hóa đơn ${datPhong.maDatPhong}</title>
<style>
*{box-sizing:border-box}body{font:15px Arial,sans-serif;color:#203039;background:#f3f5f4;margin:0;padding:32px}.invoice{max-width:900px;margin:auto;background:white;padding:42px;border:1px solid #d9e2dd;border-radius:14px}.top{display:flex;justify-content:space-between;gap:20px;border-bottom:2px solid #6f9988;padding-bottom:20px}h1{font-family:Georgia,serif;margin:6px 0}h2{font:700 19px Georgia,serif;margin:26px 0 12px}.muted{color:#718078}.grid{display:grid;grid-template-columns:repeat(3,1fr);gap:20px;margin:25px 0}table{border-collapse:collapse;width:100%;margin:20px 0}th,td{padding:12px;border-bottom:1px solid #e3e8e5;text-align:left}th{background:#f4f7f5;text-transform:uppercase;color:#687872;font-size:12px}.num{text-align:right}.total{font-weight:bold;font-size:18px;color:#477966}.note{padding:14px;background:#f5f8f6;border-radius:8px;color:#586761}.transactions{font-size:13px}.transactions th,.transactions td{padding:9px}.actions{max-width:900px;margin:18px auto;display:flex;justify-content:flex-end;gap:10px;align-items:end;flex-wrap:wrap}button,a,select,input{border:1px solid #d3ddd8;border-radius:8px;padding:11px 14px;background:white;color:#305c4c;text-decoration:none}button{cursor:pointer}.payment-entry{display:flex;gap:8px;align-items:end;padding:10px;background:#fff;border:1px solid #dce5df;border-radius:10px}.payment-entry label{display:grid;gap:5px;font-size:12px;color:#627068;font-weight:700}.payment-entry input{width:180px}.payment-entry button{background:#e8d6b7;color:#26302a;font-weight:700}.coupon-apply{display:grid;gap:8px;margin:14px 0;padding:15px;background:#f5f8f6;border:1px solid #dce5df;border-radius:10px}.coupon-apply label{font-weight:700;color:#355d4b;font-size:13px}.coupon-apply>div{display:flex;gap:8px}.coupon-apply input{flex:1;min-width:0}.coupon-apply button{background:#6f9988;color:white;font-weight:700}.coupon-suggestions{display:flex;flex-wrap:wrap;gap:8px;align-items:center}.coupon-chip{border:1px solid #cfe0d6;border-radius:999px;padding:6px 12px;background:#fff;color:#2b4f41;font-size:12px;font-weight:700;cursor:pointer}.coupon-chip.best{background:#e7f4ec;border-color:#557c56;color:#1b4d37}.flash{max-width:900px;margin:0 auto 14px;padding:12px 16px;border-radius:9px}.flash.error{background:#fff0f1;color:#b42318}.flash.success{background:#edf8f0;color:#287444}.pdf-hint{max-width:900px;margin:10px auto;color:#718078;font-size:12px;text-align:right}
@media print{body{padding:0;background:white}.invoice{border:0;border-radius:0;padding:20px}.actions,.pdf-hint,.flash,.screen-only{display:none!important}}
@media(max-width:650px){body{padding:12px}.invoice{padding:20px}.top{flex-direction:column}.grid{grid-template-columns:1fr;gap:12px}.payment-entry{width:100%;flex-direction:column;align-items:stretch}.payment-entry input,.payment-entry select{width:100%}.coupon-apply>div{flex-direction:column}.actions>*{width:100%}}
</style></head><body>
<c:if test="${not empty loi}"><div class="flash error" role="alert"><c:out value="${loi}"/></div></c:if>
<c:if test="${not empty thongBao}"><div class="flash success" role="status"><c:out value="${thongBao}"/></div></c:if>
<main class="invoice"><div class="top"><div><div class="muted">THE ROYAL HOTEL · HÓA ĐƠN LƯU TRÚ</div><h1>Hóa đơn <c:out value="${datPhong.maDatPhong}"/></h1></div><div><b>Mã đơn: <c:out value="${datPhong.maDatPhong}"/></b><br><span class="muted">Lập lúc: <c:out value="${fn:replace(fn:substring(hoaDon.thoiGianLap, 0, 16), 'T', ' ')}"/></span></div></div>
<div class="grid"><div><span class="muted">Khách hàng</span><br><b><c:out value="${datPhong.khachHang.hoTen}"/></b></div><div><span class="muted">Nhận phòng</span><br><b><c:out value="${fn:replace(fn:substring(datPhong.thoiGianNhanPhong, 0, 16), 'T', ' ')}"/></b></div><div><span class="muted">Trả phòng</span><br><b><c:out value="${fn:replace(fn:substring(datPhong.thoiGianTraPhong, 0, 16), 'T', ' ')}"/></b></div></div>
<table><thead><tr><th>Khoản thu</th><th class="num">Thành tiền</th></tr></thead><tbody><tr><td>Tiền phòng</td><td class="num"><fmt:formatNumber value="${hoaDon.tienPhong}" groupingUsed="true"/> ₫</td></tr><tr><td>Phụ thu</td><td class="num"><fmt:formatNumber value="${hoaDon.phiDichVu}" groupingUsed="true"/> ₫</td></tr><tr><td>Dịch vụ đã sử dụng (giá gốc)</td><td class="num"><fmt:formatNumber value="${hoaDon.tienDichVu}" groupingUsed="true"/> ₫</td></tr><tr><td>Giảm giá</td><td class="num">− <fmt:formatNumber value="${hoaDon.giamGia + hoaDon.giamGiaDichVu}" groupingUsed="true"/> ₫</td></tr><tr class="total"><td>Tổng tiền (không cộng VAT 10%)</td><td class="num"><fmt:formatNumber value="${hoaDon.tongTien}" groupingUsed="true"/> ₫</td></tr><tr><td>Tiền đã thanh toán</td><td class="num">− <fmt:formatNumber value="${hoaDon.daThanhToan}" groupingUsed="true"/> ₫</td></tr><c:if test="${hoaDon.daThanhToan gt hoaDon.tongTien}"><tr class="total" style="color:#b42318"><td>Hoàn tiền trả phòng sớm (trừ trực tiếp hóa đơn)</td><td class="num"><fmt:formatNumber value="${hoaDon.daThanhToan - hoaDon.tongTien}" groupingUsed="true"/> ₫</td></tr></c:if><tr class="total"><td>Còn phải thanh toán</td><td class="num"><fmt:formatNumber value="${hoaDon.conPhaiTra}" groupingUsed="true"/> ₫</td></tr></tbody></table>
<c:choose>
    <c:when test="${not empty maGiamGiaApDung}"><p class="note">Mã đã áp dụng: <b><c:out value="${maGiamGiaApDung.maGiamGia}"/></b> · ${maGiamGiaApDung.phamViApDung == 'TIEN_DICH_VU' ? 'Tiền dịch vụ' : 'Tiền phòng'}</p></c:when>
    <c:when test="${laNhanVien and hoaDon.conPhaiTra gt 0}"><form class="coupon-apply screen-only" method="post" action="${pageContext.request.contextPath}/hoa-don"><input type="hidden" name="action" value="apDungMaGiamGia"><input type="hidden" name="idDatPhong" value="${datPhong.id}"><label for="invoiceCoupon">Áp dụng mã giảm giá tại bước thanh toán</label><c:if test="${not empty suggestedInvoiceCoupons}"><div class="coupon-suggestions"><c:forEach var="s" items="${suggestedInvoiceCoupons}"><button type="button" class="coupon-chip ${s.totNhat ? 'best' : ''}" data-code="<c:out value='${s.maGiamGia}'/>" onclick="document.getElementById('invoiceCoupon').value=this.dataset.code"><c:if test="${s.totNhat}">★ Gợi ý tốt nhất · </c:if><c:out value="${s.maGiamGia}"/> (${s.phamViApDung == 'TIEN_DICH_VU' ? 'Dịch vụ' : 'Phòng'} · −<fmt:formatNumber value="${s.soTienGiam}" groupingUsed="true"/> ₫)</button></c:forEach></div></c:if><div><input id="invoiceCoupon" name="maGiamGia" maxlength="30" placeholder="Nhập hoặc chọn mã gợi ý" required><button type="submit" onclick="return confirm('Áp dụng mã giảm giá cho hóa đơn này? Mã sẽ được tính là đã sử dụng.')">Áp dụng mã</button></div></form></c:when>
</c:choose>
<p class="note"><c:out value="${hoaDon.ghiChu}"/> Check-in tiêu chuẩn 14:00; check-out tiêu chuẩn 12:00.</p>
<h2>Lịch sử thanh toán</h2><table class="transactions"><thead><tr><th>Phương thức</th><th class="num">Số tiền</th><th>Thời gian</th><th>Trạng thái</th></tr></thead><tbody>
<c:forEach var="payment" items="${dsThanhToan}"><tr><td><c:out value="${payment.phuongThucThanhToan}"/></td><td class="num"><fmt:formatNumber value="${payment.tienThanhToan}" groupingUsed="true"/> ₫</td><td><c:out value="${fn:replace(fn:substring(payment.thoiGianThanhToan, 0, 16), 'T', ' ')}"/></td><td><c:out value="${payment.trangThai}"/></td></tr></c:forEach>
<c:if test="${empty dsThanhToan}"><tr><td colspan="4" class="muted">Chưa có giao dịch thanh toán.</td></tr></c:if>
</tbody></table></main>
<div class="actions"><c:if test="${laNhanVien and hoaDon.conPhaiTra gt 0}"><form class="payment-entry screen-only" method="post" action="${pageContext.request.contextPath}/hoa-don" data-payment-due="${hoaDon.conPhaiTra}"><input type="hidden" name="action" value="ghiNhanThanhToan"><input type="hidden" name="idDatPhong" value="${datPhong.id}"><label>Phương thức<select name="phuongThuc" data-payment-method><option>Tiền mặt</option><option>Chuyển khoản</option></select></label><label>Số tiền<input name="soTien" type="number" min="1000" step="1000" value="${hoaDon.conPhaiTra}" data-payment-amount required></label><button type="submit" onclick="return confirm('Xác nhận đã nhận khoản thanh toán này?')">Ghi nhận thanh toán</button></form></c:if><a href="${pageContext.request.contextPath}/dat-phong?action=chiTiet&amp;id=${datPhong.id}">Quay lại đơn</a><button type="button" onclick="window.print()">In / lưu PDF</button></div>
<script>
(() => {
    const form = document.querySelector('[data-payment-due]');
    if (!form) return;
    const method = form.querySelector('[data-payment-method]');
    const amount = form.querySelector('[data-payment-amount]');
    const due = Number(form.dataset.paymentDue);
    const roundUp = value => Math.ceil(value / 1000) * 1000;
    const useMethod = () => {
        const cash = method.value === 'Tiền mặt';
        amount.min = cash ? '1000' : '1';
        amount.step = cash ? '1000' : '1';
        amount.value = cash ? roundUp(due) : due;
    };
    method.addEventListener('change', useMethod);
    amount.addEventListener('blur', () => {
        if (method.value === 'Tiền mặt' && Number(amount.value) > 0)
            amount.value = roundUp(Number(amount.value));
    });
    useMethod();
})();
</script>
<div class="pdf-hint">Để lưu PDF: chọn “In / lưu PDF”, sau đó chọn “Lưu dưới dạng PDF” trong hộp thoại in.</div>
</body></html>
