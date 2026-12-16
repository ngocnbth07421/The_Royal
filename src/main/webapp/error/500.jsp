<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" session="false" import="util.HomeRoute" %>
<%
    String homePath = HomeRoute.forSession(request.getSession(false));
    Object failedUri = request.getAttribute("jakarta.servlet.error.request_uri");
    boolean homeFailed = (request.getContextPath() + homePath).equals(failedUri)
            || (request.getContextPath() + homePath + "/").equals(failedUri);
    String returnPath = homeFailed ? "/index.jsp" : homePath;
%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Lỗi hệ thống | The Royal Hotel</title>
    <style>
        :root { color-scheme: light; font-family: "DM Sans", Arial, sans-serif; color: #24312b; background: #f1f3f1; }
        * { box-sizing: border-box; }
        body { min-height: 100vh; margin: 0; display: grid; place-items: center; padding: 24px; }
        main { width: min(100%, 560px); padding: 42px 38px; border: 1px solid #dce5df; border-radius: 20px; background: #fff; box-shadow: 0 18px 48px rgba(27, 50, 37, .1); text-align: center; }
        .brand { margin: 0 0 26px; color: #557c56; font-size: 12px; font-weight: 800; letter-spacing: .2em; }
        .code { display: inline-grid; width: 76px; height: 76px; place-items: center; border-radius: 22px; background: #fff2e8; color: #a65b00; font-size: 25px; font-weight: 800; }
        h1 { margin: 20px 0 10px; color: #23352b; font-family: Georgia, serif; font-size: clamp(24px, 5vw, 32px); }
        p { margin: 0 auto 26px; max-width: 420px; color: #68766e; font-size: 15px; line-height: 1.7; }
        .actions { display: flex; flex-wrap: wrap; justify-content: center; gap: 10px; }
        a { display: inline-flex; min-height: 46px; align-items: center; justify-content: center; padding: 0 22px; border-radius: 10px; background: #557c56; color: #fff; font-weight: 700; text-decoration: none; transition: background .18s ease, transform .18s ease; }
        a:hover { background: #426743; transform: translateY(-1px); }
        a.secondary { background: #edf1ed; color: #34543a; }
        @media (max-width: 480px) { main { padding: 34px 22px; } }
    </style>
</head>
<body>
<main>
    <div class="brand">THE ROYAL HOTEL</div>
    <div class="code" aria-hidden="true">${empty requestScope['jakarta.servlet.error.status_code'] ? 500 : requestScope['jakarta.servlet.error.status_code']}</div>
    <h1>Không thể mở trang</h1>
    <p>Trang có thể không còn tồn tại hoặc hệ thống chưa thể xử lý yêu cầu. Vui lòng quay về để tiếp tục.</p>
    <div class="actions">
        <a href="${pageContext.request.contextPath}<%= returnPath %>"><%= homeFailed ? "Về trang đăng nhập" : "Về trang chủ" %></a>
        <% if (!homeFailed) { %>
        <a class="secondary" href="${pageContext.request.contextPath}/index.jsp">Đăng nhập</a>
        <% } %>
    </div>
</main>
</body>
</html>
