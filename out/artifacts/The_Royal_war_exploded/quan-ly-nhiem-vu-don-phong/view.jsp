<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tieuDe" value="Nhiệm vụ dọn phòng"/>
<c:set var="menu" value="nhiem-vu-don-phong"/>
<c:set var="useBootstrap" value="true"/>
<%@ include file="/layout/header.jspf" %>

<style>
    .task-list-page { width:min(100%,1520px); max-width:1520px; box-sizing:border-box; margin:0 auto!important; padding:14px 22px!important; }
    .task-filter-grid { display:grid; grid-template-columns:repeat(4,minmax(0,1fr)); gap:14px; align-items:end; }
    .task-filter-grid .field { min-width:0; }
    .task-filter-actions { display:flex; gap:8px; align-items:center; }
    .task-list-head { display:flex; align-items:center; justify-content:space-between; padding:16px 20px; border-bottom:1px solid var(--border-color,#e2e8e4); }
    .task-list-head h3 { margin:0; font:600 20px Georgia,serif; color:var(--color-dark,#222831); }
    .task-count { color:var(--text-muted,#718096); font-size:13px; }
    .task-table-wrap { width:100%; max-width:100%; overflow-x:hidden; margin-inline:auto; }
    .task-table { width:100%; min-width:0; margin-inline:auto; table-layout:fixed; border-collapse:collapse; }
    .table-panel { width:100%; max-width:100%; margin-inline:auto; overflow:hidden; }
    .task-table th,.task-table td { padding:11px 10px; text-align:center; vertical-align:middle; overflow-wrap:anywhere; }
    .task-table th { font-size:11px; white-space:normal; }
    .task-table td { font-size:13px; }
    .task-table thead { background:var(--surface-muted,#f7f9f8); }
    .task-table tbody tr { border-bottom:1px solid var(--border-color,#e2e8e4); }
    .task-table tbody tr:hover { background:#f8faf8; }
    .task-table th:nth-child(1) { width:11%; white-space:nowrap; } .task-table th:nth-child(2) { width:18%; }
    .task-table th:nth-child(3) { width:9%; } .task-table th:nth-child(4) { width:17%; }
    .task-table th:nth-child(5) { width:18%; } .task-table th:nth-child(6) { width:12%; }
    .task-table th:nth-child(7) { width:15%; }
    .task-actions { display:flex; flex-wrap:wrap; gap:5px; align-items:center; justify-content:center; }
    .task-actions form { margin:0; }
    .task-actions .btn { min-width:34px; padding:6px 8px; }
    .task-pagination { display:flex; flex-wrap:wrap; justify-content:flex-end; align-items:center; gap:6px; padding:13px 18px; border-top:1px solid var(--border-color,#e2e8e4); }
    .task-pagination a,.task-pagination .page-number { display:grid; min-width:34px; height:34px; place-items:center; padding:0 9px; border:1px solid #d8e1dc; border-radius:8px; background:#fff; color:#4f7868; text-decoration:none; }
    .task-pagination .active { border-color:#557c56; background:#557c56; color:#fff; }
    .task-pagination .disabled { color:#a0aaa4; background:#f7f9f7; }
    .task-pagination .task-count { display:block; margin-right:auto; padding:0; border:0; background:transparent; }
    @media(max-width:1100px) { .task-filter-grid { grid-template-columns:repeat(3,minmax(0,1fr)); } }
    @media(max-width:760px) { .task-filter-grid { grid-template-columns:repeat(2,minmax(0,1fr)); } .task-table th,.task-table td { padding:8px 6px; font-size:11px; } }
    @media(max-width:520px) { .task-filter-grid { grid-template-columns:1fr; } .task-list-head { align-items:flex-start; flex-direction:column; gap:4px; } }
</style>

<main class="container-fluid py-3 task-list-page">
    <c:if test="${param.success eq 'updated'}"><div class="alert alert-success">Đã cập nhật trạng thái và đồng bộ trạng thái dịch vụ/phòng.</div></c:if>
    <c:if test="${param.error eq 'disabled'}"><div class="alert alert-info">Chức năng tạo và xóa nhiệm vụ đã được tắt. Nhiệm vụ được tạo tự động từ yêu cầu dịch vụ và trả phòng.</div></c:if>
    <c:if test="${param.error eq 'not_found'}"><div class="alert alert-warning">Không tìm thấy nhiệm vụ này.</div></c:if>
    <c:if test="${param.error eq 'save'}"><div class="alert alert-danger">Không lưu được dữ liệu. Hãy kiểm tra liên kết phòng, đặt phòng và nhân viên.</div></c:if>
    <c:if test="${param.error eq 'status'}"><div class="alert alert-warning">Không cập nhật được nhiệm vụ. Có thể nhiệm vụ đã hoàn tất hoặc đã được giao cho nhân viên khác.</div></c:if>
    <c:if test="${not empty loi}"><div class="alert alert-danger"><c:out value="${loi}"/></div></c:if>

    <form class="panel mb-3" method="get" action="${pageContext.request.contextPath}/quan-ly-nhiem-vu-don-phong/view" id="taskFilters">
        <div class="task-filter-grid">
            <div class="field"><label for="q">Tìm theo phòng hoặc nhân viên</label><input class="form-control" id="q" name="q" value="<c:out value='${q}'/>" placeholder="VD: C0101 hoặc tên nhân viên"></div>
            <div class="field"><label for="loaiNhiemVu">Loại nhiệm vụ</label><select class="form-select" id="loaiNhiemVu" name="loaiNhiemVu"><option value="">Tất cả loại</option><option value="YEU_CAU_DON_PHONG" ${loaiNhiemVu eq 'YEU_CAU_DON_PHONG' ? 'selected' : ''}>Yêu cầu dọn</option><option value="SAU_TRA_PHONG" ${loaiNhiemVu eq 'SAU_TRA_PHONG' ? 'selected' : ''}>Dọn sau check-out</option></select></div>
            <div class="field"><label for="tuNgay">Thời gian yêu cầu từ</label><input class="form-control" type="date" id="tuNgay" name="tuNgay" value="<c:out value='${tuNgay}'/>"></div>
            <div class="field"><label for="denNgay">Đến ngày</label><input class="form-control" type="date" id="denNgay" name="denNgay" value="<c:out value='${denNgay}'/>"></div>
            <div class="field"><label for="idNhanVien">Nhân viên</label><select class="form-select" id="idNhanVien" name="idNhanVien"><option value="">Tất cả nhân viên</option><option value="CHUA_PHAN_CONG" ${idNhanVienLoc eq 'CHUA_PHAN_CONG' ? 'selected' : ''}>Chưa phân công</option><c:forEach items="${housekeepingEmployees}" var="nv"><option value="${nv.idNhanVien}" ${idNhanVienLoc eq nv.idNhanVien ? 'selected' : ''}><c:out value="${nv.hoTen}"/></option></c:forEach></select></div>
            <div class="field"><label for="idToa">Tòa nhà</label><select class="form-select" id="idToa" name="idToa"><option value="">Tất cả tòa</option><c:forEach items="${buildings}" var="toa"><option value="${toa.idToaNha}" ${idToaLoc eq toa.idToaNha ? 'selected' : ''}><c:out value="${toa.ten}"/></option></c:forEach></select></div>
            <div class="field"><label for="idTang">Tầng</label><select class="form-select" id="idTang" name="idTang"><option value="">Tất cả tầng</option><c:forEach items="${floors}" var="floor"><option value="${floor.idTang}" data-building="${floor.idToaNha}" ${idTangLoc eq floor.idTang ? 'selected' : ''}><c:out value="${floor.toaNha.ten}"/> · Tầng ${floor.soTang}</option></c:forEach></select></div>
            <div class="field"><label for="idPhong">Phòng</label><select class="form-select" id="idPhong" name="idPhong"><option value="">Tất cả phòng</option><c:forEach items="${rooms}" var="room"><option value="${room.id}" data-building="${room.tang.idToaNha}" data-floor="${room.idTang}" ${idPhongLoc eq room.id ? 'selected' : ''}><c:out value="${room.maPhong}"/></option></c:forEach></select></div>
            <div class="field"><label for="trangThai">Trạng thái</label><select class="form-select" id="trangThai" name="trangThai"><option value="">Tất cả trạng thái</option><option value="CHO_XU_LY" ${trangThai eq 'CHO_XU_LY' ? 'selected' : ''}>Chờ xử lý</option><option value="DANG_LAM" ${trangThai eq 'DANG_LAM' ? 'selected' : ''}>Đang làm</option><option value="HOAN_THANH" ${trangThai eq 'HOAN_THANH' ? 'selected' : ''}>Hoàn thành</option></select></div>
            <div class="task-filter-actions"><button class="btn btn-success" type="submit"><i class="bx bx-search"></i> Lọc</button><a class="btn btn-ghost" href="${pageContext.request.contextPath}/quan-ly-nhiem-vu-don-phong/view">Xóa lọc</a></div>
        </div>
    </form>

    <section class="table-panel">
        <div class="task-list-head">
            <h3><i class="bx bx-brush"></i> Danh sách nhiệm vụ</h3>
            <span class="task-count">${totalTasks} nhiệm vụ</span>
        </div>
        <c:choose>
            <c:when test="${empty listNhiemVu}">
                <div class="empty-box"><div class="empty-icon"><i class="bx bx-clipboard"></i></div><div class="empty-title">Chưa có nhiệm vụ phù hợp</div><p class="empty-desc">Thử điều chỉnh bộ lọc để xem các nhiệm vụ khác.</p></div>
            </c:when>
            <c:otherwise>
                <div class="task-table-wrap">
                    <table class="task-table">
                        <thead><tr><th>Mã nhiệm vụ</th><th>Loại nhiệm vụ</th><th>Phòng</th><th>Thời gian yêu cầu</th><th>Nhân viên phụ trách</th><th>Trạng thái</th><th>Thao tác</th></tr></thead>
                        <tbody>
                        <c:forEach var="task" items="${listNhiemVu}">
                            <tr>
                                <td><strong>#<c:out value="${task.idNhiemVu}"/></strong></td>
                                <td><span class="badge ${task.loaiNhiemVu eq 'YEU_CAU_DON_PHONG' ? 'bg-danger' : 'bg-info text-dark'}"><c:choose><c:when test="${task.loaiNhiemVu eq 'YEU_CAU_DON_PHONG'}">Yêu cầu dọn · Ưu tiên</c:when><c:otherwise>Dọn sau check-out</c:otherwise></c:choose></span></td>
                                <td><strong><c:out value="${task.phong.maPhong}"/></strong></td>
                                <td><c:out value="${task.thoiGianYeuCauHienThi}"/></td>
                                <td><c:choose><c:when test="${not empty task.nhanVien}"><c:out value="${task.nhanVien.hoTen}"/></c:when><c:otherwise><span class="text-muted">Chưa phân công</span></c:otherwise></c:choose></td>
                                <td><span class="badge ${task.trangThai eq 'HOAN_THANH' or task.trangThai eq 'Hoàn thành' ? 'bg-success' : (task.trangThai eq 'DANG_LAM' or task.trangThai eq 'DANG_THUC_HIEN' or task.trangThai eq 'Đang làm' ? 'bg-primary' : 'bg-warning text-dark')}"><c:choose><c:when test="${task.trangThai eq 'HOAN_THANH' or task.trangThai eq 'Hoàn thành'}">Hoàn thành</c:when><c:when test="${task.trangThai eq 'DANG_LAM' or task.trangThai eq 'DANG_THUC_HIEN' or task.trangThai eq 'Đang làm'}">Đang làm</c:when><c:otherwise>Chờ xử lý</c:otherwise></c:choose></span></td>
                                <td><div class="task-actions">
                                    <c:if test="${canUpdateTaskStatus and task.trangThai ne 'HOAN_THANH' and task.trangThai ne 'Hoàn thành'}"><form method="post" action="${pageContext.request.contextPath}/quan-ly-nhiem-vu-don-phong/status" onsubmit="return this.trangThai.value !== 'HOAN_THANH' || confirm('Xác nhận đã dọn xong?')"><input type="hidden" name="id" value="${task.idNhiemVu}"><input type="hidden" name="trangThai" value="${task.trangThai eq 'DANG_LAM' or task.trangThai eq 'Đang làm' ? 'HOAN_THANH' : 'DANG_LAM'}"><button class="btn btn-small ${task.trangThai eq 'DANG_LAM' or task.trangThai eq 'Đang làm' ? 'btn-success' : 'btn-outline'}" type="submit"><c:choose><c:when test="${task.trangThai eq 'DANG_LAM' or task.trangThai eq 'Đang làm'}">Hoàn tất</c:when><c:otherwise>Bắt đầu</c:otherwise></c:choose></button></form></c:if>
                                </div></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
            <nav class="task-pagination" aria-label="Phân trang nhiệm vụ">
                <span class="task-count">Trang ${page} / ${totalPages} · ${totalTasks} nhiệm vụ</span>
                <c:choose><c:when test="${page gt 1}"><c:url var="prevUrl" value="/quan-ly-nhiem-vu-don-phong/view"><c:param name="page" value="${page - 1}"/><c:param name="q" value="${q}"/><c:param name="trangThai" value="${trangThai}"/><c:param name="loaiNhiemVu" value="${loaiNhiemVu}"/><c:param name="idNhanVien" value="${idNhanVienLoc}"/><c:param name="idToa" value="${idToaLoc}"/><c:param name="idTang" value="${idTangLoc}"/><c:param name="idPhong" value="${idPhongLoc}"/><c:param name="tuNgay" value="${tuNgay}"/><c:param name="denNgay" value="${denNgay}"/></c:url><a href="${pageContext.request.contextPath}${prevUrl}">‹</a></c:when><c:otherwise><span class="page-number disabled">‹</span></c:otherwise></c:choose>
                <c:forEach begin="1" end="${totalPages}" var="pageNumber"><c:choose><c:when test="${pageNumber eq page}"><span class="page-number active">${pageNumber}</span></c:when><c:otherwise><c:url var="pageUrl" value="/quan-ly-nhiem-vu-don-phong/view"><c:param name="page" value="${pageNumber}"/><c:param name="q" value="${q}"/><c:param name="trangThai" value="${trangThai}"/><c:param name="loaiNhiemVu" value="${loaiNhiemVu}"/><c:param name="idNhanVien" value="${idNhanVienLoc}"/><c:param name="idToa" value="${idToaLoc}"/><c:param name="idTang" value="${idTangLoc}"/><c:param name="idPhong" value="${idPhongLoc}"/><c:param name="tuNgay" value="${tuNgay}"/><c:param name="denNgay" value="${denNgay}"/></c:url><a href="${pageContext.request.contextPath}${pageUrl}">${pageNumber}</a></c:otherwise></c:choose></c:forEach>
                <c:choose><c:when test="${page lt totalPages}"><c:url var="nextUrl" value="/quan-ly-nhiem-vu-don-phong/view"><c:param name="page" value="${page + 1}"/><c:param name="q" value="${q}"/><c:param name="trangThai" value="${trangThai}"/><c:param name="loaiNhiemVu" value="${loaiNhiemVu}"/><c:param name="idNhanVien" value="${idNhanVienLoc}"/><c:param name="idToa" value="${idToaLoc}"/><c:param name="idTang" value="${idTangLoc}"/><c:param name="idPhong" value="${idPhongLoc}"/><c:param name="tuNgay" value="${tuNgay}"/><c:param name="denNgay" value="${denNgay}"/></c:url><a href="${pageContext.request.contextPath}${nextUrl}">›</a></c:when><c:otherwise><span class="page-number disabled">›</span></c:otherwise></c:choose>
            </nav>
    </section>
</main>
<script>
(() => {
    const building = document.getElementById('idToa');
    const floor = document.getElementById('idTang');
    const room = document.getElementById('idPhong');
    if (!building || !floor || !room) return;
    const filterOptions = () => {
        const buildingId = building.value;
        const floorId = floor.value;
        [...floor.options].forEach((option, index) => { if (index) option.hidden = !!buildingId && option.dataset.building !== buildingId; });
        if (floor.selectedOptions[0]?.hidden) floor.value = '';
        const selectedFloor = floor.value;
        [...room.options].forEach((option, index) => { if (index) option.hidden = (!!buildingId && option.dataset.building !== buildingId) || (!!selectedFloor && option.dataset.floor !== selectedFloor); });
        if (room.selectedOptions[0]?.hidden) room.value = '';
    };
    building.addEventListener('change', () => { floor.value = ''; room.value = ''; filterOptions(); });
    floor.addEventListener('change', () => { room.value = ''; filterOptions(); });
    filterOptions();
})();
</script>
<%@ include file="/layout/footer.jspf" %>
