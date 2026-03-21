package lk.ijse.drras.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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

    private String fullName;

    private LocalDate dateOfBirth;

    private String gender;

    private String address;

    private String district;

    private String phone;

}