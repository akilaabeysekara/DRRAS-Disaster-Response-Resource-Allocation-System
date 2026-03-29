package lk.ijse.drras.mapper.person;

import lk.ijse.drras.dto.person.nationalregistry.NationalRegistryInternalDTO;
import lk.ijse.drras.dto.person.nationalregistry.NationalRegistryResponseDTO;
import lk.ijse.drras.entity.person.NationalRegistry;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class NationalRegistryMapper {

    // Entity >>>> ResponseDTO
    public NationalRegistryResponseDTO toResponseDTO(NationalRegistry entity) {

        if (entity == null) {
            return null;
        }

        return NationalRegistryResponseDTO.builder()
                .nic(entity.getNic())
                .fullName(entity.getFullName())
                .dateOfBirth(entity.getDateOfBirth())
                .gender(entity.getGender())
                .address(entity.getAddress())
                .district(entity.getDistrict())
                .phone(entity.getPhone())
                .build();
    }


    // Entity >>>> InternalDTO
    public NationalRegistryInternalDTO toInternalDTO(NationalRegistry entity) {

        if (entity == null) {
            return null;
        }

        return NationalRegistryInternalDTO.builder()
                .nic(entity.getNic())
                .fullName(entity.getFullName())
                .dateOfBirth(entity.getDateOfBirth())
                .gender(entity.getGender())
                .address(entity.getAddress())
                .district(entity.getDistrict())
                .phone(entity.getPhone())
                .build();
    }


    // InternalDTO >>>> Entity
    public NationalRegistry toEntity(NationalRegistryInternalDTO dto) {

        if (dto == null) {
            return null;
        }

        NationalRegistry entity = new NationalRegistry();

        entity.setNic(dto.getNic());
        entity.setFullName(dto.getFullName());
        entity.setDateOfBirth(dto.getDateOfBirth());
        entity.setGender(dto.getGender());
        entity.setAddress(dto.getAddress());
        entity.setDistrict(dto.getDistrict());
        entity.setPhone(dto.getPhone());

        return entity;
    }


    // Entity List >>>> ResponseDTO List
    public List<NationalRegistryResponseDTO> toResponseDTOList(List<NationalRegistry> entities) {

        return entities.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }


    // Entity List >>>> InternalDTO List
    public List<NationalRegistryInternalDTO> toInternalDTOList(List<NationalRegistry> entities) {

        return entities.stream()
                .map(this::toInternalDTO)
                .collect(Collectors.toList());
    }

}