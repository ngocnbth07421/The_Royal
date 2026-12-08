<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tieuDe" value="Chi tiết tiện nghi"/>
<c:set var="menu" value="tien-nghi"/>
<%@ include file="/layout/header.jspf" %>

<c:if test="${not empty thongBao}"><div class="alert alert-success"><c:out value="${thongBao}"/></div></c:if>
<c:if test="${not empty loi}"><div class="alert alert-danger"><c:out value="${loi}"/></div></c:if>

<section class="panel amenity-detail-hero">
    <div class="amenity-detail-identity">
        <span class="amenity-detail-icon"><i class='bx bx-spa'></i></span>
        <div><div class="eyebrow">CHI TIẾT TIỆN NGHI · MÃ ${tienNghi.id}</div><h1><c:out value="${tienNghi.tenTienNghi}"/></h1><p>Chọn phòng và nhập số lượng tiện nghi được trang bị tại từng phòng.</p></div>
    </div>
    <div class="amenity-detail-actions">
        <a class="btn btn-ghost" href="${ctx}/tien-nghi"><i class='bx bx-arrow-back'></i> Danh mục</a>
    </div>
</section>

<section class="amenity-detail-stats" aria-label="Thống kê tiện nghi">
    <article class="amenity-stat-card"><span class="amenity-stat-icon"><i class='bx bx-package'></i></span><div class="amenity-stat-label">Tổng trong kho</div><strong>${tongTrongKho}</strong><small>đơn vị</small></article>
    <article class="amenity-stat-card"><span class="amenity-stat-icon"><i class='bx bx-check-circle'></i></span><div class="amenity-stat-label">Đã gắn cho phòng</div><strong>${tongDaGan}</strong><small>${soPhongDangDung} phòng · đơn vị</small></article>
    <article class="amenity-stat-card"><span class="amenity-stat-icon"><i class='bx bx-archive-in'></i></span><div class="amenity-stat-label">Còn lại trong kho</div><strong>${tongConLai}</strong><small>có thể gắn thêm</small></article>
    <article class="amenity-stat-card"><span class="amenity-stat-icon"><i class='bx bx-x-circle'></i></span><div class="amenity-stat-label">Phòng chưa có</div><strong>${soPhongChuaCoTienNghi}</strong><small>chưa có tiện nghi này</small></article>
</section>

<section class="panel amenity-assignment-panel">
    <div class="amenity-assignment-heading">
        <div><div class="eyebrow">PHÂN BỔ TIỆN NGHI</div><h2>Chọn phòng được trang bị</h2><p>Lọc theo phòng, tòa nhà hoặc tầng, tích chọn các phòng rồi lưu một lần.</p></div>
        <div class="amenity-selection-counter"><strong id="amenitySelectedCount">${tongDaGan}</strong><span>/<span id="amenityStockLimit">${tongTrongKho}</span> đơn vị được phân bổ</span>
    </div>
    <form id="amenityRoomAssignmentForm" method="post" action="${ctx}/tien-nghi">
        <input type="hidden" name="action" value="capNhatPhongChoTienNghi"><input type="hidden" name="idTienNghi" value="${tienNghi.id}">
        <div class="amenity-detail-filters">
            <label class="amenity-filter-search"><span>Tìm phòng</span><div><i class='bx bx-search'></i><input id="amenityRoomSearch" type="search" placeholder="Nhập mã phòng..."></div></label>
            <label><span>Tòa nhà</span><select id="amenityBuilding"><option value="">Tất cả tòa</option></select></label>
            <label><span>Tầng</span><select id="amenityFloor"><option value="">Tất cả tầng</option></select></label>
            <label><span>Trạng thái tiện nghi</span><select id="amenitySelectionStatus"><option value="">Tất cả phòng</option><option value="selected">Đã chọn</option><option value="unselected">Chưa chọn</option></select></label>
            <span class="amenity-filter-result" id="amenityRoomCount"></span>
        </div>

        <div class="amenity-detail-room-map" id="amenityRoomMap">
            <c:forEach var="room" items="${dsPhong}">
                <label class="amenity-room-choice ${idPhongDaGan.contains(room.id) ? 'is-selected' : ''}"
                       data-room-search="${room.maPhong} <c:out value='${room.tang.toaNha.ten}'/> ${room.tang.soTang}"
                       data-building="<c:out value='${room.tang.toaNha.ten}'/>" data-floor="${room.tang.soTang}">
                    <input type="checkbox" name="idPhong" value="${room.id}" ${idPhongDaGan.contains(room.id) ? 'checked' : ''}>
                    <span class="amenity-room-choice-check"><i class='bx bx-check'></i></span>
                    <span class="amenity-room-choice-copy"><b><c:out value="${room.maPhong}"/></b><span>Tòa <c:out value="${room.tang.toaNha.ten}"/> · Tầng ${room.tang.soTang}</span></span>
                    <span class="amenity-room-choice-status">${idPhongDaGan.contains(room.id) ? 'Đã gắn' : 'Chưa gắn'}</span>
                    <input class="amenity-room-quantity" type="number" name="soLuongPhong_${room.id}" min="1" max="${tongTrongKho}" value="${soLuongTheoPhong[room.id] == null ? 1 : soLuongTheoPhong[room.id]}" ${idPhongDaGan.contains(room.id) ? '' : 'disabled'} aria-label="Số lượng tiện nghi tại phòng ${room.maPhong}">
                </label>
            </c:forEach>
            <c:if test="${empty dsPhong}"><div class="amenity-map-empty">Chưa có phòng để phân bổ tiện nghi.</div></c:if>
        </div>
        <div class="amenity-assignment-footer">
            <span id="amenityAssignmentHint">Tổng số lượng tại các phòng không vượt quá tồn kho.</span>
            <button id="amenityAssignmentSave" class="btn btn-primary" type="submit"><i class='bx bx-save'></i> Lưu phòng được chọn</button>
        </div>
    </form>
