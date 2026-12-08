-- Thực hiện trong SSMS bằng tài khoản quản trị sau khi chạy 01_Tao_CSDL.sql.
-- Mật khẩu lab: LabUser@2026 - chỉ dùng trên máy cá nhân; nếu đổi thì gõ đúng mật khẩu mới trên form kết nối.
USE master;
GO
IF NOT EXISTS (SELECT 1 FROM sys.sql_logins WHERE name = N'lab5_user')
    CREATE LOGIN lab5_user WITH PASSWORD = N'LabUser@2026', CHECK_POLICY = ON;
GO
USE LAB5_HamBam;
GO
IF NOT EXISTS (SELECT 1 FROM sys.database_principals WHERE name = N'lab5_user')
    CREATE USER lab5_user FOR LOGIN lab5_user;
GO
GRANT SELECT, INSERT ON OBJECT::dbo.HashHistory TO lab5_user;
GRANT SELECT, INSERT ON OBJECT::dbo.PasswordUsers TO lab5_user;
GRANT SELECT, INSERT ON OBJECT::dbo.CertificateHistory TO lab5_user;
GO
