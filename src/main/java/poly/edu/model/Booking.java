package poly.edu.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Booking {

    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private String packageName;
    private String consultantName;
    private Date preferredDate;
    private String preferredTime;
    private String note;
    private String attachmentName;
    private String status;
    private Date createdAt;
}
