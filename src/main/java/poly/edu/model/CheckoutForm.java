package poly.edu.model;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CheckoutForm {

    @Size(max = 255, message = "{validation.note.size}")
    private String note;
}
