package poly.edu.controller.admin;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import poly.edu.entity.BookingStatus;
import poly.edu.entity.Role;
import poly.edu.service.AccountService;
import poly.edu.service.BookingService;
import poly.edu.service.ConsultationService;
import poly.edu.service.ReportService;

@Controller
@RequestMapping("/admin/report")
public class AdminReportController {

    private final ReportService reportService;
    private final BookingService bookingService;
    private final AccountService accountService;
    private final ConsultationService consultationService;

    public AdminReportController(ReportService reportService,
                                 BookingService bookingService,
                                 AccountService accountService,
                                 ConsultationService consultationService) {
        this.reportService = reportService;
        this.bookingService = bookingService;
        this.accountService = accountService;
        this.consultationService = consultationService;
    }

    @GetMapping({"", "/index"})
    public String index(Model model) {
        model.addAttribute("revenueByCategory", reportService.revenueByCategory());
        model.addAttribute("topCustomers", reportService.topCustomers(10));
        model.addAttribute("topConsultants", reportService.topConsultants(10));

        model.addAttribute("totalAccounts", accountService.countAccounts());
        model.addAttribute("activeAccounts", accountService.countActiveAccounts());
        model.addAttribute("students", accountService.countByRole(Role.STUDENT));
        model.addAttribute("consultantAccounts", accountService.countByRole(Role.CONSULTANT));
        model.addAttribute("totalPackages", consultationService.countPackages());
        model.addAttribute("activePackages", consultationService.countActivePackages());
        model.addAttribute("totalConsultants", consultationService.countConsultants());
        model.addAttribute("totalBookings", bookingService.count());
        model.addAttribute("newBookings", bookingService.countByStatus(BookingStatus.NEW));
        model.addAttribute("confirmedBookings", bookingService.countByStatus(BookingStatus.CONFIRMED));
        model.addAttribute("doneBookings", bookingService.countByStatus(BookingStatus.DONE));
        model.addAttribute("cancelledBookings", bookingService.countByStatus(BookingStatus.CANCELLED));
        model.addAttribute("statusCounts", bookingService.countByStatusNative());
        model.addAttribute("totalRevenue", bookingService.totalRevenue());
        model.addAttribute("totalDetails", bookingService.countDetails());
        return "admin/report/index";
    }
}
