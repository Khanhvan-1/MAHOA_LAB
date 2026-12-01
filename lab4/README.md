# BÁO CÁO BÀI THỰC HÀNH LAB 4

## 1. Thông tin sinh viên

- Họ và tên: Nguyễn Hưng Văn Khánh
- MSSV: 1150080021
- Lớp: 11 ĐH THMT

## 2. Nội dung

Trao đổi khóa Diffie-Hellman và TCP Socket theo LAB4_HuongDan.pdf. Project Maven `LAB4_DHSocket`, package `week_04`, Java 17. Giao diện Java Swing viết trong VS Code; không có file thiết kế NetBeans `.form`.

- Alice/Bob trao đổi A.pub, B.pub, tự tính bí mật chung DH 2048 bit và vân tay SHA-256.
- Dẫn xuất khóa DES, lưu A.txt/B.txt; DESCS mã hóa, giải mã và lưu/mở bản mã.
- Server/Client CLI chạy trong hai tiến trình Java riêng.
- Server/Client Swing trao đổi khóa DH, dùng AES-GCM gửi thông điệp UTF-8 qua TCP.
- SQL Server `LAB4_DHSocket`, bảng `dbo.EventHistory`, tài khoản `lab4_user` chỉ được SELECT/INSERT bảng lịch sử.

## 3. Chạy bằng Terminal

Trong VS Code chọn Terminal → New Terminal → chọn Command Prompt (CMD). Dán từng lệnh sau để thiết lập Java/Maven cho Terminal hiện tại:

```bat
cd /d D:\labHuynh\LAB14\LAB4_DHSocket
set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot"
set "PATH=%JAVA_HOME%\bin;%APPDATA%\Code\User\globalStorage\pleiades.java-extension-pack-jdk\maven\latest\bin;%PATH%"
mvn clean package
java -Dfile.encoding=UTF-8 -cp "target/classes;target/dependency/*" week_04.frm_Menu
```

Chạy Server CLI trong một Terminal riêng (thiết lập đường dẫn như trên):

```bat
java -Dfile.encoding=UTF-8 -cp "target/classes;target/dependency/*" week_04.socket_Server 12345
```

Chạy Client CLI trong Terminal thứ hai (thiết lập đường dẫn như trên):

```bat
java -Dfile.encoding=UTF-8 -cp "target/classes;target/dependency/*" week_04.socket_Client 127.0.0.1 12345
```

Client gõ exit để ngắt. Server dùng Ctrl+C để dừng. Không chạy Server CLI và Swing cùng cổng một lúc. Mỗi bản tin tối đa 16.000 byte UTF-8 theo giới hạn của bài. Ba file run-*.cmd đã được bỏ; chương trình chạy trực tiếp bằng các lệnh trên.

## 4. SQL và tệp dữ liệu

Trong SSMS bằng Windows Authentication, chạy 03_SQL_SERVER/01_Tao_CSDL.sql rồi 02_Tao_User_SQL.sql. Mật khẩu mẫu trong script chỉ dùng cho bài thực hành. Trên menu mở Kết nối SQL Server, nhập thông tin, Test Connection. Mỗi lần mở lại chương trình cần kết nối lại. Các form mở từ cùng menu dùng chung cấu hình trong bộ nhớ.

`data_lab4` được tạo trong thư mục làm việc khi thực hành Alice/Bob. A.pub/B.pub là khóa công khai; A.txt/B.txt là khóa DES dẫn xuất dùng thử nghiệm. Khóa riêng DH chỉ ở trong bộ nhớ. Không đưa thư mục dữ liệu phiên lên GitHub.

## 5. Kiểm thử và giới hạn

```bat
java -cp "target/classes;target/test-classes" week_04.Lab4SelfTest
```

Kiểm tra tự động bao gồm DH chung khóa, DES/AES UTF-8, khóa/định dạng sai, AES-GCM phát hiện sửa đổi, TCP gửi nhiều bản tin, kết nối lại, Stop đóng client và giải phóng cổng. Xem kết quả kiểm tra thực tế trong KIEM_THU.md.

DES-CBC là nội dung minh họa của bài; không có thẻ xác thực nên giải mã sai khóa có thể báo lỗi hoặc cho nội dung sai. DH của bài không có xác thực danh tính; vân tay phải được so sánh qua một kênh tin cậy. Khóa mới sinh mỗi phiên nên không giống ví dụ PDF.

## 6. Báo cáo

Làm theo HUONG_DAN_CHUP_ANH.md từ hình 1. Lưu ảnh trong ANH, Word tại LAB14. Hướng dẫn có riêng bước chạy trên hai máy/máy ảo theo trang 40 PDF; kết quả kiểm thử localhost không thay thế minh chứng này.
