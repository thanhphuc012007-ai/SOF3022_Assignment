# Báo cáo sử dụng AI — CareerPath Booking Portal

## 1. Thông tin chung

| Nội dung | Chi tiết |
|---|---|
| Tên bài tập | Assignment — CareerPath Booking Portal |
| Môn học | Phát triển ứng dụng Web (FPT Polytechnic) |
| Công nghệ | Spring Boot MVC, Thymeleaf, Spring Data JPA, Bean Validation, SQL Server/H2 |
| Mục tiêu | Hoàn thiện mini-platform đặt lịch tư vấn qua 3 giai đoạn: MVC cơ bản → JPA/CRUD → bảo mật, giỏ hàng, báo cáo, i18n |
| Công cụ AI chính | AI coding agent tích hợp trong OpenCode (model Big Pickle) |
| Môi trường kiểm chứng | Java 21, Maven Wrapper, H2 in-memory khi test, H2 file khi chạy demo |

> Báo cáo ghi lại trung thực quá trình dùng AI: phần nào AI hỗ trợ, lỗi nào AI phát hiện, phần nào phải chỉnh sửa thủ công và những hạn chế còn lại.

---

## 2. Công cụ và cách sử dụng AI

### 2.1. Công cụ

- **OpenCode AI coding agent**: đọc file, tìm kiếm mã nguồn, chạy lệnh Maven, chạy test, phân tích lỗi và chỉnh sửa trực tiếp trong project.
- **Maven Wrapper + JUnit 5 + MockMvc**: dùng để kiểm chứng mã do AI sinh ra, không phải công cụ AI nhưng là bước bắt buộc để xác nhận kết quả.
- **H2 Console / log ứng dụng**: kiểm tra dữ liệu và hành vi phân quyền sau khi chạy thử.

Không sử dụng AI để tạo nội dung PDF, không sao chép nguyên một project có sẵn. Toàn bộ mã được sinh trong project hiện tại, sau đó chạy compile/test và chỉnh sửa lại.

### 2.2. Quy trình làm việc với AI

1. **Đọc yêu cầu**: đưa file `Assignment.pdf` cho AI trích xuất yêu cầu, liệt kê checklist chức năng và ma trận phân quyền.
2. **Thiết kế dữ liệu**: xác định entity, quan hệ, khóa chính/khóa ngoại, enum trạng thái.
3. **Sinh mã theo từng lớp**: entity → repository → service → controller → template → i18n → test.
4. **Chạy compile/test sau mỗi nhóm thay đổi**: AI đề xuất lệnh, đọc log lỗi, sửa và chạy lại.
5. **Rà soát thủ công**: kiểm tra lại luồng nghiệp vụ, thông báo lỗi, URL, dữ liệu mẫu, bảo mật cơ bản.
6. **Đóng gói tài liệu**: viết `README.md`, `database.sql`, báo cáo AI.

### 2.3. Prompt/yêu cầu tiêu biểu

| Mục đích | Prompt/yêu cầu |
|---|---|
| Bắt đầu | “hoàn thành asm” |
| Phân tích đề | “Đọc Assignment.pdf, tóm tắt toàn bộ yêu cầu phase 1, phase 2 và mini-platform” |
| Thiết kế DB | “Sinh database.sql cho SQL Server gồm bảng, khóa chính, khóa ngoại và dữ liệu mẫu khớp với entity” |
| Bảo mật | “Cài AuthInterceptor theo ma trận URL, chưa đăng nhập thì về /auth/login, sai quyền thì về /auth/access-denied” |
| Giỏ hàng | “Giỏ hàng lưu trong HttpSession, checkout tạo Booking và BookingDetail rồi xóa giỏ” |
| Báo cáo | “Viết JPQL báo cáo doanh thu theo loại, top khách hàng, top chuyên viên; thêm một native query” |
| i18n | “Rà soát tất cả template, tìm key i18n còn thiếu và bổ sung cho vi/en” |
| Kiểm thử | “Viết test MockMvc cho login, phân quyền, booking, cart/checkout, admin CRUD, báo cáo” |
| Sửa lỗi | “Chạy mvnw test, đọc lỗi và sửa đến khi toàn bộ test pass” |

---

## 3. Các phần AI đã hỗ trợ

### 3.1. Phân tích và thiết kế

