/* ============================================================
   CareerPath Booking Portal - SQL Server schema + sample data
   Chạy file này trong SQL Server Management Studio (SSMS).
   Sau đó chạy ứng dụng với profile sqlserver:
       mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=sqlserver
   ============================================================ */

IF DB_ID(N'CareerPathBooking') IS NULL
BEGIN
    CREATE DATABASE [CareerPathBooking];
END;
GO

USE [CareerPathBooking];
GO

/* Xóa bảng theo thứ tự khóa ngoại (an toàn khi chạy lại) */
IF OBJECT_ID(N'dbo.BookingDetails', N'U') IS NOT NULL DROP TABLE dbo.BookingDetails;
IF OBJECT_ID(N'dbo.Bookings', N'U') IS NOT NULL DROP TABLE dbo.Bookings;
IF OBJECT_ID(N'dbo.ConsultationPackages', N'U') IS NOT NULL DROP TABLE dbo.ConsultationPackages;
IF OBJECT_ID(N'dbo.Consultants', N'U') IS NOT NULL DROP TABLE dbo.Consultants;
IF OBJECT_ID(N'dbo.ConsultationCategories', N'U') IS NOT NULL DROP TABLE dbo.ConsultationCategories;
IF OBJECT_ID(N'dbo.Accounts', N'U') IS NOT NULL DROP TABLE dbo.Accounts;
GO

/* ==================== 1. Accounts ==================== */
CREATE TABLE dbo.Accounts
(
    [Username]  VARCHAR(50)  NOT NULL,
    [Password]  VARCHAR(100) NOT NULL,
    [Fullname]  NVARCHAR(100) NOT NULL,
    [Email]     VARCHAR(100) NOT NULL,
    [Role]      VARCHAR(20)  NOT NULL,
    [Active]    BIT          NOT NULL CONSTRAINT DF_Accounts_Active DEFAULT (1),
    [CreatedAt] DATETIME2(7) NULL,
    CONSTRAINT PK_Accounts PRIMARY KEY ([Username]),
    CONSTRAINT CK_Accounts_Role CHECK ([Role] IN ('ADMIN', 'CONSULTANT', 'STUDENT'))
);
GO

/* ==================== 2. ConsultationCategories ==================== */
CREATE TABLE dbo.ConsultationCategories
(
    [Id]   VARCHAR(20)   NOT NULL,
    [Name] NVARCHAR(100) NOT NULL,
    CONSTRAINT PK_ConsultationCategories PRIMARY KEY ([Id])
);
GO

/* ==================== 3. Consultants ==================== */
CREATE TABLE dbo.Consultants
(
    [Id]              INT IDENTITY(1,1) NOT NULL,
    [FullName]        NVARCHAR(100) NOT NULL,
    [Email]           VARCHAR(100)  NULL,
    [Specialty]       NVARCHAR(100) NULL,
    [Active]          BIT           NOT NULL CONSTRAINT DF_Consultants_Active DEFAULT (1),
    [AccountUsername] VARCHAR(50)   NULL,
    [CreatedAt]       DATETIME2(7)  NULL,
    CONSTRAINT PK_Consultants PRIMARY KEY ([Id]),
    CONSTRAINT FK_Consultants_Accounts FOREIGN KEY ([AccountUsername])
        REFERENCES dbo.Accounts ([Username])
);
GO

/* ==================== 4. ConsultationPackages ==================== */
CREATE TABLE dbo.ConsultationPackages
(
    [Id]           INT IDENTITY(1,1) NOT NULL,
    [Name]         NVARCHAR(150) NOT NULL,
    [Image]        VARCHAR(255)  NULL,
    [Price]        FLOAT         NOT NULL,
    [Duration]     INT           NOT NULL,
    [Description]  NVARCHAR(500) NULL,
    [Active]       BIT           NOT NULL CONSTRAINT DF_ConsultationPackages_Active DEFAULT (1),
    [CategoryId]   VARCHAR(20)   NOT NULL,
    [ConsultantId] INT           NULL,
    [CreatedAt]    DATETIME2(7)  NULL,
    CONSTRAINT PK_ConsultationPackages PRIMARY KEY ([Id]),
    CONSTRAINT FK_ConsultationPackages_Categories FOREIGN KEY ([CategoryId])
        REFERENCES dbo.ConsultationCategories ([Id]),
    CONSTRAINT FK_ConsultationPackages_Consultants FOREIGN KEY ([ConsultantId])
        REFERENCES dbo.Consultants ([Id]),
    CONSTRAINT CK_ConsultationPackages_Price CHECK ([Price] >= 0),
    CONSTRAINT CK_ConsultationPackages_Duration CHECK ([Duration] > 0)
);
GO

