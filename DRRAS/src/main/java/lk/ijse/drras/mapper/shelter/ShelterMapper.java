package lk.ijse.drras.mapper.shelter;

import lk.ijse.drras.dto.shelter.shelter.ShelterCreateDTO;
import lk.ijse.drras.dto.shelter.shelter.ShelterUpdateDTO;
import lk.ijse.drras.dto.shelter.shelter.ShelterInternalDTO;
import lk.ijse.drras.dto.shelter.shelter.ShelterResponseDTO;

import lk.ijse.drras.entity.aid.ReliefCenter;
import lk.ijse.drras.entity.location.GeoLocation;
import lk.ijse.drras.entity.shelter.EvacuationPlan;
import lk.ijse.drras.entity.shelter.Shelter;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ShelterMapper {

    // RequestDTO >>>> Entity

    public Shelter toEntity(ShelterCreateDTO dto) {

        Shelter shelter = new Shelter();

        shelter.setShelterName(dto.getShelterName());
        shelter.setCapacity(dto.getCapacity());
        shelter.setCurrentOccupancy(dto.getCurrentOccupancy());
        shelter.setContactNumber(dto.getContactNumber());
        shelter.setActive(dto.getActive());

        if (dto.getEvacuationPlanId() != null) {
            EvacuationPlan plan = new EvacuationPlan();
            plan.setId(dto.getEvacuationPlanId());
            shelter.setEvacuationPlan(plan);
        }

        if (dto.getLocationId() != null) {
            GeoLocation location = new GeoLocation();
            location.setId(dto.getLocationId());
            shelter.setLocation(location);
        }

        if (dto.getReliefCenterId() != null) {
            ReliefCenter center = new ReliefCenter();
            center.setId(dto.getReliefCenterId());
            shelter.setReliefCenter(center);
        }

        return shelter;
    }


    // Entity >>>> ResponseDTO

    public ShelterResponseDTO toResponse(Shelter shelter) {

        ShelterResponseDTO dto = new ShelterResponseDTO();

        dto.setId(shelter.getId());
        dto.setShelterName(shelter.getShelterName());
        dto.setCapacity(shelter.getCapacity());
        dto.setCurrentOccupancy(shelter.getCurrentOccupancy());
        dto.setContactNumber(shelter.getContactNumber());
        dto.setActive(shelter.getActive());

        if (shelter.getEvacuationPlan() != null) {
            dto.setEvacuationPlanId(shelter.getEvacuationPlan().getId());
        }

        if (shelter.getLocation() != null) {
            dto.setLocationId(shelter.getLocation().getId());
        }

        if (shelter.getReliefCenter() != null) {
            dto.setReliefCenterId(shelter.getReliefCenter().getId());
        }

        if (shelter.getResidents() != null) {
            dto.setResidentCount(shelter.getResidents().size());
        } else {
            dto.setResidentCount(0);
        }

        if (shelter.getRescueRecords() != null) {
            dto.setRescueRecordCount(shelter.getRescueRecords().size());
        } else {
            dto.setRescueRecordCount(0);
        }

        dto.setCreatedAt(shelter.getCreatedAt());
        dto.setUpdatedAt(shelter.getUpdatedAt());

        return dto;
    }


    // Entity >>>> Internal DTO

    public ShelterInternalDTO toDTO(Shelter shelter) {

        ShelterInternalDTO dto = new ShelterInternalDTO();

        dto.setId(shelter.getId());
        dto.setShelterName(shelter.getShelterName());
        dto.setCapacity(shelter.getCapacity());
        dto.setCurrentOccupancy(shelter.getCurrentOccupancy());
        dto.setContactNumber(shelter.getContactNumber());
        dto.setActive(shelter.getActive());

        if (shelter.getEvacuationPlan() != null) {
            dto.setEvacuationPlanId(shelter.getEvacuationPlan().getId());
        }

        if (shelter.getLocation() != null) {
            dto.setLocationId(shelter.getLocation().getId());
        }

        if (shelter.getReliefCenter() != null) {
            dto.setReliefCenterId(shelter.getReliefCenter().getId());
        }

        return dto;
    }


    // UpdateDTO >>>> Entity

    public void updateEntity(Shelter shelter, ShelterUpdateDTO dto) {

        if (dto.getShelterName() != null) {
            shelter.setShelterName(dto.getShelterName());
        }

        if (dto.getCapacity() != null) {
            shelter.setCapacity(dto.getCapacity());
        }

        if (dto.getCurrentOccupancy() != null) {
            shelter.setCurrentOccupancy(dto.getCurrentOccupancy());
        }

        if (dto.getContactNumber() != null) {
            shelter.setContactNumber(dto.getContactNumber());
        }

        if (dto.getActive() != null) {
            shelter.setActive(dto.getActive());
        }

        if (dto.getEvacuationPlanId() != null) {
            EvacuationPlan plan = new EvacuationPlan();
            plan.setId(dto.getEvacuationPlanId());
            shelter.setEvacuationPlan(plan);
        }

        if (dto.getLocationId() != null) {
            GeoLocation location = new GeoLocation();
            location.setId(dto.getLocationId());
            shelter.setLocation(location);
        }

        if (dto.getReliefCenterId() != null) {
            ReliefCenter center = new ReliefCenter();
            center.setId(dto.getReliefCenterId());
            shelter.setReliefCenter(center);
        }
    }


    // Entity List >>>> ResponseDTO List

    public List<ShelterResponseDTO> toResponseList(List<Shelter> shelters) {

        return shelters.stream()
                .map(this::toResponse)
                .toList();
    }
}