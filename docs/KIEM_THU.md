# Kiểm thử và trình tự demo để viết báo cáo

Mục tiêu là chứng minh các hành vi trong [NGHIEP_VU.md](NGHIEP_VU.md), gồm cả trường hợp hợp lệ và trường hợp bị từ chối. Người viết báo cáo cần phân biệt **kết quả mong đợi** trong bảng với **kết quả đã chạy** trong biên bản và ảnh.

## 1. Môi trường và dữ liệu gốc

- Java 21, Tomcat 9, MySQL Connector/J 8.4.0; cấu hình database đã kiểm tra là MariaDB 10.11.
- Địa chỉ thông thường: `http://localhost:8081/QuanLyNhapHoc/`; thay cổng theo máy.
- Tài khoản: admin/Admin123!, nhanvien/Staff123!, hocsinh–sinhvien–nguoilam cùng mật khẩu Student123!.
- SQL mới nhập có 5 tài khoản, 17 khóa, 3 hồ sơ, 0 đề nghị, 3 dòng lịch sử gửi hồ sơ. Tệp đính kèm của các hồ sơ mẫu để trống.
- Hồ sơ #1: học sinh Lan, Tiếng Anh lớp 9, lịch 2/4/6, học phí gốc 2.400.000 đ.
- Hồ sơ #2: sinh viên Minh, IELTS nền tảng, lịch gốc 2/4/6, mong muốn 2/6, học phí gốc 6.000.000 đ.
- Hồ sơ #3: người đi làm An, TOEIC 450+, lịch 3/5/7, học phí gốc 3.200.000 đ.

Các số thứ tự trên áp dụng cho database **vừa nhập SQL**. Sau khi đã thao tác, chọn hồ sơ theo người học/khóa hoặc ghi lại ID mới. Không xóa database đang sử dụng để chạy lại demo; nên dùng một database thử riêng và file db.local.properties của bản chạy thử.

## 2. Danh sách trường hợp cần kiểm tra