/* ==================== 5. Bookings ==================== */
CREATE TABLE dbo.Bookings
(
    [Id]             BIGINT IDENTITY(1,1) NOT NULL,
    [Username]       VARCHAR(50)  NOT NULL,
    [BookingDate]    DATE         NOT NULL,
    [Status]         VARCHAR(30)  NOT NULL,
    [Note]           NVARCHAR(255) NULL,
    [FullName]       NVARCHAR(100) NULL,
    [Email]          VARCHAR(100)  NULL,
    [Phone]          VARCHAR(20)   NULL,
    [AttachmentName] NVARCHAR(255) NULL,
    [CreatedAt]      DATETIME2(7)  NULL,
    CONSTRAINT PK_Bookings PRIMARY KEY ([Id]),
    CONSTRAINT FK_Bookings_Accounts FOREIGN KEY ([Username])
        REFERENCES dbo.Accounts ([Username]),
    CONSTRAINT CK_Bookings_Status CHECK ([Status] IN ('NEW', 'CONFIRMED', 'DONE', 'CANCELLED'))
);
GO

/* ==================== 6. BookingDetails ==================== */
CREATE TABLE dbo.BookingDetails
(
    [Id]            BIGINT IDENTITY(1,1) NOT NULL,
    [BookingId]     BIGINT        NOT NULL,
    [PackageId]     INT           NOT NULL,
    [ConsultantId]  INT           NULL,
    [Price]         FLOAT         NOT NULL,
    [PreferredDate] DATE          NOT NULL,
    [PreferredTime] VARCHAR(20)   NOT NULL,
    [Paid]          BIT           NOT NULL CONSTRAINT DF_BookingDetails_Paid DEFAULT (0),
    CONSTRAINT PK_BookingDetails PRIMARY KEY ([Id]),
    CONSTRAINT FK_BookingDetails_Bookings FOREIGN KEY ([BookingId])
        REFERENCES dbo.Bookings ([Id]) ON DELETE CASCADE,
    CONSTRAINT FK_BookingDetails_Packages FOREIGN KEY ([PackageId])
        REFERENCES dbo.ConsultationPackages ([Id]),
    CONSTRAINT FK_BookingDetails_Consultants FOREIGN KEY ([ConsultantId])
        REFERENCES dbo.Consultants ([Id])
);
GO

CREATE INDEX IX_Bookings_Username ON dbo.Bookings ([Username]);
CREATE INDEX IX_Bookings_Status ON dbo.Bookings ([Status]);
CREATE INDEX IX_BookingDetails_BookingId ON dbo.BookingDetails ([BookingId]);
CREATE INDEX IX_BookingDetails_PackageId ON dbo.BookingDetails ([PackageId]);
CREATE INDEX IX_BookingDetails_ConsultantId ON dbo.BookingDetails ([ConsultantId]);
CREATE INDEX IX_ConsultationPackages_CategoryId ON dbo.ConsultationPackages ([CategoryId]);
GO

/* ============================================================
   SAMPLE DATA
   Mật khẩu được băm SHA-256 với salt "CareerPath@2026:".
   - admin/admin123
   - student/student123
   - an.nguyen/consultant123 (và các chuyên viên khác)
   ============================================================ */

