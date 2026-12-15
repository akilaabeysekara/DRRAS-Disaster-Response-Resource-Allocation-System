package lk.ijse.drras.dto.assistant;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DecisionFactorDTO {

    private String factor;
    private String value;
    private String basis;
}
