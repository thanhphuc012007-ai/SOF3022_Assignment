package poly.edu.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import poly.edu.entity.Account;
import poly.edu.entity.Role;

import java.io.Serializable;

/**
 * Thông tin người dùng tối giản được lưu trong session sau khi đăng nhập.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SessionUser implements Serializable {

    private String username;
    private String fullName;
    private String email;
    private Role role;

    public static SessionUser from(Account account) {
        return new SessionUser(account.getUsername(), account.getFullName(),
                account.getEmail(), account.getRole());
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    public boolean isConsultant() {
        return role == Role.CONSULTANT;
    }

    public boolean isStudent() {
        return role == Role.STUDENT;
    }
}
