<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tieuDe" value="Thêm tiện nghi theo phòng"/>
<c:set var="menu" value="tien-nghi"/>
<%@ include file="/layout/header.jspf" %>

<div class="page-heading amenity-page-heading">
    <div><div class="eyebrow">QUẢN LÝ TIỆN NGHI</div><h1>Thêm tiện nghi theo phòng</h1><p>Chọn phòng để xem tiện nghi hiện có, sau đó tích chọn hoặc bỏ chọn và lưu.</p></div>
    <div class="heading-actions"><a class="btn btn-ghost" href="${ctx}/tien-nghi"><i class='bx bx-arrow-back'></i> Danh mục tiện nghi</a></div>
</div>
<c:if test="${not empty thongBao}"><div class="alert alert-success"><c:out value="${thongBao}"/></div></c:if>
<c:if test="${not empty loi}"><div class="alert alert-danger"><c:out value="${loi}"/></div></c:if>

<section class="panel amenity-assignment-panel">
    <form method="get" action="${ctx}/tien-nghi" class="amenity-detail-filters amenity-room-direct-filter">
        <input type="hidden" name="action" value="phong">
        <label class="amenity-filter-search"><span>Tìm phòng</span><div><i class='bx bx-search'></i><input id="directRoomSearch" type="search" placeholder="Nhập mã phòng..."></div></label>
        <label><span>Phòng</span><select id="directRoomSelect" name="idPhong" required><option value="">Chọn phòng</option><c:forEach var="room" items="${dsPhong}"><option value="${room.id}" data-search="${room.maPhong} ${room.tang.toaNha.ten} ${room.tang.soTang}" ${room.id == idPhongChon ? 'selected' : ''}><c:out value="${room.maPhong}"/> · Tòa <c:out value="${room.tang.toaNha.ten}"/> · Tầng ${room.tang.soTang}</option></c:forEach></select></label>
        <button class="btn btn-outline" type="submit">Xem tiện nghi phòng</button>
    </form>
</section>

<c:if test="${not empty idPhongChon}">
    <section class="panel amenity-assignment-panel">
        <div class="amenity-assignment-heading"><div><div class="eyebrow">PHÒNG ĐANG CHỌN</div><h2><c:forEach var="room" items="${dsPhong}"><c:if test="${room.id == idPhongChon}"><c:out value="${room.maPhong}"/> · <c:out value="${room.tang.toaNha.ten}"/> · Tầng ${room.tang.soTang}</c:if></c:forEach></h2><p>Tích chọn tiện nghi muốn trang bị. Tiện nghi hết kho sẽ không thể chọn thêm.</p></div></div>
        <form method="post" action="${ctx}/tien-nghi" id="directAmenityForm">
            <input type="hidden" name="action" value="capNhatTienNghiChoPhong"><input type="hidden" name="idPhong" value="${idPhongChon}">
            <div class="amenity-detail-room-map">
                <c:forEach var="amenity" items="${dsTienNghi}">
                    <c:set var="assignedCount" value="${soPhongDaGan[amenity.id] == null ? 0 : soPhongDaGan[amenity.id]}"/>
                    <c:set var="alreadyAssigned" value="${idTienNghiDaGan.contains(amenity.id)}"/>
                    <label class="amenity-room-choice ${alreadyAssigned ? 'is-selected' : ''}">
                        <input type="checkbox" name="idTienNghi" value="${amenity.id}" ${alreadyAssigned ? 'checked' : ''} ${not alreadyAssigned and assignedCount >= amenity.soLuong ? 'disabled' : ''}>
                        <span class="amenity-room-choice-check"><i class='bx bx-check'></i></span>
                        <span class="amenity-room-choice-copy"><b><c:out value="${amenity.tenTienNghi}"/></b><span><c:choose><c:when test="${alreadyAssigned}">Đã gắn cho phòng này</c:when><c:when test="${assignedCount >= amenity.soLuong}">Hết kho · ${assignedCount}/${amenity.soLuong} phòng</c:when><c:otherwise>Còn ${amenity.soLuong - assignedCount} đơn vị · đang gắn ${assignedCount}/${amenity.soLuong}</c:otherwise></c:choose></span></span>
                        <span class="amenity-room-choice-status"><c:choose><c:when test="${alreadyAssigned}">Đã chọn</c:when><c:otherwise>Chưa chọn</c:otherwise></c:choose></span>
                        <input class="amenity-room-quantity" type="number" name="soLuongTienNghi_${amenity.id}" min="1" max="${amenity.soLuong}" value="${soLuongTienNghiPhong[amenity.id] == null ? 1 : soLuongTienNghiPhong[amenity.id]}" ${alreadyAssigned ? '' : 'disabled'} aria-label="Số lượng ${amenity.tenTienNghi}">
                    </label>
                </c:forEach>
                <c:if test="${empty dsTienNghi}"><div class="amenity-map-empty">Kho chưa có tiện nghi. Hãy thêm tiện nghi trước.</div></c:if>
            </div>
            <div class="amenity-assignment-footer"><span id="directAmenityHint">Tiện nghi hết tồn kho được khóa chọn; có thể bỏ chọn tiện nghi đang gắn.</span><button class="btn btn-primary" type="submit"><i class='bx bx-save'></i> Lưu tiện nghi cho phòng</button></div>
        </form>
    </section>
</c:if>
<script>
(() => {
  const search = document.getElementById('directRoomSearch');
  const select = document.getElementById('directRoomSelect');
  if (!search || !select) return;
  search.addEventListener('input', () => {
    const q = search.value.trim().toLocaleLowerCase('vi');
    [...select.options].forEach(option => {
      if (option.value) option.hidden = !option.dataset.search.toLocaleLowerCase('vi').includes(q);
    });
  });
  const form = document.getElementById('directAmenityForm');
  if (form) form.querySelectorAll('.amenity-room-choice input[type="checkbox"]').forEach(box => box.addEventListener('change', () => {
    const choice = box.closest('.amenity-room-choice');
    choice.classList.toggle('is-selected', box.checked);
    choice.querySelector('.amenity-room-choice-status').textContent = box.checked ? 'Đã chọn' : 'Chưa chọn';
    const quantity = choice.querySelector('.amenity-room-quantity');
    quantity.disabled = !box.checked;
    if (box.checked && (!quantity.value || Number(quantity.value) < 1)) quantity.value = '1';
  }));
})();
</script>
<%@ include file="/layout/footer.jspf" %>
