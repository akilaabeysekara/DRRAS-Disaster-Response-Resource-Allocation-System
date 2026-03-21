package lk.ijse.drras.entity;


import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lk.ijse.drras.enums.IdType;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
public class Recipient extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;
    private String phoneNumber;
    private String address;

    @Enumerated(EnumType.STRING)
    private IdType idType;

    private String idNumber;
    private String qrCodeId;

    @OneToOne(fetch = FetchType.LAZY)
    private User user;

    @OneToMany(mappedBy = "recipient", fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<VictimRequest> requests;
}