</section>

<script>
(() => {
  const map = document.getElementById('amenityRoomMap');
  const form = document.getElementById('amenityRoomAssignmentForm');
  if (!map || !form) return;
  const choices = [...map.querySelectorAll('.amenity-room-choice')];
  const boxes = choices.map(choice => choice.querySelector('input[type="checkbox"]'));
  const search = document.getElementById('amenityRoomSearch');
  const building = document.getElementById('amenityBuilding');
  const floor = document.getElementById('amenityFloor');
  const selectionStatus = document.getElementById('amenitySelectionStatus');
  const result = document.getElementById('amenityRoomCount');
  const selectedCount = document.getElementById('amenitySelectedCount');
  const stockLimit = Number(document.getElementById('amenityStockLimit').textContent || 0);
  const save = document.getElementById('amenityAssignmentSave');
  const hint = document.getElementById('amenityAssignmentHint');
  const unique = values => [...new Set(values)].sort((a,b) => a.localeCompare(b, 'vi', {numeric:true}));
  unique(choices.map(choice => choice.dataset.building)).forEach(value => building.add(new Option(value, value)));
  unique(choices.map(choice => choice.dataset.floor)).sort((a,b) => Number(a)-Number(b)).forEach(value => floor.add(new Option('Tầng ' + value, value)));

  const refresh = () => {
    const term = search.value.trim().toLocaleLowerCase('vi');
    let visible = 0;
    choices.forEach((choice, index) => {
      const show = (!term || choice.dataset.roomSearch.toLocaleLowerCase('vi').includes(term))
        && (!building.value || choice.dataset.building === building.value)
        && (!floor.value || choice.dataset.floor === floor.value)
        && (!selectionStatus.value || (selectionStatus.value === 'selected') === boxes[index].checked);
      choice.hidden = !show;
      if (show) visible++;
      choice.classList.toggle('is-selected', boxes[index].checked);
      choice.querySelector('.amenity-room-choice-status').textContent = boxes[index].checked ? 'Đã gắn' : 'Chưa gắn';
    });
    const selected = boxes.reduce((sum, box) => {
      const quantity = box.closest('.amenity-room-choice').querySelector('.amenity-room-quantity');
      quantity.disabled = !box.checked;
      return sum + (box.checked ? (Number.parseInt(quantity.value, 10) || 0) : 0);
    }, 0);
    selectedCount.textContent = selected;
    result.textContent = visible + ' phòng';
    const over = selected > stockLimit;
    save.disabled = over;
    hint.textContent = over ? 'Tổng số lượng phân bổ vượt tồn kho. Hãy giảm số lượng hoặc bỏ chọn phòng.' : 'Tổng số lượng tại các phòng không vượt quá tồn kho.';
    hint.classList.toggle('is-error', over);
  };
  [search, building, floor, selectionStatus].forEach(element => {
    element.addEventListener('input', refresh);
    element.addEventListener('change', refresh);
  });
  boxes.forEach(box => box.addEventListener('change', refresh));
  choices.forEach(choice => choice.querySelector('.amenity-room-quantity').addEventListener('input', refresh));
  choices.forEach(choice => choice.querySelector('.amenity-room-quantity').addEventListener('click', event => event.stopPropagation()));
  form.addEventListener('submit', event => {
    const total = boxes.reduce((sum, box) => sum + (box.checked ? (Number.parseInt(box.closest('.amenity-room-choice').querySelector('.amenity-room-quantity').value, 10) || 0) : 0), 0);
    if (total > stockLimit || boxes.some(box => box.checked && (Number.parseInt(box.closest('.amenity-room-choice').querySelector('.amenity-room-quantity').value, 10) || 0) < 1)) event.preventDefault();
  });
  refresh();
})();
</script>

<%@ include file="/layout/footer.jspf" %>
