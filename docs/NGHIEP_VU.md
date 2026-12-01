# Nghiệp vụ và phân quyền

Tài liệu mô tả hành vi đã có trong mã nguồn. Đây là đầu vào để nhóm viết báo cáo; các yêu cầu mới hoặc ý tưởng phát triển cần trình bày riêng với chức năng đã triển khai.

## 1. Mục tiêu, đối tượng và phạm vi

Ứng dụng giúp Trung tâm Ngoại ngữ tiếp nhận hồ sơ đăng ký khóa học, yêu cầu bổ sung, xử lý nguyện vọng về lịch/học phí và ghi lại kết quả xác nhận nhập học.

Người học gồm học sinh, sinh viên và người đi làm. Chương trình tiếng Anh gồm phổ thông lớp 1–12; luyện thi học sinh giỏi thành phố lớp 9; luyện thi chuyên Anh Lê Quý Đôn Đà Nẵng; học sinh giỏi thành phố lớp 12; IELTS; TOEIC. SQL mẫu có 17 khóa, học phí và lịch chỉ để minh họa.

Phạm vi hiện tại không bao gồm thu tiền, thanh toán trực tuyến, phân lớp giảng dạy, điểm danh, quản lý điểm hay gửi email/SMS. Nhân viên tự liên hệ người học rồi ghi nhận kết quả trong hồ sơ. Ứng dụng chưa xác minh email/điện thoại hoặc kiểm tra đầu vào theo trình độ; nhãn đối tượng của khóa dùng để giới thiệu khóa học.

## 2. Tác nhân và quyền hạn

| Chức năng | Khách chưa đăng nhập | Người đăng ký `APPLICANT` | Nhân viên `STAFF` | Quản trị viên `ADMIN` |
|---|---|---|---|---|
| Xem, tìm khóa đang tuyển sinh | Có | Có | Có | Có |
| Tự đăng ký tài khoản | Có, luôn là APPLICANT | Form ẩn khi đã đăng nhập | Form ẩn khi đã đăng nhập | Form ẩn khi đã đăng nhập |
| Gửi hồ sơ nhập học | Đăng nhập trước | Có | Không | Không |
| Xem/lọc hồ sơ | Không | Hồ sơ của mình | Toàn bộ | Toàn bộ |
| Xem chi tiết, lịch sử, tải tệp | Không | Hồ sơ của mình | Toàn bộ | Toàn bộ |
| Bổ sung hồ sơ | Không | Hồ sơ của mình đang NEEDS_INFO | Không | Không |
| Tự hủy đăng ký | Không | Hồ sơ của mình đang PENDING hoặc NEEDS_INFO | Không | Không |
| Kiểm tra, yêu cầu bổ sung, chuyển đề nghị | Không | Không | Theo trạng thái | Theo trạng thái |
| Ghi nhận xác nhận, duyệt/hủy hồ sơ | Không | Không | Theo trạng thái | Theo trạng thái |
| Quyết định đề nghị và học phí/ngày được duyệt | Không | Không | Không | Có |
| Thêm/sửa khóa, mở/đóng tuyển sinh | Không | Không | Không | Có |
| Xem tài khoản, tạo nhân viên, khóa/mở khóa | Không | Không | Không | Có |

Admin được thực hiện nghiệp vụ của nhân viên, nhưng vẫn không dùng vai trò ADMIN để gửi hồ sơ như người đăng ký. Không có chức năng trên giao diện để tự nâng quyền, tạo admin mới, sửa vai trò, sửa thông tin tài khoản hoặc xóa tài khoản. Admin mẫu được tạo trong SQL. Admin không thể khóa chính tài khoản đang đăng nhập.

Khóa tài khoản khiến đăng nhập mới bị từ chối và phiên cũ bị chặn ở yêu cầu tiếp theo. Dữ liệu/hồ sơ trước đó vẫn được giữ lại.

## 3. Dữ liệu người đăng ký cung cấp

**Tạo tài khoản:** tên đăng nhập, mật khẩu, nhập lại mật khẩu, họ và tên đệm, tên, email và số điện thoại. Người dùng không chọn role.

**Gửi hồ sơ:** khóa học, họ và tên đệm, tên, ngày sinh, đối tượng, trường/lớp nếu đang đi học, số điện thoại và email liên hệ, ngày mong muốn học, ghi chú/nguyện vọng, tệp tùy chọn. Số điện thoại liên hệ có thể là số của phụ huynh.