| Mã | Tiền điều kiện và thao tác | Kết quả mong đợi |
|---|---|---|
| T01 | Chưa đăng nhập; mở danh sách khóa, lọc tên/chương trình | Xem được khóa đang tuyển sinh; bộ lọc trả kết quả phù hợp |
| T02 | Đăng nhập sai username/password | Lỗi trên form; chưa có phiên đăng nhập hợp lệ |
| T03 | Tạo tài khoản hợp lệ; thử gửi kèm role ADMIN ngoài giao diện | Tạo được tài khoản; role thực tế luôn APPLICANT |
| T04 | Tạo tài khoản trùng tên; mật khẩu xác nhận không khớp | Báo lỗi tương ứng; không tạo tài khoản mới |
| T05 | Login lần lượt admin, nhân viên, người đăng ký | Đến danh sách đúng vai trò; hiện tên và chức năng phù hợp |
| T06 | Khách chọn một khóa rồi đăng nhập người đăng ký | Quay lại form của đúng khóa vừa chọn |
| T07 | Người học gửi hồ sơ hợp lệ, không có tệp | Tạo PENDING, lưu điều kiện khóa gốc và lịch sử |
| T08 | Chọn Người đi làm, để trường/lớp rỗng | Trường/lớp được ẩn trên form; backend chấp nhận và lưu rỗng |
| T09 | Chọn Học sinh/Sinh viên, thiếu trường/lớp; ngày sinh tương lai; điện thoại sai | Bị từ chối; dữ liệu hợp lệ đã nhập được giữ lại trên form khi có thể |
| T10 | Cùng user gửi lần hai cùng khóa trong khi hồ sơ trước chưa hủy | Bị chặn trùng; không tạo thêm hồ sơ |
| T11 | Chủ hồ sơ hủy PENDING/NEEDS_INFO có lý do rồi đăng ký lại khóa đó | Hủy có lịch sử; có thể tạo hồ sơ mới |
| T12 | Nhân viên yêu cầu bổ sung PENDING; chủ hồ sơ sửa/gửi lại | PENDING → NEEDS_INFO → PENDING, có lịch sử hai bước |
| T13 | Nhân viên chuyển chờ xác nhận hồ sơ thường rồi ghi người học đồng ý | WAITING_CONFIRMATION → APPROVED; áp dụng lịch/học phí gốc |
| T14 | Hồ sơ chọn ít ngày hơn lịch gốc; thử chuyển thẳng chờ xác nhận | Bị chặn; giao diện hướng dẫn chuyển đề nghị |
| T15 | Nhân viên chuyển đề nghị giảm học phí/học ít buổi | Tạo special_requests PENDING; hồ sơ WAITING_ADMIN |
| T16 | Nhân viên thử quyết định đề nghị hoặc gửi fee tự đặt; thử duyệt khi WAITING_ADMIN | Không có quyền đặt phí/duyệt đề nghị; không bỏ qua bước admin |
| T17 | Admin chấp thuận đề nghị với lịch hợp lệ và phí thấp hơn gốc | Đề nghị APPROVED; hồ sơ WAITING_CONFIRMATION, chưa duyệt nhập học |
| T18 | Admin nhập phí cao hơn gốc, phí không hợp lệ hoặc ngày ngoài lịch gốc | Bị từ chối; đề nghị chưa đổi kết quả |
| T19 | Sau T17, nhân viên ghi nhận đồng ý và duyệt | Hồ sơ APPROVED; dùng phí/ngày admin đã duyệt; tham số fee gửi thêm không đổi được phí |
| T20 | Admin từ chối đề nghị có lý do | Đề nghị REJECTED; hồ sơ WAITING_CONFIRMATION, về lịch/học phí gốc |
| T21 | Sau T20, người học không đồng ý; nhân viên hủy có lý do | Hồ sơ CANCELLED; dữ liệu/đề nghị/lịch sử vẫn còn |
| T22 | Sau T20 ở một hồ sơ khác, người học đồng ý điều kiện gốc | Nhân viên duyệt được; hồ sơ APPROVED với phí/lịch gốc |
| T23 | Khi chờ xác nhận, nhân viên chuyển lại đề nghị theo nguyện vọng mới | Tạo một lần đề nghị mới, quay WAITING_ADMIN; các lần cũ còn trong DB/lịch sử |
| T24 | Lọc hồ sơ theo từ khóa, khóa, trạng thái; từ khóa không tồn tại | Danh sách đúng điều kiện hoặc thông báo chưa có hồ sơ phù hợp |
| T25 | Người đăng ký khác thử mở ID hồ sơ và URL download của chủ khác | Bị chặn; không lộ dữ liệu/tệp; nhân viên/admin được xem theo quyền |
| T26 | Gửi PDF/PNG/JPG hợp lệ, tải tệp bằng chủ hồ sơ | Lưu được; download đúng định dạng dưới dạng attachment |
| T27 | Tệp giả đuôi PDF hoặc lớn hơn 5 MB | Bị từ chối; không tạo hồ sơ/tệp sử dụng được |
| T28 | Bổ sung hồ sơ: lần đầu không chọn tệp mới, lần sau thay tệp hợp lệ | Không chọn thì giữ tệp cũ; thay thành công thì tệp mới tải được và tệp cũ được dọn |
| T29 | Admin thêm/sửa/đóng khóa; nhân viên thử quản lý khóa | Admin làm được; nhân viên bị chặn; khóa đóng không nhận hồ sơ mới |
| T30 | Đã mở form đăng ký; admin đổi phí/lịch/ngày khai giảng rồi người học gửi form cũ | Báo khóa đã thay đổi; không âm thầm chấp nhận điều kiện mới |
| T31 | Admin sửa khóa sau khi đã có hồ sơ | Tên/phí/lịch/ngày khai giảng gốc trong hồ sơ cũ vẫn giữ |
| T32 | Admin tạo STAFF rồi khóa; nhân viên đang đăng nhập tiếp tục gửi request | Tạo đúng role STAFF; tài khoản khóa không login hoặc dùng tiếp phiên cũ |
| T33 | Admin thử khóa chính mình | Bị chặn |
| T34 | Hai form cùng version; xử lý một form trước rồi gửi form cũ | Form cũ bị từ chối do version thay đổi; không ghi đè kết quả mới |
| T35 | Hồ sơ APPROVED/CANCELLED; cố gửi thao tác xử lý tiếp | Bị chặn; hai trạng thái cuối không bị ghi đè |
| T36 | Gửi POST thiếu/sai CSRF; mở trực tiếp JSP trong WEB-INF; nhập ghi chú có thẻ script | POST bị chặn, JSP trực tiếp 404, ghi chú hiển thị như text đã escape |
| T37 | Màn hình desktop và 390px; chọn người đi làm, lọc rỗng | Form dùng được, không tràn toàn trang; bảng có thể cuộn ngang trong khung |
| T38 | Clone/giải nén project, compile Java, import SQL mới; thử có/không có cấu hình local | Compile/import được; ưu tiên cấu hình local nếu có, dùng cấu hình mẫu nếu không có |

T36 là các kiểm tra chức năng phòng vệ cụ thể, không đại diện cho một cuộc kiểm thử xâm nhập hoàn chỉnh. T34 kiểm tra biểu mẫu cũ; không phải đo tải đồng thời nhiều người dùng.

Kết quả chạy và ảnh liên quan được ghi tại [MINH_CHUNG.json](MINH_CHUNG.json) và [danh mục ảnh](screenshots/README.md). Không tự đổi các trường hợp chưa chạy thành “Đạt”; đọc nguồn bằng chứng của từng nhóm kiểm tra.

## 3. Trình tự demo dễ thực hiện

### A. Đăng ký và gửi hồ sơ

