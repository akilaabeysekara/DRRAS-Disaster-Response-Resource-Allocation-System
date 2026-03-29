package lk.ijse.drras.mapper.location;

import lk.ijse.drras.dto.location.geolocation.GeoLocationCreateDTO;
import lk.ijse.drras.dto.location.geolocation.GeoLocationUpdateDTO;
import lk.ijse.drras.dto.location.geolocation.GeoLocationResponseDTO;
import lk.ijse.drras.dto.location.geolocation.GeoLocationInternalDTO;
import lk.ijse.drras.entity.location.GeoLocation;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class GeoLocationMapper {

    // CreateDTO >>>> Entity
    public GeoLocation toEntity(GeoLocationCreateDTO dto) {

        if (dto == null) {
            return null;
        }

        GeoLocation entity = new GeoLocation();

        entity.setId(dto.getId());
        entity.setLatitude(dto.getLatitude());
        entity.setLongitude(dto.getLongitude());
        entity.setAddress(dto.getAddress());
        entity.setDistrict(dto.getDistrict());
        entity.setProvince(dto.getProvince());
        entity.setCountry(dto.getCountry());

        return entity;
    }

    // Entity >>>> ResponseDTO
    public GeoLocationResponseDTO toResponseDTO(GeoLocation entity) {

        if (entity == null) {
            return null;
        }

        GeoLocationResponseDTO dto = new GeoLocationResponseDTO();

        dto.setId(entity.getId());
        dto.setLatitude(entity.getLatitude());
        dto.setLongitude(entity.getLongitude());
        dto.setAddress(entity.getAddress());
        dto.setDistrict(entity.getDistrict());
        dto.setProvince(entity.getProvince());
        dto.setCountry(entity.getCountry());

        return dto;
    }

    // Entity >>>> InternalDTO
    public GeoLocationInternalDTO toInternalDTO(GeoLocation entity) {

        if (entity == null) {
            return null;
        }

        GeoLocationInternalDTO dto = new GeoLocationInternalDTO();

        dto.setId(entity.getId());
        dto.setLatitude(entity.getLatitude());
        dto.setLongitude(entity.getLongitude());
        dto.setAddress(entity.getAddress());
        dto.setDistrict(entity.getDistrict());
        dto.setProvince(entity.getProvince());
        dto.setCountry(entity.getCountry());

        return dto;
    }

    // UpdateDTO >>>> Entity
    public void updateEntity(GeoLocationUpdateDTO dto, GeoLocation entity) {

        if (dto == null || entity == null) {
            return;
        }

        if (dto.getLatitude() != null) {
            entity.setLatitude(dto.getLatitude());
        }

        if (dto.getLongitude() != null) {
            entity.setLongitude(dto.getLongitude());
        }

        if (dto.getAddress() != null) {
            entity.setAddress(dto.getAddress());
        }

        if (dto.getDistrict() != null) {
            entity.setDistrict(dto.getDistrict());
        }

        if (dto.getProvince() != null) {
            entity.setProvince(dto.getProvince());
        }

        if (dto.getCountry() != null) {
            entity.setCountry(dto.getCountry());
        }
    }

    // Entity List >>>> ResponseDTO List
    public List<GeoLocationResponseDTO> toResponseDTOList(List<GeoLocation> entities) {

        if (entities == null) {
            return null;
        }

        return entities.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    // Entity List >>>> InternalDTO List
    public List<GeoLocationInternalDTO> toInternalDTOList(List<GeoLocation> entities) {

        if (entities == null) {
            return null;
        }

        return entities.stream()
                .map(this::toInternalDTO)
                .collect(Collectors.toList());
    }
}