# Checklist kiểm thử tích hợp 7 luồng The_Royal

Các ca dưới đây cần chạy trên SQL Server test riêng, không chạy trực tiếp trên dữ liệu thật.

1. **Mã giảm giá khi hủy đơn**
   - Tạo mã có hạn mức 1, tạo đơn sử dụng mã: `so_luot_da_dung` tăng lên 1.
   - Hủy đơn: `so_luot_da_dung` giảm về 0; khách có thể sử dụng mã cho đơn mới.
   - Hủy lại cùng đơn: bị chặn do đơn đã hủy, không giảm lượt lần thứ hai.
2. **Hạn mức mỗi khách**
   - Một khách tạo đơn đang hoạt động với mã giới hạn 1 lần: đơn tiếp theo bị từ chối.
   - Hủy đơn đầu: lần dùng lại được phép.
   - Đơn đã trả phòng vẫn được tính là đã sử dụng.
3. **Thanh toán bằng thẻ thành viên**
   - Thẻ không thuộc khách của đơn: từ chối.
   - Thẻ bị khóa: từ chối.
   - Số dư không đủ khi xác nhận: transaction rollback, giao dịch vẫn `CHO_XU_LY`, số dư và tiền đã thanh toán không đổi.
   - Số dư đủ: xác nhận thành công, ví bị trừ đúng một lần.
4. **Hoàn tiền khi hủy**
   - Chỉ tính các giao dịch `THANH_CONG`, không tính `CHO_XU_LY`/`THAT_BAI`.
   - Hủy trước 48 giờ: tạo yêu cầu hoàn 100% số tiền đã thu.
   - Hủy 24-48 giờ: tạo yêu cầu hoàn 50%.
   - Hủy dưới 24 giờ: không tạo khoản hoàn.
   - Đơn khách sạn hủy: tạo yêu cầu hoàn 100%.
5. **Trạng thái phòng**
   - Tìm phòng nhận hôm nay: chỉ phòng `SAN_SANG` được trả về.
   - Phòng `DANG_O`, `CAN_DON`, `BAO_TRI`: không được trả về cho nhận hôm nay.
   - Ngày nhận tương lai: `BAO_TRI` và `CAN_DON` vẫn bị loại; lịch trùng phòng vẫn được kiểm tra.
6. **Lịch sử hoàn tiền**
   - Hủy đơn tạo bản ghi `CHO_HOAN`, không tự động đánh dấu đã hoàn.
   - Xác nhận `DA_HOAN` giảm tiền đã thu đúng số tiền hoàn; với phương thức `THE`, cộng lại số dư thẻ.
   - Bấm xử lý lại một bản ghi đã `DA_HOAN`: bị từ chối, không cộng/trừ lần hai.
   - `THAT_BAI` không thay đổi số tiền đã thu hoặc số dư ví; có thể xử lý lại sau khi hoàn thực tế.
7. **Kiểm thử xuyên suốt**
   - Đặt phòng → tạo thanh toán → xác nhận thành công → hủy đơn → tạo yêu cầu hoàn → xác nhận đã hoàn.
   - Kiểm tra sau từng bước: trạng thái đơn, chi tiết phòng, lượt mã giảm giá, số dư thẻ, tổng đã thanh toán, giao dịch thanh toán và lịch sử hoàn tiền.

Lưu ý: test tự động hiện kiểm thử chính sách tỷ lệ hoàn tiền. Các ca tích hợp còn lại cần SQL Server và dữ liệu test; checklist này không có nghĩa là đã chạy thành công.