| Quy tắc | Hành vi hiện tại |
|---|---|
| Tên đăng nhập | 4–40 ký tự chữ Latin, số, `.`, `_`, `-`; duy nhất và phân biệt hoa/thường |
| Mật khẩu | 8–72 ký tự khi tạo; nhập lại phải khớp; DB lưu giá trị băm |
| Họ/tên | Bắt buộc; họ và tên đệm tối đa 80 ký tự, tên tối đa 40 |
| Ngày sinh | Từ 01/01/1900, phải trước ngày hiện tại |
| Trường và lớp | Bắt buộc với Học sinh/Sinh viên; không bắt buộc và được lưu rỗng với Người đi làm |
| Điện thoại | 8–15 chữ số, có thể bắt đầu bằng `+`; khoảng trắng được bỏ |
| Email | Có kiểm tra dạng cơ bản; chưa xác minh quyền sở hữu |
| Ghi chú/lý do | Tối đa 2.000 ký tự |
| Ngày mong muốn | Ít nhất một ngày, phải thuộc lịch gốc của khóa |
| Tệp | Không bắt buộc; PDF/JPG/PNG; tối đa 5.242.880 byte (giao diện ghi 5 MB) |

Nhân viên đọc ghi chú để nhận biết yêu cầu giảm học phí. Hệ thống không tự suy diễn yêu cầu giảm tiền từ nội dung văn bản. Riêng việc chọn ngày khác lịch gốc được kiểm tra bằng dữ liệu ngày học và buộc chuyển đề nghị.

## 4. Sáu trạng thái hồ sơ

| Mã lưu DB | Hiển thị | Ý nghĩa |
|---|---|---|
| PENDING | Chờ kiểm tra | Hồ sơ mới gửi hoặc vừa bổ sung |
| NEEDS_INFO | Cần bổ sung | Nhân viên đã ghi rõ thông tin cần bổ sung |
| WAITING_ADMIN | Chờ quản trị viên | Có đề nghị đặc biệt đang chờ xét |
| WAITING_CONFIRMATION | Chờ xác nhận | Đã có phương án lịch/học phí để nhân viên liên hệ lại |
| APPROVED | Đã duyệt | Nhân viên đã ghi nhận đồng ý và duyệt nhập học |
| CANCELLED | Đã hủy | Đã hủy có lý do; dữ liệu vẫn tồn tại |

```mermaid
stateDiagram-v2
    [*] --> PENDING: Người đăng ký gửi hồ sơ
    PENDING --> NEEDS_INFO: Nhân viên yêu cầu bổ sung
    NEEDS_INFO --> PENDING: Chủ hồ sơ gửi lại
    PENDING --> WAITING_CONFIRMATION: Đủ thông tin, theo lịch gốc
    PENDING --> WAITING_ADMIN: Chuyển đề nghị đặc biệt
    WAITING_ADMIN --> WAITING_CONFIRMATION: Admin chấp thuận hoặc từ chối đề nghị
    WAITING_CONFIRMATION --> WAITING_ADMIN: Người học đổi nguyện vọng, chuyển xét lại
    WAITING_CONFIRMATION --> APPROVED: Ghi nhận đồng ý và duyệt hồ sơ
    PENDING --> CANCELLED: Chủ hồ sơ hoặc nhân viên hủy
    NEEDS_INFO --> CANCELLED: Chủ hồ sơ hoặc nhân viên hủy
    WAITING_CONFIRMATION --> CANCELLED: Nhân viên ghi lý do hủy
    APPROVED --> [*]
    CANCELLED --> [*]
```

Không có thao tác hủy khi đang WAITING_ADMIN; phải hoàn tất đề nghị trước. Hai trạng thái cuối APPROVED/CANCELLED không được sửa tiếp bằng các thao tác hiện có.

## 5. Ba trạng thái đề nghị đặc biệt

| Mã | Ý nghĩa |
|---|---|
| PENDING | Nhân viên đã chuyển, admin chưa quyết định |
| APPROVED | Admin đã chấp thuận kèm lịch và học phí |
| REJECTED | Admin đã từ chối kèm lý do |

Đây là trạng thái của **bản ghi special_requests**, độc lập với applications.status. Một hồ sơ có thể có nhiều lần đề nghị. Mỗi lần xét lại tạo bản ghi mới, không ghi đè lịch sử lần trước; phương án đang áp dụng lấy theo đề nghị gần nhất.

## 6. Các ca sử dụng chính

