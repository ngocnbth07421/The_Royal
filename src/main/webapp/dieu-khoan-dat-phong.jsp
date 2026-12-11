<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<% request.setCharacterEncoding("UTF-8"); %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Quy định và điều khoản đặt phòng | The Royal Hotel</title>
    <style>
        * { box-sizing:border-box; }
        body { margin:0; background:#f1f2f0; color:#26352e; font:16px/1.7 "Segoe UI",Tahoma,Arial,sans-serif; }
        .site-header { display:flex; align-items:center; justify-content:space-between; gap:16px; padding:14px max(24px,calc((100vw - 1120px)/2)); background:#fff; border-bottom:1px solid #dce4de; }
        .brand { display:inline-flex; align-items:center; gap:12px; color:#173a2f; text-decoration:none; }
        .brand img { width:48px; height:48px; object-fit:contain; }
        .brand b,.brand small { display:block; }
        .brand b { font-size:19px; letter-spacing:.12em; line-height:1.2; }
        .brand small { margin-top:3px; color:#718077; font-size:10px; letter-spacing:.2em; }
        .terms-page { width:min(100% - 32px,900px); margin:36px auto; }
        .terms-card { overflow:hidden; border:1px solid #dce4de; border-radius:18px; background:#fff; box-shadow:0 12px 36px #20352812; }
        .terms-header { padding:28px 34px 22px; border-bottom:1px solid #e4e9e5; background:#f8faf8; }
        .eyebrow { color:#53806e; font-size:12px; font-weight:700; letter-spacing:.16em; text-transform:uppercase; }
        h1 { margin:8px 0 4px; color:#172d25; font-family:"Segoe UI",Tahoma,Arial,sans-serif; font-size:clamp(27px,4vw,36px); font-weight:650; line-height:1.25; }
        .terms-header p { margin:0; color:#68776e; }
        .terms-content { padding:24px 34px 30px; }
        ol { margin:0; padding-left:23px; }
        li { margin:0 0 14px; padding-left:4px; }
        li:last-child { margin-bottom:0; }
        strong { color:#244a3b; }
        .back-link { display:inline-flex; margin-top:24px; padding:10px 16px; border:1px solid #d6e1da; border-radius:9px; color:#386b57; font-weight:700; text-decoration:none; }
        .back-link:hover { background:#f3f7f4; }
        @media(max-width:600px) { .site-header { padding:12px 16px; } .terms-page { margin:16px auto; } .terms-header,.terms-content { padding:22px 20px; } }
    </style>
</head>
<body>
<% String ctx = request.getContextPath(); %>
<header class="site-header">
    <a class="brand" href="<%= ctx %>/khach-hang">
        <img src="<%= ctx %>/assets/logo-royal.png" alt="Logo The Royal Hotel">
        <span><b>THE ROYAL</b><small>HOTEL &amp; RESORT</small></span>
    </a>
</header>
<main class="terms-page">
    <article class="terms-card">
        <header class="terms-header">
            <span class="eyebrow">The Royal Hotel</span>
            <h1>Quy định và điều khoản đặt phòng</h1>
            <p>Vui lòng đọc các thông tin dưới đây trước khi gửi yêu cầu đặt phòng.</p>
        </header>
        <div class="terms-content">
            <ol>
                <li><strong>Thông tin đặt phòng:</strong> Khách đặt phòng chịu trách nhiệm cung cấp chính xác thông tin liên hệ, ngày lưu trú, số khách và thông tin giấy tờ của từng khách.</li>
                <li><strong>Độ tuổi và giấy tờ:</strong> Mỗi đơn phải có ít nhất một khách đủ 18 tuổi vào ngày nhận phòng. Khách từ đủ 14 tuổi phải kê khai CCCD; khách dưới 14 tuổi có thể chọn “Không có”. Nếu chọn loại “Khác”, cần ghi rõ tên giấy tờ và số giấy tờ.</li>
                <li><strong>Giờ lưu trú:</strong> Nhận phòng tiêu chuẩn từ 14:00 và trả phòng trước 12:00. Nhận hoặc trả ngoài khung giờ có thể phát sinh phụ thu theo chính sách của khách sạn.</li>
                <li><strong>Trẻ em và sức chứa:</strong> Người từ đủ 12 tuổi được tính là người lớn. Trẻ dưới 6 tuổi ở chung giường miễn phí; trẻ 6–11 tuổi phụ thu 150.000 ₫/trẻ/đêm. Mỗi phòng nhận tối đa 2 trẻ dưới 12 tuổi và phải tuân thủ sức chứa của phòng.</li>
                <li><strong>Đặt cọc và xác nhận:</strong> Tiền cọc bằng 30% tiền phòng, cần thanh toán đủ trong vòng 30 phút từ khi tạo đơn. Sau khi đủ cọc, đơn ở trạng thái chờ xác nhận và phòng được giữ chỗ; đơn chỉ chuyển sang đã xác nhận sau khi lễ tân, quản lý hoặc admin kiểm tra thông tin.</li>
                <li><strong>Hủy đơn và hoàn tiền:</strong> Nếu khách hủy trước giờ nhận phòng từ 48 giờ trở lên, hoàn 100% khoản đã thu; từ 24 đến dưới 48 giờ, hoàn 50%; dưới 24 giờ, không hoàn. Nếu khách sạn hủy đơn, hoàn 100% khoản đã thu.</li>
                <li><strong>Giá và dịch vụ:</strong> Giá cuối cùng căn cứ vào xác nhận đặt phòng và các dịch vụ khách thực tế sử dụng. Mã giảm giá chỉ áp dụng theo phạm vi, điều kiện và thời hạn của mã.</li>
            </ol>
            <a class="back-link" id="back-to-booking" href="<%= ctx %>/khach-hang">← Quay lại đặt phòng</a>
        </div>
    </article>
</main>
<script>
    (function () {
        const backLink = document.getElementById('back-to-booking');
        try {
            const source = document.referrer ? new URL(document.referrer) : null;
            if (source && source.origin === window.location.origin && !/dieu-khoan-dat-phong\.jsp$/i.test(source.pathname)) {
                backLink.href = source.href;
            }
        } catch (ignored) { /* Keep the hotel home page as a safe fallback. */ }
    }());
</script>
</body>
</html>
