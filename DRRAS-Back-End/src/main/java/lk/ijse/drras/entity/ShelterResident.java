package lk.ijse.drras.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class ShelterResident extends BaseEntity {

    @Id
    private String id; // SR00001

    private LocalDateTime checkInTime;

    private LocalDateTime checkOutTime;

    @ManyToOne(fetch = FetchType.LAZY)
    private Shelter shelter;

    @ManyToOne(fetch = FetchType.LAZY)
    private Recipient recipient;
}
