package lk.ijse.drras.entity.shelter;
import lk.ijse.drras.entity.BaseEntity;
import lk.ijse.drras.entity.geo.GeoLocation;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lk.ijse.drras.enums.shelter.ShelterStatus;
import lombok.Getter;
import lombok.Setter;
import java.util.UUID;

@Entity
@Getter
@Setter
public class Shelter extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, unique = true, updatable = false)
    private UUID id;

    @NotBlank
    @Column(nullable = false, length = 100)
    private String name;

    @NotNull
    @PositiveOrZero
    @Column(nullable = false)
    private Integer capacity;

    @NotNull
    @PositiveOrZero
    @Column(nullable = false)
    private Integer currentOccupancy;

    @NotBlank
    @Pattern(regexp = "^\\+?[0-9]{10}$", message = "Invalid phone number format")
    @Column(nullable = false, length = 20)
    private String contactNumber;

    @Size(max = 500)
    @Column(length = 500)
    private String facilities;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ShelterStatus status;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private GeoLocation location;
}