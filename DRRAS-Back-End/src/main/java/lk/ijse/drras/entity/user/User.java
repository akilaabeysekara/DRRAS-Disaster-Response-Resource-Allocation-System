package lk.ijse.drras.entity.user;

import jakarta.persistence.*;
import lk.ijse.drras.entity.disaster.Alert;
import lk.ijse.drras.entity.base.BaseEntity;
import lk.ijse.drras.enums.UserRole;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
public class User extends BaseEntity {

    @Id
    private String id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false, length = 255)
    private String password;

    @Enumerated(EnumType.STRING)
    private UserRole role;

    @Column(nullable = false)
    private Boolean active;


    @OneToMany(mappedBy = "issuedBy", fetch = FetchType.LAZY)
    private List<Alert> issuedAlerts;
}