package lk.ijse.drras.entity.shelter;

import jakarta.persistence.*;
import lk.ijse.drras.entity.base.BaseEntity;
import lk.ijse.drras.entity.person.Recipient;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class ShelterResident extends BaseEntity {

    @Id
    private String id;

    private LocalDateTime checkInTime;

    private LocalDateTime checkOutTime;

    @ManyToOne(fetch = FetchType.LAZY)
    private Shelter shelter;

    @ManyToOne(fetch = FetchType.LAZY)
    private Recipient recipient;
}
