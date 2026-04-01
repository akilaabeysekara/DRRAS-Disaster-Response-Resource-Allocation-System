package lk.ijse.drras.controller.aid;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.aid.reliefcenter.*;
import lk.ijse.drras.service.aid.ReliefCenterService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/relief-centers")
@RequiredArgsConstructor
public class ReliefCenterController {

    private final ReliefCenterService reliefCenterService;

    //Create relief center
    @PostMapping
    public ReliefCenterResponseDTO create(@Valid @RequestBody ReliefCenterCreateDTO dto){
        return reliefCenterService.create(dto);
    }

    //Update relief center
    @PutMapping("/{id}")
    public ReliefCenterResponseDTO update(
            @PathVariable String id,
            @Valid @RequestBody ReliefCenterUpdateDTO dto
    ){
        return reliefCenterService.update(id,dto);
    }

    //Get center by id
    @GetMapping("/{id}")
    public ReliefCenterResponseDTO getById(@PathVariable String id){
        return reliefCenterService.getById(id);
    }

    //Get all centers
    @GetMapping
    public List<ReliefCenterResponseDTO> getAll(){
        return reliefCenterService.getAll();
    }

    //Delete center
    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id){
        reliefCenterService.delete(id);
    }
}