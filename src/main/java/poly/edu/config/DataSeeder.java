package poly.edu.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import poly.edu.entity.Account;
import poly.edu.entity.Booking;
import poly.edu.entity.BookingDetail;
import poly.edu.entity.BookingStatus;
import poly.edu.entity.Consultant;
import poly.edu.entity.ConsultationCategory;
import poly.edu.entity.ConsultationPackage;
import poly.edu.entity.Role;
import poly.edu.repository.AccountRepository;
import poly.edu.repository.BookingRepository;
import poly.edu.repository.ConsultantRepository;
import poly.edu.repository.ConsultationCategoryRepository;
import poly.edu.repository.ConsultationPackageRepository;
import poly.edu.util.PasswordUtil;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Tạo dữ liệu mẫu khi database còn trống. Dữ liệu tương ứng với database.sql.
 */
@Component
@Transactional
public class DataSeeder implements CommandLineRunner {

    private final AccountRepository accountRepository;
    private final ConsultationCategoryRepository categoryRepository;
    private final ConsultantRepository consultantRepository;
    private final ConsultationPackageRepository packageRepository;
    private final BookingRepository bookingRepository;

    public DataSeeder(AccountRepository accountRepository,
                      ConsultationCategoryRepository categoryRepository,
                      ConsultantRepository consultantRepository,
                      ConsultationPackageRepository packageRepository,
                      BookingRepository bookingRepository) {
        this.accountRepository = accountRepository;
        this.categoryRepository = categoryRepository;
        this.consultantRepository = consultantRepository;
        this.packageRepository = packageRepository;
        this.bookingRepository = bookingRepository;
    }

    @Override
    public void run(String... args) {
        if (accountRepository.count() > 0) {
            return;
        }

        Account admin = account("admin", "admin123", "Quản trị viên", "admin@careerpath.edu", Role.ADMIN);
        Account student = account("student", "student123", "Sinh Viên Demo", "student@student.edu.vn", Role.STUDENT);
        Account minhanh = account("minhanh", "student123", "Nguyễn Minh Anh", "minhanh@student.edu.vn", Role.STUDENT);
        Account quocbao = account("quocbao", "student123", "Trần Quốc Bảo", "quocbao@student.edu.vn", Role.STUDENT);
        Account thuha = account("thuha", "student123", "Lê Thu Hà", "thuha@student.edu.vn", Role.STUDENT);
        Account anAccount = account("an.nguyen", "consultant123", "Nguyễn Văn An", "an.nguyen@careerpath.edu", Role.CONSULTANT);
        Account binhAccount = account("binh.tran", "consultant123", "Trần Thị Bình", "binh.tran@careerpath.edu", Role.CONSULTANT);
        Account cuongAccount = account("cuong.le", "consultant123", "Lê Hoàng Cường", "cuong.le@careerpath.edu", Role.CONSULTANT);
        Account dungAccount = account("dung.pham", "consultant123", "Phạm Thu Dung", "dung.pham@careerpath.edu", Role.CONSULTANT);
        accountRepository.saveAll(java.util.List.of(admin, student, minhanh, quocbao, thuha,
                anAccount, binhAccount, cuongAccount, dungAccount));

        ConsultationCategory career = category("CAT01", "Định hướng nghề nghiệp");
        ConsultationCategory interview = category("CAT02", "Kỹ năng phỏng vấn");
        ConsultationCategory academic = category("CAT03", "Luyện thi và học thuật");
        ConsultationCategory softSkill = category("CAT04", "Kỹ năng mềm");
        categoryRepository.saveAll(java.util.List.of(career, interview, academic, softSkill));

        Consultant an = consultant("Nguyễn Văn An", "an.nguyen@careerpath.edu", "Định hướng nghề nghiệp", true, "an.nguyen", 40);
        Consultant binh = consultant("Trần Thị Bình", "binh.tran@careerpath.edu", "Kỹ năng phỏng vấn", true, "binh.tran", 35);
        Consultant cuong = consultant("Lê Hoàng Cường", "cuong.le@careerpath.edu", "Công nghệ thông tin", true, "cuong.le", 30);
        Consultant dung = consultant("Phạm Thu Dung", "dung.pham@careerpath.edu", "Kỹ năng mềm", true, "dung.pham", 25);
        Consultant khang = consultant("Võ Minh Khang", "khang.vo@careerpath.edu", "Học thuật", false, null, 20);
        consultantRepository.saveAll(java.util.List.of(an, binh, cuong, dung, khang));

        ConsultationPackage p1 = pkg("Định hướng nghề nghiệp 1-1", "images/career.svg", 500000, 60,
                "Tư vấn cá nhân giúp sinh viên xác định thế mạnh và lựa chọn hướng đi phù hợp.", true, career, an, 30);
        ConsultationPackage p2 = pkg("Review CV và Portfolio", "images/career.svg", 350000, 45,
                "Chuyên viên góp ý trực tiếp CV, portfolio và cách trình bày kinh nghiệm nổi bật.", true, career, an, 28);
        ConsultationPackage p3 = pkg("Chọn ngành - chọn trường", "images/career.svg", 400000, 60,
                "Phân tích điểm mạnh, sở thích và cơ hội nghề nghiệp để chọn ngành học phù hợp.", true, career, cuong, 26);
        ConsultationPackage p4 = pkg("Luyện phỏng vấn thử", "images/interview.svg", 450000, 60,
                "Mô phỏng buổi phỏng vấn thực tế và nhận phản hồi chi tiết sau buổi luyện tập.", true, interview, binh, 24);
        ConsultationPackage p5 = pkg("Phỏng vấn chuyên sâu IT", "images/interview.svg", 700000, 90,
                "Luyện phỏng vấn kỹ thuật và hành vi dành cho sinh viên ngành công nghệ thông tin.", true, interview, cuong, 22);
        ConsultationPackage p6 = pkg("Kỹ năng thuyết trình", "images/softskill.svg", 300000, 60,
                "Rèn luyện cách trình bày tự tin, xây dựng nội dung và xử lý câu hỏi trước đám đông.", true, softSkill, dung, 20);
        ConsultationPackage p7 = pkg("Quản lý thời gian và mục tiêu", "images/softskill.svg", 250000, 45,
                "Thiết lập mục tiêu học tập, lịch trình cá nhân và phương pháp tập trung hiệu quả.", true, softSkill, dung, 18);
        ConsultationPackage p8 = pkg("Phương pháp học đại học", "images/study.svg", 280000, 60,
                "Hướng dẫn ghi chú, ôn thi và kỹ năng tự học phù hợp với môi trường đại học.", true, academic, khang, 16);
        ConsultationPackage p9 = pkg("Luyện thi TOEIC cấp tốc", "images/study.svg", 600000, 90,
                "Lộ trình ôn thi TOEIC trong thời gian ngắn với tài liệu và bài tập chọn lọc.", false, academic, khang, 14);
        ConsultationPackage p10 = pkg("Xây dựng lộ trình 6 tháng", "images/career.svg", 1200000, 120,
                "Lập kế hoạch phát triển năng lực và kinh nghiệm trong 6 tháng tới cùng chuyên viên.", true, career, cuong, 12);
        packageRepository.saveAll(java.util.List.of(p1, p2, p3, p4, p5, p6, p7, p8, p9, p10));

        Booking b1 = booking(student, BookingStatus.CONFIRMED, 2, "Muốn được tư vấn về ngành công nghệ thông tin.");
        addDetail(b1, p1, an, 3, "09:00", true);
        addDetail(b1, p2, an, 3, "10:00", true);
        bookingRepository.save(b1);

        Booking b2 = booking(student, BookingStatus.DONE, 10, "Buổi luyện thuyết trình đã hoàn tất.");
        addDetail(b2, p6, dung, -5, "14:30", true);
        bookingRepository.save(b2);

        Booking b3 = booking(minhanh, BookingStatus.NEW, 1, "Cần chuẩn bị gấp cho kỳ thực tập.");
        b3.setAttachmentName("cv-minhanh.pdf");
        addDetail(b3, p4, binh, 5, "14:30", false);
        bookingRepository.save(b3);

        Booking b4 = booking(minhanh, BookingStatus.CONFIRMED, 3, "Tư vấn chọn ngành CNTT.");
        addDetail(b4, p3, cuong, 2, "08:00", true);
        bookingRepository.save(b4);

        Booking b5 = booking(quocbao, BookingStatus.NEW, 1, "Muốn luyện phỏng vấn Java backend.");
        addDetail(b5, p5, cuong, 4, "09:00", false);
        bookingRepository.save(b5);

        Booking b6 = booking(quocbao, BookingStatus.DONE, 15, "Hoàn tất buổi quản lý thời gian.");
        addDetail(b6, p7, dung, -8, "10:00", true);
        bookingRepository.save(b6);

        Booking b7 = booking(thuha, BookingStatus.CANCELLED, 6, "Bận lịch học nên xin hủy.");
        addDetail(b7, p8, khang, -1, "15:30", false);
        bookingRepository.save(b7);

        Booking b8 = booking(thuha, BookingStatus.CONFIRMED, 4, "Lộ trình 6 tháng cho mục tiêu du học.");
        addDetail(b8, p10, cuong, 6, "13:30", true);
        bookingRepository.save(b8);

        Booking b9 = booking(student, BookingStatus.NEW, 1, "Đặt thêm một buổi luyện phỏng vấn.");
        addDetail(b9, p4, binh, 7, "16:30", false);
        bookingRepository.save(b9);
    }

