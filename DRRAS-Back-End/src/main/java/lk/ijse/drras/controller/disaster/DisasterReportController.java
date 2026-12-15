package lk.ijse.drras.controller.disaster;

import lk.ijse.drras.dto.disaster.DisasterAssistanceReportDTO;
import lk.ijse.drras.service.disaster.DisasterReportService;
import lk.ijse.drras.util.APIResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class DisasterReportController {

    private final DisasterReportService disasterReportService;

    @GetMapping("/disasters/{disasterId}")
    public ResponseEntity<APIResponse<DisasterAssistanceReportDTO>> report(@PathVariable UUID disasterId) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Disaster assistance report retrieved successfully",
                disasterReportService.report(disasterId)
        ));
    }
}
