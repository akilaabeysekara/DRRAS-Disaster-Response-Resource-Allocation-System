package lk.ijse.drras.controller.rescue;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.rescue.missionvictim.MissionVictimCreateDTO;
import lk.ijse.drras.dto.rescue.missionvictim.MissionVictimResponseDTO;
import lk.ijse.drras.dto.rescue.missionvictim.MissionVictimUpdateDTO;
import lk.ijse.drras.service.rescue.MissionVictimService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/mission-victims")
@RequiredArgsConstructor
public class MissionVictimController {

    private final MissionVictimService service;


    //Create mission victim
    @PostMapping
    public MissionVictimResponseDTO create(
            @Valid @RequestBody MissionVictimCreateDTO dto
    ) {
        return service.create(dto);
    }


    //Update mission victim
    @PutMapping("/{id}")
    public MissionVictimResponseDTO update(
            @PathVariable String id,
            @Valid @RequestBody MissionVictimUpdateDTO dto
    ) {
        return service.update(id, dto);
    }


    //Get mission victim by id
    @GetMapping("/{id}")
    public MissionVictimResponseDTO getById(@PathVariable String id) {
        return service.getById(id);
    }


    //Get all mission victims
    @GetMapping
    public List<MissionVictimResponseDTO> getAll() {
        return service.getAll();
    }


    //Delete mission victim
    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        service.delete(id);
    }
}