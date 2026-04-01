package lk.ijse.drras.entity.location;

import jakarta.persistence.*;
import lk.ijse.drras.entity.base.BaseEntity;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(indexes = {
        @Index(name="idx_geo_district", columnList="district")
})
public class GeoLocation extends BaseEntity {

    @Id
    private String id;

    @Column(nullable = false)
    private Double latitude;
    @Column(nullable = false)
    private Double longitude;

    private String address;
    private String district;
    private String province;
    private String country;
}