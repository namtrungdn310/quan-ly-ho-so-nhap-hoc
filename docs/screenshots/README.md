# Ảnh minh chứng thao tác

Chụp ngày **01/12/2026**, trực tiếp từ ứng dụng chạy bằng Tomcat 9 và database thử riêng. Ảnh là giao diện thật, không dựng lại hoặc vẽ mô phỏng. Dữ liệu cá nhân và ghi nhận liên hệ trong ảnh đều là minh họa.

Các ảnh được chụp tuần tự từ database vừa nhập SQL: ban đầu 5 tài khoản, 17 khóa, 3 hồ sơ; trong quá trình chụp đã tạo thêm tài khoản/hồ sơ minh họa và xử lý các hồ sơ mẫu. Vì vậy số lượng và trạng thái trong ảnh về sau khác dữ liệu mới nhập ban đầu. Database bài nhóm `ql_nhaphoc` không bị thao tác bởi luồng chụp.

Tài khoản `minhhoa_baocao` và `nv_minhhoa` chỉ được tạo trong database chụp ảnh, không có sẵn trong database.sql. Khi tái hiện, tự tạo tài khoản minh họa tương đương theo [trình tự demo](../KIEM_THU.md).

Ảnh 11 chụp riêng vùng form xét duyệt; các ảnh khác chụp trang đầy đủ, có ảnh dài để giữ cả trạng thái, dữ liệu và lịch sử. Khi đưa vào báo cáo có thể tách theo vùng nội dung nhưng giữ đủ ID hồ sơ, trạng thái và dữ liệu liên quan để giải thích kết quả. Ảnh 20 dùng viewport 390px, còn lại 1365px.

Mã băm phiên bản nguồn chạy: `3275fd08df15dfb61782ca171308e5f7aba96024d82f213107f19388a1d67199`.

Chi tiết SHA-256 từng ảnh và các ca kiểm thử liên quan nằm trong [MINH_CHUNG.json](../MINH_CHUNG.json). Chưa có mã commit tại thời điểm chụp; khi nhóm push và chốt báo cáo, bổ sung mã commit tương ứng. Nếu đổi code/giao diện, chụp lại ảnh bị ảnh hưởng.

## Danh mục theo thứ tự thao tác

