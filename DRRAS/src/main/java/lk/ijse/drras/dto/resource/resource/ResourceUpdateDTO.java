package lk.ijse.drras.dto.resource.resource;

import jakarta.validation.constraints.Size;
import lk.ijse.drras.enums.resource.ResourceType;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResourceUpdateDTO {

    @Size(max = 100, message = "Resource name cannot exceed 100 characters")
    private String resourceName;

    private ResourceType resourceType;

    @Size(max = 30, message = "Unit cannot exceed 30 characters")
    private String unit;

    private Long version;
}