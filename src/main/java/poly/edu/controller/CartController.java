package poly.edu.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import poly.edu.service.CartService;
import poly.edu.service.ConsultationService;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;
    private final ConsultationService consultationService;

    public CartController(CartService cartService, ConsultationService consultationService) {
        this.cartService = cartService;
        this.consultationService = consultationService;
    }

    @GetMapping({"", "/index"})
    public String index(HttpSession session, Model model) {
        model.addAttribute("lines", cartService.getLines(session));
        model.addAttribute("total", cartService.getTotal(session));
        model.addAttribute("consultants", consultationService.findActiveConsultants());
        model.addAttribute("timeSlots", timeSlots());
        return "cart/index";
    }

    @GetMapping("/add/{id}")
    public String add(@PathVariable("id") Integer id,
                      @RequestParam(name = "consultantId", required = false) Integer consultantId,
                      @RequestParam(name = "preferredDate", required = false)
                      @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate preferredDate,
                      @RequestParam(name = "preferredTime", required = false) String preferredTime,
                      HttpSession session,
                      RedirectAttributes redirectAttributes) {
        try {
            cartService.add(session, id, consultantId, preferredDate, preferredTime);
            redirectAttributes.addFlashAttribute("successKey", "cart.added");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorKey", ex.getMessage());
        }
        return "redirect:/cart/index";
    }

    @PostMapping("/update")
    public String update(@RequestParam("packageId") Integer packageId,
                         @RequestParam(name = "consultantId", required = false) Integer consultantId,
                         @RequestParam(name = "preferredDate", required = false)
                         @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate preferredDate,
                         @RequestParam(name = "preferredTime", required = false) String preferredTime,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        cartService.update(session, packageId, consultantId, preferredDate, preferredTime);
        redirectAttributes.addFlashAttribute("successKey", "cart.updated");
        return "redirect:/cart/index";
    }

    @GetMapping("/remove/{id}")
    public String remove(@PathVariable("id") Integer id, HttpSession session,
                         RedirectAttributes redirectAttributes) {
        cartService.remove(session, id);
        redirectAttributes.addFlashAttribute("successKey", "cart.removed");
        return "redirect:/cart/index";
    }

    @GetMapping("/clear")
    public String clear(HttpSession session, RedirectAttributes redirectAttributes) {
        cartService.clear(session);
        redirectAttributes.addFlashAttribute("successKey", "cart.cleared");
        return "redirect:/cart/index";
    }

    @GetMapping("/checkout")
    public String checkout() {
        return "redirect:/booking/checkout";
    }

    private List<String> timeSlots() {
        return List.of("08:00", "09:00", "10:00", "11:00", "13:30", "14:30", "15:30", "16:30");
    }
}
