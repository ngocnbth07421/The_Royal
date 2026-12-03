# The_Royal
> Link draw.io: https://app.diagrams.net/#G1KdQ7YlyVGIFZSQktqhMxKOMm-s7f-Yqj#%7B%22pageId%22%3A%22ogO7tvfcbi842MFMhqg6%22%7D  
> Link project color: https://coolors.co/eeeeee-222831-6d9886-f2e7d5  
> Link logo: https://res.cloudinary.com/ho5im5em/image/upload/v1794413797/Logo_ky8f5y.png

## Ghi chú đặc tả API admin (chưa triển khai trong source hiện tại)

Các endpoint `/admin/*` được mô tả bên dưới là đặc tả/định hướng cũ, không phải chức năng đã có trong ZIP hiện tại. Source hiện có các Servlet JSP tại `/dat-phong`, `/tien-nghi`, `/loai-phong`, `/ma-giam-gia` và `/thanh-toan`; chưa tìm thấy `AdminAuthorizationFilter` hay module đăng nhập để bảo vệ các đường dẫn quản trị.

### Đăng nhập và quyền truy cập

Mọi đường dẫn `/admin/*` đều qua `AdminAuthorizationFilter`. Sau khi đăng nhập, phần xác thực của dự án cần lưu hai thuộc tính vào `HttpSession`:

- `idNhanVien`: khóa `nhan_vien.id_nhan_vien` của nhân viên đang đăng nhập.
- `maVaiTro`: mã vai trò `ADMIN` hoặc `QUAN_LY`.

Repo hiện chưa có chức năng đăng nhập, nên các API sẽ trả `401` cho đến khi module đăng nhập đặt các thuộc tính này vào session. Không gửi các giá trị này từ form người dùng.

### Tiện nghi

- `GET /admin/api/tien-nghi`: danh sách tiện nghi, số lượng và số phòng đang được gán.
- `GET /admin/api/tien-nghi/phong/{roomId}`: tiện nghi của một phòng.
- `POST /admin/api/tien-nghi`, `application/x-www-form-urlencoded`:
  - `action=create`, `name`, `quantity`
  - `action=update`, `id`, `name`, `quantity`
  - `action=delete`, `id`
  - `action=assign`, `roomId`, `amenityId`
  - `action=unassign`, `roomId`, `amenityId`

Không xóa tiện nghi khi tiện nghi đó còn được gán vào phòng; cần gỡ các liên kết trước.

### Đặt phòng

- `GET /admin/api/dat-phong?keyword=...&status=...`: tìm theo mã đặt phòng, tên hoặc số điện thoại khách; tối đa 200 kết quả mới nhất.
- `GET /admin/api/dat-phong/{id}`: thông tin đặt phòng và các phòng trong đơn.
- `GET /admin/api/dat-phong/phong-trong?ngayNhan=2026-12-01&ngayTra=2026-12-03&soNguoiLon=2&soTreEmDuoi6=0&soTreEmTu6=0`: phòng còn trống trong khoảng ngày.
- `POST /admin/api/dat-phong`, `application/x-www-form-urlencoded`: `customerId`, `roomId`, `ngayNhan`, `ngayTra`, `soNguoiLon`, `soTreEmDuoi6`, `soTreEmTu6`.
- `POST /admin/api/dat-phong/{id}/huy`: `soTienHoan` và `lyDo`.

Ngày được tính theo khoảng `[ngày nhận, ngày trả)`, phù hợp trigger chống trùng trong SQL. Đơn mới ở trạng thái `CHO_COC`; giá phòng được tính theo `loai_phong.gia_moi_dem × số đêm`, chưa áp dụng mã giảm giá, phí dịch vụ hoặc VAT. Hủy chỉ áp dụng cho đơn `CHO_COC` hoặc `DA_XAC_NHAN`, cập nhật chi tiết thành `DA_HUY` và ghi `lich_su_dat_phong`. Số tiền hoàn được lưu vào lịch sử; nếu hoàn toàn bộ tiền đã thanh toán thành công thì các khoản thanh toán chuyển sang `DA_HOAN`. Việc chuyển tiền thực tế không nằm trong API này.

## Ba module quan tri bo sung: Loai phong, Ma giam gia, Thanh toan

Ba module duoi day duoc bo sung truc tiep vao project theo stack hien tai: Java 17, Jakarta Servlet 6 (Tomcat 10.1), Hibernate 5.6 Jakarta, SQL Server va JSP/JSTL. Cac trang dung chung `layout/header.jspf`, `layout/footer.jspf`, `main.css` va `royal-jsp.css`, nen giu cung sidebar, mau sac, font va bo cuc The Royal.

