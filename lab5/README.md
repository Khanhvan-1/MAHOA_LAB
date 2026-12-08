# BÁO CÁO BÀI THỰC HÀNH LAB 5

## 1. Thông tin sinh viên

- Họ và tên: Nguyễn Hưng Văn Khánh
- MSSV: 1150080021
- Lớp: 11 ĐH THMT

## 2. Nội dung

Hàm băm – chứng chỉ số – BCrypt theo LAB5_HuongDan.docx. Project Maven `LAB5_HamBam`, package `week_05`, Java 17. Giao diện Java Swing viết trong VS Code; không có file thiết kế NetBeans `.form`.

- 5.1 MD5: băm văn bản UTF-8, 128 bit = 32 ký tự HEX.
- 5.2 SHA-1 / SHA-256 / SHA-512: 40 / 64 / 128 ký tự HEX.
- 5.3 Kiểm tra toàn vẹn tệp: SHA-256, lưu `ten_tep.sha256` cạnh tệp gốc (định dạng sha256sum), Verify → MATCH/MISMATCH.
- 5.4 Chứng chỉ X.509 tự ký: RSA 2048 bit, SHA256withRSA, hạn 365 ngày (BouncyCastle), xuất PEM và vân tay SHA-256.
- 5.5 BCrypt (cost 12, salt ngẫu nhiên): Hash/Verify, Register/Login với SQL Server (chỉ lưu chuỗi `$2a$12$...`).
- SQL Server `LAB5_HamBam`: bảng `dbo.HashHistory`, `dbo.PasswordUsers`, `dbo.CertificateHistory`; tài khoản `lab5_user` chỉ được SELECT/INSERT.

## 3. Chạy bằng Terminal

Trong VS Code chọn Terminal → New Terminal → chọn Command Prompt (CMD). Dán từng lệnh sau:

```bat
cd /d D:\labHuynh\LAB15\LAB5_HamBam
set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot"
set "PATH=%JAVA_HOME%\bin;%APPDATA%\Code\User\globalStorage\pleiades.java-extension-pack-jdk\maven\latest\bin;%PATH%"
mvn clean package
java -Dfile.encoding=UTF-8 -cp "target/classes;target/dependency/*" week_05.frm_Menu
```

Mỗi form có hàm `main` riêng nên có thể chạy riêng, ví dụ `week_05.frm_MD5`.

## 4. SQL Server

Trong SSMS bằng Windows Authentication, chạy `03_SQL_SERVER/01_Tao_CSDL.sql` rồi `02_Tao_User_SQL.sql` (mật khẩu mẫu `LabUser@2026` chỉ dùng cho bài thực hành). Trên menu mở **Kết nối SQL Server** (127.0.0.1, cổng 14333, `lab5_user`) → Test Connection. Mật khẩu chỉ nằm trong bộ nhớ, mỗi lần mở lại chương trình cần kết nối lại. Kiểm tra dữ liệu bằng `03_Kiem_Tra.sql`.

## 5. Kiểm thử

```bat
java -cp "target/classes;target/test-classes;target/dependency/*" week_05.Lab5SelfTest
```

Kiểm tra tự động (30 mục): giá trị chuẩn MD5/SHA của "abc" và chuỗi rỗng, hiệu ứng tuyết lở, văn bản tiếng Việt, Save/Verify tệp (MATCH → sửa 10.000.000 thành 90.000.000 → MISMATCH → sửa lại → MATCH), chứng chỉ X.509 (tự ký, SHA256withRSA, PEM đọc lại được, CN trống/mã quốc gia sai bị từ chối), BCrypt (60 ký tự, salt khác nhau, đúng/sai mật khẩu, mật khẩu < 8 ký tự).

Tệp mẫu cho bài 5.3: `hopdong.txt` (UTF-8). Đối chiếu trên Windows: `certutil -hashfile hopdong.txt SHA256`.

## 6. Ghi chú

MD5 và SHA-1 chỉ dùng để học (đã bị tìm va chạm). Chứng chỉ tự ký không có CA bảo chứng nên trình duyệt sẽ cảnh báo. Không dùng MD5/SHA trực tiếp để lưu mật khẩu; dùng BCrypt (chậm, có salt).
