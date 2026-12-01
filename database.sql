-- Chỉ tạo database riêng cho bài nhóm; không thay đổi DULIEU hoặc thuchanh5_users.
CREATE DATABASE IF NOT EXISTS ql_nhaphoc CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ql_nhaphoc;
SET NAMES utf8mb4;

CREATE TABLE users (
 id INT AUTO_INCREMENT PRIMARY KEY,
 username VARCHAR(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL UNIQUE,
 password VARCHAR(255) NOT NULL,
 lastname VARCHAR(80) NOT NULL,
 firstname VARCHAR(40) NOT NULL,
 email VARCHAR(120) NOT NULL,
 phone VARCHAR(20) NOT NULL,
 role ENUM('ADMIN','STAFF','APPLICANT') NOT NULL DEFAULT 'APPLICANT',
 active BOOLEAN NOT NULL DEFAULT TRUE,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE courses (
 id INT AUTO_INCREMENT PRIMARY KEY,
 name VARCHAR(150) NOT NULL,
 program VARCHAR(80) NOT NULL,
 audience VARCHAR(40) NOT NULL,
 days VARCHAR(20) NOT NULL,
 lesson_time VARCHAR(30) NOT NULL,
 start_date DATE NOT NULL,
 description TEXT NOT NULL,
 fee DECIMAL(12,0) NOT NULL CHECK (fee >= 0),
 is_open BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE applications (
 id INT AUTO_INCREMENT PRIMARY KEY,
 user_id INT NOT NULL,
 course_id INT NOT NULL,
 lastname VARCHAR(80) NOT NULL,
 firstname VARCHAR(40) NOT NULL,
 birthday DATE NOT NULL,
 audience VARCHAR(40) NOT NULL,
 school VARCHAR(150) NOT NULL DEFAULT '',
 school_class VARCHAR(80) NOT NULL DEFAULT '',
 phone VARCHAR(20) NOT NULL,
 email VARCHAR(120) NOT NULL,
 notes TEXT NOT NULL,
 requested_days VARCHAR(20) NOT NULL,
 course_name VARCHAR(150) NOT NULL,
 original_fee DECIMAL(12,0) NOT NULL,
 original_days VARCHAR(20) NOT NULL,
 original_time VARCHAR(30) NOT NULL,
 original_start_date DATE NOT NULL,
 attachment_key VARCHAR(60) NULL,
 attachment_name VARCHAR(150) NULL,
 attachment_type VARCHAR(40) NULL,
 status ENUM('PENDING','NEEDS_INFO','WAITING_ADMIN','WAITING_CONFIRMATION','APPROVED','CANCELLED') NOT NULL DEFAULT 'PENDING',
 version INT NOT NULL DEFAULT 0,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 active_course_id INT GENERATED ALWAYS AS (CASE WHEN status <> 'CANCELLED' THEN course_id ELSE NULL END) STORED,
 UNIQUE KEY one_active_application(user_id,active_course_id),
 INDEX status_course(status,course_id),
 FOREIGN KEY(user_id) REFERENCES users(id),
 FOREIGN KEY(course_id) REFERENCES courses(id)
) ENGINE=InnoDB;

CREATE TABLE special_requests (
 id INT AUTO_INCREMENT PRIMARY KEY,
 application_id INT NOT NULL,
 staff_id INT NOT NULL,
 reason TEXT NOT NULL,
 requested_days VARCHAR(20) NOT NULL,
 status ENUM('PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'PENDING',
 admin_id INT NULL,
 decision_note TEXT NULL,
 approved_days VARCHAR(20) NULL,
 approved_fee DECIMAL(12,0) NULL,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 decided_at TIMESTAMP NULL,
 FOREIGN KEY(application_id) REFERENCES applications(id),
 FOREIGN KEY(staff_id) REFERENCES users(id),
 FOREIGN KEY(admin_id) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE application_history (
 id INT AUTO_INCREMENT PRIMARY KEY,
 application_id INT NOT NULL,
 actor_id INT NOT NULL,
 action VARCHAR(100) NOT NULL,
 note TEXT NOT NULL,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 FOREIGN KEY(application_id) REFERENCES applications(id),
 FOREIGN KEY(actor_id) REFERENCES users(id)
) ENGINE=InnoDB;

-- Tài khoản, lịch học và học phí dưới đây là dữ liệu minh họa.
INSERT INTO users(username,password,lastname,firstname,email,phone,role) VALUES
('admin','pbkdf2-sha256:120000:SjRMmu6Y49sZAXojW8GY7A==:r55sirc5aXl66ziFCGLj/GZJL0ozvM7429i3G/Mpg90=','Nguyễn','Quản trị','admin@example.com','0905000001','ADMIN'),
('nhanvien','pbkdf2-sha256:120000:ZzotBfkwaNytxZZP7Mvz2A==:qDhy8iaiDieuAP3SY6ek/2ttZ5jqBDSZUyiTI9pPy4c=','Trần','Tuyển sinh','staff@example.com','0905000002','STAFF'),
('hocsinh','pbkdf2-sha256:120000:Oe2lIfpKIeYQGsWrFMfXyA==:y4KwPGbYR+eO4Qs934KfYuBpvrLgwaK06mLnhKgXekE=','Lê Thị','Lan','lan@example.com','0905000003','APPLICANT'),
('sinhvien','pbkdf2-sha256:120000:bUNbwVmHSNHiE1qqDTQvkA==:9QSDPfgeyXxB7zog/N06Z5q93uCMIIHBwoDOtjCH0C8=','Nguyễn Văn','Minh','minh@example.com','0905000004','APPLICANT'),
('nguoilam','pbkdf2-sha256:120000:pzfD4zHG3WZcduHKwmWNyw==:Jh08ekaJx2nJxkXbIokxoWkAxM4ql4Ki9d4UW0Thm5g=','Phạm','An','an@example.com','0905000005','APPLICANT');
INSERT INTO courses(name,program,audience,days,lesson_time,start_date,description,fee) VALUES
('Tiếng Anh lớp 1','Phổ thông','Học sinh','2,4,6','17:30 - 19:00','2027-01-11','Củng cố từ vựng, ngữ pháp, nghe, nói, đọc và viết theo chương trình tiếng Anh lớp 1.',1800000),
('Tiếng Anh lớp 2','Phổ thông','Học sinh','2,4,6','17:30 - 19:00','2027-01-11','Củng cố từ vựng, ngữ pháp, nghe, nói, đọc và viết theo chương trình tiếng Anh lớp 2.',1800000),
('Tiếng Anh lớp 3','Phổ thông','Học sinh','2,4,6','17:30 - 19:00','2027-01-11','Củng cố từ vựng, ngữ pháp, nghe, nói, đọc và viết theo chương trình tiếng Anh lớp 3.',1800000),
('Tiếng Anh lớp 4','Phổ thông','Học sinh','2,4,6','17:30 - 19:00','2027-01-11','Củng cố từ vựng, ngữ pháp, nghe, nói, đọc và viết theo chương trình tiếng Anh lớp 4.',1800000),
('Tiếng Anh lớp 5','Phổ thông','Học sinh','2,4,6','17:30 - 19:00','2027-01-11','Củng cố từ vựng, ngữ pháp, nghe, nói, đọc và viết theo chương trình tiếng Anh lớp 5.',1800000),
('Tiếng Anh lớp 6','Phổ thông','Học sinh','2,4,6','17:30 - 19:00','2027-01-11','Củng cố từ vựng, ngữ pháp, nghe, nói, đọc và viết theo chương trình tiếng Anh lớp 6.',2400000),
('Tiếng Anh lớp 7','Phổ thông','Học sinh','2,4,6','17:30 - 19:00','2027-01-11','Củng cố từ vựng, ngữ pháp, nghe, nói, đọc và viết theo chương trình tiếng Anh lớp 7.',2400000),
('Tiếng Anh lớp 8','Phổ thông','Học sinh','2,4,6','17:30 - 19:00','2027-01-11','Củng cố từ vựng, ngữ pháp, nghe, nói, đọc và viết theo chương trình tiếng Anh lớp 8.',2400000),
('Tiếng Anh lớp 9','Phổ thông','Học sinh','2,4,6','17:30 - 19:00','2027-01-11','Củng cố từ vựng, ngữ pháp, nghe, nói, đọc và viết theo chương trình tiếng Anh lớp 9.',2400000),
('Tiếng Anh lớp 10','Phổ thông','Học sinh','2,4,6','17:30 - 19:00','2027-01-11','Củng cố từ vựng, ngữ pháp, nghe, nói, đọc và viết theo chương trình tiếng Anh lớp 10.',2400000),
('Tiếng Anh lớp 11','Phổ thông','Học sinh','2,4,6','17:30 - 19:00','2027-01-11','Củng cố từ vựng, ngữ pháp, nghe, nói, đọc và viết theo chương trình tiếng Anh lớp 11.',2400000),
('Tiếng Anh lớp 12','Phổ thông','Học sinh','2,4,6','17:30 - 19:00','2027-01-11','Củng cố từ vựng, ngữ pháp, nghe, nói, đọc và viết theo chương trình tiếng Anh lớp 12.',2400000),
('Luyện thi học sinh giỏi thành phố lớp 9','Học sinh giỏi 9','Học sinh','2,4,6','19:00 - 20:30','2027-01-11','Bồi dưỡng kiến thức và luyện dạng bài thi học sinh giỏi tiếng Anh cấp thành phố.',3600000),
('Luyện thi chuyên Anh Lê Quý Đôn Đà Nẵng','Chuyên Lê Quý Đôn','Học sinh','3,5,7','17:30 - 19:00','2027-01-12','Luyện kỹ năng và đề thi tuyển sinh chuyên Anh Trường THPT chuyên Lê Quý Đôn Đà Nẵng.',4000000),
('Luyện thi học sinh giỏi thành phố lớp 12','Học sinh giỏi 12','Học sinh','3,5,7','19:00 - 20:30','2027-01-12','Bồi dưỡng tiếng Anh nâng cao cho học sinh dự thi học sinh giỏi thành phố lớp 12.',4200000),
('IELTS nền tảng','IELTS','Mọi đối tượng','2,4,6','19:00 - 20:30','2027-01-11','Phát triển bốn kỹ năng, củng cố nền tảng và làm quen cấu trúc bài thi IELTS.',6000000),
('TOEIC 450+','TOEIC','Mọi đối tượng','3,5,7','19:00 - 20:30','2027-01-12','Luyện nghe và đọc, phát triển từ vựng và kỹ năng làm bài TOEIC.',3200000);
INSERT INTO applications(user_id,course_id,lastname,firstname,birthday,audience,school,school_class,phone,email,notes,requested_days,course_name,original_fee,original_days,original_time,original_start_date) VALUES(3,9,'Lê Thị','Lan','2012-05-20','Học sinh','THCS Trưng Vương','9/1','0905000003','lan@example.com','Mong muốn củng cố kiến thức tiếng Anh lớp 9.','2,4,6','Tiếng Anh lớp 9',2400000,'2,4,6','17:30 - 19:00','2027-01-11');
INSERT INTO application_history(application_id,actor_id,action,note) VALUES(LAST_INSERT_ID(),3,'Gửi hồ sơ','Đã tiếp nhận hồ sơ đăng ký.');
INSERT INTO applications(user_id,course_id,lastname,firstname,birthday,audience,school,school_class,phone,email,notes,requested_days,course_name,original_fee,original_days,original_time,original_start_date) VALUES(4,16,'Nguyễn Văn','Minh','2005-03-12','Sinh viên','Đại học Bách khoa - Đại học Đà Nẵng','24T_DT2','0905000004','minh@example.com','Em chỉ có thể học thứ 2 và thứ 6, mong được xét học phí phù hợp.','2,6','IELTS nền tảng',6000000,'2,4,6','19:00 - 20:30','2027-01-11');
INSERT INTO application_history(application_id,actor_id,action,note) VALUES(LAST_INSERT_ID(),4,'Gửi hồ sơ','Đã tiếp nhận hồ sơ đăng ký.');
INSERT INTO applications(user_id,course_id,lastname,firstname,birthday,audience,school,school_class,phone,email,notes,requested_days,course_name,original_fee,original_days,original_time,original_start_date) VALUES(5,17,'Phạm','An','1998-08-18','Người đi làm','','','0905000005','an@example.com','Tôi có thể học theo lịch khóa học.','3,5,7','TOEIC 450+',3200000,'3,5,7','19:00 - 20:30','2027-01-12');
INSERT INTO application_history(application_id,actor_id,action,note) VALUES(LAST_INSERT_ID(),5,'Gửi hồ sơ','Đã tiếp nhận hồ sơ đăng ký.');
