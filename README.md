# Quản lý hồ sơ đăng ký nhập học

Ứng dụng JSP/Servlet MVC cho Trung tâm Ngoại ngữ. Dùng Java 21, Tomcat 9 (`javax.servlet`), JDBC và MySQL/MariaDB. Giao diện HTML/CSS/JavaScript thuần, không cần Maven hoặc npm.

## Dành cho thành viên viết báo cáo

Đọc theo thứ tự:

1. [Nghiệp vụ, use case, phân quyền và trạng thái](docs/NGHIEP_VU.md).
2. [Thiết kế MVC, ERD và từ điển dữ liệu](docs/THIET_KE.md).
3. [Kịch bản kiểm thử và trình tự demo](docs/KIEM_THU.md).
4. [Ảnh minh chứng, chú thích và thứ tự sử dụng](docs/screenshots/README.md).

Tài liệu phản ánh chức năng hiện có. Bạn viết báo cáo dùng làm nguồn đối chiếu, chọn ảnh đúng trường hợp và diễn giải theo cấu trúc báo cáo nhóm. Trạng thái đề nghị và trạng thái hồ sơ là hai dữ liệu khác nhau; từ chối đề nghị không tự hủy hồ sơ.

## Mở trong môi trường đã cài

1. Trong XAMPP, Start **MySQL**. Nếu cần phpMyAdmin thì Start thêm **Apache**. Không Start Tomcat của XAMPP.
2. Trên máy đã làm bài, database `ql_nhaphoc` đã được tạo. **Máy của thành viên mới cần nhập [database.sql](database.sql) một lần** bằng phpMyAdmin hoặc MySQL. File không xóa database/bảng cũ; không nhập lại vào database đã có bảng cùng tên. Cấu hình đã kiểm tra: MariaDB 10.11, có hỗ trợ generated column và CHECK.
3. Sau khi clone/tải và giải nén mã nguồn: Eclipse → File → Import → General → Existing Projects into Workspace → chọn thư mục có file `.project` → Finish. Tên thư mục clone có thể khác; project Eclipse vẫn tên `QuanLyNhapHoc`. Để nguyên vị trí nguồn, không cần đánh dấu Copy projects into workspace.
4. Project → Properties → Targeted Runtimes → Apache Tomcat v9.0. Kiểm tra Java Build Path dùng JDK 21. Driver JDBC đã có tại `WebContent/WEB-INF/lib`.
5. Chuột phải project → Run As → Run on Server → chọn Tomcat v9.0 đã tạo, cổng HTTP **8081** → Finish.
6. Mở `http://localhost:8081/QuanLyNhapHoc/`. JSP không chạy bằng Go Live hoặc mở trực tiếp file.

Kết nối mẫu ở `src/db.properties`: `127.0.0.1:3306`, database `ql_nhaphoc`, tài khoản `root`, mật khẩu rỗng. Khi dùng cấu hình khác, tạo bản sao tại **`src/db.local.properties`**, sửa URL/tài khoản/mật khẩu trong bản sao. File local được ưu tiên và đã nằm trong `.gitignore`; không đưa thông tin kết nối riêng lên GitHub.

Ví dụ nội dung file local (thay tài khoản/mật khẩu trên máy của bạn):

```properties
url=jdbc:mysql://127.0.0.1:3306/ql_nhaphoc?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Ho_Chi_Minh
username=root
password=
```

Sau khi tạo/sửa file: Project → Clean, kiểm tra file được Eclipse chép vào `build/classes`, Publish hoặc restart server. Nếu không có file local, ứng dụng dùng cấu hình mẫu. Chưa cần chỉnh Apache httpd.conf hoặc cài lại XAMPP cho project này.

Nếu cổng 8081 trên máy bạn đang có dịch vụ khác, chọn cổng trống cho Tomcat của project và dùng URL theo cổng đó. Cổng MySQL 3306 độc lập với cổng HTTP Tomcat. Mỗi máy tự chạy server/database; địa chỉ localhost trên máy người viết code không mở được từ máy thành viên khác.

## Tài khoản minh họa

| Tên đăng nhập | Mật khẩu | Vai trò |
|---|---|---|
| admin | Admin123! | Quản trị viên |
| nhanvien | Staff123! | Nhân viên tuyển sinh |
| hocsinh | Student123! | Người đăng ký – học sinh |
| sinhvien | Student123! | Người đăng ký – sinh viên |
| nguoilam | Student123! | Người đăng ký – người đi làm |

Tất cả học phí, lịch, ngày khai giảng và thông tin cá nhân trong dữ liệu mẫu chỉ phục vụ minh họa. Có 17 khóa học và 3 hồ sơ ban đầu; chưa có đề nghị nào được xét duyệt.

## Luồng thao tác

