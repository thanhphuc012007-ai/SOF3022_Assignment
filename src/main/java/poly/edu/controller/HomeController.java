package poly.edu.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import poly.edu.service.BookingService;
import poly.edu.service.ConsultationService;

@Controller
@RequestMapping("/home")
public class HomeController {

    private final ConsultationService consultationService;
    private final BookingService bookingService;

    public HomeController(ConsultationService consultationService, BookingService bookingService) {
        this.consultationService = consultationService;
        this.bookingService = bookingService;
    }

    private void addCommonData(Model model) {
        model.addAttribute("totalPackages", consultationService.countPackages());
        model.addAttribute("totalBookings", bookingService.count());
        model.addAttribute("totalConsultants", consultationService.countActiveConsultants());
    }

    @GetMapping({"", "/", "/index"})
    public String index(Model model) {
        addCommonData(model);
        model.addAttribute("featuredPackages", consultationService.findFeatured(3));
        model.addAttribute("newestPackages", consultationService.findNewest(3));
        model.addAttribute("mostBookedPackages", consultationService.findMostBooked(3));
        model.addAttribute("featuredConsultants", consultationService.findFeaturedConsultants(3));
        return "home/index";
    }

    @GetMapping("/about")
    public String about(Model model) {
        addCommonData(model);
        return "home/about";
    }

    @GetMapping("/help")
    public String help(Model model) {
        addCommonData(model);
        return "home/help";
    }
}