### 1. Quan ly loai phong — `/loai-phong`
- Danh sach: tim theo ten loai phong/ma hang phong; hien thi hang phong, loai giuong, gia moi dem va so phong dang su dung.
- Them/sua: chon `hang_phong` va `loai_giuong`, nhap ten, gia va mo ta.
- Rang buoc: ten bat buoc, toi da 150 ky tu; gia moi dem phai la so nguyen VNĐ lon hon 0; mo ta toi da 4000 ky tu; moi cap `(id_hang_phong,id_loai_giuong)` chi duoc co mot loai phong.
- Xoa: khong cho xoa neu bang `phong` van con phong tham chieu loai phong do.

### 2. Quan ly ma giam gia — `/ma-giam-gia`
- Danh sach: ma, loai giam, gia tri, khoang hieu luc, luot da dung va trang thai.
- Them/sua: `PHAN_TRAM` hoac `SO_TIEN`; trang thai `HOAT_DONG`/`NGUNG`.
- Rang buoc: ma 3-30 ky tu (A-Z, 0-9, `_`, `-`) va khong trung; gia tri > 0; neu la phan tram thi khong duoc vuot 100; thoi diem ket thuc phai sau bat dau.
- Xoa: khong cho xoa neu da co don `dat_phong` tham chieu; trong truong hop do chuyen trang thai sang `NGUNG`.
- Dieu kien su dung: gioi han tong luot, gioi han moi khach, gia tri don toi thieu va so tien giam toi da. Khi tao don, he thong giu mot luot trong cung transaction; khi huy don, giai phong luot. Don da huy khong tinh vao han muc moi khach.

### 3. Quan ly thanh toan — `/thanh-toan`
- Danh sach: loc theo ma dat phong/ten khach va trang thai; hien thi phuong thuc, so tien va trang thai giao dich.
- Tao giao dich: chon don dat phong, phuong thuc `TIEN_MAT`/`VNPAY`/`THE`, so tien; giao dich moi o `CHO_XU_LY`. The `THE` phai thuoc dung khach hang cua don va dang hoat dong.
- Xac nhan: `CHO_XU_LY -> THANH_CONG` se cong tien vao `dat_phong.tien_thanh_toan`. Neu la `THE`, he thong tru `the_thanh_vien.so_du` trong cung transaction; thieu so du thi rollback toan bo.
- That bai: `CHO_XU_LY -> THAT_BAI`, khong thay doi so tien da thu hoac so du the.
- Hoan tien: khi huy don, he thong tao yeu cau trong bang `hoan_tien` voi trang thai `CHO_HOAN`, dua tren tien thuc te da thu va chinh sach 48h/24h. Nhan vien chi chuyen sang `DA_HOAN` sau khi da hoan tien thuc te; luc do he thong giam tien da thu, va neu la the thi cong lai so du. `THAT_BAI` khong thay doi so du/tien da thu.
- So tien thanh toan phai la so nguyen VNĐ lon hon 0 va khong vuot so tien con phai tra tai thoi diem tao giao dich.

### Cau truc code
- `controller/LoaiPhongServlet.java`, `MaGiamGiaServlet.java`, `ThanhToanServlet.java`: tiep nhan GET/POST, doc tham so, chuyen trang va nap du lieu cho JSP.
- `service/QuanLyDanhMucService.java`: chua validate nghiep vu va thao tac SQL. Cac thao tac ghi dung `TransactionHelper` de commit/rollback theo tung nghiep vu.
- `WEB-INF/views/{loai-phong,ma-giam-gia,thanh-toan}/`: danh sach va form JSP.
- `WEB-INF/views/layout/header.jspf`: cac muc sidebar da duoc tro den URL chay that.
- `css/royal-jsp.css`: bo sung style form va badge trang thai, su dung cac bien mau The Royal da co.

### Migration va kiem thu cac luong giao dich
- Database moi: chay `database/the_royal_sqlserver.sql` (bang `hoan_tien` da co san).
- Database cu: chay `database/bo_sung_dieu_kien_ma_giam_gia.sql` truoc (neu chua them cac cot han muc), sau do chay `database/bo_sung_hoan_tien_va_logic_giao_dich.sql` de tao bang lich su hoan tien va dong bo bo dem luot ma dang duoc giu. Script nay can chay sau khi bang `thanh_toan` va `ma_giam_gia` da ton tai.
- `src/test/java/service/DatPhongServiceTest.java` kiem thu tu dong cac moc chinh sach hoan tien 48h/24h. `src/test/resources/kiem_thu_tich_hop_7_luong.md` la checklist kiem thu can chay tren SQL Server test rieng.
- Xac nhan `DA_HOAN` tren giao dien chi ghi nhan viec nhan vien da hoan tien that tai quay/cong thanh toan; project khong ket noi truc tiep ngan hang/VNPay.

