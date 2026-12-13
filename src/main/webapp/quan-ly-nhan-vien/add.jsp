<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Thêm nhân viên — The Royal Hotel</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/main.css?v=20261129-1">
    <link href="https://unpkg.com/boxicons@2.1.4/css/boxicons.min.css" rel="stylesheet">
    <style>
        .content { padding: 28px; flex: 1; }
        .employee-form-grid { display: grid; grid-template-columns: repeat(5, minmax(180px, 1fr)); gap: 20px; }
        .employee-form-grid label { display: block; margin-bottom: 8px; color: #2b3a33; font-size: 14px; font-weight: 600; }
        .employee-form-grid .form-control { width: 100%; min-height: 46px; border: 1px solid #d4ddd7; border-radius: 10px; padding: 10px 14px; color: #222831; background: #fff; }
        .employee-form-grid .form-control:focus { border-color: #6f9d8b; box-shadow: 0 0 0 3px rgba(111,157,139,.16); outline: 0; }
        .employee-form-card { padding: 24px; border: 1px solid #e5ebe7; border-radius: 14px; background: #fff; box-shadow: 0 2px 8px rgba(25,45,35,.05); }
        .employee-form-title { margin: 0 0 22px; padding-bottom: 16px; border-bottom: 1px solid #eef2ef; color: #222831; font-size: 20px; font-weight: 700; }
        .employee-form-actions { display: flex; justify-content: flex-end; gap: 10px; margin-top: 22px; }
        .employee-alert { margin-bottom: 16px; padding: 12px 16px; border: 1px solid #ffcdd2; border-radius: 8px; background: #ffebee; color: #c62828; }
        @media (max-width: 1200px) { .employee-form-grid { grid-template-columns: repeat(3, minmax(180px, 1fr)); } }
        @media (max-width: 700px) { .content { padding: 18px; } .employee-form-grid { grid-template-columns: 1fr; } }
    </style>
</head>
<body>
<div class="app-shell">
    <jsp:include page="/layout/sidebar.jsp"><jsp:param name="activeMenu" value="nhan-vien" /></jsp:include>
    <main class="main-area">
        <jsp:include page="/layout/header.jsp"><jsp:param name="pageTitle" value="Thêm nhân viên" /></jsp:include>
        <section class="content">
            <div class="page-heading">
                <div>
                    <div class="eyebrow" style="font-size:11px;font-weight:700;color:#557c56;letter-spacing:2px;">HỒ SƠ NHÂN SỰ</div>
                    <h1 style="font-size:24px;font-weight:800;color:#222831;margin:4px 0;">Thêm mới hồ sơ nhân viên</h1>
                    <p style="color:#6b7a70;font-size:13px;margin:0;">Tạo hồ sơ và tài khoản đăng nhập cho nhân viên.</p>
                </div>
                <div class="heading-actions">
                    <a href="${pageContext.request.contextPath}/quan-ly-nhan-vien/view" class="btn btn-ghost"><i class='bx bx-arrow-back'></i> Quay lại danh sách</a>
                </div>
            </div>

            <c:if test="${not empty loi}"><div class="employee-alert" role="alert"><c:out value="${loi}"/></div></c:if>
            <c:if test="${not empty thongBao}"><div class="alert-msg alert-success"><c:out value="${thongBao}"/></div></c:if>
            <c:if test="${not empty param.error}">
                <div class="employee-alert" role="alert">
                    <c:choose>
                        <c:when test="${param.error eq 'duplicate_manv'}">Mã nhân viên đã tồn tại. Vui lòng nhập mã khác.</c:when>
                        <c:when test="${param.error eq 'email_required'}">Vui lòng tự nhập email tài khoản đăng nhập.</c:when>
                        <c:when test="${param.error eq 'email_invalid'}">Email không hợp lệ hoặc vượt quá 150 ký tự.</c:when>
                        <c:when test="${param.error eq 'email_exists'}">Email đã được sử dụng cho tài khoản hoặc hồ sơ khác.</c:when>
                        <c:when test="${param.error eq 'phone_exists'}">Số điện thoại đã được sử dụng cho khách hàng hoặc nhân viên khác.</c:when>
                        <c:when test="${param.error eq 'invalid_salary'}">Lương, phụ cấp và khấu trừ phải là số nguyên không âm, chia hết cho 1.000.</c:when>
                        <c:when test="${param.error eq 'invalid_role'}">Vai trò được chọn không hợp lệ hoặc bạn không có quyền cấp vai trò này.</c:when>
                        <c:otherwise>Vui lòng kiểm tra lại các thông tin bắt buộc.</c:otherwise>
                    </c:choose>
                </div>
            </c:if>

            <div class="employee-form-card">
                <h2 class="employee-form-title"><i class='bx bx-user-plus' style="color:#6f9d8b;margin-right:8px;"></i>Thông tin nhân viên</h2>
                <form action="${pageContext.request.contextPath}/quan-ly-nhan-vien/add" method="post">
                    <div class="employee-form-grid">
                        <div><label for="maNhanVien">Mã nhân viên <span class="text-danger">*</span></label><input id="maNhanVien" type="text" name="maNhanVien" class="form-control" placeholder="VD: NV011, NV012..." required></div>
                        <div><label for="hoTen">Họ và tên <span class="text-danger">*</span></label><input id="hoTen" type="text" name="hoTen" class="form-control" placeholder="Họ và tên nhân viên" required></div>
                        <div><label for="soDienThoai">Số điện thoại</label><input id="soDienThoai" type="tel" name="soDienThoai" class="form-control" placeholder="090xxxxxxx"></div>
                        <div><label for="idVaiTro">Vai trò / Chức danh <span class="text-danger">*</span></label><select id="idVaiTro" name="idVaiTro" class="form-control" required><option value="">Chọn vai trò</option><c:forEach items="${listVaiTro}" var="vt"><option value="${vt.idVaiTro}"><c:out value="${vt.tenVaiTro}"/></option></c:forEach></select></div>
                        <div><label for="ngayVaoLam">Ngày vào làm</label><input id="ngayVaoLam" type="date" name="ngayVaoLam" class="form-control"></div>
                        <div><label for="luongCoBan">Lương cơ bản (VNĐ) <span class="text-danger">*</span></label><input id="luongCoBan" type="text" inputmode="numeric" data-vnd-format name="luongCoBan" class="form-control" placeholder="VD: 12.000.000" required></div>
                        <div><label for="phuCap">Phụ cấp (VNĐ)</label><input id="phuCap" type="text" inputmode="numeric" data-vnd-format name="phuCap" class="form-control" value="0"></div>
                        <div><label for="khauTru">Khấu trừ (VNĐ)</label><input id="khauTru" type="text" inputmode="numeric" data-vnd-format name="khauTru" class="form-control" value="0"></div>
                        <div><label for="trangThai">Trạng thái</label><select id="trangThai" name="trangThai" class="form-control"><option value="Hoạt động">Đang hoạt động</option><option value="Bị khóa">Tạm khóa</option></select></div>
                        <div><label for="email">Email tài khoản đăng nhập <span class="text-danger">*</span></label><input id="email" type="email" name="email" class="form-control" placeholder="Nhập email đăng nhập" maxlength="150" required></div>
                        <div><label for="matKhau">Mật khẩu khởi tạo</label><input id="matKhau" type="password" name="matKhau" class="form-control" value="123456" autocomplete="new-password"></div>
                    </div>
                    <div class="employee-form-actions">
                        <button type="reset" class="btn btn-ghost"><i class='bx bx-reset'></i> Nhập lại</button>
                        <button type="submit" class="btn btn-primary"><i class='bx bx-check'></i> Lưu hồ sơ nhân viên</button>
                    </div>
                </form>
            </div>
        </section>
    </main>
</div>
<script>
(() => {
    const format = value => value.replace(/\B(?=(\d{3})+(?!\d))/g, '.');
    const fields = [...document.querySelectorAll('[data-vnd-format]')];
    const digits = input => input.value.replace(/\D/g, '');
    fields.forEach(input => {
        input.value = format(digits(input));
        input.addEventListener('focus', () => { input.value = digits(input); });
        input.addEventListener('input', () => { input.value = digits(input); });
        input.addEventListener('blur', () => { input.value = format(digits(input)); });
    });
    document.querySelector('form[action$="/quan-ly-nhan-vien/add"]')?.addEventListener('submit', () => {
        fields.forEach(input => { input.value = digits(input); });
    });
})();
</script>
</body>
</html>