INSERT INTO dbo.Accounts ([Username], [Password], [Fullname], [Email], [Role], [Active], [CreatedAt]) VALUES
(N'admin',     '0a4042368b059fe8369bc5e60977c4bad268bcb5a0c3600e9b7326b00a4d9a05', N'Quản trị viên',   'admin@careerpath.edu',        'ADMIN',      1, DATEADD(DAY, -60, GETDATE())),
(N'student',   '0c6f9813b8fa1884e70ac497781f94426327bf317896e5c0599f976c3c8ecfd5', N'Sinh Viên Demo',  'student@student.edu.vn',      'STUDENT',    1, DATEADD(DAY, -50, GETDATE())),
(N'minhanh',   '0c6f9813b8fa1884e70ac497781f94426327bf317896e5c0599f976c3c8ecfd5', N'Nguyễn Minh Anh', 'minhanh@student.edu.vn',      'STUDENT',    1, DATEADD(DAY, -45, GETDATE())),
(N'quocbao',   '0c6f9813b8fa1884e70ac497781f94426327bf317896e5c0599f976c3c8ecfd5', N'Trần Quốc Bảo',   'quocbao@student.edu.vn',      'STUDENT',    1, DATEADD(DAY, -40, GETDATE())),
(N'thuha',     '0c6f9813b8fa1884e70ac497781f94426327bf317896e5c0599f976c3c8ecfd5', N'Lê Thu Hà',       'thuha@student.edu.vn',        'STUDENT',    1, DATEADD(DAY, -35, GETDATE())),
(N'an.nguyen', '0265bcc49b920251718c18a78b1d551fa653d5f03f2bd703b1eaa74c65cd994c', N'Nguyễn Văn An',   'an.nguyen@careerpath.edu',    'CONSULTANT', 1, DATEADD(DAY, -40, GETDATE())),
(N'binh.tran', '0265bcc49b920251718c18a78b1d551fa653d5f03f2bd703b1eaa74c65cd994c', N'Trần Thị Bình',   'binh.tran@careerpath.edu',    'CONSULTANT', 1, DATEADD(DAY, -35, GETDATE())),
(N'cuong.le',  '0265bcc49b920251718c18a78b1d551fa653d5f03f2bd703b1eaa74c65cd994c', N'Lê Hoàng Cường',  'cuong.le@careerpath.edu',     'CONSULTANT', 1, DATEADD(DAY, -30, GETDATE())),
(N'dung.pham', '0265bcc49b920251718c18a78b1d551fa653d5f03f2bd703b1eaa74c65cd994c', N'Phạm Thu Dung',   'dung.pham@careerpath.edu',    'CONSULTANT', 1, DATEADD(DAY, -25, GETDATE()));
GO

INSERT INTO dbo.ConsultationCategories ([Id], [Name]) VALUES
('CAT01', N'Định hướng nghề nghiệp'),
('CAT02', N'Kỹ năng phỏng vấn'),
('CAT03', N'Luyện thi và học thuật'),
('CAT04', N'Kỹ năng mềm');
GO

SET IDENTITY_INSERT dbo.Consultants ON;

INSERT INTO dbo.Consultants ([Id], [FullName], [Email], [Specialty], [Active], [AccountUsername], [CreatedAt]) VALUES
(1, N'Nguyễn Văn An',  'an.nguyen@careerpath.edu',  N'Định hướng nghề nghiệp', 1, N'an.nguyen', DATEADD(DAY, -40, GETDATE())),
(2, N'Trần Thị Bình',  'binh.tran@careerpath.edu',  N'Kỹ năng phỏng vấn',      1, N'binh.tran', DATEADD(DAY, -35, GETDATE())),
(3, N'Lê Hoàng Cường', 'cuong.le@careerpath.edu',   N'Công nghệ thông tin',    1, N'cuong.le',  DATEADD(DAY, -30, GETDATE())),
(4, N'Phạm Thu Dung',  'dung.pham@careerpath.edu',  N'Kỹ năng mềm',            1, N'dung.pham', DATEADD(DAY, -25, GETDATE())),
(5, N'Võ Minh Khang',  'khang.vo@careerpath.edu',   N'Học thuật',              0, NULL,         DATEADD(DAY, -20, GETDATE()));
SET IDENTITY_INSERT dbo.Consultants OFF;
GO

SET IDENTITY_INSERT dbo.ConsultationPackages ON;

