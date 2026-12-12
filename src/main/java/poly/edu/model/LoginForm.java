package poly.edu.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginForm {

    @NotBlank(message = "{validation.login.username.blank}")
    private String username;

    @NotBlank(message = "{validation.login.password.blank}")
    private String password;
}
