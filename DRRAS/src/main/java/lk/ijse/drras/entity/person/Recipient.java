package lk.ijse.drras.entity.person;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lk.ijse.drras.entity.rescue.VictimRequest;
import lk.ijse.drras.entity.rescue.VictimRescueRecord;
import lk.ijse.drras.entity.base.BaseEntity;
import lk.ijse.drras.entity.user.User;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
public class Recipient extends BaseEntity {

    @Id
    private String id;
    private String currentAddress;

    @Column(nullable = false, unique = true)
    private String qrCodeId;

    // Link to verified citizen registry
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(unique = true)
    private NationalRegistry citizen;

    // Optional system account
    @OneToOne(fetch = FetchType.LAZY)
    private User user;

    // Requests created by this recipient
    @OneToMany(mappedBy = "recipient", fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<VictimRequest> requests;

    @OneToMany(mappedBy = "recipient", fetch = FetchType.LAZY)
    private List<VictimRescueRecord> rescueRecords;
}