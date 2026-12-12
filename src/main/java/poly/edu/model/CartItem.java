package poly.edu.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Một dòng trong giỏ đặt lịch, được lưu trong HttpSession.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItem implements Serializable {

    private Integer packageId;
    private Integer consultantId;
    private LocalDate preferredDate;
    private String preferredTime;
}
