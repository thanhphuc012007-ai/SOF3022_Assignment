# CareerPath Booking Portal

Bài tập lớn môn **Phát triển ứng dụng Web** (FPT Polytechnic) — website đặt lịch tư vấn học tập/sự nghiệp cho sinh viên.

Ứng dụng được xây dựng bằng **Spring Boot MVC + Thymeleaf + Spring Data JPA**, có đầy đủ chức năng của một mini-platform:

- Khách vãng lai xem trang chủ, danh sách gói tư vấn, chi tiết gói, tìm kiếm/lọc.
- Khách có thể thêm gói vào **giỏ đặt lịch** lưu trong session.
- Sinh viên đăng nhập, đặt lịch, thanh toán giỏ, xem/hủy lịch, quản lý hồ sơ và đổi mật khẩu.
- Chuyên viên xem lịch làm việc của mình.
- Quản trị viên CRUD loại tư vấn, gói tư vấn, chuyên viên, tài khoản; quản lý trạng thái booking; xem báo cáo thống kê.
- Giao diện song ngữ **Tiếng Việt / English**, phân quyền tập trung bằng interceptor, ghi log truy cập.

---

## 1. Công nghệ sử dụng

| Thành phần | Công nghệ |
|---|---|
| Ngôn ngữ | Java 21 |
| Framework | Spring Boot 4.1.2 (Spring MVC, Spring Data JPA, Bean Validation) |
| Template engine | Thymeleaf 3.1 |
| Database mặc định | H2 file (chạy ngay, không cần cài đặt) |
| Database nộp bài | SQL Server (`database.sql`) |
| Build tool | Maven Wrapper (`mvnw`) |
| Testing | JUnit 5, MockMvc, Spring Boot Test |
| Khác | Lombok, Hibernate Validator, i18n `messages_vi/en.properties` |

---

## 2. Chức năng chính

### 2.1. Người dùng / khách

- **Trang chủ**: giới thiệu, gói nổi bật, chuyên viên, số liệu tổng quan.
- **Gói tư vấn**: danh sách có phân trang, lọc theo loại, tìm theo từ khóa, lọc khoảng giá, sắp xếp (mới nhất / tên / giá tăng / giá giảm).
- **Chi tiết gói**: mô tả, chuyên viên, thời lượng, giá, form chọn chuyên viên – ngày – giờ để thêm vào giỏ.
- **Giỏ đặt lịch**: thêm/xóa/cập nhật từng dòng, tính tổng tiền, lưu trong `HttpSession`.
- **Đặt lịch trực tiếp**: form có validation đầy đủ (họ tên, email, số điện thoại, gói, chuyên viên, ngày, giờ, ghi chú, file đính kèm).
- **Thanh toán giỏ**: tạo một `Booking` gồm nhiều `BookingDetail`, sau đó xóa giỏ.
- **Tài khoản**: đăng ký, đăng nhập, quên mật khẩu (mô phỏng), cập nhật hồ sơ, đổi mật khẩu.
- **Lịch của tôi**: xem danh sách booking, chi tiết, hủy lịch, xem các gói đã đặt.

### 2.2. Chuyên viên

- Xem lịch làm việc theo tài khoản được liên kết (`Consultant.accountUsername`).
- Lọc lịch theo chuyên viên (với quyền admin).

### 2.3. Quản trị viên

- Dashboard thống kê: doanh thu, số booking theo trạng thái, tài khoản, gói tư vấn.
- CRUD **loại tư vấn** (kiểm tra trùng tên/mã, chặn xóa khi còn gói).
- CRUD **gói tư vấn** (upload ảnh hoặc nhập đường dẫn, bật/tắt hoạt động, phân trang/lọc/sắp xếp).
- CRUD **chuyên viên** (liên kết tài khoản đăng nhập, bật/tắt, chặn xóa khi đang có lịch).
- CRUD **tài khoản** (phân quyền, khóa/mở khóa, chặn tự xóa/tự khóa).
- Quản lý **booking**: lọc theo trạng thái, khoảng ngày, từ khóa, chuyên viên; cập nhật trạng thái.
- **Báo cáo**:
  - Doanh thu theo loại tư vấn (JPQL `GROUP BY`, `SUM`, `COUNT`, `AVG`, `MAX`, `MIN`).
  - Top khách hàng đặt nhiều nhất.
  - Top chuyên viên được đặt nhiều nhất.
  - Số lượng booking theo trạng thái bằng **Native SQL**.

### 2.4. Kỹ thuật nổi bật

