# Báo cáo rà soát và chỉnh sửa tổng thể The_Royal

Ngày chỉnh sửa: 03/12/2026

## 1. Đã bổ sung trong lượt sửa này

### Đăng nhập và phân quyền
- Thêm `AuthServlet` cho `/login` và `/logout`.
- Thêm `tai_khoan_nhan_vien`, không seed mật khẩu mặc định.
- Mật khẩu được băm PBKDF2-HMAC-SHA256 (salt riêng, 210.000 vòng lặp).
- Thêm `TaoTaiKhoanNhanVien` để cấp tài khoản cho nhân viên đang hoạt động.
- Thêm `SecurityFilter`: yêu cầu đăng nhập với các route quản trị, giới hạn quyền theo `ma_vai_tro`, phiên hết hạn sau 30 phút, khóa đăng nhập 15 phút sau 5 lần sai.
- Phân quyền: ADMIN/QUAN_LY toàn quyền; LE_TAN vận hành các route lễ tân; KE_TOAN truy cập thanh toán/hóa đơn/thành viên.

### CSRF và HTTP hardening
- Thêm CSRF token theo session; mọi POST thiếu/sai token bị từ chối.
- Thêm token vào các form POST trong JSP và form đăng xuất.
- Thêm `X-Content-Type-Options`, `X-Frame-Options`, `Referrer-Policy` cho trang quản trị.

### Hóa đơn
- Thêm bảng `hoa_don`, `hoa_don_chi_tiet`.
- Thêm `HoaDonService`, `HoaDonServlet`, trang danh sách và chi tiết.
- Chỉ phát hành sau khi đơn ở trạng thái `DA_TRA_PHONG`.
- Mỗi đơn chỉ có một hóa đơn; chi tiết lưu snapshot tiền phòng, giảm giá, phí dịch vụ, VAT.
- Tiền đã thanh toán trên hóa đơn được đồng bộ khi giao dịch thành công hoặc hoàn tiền được xác nhận.

### Hạng thành viên
- Thêm bảng `yeu_cau_hang_thanh_vien` và màn hình quản lý.
- Điều kiện xét hạng kết hợp đồng thời số đêm đã trả phòng và tổng chi tiêu thực thu sau hoàn tiền.
- Chuẩn hóa tên cột ngưỡng tiền thành `tong_chi_tieu_toi_thieu`; migration database cũ sao chép dữ liệu từ cột legacy `muc_nap_toi_thieu`.
- Nhân viên gửi yêu cầu; nhân viên xác nhận mới tạo thẻ hoặc nâng hạng.
- Có thể gửi yêu cầu nâng tiếp hạng sau khi yêu cầu trước đã được duyệt nếu khách đạt ngưỡng cao hơn.

### VNPAY
- Chưa có merchant credentials và callback thực tế, nên đã vô hiệu hóa lựa chọn VNPAY và chặn Service tạo giao dịch VNPAY. Đây là biện pháp tránh ghi nhận giao dịch giả, không phải tích hợp VNPAY hoàn chỉnh.

## 2. Các chỉnh sửa từ lượt trước vẫn giữ
- Chuyển cấu hình SQL Server sang biến môi trường.
- Bỏ hai class rỗng khỏi Hibernate mapping.
- Khóa đơn khi tạo giao dịch và trừ giao dịch `CHO_XU_LY` khi tính số tiền có thể tạo.
- Chống trùng mã đặt phòng ở transaction.
- Bổ sung index truy vấn và validate đầu vào.

## 3. Cách cập nhật database
- Database mới: chạy `database/the_royal_sqlserver.sql`.
- Database đã tồn tại: chạy `database/bo_sung_hoan_thien_dang_nhap_hoa_don_thanh_vien.sql`.
- Chạy các migration cũ nếu database chưa có phần tương ứng: điều kiện mã giảm giá, hoàn tiền, index.

## 4. Cấp tài khoản đầu tiên
Không có mật khẩu mặc định. Cấu hình `DB_URL`, `DB_USER`, `DB_PASSWORD`, sau đó chạy class `util.TaoTaiKhoanNhanVien` trong IntelliJ với Program arguments:

`NV001 ten_dang_nhap MatKhauManh!2026`

Thay bằng mã nhân viên, username và mật khẩu do nhóm tự chọn; mật khẩu tối thiểu 10 ký tự. Sau đó truy cập `/login`.

## 5. Các giới hạn còn lại / cần kiểm thử trên máy dự án
- VNPAY thật chưa tích hợp; chỉ TIEN_MAT và THE có thể tạo giao dịch nội bộ.
- Hoàn tiền với ngân hàng/cổng thanh toán vẫn cần nhân viên thực hiện bên ngoài và xác nhận đối soát trong hệ thống.
- Chưa có cấu hình email/SMS, OTP hoặc quy trình tự khôi phục mật khẩu.
- Quyền hiện được gắn theo nhóm vai trò tổng quát; nếu đồ án cần phân quyền đến từng nút/nghiệp vụ cụ thể, cần chốt ma trận quyền chính thức.
- Cần kiểm tra các màn hình JSP còn lại và cập nhật thêm CSRF token nếu nhóm thêm form POST mới.
- Hóa đơn hiện là chứng từ nội bộ theo dữ liệu đặt phòng; chưa phải hóa đơn điện tử có mã cơ quan thuế.
- Quy tắc nâng hạng hiện dùng ngưỡng `so_dem_toi_thieu` và `tong_chi_tieu_toi_thieu` trong bảng `hang_thanh_vien`; nhóm cần xác nhận các ngưỡng seed phù hợp với đặc tả cuối.

## 6. Kiểm thử
- Đã rà soát tĩnh source, SQL, mapping, route, JSP và các điểm đồng bộ thanh toán/hóa đơn.
- Chưa thể xác nhận `mvn test`, WAR build hoặc deploy Tomcat/SQL Server trong môi trường chỉnh sửa vì Maven distribution/dependencies cần tải từ Maven Central nhưng môi trường không có kết nối mạng.
- Cần chạy migration trên bản sao database trước; không chạy trực tiếp trên dữ liệu thật khi chưa backup.
