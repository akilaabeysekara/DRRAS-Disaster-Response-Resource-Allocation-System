package lk.ijse.drras.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
public class ReliefCenter extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String centerName;

    @ManyToOne(fetch = FetchType.LAZY)
    private GeoLocation location;

    private String contactNumber;

    @OneToMany(mappedBy = "reliefCenter", fetch = FetchType.LAZY)
    private List<Resource> resources;
}