- Trích xuất yêu cầu từ PDF thành checklist.
- Đề xuất mô hình dữ liệu 6 bảng và quan hệ.
- Xác định enum `Role`, `BookingStatus`.
- Lập ma trận phân quyền URL và quy tắc validation.

### 3.2. Sinh mã nguồn

| Lớp | Nội dung AI hỗ trợ |
|---|---|
| Entity | 6 entity JPA, quan hệ `@ManyToOne`, `@OneToMany`, `@JoinColumn`, audit `createdAt` |
| Repository | 6 interface `JpaRepository`, derived query, JPQL `@Query`, `@NamedQuery`, native query |
| Service | Nghiệp vụ tài khoản, tư vấn, giỏ hàng, booking, báo cáo, lưu file |
| Controller | Public, auth, cart, booking, account, consultant schedule, admin CRUD/report |
| Validation | Form model + annotation + thông báo lỗi i18n |
| Thymeleaf | Toàn bộ giao diện: home, list/detail, form, bảng admin, báo cáo, layout fragment |
| i18n | `messages_vi.properties`, `messages_en.properties` (hơn 400 dòng mỗi file) |
| Config | `WebConfig`, `AuthInterceptor`, `LogInterceptor`, `GlobalModelAttributes`, `DataSeeder` |
| Database | `database.sql` cho SQL Server, dữ liệu mẫu khớp `DataSeeder` |
| Test | 29 test MockMvc cho các luồng chính |

### 3.3. Ví dụ mã AI hỗ trợ

**Mã hóa mật khẩu có salt:**

```java
private static final String SALT = "CareerPath@2026:";

public static String encode(String rawPassword) {
    MessageDigest digest = MessageDigest.getInstance("SHA-256");
    byte[] hash = digest.digest((SALT + rawPassword).getBytes(StandardCharsets.UTF_8));
    StringBuilder builder = new StringBuilder(hash.length * 2);
    for (byte value : hash) {
        builder.append(String.format("%02x", value));
    }
    return builder.toString();
}
```

**Kiểm soát phân quyền tập trung:**

```java
if (isPublic(path)) {
    allowed = true;
} else if (path.startsWith("/admin/")) {
    allowed = user != null && user.isAdmin();
} else if (path.startsWith("/consultant/schedule/")) {
    allowed = user != null && (user.isConsultant() || user.isAdmin());
} else if (path.startsWith("/cart/")) {
    allowed = user == null || user.isStudent();
} else if (path.startsWith("/booking/") || path.startsWith("/account/")) {
    allowed = user != null;
}
```

**Giỏ hàng trong session:**

```java
public List<CartItem> getItems(HttpSession session) {
    Object value = session.getAttribute(SESSION_CART);
    if (value instanceof List<?> list) {
        return (List<CartItem>) list;
    }
    List<CartItem> items = new ArrayList<>();
    session.setAttribute(SESSION_CART, items);
    return items;
}
```

**JPQL báo cáo doanh thu theo loại:**

```java
@Query("""
        select c.name as categoryName,
               coalesce(sum(d.price), 0) as revenue,
               count(d.id) as bookingCount,
               max(d.price) as maxPrice,
               min(d.price) as minPrice,
               avg(d.price) as avgPrice
        from BookingDetail d
        join d.pkg p
        join p.category c
        where d.booking.status <> :cancelled
        group by c.id, c.name
        order by sum(d.price) desc
        """)
List<CategoryRevenueView> findCategoryRevenue(@Param("cancelled") BookingStatus cancelled);
```

**Native SQL thống kê booking theo trạng thái:**

```java
@Query(value = """
        select b.status as status, count(*) as total
        from bookings b
        group by b.status
        order by count(*) desc
        """, nativeQuery = true)
List<StatusCountView> countByStatusNative();
```

---

## 4. Lỗi phát hiện trong quá trình phát triển và cách sửa