- `AuthInterceptor` kiểm soát toàn bộ ma trận phân quyền URL.
- `LogInterceptor` ghi log phương thức, đường dẫn, người dùng, thời gian xử lý và quyết định cho phép/từ chối.
- Bean Validation với thông báo lỗi i18n.
- Session cart, session authentication (không dùng Spring Security để phù hợp phạm vi môn học).
- Mật khẩu băm SHA-256 kèm salt `CareerPath@2026:`.
- Upload ảnh gói tư vấn vào thư mục `uploads/packages/`, phục vụ qua `/uploads/**`.
- Chuyển ngôn ngữ bằng `?lang=vi` / `?lang=en`, giữ nguyên trang hiện tại.

---

## 3. Cấu trúc dự án

```text
Assignment/
├── database.sql                     # Script SQL Server: schema + dữ liệu mẫu
├── BAO_CAO_AI.md                    # Báo cáo sử dụng AI
├── README.md
├── pom.xml
├── mvnw / mvnw.cmd
└── src/
    ├── main/
    │   ├── java/poly/edu/
    │   │   ├── CareerPathBookingApplication.java
    │   │   ├── config/              # WebConfig, AuthInterceptor, LogInterceptor,
    │   │   │                        # GlobalModelAttributes, DataSeeder
    │   │   ├── controller/          # Home, Consultation, Cart, Booking, Auth, Account,
    │   │   │   │                    # ConsultantSchedule, System, Root
    │   │   │   └── admin/           # AdminHome, Category, Package, Consultant, Account,
    │   │   │                        # Booking, Report
    │   │   ├── entity/              # Account, Consultant, ConsultationCategory,
    │   │   │                        # ConsultationPackage, Booking, BookingDetail, enums
    │   │   ├── model/               # Form, CartItem, CartLine, SessionUser, report views
    │   │   ├── repository/          # 6 JpaRepository + derived/JPQL/native queries
    │   │   ├── service/             # Account, Consultation, Cart, Booking, Report, FileStorage
    │   │   └── util/                # PasswordUtil
    │   └── resources/
    │       ├── application.properties            # H2 mặc định
    │       ├── application-sqlserver.properties  # SQL Server
    │       ├── messages_vi.properties
    │       ├── messages_en.properties
    │       ├── static/                           # css, images
    │       └── templates/                        # Thymeleaf: home, consultation, cart,
    │                                             # booking, auth, account, consultant, admin
    └── test/
        ├── java/poly/edu/CareerPathBookingApplicationTests.java
        └── resources/application.properties      # H2 in-memory cho test
```

---

## 4. Cơ sở dữ liệu

### 4.1. Các bảng

| Bảng | Khóa chính | Quan hệ |
|---|---|---|
| `Accounts` | `Username` | 1-n với `Bookings`; 1-n với `Consultants` (qua `AccountUsername`) |
| `ConsultationCategories` | `Id` | 1-n với `ConsultationPackages` |
| `Consultants` | `Id` | n-1 với `Accounts`; 1-n với `ConsultationPackages`, `BookingDetails` |
| `ConsultationPackages` | `Id` | n-1 với `ConsultationCategories`, `Consultants`; 1-n với `BookingDetails` |
| `Bookings` | `Id` | n-1 với `Accounts`; 1-n với `BookingDetails` |
| `BookingDetails` | `Id` | n-1 với `Bookings`, `ConsultationPackages`, `Consultants` |

- `Bookings.Status` lưu enum `NEW`, `CONFIRMED`, `DONE`, `CANCELLED`.
- `Accounts.Role` lưu enum `ADMIN`, `CONSULTANT`, `STUDENT`.
- `Bookings` lưu thêm thông tin người đặt: `FullName`, `Email`, `Phone`, `AttachmentName`.
- `BookingDetails` lưu `Price`, `PreferredDate`, `PreferredTime`, `Paid`.

### 4.2. Dữ liệu mẫu

`database.sql` và `DataSeeder` tạo cùng một bộ dữ liệu:

- 9 tài khoản (1 admin, 4 sinh viên, 4 chuyên viên).
- 4 loại tư vấn: `CAT01`–`CAT04`.
- 5 chuyên viên (4 đang hoạt động, 1 tạm khóa).
- 10 gói tư vấn (9 đang mở, 1 tạm đóng).
- 9 booking với 10 chi tiết booking ở các trạng thái khác nhau.

---

## 5. Tài khoản demo

| Vai trò | Username | Password |
|---|---|---|
| Quản trị viên | `admin` | `admin123` |
| Sinh viên | `student` | `student123` |
| Sinh viên | `minhanh`, `quocbao`, `thuha` | `student123` |
| Chuyên viên | `an.nguyen`, `binh.tran`, `cuong.le`, `dung.pham` | `consultant123` |

> Mật khẩu trong database được lưu dưới dạng SHA-256 + salt, không lưu plain text.

---

## 6. Cách chạy

### 6.1. Yêu cầu

