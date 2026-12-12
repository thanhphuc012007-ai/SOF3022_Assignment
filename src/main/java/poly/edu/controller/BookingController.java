package poly.edu.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import poly.edu.config.AuthInterceptor;
import poly.edu.entity.Account;
import poly.edu.entity.Booking;
import poly.edu.entity.Consultant;
import poly.edu.entity.ConsultationPackage;
import poly.edu.model.BookingForm;
import poly.edu.model.CheckoutForm;
import poly.edu.model.SessionUser;
import poly.edu.service.AccountService;
import poly.edu.service.BookingService;
import poly.edu.service.CartService;
import poly.edu.service.ConsultationService;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/booking")
public class BookingController {

    private final ConsultationService consultationService;
    private final BookingService bookingService;
    private final CartService cartService;
    private final AccountService accountService;

    public BookingController(ConsultationService consultationService,
                             BookingService bookingService,
                             CartService cartService,
                             AccountService accountService) {
        this.consultationService = consultationService;
        this.bookingService = bookingService;
        this.cartService = cartService;
        this.accountService = accountService;
    }

    @GetMapping("/form")
    public String form(@RequestParam(name = "packageId", required = false) Integer packageId,
                       @RequestParam(name = "consultantId", required = false) Integer consultantId,
                       HttpSession session,
                       Model model) {
        SessionUser user = currentUser(session);
        if (user == null) {
            return "redirect:/auth/login";
        }
        Account account = accountService.findById(user.getUsername());
        if (account == null) {
            return "redirect:/auth/logout";
        }

        BookingForm form = new BookingForm();
        form.setFullName(account.getFullName());
        form.setEmail(account.getEmail());
        form.setPreferredDate(LocalDate.now().plusDays(1));
        form.setPreferredTime("09:00");

        if (packageId != null) {
            ConsultationPackage item = consultationService.findById(packageId);
            if (item != null) {
                form.setConsultationPackageId(item.getId());
                if (item.getConsultant() != null) {
                    form.setConsultantId(item.getConsultant().getId());
                }
            }
        }
        if (consultantId != null && consultationService.findConsultantById(consultantId) != null) {
            form.setConsultantId(consultantId);
        }
        model.addAttribute("bookingForm", form);
        addFormData(model);
        return "booking/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("bookingForm") BookingForm form,
                       BindingResult result,
                       HttpSession session,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        SessionUser user = currentUser(session);
        if (user == null) {
            return "redirect:/auth/login";
        }
        Account account = accountService.findById(user.getUsername());
        if (account == null) {
            return "redirect:/auth/logout";
        }

        ConsultationPackage item = form.getConsultationPackageId() == null
                ? null
                : consultationService.findById(form.getConsultationPackageId());
        Consultant consultant = form.getConsultantId() == null
                ? null
                : consultationService.findConsultantById(form.getConsultantId());

        if (form.getConsultationPackageId() != null && item == null) {
            result.rejectValue("consultationPackageId", "validation.package.invalid");
        }
        if (form.getConsultantId() != null && consultant == null) {
            result.rejectValue("consultantId", "validation.consultant.invalid");
        }
        if (result.hasErrors()) {
            addFormData(model);
            return "booking/form";
        }

        try {
            bookingService.createBooking(account, form);
        } catch (IllegalArgumentException ex) {
            result.reject(ex.getMessage());
            addFormData(model);
            return "booking/form";
        }
        redirectAttributes.addFlashAttribute("successKey", "booking.created");
        return "redirect:/booking/list";
    }

    @GetMapping("/checkout")
    public String checkout(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        if (currentUser(session) == null) {
            return "redirect:/auth/login";
        }
        if (cartService.getLines(session).isEmpty()) {
            redirectAttributes.addFlashAttribute("errorKey", "cart.empty");
            return "redirect:/cart/index";
        }
        model.addAttribute("checkoutForm", new CheckoutForm());
        addCheckoutData(session, model);
        return "booking/checkout";
    }

    @PostMapping("/checkout")
    public String checkout(@Valid @ModelAttribute("checkoutForm") CheckoutForm form,
                           BindingResult result,
                           HttpSession session,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        SessionUser user = currentUser(session);
        if (user == null) {
            return "redirect:/auth/login";
        }
        Account account = accountService.findById(user.getUsername());
        if (account == null) {
            return "redirect:/auth/logout";
        }
        if (cartService.getLines(session).isEmpty()) {
            redirectAttributes.addFlashAttribute("errorKey", "cart.empty");
            return "redirect:/cart/index";
        }
        if (result.hasErrors()) {
            addCheckoutData(session, model);
            return "booking/checkout";
        }
        try {
            bookingService.createFromCart(account, cartService.getItems(session), form.getNote());
            cartService.clear(session);
        } catch (IllegalArgumentException ex) {
            result.reject(ex.getMessage());
            addCheckoutData(session, model);
            return "booking/checkout";
        }
        redirectAttributes.addFlashAttribute("successKey", "booking.checkedOut");
        return "redirect:/booking/list";
    }

    @GetMapping("/list")
    public String list(HttpSession session, Model model) {
        SessionUser user = currentUser(session);
        if (user == null) {
            return "redirect:/auth/login";
        }
        model.addAttribute("bookings", bookingService.findForUser(user));
        return "booking/list";
    }

    @GetMapping("/detail/{id}")
    public String detail(@PathVariable("id") Long id, HttpSession session, Model model,
                         RedirectAttributes redirectAttributes) {
        SessionUser user = currentUser(session);
        Booking booking = bookingService.findById(id);
        if (booking == null || !bookingService.canView(booking, user)) {
            redirectAttributes.addFlashAttribute("errorKey", "booking.notFound");
            return "redirect:/booking/list";
        }
        model.addAttribute("booking", booking);
        return "booking/detail";
    }

    @PostMapping("/cancel/{id}")
    public String cancel(@PathVariable("id") Long id, HttpSession session,
                         RedirectAttributes redirectAttributes) {
        try {
            bookingService.cancel(id, currentUser(session));
            redirectAttributes.addFlashAttribute("successKey", "booking.cancelled");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorKey", ex.getMessage());
        }
        return "redirect:/booking/list";
    }

    @GetMapping("/my-packages")
    public String myPackages(HttpSession session, Model model) {
        SessionUser user = currentUser(session);
        if (user == null) {
            return "redirect:/auth/login";
        }
        model.addAttribute("packages", bookingService.findMyPackages(user.getUsername()));
        return "booking/my-packages";
    }

    private void addFormData(Model model) {
        model.addAttribute("packages", consultationService.findByCategory(null));
        model.addAttribute("consultants", consultationService.findActiveConsultants());
        model.addAttribute("timeSlots", timeSlots());
    }

    private void addCheckoutData(HttpSession session, Model model) {
        model.addAttribute("lines", cartService.getLines(session));
        model.addAttribute("total", cartService.getTotal(session));
    }

    private List<String> timeSlots() {
        return List.of("08:00", "09:00", "10:00", "11:00", "13:30", "14:30", "15:30", "16:30");
    }

    private SessionUser currentUser(HttpSession session) {
        return (SessionUser) session.getAttribute(AuthInterceptor.SESSION_USER);
    }
}
