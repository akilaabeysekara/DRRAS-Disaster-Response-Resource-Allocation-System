package lk.ijse.drras.dto.assistant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AIChatResponseDTO {

    private String message;
    private boolean narrated;
    private boolean narrationUnavailable;
}
