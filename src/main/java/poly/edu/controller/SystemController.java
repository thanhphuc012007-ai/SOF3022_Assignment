package poly.edu.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import poly.edu.service.BookingService;
import poly.edu.service.ConsultationService;

import java.time.LocalDateTime;

@Controller
public class SystemController {

    private final ConsultationService consultationService;
    private final BookingService bookingService;

    public SystemController(ConsultationService consultationService, BookingService bookingService) {
        this.consultationService = consultationService;
        this.bookingService = bookingService;
    }

    @GetMapping(value = "/system/status", produces = "text/plain;charset=UTF-8")
    @ResponseBody
    public String status() {
        return "CareerPath Booking Portal\n"
                + "Status: OK\n"
                + "Total packages: " + consultationService.countPackages() + "\n"
                + "Total bookings: " + bookingService.count() + "\n"
                + "Server time: " + LocalDateTime.now();
    }
}
