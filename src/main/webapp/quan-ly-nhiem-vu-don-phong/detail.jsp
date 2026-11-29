<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tieuDe" value="Chi tiết nhiệm vụ dọn phòng"/>
<c:set var="menu" value="nhiem-vu-don-phong"/>
<c:set var="useBootstrap" value="true"/>
<%@ include file="/layout/header.jspf" %>

<main class="container py-3" style="max-width:1100px">
    <c:if test="${param.updated eq '1'}"><div class="alert alert-success">Đã cập nhật nhiệm vụ.</div></c:if>
    <section class="panel">
        <div class="panel-head">
            <div><h3><i class="bx bx-clipboard"></i> Nhiệm vụ #<c:out value="${task.idNhiemVu}"/></h3><p class="panel-sub">Thông tin phòng, đặt phòng và phân công nhân viên.</p></div>
            <span class="badge ${task.trangThai eq 'HOAN_THANH' ? 'bg-success' : (task.trangThai eq 'DANG_THUC_HIEN' ? 'bg-primary' : 'bg-warning text-dark')}"><c:choose><c:when test="${task.trangThai eq 'HOAN_THANH'}">Hoàn thành</c:when><c:when test="${task.trangThai eq 'DANG_THUC_HIEN'}">Đang thực hiện</c:when><c:otherwise>Chờ xử lý</c:otherwise></c:choose></span>
        </div>
        <dl class="row mb-0">
            <dt class="col-sm-4 py-2">Mã đặt phòng</dt><dd class="col-sm-8 py-2"><c:out value="${task.datPhongChiTiet.datPhong.maDatPhong}"/></dd>
            <dt class="col-sm-4 py-2">Phòng</dt><dd class="col-sm-8 py-2"><c:out value="${task.phong.maPhong}"/></dd>
            <dt class="col-sm-4 py-2">Ngày nhận phòng</dt><dd class="col-sm-8 py-2"><c:out value="${task.datPhongChiTiet.ngayNhan}"/></dd>
            <dt class="col-sm-4 py-2">Ngày trả phòng</dt><dd class="col-sm-8 py-2"><c:out value="${task.datPhongChiTiet.ngayTra}"/></dd>
            <dt class="col-sm-4 py-2">Nhân viên phụ trách</dt><dd class="col-sm-8 py-2"><c:choose><c:when test="${not empty task.nhanVien}"><c:out value="${task.nhanVien.hoTen}"/> · <c:out value="${task.nhanVien.maNhanVien}"/></c:when><c:otherwise>Chưa phân công</c:otherwise></c:choose></dd>
        </dl>
        <div class="d-flex justify-content-end gap-2 mt-4">
            <a class="btn btn-ghost" href="${pageContext.request.contextPath}/quan-ly-nhiem-vu-don-phong/view">Danh sách</a>
            <a class="btn btn-outline" href="${pageContext.request.contextPath}/quan-ly-nhiem-vu-don-phong/view-update?id=${task.idNhiemVu}"><i class="bx bx-edit"></i> Cập nhật</a>
            <a class="btn btn-danger" href="${pageContext.request.contextPath}/quan-ly-nhiem-vu-don-phong/delete?id=${task.idNhiemVu}"><i class="bx bx-trash"></i> Xóa</a>
        </div>
    </section>
</main>
<%@ include file="/layout/footer.jspf" %>
