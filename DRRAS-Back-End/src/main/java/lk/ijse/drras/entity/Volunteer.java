package lk.ijse.drras.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Volunteer extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;
    private String phone;
    private String email;
    private String skills;

    private Boolean approved;

    @ManyToOne(fetch = FetchType.LAZY)
    private Responder responder;

    @OneToOne(fetch = FetchType.LAZY)
    private User user;
}
