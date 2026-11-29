<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tieuDe" value="Nhiệm vụ dọn phòng"/>
<c:set var="menu" value="nhiem-vu-don-phong"/>
<c:set var="useBootstrap" value="true"/>
<%@ include file="/layout/header.jspf" %>

<main class="container-fluid py-3" style="max-width:1600px">
    <c:if test="${param.success eq 'add'}"><div class="alert alert-success">Đã tạo nhiệm vụ dọn phòng.</div></c:if>
    <c:if test="${param.success eq 'delete'}"><div class="alert alert-success">Đã xóa nhiệm vụ.</div></c:if>
    <c:if test="${param.error eq 'not_found'}"><div class="alert alert-warning">Không tìm thấy nhiệm vụ này.</div></c:if>
    <c:if test="${param.error eq 'save'}"><div class="alert alert-danger">Không lưu được dữ liệu. Hãy kiểm tra liên kết phòng, đặt phòng và nhân viên.</div></c:if>
    <c:if test="${not empty loi}"><div class="alert alert-danger"><c:out value="${loi}"/></div></c:if>

    <form class="panel mb-3" method="get" action="${pageContext.request.contextPath}/quan-ly-nhiem-vu-don-phong/view">
        <div class="row g-3 align-items-end">
            <div class="col-md-6">
                <label class="form-label fw-semibold" for="q">Tìm theo mã phòng, mã đặt phòng hoặc nhân viên</label>
                <input class="form-control" id="q" name="q" value="<c:out value='${q}'/>" placeholder="Ví dụ: C0101 hoặc DP2026001">
            </div>
            <div class="col-md-3">
                <label class="form-label fw-semibold" for="trangThai">Trạng thái</label>
                <select class="form-select" id="trangThai" name="trangThai">
                    <option value="">Tất cả trạng thái</option>
                    <option value="CHO_XU_LY" ${trangThai eq 'CHO_XU_LY' ? 'selected' : ''}>Chờ xử lý</option>
                    <option value="DANG_THUC_HIEN" ${trangThai eq 'DANG_THUC_HIEN' ? 'selected' : ''}>Đang thực hiện</option>
                    <option value="HOAN_THANH" ${trangThai eq 'HOAN_THANH' ? 'selected' : ''}>Hoàn thành</option>
                </select>
            </div>
            <div class="col-md-3 d-flex gap-2">
                <button class="btn btn-success" type="submit"><i class="bx bx-search"></i> Lọc</button>
                <a class="btn btn-ghost" href="${pageContext.request.contextPath}/quan-ly-nhiem-vu-don-phong/view">Xóa lọc</a>
            </div>
        </div>
    </form>

    <section class="table-panel">
        <div class="panel-head px-3 pt-3">
            <div><h3><i class="bx bx-brush"></i> Danh sách nhiệm vụ</h3><div class="panel-sub">Có ${listNhiemVu.size()} nhiệm vụ phù hợp</div></div>
            <a class="btn btn-primary" href="${pageContext.request.contextPath}/quan-ly-nhiem-vu-don-phong/add"><i class="bx bx-plus"></i> Tạo nhiệm vụ</a>
        </div>
        <c:choose>
            <c:when test="${empty listNhiemVu}">
                <div class="empty-box"><div class="empty-icon"><i class="bx bx-clipboard"></i></div><div class="empty-title">Chưa có nhiệm vụ phù hợp</div><p class="empty-desc">Tạo nhiệm vụ mới để phân công công việc dọn phòng cho nhân viên.</p></div>
            </c:when>
            <c:otherwise>
                <div class="table-scroll">
                    <table>
                        <thead><tr><th>Mã nhiệm vụ</th><th>Mã đặt phòng</th><th>Phòng</th><th>Thời gian lưu trú</th><th>Nhân viên phụ trách</th><th>Trạng thái</th><th>Thao tác</th></tr></thead>
                        <tbody>
                        <c:forEach var="task" items="${listNhiemVu}">
                            <tr>
                                <td><strong>#<c:out value="${task.idNhiemVu}"/></strong></td>
                                <td><c:out value="${task.datPhongChiTiet.datPhong.maDatPhong}"/></td>
                                <td><strong><c:out value="${task.phong.maPhong}"/></strong></td>
                                <td><c:out value="${task.datPhongChiTiet.ngayNhan}"/> – <c:out value="${task.datPhongChiTiet.ngayTra}"/></td>
                                <td><c:choose><c:when test="${not empty task.nhanVien}"><c:out value="${task.nhanVien.hoTen}"/></c:when><c:otherwise><span class="text-muted">Chưa phân công</span></c:otherwise></c:choose></td>
                                <td><span class="badge ${task.trangThai eq 'HOAN_THANH' ? 'bg-success' : (task.trangThai eq 'DANG_THUC_HIEN' ? 'bg-primary' : 'bg-warning text-dark')}"><c:choose><c:when test="${task.trangThai eq 'HOAN_THANH'}">Hoàn thành</c:when><c:when test="${task.trangThai eq 'DANG_THUC_HIEN'}">Đang thực hiện</c:when><c:otherwise>Chờ xử lý</c:otherwise></c:choose></span></td>
                                <td><div class="d-flex gap-1">
                                    <a class="btn btn-small btn-ghost" title="Chi tiết" href="${pageContext.request.contextPath}/quan-ly-nhiem-vu-don-phong/detail?id=${task.idNhiemVu}"><i class="bx bx-show"></i></a>
                                    <a class="btn btn-small btn-outline" title="Cập nhật" href="${pageContext.request.contextPath}/quan-ly-nhiem-vu-don-phong/view-update?id=${task.idNhiemVu}"><i class="bx bx-edit"></i></a>
                                    <a class="btn btn-small btn-danger" title="Xóa" href="${pageContext.request.contextPath}/quan-ly-nhiem-vu-don-phong/delete?id=${task.idNhiemVu}"><i class="bx bx-trash"></i></a>
                                </div></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</main>
<%@ include file="/layout/footer.jspf" %>
