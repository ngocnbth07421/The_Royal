# Phạm vi chỉnh sửa lượt này

- Giữ nguyên toàn bộ phần đăng nhập/đăng xuất, xác thực và phân quyền để thành viên phụ trách login tiếp tục quản lý.
- Không chỉnh sửa `AuthServlet`, `AuthService`, `SecurityFilter`, `PasswordUtil`, `TaoTaiKhoanNhanVien` hoặc giao diện login.
- Rà soát nghiệp vụ thanh toán, hoàn tiền, loại phòng, mã giảm giá, hóa đơn và hóa đơn chi tiết.
- Bổ sung chốt kiểm tra cuối trong luồng xác nhận hoàn tiền: tổng khoản hoàn đang chờ + đã hoàn (cộng khoản hiện tại nếu thử lại từ trạng thái thất bại) không được vượt số tiền gốc của giao dịch. Việc kiểm tra chạy trong transaction và khóa dữ liệu liên quan để hạn chế hoàn vượt khi có thao tác đồng thời.

## Kiểm thử

- Đã rà soát tĩnh phần thay đổi và đối chiếu trạng thái hoàn tiền `CHO_HOAN`, `DA_HOAN`, `THAT_BAI`.
- Chưa chạy được Maven test/build trong môi trường này vì không có lệnh `mvn` và Maven Wrapper đi kèm là script Windows `.cmd`.
- Cần chạy `mvn clean test package` trên máy IntelliJ/Maven của nhóm và kiểm thử với bản sao database trước khi triển khai.
