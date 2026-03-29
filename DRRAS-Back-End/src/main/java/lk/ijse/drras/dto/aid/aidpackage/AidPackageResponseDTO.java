package lk.ijse.drras.dto.aid.aidpackage;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class AidPackageResponseDTO {

    private String id;
    private String packageName;
    private String description;

    private int itemCount;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}