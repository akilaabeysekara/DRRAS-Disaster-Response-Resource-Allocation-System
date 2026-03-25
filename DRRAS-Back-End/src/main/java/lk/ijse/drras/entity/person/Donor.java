package lk.ijse.drras.entity.person;

import jakarta.persistence.*;
import lk.ijse.drras.entity.aid.Donation;
import lk.ijse.drras.entity.base.BaseEntity;
import lk.ijse.drras.entity.user.User;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
public class Donor extends BaseEntity {

    @Id
    private String id;

    private String name;
    private String email;
    private String phone;
    private String address;
    private String organization;

    @OneToOne(fetch = FetchType.LAZY)
    private User user;

    @OneToMany(mappedBy = "donor", fetch = FetchType.LAZY)
    private List<Donation> donations;
}