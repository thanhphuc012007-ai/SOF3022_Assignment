package poly.edu.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConsultationPackage {

    private Integer id;
    private String name;
    private String image;
    private double price;
    private int duration;
    private String description;
    private boolean active;
    private ConsultationCategory category;
    private Consultant consultant;
}
