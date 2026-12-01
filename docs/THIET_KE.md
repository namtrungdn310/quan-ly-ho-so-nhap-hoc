# Thiết kế MVC và cơ sở dữ liệu

Đối chiếu với [database.sql](../database.sql) và mã nguồn trong project. Sơ đồ Mermaid hiển thị trực tiếp khi xem file này trên GitHub.

## 1. Công nghệ và cách chạy

| Thành phần | Lựa chọn trong project |
|---|---|
| Java | JDK 21 |
| Web container | Apache Tomcat 9, Servlet API `javax.servlet` |
| Controller | Java Servlet, mapping `/app`, phân nhánh bằng tham số `action` |
| View | JSP dưới `WEB-INF/views`, HTML/CSS/JavaScript thuần |
| Model | Bean, BO, DAO |
| Database | MySQL/MariaDB, InnoDB, utf8mb4 |
| Driver | MySQL Connector/J 8.4.0 đã kèm trong WEB-INF/lib |
| Project | Eclipse Dynamic Web Project; không dùng Maven, npm hoặc framework MVC |

Môi trường đã kiểm tra dùng Tomcat 9.0.124, Java 21.0.9, MariaDB 10.11.16. Máy khác nên ưu tiên bộ Java 21 + Tomcat 9; Tomcat 10/11 dùng namespace khác nên không thay trực tiếp. SQL sử dụng generated column, CHECK và ENUM: MariaDB 10.11 là cấu hình đã kiểm tra; nếu chọn MySQL thì dùng MySQL 8.0.16 trở lên và kiểm tra lại trên phiên bản đó. Chưa kiểm tra trực tiếp bằng MySQL Server 8.

## 2. Các tầng MVC

```mermaid
flowchart LR
    Browser[Trình duyệt] -->|HTTP GET hoặc POST| Controller[AppServlet]
    Controller -->|Yêu cầu nghiệp vụ| BO[UserBO / CourseBO / AdmissionBO]
    BO -->|Đọc hoặc ghi dữ liệu| DAO[UserDAO / CourseDAO / AdmissionDAO]
    DAO -->|JDBC PreparedStatement| DB[(MySQL / MariaDB)]
    DB --> DAO
    DAO -->|Bean hoặc danh sách Bean| BO
    BO --> Controller
    Controller -->|request attributes và forward| JSP[JSP trong WEB-INF/views]
    JSP -->|HTML| Browser
```

| Tầng / file | Trách nhiệm thực tế |
|---|---|
| [AppServlet](../src/controller/AppServlet.java) | Nhận tham số, kiểm tra session/CSRF, chọn action, gọi BO, forward JSP hoặc redirect sau ghi |
| [Attachments](../src/controller/Attachments.java) | Đọc Part, kiểm tra kích thước/đuôi/chữ ký đầu tệp, lưu và xóa tệp trên đĩa; không truy vấn DB |
| [UserBO](../src/model/bo/UserBO.java) | Đăng nhập/đăng ký, kiểm tra dữ liệu tài khoản và quyền quản lý |
| [CourseBO](../src/model/bo/CourseBO.java) | Kiểm tra dữ liệu khóa học và quyền admin |
| [AdmissionBO](../src/model/bo/AdmissionBO.java) | Quyền sở hữu, trạng thái hợp lệ, đề nghị, xác nhận/hủy/bổ sung hồ sơ |
| [Validation](../src/model/bo/Validation.java) | Kiểm tra text, ngày sinh, email, điện thoại, ngày học và số tiền |
| DAO | Mở kết nối, câu lệnh SQL, ánh xạ ResultSet thành Bean, transaction và khóa bản ghi |
| Bean | User, Course, Admission, Proposal, History; dữ liệu private, truy cập bằng get/set |
| [Html](../src/view/Html.java) | Escape HTML, tạo URL và định dạng tiền, ngày, trạng thái cho View |
| JSP | Trình bày Bean/request attributes; không gọi BO/DAO để lấy dữ liệu, không có truy vấn SQL |

`Database` và `PasswordUtil` là tiện ích trong package DAO. BO chỉ gọi tiện ích băm mật khẩu và các DAO; JDBC vẫn tập trung trong DAO. Tệp được Servlet xử lý vì đây là dữ liệu multipart/đĩa, không phải truy vấn database.

## 3. Luồng cụ thể: admin xét đề nghị

