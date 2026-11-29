<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tieuDe" value="Tạo nhiệm vụ dọn phòng"/>
<c:set var="menu" value="nhiem-vu-don-phong"/>
<c:set var="useBootstrap" value="true"/>
<%@ include file="/layout/header.jspf" %>

<main class="container py-3" style="max-width:1100px">
    <c:if test="${not empty loi}"><div class="alert alert-danger"><c:out value="${loi}"/></div></c:if>
    <section class="panel">
        <div class="panel-head"><div><h3><i class="bx bx-plus-circle"></i> Tạo nhiệm vụ dọn phòng</h3><p class="panel-sub">Chọn phòng từ một chi tiết đặt phòng có sẵn và giao cho nhân viên phụ trách.</p></div></div>
        <c:choose>
            <c:when test="${empty bookingDetails}">
                <div class="alert alert-warning mb-0">Chưa có chi tiết đặt phòng trong cơ sở dữ liệu nên chưa thể tạo nhiệm vụ. Hãy tạo đặt phòng trước.</div>
            </c:when>
            <c:otherwise>
                <form method="post" action="${pageContext.request.contextPath}/quan-ly-nhiem-vu-don-phong/add">
                    <div class="row g-3">
                        <div class="col-12">
                            <label class="form-label fw-semibold" for="idDatPhongChiTiet">Đặt phòng và phòng cần xử lý <span class="text-danger">*</span></label>
                            <select class="form-select" id="idDatPhongChiTiet" name="idDatPhongChiTiet" required>
                                <option value="">-- Chọn đặt phòng / phòng --</option>
                                <c:forEach var="detail" items="${bookingDetails}">
                                    <option value="${detail.id}" ${param.idDatPhongChiTiet eq detail.id ? 'selected' : ''}>
                                        <c:out value="${detail.datPhong.maDatPhong}"/> · Phòng <c:out value="${detail.phong.maPhong}"/> · <c:out value="${detail.ngayNhan}"/> – <c:out value="${detail.ngayTra}"/> · <c:out value="${detail.trangThai}"/>
                                    </option>
                                </c:forEach>
                            </select>
                            <div class="form-text">Phòng được lấy trực tiếp từ chi tiết đặt phòng đã chọn để tránh ghép nhầm dữ liệu.</div>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label fw-semibold" for="idNhanVien">Nhân viên phụ trách</label>
                            <select class="form-select" id="idNhanVien" name="idNhanVien">
                                <option value="">Chưa phân công</option>
                                <c:forEach var="employee" items="${employees}">
                                    <option value="${employee.idNhanVien}" ${param.idNhanVien eq employee.idNhanVien ? 'selected' : ''}><c:out value="${employee.hoTen}"/> · <c:out value="${employee.maNhanVien}"/></option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label fw-semibold" for="trangThai">Trạng thái <span class="text-danger">*</span></label>
                            <select class="form-select" id="trangThai" name="trangThai" required>
                                <option value="CHO_XU_LY" ${empty param.trangThai or param.trangThai eq 'CHO_XU_LY' ? 'selected' : ''}>Chờ xử lý</option>
                                <option value="DANG_THUC_HIEN" ${param.trangThai eq 'DANG_THUC_HIEN' ? 'selected' : ''}>Đang thực hiện</option>
                                <option value="HOAN_THANH" ${param.trangThai eq 'HOAN_THANH' ? 'selected' : ''}>Hoàn thành</option>
                            </select>
                        </div>
                    </div>
                    <div class="d-flex justify-content-end gap-2 mt-4">
                        <a class="btn btn-ghost" href="${pageContext.request.contextPath}/quan-ly-nhiem-vu-don-phong/view">Quay lại</a>
                        <button class="btn btn-primary" type="submit"><i class="bx bx-save"></i> Lưu nhiệm vụ</button>
                    </div>
                </form>
            </c:otherwise>
        </c:choose>
    </section>
</main>
<%@ include file="/layout/footer.jspf" %>
