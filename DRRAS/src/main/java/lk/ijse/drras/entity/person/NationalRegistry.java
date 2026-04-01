package lk.ijse.drras.entity.person;

import jakarta.persistence.*;
import lk.ijse.drras.entity.base.BaseEntity;
import lombok.*;

import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NationalRegistry extends BaseEntity {

    @Id
    @Column(length = 12)
    private String nic;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false)
    private LocalDate dateOfBirth;

    private String gender;

    private String address;

    private String district;

    private String phone;
}