```mermaid
sequenceDiagram
    actor A as Admin
    participant V as detail.jsp
    participant C as AppServlet
    participant B as AdmissionBO
    participant D as AdmissionDAO
    participant DB as Database
    A->>V: Chọn kết quả, nhập ý kiến, lịch/học phí nếu chấp thuận
    V->>C: POST action=decision, id, version, csrf
    C->>C: Đọc user hiện tại từ DB, kiểm tra session/CSRF và quyền admin
    C->>B: decide(id, version, user, ...)
    B->>D: transition và callback nghiệp vụ
    D->>DB: Bắt đầu transaction, khóa actor và hồ sơ
    D->>D: Kiểm tra quyền actor hiện tại và version
    D-->>B: Hồ sơ đã khóa và đề nghị gần nhất
    B->>B: Kiểm tra WAITING_ADMIN, đề nghị PENDING, lịch/học phí/lý do
    B->>D: Lưu quyết định, WAITING_CONFIRMATION, lịch sử
    D->>DB: Cập nhật đề nghị, hồ sơ, version và lịch sử; commit
    C-->>A: Redirect về chi tiết hồ sơ
    A->>C: GET detail
    C->>B: Lấy hồ sơ và lịch sử đúng quyền
    C->>V: Forward request attributes
    V-->>A: Hiển thị kết quả và trạng thái chờ xác nhận
```

`AdmissionDAO.transition()` quản lý transaction và cung cấp đối tượng `Tx`. Callback trong BO quyết định quy tắc và gọi các phương thức ghi của Tx. BO không tự tạo SQL/Connection. Lỗi trong transaction dẫn đến rollback.

## 4. Các action chính và View tương ứng

Tất cả URL là `/app?action=...`. Các GET đọc dữ liệu; thao tác ghi dùng POST.

| GET action | View / kết quả |
|---|---|
| courses, coursesAdmin | courses.jsp; danh sách công khai hoặc quản trị |
| login, register, staffForm | auth.jsp |
| mine, manage, requests | admissions.jsp; danh sách theo quyền / hàng đợi admin |
| apply, edit | application-form.jsp |
| detail | detail.jsp |
| courseForm | course-form.jsp |
| users | users.jsp |
| download | Kiểm tra quyền rồi trả nội dung tệp dưới dạng attachment |

| POST action | BO / kết quả chính |
|---|---|
| login, register, staffSave, userActive | UserBO |
| logout | Hủy session |
| submit, resubmit | AdmissionBO; có thể lưu/thay tệp qua Attachments |
| needsinfo, escalate, ready, confirm, cancel | AdmissionBO.staffAction |
| cancelOwn | AdmissionBO.cancelOwn |
| decision | AdmissionBO.decide |
| courseSave | CourseBO.save |

Session lưu `userId`, `csrf` và thông báo dùng một lần. Không lưu toàn bộ User để dùng lại quyền cũ: mỗi request tìm lại user hoạt động từ DB. Sau login đổi session ID, tạo lại CSRF; logout hủy session. Session timeout cấu hình 30 phút. Các lỗi nghiệp vụ/phân quyền hiện trả HTTP 400; chưa tách thành 403 cho từng trường hợp. Login sai hiển thị lỗi trên form; lỗi hạ tầng trả thông báo chung, chi tiết được ghi server log.

## 5. ERD

```mermaid
erDiagram
    users ||--o{ applications : "user_id - gui"
    courses ||--o{ applications : "course_id - dang_ky"
    applications ||--o{ special_requests : "application_id"
    users ||--o{ special_requests : "staff_id - chuyen"
    users o|--o{ special_requests : "admin_id - quyet_dinh"
    applications ||--o{ application_history : "application_id"
    users ||--o{ application_history : "actor_id - thuc_hien"
    users {
        int id PK
        varchar username UK
        varchar password
        varchar lastname
        varchar firstname
        enum role
        boolean active
    }
    courses {
        int id PK
        varchar name
        varchar program
        varchar days
        decimal fee
        date start_date
        boolean is_open
    }
    applications {
        int id PK
        int user_id FK
        int course_id FK
        varchar lastname
        varchar firstname
        decimal original_fee
        varchar original_days
        date original_start_date
        enum status
        int version
        int active_course_id "generated"
    }
    special_requests {
        int id PK
        int application_id FK
        int staff_id FK
        int admin_id FK "nullable"
        enum status
        varchar approved_days "nullable"
        decimal approved_fee "nullable"
    }
    application_history {
        int id PK
        int application_id FK
        int actor_id FK
        varchar action
        text note
        timestamp created_at
    }
```

ERD trình bày các cột chính; từ điển dưới đây liệt kê đầy đủ các cột. Một user vừa có thể là chủ hồ sơ, nhân viên chuyển đề nghị, admin quyết định hoặc actor lịch sử tùy role. `admin_id` chưa có khi đề nghị đang chờ; các FK khác bắt buộc.

