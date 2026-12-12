package poly.edu.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class PackageForm {

    private Integer id;

    @NotBlank(message = "{validation.package.name.blank}")
    @Size(max = 150, message = "{validation.package.name.size}")
    private String name;

    private String image;

    private MultipartFile imageFile;

    @NotNull(message = "{validation.package.price.required}")
    @Positive(message = "{validation.package.price.positive}")
    private Double price;

    @NotNull(message = "{validation.package.duration.required}")
    @Min(value = 15, message = "{validation.package.duration.min}")
    private Integer duration;

    @Size(max = 500, message = "{validation.package.description.size}")
    private String description;

    private boolean active = true;

    @NotBlank(message = "{validation.package.category.required}")
    private String categoryId;

    @NotNull(message = "{validation.package.consultant.required}")
    private Integer consultantId;
}
