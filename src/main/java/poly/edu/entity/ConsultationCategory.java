package poly.edu.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ConsultationCategories")
@Getter
@Setter
@NoArgsConstructor
public class ConsultationCategory {

    @Id
    @NotBlank(message = "{validation.category.id.blank}")
    @Size(max = 20, message = "{validation.category.id.size}")
    @Column(name = "Id", length = 20, nullable = false)
    private String id;

    @NotBlank(message = "{validation.category.name.blank}")
    @Size(max = 100, message = "{validation.category.name.size}")
    @Column(name = "Name", length = 100, nullable = false)
    private String name;

    @OneToMany(mappedBy = "category")
    private List<ConsultationPackage> packages = new ArrayList<>();

    public ConsultationCategory(String id, String name) {
        this.id = id;
        this.name = name;
    }
}