INSERT INTO dbo.ConsultationPackages ([Id], [Name], [Image], [Price], [Duration], [Description], [Active], [CategoryId], [ConsultantId], [CreatedAt]) VALUES
(1,  N'Định hướng nghề nghiệp 1-1',  'images/career.svg',    500000,  60,  N'Tư vấn cá nhân giúp sinh viên xác định thế mạnh và lựa chọn hướng đi phù hợp.', 1, 'CAT01', 1, DATEADD(DAY, -30, GETDATE())),
(2,  N'Review CV và Portfolio',      'images/career.svg',    350000,  45,  N'Chuyên viên góp ý trực tiếp CV, portfolio và cách trình bày kinh nghiệm nổi bật.', 1, 'CAT01', 1, DATEADD(DAY, -28, GETDATE())),
(3,  N'Chọn ngành - chọn trường',    'images/career.svg',    400000,  60,  N'Phân tích điểm mạnh, sở thích và cơ hội nghề nghiệp để chọn ngành học phù hợp.', 1, 'CAT01', 3, DATEADD(DAY, -26, GETDATE())),
(4,  N'Luyện phỏng vấn thử',         'images/interview.svg', 450000,  60,  N'Mô phỏng buổi phỏng vấn thực tế và nhận phản hồi chi tiết sau buổi luyện tập.', 1, 'CAT02', 2, DATEADD(DAY, -24, GETDATE())),
(5,  N'Phỏng vấn chuyên sâu IT',     'images/interview.svg', 700000,  90,  N'Luyện phỏng vấn kỹ thuật và hành vi dành cho sinh viên ngành công nghệ thông tin.', 1, 'CAT02', 3, DATEADD(DAY, -22, GETDATE())),
(6,  N'Kỹ năng thuyết trình',        'images/softskill.svg', 300000,  60,  N'Rèn luyện cách trình bày tự tin, xây dựng nội dung và xử lý câu hỏi trước đám đông.', 1, 'CAT04', 4, DATEADD(DAY, -20, GETDATE())),
(7,  N'Quản lý thời gian và mục tiêu','images/softskill.svg',250000,  45,  N'Thiết lập mục tiêu học tập, lịch trình cá nhân và phương pháp tập trung hiệu quả.', 1, 'CAT04', 4, DATEADD(DAY, -18, GETDATE())),
(8,  N'Phương pháp học đại học',     'images/study.svg',     280000,  60,  N'Hướng dẫn ghi chú, ôn thi và kỹ năng tự học phù hợp với môi trường đại học.', 1, 'CAT03', 5, DATEADD(DAY, -16, GETDATE())),
(9,  N'Luyện thi TOEIC cấp tốc',     'images/study.svg',     600000,  90,  N'Lộ trình ôn thi TOEIC trong thời gian ngắn với tài liệu và bài tập chọn lọc.', 0, 'CAT03', 5, DATEADD(DAY, -14, GETDATE())),
(10, N'Xây dựng lộ trình 6 tháng',   'images/career.svg',    1200000, 120, N'Lập kế hoạch phát triển năng lực và kinh nghiệm trong 6 tháng tới cùng chuyên viên.', 1, 'CAT01', 3, DATEADD(DAY, -12, GETDATE()));
SET IDENTITY_INSERT dbo.ConsultationPackages OFF;
GO

SET IDENTITY_INSERT dbo.Bookings ON;