- JDK 21 trở lên.
- Không cần cài Maven (đã có Maven Wrapper).
- Không cần cài database nếu chạy cấu hình mặc định H2.

### 6.2. Chạy với H2 (khuyến nghị để demo nhanh)

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
./mvnw spring-boot:run
```

Mở trình duyệt: <http://localhost:8080>

- Ứng dụng tự tạo database file tại `./data/careerpath.mv.db`.
- Lần chạy đầu tiên, `DataSeeder` tự thêm dữ liệu mẫu.
- Muốn tạo lại dữ liệu từ đầu: dừng ứng dụng, xóa thư mục `data/`, chạy lại.
- H2 Console: <http://localhost:8080/h2-console> (JDBC URL `jdbc:h2:file:./data/careerpath`, user `sa`, mật khẩu để trống).

### 6.3. Chạy với SQL Server

1. Mở SQL Server Management Studio (SSMS), chạy file [`database.sql`](database.sql).
2. Mở `src/main/resources/application-sqlserver.properties`, cập nhật `username` / `password`.
3. Chạy:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=sqlserver"
```

> Profile `sqlserver` dùng `ddl-auto=validate`, nghĩa là schema phải được tạo trước bằng `database.sql`.

### 6.4. Chạy test

```powershell
.\mvnw.cmd test
```

Bộ test dùng H2 in-memory (`careerpath-test`) và bao phủ 29 trường hợp: render trang, đăng nhập, phân quyền, validation, giỏ hàng, checkout, CRUD admin, báo cáo, i18n.

---

## 7. Ma trận phân quyền URL

| URL | Khách vãng lai | Sinh viên | Chuyên viên | Quản trị viên |
|---|---|---|---|---|
| `/home/**`, `/consultation/**` | ✅ | ✅ | ✅ | ✅ |
| `/auth/**`, `/account/sign-up`, `/account/forgot-password` | ✅ | ✅ | ✅ | ✅ |
| `/cart/**` | ✅ | ✅ | ❌ | ❌ |
| `/booking/**` | ❌ → login | ✅ | ✅ | ✅ |
| `/account/**` (trừ sign-up/forgot) | ❌ → login | ✅ | ✅ | ✅ |
| `/consultant/schedule/**` | ❌ → login | ❌ → access denied | ✅ | ✅ |
| `/admin/**` | ❌ → login | ❌ → access denied | ❌ → access denied | ✅ |
| `/system/status`, static, `/h2-console` | ✅ | ✅ | ✅ | ✅ |

- Chưa đăng nhập → chuyển `/auth/login`, lưu URL đích để quay lại sau khi đăng nhập.
- Đã đăng nhập nhưng sai vai trò → chuyển `/auth/access-denied`.

---

## 8. Quy tắc validation chính

- Họ tên: bắt buộc, tối đa 100 ký tự.
- Email: bắt buộc, đúng định dạng.
- Số điện thoại: bắt buộc, 10–11 chữ số.
- Gói tư vấn / chuyên viên: bắt buộc.
- Ngày hẹn: bắt buộc, không ở quá khứ.
- Giờ hẹn: bắt buộc, nằm trong danh sách khung giờ.
- Ghi chú: tối đa 255 ký tự.
- Gói tư vấn: tên bắt buộc, giá > 0, thời lượng ≥ 15 phút, loại bắt buộc.
- Tài khoản: username 4–50 ký tự, đúng định dạng; email duy nhất; mật khẩu tối thiểu 6 ký tự.

---

## 9. Ghi chú triển khai

- **Upload ảnh**: ảnh lưu tại `uploads/packages/` (cấu hình `app.upload-dir`). Ảnh seed dùng `images/*.svg` trong `static/images/`.
- **i18n**: tất cả nhãn giao diện lấy từ `messages_vi.properties` / `messages_en.properties`. Thêm ngôn ngữ mới chỉ cần thêm file `messages_<locale>.properties`.
- **Bảo mật**: đây là ứng dụng phục vụ môn học, dùng session + SHA-256 có salt. Khi triển khai thực tế nên dùng Spring Security và BCrypt/Argon2.
- **Dữ liệu**: H2 dùng chế độ `MODE=MSSQLServer` để câu lệnh gần với SQL Server, giúp chuyển đổi giữa hai môi trường dễ hơn.

---

## 10. Tài liệu nộp kèm

- [`database.sql`](database.sql): tạo database, bảng, khóa chính, khóa ngoại, chỉ mục và dữ liệu mẫu cho SQL Server.
- [`BAO_CAO_AI.md`](BAO_CAO_AI.md): báo cáo quá trình sử dụng AI (công cụ, prompt, phần mã được hỗ trợ, lỗi phát hiện, phần chỉnh sửa thủ công và hạn chế).
