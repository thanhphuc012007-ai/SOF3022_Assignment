package poly.edu.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import poly.edu.entity.Role;

@Data
public class AccountForm {

    @NotBlank(message = "{validation.account.username.blank}")
    @Size(min = 4, max = 50, message = "{validation.account.username.size}")
    @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "{validation.account.username.pattern}")
    private String username;

    /**
     * Để trống khi cập nhật nghĩa là giữ nguyên mật khẩu cũ.
     */
    @Size(max = 50, message = "{validation.account.password.size}")
    private String password;

    @NotBlank(message = "{validation.account.fullName.blank}")
    @Size(max = 100, message = "{validation.account.fullName.size}")
    private String fullName;

    @NotBlank(message = "{validation.account.email.blank}")
    @Email(message = "{validation.account.email.invalid}")
    @Size(max = 100, message = "{validation.account.email.size}")
    private String email;

    @NotNull(message = "{validation.account.role.required}")
    private Role role;

    private boolean active = true;

    private boolean editing;
}
