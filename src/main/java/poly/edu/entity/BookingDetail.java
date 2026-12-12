package poly.edu.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "BookingDetails")
@Getter
@Setter
@NoArgsConstructor
public class BookingDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "BookingId", nullable = false)
    private Booking booking;

    @ManyToOne
    @JoinColumn(name = "PackageId", nullable = false)
    private ConsultationPackage pkg;

    @ManyToOne
    @JoinColumn(name = "ConsultantId")
    private Consultant consultant;

    @Column(name = "Price", nullable = false)
    private double price;

    @Column(name = "PreferredDate", nullable = false)
    private LocalDate preferredDate;

    @Column(name = "PreferredTime", length = 20, nullable = false)
    private String preferredTime;

    @Column(name = "Paid", nullable = false)
    private boolean paid;

    public BookingDetail(ConsultationPackage pkg, Consultant consultant, double price,
                         LocalDate preferredDate, String preferredTime, boolean paid) {
        this.pkg = pkg;
        this.consultant = consultant;
        this.price = price;
        this.preferredDate = preferredDate;
        this.preferredTime = preferredTime;
        this.paid = paid;
    }
}
