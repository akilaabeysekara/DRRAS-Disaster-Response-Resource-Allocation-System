package lk.ijse.drras.dto.resource.resourcerequest;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResourceRequestUpdateDTO {

    @Min(value = 1, message = "Requested quantity must be at least 1")
    private Integer requestedQuantity;

    @NotBlank(message = "Reason cannot be blank")
    private String reason;

}