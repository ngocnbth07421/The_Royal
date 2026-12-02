# The_Royal
> Link draw.io: https://app.diagrams.net/#G1KdQ7YlyVGIFZSQktqhMxKOMm-s7f-Yqj#%7B%22pageId%22%3A%22ogO7tvfcbi842MFMhqg6%22%7D  
> Link project color: https://coolors.co/eeeeee-222831-6d9886-f2e7d5  
> Link logo: https://res.cloudinary.com/ho5im5em/image/upload/v1794413797/Logo_ky8f5y.png
> Sử dụng JDK 17

## VNPay Sandbox

1. Copy `src/main/resources/vnpay.properties.example` thành `src/main/resources/vnpay.properties`.
2. Đặt `VNPAY_HASH_SECRET` trong Environment Variables của Tomcat (không ghi secret vào resource vì file này được đóng gói vào WAR).
3. Nếu chạy ở môi trường khác, cập nhật `VNPAY_RETURN_URL` theo địa chỉ HTTPS của ứng dụng.
4. Đăng ký URL `/vnpay/ipn` trong cấu hình merchant để nhận IPN. VNPAY không thể gọi `localhost`; khi kiểm thử IPN cần dùng URL HTTPS public (ví dụ tunnel). Return URL được kiểm tra chữ ký và ghi nhận kết quả để vẫn xem được kết quả ở môi trường local.

Chỉ dùng cấu hình này để kiểm thử Sandbox. Không commit Secret Key; nếu key đã chia sẻ ra ngoài máy local, hãy thay key trước khi tiếp tục kiểm thử.

## Đồng bộ dữ liệu Supabase

SQL Server vẫn là database chính; có thể bật bản sao dữ liệu một chiều sang Supabase bằng ba biến môi trường của Tomcat. Hướng dẫn cấu hình và kiểm tra nằm trong [SUPABASE_SYNC.md](SUPABASE_SYNC.md).


