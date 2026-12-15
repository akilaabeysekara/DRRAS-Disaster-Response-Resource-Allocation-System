package lk.ijse.drras.dto.assistant;

import lombok.Getter;

import java.util.List;

/**
 * Public decision-support text. The fact brief is the only context sent to narration.
 * It must not contain operational records.
 */
@Getter
public class PublicGuidanceDTO {

    private final String recordedAnswer;
    private final String factBrief;
    private final String fallbackExplanation;
    private final List<String> dataUsed;
    private final boolean insufficientData;

    public PublicGuidanceDTO(
            String recordedAnswer,
            String factBrief,
            String fallbackExplanation,
            List<String> dataUsed,
            boolean insufficientData
    ) {
        this.recordedAnswer = recordedAnswer == null ? "" : recordedAnswer;
        this.factBrief = factBrief == null ? "" : factBrief;
        this.fallbackExplanation = fallbackExplanation == null ? "" : fallbackExplanation;
        this.dataUsed = dataUsed == null ? List.of() : List.copyOf(dataUsed);
        this.insufficientData = insufficientData;
    }
}