| # | Lỗi | Nguyên nhân | Cách sửa |
|---|---|---|---|
| 1 | Test `bookingFormRenders`, `bookingSave*` fail với HTTP 302 về `/auth/login` | Test cũ gọi `/booking/**` như trang public, nhưng `AuthInterceptor` mới bảo vệ các URL này | Tạo `MockHttpSession`, gắn `SessionUser` với role phù hợp trước khi gọi request |
| 2 | Ảnh gói tư vấn ở trang chi tiết bị sai đường dẫn | Template dùng `@{|/images/${item.image}|}` trong khi DB đã lưu `images/career.svg`, tạo thành `/images/images/career.svg` | Đổi thành `@{${item.image}}` để dùng đúng đường dẫn tương đối đã lưu |
| 3 | Form admin package không render được | `th:field="*{imageFile}"` áp lên `<input type="file">` gây lỗi binding/validation | Bỏ `th:field`, dùng `name="imageFile"` cố định; service đọc `MultipartFile` từ request |
| 4 | `TemplateInputException: Could not parse as expression: "images/career.svg"` | `th:placeholder="images/career.svg"` bị Thymeleaf hiểu là biểu thức | Đổi thành thuộc tính HTML tĩnh `placeholder="images/career.svg"` |
| 5 | Form admin consultant có placeholder `an.nguyen` bị hiểu là biểu thức | Tương tự lỗi 4 | Đổi `th:placeholder` thành `placeholder` |
| 6 | Nhiều nhãn giao diện hiện key thô hoặc thiếu bản dịch | Key i18n được dùng trong template nhưng chưa khai báo | Quét toàn bộ `#{...}`, bổ sung key cho cả `vi` và `en`; kiểm tra lại bằng script |
| 7 | Test render trang tiếng Việt fail do nội dung response bị lệch encoding | `src/test/resources/application.properties` ghi đè file chính và thiếu cấu hình UTF-8 | Thêm `spring.thymeleaf.encoding`, `spring.thymeleaf.servlet.content-type`, `server.servlet.encoding.*` cho môi trường test |
| 8 | Trang chi tiết gói lỗi khi gói không có chuyên viên | Template gọi trực tiếp `pkg.consultant.fullName` | Dùng điều kiện `pkg.consultant != null ? ... : '-'` |
| 9 | Native query báo `Table "Bookings" not found (candidates are: "bookings")` | Hibernate tạo bảng chữ thường trên H2; câu SQL viết hoa | Đổi native query sang tên bảng/cột chữ thường; SQL Server không phân biệt hoa thường nên vẫn chạy đúng |
| 10 | Test `consultationListRenders` fail dù dữ liệu tồn tại | Trang sắp xếp mới nhất nên gói id=1 nằm ở trang 2, không có trong response trang 1 | Sửa test kiểm tra gói thực sự nằm ở trang 1 (id=10) thay vì gói id=1 |

Ngoài ra, AI còn phát hiện các vấn đề nhỏ:

- Thiếu kiểm tra trùng email/username khi đăng ký và cập nhật tài khoản.
- Chặn xóa tài khoản đang có booking, chặn tự xóa/tự khóa tài khoản admin đang đăng nhập.
- Chặn xóa loại tư vấn còn gói, chặn xóa chuyên viên còn lịch.
- Chuẩn hóa thông báo lỗi validation sang key i18n thay vì hard-code tiếng Việt.

---

## 5. Phần chỉnh sửa/kiểm chứng thủ công

Mặc dù AI sinh phần lớn mã mẫu, các bước sau được thực hiện thủ công hoặc kiểm tra lại kỹ:

1. **Đối chiếu lại yêu cầu PDF** với chức năng thực tế, bổ sung phần còn thiếu (báo cáo, native query, i18n, phân quyền).
2. **Chạy compile/test thật** bằng Maven Wrapper; không chấp nhận mã chỉ “trông đúng”.
3. **Đọc lại luồng nghiệp vụ**:
   - Giỏ hàng của khách có được giữ khi đăng nhập không.
   - Checkout có tạo đúng `Booking` + nhiều `BookingDetail` không.
   - Chuyên viên chỉ thấy lịch của mình, admin thấy tất cả.
   - Hủy lịch có kiểm tra quyền sở hữu không.
4. **Rà soát bảo mật cơ bản**:
   - Không lộ mật khẩu trong DB.
   - Không cho sinh viên vào `/admin/**`.
   - Không cho guest vào `/booking/**`, `/account/**`.
5. **Kiểm tra giao diện**:
   - Đường dẫn ảnh, CSS, menu theo role.
   - Hiển thị số tiền, ngày giờ đúng định dạng.
   - Form hiển thị lỗi validation đúng field.
6. **Kiểm tra dữ liệu mẫu** khớp giữa `DataSeeder` và `database.sql`.
7. **Viết lại test cũ** cho phù hợp với cơ chế phân quyền mới; bổ sung test checkout và admin form.

---

