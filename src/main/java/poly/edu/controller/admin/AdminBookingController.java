package poly.edu.controller.admin;

import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import poly.edu.entity.Booking;
import poly.edu.entity.BookingStatus;
import poly.edu.service.BookingService;
import poly.edu.service.ConsultationService;

import java.time.LocalDate;

@Controller
@RequestMapping("/admin/booking")
public class AdminBookingController {

    private static final int PAGE_SIZE = 10;

    private final BookingService bookingService;
    private final ConsultationService consultationService;

    public AdminBookingController(BookingService bookingService, ConsultationService consultationService) {
        this.bookingService = bookingService;
        this.consultationService = consultationService;
    }

    @GetMapping({"", "/index"})
    public String index(@RequestParam(name = "status", required = false) String status,
                        @RequestParam(name = "fromDate", required = false)
                        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
                        @RequestParam(name = "toDate", required = false)
                        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
                        @RequestParam(name = "keyword", required = false) String keyword,
                        @RequestParam(name = "consultantId", required = false) Integer consultantId,
                        @RequestParam(name = "page", defaultValue = "0") int page,
                        Model model) {
        BookingStatus statusFilter = parseStatus(status);
        Page<Booking> result = bookingService.searchForAdmin(statusFilter, fromDate, toDate, keyword,
                consultantId, Math.max(page, 0), PAGE_SIZE);
        model.addAttribute("bookings", result.getContent());
        model.addAttribute("page", result);
        model.addAttribute("currentPage", result.getNumber());
        model.addAttribute("totalPages", result.getTotalPages());
        model.addAttribute("totalItems", result.getTotalElements());
        model.addAttribute("pageSize", PAGE_SIZE);
        model.addAttribute("statuses", BookingStatus.values());
        model.addAttribute("consultants", consultationService.findAllConsultants());
        model.addAttribute("status", status);
        model.addAttribute("fromDate", fromDate);
        model.addAttribute("toDate", toDate);
        model.addAttribute("keyword", keyword);
        model.addAttribute("consultantId", consultantId);
        return "admin/booking/list";
    }

    @GetMapping("/detail/{id}")
    public String detail(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        Booking booking = bookingService.findById(id);
        if (booking == null) {
            redirectAttributes.addFlashAttribute("errorKey", "booking.notFound");
            return "redirect:/admin/booking/index";
        }
        model.addAttribute("booking", booking);
        model.addAttribute("statuses", BookingStatus.values());
        return "admin/booking/detail";
    }

    @PostMapping("/status")
    public String updateStatus(@RequestParam("id") Long id,
                               @RequestParam("status") String status,
                               RedirectAttributes redirectAttributes) {
        BookingStatus bookingStatus = parseStatus(status);
        if (bookingStatus == null) {
            redirectAttributes.addFlashAttribute("errorKey", "admin.booking.status.invalid");
            return "redirect:/admin/booking/detail/" + id;
        }
        try {
            bookingService.updateStatus(id, bookingStatus);
            redirectAttributes.addFlashAttribute("successKey", "admin.booking.updated");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorKey", ex.getMessage());
        }
        return "redirect:/admin/booking/detail/" + id;
    }

    private BookingStatus parseStatus(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return BookingStatus.valueOf(value);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
