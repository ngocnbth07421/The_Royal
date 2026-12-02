<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html><html lang="vi"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Tìm phòng | The Royal Hotel</title><link rel="stylesheet" href="${pageContext.request.contextPath}/css/customer-site.css?v=20261202-2"><link rel="stylesheet" href="https://unpkg.com/boxicons@2.1.4/css/boxicons.min.css"></head>
<body><c:set var="ctx" value="${pageContext.request.contextPath}"/><header class="site-header"><a class="brand" href="${ctx}/khach-hang"><img src="${ctx}/assets/logo-royal.png" alt=""><span><b>THE ROYAL</b><small>HOTEL & RESORT</small></span></a><nav><a href="${ctx}/khach-hang#phong">Phòng nghỉ</a><a href="${ctx}/khach-hang#trai-nghiem">Trải nghiệm</a></nav><div class="header-actions"><c:choose><c:when test="${not empty sessionScope.currentKhachHang}"><a class="btn btn-outline" href="${ctx}/khach-hang#don-cua-toi">Đơn của tôi</a></c:when><c:otherwise><a class="btn btn-outline" href="${ctx}/index.jsp">Đăng nhập</a></c:otherwise></c:choose></div></header>
<main class="section"><div class="section-heading"><div><span class="eyebrow">THE ROYAL HOTEL</span><h2>Phòng còn trống</h2><p>Chọn phòng phù hợp với lịch trình của bạn.</p></div></div>
<form action="${ctx}/dat-phong" method="get" class="booking-panel public-filter"><input type="hidden" name="action" value="timPhong"><label>Ngày nhận<input type="date" name="nhanPhong" value="<c:out value='${nhanPhong}'/>" required></label><label>Ngày trả<input type="date" name="traPhong" value="<c:out value='${traPhong}'/>" required></label><label>Số khách<input type="number" min="1" name="soNguoi" value="${empty soNguoi ? 2 : soNguoi}" required></label><label>Hạng phòng<select name="idHangPhong"><option value="">Tất cả hạng</option><c:forEach var="h" items="${dsHangPhong}"><option value="${h.id}" ${idHangPhong eq h.id ? 'selected' : ''}><c:out value="${h.maHangPhong}"/></option></c:forEach></select></label><label>Loại giường<select name="idLoaiGiuong"><option value="">Tất cả giường</option><c:forEach var="g" items="${dsLoaiGiuong}"><option value="${g.id}" ${idLoaiGiuong eq g.id ? 'selected' : ''}><c:out value="${g.ten}"/> · ${g.sucChua} khách</option></c:forEach></select></label><button class="btn btn-green" type="submit"><i class="bx bx-search"></i> Tìm phòng</button></form>
<c:if test="${not empty loi}"><div class="site-notice site-error"><c:out value="${loi}"/></div></c:if>
<c:if test="${daTim}"><c:choose><c:when test="${empty dsPhongTrong}"><div class="booking-panel no-rooms"><i class="bx bx-hotel"></i><h3>Chưa tìm thấy phòng phù hợp</h3><p>Thử thay đổi khoảng ngày hoặc bộ lọc để xem thêm lựa chọn.</p></div></c:when><c:otherwise><form action="${ctx}/dat-phong" method="get" id="multiRoomSelection"><input type="hidden" name="action" value="formDat"><input type="hidden" name="nhanPhong" value="<c:out value='${nhanPhong}'/>"><input type="hidden" name="traPhong" value="<c:out value='${traPhong}'/>"><div class="public-room-list"><c:forEach var="p" items="${dsPhongTrong}"><label class="public-room"><input type="checkbox" name="idPhong" value="${p.id}" data-price="${p.loaiPhong.giaMoiDem}" data-room-code="<c:out value='${p.maPhong}'/>"><span class="room-glyph"><i class="bx bx-bed"></i></span><span class="room-description"><small><c:out value="${p.loaiPhong.hangPhong.maHangPhong}"/> · <c:out value="${p.loaiPhong.loaiGiuong.ten}"/> · tối đa ${p.loaiPhong.loaiGiuong.sucChua} khách</small><b><c:out value="${p.loaiPhong.ten}"/></b><span>Phòng <c:out value="${p.maPhong}"/></span></span><strong><fmt:formatNumber value="${p.loaiPhong.giaMoiDem}" pattern="#,##0"/> ₫ <small>/ đêm</small></strong></label></c:forEach></div><div class="public-results-footer"><div class="multi-room-summary"><strong><span id="selectedRoomCount">0</span> phòng được chọn</strong><small>Một đơn đặt phòng, một hóa đơn · Tạm tính tiền phòng: <b id="selectedRoomTotal">0 ₫</b></small></div><button class="btn btn-green btn-large" type="submit" disabled>Tiếp tục đặt phòng <i class="bx bx-right-arrow-alt"></i></button></div></form></c:otherwise></c:choose></c:if>
</main><footer><a class="brand" href="${ctx}/khach-hang"><img src="${ctx}/assets/logo-royal.png" alt=""><span><b>THE ROYAL</b><small>HOTEL & RESORT</small></span></a><span>© 2026 THE ROYAL HOTEL</span></footer><script>
(() => {
  const form = document.getElementById('multiRoomSelection');
  if (!form) return;
  const checks = [...form.querySelectorAll('input[name="idPhong"]')];
  const count = document.getElementById('selectedRoomCount');
  const total = document.getElementById('selectedRoomTotal');
  const button = form.querySelector('button[type="submit"]');
  const [y1,m1,d1] = form.elements.nhanPhong.value.split('-').map(Number);
  const [y2,m2,d2] = form.elements.traPhong.value.split('-').map(Number);
  const nights = Math.max(1, Math.round((Date.UTC(y2,m2-1,d2)-Date.UTC(y1,m1-1,d1))/86400000));
  const money = new Intl.NumberFormat('vi-VN');
  const update = () => {
    const selected = checks.filter(item => item.checked);
    const roomTotal = selected.reduce((sum,item) => sum + Number(item.dataset.price || 0), 0) * nights;
    count.textContent = selected.length;
    total.textContent = money.format(roomTotal) + ' ₫';
    button.disabled = selected.length === 0;
  };
  checks.forEach(item => item.addEventListener('change', update));
})();
</script></body></html>
