package lk.ijse.drras.controller.disaster;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.disaster.alert.*;
import lk.ijse.drras.service.disaster.AlertService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertService alertService;

    //Create alert
    @PostMapping
    public AlertResponseDTO createAlert(@Valid @RequestBody AlertCreateDTO dto) {
        return alertService.createAlert(dto);
    }

    //Update alert
    @PutMapping("/{id}")
    public AlertResponseDTO updateAlert(
            @PathVariable String id,
            @Valid @RequestBody AlertUpdateDTO dto
    ) {
        return alertService.updateAlert(id, dto);
    }

    //Get alert by id
    @GetMapping("/{id}")
    public AlertResponseDTO getAlertById(@PathVariable String id) {
        return alertService.getAlertById(id);
    }

    //Get all alerts
    @GetMapping
    public List<AlertResponseDTO> getAllAlerts() {
        return alertService.getAllAlerts();
    }

    //Delete alert
    @DeleteMapping("/{id}")
    public void deleteAlert(@PathVariable String id) {
        alertService.deleteAlert(id);
    }

}