package lk.ijse.drras.dto.resource.resource;

import lk.ijse.drras.enums.resource.ResourceType;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResourceInternalDTO {

    private String id;

    private String resourceName;

    private ResourceType resourceType;

    private String unit;

    private Long version;
}