Can dam bao database `THE_ROYAL` da duoc tao va ket noi trong `HibernateConfig` dung thong tin may cua ban.


## Cấu hình chạy an toàn (bổ sung)

Ứng dụng không còn chứa tài khoản/mật khẩu SQL Server cố định trong mã nguồn. Trước khi chạy, cấu hình các biến môi trường trong Run Configuration của IntelliJ:

- `DB_URL`: URL SQL Server (mặc định localhost:1433, database THE_ROYAL).
- `DB_USER`: tài khoản SQL Server dành riêng cho ứng dụng.
- `DB_PASSWORD`: mật khẩu tài khoản trên.
- `HIBERNATE_SHOW_SQL`: `true` khi cần debug SQL, mặc định `false`.

Có thể tham khảo `.env.example`; không commit mật khẩu thật. Không khuyến nghị dùng tài khoản `sa` cho ứng dụng triển khai. Chạy script SQL trước khi khởi động; Hibernate không tự tạo hoặc tự sửa schema.

## Các chốt chặn kỹ thuật đã cập nhật

- Bỏ hai class rỗng `KhachLuuTruChiTiet` và `LichSuDoiPhong` khỏi danh sách entity Hibernate; chỉ đăng ký entity đã có mapping.
- Sinh mã đặt phòng khóa bảng `dat_phong` trong transaction để tránh hai yêu cầu đồng thời cùng lấy một mã kế tiếp; UNIQUE vẫn là lớp bảo vệ cuối. Cách khóa này ưu tiên tính đúng dữ liệu, có thể giảm thông lượng khi nhiều người đặt cùng lúc.
- Khi tạo thanh toán, số tiền còn được phép tạo đã trừ cả giao dịch `CHO_XU_LY`, tránh tạo nhiều giao dịch chờ có tổng vượt số tiền còn phải trả.

## Giới hạn còn lại cần hoàn thiện trước khi triển khai thật

- Repo hiện chưa có module đăng nhập/phân quyền hoàn chỉnh; không được xem các trang quản trị là đã được bảo vệ chỉ vì README cũ mô tả `AdminAuthorizationFilter`. Cần tích hợp filter với module đăng nhập thực tế và kiểm tra quyền tại server.
- VNPAY chưa được tích hợp API/callback/chữ ký; trạng thái giao dịch vẫn là thao tác nội bộ. Không sử dụng như thanh toán online thật.
- Chưa có module `hoa_don` và `hoa_don_chi_tiet` trong source/schema hiện tại.
- Cần chạy kiểm thử tích hợp trên SQL Server test và Tomcat 10.1; không thể xác nhận hoàn toàn bằng kiểm thử đơn vị.


Xem `BAO_CAO_RA_SOAT_VA_SUA.md` để biết các thay đổi trong lượt rà soát, cách cập nhật database và các phần vẫn chưa được triển khai/kiểm thử.


## Bổ sung bảo mật, hóa đơn và hạng thành viên (03/12/2026)

### 1. Cập nhật database

- Database mới: chạy `database/the_royal_sqlserver.sql` (đã bao gồm các bảng tài khoản nhân viên, hóa đơn và yêu cầu hạng thành viên).
- Database đã tồn tại: chạy `database/bo_sung_hoan_thien_dang_nhap_hoa_don_thanh_vien.sql`.
- Chạy thêm các migration trước đó nếu database chưa có điều kiện mã giảm giá, hoàn tiền hoặc index: `bo_sung_dieu_kien_ma_giam_gia.sql`, `bo_sung_hoan_tien_va_logic_giao_dich.sql`, `bo_sung_index_hieu_nang.sql`. Không chạy migration cũ nếu các bảng/cột đã có mà script không có kiểm tra tồn tại.

### 2. Tạo tài khoản đăng nhập đầu tiên

Không có mật khẩu mặc định trong source hoặc SQL seed. Sau khi chạy migration, cấu hình `DB_URL`, `DB_USER`, `DB_PASSWORD` cho ứng dụng. Trong IntelliJ tạo Run Configuration kiểu **Application**:

- Main class: `util.TaoTaiKhoanNhanVien`
- Program arguments: `NV001 ten_dang_nhap` (đổi theo mã nhân viên và username muốn cấp). Khi chạy, chương trình sẽ mở hộp thoại nhập mật khẩu (hoặc hỏi trong console); mật khẩu tối thiểu 10 ký tự.
- Environment variables: dùng cùng `DB_URL`, `DB_USER`, `DB_PASSWORD` như cấu hình Tomcat.

Chạy class một lần để tạo tài khoản cho nhân viên có mã `NV001` (hoặc mã nhân viên đang hoạt động khác). Sau đó đăng nhập tại `/login`. Không commit mật khẩu hoặc file `.env` lên Git.

