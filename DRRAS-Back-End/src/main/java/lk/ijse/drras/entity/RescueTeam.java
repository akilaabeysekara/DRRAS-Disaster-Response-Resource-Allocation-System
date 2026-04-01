package lk.ijse.drras.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lk.ijse.drras.enums.TeamType;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class RescueTeam extends BaseEntity {

    @Id
    @Column(nullable = false, unique = true)
    private String id;

    @NotBlank
    @Column(nullable = false, length = 100)
    private String teamName;

    @NotBlank
    @Column(nullable = false, length = 100)
    private String organization;

    @NotBlank
    @Pattern(regexp = "^\\+?[0-9]{10}$", message = "Invalid phone number format")
    @Column(nullable = false, length = 20)
    private String phone;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TeamType teamType;
}