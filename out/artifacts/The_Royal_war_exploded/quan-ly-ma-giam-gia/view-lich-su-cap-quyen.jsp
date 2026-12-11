<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="useBootstrap" value="true" scope="request"/>
<c:set var="tieuDe" value="Lịch sử cấp mã giảm giá" scope="request"/>
<c:set var="menu" value="ma-giam-gia" scope="request"/>
<%@ include file="/layout/header.jspf" %>
<div class="container-fluid legacy-page coupon-page py-3">
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-3">
        <div>
            <h2 class="mb-1">Lịch sử cấp mã</h2>
            <p class="text-muted mb-0">Tìm lịch sử theo khách hàng, hạng, mã giảm giá, trạng thái và thời gian.</p>
        </div>
        <div class="d-flex gap-2">
            <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/ma-giam-gia?action=capQuyenForm"><i class="fa-solid fa-ticket"></i> Cấp mã cho khách</a>
            <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/ma-giam-gia"><i class="fa-solid fa-arrow-left"></i> Quay lại danh sách</a>
        </div>
    </div>

    <c:if test="${not empty loi}"><div class="alert alert-danger"><c:out value="${loi}"/></div></c:if>

    <form class="card shadow-sm mb-4" method="get" action="${pageContext.request.contextPath}/ma-giam-gia">
        <input type="hidden" name="action" value="lichSuCapQuyen">
        <div class="card-body">
            <div class="history-filter-grid">
                <div>
                <label class="form-label fw-bold" for="historyCustomer">Khách hàng</label>
                <input class="form-control" id="historyCustomer" name="khach" value="${khachLoc}" placeholder="Tên, số điện thoại hoặc email">
                </div>
                <div><label class="form-label fw-bold" for="historyCoupon">Mã giảm giá cần cấp</label>
                <select class="form-select" id="historyCoupon" name="maGiamGia">
                    <option value="">Tất cả mã được cấp riêng</option>
                    <c:forEach var="ma" items="${dsMaCapRieng}">
                        <option value="${ma.maGiamGia}" ${maLoc == ma.maGiamGia ? 'selected' : ''}><c:out value="${ma.maGiamGia}"/> — Chỉ khách được cấp mã</option>
                    </c:forEach>
                </select></div>
                <div><label class="form-label fw-bold" for="historyTier">Hạng thành viên</label>
                <select class="form-select" id="historyTier" name="hang">
                    <option value="">Tất cả hạng</option>
                    <option value="NONE" ${hangLoc == 'NONE' ? 'selected' : ''}>Chưa có hạng</option>
                    <c:forEach var="hang" items="${dsHangThanhVien}">
                        <option value="${hang.idHangThanhVien}" ${hangLoc == hang.idHangThanhVien ? 'selected' : ''}><c:out value="${hang.tenHangThanhVien}"/></option>
                    </c:forEach>
                </select></div>
                <div><label class="form-label fw-bold" for="historyStatus">Trạng thái</label>
                <select class="form-select" id="historyStatus" name="trangThaiCap">
                    <option value="">Tất cả trạng thái</option>
                    <option value="CHO_SU_DUNG" ${trangThaiCapLoc == 'CHO_SU_DUNG' ? 'selected' : ''}>Chờ sử dụng</option>
                    <option value="DA_SU_DUNG" ${trangThaiCapLoc == 'DA_SU_DUNG' ? 'selected' : ''}>Đã sử dụng</option>
                    <option value="THU_HOI" ${trangThaiCapLoc == 'THU_HOI' ? 'selected' : ''}>Đã thu hồi</option>
                </select></div>
                <div><label class="form-label fw-bold" for="historyFrom">Cấp từ ngày</label>
                <input class="form-control" type="date" id="historyFrom" name="tuNgayCap" value="${tuNgayCap}"></div>
                <div><label class="form-label fw-bold" for="historyTo">Đến ngày</label>
                <input class="form-control" type="date" id="historyTo" name="denNgayCap" value="${denNgayCap}"></div>
                <div class="history-filter-actions">
                    <button class="btn btn-success" type="submit"><i class="fa-solid fa-magnifying-glass"></i> Tìm kiếm</button>
                    <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/ma-giam-gia?action=lichSuCapQuyen">Xóa lọc</a>
                </div>
            </div>
        </div>
    </form>

    <div class="card shadow-sm">
        <div class="card-header bg-secondary text-white"><h5 class="mb-0">Danh sách lịch sử <span class="badge bg-light text-dark">${dsCapQuyen.size()} lượt</span></h5></div>
        <div class="card-body table-responsive">
            <table class="table table-bordered table-sm align-middle coupon-grant-history-table mb-0">
                <thead><tr><th>Khách hàng</th><th>Số điện thoại</th><th>Email</th><th>Mã giảm giá</th><th>Hạng thành viên</th><th>Thời gian cấp</th><th>Trạng thái</th><th>Thao tác</th></tr></thead>
                <tbody>
                <c:forEach var="g" items="${dsCapQuyen}">
                    <tr>
                        <td><c:out value="${g.khachHang.hoTen}"/></td>
                        <td><c:out value="${g.khachHang.soDienThoai}"/></td>
                        <td><c:out value="${g.khachHang.email}"/></td>
                        <td><c:out value="${g.maGiamGia.maGiamGia}"/></td>
                        <td>
                            <c:choose>
                                <c:when test="${empty hangTheoKhach[g.khachHang.id]}">Chưa có hạng</c:when>
                                <c:otherwise><c:forEach var="hang" items="${dsHangThanhVien}"><c:if test="${hang.idHangThanhVien == hangTheoKhach[g.khachHang.id]}"><c:out value="${hang.tenHangThanhVien}"/></c:if></c:forEach></c:otherwise>
                            </c:choose>
                        </td>
                        <td><c:out value="${g.ngayCapHienThi}"/></td>
                        <td><c:choose><c:when test="${g.trangThai == 'CHO_SU_DUNG'}">Chờ sử dụng</c:when><c:when test="${g.trangThai == 'DA_SU_DUNG'}">Đã sử dụng</c:when><c:otherwise>Đã thu hồi</c:otherwise></c:choose></td>
                        <td><c:if test="${g.trangThai == 'CHO_SU_DUNG'}"><form action="${pageContext.request.contextPath}/ma-giam-gia" method="post"><input type="hidden" name="action" value="thuHoi"><input type="hidden" name="idCapQuyen" value="${g.id}"><button class="btn btn-outline-danger btn-sm" type="submit">Thu hồi</button></form></c:if></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty dsCapQuyen}"><tr><td colspan="8" class="text-center text-muted py-4">Không có lịch sử phù hợp.</td></tr></c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>
<%@ include file="/layout/footer.jspf" %>