### 3. Quyền truy cập

- `ADMIN`, `QUAN_LY`: toàn quyền các route quản trị hiện có.
- `LE_TAN`: đặt phòng, loại phòng, tiện nghi, mã giảm giá, thanh toán, hóa đơn, thành viên.
- `KE_TOAN`: thanh toán, hóa đơn và hạng thành viên.
- `BUONG_PHONG` và vai trò khác: hiện không có route quản trị được cấp trong module này.
- Phiên đăng nhập hết hạn sau 30 phút không hoạt động. Tài khoản bị khóa 15 phút sau 5 lần đăng nhập sai liên tiếp.

### 4. CSRF

Các form POST của ứng dụng phải gửi `_csrf` bằng token trong session. `SecurityFilter` từ chối POST thiếu/sai token. Khi thêm form POST mới, phải thêm hidden input này.

### 5. Hóa đơn

- Mỗi đơn đặt phòng chỉ có tối đa một hóa đơn (UNIQUE `id_dat_phong`).
- Chỉ phát hành khi đơn ở trạng thái `DA_TRA_PHONG`.
- Chi tiết hóa đơn lưu snapshot tiền phòng, giảm giá, phí dịch vụ và VAT; không đọc lại giá loại phòng hiện tại.
- Số đã thanh toán được đồng bộ theo tiền thực thu trừ các khoản hoàn đã xác nhận.

### 6. Hạng thành viên

Điều kiện được xét hạng là **đồng thời** đạt `so_dem_toi_thieu` và `tong_chi_tieu_toi_thieu` của `hang_thanh_vien`. Số đêm chỉ tính đơn `DA_TRA_PHONG`; chi tiêu lấy giao dịch thành công/đã hoàn trừ số tiền hoàn đã xác nhận. Nhân viên gửi yêu cầu, nhân viên có quyền xác nhận mới tạo thẻ hoặc nâng hạng.

### 7. Giới hạn tích hợp thanh toán

VNPAY hiện chưa có merchant credentials, payment URL, chữ ký và IPN/callback. Vì vậy lựa chọn VNPAY bị vô hiệu hóa ở giao diện và Service từ chối tạo giao dịch VNPAY. Chỉ bật lại sau khi tích hợp và kiểm thử callback có xác minh chữ ký, chống callback lặp và đối soát trạng thái.


## Bổ sung 5 nghiệp vụ theo yêu cầu nhóm (không chỉnh module đăng nhập)

Phạm vi cập nhật lần này là hóa đơn, thanh toán/hoàn tiền, mã giảm giá, xét hạng thành viên và loại phòng. Các file `AuthServlet.java`, `AuthService.java`, `SecurityFilter.java`, `PasswordUtil.java`, `TaoTaiKhoanNhanVien.java`, các JSP đăng nhập và cấu hình session/CSRF được giữ nguyên; không tạo thêm luồng đăng nhập mới.

- `database/bo_sung_5_phan_nghiep_vu.sql`: migration riêng cho 5 nghiệp vụ, không tạo bảng `tai_khoan_nhan_vien`. Chạy trên database cũ sau khi đã có các bảng nền `nhan_vien`, `khach_hang`, `dat_phong`, `thanh_toan`, `ma_giam_gia`, `hang_thanh_vien`, `loai_phong`.
- Giao dịch: mỗi đơn chỉ có một giao dịch `CHO_XU_LY` tại một thời điểm; xử lý xong mới được tạo giao dịch tiếp theo. VNPAY vẫn bị khóa cho đến khi tích hợp callback/chữ ký thật.
- Hoàn tiền: hỗ trợ nhiều lần hoàn một phần trên cùng giao dịch; tổng yêu cầu chờ + đã hoàn không được vượt số tiền giao dịch. Chỉ đánh dấu `DA_HOAN` sau khi nhân viên đã hoàn tiền thật.
- Hạng thành viên: số chi tiêu được tổng hợp độc lập giữa tiền thu và tiền hoàn để tránh nhân bản tổng tiền khi một giao dịch có nhiều dòng hoàn; điều kiện nâng hạng cần đồng thời đạt số đêm và tổng chi tiêu, nhân viên xác nhận mới cập nhật thẻ.
- Hóa đơn: danh sách, tìm kiếm, lọc, chi tiết, in từ trình duyệt và phát hành từ danh sách đơn đã trả phòng chưa có hóa đơn; chi tiết hóa đơn là snapshot không phụ thuộc giá phòng cập nhật về sau.
- Loại phòng: kiểm tra giá dương, tên không trùng và cặp hạng phòng/loại giường không trùng; không xóa khi còn phòng tham chiếu.

Checklist kiểm thử: `KIEM_THU_5_PHAN_NGHIEP_VU.md`.
