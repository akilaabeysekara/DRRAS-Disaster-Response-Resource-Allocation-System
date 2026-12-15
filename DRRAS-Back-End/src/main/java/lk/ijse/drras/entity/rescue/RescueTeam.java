package lk.ijse.drras.entity.rescue;
import lk.ijse.drras.entity.BaseEntity;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lk.ijse.drras.enums.rescue.TeamType;
import lombok.Getter;
import lombok.Setter;
import java.util.UUID;

@Entity
@Getter
@Setter
public class RescueTeam extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, unique = true, updatable = false)
    private UUID id;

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

    @NotNull
    @Column(nullable = false)
    private Boolean available = true;

    @NotNull
    @Positive
    @Column(nullable = false)
    private Integer capacity;
}