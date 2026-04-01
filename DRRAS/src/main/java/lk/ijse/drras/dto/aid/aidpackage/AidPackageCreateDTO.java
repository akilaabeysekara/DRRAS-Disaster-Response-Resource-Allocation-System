package lk.ijse.drras.dto.aid.aidpackage;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AidPackageCreateDTO {

    @NotBlank(message = "Package name is required")
    @Size(min = 3, max = 100, message = "Package name must be between 3 and 100 characters")
    private String packageName;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;
}