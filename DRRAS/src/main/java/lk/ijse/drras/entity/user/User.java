package lk.ijse.drras.entity.user;

import jakarta.persistence.*;
import lk.ijse.drras.entity.base.BaseEntity;
import lk.ijse.drras.entity.disaster.Alert;
import lk.ijse.drras.enums.user.UserRole;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
@Table(name = "users")
public class User extends BaseEntity {

    @Id
    @Column(length = 8)
    private String id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false, length = 255)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;

    @Column(nullable = false)
    private Boolean active = true;

    @OneToMany(mappedBy = "issuedBy", fetch = FetchType.LAZY)
    private List<Alert> issuedAlerts;
}