## 6. Từ điển dữ liệu

Các cột đều NOT NULL trừ các dòng ghi rõ cho phép NULL. INT id là khóa chính tự tăng. BOOLEAN trong MySQL/MariaDB được lưu như TINYINT(1). Số tiền nguyên đồng, không có phần thập phân.

### users – Tài khoản

| Cột | Kiểu | Ý nghĩa / ràng buộc |
|---|---|---|
| id | INT | PK, AUTO_INCREMENT |
| username | VARCHAR(40) | UNIQUE, utf8mb4_bin để phân biệt hoa/thường |
| password | VARCHAR(255) | PBKDF2-HMAC-SHA256, salt ngẫu nhiên, 120.000 vòng; không phải mật khẩu rõ |
| lastname | VARCHAR(80) | Họ và tên đệm |
| firstname | VARCHAR(40) | Tên |
| email | VARCHAR(120) | Email liên hệ; không có UNIQUE email |
| phone | VARCHAR(20) | Số điện thoại liên hệ |
| role | ENUM | ADMIN, STAFF, APPLICANT; mặc định APPLICANT |
| active | BOOLEAN | Mặc định TRUE; FALSE là khóa tài khoản |
| created_at | TIMESTAMP | Mặc định CURRENT_TIMESTAMP |

### courses – Khóa học

| Cột | Kiểu | Ý nghĩa / ràng buộc |
|---|---|---|
| id | INT | PK, AUTO_INCREMENT |
| name | VARCHAR(150) | Tên khóa |
| program | VARCHAR(80) | Nhóm chương trình, BO kiểm tra danh mục hợp lệ |
| audience | VARCHAR(40) | Đối tượng giới thiệu |
| days | VARCHAR(20) | Các mã ngày phân cách dấu phẩy; 2–7 là thứ tương ứng, 8 là Chủ nhật |
| lesson_time | VARCHAR(30) | Chuỗi giờ `HH:mm - HH:mm` |
| start_date | DATE | Ngày khai giảng |
| description | TEXT | Mô tả; BO giới hạn 2.000 ký tự |
| fee | DECIMAL(12,0) | Học phí toàn khóa; DB CHECK >=0; BO giới hạn <=999.999.999 |
| is_open | BOOLEAN | Đang tuyển sinh; mặc định TRUE |

### applications – Hồ sơ đăng ký

| Cột | Kiểu | Ý nghĩa / ràng buộc |
|---|---|---|
| id | INT | PK, AUTO_INCREMENT |
| user_id | INT | FK users.id, tài khoản gửi |
| course_id | INT | FK courses.id |
| lastname | VARCHAR(80) | Họ và tên đệm người học tại lúc gửi |
| firstname | VARCHAR(40) | Tên người học |
| birthday | DATE | Ngày sinh |
| audience | VARCHAR(40) | Học sinh, Sinh viên hoặc Người đi làm |
| school | VARCHAR(150) | Trường; mặc định chuỗi rỗng |
| school_class | VARCHAR(80) | Lớp; mặc định chuỗi rỗng |
| phone | VARCHAR(20) | Điện thoại của hồ sơ |
| email | VARCHAR(120) | Email của hồ sơ |
| notes | TEXT | Ghi chú/nguyện vọng |
| requested_days | VARCHAR(20) | Các ngày người học mong muốn |
| course_name | VARCHAR(150) | Bản sao tên khóa |
| original_fee | DECIMAL(12,0) | Bản sao học phí gốc |
| original_days | VARCHAR(20) | Bản sao thứ học gốc |
| original_time | VARCHAR(30) | Bản sao giờ học gốc |
| original_start_date | DATE | Bản sao ngày khai giảng |
| attachment_key | VARCHAR(60), NULL | Tên ngẫu nhiên của tệp trên đĩa |
| attachment_name | VARCHAR(150), NULL | Tên gốc để hiển thị/tải |
| attachment_type | VARCHAR(40), NULL | MIME được nhận diện |
| status | ENUM | Sáu trạng thái trong NGHIEP_VU.md; mặc định PENDING |
| version | INT | Bắt đầu 0, tăng sau mỗi lần chuyển/cập nhật hồ sơ |
| created_at | TIMESTAMP | Thời điểm gửi, mặc định hiện tại |
| updated_at | TIMESTAMP | Mặc định hiện tại, DAO cập nhật khi xử lý |
| active_course_id | INT, generated | course_id khi chưa CANCELLED; NULL khi đã hủy; không nhập tay |