    private Account account(String username, String rawPassword, String fullName, String email, Role role) {
        return new Account(username, PasswordUtil.encode(rawPassword), fullName, email, role, true);
    }

    private ConsultationCategory category(String id, String name) {
        return new ConsultationCategory(id, name);
    }

    private Consultant consultant(String fullName, String email, String specialty,
                                  boolean active, String accountUsername, int createdDaysAgo) {
        Consultant consultant = new Consultant(fullName, email, specialty, active, accountUsername);
        consultant.setCreatedAt(LocalDateTime.now().minusDays(createdDaysAgo));
        return consultant;
    }

    private ConsultationPackage pkg(String name, String image, double price, int duration, String description,
                                    boolean active, ConsultationCategory category, Consultant consultant,
                                    int createdDaysAgo) {
        ConsultationPackage item = new ConsultationPackage(name, image, price, duration, description,
                active, category, consultant);
        item.setCreatedAt(LocalDateTime.now().minusDays(createdDaysAgo));
        return item;
    }

    private Booking booking(Account account, BookingStatus status, int daysAgo, String note) {
        Booking booking = new Booking();
        booking.setAccount(account);
        booking.setBookingDate(LocalDate.now().minusDays(daysAgo));
        booking.setCreatedAt(LocalDateTime.now().minusDays(daysAgo));
        booking.setStatus(status);
        booking.setNote(note);
        booking.setFullName(account.getFullName());
        booking.setEmail(account.getEmail());
        booking.setPhone("0900000000");
        return booking;
    }

    private void addDetail(Booking booking, ConsultationPackage pkg, Consultant consultant,
                           int dayOffset, String time, boolean paid) {
        BookingDetail detail = new BookingDetail(pkg, consultant, pkg.getPrice(),
                LocalDate.now().plusDays(dayOffset), time, paid);
        booking.addDetail(detail);
    }
}
