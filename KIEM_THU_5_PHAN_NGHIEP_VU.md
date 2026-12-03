# Kiểm thử 5 phần nghiệp vụ sau khi cập nhật

## 1. Hóa đơn
- Chỉ đơn `DA_TRA_PHONG` chưa có hóa đơn xuất hiện trong danh sách phát hành.
- Phát hành một lần thành công; phát hành lại cùng đơn phải bị từ chối.
- Tìm kiếm theo mã hóa đơn, mã đặt phòng, tên khách; lọc theo 3 trạng thái.
- Chi tiết có tiền phòng, giảm giá (dòng âm), phí dịch vụ, VAT; tổng dòng phải bằng tổng đơn.
- Sau khi thu thêm/hoàn tiền, số đã thanh toán và trạng thái hóa đơn phải đồng bộ.

## 2. Thanh toán và hoàn tiền
- Không cho thanh toán đơn đã hủy; số tiền phải >0, nguyên VNĐ, không vượt số còn phải thu.
- Nếu đã có giao dịch `CHO_XU_LY`, tạo giao dịch mới cho cùng đơn phải bị chặn.
- Chỉ giao dịch `CHO_XU_LY` được chuyển sang `THANH_CONG` hoặc `THAT_BAI`; xác nhận lặp không cộng tiền lần hai.
- Với `THE`, xác nhận thành công mới trừ số dư; thiếu số dư thì rollback cả giao dịch.
- Hoàn tiền phải >0 và tổng các yêu cầu `CHO_HOAN` + `DA_HOAN` không vượt tiền giao dịch.
- Chỉ chuyển `DA_HOAN` sau khi đã hoàn tiền thực tế; kiểm tra số dư thẻ được cộng lại đúng một lần.

## 3. Mã giảm giá
- Phần trăm nằm trong (0,100]; số tiền giảm >0.
- Ngoài thời gian hiệu lực hoặc trạng thái `NGUNG` thì không dùng được.
- Đơn dưới giá trị tối thiểu bị từ chối; số tiền giảm bị chặn bởi `giam_toi_da` và không vượt tiền phòng.
- Hết hạn mức tổng hoặc khách đã đạt hạn mức cá nhân thì không dùng được.
- Hủy đơn giải phóng lượt đã giữ; đơn còn hiệu lực giữ lượt.

## 4. Hạng thành viên
- Thiếu một trong hai điều kiện số đêm/tổng chi tiêu thì không được gửi yêu cầu.
- Tổng chi tiêu = giao dịch thu thành công - khoản hoàn đã xác nhận; yêu cầu hoàn đang chờ không được trừ.
- Nhân viên gửi yêu cầu; nhân viên xác nhận mới cấp/nâng thẻ; từ chối không đổi hạng.
- Xác nhận lặp hoặc xác nhận yêu cầu đã xử lý phải bị từ chối.

## 5. Loại phòng
- Thêm/sửa với giá <=0 hoặc thiếu hạng/loại giường phải bị từ chối.
- Không cho trùng tên hoặc trùng cặp hạng phòng + loại giường.
- Không xóa loại phòng đang được phòng sử dụng.
- Tìm kiếm theo tên hoặc mã hạng; kiểm tra danh sách và form sửa.

> Ghi chú: VNPay chưa được mở thanh toán thật trong module này. Chức năng hiện chặn xác nhận thành công thủ công đối với VNPAY để tránh ghi nhận giao dịch giả.
