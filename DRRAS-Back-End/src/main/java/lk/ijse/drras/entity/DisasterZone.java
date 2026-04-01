package lk.ijse.drras.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class DisasterZone extends BaseEntity {

    @Id
    @Column(nullable = false, unique = true)
    private String id;

    @NotBlank
    @Column(nullable = false, length = 255)
    private String zoneName;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private DisasterEvent disasterEvent;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private GeoLocation location;
}