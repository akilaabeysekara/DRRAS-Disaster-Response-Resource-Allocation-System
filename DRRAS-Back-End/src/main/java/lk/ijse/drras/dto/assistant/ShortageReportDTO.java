package lk.ijse.drras.dto.assistant;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShortageReportDTO {

    private List<ShortageGroupDTO> groups = new ArrayList<>();
    private List<String> limitations = new ArrayList<>();
}