INSERT INTO dbo.Bookings ([Id], [Username], [BookingDate], [Status], [Note], [FullName], [Email], [Phone], [AttachmentName], [CreatedAt]) VALUES
(1, N'student', CAST(DATEADD(DAY, -2, GETDATE()) AS DATE), 'CONFIRMED', N'Muốn được tư vấn về ngành công nghệ thông tin.', N'Sinh Viên Demo', 'student@student.edu.vn', '0900000000', NULL, DATEADD(DAY, -2, GETDATE())),
(2, N'student', CAST(DATEADD(DAY, -10, GETDATE()) AS DATE), 'DONE', N'Buổi luyện thuyết trình đã hoàn tất.', N'Sinh Viên Demo', 'student@student.edu.vn', '0900000000', NULL, DATEADD(DAY, -10, GETDATE())),
(3, N'minhanh', CAST(DATEADD(DAY, -1, GETDATE()) AS DATE), 'NEW', N'Cần chuẩn bị gấp cho kỳ thực tập.', N'Nguyễn Minh Anh', 'minhanh@student.edu.vn', '0900000000', N'cv-minhanh.pdf', DATEADD(DAY, -1, GETDATE())),
(4, N'minhanh', CAST(DATEADD(DAY, -3, GETDATE()) AS DATE), 'CONFIRMED', N'Tư vấn chọn ngành CNTT.', N'Nguyễn Minh Anh', 'minhanh@student.edu.vn', '0900000000', NULL, DATEADD(DAY, -3, GETDATE())),
(5, N'quocbao', CAST(DATEADD(DAY, -1, GETDATE()) AS DATE), 'NEW', N'Muốn luyện phỏng vấn Java backend.', N'Trần Quốc Bảo', 'quocbao@student.edu.vn', '0900000000', NULL, DATEADD(DAY, -1, GETDATE())),
(6, N'quocbao', CAST(DATEADD(DAY, -15, GETDATE()) AS DATE), 'DONE', N'Hoàn tất buổi quản lý thời gian.', N'Trần Quốc Bảo', 'quocbao@student.edu.vn', '0900000000', NULL, DATEADD(DAY, -15, GETDATE())),
(7, N'thuha', CAST(DATEADD(DAY, -6, GETDATE()) AS DATE), 'CANCELLED', N'Bận lịch học nên xin hủy.', N'Lê Thu Hà', 'thuha@student.edu.vn', '0900000000', NULL, DATEADD(DAY, -6, GETDATE())),
(8, N'thuha', CAST(DATEADD(DAY, -4, GETDATE()) AS DATE), 'CONFIRMED', N'Lộ trình 6 tháng cho mục tiêu du học.', N'Lê Thu Hà', 'thuha@student.edu.vn', '0900000000', NULL, DATEADD(DAY, -4, GETDATE())),
(9, N'student', CAST(DATEADD(DAY, -1, GETDATE()) AS DATE), 'NEW', N'Đặt thêm một buổi luyện phỏng vấn.', N'Sinh Viên Demo', 'student@student.edu.vn', '0900000000', NULL, DATEADD(DAY, -1, GETDATE()));
SET IDENTITY_INSERT dbo.Bookings OFF;
GO

SET IDENTITY_INSERT dbo.BookingDetails ON;

INSERT INTO dbo.BookingDetails ([Id], [BookingId], [PackageId], [ConsultantId], [Price], [PreferredDate], [PreferredTime], [Paid]) VALUES
(1,  1, 1,  1, 500000,  CAST(DATEADD(DAY, 3, GETDATE()) AS DATE), '09:00', 1),
(2,  1, 2,  1, 350000,  CAST(DATEADD(DAY, 3, GETDATE()) AS DATE), '10:00', 1),
(3,  2, 6,  4, 300000,  CAST(DATEADD(DAY, -5, GETDATE()) AS DATE), '14:30', 1),
(4,  3, 4,  2, 450000,  CAST(DATEADD(DAY, 5, GETDATE()) AS DATE), '14:30', 0),
(5,  4, 3,  3, 400000,  CAST(DATEADD(DAY, 2, GETDATE()) AS DATE), '08:00', 1),
(6,  5, 5,  3, 700000,  CAST(DATEADD(DAY, 4, GETDATE()) AS DATE), '09:00', 0),
(7,  6, 7,  4, 250000,  CAST(DATEADD(DAY, -8, GETDATE()) AS DATE), '10:00', 1),
(8,  7, 8,  5, 280000,  CAST(DATEADD(DAY, -1, GETDATE()) AS DATE), '15:30', 0),
(9,  8, 10, 3, 1200000, CAST(DATEADD(DAY, 6, GETDATE()) AS DATE), '13:30', 1),
(10, 9, 4,  2, 450000,  CAST(DATEADD(DAY, 7, GETDATE()) AS DATE), '16:30', 0);
SET IDENTITY_INSERT dbo.BookingDetails OFF;
GO

PRINT N'CareerPathBooking database created with sample data.';
GO