## 6. Kết quả kiểm thử

Lệnh chạy:

```powershell
.\mvnw.cmd test
```

Kết quả gần nhất:

```text
Test set: poly.edu.CareerPathBookingApplicationTests
Tests run: 29, Failures: 0, Errors: 0, Skipped: 0
```

Các nhóm test đã bao phủ:

- Context load, i18n vi/en.
- Trang chủ, danh sách/chi tiết gói, tìm kiếm, chuyển ngôn ngữ.
- Đăng nhập đúng/sai, chặn guest vào trang cần đăng nhập.
- Chặn sinh viên vào trang admin, chặn sai vai trò.
- Validation form đặt lịch, đặt lịch thành công.
- Giỏ hàng guest, checkout khi chưa đăng nhập, checkout thành công và xóa giỏ.
- Hồ sơ, đổi mật khẩu, đăng ký, quên mật khẩu.
- Lịch chuyên viên.
- Admin CRUD loại tư vấn, render form admin, cập nhật trạng thái booking.
- Báo cáo admin (bao gồm cả native query).
- Trạng thái hệ thống.

---

## 7. Hạn chế và hướng phát triển

### 7.1. Hạn chế hiện tại

| Hạn chế | Giải thích |
|---|---|
| Xác thực bằng session, không dùng Spring Security | Phù hợp phạm vi môn học, nhưng thiếu CSRF, remember-me, OAuth2, phân quyền theo method |
| Mật khẩu dùng SHA-256 + salt cố định | Không chống được rainbow table tốt như BCrypt/Argon2; salt cố định không lý tưởng cho production |
| Quên mật khẩu chỉ mô phỏng | Không gửi email thật, không có token hết hạn |
| Thanh toán chỉ ghi nhận `Paid` | Không tích hợp cổng thanh toán thật |
| Upload file lưu cục bộ | Chưa dùng cloud storage, chưa quét virus, chưa giới hạn loại file ở tầng server |
| Chưa khóa chỗ theo thời gian thực | Hai người có thể đặt cùng chuyên viên/khung giờ; chưa có pessimistic lock hoặc unique constraint theo slot |
| Báo cáo tính trực tiếp trên DB | Với dữ liệu lớn nên dùng bảng tổng hợp hoặc cache |
| H2 chỉ để demo | Bản nộp kèm `database.sql` cho SQL Server; H2 dùng chế độ tương thích, không thay thế kiểm thử trên SQL Server thật |
| Test dùng MockMvc + H2 in-memory | Chưa có E2E trình duyệt thật, chưa test upload file thực tế |

### 7.2. Hướng phát triển

- Chuyển sang Spring Security, BCrypt/Argon2, CSRF, phân quyền theo method.
- Gửi email xác nhận/đặt lại mật khẩu bằng JavaMail + token có hạn.
- Tích hợp thanh toán (VNPay, Momo, Stripe sandbox).
- Thêm lịch trống theo chuyên viên, khóa slot bằng transaction + unique constraint.
- Lưu file trên S3/Cloudinary, kiểm tra MIME và kích thước ở server.
- Bổ sung REST API, phân trang server-side cho tất cả bảng, xuất báo cáo Excel/PDF.
- Thêm E2E test (Playwright/Selenium) và test trên SQL Server thật.

---

## 8. Kết luận

AI giúp tăng tốc đáng kể việc dựng khung project, sinh entity/repository/service/controller/template và đặc biệt hữu ích ở bước rà soát lỗi, chạy test, đối chiếu yêu cầu. Tuy nhiên, mã do AI sinh vẫn cần được đọc lại, chạy thử và chỉnh sửa:

- Nhiều lỗi chỉ xuất hiện khi render Thymeleaf hoặc chạy test thật (placeholder, file input, encoding, native SQL).
- Các quy tắc nghiệp vụ và phân quyền phải được kiểm tra thủ công theo ma trận URL.
- Những chỗ AI “đoán” theo kinh nghiệm (ví dụ đường dẫn ảnh, tên bảng native query) cần đối chiếu với dữ liệu và schema thực tế.

Bài học chính: **AI là công cụ hỗ trợ, không thay thế bước kiểm chứng**. Quy trình hiệu quả nhất là chia nhỏ yêu cầu, sinh mã theo từng lớp, chạy test ngay sau mỗi thay đổi và ghi lại lỗi – cách sửa để báo cáo minh bạch.
