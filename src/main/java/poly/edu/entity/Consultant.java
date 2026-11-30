package poly.edu.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Consultant {

    private Integer id;
    private String fullName;
    private String email;
    private String specialty;
    private boolean active;
}
