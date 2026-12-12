package poly.edu.controller;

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
import poly.edu.model.ChangePasswordForm;
import poly.edu.model.ForgotPasswordForm;
import poly.edu.model.ProfileForm;
import poly.edu.model.SessionUser;
import poly.edu.model.SignUpForm;
import poly.edu.service.AccountService;

@Controller
@RequestMapping("/account")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/sign-up")
    public String signUpForm(HttpSession session, Model model) {
        if (session.getAttribute(AuthInterceptor.SESSION_USER) != null) {
            return "redirect:/home/index";
        }
        model.addAttribute("signUpForm", new SignUpForm());
        return "account/sign-up";
    }

    @PostMapping("/sign-up")
    public String signUp(@Valid @ModelAttribute("signUpForm") SignUpForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (form.getPassword() != null && !form.getPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "account.signup.passwordMismatch");
        }
        if (result.hasErrors()) {
            return "account/sign-up";
        }
        try {
            accountService.register(form);
        } catch (IllegalArgumentException ex) {
            if ("account.signup.usernameExists".equals(ex.getMessage())) {
                result.rejectValue("username", ex.getMessage());
            } else if ("account.signup.emailExists".equals(ex.getMessage())) {
                result.rejectValue("email", ex.getMessage());
            } else {
                result.reject(ex.getMessage());
            }
            return "account/sign-up";
        }
        redirectAttributes.addFlashAttribute("successKey", "account.signup.success");
        return "redirect:/auth/login";
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        SessionUser user = currentUser(session);
        if (user == null) {
            return "redirect:/auth/login";
        }
        Account account = accountService.findById(user.getUsername());
        if (account == null) {
            return "redirect:/auth/logout";
        }
        ProfileForm form = new ProfileForm();
        form.setFullName(account.getFullName());
        form.setEmail(account.getEmail());
        model.addAttribute("profileForm", form);
        model.addAttribute("account", account);
        return "account/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@Valid @ModelAttribute("profileForm") ProfileForm form,
                                BindingResult result,
                                HttpSession session,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        SessionUser user = currentUser(session);
        if (user == null) {
            return "redirect:/auth/login";
        }
        if (result.hasErrors()) {
            model.addAttribute("account", accountService.findById(user.getUsername()));
            return "account/profile";
        }
        try {
            Account account = accountService.updateProfile(user.getUsername(), form);
            session.setAttribute(AuthInterceptor.SESSION_USER, SessionUser.from(account));
        } catch (IllegalArgumentException ex) {
            result.reject(ex.getMessage());
            model.addAttribute("account", accountService.findById(user.getUsername()));
            return "account/profile";
        }
        redirectAttributes.addFlashAttribute("successKey", "account.profile.updated");
        return "redirect:/account/profile";
    }

    @GetMapping("/change-password")
    public String changePasswordForm(Model model) {
        model.addAttribute("changePasswordForm", new ChangePasswordForm());
        return "account/change-password";
    }

    @PostMapping("/change-password")
    public String changePassword(@Valid @ModelAttribute("changePasswordForm") ChangePasswordForm form,
                                 BindingResult result,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        SessionUser user = currentUser(session);
        if (user == null) {
            return "redirect:/auth/login";
        }
        if (form.getNewPassword() != null && !form.getNewPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "account.changePassword.mismatch");
        }
        if (result.hasErrors()) {
            return "account/change-password";
        }
        try {
            accountService.changePassword(user.getUsername(), form);
        } catch (IllegalArgumentException ex) {
            if ("account.changePassword.incorrect".equals(ex.getMessage())) {
                result.rejectValue("currentPassword", ex.getMessage());
            } else {
                result.reject(ex.getMessage());
            }
            return "account/change-password";
        }
        redirectAttributes.addFlashAttribute("successKey", "account.changePassword.success");
        return "redirect:/account/profile";
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordForm(Model model) {
        model.addAttribute("forgotPasswordForm", new ForgotPasswordForm());
        return "account/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String forgotPassword(@Valid @ModelAttribute("forgotPasswordForm") ForgotPasswordForm form,
                                 BindingResult result,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "account/forgot-password";
        }
        try {
            String newPassword = accountService.resetPassword(form.getEmail());
            model.addAttribute("newPassword", newPassword);
            model.addAttribute("successKey", "account.forgot.success");
            model.addAttribute("forgotPasswordForm", form);
            return "account/forgot-password";
        } catch (IllegalArgumentException ex) {
            result.rejectValue("email", ex.getMessage());
            return "account/forgot-password";
        }
    }

    private SessionUser currentUser(HttpSession session) {
        return (SessionUser) session.getAttribute(AuthInterceptor.SESSION_USER);
    }
}
