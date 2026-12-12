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
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ConsultationPackages")
@NamedQuery(
        name = "ConsultationPackage.findMostBooked",
        query = "select d.pkg from BookingDetail d group by d.pkg order by count(d.id) desc"
)
@Getter
@Setter
@NoArgsConstructor
public class ConsultationPackage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Integer id;

    @Column(name = "Name", length = 150, nullable = false)
    private String name;

    @Column(name = "Image", length = 255)
    private String image;

    @Column(name = "Price", nullable = false)
    private double price;

    @Column(name = "Duration", nullable = false)
    private int duration;

    @Column(name = "Description", length = 500)
    private String description;

    @Column(name = "Active", nullable = false)
    private boolean active = true;

    @ManyToOne
    @JoinColumn(name = "CategoryId", nullable = false)
    private ConsultationCategory category;

    @ManyToOne
    @JoinColumn(name = "ConsultantId")
    private Consultant consultant;

    @Column(name = "CreatedAt")
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "pkg")
    private List<BookingDetail> bookingDetails = new ArrayList<>();

    public ConsultationPackage(String name, String image, double price, int duration, String description,
                               boolean active, ConsultationCategory category, Consultant consultant) {
        this.name = name;
        this.image = image;
        this.price = price;
        this.duration = duration;
        this.description = description;
        this.active = active;
        this.category = category;
        this.consultant = consultant;
        this.createdAt = LocalDateTime.now();
    }
}
