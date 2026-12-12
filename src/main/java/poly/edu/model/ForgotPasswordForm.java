package poly.edu.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ForgotPasswordForm {

    @NotBlank(message = "{validation.account.email.blank}")
    @Email(message = "{validation.account.email.invalid}")
    private String email;
}
