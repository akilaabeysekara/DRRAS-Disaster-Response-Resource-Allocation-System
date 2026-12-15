package lk.ijse.drras.dto.assistant;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssistantAnswerDTO {

    private String answer;
    private List<String> dataUsed = new ArrayList<>();
    private boolean insufficientData;
    private boolean narratedByModel;
}
