package poly.edu.controller.admin;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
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
import poly.edu.entity.Role;
import poly.edu.model.AccountForm;
import poly.edu.model.SessionUser;
import poly.edu.repository.BookingRepository;
import poly.edu.service.AccountService;
import poly.edu.service.ConsultationService;

@Controller
@RequestMapping("/admin/account")
public class AdminAccountController {

    private static final int PAGE_SIZE = 10;

    private final AccountService accountService;
    private final BookingRepository bookingRepository;
    private final ConsultationService consultationService;

    public AdminAccountController(AccountService accountService, BookingRepository bookingRepository,
                                  ConsultationService consultationService) {
        this.accountService = accountService;
        this.bookingRepository = bookingRepository;
        this.consultationService = consultationService;
    }

    @GetMapping({"", "/index"})
    public String index(@RequestParam(name = "keyword", required = false) String keyword,
                        @RequestParam(name = "role", required = false) String role,
                        @RequestParam(name = "page", defaultValue = "0") int page,
                        Model model) {
        Role roleFilter = parseRole(role);
        Page<Account> result = accountService.search(keyword, roleFilter, Math.max(page, 0), PAGE_SIZE);
        model.addAttribute("accounts", result.getContent());
        model.addAttribute("page", result);
        model.addAttribute("currentPage", result.getNumber());
        model.addAttribute("totalPages", result.getTotalPages());
        model.addAttribute("totalItems", result.getTotalElements());
        model.addAttribute("pageSize", PAGE_SIZE);
        model.addAttribute("keyword", keyword);
        model.addAttribute("role", role);
        model.addAttribute("roles", Role.values());
        return "admin/account/list";
    }

    @GetMapping("/create")
    public String create(Model model) {
        AccountForm form = new AccountForm();
        form.setRole(Role.STUDENT);
        form.setActive(true);
        model.addAttribute("accountForm", form);
        model.addAttribute("editing", false);
        model.addAttribute("roles", Role.values());
        return "admin/account/form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("accountForm") AccountForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        form.setEditing(false);
        if (form.getPassword() == null || form.getPassword().isBlank()) {
            result.rejectValue("password", "admin.account.password.required");
        }
        if (result.hasErrors()) {
            model.addAttribute("editing", false);
            model.addAttribute("roles", Role.values());
            return "admin/account/form";
        }
        try {
            accountService.saveAccount(form);
        } catch (IllegalArgumentException ex) {
            result.reject(ex.getMessage());
            model.addAttribute("editing", false);
            model.addAttribute("roles", Role.values());
            return "admin/account/form";
        }
        redirectAttributes.addFlashAttribute("successKey", "admin.account.created");
        return "redirect:/admin/account/index";
    }

    @GetMapping("/edit/{username}")
    public String edit(@PathVariable("username") String username, Model model,
                       RedirectAttributes redirectAttributes) {
        Account account = accountService.findById(username);
        if (account == null) {
            redirectAttributes.addFlashAttribute("errorKey", "account.notFound");
            return "redirect:/admin/account/index";
        }
        AccountForm form = new AccountForm();
        form.setUsername(account.getUsername());
        form.setFullName(account.getFullName());
        form.setEmail(account.getEmail());
        form.setRole(account.getRole());
        form.setActive(account.isActive());
        form.setEditing(true);
        model.addAttribute("accountForm", form);
        model.addAttribute("editing", true);
        model.addAttribute("roles", Role.values());
        return "admin/account/form";
    }

    @PostMapping("/update")
    public String update(@Valid @ModelAttribute("accountForm") AccountForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        form.setEditing(true);
        if (result.hasErrors()) {
            model.addAttribute("editing", true);
            model.addAttribute("roles", Role.values());
            return "admin/account/form";
        }
        try {
            accountService.saveAccount(form);
        } catch (IllegalArgumentException ex) {
            result.reject(ex.getMessage());
            model.addAttribute("editing", true);
            model.addAttribute("roles", Role.values());
            return "admin/account/form";
        }
        redirectAttributes.addFlashAttribute("successKey", "admin.account.updated");
        return "redirect:/admin/account/index";
    }

    @GetMapping("/delete/{username}")
    public String delete(@PathVariable("username") String username, HttpSession session,
                         RedirectAttributes redirectAttributes) {
        SessionUser current = (SessionUser) session.getAttribute(AuthInterceptor.SESSION_USER);
        if (current != null && current.getUsername().equalsIgnoreCase(username)) {
            redirectAttributes.addFlashAttribute("errorKey", "admin.account.delete.self");
            return "redirect:/admin/account/index";
        }
        if (bookingRepository.countByAccountUsername(username) > 0) {
            redirectAttributes.addFlashAttribute("errorKey", "admin.account.delete.inUse");
            return "redirect:/admin/account/index";
        }
        if (consultationService.findConsultantByUsername(username) != null) {
            redirectAttributes.addFlashAttribute("errorKey", "admin.account.delete.linkedConsultant");
            return "redirect:/admin/account/index";
        }
        accountService.delete(username);
        redirectAttributes.addFlashAttribute("successKey", "admin.account.deleted");
        return "redirect:/admin/account/index";
    }

    @GetMapping("/toggle/{username}")
    public String toggle(@PathVariable("username") String username, HttpSession session,
                         RedirectAttributes redirectAttributes) {
        SessionUser current = (SessionUser) session.getAttribute(AuthInterceptor.SESSION_USER);
        if (current != null && current.getUsername().equalsIgnoreCase(username)) {
            redirectAttributes.addFlashAttribute("errorKey", "admin.account.toggle.self");
            return "redirect:/admin/account/index";
        }
        accountService.toggle(username);
        redirectAttributes.addFlashAttribute("successKey", "admin.account.toggled");
        return "redirect:/admin/account/index";
    }

    private Role parseRole(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Role.valueOf(value);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
