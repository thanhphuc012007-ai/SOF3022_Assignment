package poly.edu.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ChangePasswordForm {

    @NotBlank(message = "{validation.account.currentPassword.blank}")
    private String currentPassword;

    @NotBlank(message = "{validation.account.newPassword.blank}")
    @Size(min = 6, max = 50, message = "{validation.account.password.size}")
    private String newPassword;

    @NotBlank(message = "{validation.account.confirm.blank}")
    private String confirmPassword;
}
