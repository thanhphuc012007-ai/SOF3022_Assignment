package poly.edu.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import poly.edu.entity.BookingStatus;
import poly.edu.service.AccountService;
import poly.edu.service.BookingService;
import poly.edu.service.ConsultationService;

import java.time.LocalDateTime;

@Controller
public class SystemController {

    private final ConsultationService consultationService;
    private final BookingService bookingService;
    private final AccountService accountService;

    public SystemController(ConsultationService consultationService,
                            BookingService bookingService,
                            AccountService accountService) {
        this.consultationService = consultationService;
        this.bookingService = bookingService;
        this.accountService = accountService;
    }

    @GetMapping(value = "/system/status", produces = "text/plain;charset=UTF-8")
    @ResponseBody
    public String status() {
        return "CareerPath Booking Portal\n"
                + "Status: OK\n"
                + "Database: H2/SQL Server (JPA)\n"
                + "Total packages: " + consultationService.countPackages()
                + " (active: " + consultationService.countActivePackages() + ")\n"
                + "Total consultants: " + consultationService.countConsultants() + "\n"
                + "Total accounts: " + accountService.countAccounts() + "\n"
                + "Total bookings: " + bookingService.count()
                + " (NEW: " + bookingService.countByStatus(BookingStatus.NEW) + ")\n"
                + "Total revenue: " + String.format("%,.0f", bookingService.totalRevenue()) + " VND\n"
                + "Server time: " + LocalDateTime.now();
    }
}
