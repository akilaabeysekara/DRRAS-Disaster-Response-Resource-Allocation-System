package lk.ijse.drras.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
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