| Mã | Tác nhân | Tiền điều kiện | Thao tác và kết quả |
|---|---|---|---|
| UC01 | Khách | Chưa đăng nhập | Tạo tài khoản hợp lệ → APPLICANT; đăng nhập bằng tài khoản mới |
| UC02 | Các vai trò | Tài khoản hoạt động | Đăng nhập → danh sách hồ sơ phù hợp vai trò; đăng xuất → kết thúc session |
| UC03 | Người đăng ký | Khóa mở, chưa có hồ sơ chưa hủy cùng khóa | Chọn khóa → điền thông tin → gửi → PENDING và tạo lịch sử |
| UC04 | Chủ hồ sơ/nhân viên/admin | Đúng quyền truy cập | Tìm/lọc → xem chi tiết, trạng thái, nguyện vọng, tệp và lịch sử |
| UC05 | Nhân viên và chủ hồ sơ | PENDING | Nhân viên yêu cầu bổ sung có nội dung → NEEDS_INFO → chủ hồ sơ sửa/gửi lại → PENDING |
| UC06 | Nhân viên | PENDING, không có nguyện vọng cần xét riêng | Kiểm tra → chuyển WAITING_CONFIRMATION → liên hệ, ghi nhận đồng ý → APPROVED |
| UC07 | Nhân viên và admin | PENDING hoặc WAITING_CONFIRMATION | Nhân viên nhập đề nghị/ngày → WAITING_ADMIN; admin quyết định → WAITING_CONFIRMATION |
| UC08 | Nhân viên | WAITING_CONFIRMATION | Người học không đồng ý → ghi lý do → CANCELLED |
| UC09 | Chủ hồ sơ | Hồ sơ của mình, PENDING/NEEDS_INFO | Nhập lý do hủy → CANCELLED; có thể gửi hồ sơ mới cùng khóa |
| UC10 | Admin | Đã đăng nhập | Tạo/sửa khóa, mở/đóng tuyển sinh; thông tin gốc của hồ sơ cũ vẫn giữ |
| UC11 | Admin | Đã đăng nhập | Tạo tài khoản STAFF; khóa/mở khóa tài khoản khác |

### Luồng đề nghị giảm học phí hoặc học ít buổi

1. Ví dụ lịch gốc thứ 2, 4, 6; người học chọn thứ 2, 6 và ghi nguyện vọng giảm tiền.
2. Nhân viên kiểm tra, nhập lý do và ngày đề nghị, chuyển admin.
3. Admin chấp thuận: nhập ngày thuộc lịch gốc, học phí nguyên đồng từ 0 đến học phí gốc, cùng ý kiến xét duyệt. Học phí do admin quyết định; không tính tự động theo tỷ lệ buổi học.
4. Hoặc admin từ chối: nhập lý do; hệ thống áp dụng lịch và học phí gốc. Hồ sơ chưa bị hủy.
5. Cả hai kết quả đều đưa hồ sơ về WAITING_CONFIRMATION. Nhân viên liên hệ người học.
6. Đồng ý: ghi nội dung xác nhận rồi duyệt hồ sơ. Không đồng ý: nhân viên hủy hồ sơ có lý do.
7. Nếu đổi nguyện vọng và cần xét lại: nhân viên chuyển đề nghị mới thay vì tự sửa học phí đã duyệt.

## 7. Quy tắc lưu trữ cần giải thích trong báo cáo

- Một user có thể đăng ký nhiều khóa. Với cùng một course_id, chỉ được có một hồ sơ chưa CANCELLED; hồ sơ APPROVED cũng chiếm điều kiện này.
- Hủy là đổi trạng thái và thêm lịch sử; không xóa vật lý hồ sơ, đề nghị hoặc tài khoản.
- Hồ sơ lưu thông tin cá nhân riêng và bản sao tên khóa, học phí, thứ/giờ học, ngày khai giảng tại thời điểm gửi. Thay đổi khóa học về sau không sửa bản sao này.
- Ngày đề nghị và ngày admin duyệt đều phải thuộc lịch gốc đã lưu trong hồ sơ.
- Tệp lưu ngoài web root; tải qua Servlet để kiểm tra chủ sở hữu/nhân viên/admin.
- Kiểm tra phiên bản hồ sơ và transaction ngăn một cửa sổ cũ ghi đè kết quả xử lý mới.

Đối chiếu triển khai: [AdmissionBO.java](../src/model/bo/AdmissionBO.java), [UserBO.java](../src/model/bo/UserBO.java), [CourseBO.java](../src/model/bo/CourseBO.java), [AdmissionDAO.java](../src/model/dao/AdmissionDAO.java).