1. Mở Khóa học, chọn khóa đang mở; đăng nhập hoặc tạo tài khoản mới.
2. Điền đủ thông tin. Chụp form trước khi gửi nếu cần minh họa đầu vào; không để lộ mật khẩu thật.
3. Gửi hồ sơ, ghi lại ID. Chụp thông báo và trạng thái Chờ kiểm tra, rồi mở Hồ sơ của tôi.
4. Tệp là tùy chọn. Dùng một tệp minh họa PDF/PNG/JPG; không tải dữ liệu cá nhân thật.

### B. Hồ sơ thường, đồng ý nhập học

1. Đăng nhập nhanvien, mở hồ sơ #1 trên database mẫu mới.
2. Nếu muốn minh họa bổ sung: mở “Yêu cầu người đăng ký bổ sung”, nhập yêu cầu, gửi. Đăng xuất, login hocsinh, mở hồ sơ, bấm Bổ sung thông tin và gửi lại. Quay về nhân viên.
3. Khi hồ sơ đủ thông tin và không có nguyện vọng cần xét riêng, bấm “Đủ thông tin, chuyển chờ xác nhận”.
4. Ghi nhận việc người học đồng ý điều kiện gốc, bấm “Xác nhận đồng ý và duyệt hồ sơ”. Chụp trạng thái, phí/lịch và lịch sử.

### C. Đề nghị được chấp thuận

1. Login nhanvien, mở hồ sơ #2 (IELTS, muốn học thứ 2 và 6).
2. Trong “Chuyển đề nghị về học phí / lịch học”, ghi rõ nguyện vọng và chọn thứ 2, 6 → Chuyển quản trị viên.
3. Login admin → Xét duyệt đề nghị → mở hồ sơ đó. Chọn chấp thuận, phí ví dụ 4.000.000 đ, ngày 2 và 6, nhập ý kiến → Lưu.
4. Chụp kết quả: đề nghị đã chấp thuận nhưng hồ sơ vẫn Chờ xác nhận.
5. Login nhanvien, ghi nội dung người học đồng ý, duyệt hồ sơ. Chụp Đã duyệt và phí/lịch áp dụng.

### D. Đề nghị bị từ chối, người học không tiếp tục

1. Login nhanvien, mở hồ sơ #3. Chuyển một đề nghị giảm học phí/học thứ 3, 7 có lý do.
2. Admin từ chối kèm lý do. Chụp Chờ xác nhận, phí gốc 3.200.000 đ, lịch gốc thứ 3/5/7.
3. Nhân viên ghi người học không đồng ý điều kiện gốc và hủy hồ sơ. Chụp Đã hủy và lịch sử.
4. Nếu cần minh họa trường hợp vẫn đồng ý sau từ chối, tạo hồ sơ khác và làm lại bước 1–2 rồi xác nhận đồng ý thay vì hủy.

### E. Quản trị và phân quyền

1. Login admin, mở Quản lý khóa học và Quản lý tài khoản; tạo một tài khoản STAFF minh họa.
2. Mở trình duyệt/cửa sổ riêng cho tài khoản STAFF đó; giữ phiên đăng nhập.
3. Admin khóa tài khoản. Cửa sổ STAFF tải lại danh sách → bị đưa về login.
4. Khi quay về dữ liệu cần dùng tiếp, admin mở khóa tài khoản nếu cần. Không dùng admin chính cho thử nghiệm khóa bản thân.

## 4. Cách ghi kết quả trong báo cáo

Mỗi ca chọn trình bày nên có: mã ca, mục tiêu, vai trò, tiền điều kiện, dữ liệu nhập, các bước, kết quả mong đợi, kết quả thực tế và ảnh minh chứng. Ví dụ ca quan trọng T20 cần ảnh cho thấy đồng thời đề nghị bị từ chối, hồ sơ vẫn chờ xác nhận và học phí/lịch gốc.

Ảnh trong project có đánh số, chú thích và dữ liệu minh họa. Nếu nhóm sửa giao diện/nghiệp vụ, chụp lại ca bị ảnh hưởng. Khi chốt báo cáo, ghi mã commit từ `git rev-parse HEAD`; tại thời điểm bổ sung tài liệu project chưa được init Git nên biên bản dùng mã băm nội dung nguồn thay cho commit.

## 5. Đối chiếu dữ liệu khi cần

Các câu lệnh dưới đây chỉ đọc; thay ID bằng hồ sơ đang demo:

```sql
SELECT id, status, version, original_fee, original_days
FROM applications WHERE id = 2;

SELECT id, application_id, status, requested_days,
       approved_fee, approved_days, decision_note
FROM special_requests WHERE application_id = 2 ORDER BY id;

SELECT action, note, actor_id, created_at
FROM application_history WHERE application_id = 2 ORDER BY id;
```

Màn hình chi tiết hiển thị đề nghị gần nhất; các lần đề nghị trước vẫn tồn tại trong special_requests và lịch sử xử lý. Báo cáo nên mô tả đúng cách lưu này.
