package poly.edu.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import poly.edu.config.AuthInterceptor;
import poly.edu.entity.Consultant;
import poly.edu.model.SessionUser;
import poly.edu.service.BookingService;
import poly.edu.service.ConsultationService;

@Controller
@RequestMapping("/consultant/schedule")
public class ConsultantScheduleController {

    private final ConsultationService consultationService;
    private final BookingService bookingService;

    public ConsultantScheduleController(ConsultationService consultationService,
                                        BookingService bookingService) {
        this.consultationService = consultationService;
        this.bookingService = bookingService;
    }

    @GetMapping({"", "/index"})
    public String index(@RequestParam(name = "consultantId", required = false) Integer consultantId,
                        HttpSession session, Model model) {
        SessionUser user = (SessionUser) session.getAttribute(AuthInterceptor.SESSION_USER);
        if (user == null) {
            return "redirect:/auth/login";
        }

        Consultant consultant;
        if (user.isAdmin() && consultantId != null) {
            consultant = consultationService.findConsultantById(consultantId);
        } else if (user.isAdmin()) {
            consultant = null;
        } else {
            consultant = consultationService.findConsultantByUsername(user.getUsername());
        }

        model.addAttribute("consultant", consultant);
        model.addAttribute("consultants", user.isAdmin() ? consultationService.findAllConsultants() : null);
        model.addAttribute("selectedConsultantId", consultantId);
        if (consultant != null) {
            model.addAttribute("details", bookingService.findScheduleForConsultant(consultant.getAccountUsername()));
        } else if (user.isAdmin()) {
            model.addAttribute("details", java.util.List.of());
        } else {
            model.addAttribute("details", java.util.List.of());
        }
        return "consultant/schedule/list";
    }
}