### special_requests – Từng lần đề nghị đặc biệt

| Cột | Kiểu | Ý nghĩa / ràng buộc |
|---|---|---|
| id | INT | PK, AUTO_INCREMENT |
| application_id | INT | FK applications.id |
| staff_id | INT | FK users.id, nhân viên/admin chuyển đề nghị |
| reason | TEXT | Nội dung và lý do đề nghị |
| requested_days | VARCHAR(20) | Ngày nhân viên đề nghị trong lần này |
| status | ENUM | PENDING/APPROVED/REJECTED; mặc định PENDING |
| admin_id | INT, NULL | FK users.id, người quyết định |
| decision_note | TEXT, NULL | Ý kiến/lý do quyết định |
| approved_days | VARCHAR(20), NULL | Ngày được chấp thuận; NULL khi chưa duyệt/từ chối |
| approved_fee | DECIMAL(12,0), NULL | Học phí được chấp thuận; NULL khi chưa duyệt/từ chối |
| created_at | TIMESTAMP | Thời điểm chuyển, mặc định hiện tại |
| decided_at | TIMESTAMP, NULL | Thời điểm admin quyết định |

### application_history – Nhật ký hồ sơ

| Cột | Kiểu | Ý nghĩa / ràng buộc |
|---|---|---|
| id | INT | PK, AUTO_INCREMENT |
| application_id | INT | FK applications.id |
| actor_id | INT | FK users.id, người thực hiện |
| action | VARCHAR(100) | Tên thao tác |
| note | TEXT | Nội dung bổ sung/đề nghị/quyết định/xác nhận/hủy |
| created_at | TIMESTAMP | Thời điểm ghi, mặc định hiện tại |

## 7. Những quyết định thiết kế cần giải thích

**Chống trùng hồ sơ:** UNIQUE `(user_id, active_course_id)`. Cột generated trả NULL khi CANCELLED nên có thể đăng ký lại sau hủy. Hồ sơ APPROVED vẫn ngăn đăng ký trùng cùng bản ghi khóa học. Dùng cùng khóa học cho đợt mới nên tạo khóa mới để phân biệt đợt.

**Giữ thông tin đã đăng ký:** applications lưu bản sao dữ liệu khóa thay vì luôn đọc fee/days hiện tại của courses. Đây là lặp dữ liệu có chủ đích để giữ điều kiện người học đã đăng ký. Thông tin cá nhân trong hồ sơ cũng độc lập với tài khoản.

**Học phí áp dụng:** không có cột applied_fee trong applications. `Admission.getAppliedFee()`/`getAppliedDays()` lấy approved_fee/approved_days của đề nghị gần nhất nếu APPROVED; trường hợp khác lấy original_fee/original_days. Đề nghị đang chờ chưa phải phương án cuối cùng. Đề nghị xét lại bị từ chối sẽ về điều kiện gốc theo nghiệp vụ hiện tại.

**Xử lý đồng thời:** khóa user/hồ sơ bằng SELECT FOR UPDATE, so sánh version từ form và DB, ghi trạng thái + đề nghị/lịch sử trong transaction, tăng version. Form cũ bị từ chối để tránh ghi đè. Khi gửi mới còn khóa khóa học và so sánh thông tin đã đọc với thông tin hiện hành.

**Bảo vệ thao tác:** PreparedStatement; role và active đọc lại; kiểm tra chủ sở hữu ở BO; POST + CSRF cho thao tác ghi; đổi session ID sau login; escape dữ liệu khi hiển thị; JSP nằm trong WEB-INF. Đây là các biện pháp đã có, không phải chứng nhận đã kiểm thử bảo mật toàn diện.

**Lưu tệp:** DB lưu metadata, tệp nằm ngoài web root. Thay tệp mới thành công rồi xóa tệp cũ; nếu ghi hồ sơ thất bại thì dọn tệp vừa tải. Có kiểm tra đuôi và chữ ký đầu tệp, chưa có dịch vụ quét mã độc. Khi chuyển dữ liệu có tệp cần chuyển cả thư mục lưu tệp, không chỉ SQL.

## 8. Phạm vi kiểm thử và điểm chưa triển khai

Đã kiểm tra chức năng ở môi trường local, với dữ liệu mẫu và các trường hợp trong [KIEM_THU.md](KIEM_THU.md). Chưa có kiểm thử tải đồng thời quy mô lớn, đánh giá xâm nhập độc lập, phân trang dữ liệu lớn, sao lưu tự động hoặc triển khai production. Các ý tưởng này có thể viết ở mục hướng phát triển, không ghi như chức năng sẵn có.
