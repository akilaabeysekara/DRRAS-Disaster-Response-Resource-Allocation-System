package lk.ijse.drras.controller.disaster;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.disaster.disasterreport.*;
import lk.ijse.drras.service.disaster.DisasterReportService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/disaster-reports")
@RequiredArgsConstructor
public class DisasterReportController {

    private final DisasterReportService service;

    //Create disaster report
    @PostMapping
    public DisasterReportResponseDTO create(
            @Valid @RequestBody DisasterReportCreateDTO dto
    ){
        return service.createDisasterReport(dto);
    }

    //Update disaster report
    @PutMapping("/{id}")
    public DisasterReportResponseDTO update(
            @PathVariable String id,
            @Valid @RequestBody DisasterReportUpdateDTO dto
    ){
        return service.updateDisasterReport(id,dto);
    }

    //Get report by id
    @GetMapping("/{id}")
    public DisasterReportResponseDTO getById(
            @PathVariable String id
    ){
        return service.getDisasterReportById(id);
    }

    //Get all reports
    @GetMapping
    public List<DisasterReportResponseDTO> getAll(){
        return service.getAllDisasterReports();
    }

    //Delete report
    @DeleteMapping("/{id}")
    public void delete(
            @PathVariable String id
    ){
        service.deleteDisasterReport(id);
    }
}