- Người đăng ký: xem khóa học → đăng ký tài khoản/đăng nhập → gửi hồ sơ → xem trạng thái tại Hồ sơ của tôi. Bổ sung khi được yêu cầu; tự hủy khi hồ sơ đang chờ kiểm tra/cần bổ sung. Một tài khoản có thể đăng ký nhiều khóa, không được có hai hồ sơ chưa hủy cho cùng một khóa.
- Nhân viên: kiểm tra hồ sơ → yêu cầu bổ sung nếu thiếu → nếu không có đề nghị đặc biệt, chuyển Chờ xác nhận → liên hệ người học, ghi nhận đồng ý → duyệt hồ sơ.
- Có nguyện vọng giảm học phí/học ít buổi: nhân viên chuyển đề nghị → admin chấp thuận kèm học phí và ngày học, hoặc từ chối kèm lý do → hồ sơ luôn chuyển Chờ xác nhận → nhân viên liên hệ lại → đồng ý thì duyệt, không đồng ý thì hủy hồ sơ có lý do.
- Từ chối đề nghị không hủy hồ sơ. Khi bị từ chối, áp dụng học phí và lịch gốc. Học phí được admin nhập theo quyết định, không tự tính theo số buổi.
- Người học đổi nguyện vọng trong lúc chờ xác nhận: nhân viên chuyển đề nghị xét lại. Các lần xét duyệt trước vẫn được lưu.
- Admin quản lý khóa học và tài khoản nhân viên; có thể khóa/mở khóa tài khoản. Không khóa được chính tài khoản đang đăng nhập.

Hồ sơ lưu lại tên khóa, học phí, ngày khai giảng, thứ và giờ học tại thời điểm gửi. Sửa khóa học về sau không làm đổi các thông tin đã lưu của hồ sơ.

## Cấu trúc

```text
src/
  controller/          Servlet nhận yêu cầu, chuyển View; xử lý tải tệp
  model/bean/          Thực thể, thuộc tính private và get/set
  model/bo/            Kiểm tra dữ liệu, phân quyền, nghiệp vụ và chuyển trạng thái
  model/dao/           JDBC, truy vấn, transaction, khóa dữ liệu
  view/Html.java       Escape HTML, định dạng hiển thị
  db.properties        Cấu hình MySQL
WebContent/
  assets/              CSS và JavaScript thuần
  WEB-INF/views/       JSP; chỉ truy cập thông qua Servlet
  WEB-INF/lib/         MySQL Connector/J
  WEB-INF/web.xml      Cấu hình ứng dụng
database.sql
```

Mọi thao tác ghi dùng POST và token CSRF. Vai trò/tình trạng tài khoản được đọc lại từ DB; hồ sơ/tệp cá nhân chỉ chủ sở hữu hoặc nhân viên/admin được xem. Transaction và phiên bản hồ sơ tránh hai cửa sổ ghi đè trạng thái. Mật khẩu được băm PBKDF2.

## Khi đưa lên GitHub và làm việc nhóm

- Đặt gốc repository tại thư mục project có `.project`, `src`, `WebContent`, `database.sql` và README này. Đưa mã nguồn đã giải nén lên repository để xem diff và liên kết file được.
- Giữ `.project`, `.classpath`, các file `.settings` hiện có và JDBC JAR; đây là đầu vào để import project Eclipse. Không đưa cả thư mục workspace hoặc bản cài JDK/Tomcat/XAMPP lên repository.
- `.gitignore` loại `build`, `.class`, ZIP/WAR, log, Eclipse workspace, dữ liệu upload và cấu hình DB local. Ảnh minh chứng trong `docs/screenshots` được giữ vì dùng cho báo cáo.
- SQL và tài khoản công bố trong README là dữ liệu demo. Dữ liệu người học thực hoặc mật khẩu kết nối riêng không đưa vào commit.
- Sau khi code/giao diện thay đổi, cập nhật ảnh và kết quả kiểm thử liên quan. Lúc chốt báo cáo, ghi mã commit dùng để chạy/chụp ảnh; có thể tạo tag do nhóm thống nhất để nhận biết bản đó.
- Thành viên mới cần chạy thử một luồng thường và một luồng đề nghị đặc biệt trước khi viết phần kết quả. Hướng dẫn từng bước ở [KIEM_THU.md](docs/KIEM_THU.md).

Các lỗi thường gặp:

| Hiện tượng | Kiểm tra |
|---|---|
| `javax.servlet` bị lỗi đỏ | Targeted Runtimes phải có Tomcat 9 và Build Path dùng JDK 21 |
| Không tìm thấy JDBC driver | JAR có trong WEB-INF/lib; Clean và Publish lại |
| Thông báo chưa xử lý được yêu cầu | MySQL đang chạy, đã nhập SQL, cấu hình local đúng; xem Console của Tomcat |
| 404 khi chạy | Project đã Add vào server, đúng context `/QuanLyNhapHoc`, dùng `/app` hoặc URL gốc |
| Lỗi bảng đã tồn tại khi import | SQL đã được nhập; không nhập lại nếu cần giữ dữ liệu đã thao tác |
| Tải tệp cũ báo không có | Đã chuyển SQL nhưng chưa chuyển thư mục chứa tệp, hoặc VM argument nơi lưu chưa đúng |

Tệp tùy chọn: PDF/JPG/PNG đúng định dạng, tối đa 5 MB. Tệp lưu ngoài thư mục web tại `C:\Users\<tên người dùng>\QuanLyNhapHoc-data\uploads`; tên gốc được giữ trong database, tên lưu trên đĩa là ngẫu nhiên. Khi chuyển dữ liệu có tệp sang máy khác, cần chép cả thư mục này. Có thể đổi nơi lưu bằng VM argument `-Dadmissions.uploadDir=D:/duong-dan/uploads` của Tomcat trong Eclipse.

Phạm vi bài gồm quản lý hồ sơ và xét duyệt đề nghị. Việc liên hệ xác nhận được nhân viên thực hiện bên ngoài rồi ghi lại; ứng dụng không gửi email/SMS, thu tiền hay quản lý điểm/dạy học.
