package lk.ijse.drras.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Volunteer extends BaseEntity {

    @Id
    private String id;

    private String fullName;

    private String phone;

    private String email;

    @Column(columnDefinition = "TEXT")
    private String experience;

    @Column(nullable = false)
    private Boolean approved = false;

    @ManyToOne(fetch = FetchType.LAZY)
    private RescueTeam rescueTeam;

    @OneToOne(fetch = FetchType.LAZY)
    private User user;
}