package poly.edu.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import poly.edu.entity.Account;
import poly.edu.entity.Role;
import poly.edu.model.AccountForm;
import poly.edu.model.ChangePasswordForm;
import poly.edu.model.ProfileForm;
import poly.edu.model.SignUpForm;
import poly.edu.repository.AccountRepository;
import poly.edu.util.PasswordUtil;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public Account findById(String username) {
        return username == null ? null : accountRepository.findById(username).orElse(null);
    }

    public Account findByEmail(String email) {
        return email == null ? null : accountRepository.findByEmailIgnoreCase(email).orElse(null);
    }

    public List<Account> findAll() {
        return accountRepository.findAll(Sort.by("username").ascending());
    }

    public List<Account> findByRole(Role role) {
        return accountRepository.findByRoleOrderByUsernameAsc(role);
    }

    public Page<Account> search(String keyword, Role role, int page, int size) {
        String normalized = keyword == null || keyword.isBlank() ? null : keyword.trim();
        Pageable pageable = PageRequest.of(Math.max(page, 0), size, Sort.by("username").ascending());
        return accountRepository.search(normalized, role, pageable);
    }

    /**
     * Trả về null nếu đăng nhập thành công, ngược lại là message key lỗi.
     */
    public String authenticate(String username, String rawPassword) {
        Account account = findById(username);
        if (account == null || !PasswordUtil.matches(rawPassword, account.getPassword())) {
            return "auth.login.invalid";
        }
        if (!account.isActive()) {
            return "auth.login.inactive";
        }
        return null;
    }

    @Transactional
    public Account register(SignUpForm form) {
        if (form.getPassword() == null || !form.getPassword().equals(form.getConfirmPassword())) {
            throw new IllegalArgumentException("account.signup.passwordMismatch");
        }
        if (accountRepository.existsById(form.getUsername())) {
            throw new IllegalArgumentException("account.signup.usernameExists");
        }
        if (accountRepository.existsByEmailIgnoreCase(form.getEmail())) {
            throw new IllegalArgumentException("account.signup.emailExists");
        }
        Account account = new Account(form.getUsername(), PasswordUtil.encode(form.getPassword()),
                form.getFullName(), form.getEmail(), Role.STUDENT, true);
        return accountRepository.save(account);
    }

    @Transactional
    public Account updateProfile(String username, ProfileForm form) {
        Account account = findById(username);
        if (account == null) {
            throw new IllegalArgumentException("account.notFound");
        }
        Account byEmail = findByEmail(form.getEmail());
        if (byEmail != null && !byEmail.getUsername().equals(username)) {
            throw new IllegalArgumentException("account.profile.emailExists");
        }
        account.setFullName(form.getFullName());
        account.setEmail(form.getEmail());
        return account;
    }

    @Transactional
    public void changePassword(String username, ChangePasswordForm form) {
        Account account = findById(username);
        if (account == null) {
            throw new IllegalArgumentException("account.notFound");
        }
        if (!PasswordUtil.matches(form.getCurrentPassword(), account.getPassword())) {
            throw new IllegalArgumentException("account.changePassword.incorrect");
        }
        if (!form.getNewPassword().equals(form.getConfirmPassword())) {
            throw new IllegalArgumentException("account.changePassword.mismatch");
        }
        account.setPassword(PasswordUtil.encode(form.getNewPassword()));
    }

    /**
     * Đặt lại mật khẩu đơn giản: tạo mật khẩu mới và trả về để hiển thị một lần.
     */
    @Transactional
    public String resetPassword(String email) {
        Account account = findByEmail(email);
        if (account == null || !account.isActive()) {
            throw new IllegalArgumentException("account.forgot.notFound");
        }
        String newPassword = PasswordUtil.randomPassword(8);
        account.setPassword(PasswordUtil.encode(newPassword));
        return newPassword;
    }

    @Transactional
    public Account saveAccount(AccountForm form) {
        Account account;
        if (form.isEditing()) {
            account = findById(form.getUsername());
            if (account == null) {
                throw new IllegalArgumentException("account.notFound");
            }
        } else {
            if (accountRepository.existsById(form.getUsername())) {
                throw new IllegalArgumentException("admin.account.usernameExists");
            }
            if (form.getPassword() == null || form.getPassword().isBlank()) {
                throw new IllegalArgumentException("admin.account.password.required");
            }
            account = new Account();
            account.setUsername(form.getUsername());
            account.setCreatedAt(LocalDateTime.now());
        }

        if (form.getPassword() != null && !form.getPassword().isBlank()) {
            account.setPassword(PasswordUtil.encode(form.getPassword()));
        }
        account.setFullName(form.getFullName());
        account.setEmail(form.getEmail());
        account.setRole(form.getRole());
        account.setActive(form.isActive());
        return accountRepository.save(account);
    }

    @Transactional
    public void toggle(String username) {
        Account account = findById(username);
        if (account != null) {
            account.setActive(!account.isActive());
        }
    }

    @Transactional
    public void delete(String username) {
        accountRepository.deleteById(username);
    }

    public long countAccounts() {
        return accountRepository.count();
    }

    public long countActiveAccounts() {
        return accountRepository.countByActiveTrue();
    }

    public long countByRole(Role role) {
        return accountRepository.countByRole(role);
    }
}
