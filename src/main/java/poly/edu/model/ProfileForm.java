package poly.edu.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProfileForm {

    @NotBlank(message = "{validation.account.fullName.blank}")
    @Size(max = 100, message = "{validation.account.fullName.size}")
    private String fullName;

    @NotBlank(message = "{validation.account.email.blank}")
    @Email(message = "{validation.account.email.invalid}")
    @Size(max = 100, message = "{validation.account.email.size}")
    private String email;
}
