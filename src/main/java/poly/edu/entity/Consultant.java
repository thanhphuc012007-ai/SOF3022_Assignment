package poly.edu.entity;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Consultants")
@Getter
@Setter
@NoArgsConstructor
public class Consultant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Integer id;

    @NotBlank(message = "{validation.consultant.name.blank}")
    @Size(max = 100, message = "{validation.consultant.name.size}")
    @Column(name = "FullName", length = 100, nullable = false)
    private String fullName;

    @Email(message = "{validation.consultant.email.invalid}")
    @Size(max = 100, message = "{validation.consultant.email.size}")
    @Column(name = "Email", length = 100)
    private String email;

    @NotBlank(message = "{validation.consultant.specialty.blank}")
    @Size(max = 100, message = "{validation.consultant.specialty.size}")
    @Column(name = "Specialty", length = 100)
    private String specialty;

    @Column(name = "Active", nullable = false)
    private boolean active = true;

    /**
     * Tài khoản đăng nhập của chuyên viên (nếu có). Dùng để lọc lịch được phân công.
     */
    @Size(max = 50, message = "{validation.consultant.account.size}")
    @Column(name = "AccountUsername", length = 50)
    private String accountUsername;

    @Column(name = "CreatedAt")
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "consultant")
    private List<ConsultationPackage> packages = new ArrayList<>();

    public Consultant(String fullName, String email, String specialty, boolean active, String accountUsername) {
        this.fullName = fullName;
        this.email = email;
        this.specialty = specialty;
        this.active = active;
        this.accountUsername = accountUsername;
        this.createdAt = LocalDateTime.now();
    }
}
