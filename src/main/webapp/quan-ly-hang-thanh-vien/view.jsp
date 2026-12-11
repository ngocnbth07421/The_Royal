<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<%@ include file="/layout/header.jspf" %>
<div class="container-fluid legacy-page py-3">
    <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3">
        <div><h1 class="h3 mb-1">Quản lý hạng thành viên</h1><p class="text-muted mb-0">Thiết lập tiêu chí và ưu đãi cho từng hạng thẻ.</p></div>
        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/quan-ly-khach-hang/view"><i class="fa-solid fa-arrow-left"></i> Quản lý khách hàng</a>
    </div>

    <c:if test="${not empty thongBao}"><div class="alert alert-success alert-dismissible fade show"><c:out value="${thongBao}"/><button type="button" class="btn-close" data-bs-dismiss="alert"></button></div></c:if>
    <c:if test="${not empty loi}"><div class="alert alert-danger alert-dismissible fade show"><c:out value="${loi}"/><button type="button" class="btn-close" data-bs-dismiss="alert"></button></div></c:if>

    <section class="card shadow-sm mb-4" id="form-hang">
        <div class="card-header bg-secondary text-white fw-bold"><i class="fa-solid fa-sliders me-2"></i><c:choose><c:when test="${not empty hangSua}">Sửa hạng: <c:out value="${hangSua.tenHangThanhVien}"/></c:when><c:otherwise>Thiết lập hạng thành viên</c:otherwise></c:choose></div>
        <div class="card-body">
            <form method="post" action="${pageContext.request.contextPath}/quan-ly-hang-thanh-vien" class="row g-3 align-items-end">
                <input type="hidden" name="action" value="luu"><input type="hidden" name="id" value="${hangSua.idHangThanhVien}">
                <div class="col-sm-6 col-lg-2"><label class="form-label fw-semibold" for="maHang">Mã hạng</label><input class="form-control" id="maHang" name="maHang" required maxlength="20" pattern="[A-Z]+(_[A-Z]+)*" title="Mã được tạo tự động từ tên hạng" placeholder="Tự tạo từ tên hạng" value="<c:out value='${hangSua.maHangThanhVien}'/>" readonly data-fixed-code="${hangSua.maHangThanhVien == 'HOI_VIEN'}"></div>
                <div class="col-sm-6 col-lg-2"><label class="form-label fw-semibold" for="tenHang">Tên hạng</label><input class="form-control" id="tenHang" name="tenHang" required maxlength="50" placeholder="VD: Bạc" value="<c:out value='${hangSua.tenHangThanhVien}'/>" ></div>
                <div class="col-sm-6 col-lg-2"><label class="form-label fw-semibold" for="soDem">Số đêm tối thiểu/năm</label><input class="form-control" type="number" min="0" max="366" step="1" id="soDem" name="soDem" required value="${not empty hangSua ? hangSua.soDemToiThieu : 0}"></div>
                <div class="col-sm-6 col-lg-2"><label class="form-label fw-semibold" for="mucNap">Mức nạp tối thiểu/năm (đ)</label><input class="form-control" type="text" inputmode="numeric" id="mucNap" name="mucNap" data-money-grouping required value="${not empty hangSua ? hangSua.mucNapToiThieu : 1000}"></div>
                <div class="col-sm-6 col-lg-1"><label class="form-label fw-semibold" for="giamPhong">Giảm phòng (%)</label><input class="form-control" type="number" min="0" max="100" step="1" id="giamPhong" name="giamPhong" required value="${not empty hangSua ? hangSua.phanTramGiamGiaPhong : 0}"></div>
                <div class="col-sm-6 col-lg-1"><label class="form-label fw-semibold" for="giamDichVu">Giảm dịch vụ (%)</label><input class="form-control" type="number" min="0" max="100" step="1" id="giamDichVu" name="giamDichVu" required value="${not empty hangSua ? hangSua.phanTramGiamGiaDichVu : 0}"></div>
                <div class="col-lg-2 d-flex gap-2"><button class="btn btn-primary flex-grow-1" type="submit"><i class="fa-solid fa-floppy-disk"></i> <c:choose><c:when test="${not empty hangSua}">Lưu sửa</c:when><c:otherwise>Thiết lập hạng</c:otherwise></c:choose></button><c:if test="${not empty hangSua}"><a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/quan-ly-hang-thanh-vien" title="Hủy sửa"><i class="fa-solid fa-xmark"></i></a></c:if></div>
            </form>
        </div>
    </section>

    <section class="card shadow-sm">
        <div class="card-header bg-secondary text-white d-flex justify-content-between align-items-center"><h5 class="mb-0"><i class="fa-solid fa-ranking-star me-2"></i>Danh sách hạng thành viên</h5><span class="badge bg-light text-dark"><c:out value="${dsHang.size()}"/> hạng</span></div>
        <div class="card-body"><div class="table-responsive">
            <table class="table table-bordered table-striped table-hover align-middle text-center mb-0">
                <thead class="table-dark"><tr><th>Mã hạng</th><th>Tên hạng</th><th>Điều kiện xét hạng/năm</th><th>Ưu đãi</th><th>Thao tác</th></tr></thead>
                <tbody>
                <c:forEach items="${dsHang}" var="hang">
                    <tr>
                        <td class="fw-bold"><c:out value="${hang.maHangThanhVien}"/></td><td><c:out value="${hang.tenHangThanhVien}"/></td>
                        <td><c:out value="${hang.soDemToiThieu}"/> đêm hoặc nạp từ <fmt:formatNumber value="${hang.mucNapToiThieu}" groupingUsed="true"/> đ</td>
                        <td>Phòng <c:out value="${hang.phanTramGiamGiaPhong}"/>% · Dịch vụ <c:out value="${hang.phanTramGiamGiaDichVu}"/>%</td>
                        <td><div class="d-flex justify-content-center gap-2"><a class="btn btn-outline-primary btn-sm" href="${pageContext.request.contextPath}/quan-ly-hang-thanh-vien?edit=${hang.idHangThanhVien}#form-hang"><i class="fa-solid fa-pen"></i> Sửa</a><form method="post" action="${pageContext.request.contextPath}/quan-ly-hang-thanh-vien" onsubmit="return confirm('Xóa hạng này? Thẻ đang thuộc hạng sẽ được xét lại theo các hạng còn lại.');"><input type="hidden" name="action" value="xoa"><input type="hidden" name="id" value="${hang.idHangThanhVien}"><button class="btn btn-outline-danger btn-sm" type="submit"><i class="fa-solid fa-trash"></i> Xóa</button></form></div></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty dsHang}"><tr><td colspan="5" class="text-muted py-4">Chưa có hạng thành viên nào.</td></tr></c:if>
                </tbody>
            </table>
        </div></div>
    </section>
