<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Quản Lý Nhân Sự &amp; Nhân Viên — The Royal Hotel</title>

    <!-- CSS chính phân tầng của The Royal Hotel -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/main.css?v=20261129-1">
    <!-- Boxicons -->
    <link href="https://unpkg.com/boxicons@2.1.4/css/boxicons.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/boxicons@2.1.4/css/boxicons.min.css" rel="stylesheet">

    <style>
        .content {
            padding: 24px 32px 48px;
            flex: 1;
            max-width: 100%;
            box-sizing: border-box;
            overflow-x: hidden;
        }
        .page-link-btn {
            padding: 6px 12px;
            border: 1px solid #d4ddd7;
            border-radius: 6px;
            text-decoration: none;
            color: #333333;
            font-size: 12px;
            font-weight: 600;
            background: #ffffff;
            transition: all 0.2s;
        }
        .page-link-btn:hover {
            border-color: #557c56;
            color: #557c56;
        }
        .page-link-btn.active {
            background: #557c56;
            border-color: #557c56;
            color: #ffffff;
        }
        .form-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
            gap: 16px;
            margin-bottom: 16px;
        }
        .form-group label {
            display: block;
            font-size: 13px;
            font-weight: 600;
            color: #2b3a33;
            margin-bottom: 6px;
        }
        .form-control {
            width: 100%;
            padding: 9px 14px;
            border: 1px solid #d4ddd7;
            border-radius: 8px;
            font-size: 13px;
            background: #fff;
            color: #222831;
            outline: none;
            transition: all 0.2s ease;
        }
        .form-control:focus {
            border-color: #557c56;
            box-shadow: 0 0 0 3px rgba(85, 124, 86, 0.15);
        }
        .stats-banner {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
            gap: 16px;
            margin-bottom: 24px;
        }
        .stat-card {
            background: #fff;
            padding: 16px 20px;
            border-radius: 12px;
            border: 1px solid #e5ebe7;
            box-shadow: 0 2px 6px rgba(0,0,0,0.02);
            display: flex;
            align-items: center;
            gap: 14px;
        }
        .stat-icon {
            width: 44px;
            height: 44px;
            border-radius: 10px;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 22px;
        }
        .stat-icon.total { background: #eaf1ed; color: #557c56; }
        .stat-icon.active { background: #e8f5e9; color: #2e7d32; }
        .stat-icon.locked { background: #ffebee; color: #c62828; }
        .stat-info b { font-size: 20px; color: #222831; display: block; font-weight: 700; }
        .stat-info span { font-size: 12px; color: #6b7a70; font-weight: 500; }
        
        .badge-active { background: #e8f5e9; color: #2e7d32; border: 1px solid #c8e6c9; }
        .badge-locked { background: #ffebee; color: #c62828; border: 1px solid #ffcdd2; }
        
        .role-pill {
            display: inline-flex;
            align-items: center;
            gap: 5px;
            padding: 4px 10px;
            border-radius: 6px;
            font-size: 12px;
            font-weight: 600;
            background: #f0f4f2;
            color: #2b3a33;
        }
        
        .action-btns {
            display: flex;
            gap: 6px;
            align-items: center;
        }
        .action-btn {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            width: 32px;
            height: 32px;
            border-radius: 6px;
            font-size: 15px;
            text-decoration: none;
            transition: all 0.2s;
        }
        .btn-view-detail { background: #f0f4f2; color: #557c56; }
        .btn-view-detail:hover { background: #557c56; color: #fff; }
        .btn-view-edit { background: #fff8e1; color: #f57f17; }
        .btn-view-edit:hover { background: #f57f17; color: #fff; }
        .btn-view-del { background: #ffebee; color: #c62828; }
        .btn-view-del:hover { background: #c62828; color: #fff; }
        
        .alert-msg {
            padding: 12px 18px;
            border-radius: 8px;
            margin-bottom: 16px;
            font-size: 13px;
            display: flex;
            align-items: center;
            gap: 10px;
        }
        .alert-success { background: #e8f5e9; color: #2e7d32; border: 1px solid #c8e6c9; }
        .alert-danger { background: #ffebee; color: #c62828; border: 1px solid #ffcdd2; }
    </style>
</head>

<body>
    <div class="app-shell">
        <!-- 1. THANH MENU BÊN TRÁI CỐ ĐỊNH (TÁCH RIÊNG DÙNG CHUNG) -->
        <jsp:include page="/layout/sidebar.jsp">
            <jsp:param name="activeMenu" value="nhan-vien" />
        </jsp:include>

        <!-- 2. KHU VỰC CHÍNH -->
        <main class="main-area">
            <!-- THANH HEADER CỐ ĐỊNH (TÁCH RIÊNG DÙNG CHUNG) -->
            <jsp:include page="/layout/header.jsp">
                <jsp:param name="pageTitle" value="Quản Lý Nhân Sự &amp; Nhân Viên" />
            </jsp:include>

            <!-- Nội dung trang -->
            <section class="content" style="padding: 28px;">
                <div class="page-heading">
                    <div>
                        <div class="eyebrow" style="font-size: 11px; font-weight: 700; color: #557c56; letter-spacing: 2px;">HỆ THỐNG QUẢN TRỊ NHÂN LỰC KHÁCH SẠN HOÀNG GIA</div>
                        <h1 style="font-size: 24px; font-weight: 800; color: #222831; margin: 4px 0;">Quản Lý Nhân Viên &amp; Chức Vụ</h1>
                        <p style="color: #6b7a70; font-size: 13px; margin: 0;">Theo dõi hồ sơ nhân sự, phân quyền vai trò (Lễ tân, Buồng phòng, Kế toán, Quản lý, Bảo trì) và chế độ đãi ngộ lương thưởng.</p>
                    </div>
                    <div class="heading-actions">
                        <a href="${pageContext.request.contextPath}/quan-ly-nhan-vien/add" class="btn btn-primary"><i class='bx bx-user-plus'></i> Thêm nhân viên</a>
                    </div>
                </div>

                <!-- Thông báo -->
                <c:if test="${not empty thongBao}"><div class="alert-msg alert-success"><i class='bx bx-check-circle'></i> <c:out value="${thongBao}"/></div></c:if>
                <c:if test="${not empty loi}"><div class="alert-msg alert-danger"><i class='bx bx-error-circle'></i> <c:out value="${loi}"/></div></c:if>
                <c:if test="${param.success == 'add'}">
                    <div class="alert-msg alert-success"><i class='bx bx-check-circle'></i> Thêm nhân viên mới thành công!</div>
                </c:if>
                <c:if test="${param.success == 'update'}">
                    <div class="alert-msg alert-success"><i class='bx bx-check-circle'></i> Cập nhật hồ sơ nhân viên thành công!</div>
                </c:if>
                <c:if test="${param.error == 'duplicate_manv'}">
                    <div class="alert-msg alert-danger"><i class='bx bx-error-circle'></i> Mã nhân viên đã tồn tại trên hệ thống. Vui lòng nhập mã khác!</div>
                </c:if>
                <c:if test="${param.error == 'email_exists'}">
                    <div class="alert-msg alert-danger"><i class='bx bx-error-circle'></i> Email đã được sử dụng cho tài khoản hoặc hồ sơ khác.</div>
                </c:if>
                <c:if test="${param.error == 'phone_exists'}">
                    <div class="alert-msg alert-danger"><i class='bx bx-error-circle'></i> Số điện thoại đã được sử dụng cho khách hàng hoặc nhân viên khác.</div>
                </c:if>
                <c:if test="${param.error == 'invalid_salary'}">
                    <div class="alert-msg alert-danger"><i class='bx bx-error-circle'></i> Lương, phụ cấp và khấu trừ phải là số nguyên không âm, chia hết cho 1.000.</div>
                </c:if>

                <!-- DANH SÁCH NHÂN VIÊN -->
                <div class="card" style="padding: 0; overflow: hidden;">
                    <form method="get" action="${pageContext.request.contextPath}/quan-ly-nhan-vien/view"
                          style="padding:16px 20px;display:grid;grid-template-columns:minmax(240px,2fr) minmax(180px,1fr) minmax(160px,1fr) auto;gap:12px;align-items:end;border-bottom:1px solid #eef2ef;">
                        <div class="form-group" style="margin:0;">
                            <label for="staffSearch">Tìm mã nhân viên, tên nhân viên hoặc số điện thoại</label>
                            <input class="form-control" id="staffSearch" name="q" type="search" value="<c:out value='${keyword}'/>"
                                   placeholder="Nhập mã, tên hoặc số điện thoại">
                        </div>
                        <div class="form-group" style="margin:0;">
                            <label for="staffRole">Vai trò</label>
                            <select class="form-control" id="staffRole" name="roleId">
                                <option value="">Tất cả vai trò</option>
                                <c:forEach items="${listVaiTroFilter}" var="role">
                                    <option value="${role.idVaiTro}" ${selectedRoleId == role.idVaiTro ? 'selected' : ''}><c:out value="${role.tenVaiTro}"/></option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="form-group" style="margin:0;">
                            <label for="staffStatus">Trạng thái</label>
                            <select class="form-control" id="staffStatus" name="status">
                                <option value="" ${empty selectedStatus ? 'selected' : ''}>Tất cả trạng thái</option>
                                <option value="active" ${selectedStatus == 'active' ? 'selected' : ''}>Hoạt động</option>
                                <option value="locked" ${selectedStatus == 'locked' ? 'selected' : ''}>Bị khóa</option>
                            </select>
                        </div>
                        <div style="display:flex;gap:8px;align-items:center;">
                            <input type="hidden" name="pageSize" value="${pageSize}">
                            <button type="submit" class="btn btn-primary"><i class='bx bx-search'></i> Tìm kiếm</button>
                            <a class="page-link-btn" href="${pageContext.request.contextPath}/quan-ly-nhan-vien/view">Xóa lọc</a>
                        </div>
                    </form>

                    <div style="overflow-x: auto;">
                        <table class="table" style="width: 100%; border-collapse: collapse;">
                            <thead>
                            <tr style="background: #f8faf9; border-bottom: 1px solid #e5ebe7; text-align: left;">
                                <th style="padding: 12px 16px; font-size: 12px; font-weight: 700; color: #49584e;">STT</th>
                                <th style="padding: 12px 16px; font-size: 12px; font-weight: 700; color: #49584e;">MÃ NV</th>
                                <th style="padding: 12px 16px; font-size: 12px; font-weight: 700; color: #49584e;">HỌ VÀ TÊN</th>
                                <th style="padding: 12px 16px; font-size: 12px; font-weight: 700; color: #49584e;">ĐIỆN THOẠI</th>
                                <th style="padding: 12px 16px; font-size: 12px; font-weight: 700; color: #49584e;">VAI TRÒ / CHỨC DANH</th>
                                <th style="padding: 12px 16px; font-size: 12px; font-weight: 700; color: #49584e;">TRẠNG THÁI</th>
                                <th style="padding: 12px 16px; font-size: 12px; font-weight: 700; color: #49584e; text-align: center;">THAO TÁC</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach items="${listNhanVien}" var="nv" varStatus="loop">
                                <c:set var="vt" value="${mapVaiTro[nv.idVaiTro]}" />
                                <tr style="border-bottom: 1px solid #f0f4f2; transition: background 0.15s;">
                                    <td style="padding: 12px 16px; font-size: 13px; color: #6b7a70;">
                                        ${(currentPage - 1) * pageSize + loop.index + 1}
                                    </td>
                                    <td style="padding: 12px 16px; font-size: 13px; font-weight: 700; color: #222831;">
                                        ${nv.maNhanVien}
                                    </td>
                                    <td style="padding: 12px 16px; font-size: 13px; font-weight: 600; color: #2b3a33;">
                                        <div style="display: flex; align-items: center; gap: 8px;">
                                            <i class='bx bx-user-circle' style="color: #557c56; font-size: 18px;"></i>
                                            ${nv.hoTen}
                                        </div>
                                    </td>
                                    <td style="padding: 12px 16px; font-size: 13px; color: #555f58;">
                                        ${nv.soDienThoai}
                                    </td>
                                    <td style="padding: 12px 16px; font-size: 13px;">
                                        <span class="role-pill">
                                            <i class='bx bx-badge-check' style="color: #557c56;"></i>
                                            ${vt != null ? vt.tenVaiTro : 'Chưa phân quyền'}
                                        </span>
                                    </td>
                                    <td style="padding: 12px 16px; font-size: 12px;">
                                        <c:choose>
                                            <c:when test="${nv.trangThai == 'HOAT_DONG' || nv.trangThai == 'Hoạt động'}">
                                                <span class="badge badge-active">Hoạt động</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge badge-locked">Bị khóa</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td style="padding: 12px 16px; text-align: center;">
                                        <div class="action-btns" style="justify-content: center;">
                                            <a href="${pageContext.request.contextPath}/quan-ly-nhan-vien/detail?id=${nv.idNhanVien}" class="action-btn btn-view-detail" title="Xem hồ sơ chi tiết">
                                                <i class='bx bx-show'></i>
                                            </a>
                                            <a href="${pageContext.request.contextPath}/quan-ly-nhan-vien/view-update?id=${nv.idNhanVien}" class="action-btn btn-view-edit" title="Cập nhật hồ sơ">
                                                <i class='bx bx-edit-alt'></i>
                                            </a>
                                            <form action="${pageContext.request.contextPath}/quan-ly-nhan-vien/toggle-status" method="post" style="display:inline-flex;margin:0" onsubmit="return confirm('Bạn có chắc chắn muốn ${nv.trangThai == 'HOAT_DONG' || nv.trangThai == 'Hoạt động' ? 'khóa' : 'mở khóa'} nhân viên [${nv.hoTen}] không?')">
                                                <input type="hidden" name="id" value="${nv.idNhanVien}">
                                                <input type="hidden" name="page" value="${currentPage}">
                                                <c:choose>
                                                    <c:when test="${nv.trangThai == 'HOAT_DONG' || nv.trangThai == 'Hoạt động'}">
                                                        <button type="submit" class="action-btn btn-view-del" title="Khóa nhân viên" aria-label="Khóa nhân viên"><i class='bx bx-lock-alt'></i></button>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <button type="submit" class="action-btn btn-view-detail" title="Mở khóa nhân viên" aria-label="Mở khóa nhân viên"><i class='bx bx-lock-open-alt'></i></button>
                                                    </c:otherwise>
                                                </c:choose>
                                            </form>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>

                    <!-- PHÂN TRANG -->
                    <div style="display: flex; justify-content: space-between; align-items: center; padding: 14px 20px; border-top: 1px solid #eef2ef; background: #ffffff; flex-wrap: wrap; gap: 10px;">
                        <span style="font-size: 12px; color: #6b7a70;">
                            Đang xem trang <b>${currentPage}</b> / <b>${totalPages}</b> (${pageSize} nhân viên/trang)
                        </span>
                        <div style="display: flex; gap: 6px;">
                            <label for="staffPageSize" style="font-size:12px;color:#6b7a70;align-self:center">Xem</label>
                            <select id="staffPageSize" aria-label="Số nhân viên mỗi trang" onchange="const u=new URL(location.href);u.searchParams.set('pageSize',this.value);u.searchParams.set('page','1');location.href=u.toString()">
                                <option value="10" ${pageSize == 10 ? 'selected' : ''}>10</option>
                                <option value="50" ${pageSize == 50 ? 'selected' : ''}>50</option>
                                <option value="100" ${pageSize == 100 ? 'selected' : ''}>100</option>
                            </select>
                            <span style="font-size:12px;color:#6b7a70;align-self:center">mục</span>
                            <c:if test="${currentPage > 1}">
                                <c:url var="previousPageUrl" value="/quan-ly-nhan-vien/view"><c:param name="page" value="${currentPage - 1}"/><c:param name="pageSize" value="${pageSize}"/><c:if test="${not empty keyword}"><c:param name="q" value="${keyword}"/></c:if><c:if test="${not empty selectedRoleId}"><c:param name="roleId" value="${selectedRoleId}"/></c:if><c:if test="${not empty selectedStatus}"><c:param name="status" value="${selectedStatus}"/></c:if></c:url>
                                <a href="${previousPageUrl}" class="page-link-btn">
                                    <i class='bx bx-chevron-left'></i> Trước
                                </a>
                            </c:if>

                            <c:forEach begin="1" end="${totalPages}" var="i">
                                <c:url var="numberPageUrl" value="/quan-ly-nhan-vien/view"><c:param name="page" value="${i}"/><c:param name="pageSize" value="${pageSize}"/><c:if test="${not empty keyword}"><c:param name="q" value="${keyword}"/></c:if><c:if test="${not empty selectedRoleId}"><c:param name="roleId" value="${selectedRoleId}"/></c:if><c:if test="${not empty selectedStatus}"><c:param name="status" value="${selectedStatus}"/></c:if></c:url>
                                <a href="${numberPageUrl}" class="page-link-btn ${i == currentPage ? 'active' : ''}">
                                    ${i}
                                </a>
                            </c:forEach>

                            <c:if test="${currentPage < totalPages}">
                                <c:url var="nextPageUrl" value="/quan-ly-nhan-vien/view"><c:param name="page" value="${currentPage + 1}"/><c:param name="pageSize" value="${pageSize}"/><c:if test="${not empty keyword}"><c:param name="q" value="${keyword}"/></c:if><c:if test="${not empty selectedRoleId}"><c:param name="roleId" value="${selectedRoleId}"/></c:if><c:if test="${not empty selectedStatus}"><c:param name="status" value="${selectedStatus}"/></c:if></c:url>
                                <a href="${nextPageUrl}" class="page-link-btn">
                                    Sau <i class='bx bx-chevron-right'></i>
                                </a>
                            </c:if>
                        </div>
                    </div>
                </div>
            </section>

            <!-- THANH FOOTER CỐ ĐỊNH (TÁCH RIÊNG DÙNG CHUNG) -->
            <jsp:include page="/layout/footer.jsp" />
        </main>
    </div>
</body>
</html>
