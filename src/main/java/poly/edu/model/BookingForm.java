package poly.edu.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

@Data
public class BookingForm {

    @NotBlank(message = "{validation.fullName.blank}")
    @Size(max = 100, message = "{validation.fullName.size}")
    private String fullName;

    @NotBlank(message = "{validation.email.blank}")
    @Email(message = "{validation.email.invalid}")
    private String email;

    @NotBlank(message = "{validation.phone.blank}")
    @Pattern(regexp = "^\\d{10,11}$", message = "{validation.phone.pattern}")
    private String phone;

    @NotNull(message = "{validation.package.required}")
    private Integer consultationPackageId;

    @NotNull(message = "{validation.consultant.required}")
    private Integer consultantId;

    @NotNull(message = "{validation.date.required}")
    @FutureOrPresent(message = "{validation.date.past}")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate preferredDate;

    @NotBlank(message = "{validation.time.required}")
    private String preferredTime;

    @Size(max = 255, message = "{validation.note.size}")
    private String note;

    private MultipartFile attachment;
}
