package poly.edu.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import poly.edu.config.AuthInterceptor;
import poly.edu.entity.Account;
import poly.edu.model.LoginForm;
import poly.edu.model.SessionUser;
import poly.edu.service.AccountService;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final AccountService accountService;

    public AuthController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/login")
    public String loginForm(HttpSession session, Model model) {
        if (session.getAttribute(AuthInterceptor.SESSION_USER) != null) {
            return "redirect:/home/index";
        }
        model.addAttribute("loginForm", new LoginForm());
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(@Valid @ModelAttribute("loginForm") LoginForm form,
                        BindingResult result,
                        HttpSession session,
                        RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "auth/login";
        }
        String errorKey = accountService.authenticate(form.getUsername(), form.getPassword());
        if (errorKey != null) {
            result.reject(errorKey);
            return "auth/login";
        }
        Account account = accountService.findById(form.getUsername());
        session.setAttribute(AuthInterceptor.SESSION_USER, SessionUser.from(account));

        String target = (String) session.getAttribute(AuthInterceptor.REDIRECT_AFTER_LOGIN);
        session.removeAttribute(AuthInterceptor.REDIRECT_AFTER_LOGIN);
        if (target != null && target.startsWith("/") && !target.startsWith("//")) {
            return "redirect:" + target;
        }
        redirectAttributes.addFlashAttribute("successKey", "auth.login.success");
        return "redirect:/home/index";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        session.invalidate();
        redirectAttributes.addFlashAttribute("successKey", "auth.logout.success");
        return "redirect:/home/index";
    }

    @GetMapping("/access-denied")
    public String accessDenied(HttpServletRequest request) {
        return "auth/access-denied";
    }
}
