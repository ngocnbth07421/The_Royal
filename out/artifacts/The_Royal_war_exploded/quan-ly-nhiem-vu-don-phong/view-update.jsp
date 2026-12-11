<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tieuDe" value="Cập nhật nhiệm vụ dọn phòng"/>
<c:set var="menu" value="nhiem-vu-don-phong"/>
<c:set var="useBootstrap" value="true"/>
<%@ include file="/layout/header.jspf" %>

<main class="container py-3" style="max-width:1100px">
    <c:if test="${not empty loi}"><div class="alert alert-danger"><c:out value="${loi}"/></div></c:if>
    <section class="panel">
        <div class="panel-head"><div><h3><i class="bx bx-edit"></i> Cập nhật nhiệm vụ #<c:out value="${task.idNhiemVu}"/></h3><p class="panel-sub">Điều chỉnh phòng liên quan, nhân viên phụ trách hoặc trạng thái xử lý.</p></div></div>
        <form method="post" action="${pageContext.request.contextPath}/quan-ly-nhiem-vu-don-phong/update">
            <input type="hidden" name="id" value="${task.idNhiemVu}">
            <div class="row g-3">
                <div class="col-12">
                    <label class="form-label fw-semibold" for="idDatPhongChiTiet">Đặt phòng và phòng <span class="text-danger">*</span></label>
                    <select class="form-select" id="idDatPhongChiTiet" name="idDatPhongChiTiet" required>
                        <c:forEach var="detail" items="${bookingDetails}">
                            <option value="${detail.id}" ${detail.id eq task.idDatPhongChiTiet ? 'selected' : ''}>
                                <c:out value="${detail.datPhong.maDatPhong}"/> · Phòng <c:out value="${detail.phong.maPhong}"/> · <c:out value="${detail.ngayNhan}"/> – <c:out value="${detail.ngayTra}"/> · <c:out value="${detail.trangThai}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-6">
                    <label class="form-label fw-semibold" for="idNhanVien">Nhân viên phụ trách</label>
                    <select class="form-select" id="idNhanVien" name="idNhanVien">
                        <option value="">Chưa phân công</option>
                        <c:forEach var="employee" items="${employees}">
                            <option value="${employee.idNhanVien}" ${employee.idNhanVien eq task.idNhanVien ? 'selected' : ''}><c:out value="${employee.hoTen}"/> · <c:out value="${employee.maNhanVien}"/></option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-6">
                    <label class="form-label fw-semibold" for="trangThai">Trạng thái <span class="text-danger">*</span></label>
                    <select class="form-select" id="trangThai" name="trangThai" required>
                        <option value="CHO_XU_LY" ${task.trangThai eq 'CHO_XU_LY' ? 'selected' : ''}>Chờ xử lý</option>
                        <option value="DANG_LAM" ${task.trangThai eq 'DANG_LAM' or task.trangThai eq 'DANG_THUC_HIEN' ? 'selected' : ''}>Đang làm</option>
                        <option value="HOAN_THANH" ${task.trangThai eq 'HOAN_THANH' ? 'selected' : ''}>Hoàn thành</option>
                    </select>
                </div>
            </div>
            <div class="d-flex justify-content-end gap-2 mt-4">
                <a class="btn btn-ghost" href="${pageContext.request.contextPath}/quan-ly-nhiem-vu-don-phong/detail?id=${task.idNhiemVu}">Hủy</a>
                <button class="btn btn-primary" type="submit"><i class="bx bx-save"></i> Lưu thay đổi</button>
            </div>
        </form>
    </section>
</main>
<%@ include file="/layout/footer.jspf" %>
