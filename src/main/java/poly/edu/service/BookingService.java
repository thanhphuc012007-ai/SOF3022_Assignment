package poly.edu.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import poly.edu.entity.Account;
import poly.edu.entity.Booking;
import poly.edu.entity.BookingDetail;
import poly.edu.entity.BookingStatus;
import poly.edu.entity.Consultant;
import poly.edu.entity.ConsultationPackage;
import poly.edu.model.BookingForm;
import poly.edu.model.CartItem;
import poly.edu.model.SessionUser;
import poly.edu.model.StatusCountView;
import poly.edu.repository.BookingDetailRepository;
import poly.edu.repository.BookingRepository;
import poly.edu.repository.ConsultantRepository;
import poly.edu.repository.ConsultationPackageRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class BookingService {

    private final BookingRepository bookingRepository;
    private final BookingDetailRepository bookingDetailRepository;
    private final ConsultationPackageRepository packageRepository;
    private final ConsultantRepository consultantRepository;
    private final FileStorageService fileStorageService;

    public BookingService(BookingRepository bookingRepository,
                          BookingDetailRepository bookingDetailRepository,
                          ConsultationPackageRepository packageRepository,
                          ConsultantRepository consultantRepository,
                          FileStorageService fileStorageService) {
        this.bookingRepository = bookingRepository;
        this.bookingDetailRepository = bookingDetailRepository;
        this.packageRepository = packageRepository;
        this.consultantRepository = consultantRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional
    public Booking createBooking(Account account, BookingForm form) {
        ConsultationPackage pkg = packageRepository.findById(form.getConsultationPackageId())
                .orElseThrow(() -> new IllegalArgumentException("validation.package.invalid"));
        Consultant consultant = consultantRepository.findById(form.getConsultantId())
                .orElseThrow(() -> new IllegalArgumentException("validation.consultant.invalid"));
        if (form.getPreferredDate() == null || form.getPreferredDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("validation.date.past");
        }

        Booking booking = baseBooking(account, form.getNote());
        booking.setFullName(form.getFullName());
        booking.setEmail(form.getEmail());
        booking.setPhone(form.getPhone());
        if (form.getAttachment() != null && !form.getAttachment().isEmpty()) {
            booking.setAttachmentName(fileStorageService.storeAttachment(form.getAttachment()));
        }

        BookingDetail detail = new BookingDetail(pkg, consultant, pkg.getPrice(),
                form.getPreferredDate(), form.getPreferredTime(), false);
        booking.addDetail(detail);
        return bookingRepository.save(booking);
    }

    @Transactional
    public Booking createFromCart(Account account, List<CartItem> items, String note) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("cart.empty");
        }
        Booking booking = baseBooking(account, note);
        booking.setFullName(account.getFullName());
        booking.setEmail(account.getEmail());

        for (CartItem item : items) {
            ConsultationPackage pkg = packageRepository.findById(item.getPackageId()).orElse(null);
            if (pkg == null) {
                continue;
            }
            Consultant consultant = item.getConsultantId() == null
                    ? pkg.getConsultant()
                    : consultantRepository.findById(item.getConsultantId()).orElse(pkg.getConsultant());
            LocalDate preferredDate = item.getPreferredDate() == null
                    ? LocalDate.now().plusDays(1) : item.getPreferredDate();
            if (preferredDate.isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("validation.date.past");
            }
            BookingDetail detail = new BookingDetail(pkg, consultant, pkg.getPrice(),
                    preferredDate, item.getPreferredTime(), false);
            booking.addDetail(detail);
        }
        if (booking.getDetails().isEmpty()) {
            throw new IllegalArgumentException("cart.empty");
        }
        return bookingRepository.save(booking);
    }

    private Booking baseBooking(Account account, String note) {
        Booking booking = new Booking();
        booking.setAccount(account);
        booking.setBookingDate(LocalDate.now());
        booking.setStatus(BookingStatus.NEW);
        booking.setNote(note);
        booking.setCreatedAt(LocalDateTime.now());
        return booking;
    }

    public List<Booking> findForUser(SessionUser user) {
        if (user == null) {
            return List.of();
        }
        return switch (user.getRole()) {
            case ADMIN -> bookingRepository.findAllByOrderByCreatedAtDesc();
            case CONSULTANT -> bookingRepository.findByConsultantUsername(user.getUsername());
            default -> bookingRepository.findByAccountUsernameOrderByCreatedAtDesc(user.getUsername());
        };
    }

    public Booking findById(Long id) {
        return id == null ? null : bookingRepository.findById(id).orElse(null);
    }

    public boolean canView(Booking booking, SessionUser user) {
        if (booking == null || user == null) {
            return false;
        }
        if (user.isAdmin()) {
            return true;
        }
        if (booking.getAccount() != null
                && user.getUsername().equalsIgnoreCase(booking.getAccount().getUsername())) {
            return true;
        }
        if (user.isConsultant()) {
            return booking.getDetails().stream()
                    .map(BookingDetail::getConsultant)
                    .anyMatch(consultant -> consultant != null
                            && user.getUsername().equalsIgnoreCase(consultant.getAccountUsername()));
        }
        return false;
    }

    @Transactional
    public void cancel(Long id, SessionUser user) {
        Booking booking = findById(id);
        if (booking == null) {
            throw new IllegalArgumentException("booking.notFound");
        }
        if (!canView(booking, user)) {
            throw new IllegalArgumentException("booking.forbidden");
        }
        if (!user.isAdmin() && (booking.getAccount() == null
                || !user.getUsername().equalsIgnoreCase(booking.getAccount().getUsername()))) {
            throw new IllegalArgumentException("booking.forbidden");
        }
        if (booking.getStatus() == BookingStatus.DONE) {
            throw new IllegalArgumentException("booking.cancel.done");
        }
        booking.setStatus(BookingStatus.CANCELLED);
    }

    @Transactional
    public void updateStatus(Long id, BookingStatus status) {
        Booking booking = findById(id);
        if (booking == null) {
            throw new IllegalArgumentException("booking.notFound");
        }
        booking.setStatus(status);
    }

    public List<BookingDetail> findScheduleForConsultant(String username) {
        return bookingDetailRepository.findScheduleForConsultant(username);
    }

    public List<BookingDetail> findDetails(Long bookingId) {
        return bookingDetailRepository.findByBookingIdOrderByPreferredDateAscPreferredTimeAsc(bookingId);
    }

    public Page<Booking> searchForAdmin(BookingStatus status, LocalDate fromDate, LocalDate toDate,
                                        String keyword, Integer consultantId, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), size,
                Sort.by("createdAt").descending());
        String normalized = keyword == null || keyword.isBlank() ? null : keyword.trim();
        return bookingRepository.search(status, fromDate, toDate, normalized, consultantId, pageable);
    }

    public long count() {
        return bookingRepository.count();
    }

    public long countByStatus(BookingStatus status) {
        return bookingRepository.countByStatus(status);
    }

    public double totalRevenue() {
        Double value = bookingRepository.totalRevenue(BookingStatus.CANCELLED);
        return value == null ? 0 : value;
    }

    public List<ConsultationPackage> findMyPackages(String username) {
        return bookingDetailRepository.findMyPackages(username, BookingStatus.CANCELLED);
    }

    public long countDetails() {
        return bookingDetailRepository.countActiveDetails(BookingStatus.CANCELLED);
    }

    /**
     * Truy vấn Native SQL: số lượng booking theo trạng thái.
     */
    public List<StatusCountView> countByStatusNative() {
        return bookingRepository.countByStatusNative();
    }
}