| Ảnh | Nội dung | Ca kiểm thử | Cách sử dụng / kết quả cần chỉ ra |
|---|---|---|---|
| [01 – Lọc khóa học công khai](01-khoa-hoc.png) | Lọc khóa học công khai | T01 | Khách chưa đăng nhập lọc chương trình IELTS; hiện khóa, ngày khai giảng, lịch và học phí. |
| [02 – Đăng nhập không hợp lệ](02-login-sai.png) | Đăng nhập không hợp lệ | T02 | Form hiển thị thông báo; chưa có phiên người dùng hợp lệ. |
| [03 – Tạo tài khoản người đăng ký](03-dang-ky.png) | Tạo tài khoản người đăng ký | T03 | Thông tin minh họa; người đăng ký không có ô chọn role. Mật khẩu được che trên giao diện. |
| [04 – Điền hồ sơ nhập học](04-form-ho-so.png) | Điền hồ sơ nhập học | T07 | Form gồm thông tin người học, liên hệ, ngày học và tệp tùy chọn. |
| [05 – Gửi hồ sơ thành công](05-ho-so-moi.png) | Gửi hồ sơ thành công | T07 | Hồ sơ #4 ở Chờ kiểm tra; phí/lịch gốc và lịch sử gửi đã được lưu. |
| [06 – Danh sách hồ sơ của nhân viên](06-danh-sach-nhan-vien.png) | Danh sách hồ sơ của nhân viên | T05, T24 | Nhân viên thấy cả hồ sơ mẫu và hồ sơ #4 vừa gửi, có bộ lọc và liên kết chi tiết. |
| [07 – Yêu cầu bổ sung hồ sơ](07-can-bo-sung.png) | Yêu cầu bổ sung hồ sơ | T12 | Hồ sơ #1 chuyển Cần bổ sung; nội dung yêu cầu hiển thị và được ghi vào lịch sử. |
| [08 – Chủ hồ sơ bổ sung thông tin](08-form-bo-sung.png) | Chủ hồ sơ bổ sung thông tin | T12 | Học sinh sửa hồ sơ #1 theo yêu cầu; điều kiện khóa học gốc vẫn giữ. |
| [09 – Duyệt hồ sơ theo điều kiện gốc](09-duyet-ho-so-thuong.png) | Duyệt hồ sơ theo điều kiện gốc | T13 | Hồ sơ #1 Đã duyệt, học phí 2.400.000 đ; lịch sử có bổ sung và xác nhận. |
| [10 – Chuyển đề nghị đặc biệt](10-chuyen-de-nghi.png) | Chuyển đề nghị đặc biệt | T15 | Hồ sơ #2 Chờ quản trị viên; đề nghị gần nhất đang chờ xét duyệt. |
| [11 – Admin quyết định học phí và ngày học](11-form-admin-duyet.png) | Admin quyết định học phí và ngày học | T17 | Phần form xét duyệt của hồ sơ #2, với phí 4.000.000 đ và thứ 2/6; ảnh chụp riêng vùng thao tác. |
| [12 – Đề nghị được chấp thuận, hồ sơ chờ xác nhận](12-chap-thuan-cho-xac-nhan.png) | Đề nghị được chấp thuận, hồ sơ chờ xác nhận | T17 | Đã có phí/lịch được duyệt nhưng hồ sơ #2 chưa duyệt nhập học. |
| [13 – Duyệt hồ sơ sau chấp thuận đề nghị](13-duyet-ho-so-dac-biet.png) | Duyệt hồ sơ sau chấp thuận đề nghị | T19 | Hồ sơ #2 Đã duyệt với học phí áp dụng 4.000.000 đ, lịch thứ 2 và 6. |
| [14 – Từ chối đề nghị, giữ hồ sơ chờ xác nhận](14-tu-choi-de-nghi.png) | Từ chối đề nghị, giữ hồ sơ chờ xác nhận | T20 | Hồ sơ #3 vẫn Chờ xác nhận; phí 3.200.000 đ và lịch thứ 3/5/7 theo điều kiện gốc. |
| [15 – Hủy hồ sơ sau khi người học không đồng ý](15-huy-ho-so.png) | Hủy hồ sơ sau khi người học không đồng ý | T21 | Hồ sơ #3 Đã hủy; lịch sử giữ cả đề nghị, quyết định và lý do hủy. |
| [16 – Quản lý khóa học](16-quan-ly-khoa-hoc.png) | Quản lý khóa học | T29 | Admin lọc khóa IELTS; có chức năng thêm/sửa và trạng thái tuyển sinh. Ảnh này minh họa màn hình, kết quả ghi khóa nằm trong kiểm thử tự động. |
| [17 – Danh sách tài khoản theo vai trò](17-quan-ly-tai-khoan.png) | Danh sách tài khoản theo vai trò | T32, T33 | Admin xem tài khoản và khóa/mở khóa; tài khoản admin hiện tại không có nút tự khóa. |
| [18 – Chặn truy cập hồ sơ của người khác](18-chan-xem-ho-so-khac.png) | Chặn truy cập hồ sơ của người khác | T25 | Tài khoản minhhoa_baocao thử mở hồ sơ #1 của hocsinh và bị từ chối. |
| [19 – Lọc hồ sơ không có kết quả](19-tim-kiem-rong.png) | Lọc hồ sơ không có kết quả | T24 | Không có kết quả phù hợp; bảng vẫn có khung và thông báo rõ ràng. |
| [20 – Form trên màn hình hẹp](20-form-mobile.png) | Form trên màn hình hẹp | T08, T37 | Rộng 390px; form một cột, Người đi làm không phải nhập trường/lớp. |
| [21 – Admin tạo tài khoản nhân viên](21-tao-nhan-vien.png) | Admin tạo tài khoản nhân viên | T32 | Tài khoản STAFF được tạo bởi admin; mật khẩu trên form được che. |
| [22 – Tài khoản bị khóa không dùng được phiên cũ](22-khoa-phien-cu.png) | Tài khoản bị khóa không dùng được phiên cũ | T32 | Nhân viên minh họa tải lại khi đã bị admin khóa: được đưa về login và nhận thông báo. |

## Những bộ ảnh nên đi cùng nhau

- 03–05: tạo tài khoản, nhập và gửi hồ sơ.
- 07–09: yêu cầu bổ sung, người học sửa, nhân viên duyệt hồ sơ thường.
- 10–13: chuyển đề nghị, admin quyết định, chờ xác nhận, nhân viên duyệt nhập học.
- 14–15: từ chối đề nghị rồi hủy hồ sơ sau khi người học không đồng ý. Ảnh 14 cần được giải thích rõ là hồ sơ chưa bị hủy.
- 17, 21–22: quản trị tài khoản, tạo nhân viên và chặn phiên đã bị khóa.
- 02, 18–19: đăng nhập sai, thiếu quyền truy cập và kết quả tìm rỗng.

Ảnh màn hình quản lý khóa/tài khoản minh họa giao diện; kết quả thêm/sửa/khóa và các kiểm tra ngoài giao diện còn được đối chiếu bằng biên bản kiểm thử. Không dùng ảnh màn hình danh sách để khẳng định đã kiểm thử toàn bộ nghiệp vụ ghi dữ liệu.
