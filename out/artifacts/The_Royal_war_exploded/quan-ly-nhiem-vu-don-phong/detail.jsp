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
            <span class="badge ${task.trangThai eq 'HOAN_THANH' or task.trangThai eq 'Hoàn thành' ? 'bg-success' : (task.trangThai eq 'DANG_LAM' or task.trangThai eq 'DANG_THUC_HIEN' or task.trangThai eq 'Đang làm' ? 'bg-primary' : 'bg-warning text-dark')}"><c:choose><c:when test="${task.trangThai eq 'HOAN_THANH' or task.trangThai eq 'Hoàn thành'}">Hoàn thành</c:when><c:when test="${task.trangThai eq 'DANG_LAM' or task.trangThai eq 'DANG_THUC_HIEN' or task.trangThai eq 'Đang làm'}">Đang làm</c:when><c:otherwise>Chờ xử lý</c:otherwise></c:choose></span>
        </div>
        <dl class="row mb-0">
            <dt class="col-sm-4 py-2">Mã đặt phòng</dt><dd class="col-sm-8 py-2"><c:out value="${task.datPhongChiTiet.datPhong.maDatPhong}"/></dd>
            <dt class="col-sm-4 py-2">Phòng</dt><dd class="col-sm-8 py-2"><c:out value="${task.phong.maPhong}"/></dd>
            <dt class="col-sm-4 py-2">Ngày nhận phòng</dt><dd class="col-sm-8 py-2"><c:out value="${task.datPhongChiTiet.ngayNhan}"/></dd>
            <dt class="col-sm-4 py-2">Ngày trả phòng</dt><dd class="col-sm-8 py-2"><c:out value="${task.datPhongChiTiet.ngayTra}"/></dd>
            <dt class="col-sm-4 py-2">Nhân viên phụ trách</dt><dd class="col-sm-8 py-2"><c:choose><c:when test="${not empty task.nhanVien}"><c:out value="${task.nhanVien.hoTen}"/> · <c:out value="${task.nhanVien.maNhanVien}"/></c:when><c:otherwise>Chưa phân công</c:otherwise></c:choose></dd>
            <dt class="col-sm-4 py-2">Loại nhiệm vụ</dt><dd class="col-sm-8 py-2"><c:choose><c:when test="${task.loaiNhiemVu eq 'YEU_CAU_DON_PHONG'}">Yêu cầu dọn phòng khi khách đang lưu trú · Ưu tiên<c:if test="${not empty task.suDungDichVu}"> · <c:out value="${task.suDungDichVu.dichVu.ten_dich_vu}"/></c:if></c:when><c:otherwise>Dọn phòng sau check-out</c:otherwise></c:choose></dd>
            <c:if test="${task.loaiNhiemVu eq 'YEU_CAU_DON_PHONG' and not empty task.suDungDichVu}"><dt class="col-sm-4 py-2">Trạng thái dịch vụ</dt><dd class="col-sm-8 py-2"><c:choose><c:when test="${task.suDungDichVu.trang_thai eq 'DA_HOAN_THANH'}">Đã sử dụng xong dịch vụ</c:when><c:otherwise>Đang chờ nhân viên dọn phòng</c:otherwise></c:choose></dd></c:if>
        </dl>
        <c:if test="${canUpdateTaskStatus and task.trangThai ne 'HOAN_THANH' and task.trangThai ne 'Hoàn thành'}"><form class="d-flex justify-content-end gap-2 mt-3" method="post" action="${pageContext.request.contextPath}/quan-ly-nhiem-vu-don-phong/status"><input type="hidden" name="id" value="${task.idNhiemVu}"><button class="btn btn-outline" name="trangThai" value="DANG_LAM" type="submit">Bắt đầu dọn</button><button class="btn btn-success" name="trangThai" value="HOAN_THANH" type="submit" onclick="return confirm('Xác nhận đã dọn xong?')">Xác nhận dọn xong</button></form></c:if>
        <div class="d-flex justify-content-end gap-2 mt-4">
            <a class="btn btn-ghost" href="${pageContext.request.contextPath}/quan-ly-nhiem-vu-don-phong/view">Danh sách</a>
            <c:if test="${canManageTasks}"><a class="btn btn-outline" href="${pageContext.request.contextPath}/quan-ly-nhiem-vu-don-phong/view-update?id=${task.idNhiemVu}"><i class="bx bx-edit"></i> Cập nhật</a><a class="btn btn-danger" href="${pageContext.request.contextPath}/quan-ly-nhiem-vu-don-phong/delete?id=${task.idNhiemVu}"><i class="bx bx-trash"></i> Xóa</a></c:if>
        </div>
    </section>
</main>
<%@ include file="/layout/footer.jspf" %>