</div>

<script>
(() => {
    const code = document.getElementById('maHang');
    const name = document.getElementById('tenHang');
    if (code && name && code.dataset.fixedCode !== 'true') {
        const makeCode = value => value.trim().replace(/[đĐ]/g, 'D').normalize('NFD').replace(/[\u0300-\u036f]/g, '')
            .toUpperCase().replace(/[^A-Z]+/g, '_').replace(/^_+|_+$/g, '').replace(/_+/g, '_').slice(0, 20).replace(/_+$/g, '');
        const syncCode = () => { code.value = makeCode(name.value); };
        name.addEventListener('input', syncCode);
        if (!code.value) syncCode();
    }
    const clampInteger = (input, max) => {
        input.addEventListener('input', () => {
            const digits = input.value.replace(/\D/g, '');
            input.value = digits === '' ? '' : String(Math.min(Number(digits), max));
        });
        input.addEventListener('blur', () => {
            if (input.value !== '') input.value = String(Math.min(Number(input.value), max));
        });
    };
    clampInteger(document.getElementById('soDem'), 366);
    clampInteger(document.getElementById('giamPhong'), 100);
    clampInteger(document.getElementById('giamDichVu'), 100);
    const money = document.querySelector('[data-money-grouping]');
    if (money) {
        const digitsOnly = value => value.replace(/\D/g, '');
        const format = value => value.replace(/\B(?=(\d{3})+(?!\d))/g, '.');
        const enforceMinimum = () => {
            const digits = digitsOnly(money.value);
            const amount = Math.max(1000, Math.floor((digits ? Number(digits) : 0) / 1000) * 1000);
            money.value = format(String(amount));
        };
        money.value = format(digitsOnly(money.value));
        money.addEventListener('focus', () => { money.value = digitsOnly(money.value); });
        money.addEventListener('input', () => { money.value = digitsOnly(money.value); });
        money.addEventListener('blur', enforceMinimum);
        money.form.addEventListener('submit', () => {
            enforceMinimum();
            money.value = digitsOnly(money.value);
        });
    }
})();
</script>
<%@ include file="/layout/footer.jspf" %>
