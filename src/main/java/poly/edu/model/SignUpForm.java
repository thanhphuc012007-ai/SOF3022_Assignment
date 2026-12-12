package poly.edu.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SignUpForm {

    @NotBlank(message = "{validation.account.username.blank}")
    @Size(min = 4, max = 50, message = "{validation.account.username.size}")
    @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "{validation.account.username.pattern}")
    private String username;

    @NotBlank(message = "{validation.account.password.blank}")
    @Size(min = 6, max = 50, message = "{validation.account.password.size}")
    private String password;

    @NotBlank(message = "{validation.account.confirm.blank}")
    private String confirmPassword;

    @NotBlank(message = "{validation.account.fullName.blank}")
    @Size(max = 100, message = "{validation.account.fullName.size}")
    private String fullName;

    @NotBlank(message = "{validation.account.email.blank}")
    @Email(message = "{validation.account.email.invalid}")
    @Size(max = 100, message = "{validation.account.email.size}")
    private String email;
}
