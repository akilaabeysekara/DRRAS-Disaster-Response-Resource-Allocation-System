package lk.ijse.drras.service.disaster;

import lk.ijse.drras.dto.disaster.disasterzone.*;

import java.util.List;

public interface DisasterZoneService {

    DisasterZoneResponseDTO create(DisasterZoneCreateDTO dto);

    DisasterZoneResponseDTO update(String id, DisasterZoneUpdateDTO dto);

    DisasterZoneResponseDTO getById(String id);

    List<DisasterZoneResponseDTO> getAll();

    void delete(String id);

}