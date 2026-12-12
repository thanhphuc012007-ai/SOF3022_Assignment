package poly.edu.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import poly.edu.entity.Consultant;
import poly.edu.entity.ConsultationPackage;

import java.time.LocalDate;

/**
 * Dòng giỏ hàng đã được làm giàu dữ liệu để hiển thị.
 */
@Getter
@AllArgsConstructor
public class CartLine {

    private final ConsultationPackage pkg;
    private final Consultant consultant;
    private final LocalDate preferredDate;
    private final String preferredTime;

    public double getSubtotal() {
        return pkg.getPrice();
    }
}
