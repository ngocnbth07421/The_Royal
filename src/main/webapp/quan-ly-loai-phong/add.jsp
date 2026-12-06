<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tieuDe" value="Thêm loại phòng mới"/>
<c:set var="menu" value="loai-phong"/>
<c:set var="useBootstrap" value="true"/>
<%@ include file="/layout/header.jspf" %>

<main class="container-fluid legacy-page room-type-page py-4">
    <div class="room-type-heading">
        <div>
            <span class="eyebrow">DANH MỤC PHÒNG</span>
            <h1>Thêm loại phòng mới</h1>
            <p>Khai báo hạng phòng, loại giường và giá áp dụng mỗi đêm.</p>
        </div>
        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/loai-phong">
            <i class="fa-solid fa-arrow-left"></i> Quay lại danh sách
        </a>
    </div>

    <c:if test="${not empty loi}"><div class="alert alert-danger"><c:out value="${loi}"/></div></c:if>

    <section class="card room-type-card">
        <div class="card-body p-4 p-lg-5">
            <form action="${pageContext.request.contextPath}/loai-phong" method="post" class="room-type-form">
                <input type="hidden" name="action" value="luu">
                <div class="row g-4">
                    <div class="col-12">
                        <label class="form-label" for="tenLoaiPhongMoi">Tên loại phòng <span class="text-danger">*</span></label>
                        <input class="form-control" id="tenLoaiPhongMoi" name="ten" required placeholder="Tự động tạo theo hạng phòng và loại giường">
                    </div>
                    <div class="col-md-6">
                        <label class="form-label" for="hangPhongMoi">Hạng phòng <span class="text-danger">*</span></label>
                        <select class="form-select" id="hangPhongMoi" name="idHangPhong" required>
                            <option value="">-- Chọn hạng phòng --</option>
                            <c:forEach var="hp" items="${dsHangPhong}">
                                <option value="${hp.id}" data-ten-hien-thi="${hp.moTa}"><c:out value="${hp.moTa}"/> (${hp.maHangPhong})</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label" for="loaiGiuongMoi">Loại giường <span class="text-danger">*</span></label>
                        <select class="form-select" id="loaiGiuongMoi" name="idLoaiGiuong" required>
                            <option value="">-- Chọn loại giường --</option>
                            <c:forEach var="lg" items="${dsLoaiGiuong}">
                                <option value="${lg.id}" data-ten-hien-thi="${lg.ten}"><c:out value="${lg.ten}"/> (sức chứa: ${lg.sucChua})</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label" for="giaMoiDem">Giá mỗi đêm (VNĐ) <span class="text-danger">*</span></label>
                        <input class="form-control" type="number" id="giaMoiDem" name="giaMoiDem" min="1000" step="1000" required placeholder="Nhập giá mỗi đêm">
                        <div class="form-text">Nhập số tiền, bội số của 1.000 đ.</div>
                    </div>
                    <div class="col-md-8">
                        <label class="form-label" for="moTa">Mô tả</label>
                        <textarea class="form-control" id="moTa" name="moTa" rows="3" placeholder="Mô tả ngắn (không bắt buộc)"></textarea>
                    </div>
                </div>
                <div class="room-type-actions">
                    <a class="btn btn-light" href="${pageContext.request.contextPath}/loai-phong">Hủy</a>
                    <button type="submit" class="btn btn-primary"><i class="fa-solid fa-floppy-disk"></i> Lưu loại phòng</button>
                </div>
            </form>
        </div>
    </section>
</main>

<style>
    .room-type-page { max-width: 1280px; margin-inline: auto; font-family: 'DM Sans', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif; }
    .room-type-heading { display:flex; align-items:center; justify-content:space-between; gap:20px; margin-bottom:22px; }
    .room-type-heading .eyebrow { color:#6d9886; font-size:11px; font-weight:700; letter-spacing:2px; }
    .room-type-heading h1 { margin:6px 0; color:#222831; font:600 30px 'Playfair Display', Georgia, serif; }
    .room-type-heading p { margin:0; color:#78847e; }
    .room-type-card { border:1px solid #e0e8e3; border-radius:16px; box-shadow:0 8px 28px rgba(34,40,49,.06); }
    .room-type-form .form-label { display:block; margin-bottom:8px; color:#33423a; font-weight:700; }
    .room-type-form .form-control,.room-type-form .form-select { min-height:48px; border-color:#d6e0da; border-radius:10px; font:400 14px 'DM Sans',sans-serif; }
    .room-type-form textarea.form-control { min-height:100px; }
    .room-type-actions { display:flex; justify-content:flex-end; gap:10px; margin-top:28px; }
    .room-type-actions .btn,.room-type-heading .btn { min-height:44px; padding:10px 18px; border-radius:10px; font-weight:700; }
    .room-type-actions .btn-primary { border-color:#6d9886; background:#6d9886; }
    @media(max-width:650px) { .room-type-heading { align-items:flex-start; flex-direction:column; } .room-type-heading h1 { font-size:25px; } .room-type-actions { flex-direction:column-reverse; } .room-type-actions .btn { width:100%; } }
</style>
<script>
    (() => {
        const ten = document.getElementById('tenLoaiPhongMoi');
        const hang = document.getElementById('hangPhongMoi');
        const giuong = document.getElementById('loaiGiuongMoi');
        const nhan = (select, pattern) => {
            const option = select.selectedOptions[0];
            const label = option?.getAttribute('data-ten-hien-thi')?.trim() || option?.textContent?.trim() || '';
            return label.replace(pattern, '').trim();
        };
        const capNhatTen = () => {
            const tenHang = nhan(hang, /\s+\([A-Z_]+\)\s*$/);
            const tenGiuong = nhan(giuong, /\s*\(sức chứa:\s*\d+\)\s*$/i);
            if (tenHang && tenGiuong) ten.value = `${tenHang} - ${tenGiuong}`;
        };
        hang.addEventListener('change', capNhatTen);
        giuong.addEventListener('change', capNhatTen);
        capNhatTen();
    })();
</script>
<%@ include file="/layout/footer.jspf" %>
