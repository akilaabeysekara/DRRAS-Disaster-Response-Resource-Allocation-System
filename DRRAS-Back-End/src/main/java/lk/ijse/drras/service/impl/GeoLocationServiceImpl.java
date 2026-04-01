package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.GeoLocationDTO;
import lk.ijse.drras.entity.GeoLocation;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.GeoLocationRepository;
import lk.ijse.drras.service.GeoLocationService;
import lk.ijse.drras.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GeoLocationServiceImpl implements GeoLocationService {

    private final GeoLocationRepository geoLocationRepository;
    private final ModelMapper modelMapper;
    private final IdGenerator idGenerator;

    //Create geo location
    @Override
    public GeoLocationDTO createGeoLocation(GeoLocationDTO dto) {

        GeoLocation geoLocation = modelMapper.map(dto, GeoLocation.class);

        geoLocation.setId(idGenerator.generate("geo_location", "GEO"));

        GeoLocation savedGeoLocation = geoLocationRepository.save(geoLocation);

        return convertToDTO(savedGeoLocation);
    }

    //Update geo location
    @Override
    public GeoLocationDTO updateGeoLocation(String id, GeoLocationDTO dto) {

        GeoLocation geoLocation = geoLocationRepository.findById(id)
                .orElseThrow(() -> new CustomException("Geo location not found"));

        //Update fields safely
        if (dto.getLatitude() != null) {
            geoLocation.setLatitude(dto.getLatitude());
        }

        if (dto.getLongitude() != null) {
            geoLocation.setLongitude(dto.getLongitude());
        }

        if (dto.getAddress() != null) {
            geoLocation.setAddress(dto.getAddress());
        }

        if (dto.getDistrict() != null) {
            geoLocation.setDistrict(dto.getDistrict());
        }

        if (dto.getProvince() != null) {
            geoLocation.setProvince(dto.getProvince());
        }

        GeoLocation updatedGeoLocation = geoLocationRepository.save(geoLocation);

        return convertToDTO(updatedGeoLocation);
    }

    //Get geo location by ID
    @Override
    public GeoLocationDTO getGeoLocationById(String id) {

        GeoLocation geoLocation = geoLocationRepository.findById(id)
                .orElseThrow(() -> new CustomException("Geo location not found"));

        return convertToDTO(geoLocation);
    }

    //Get all geo locations
    @Override
    public List<GeoLocationDTO> getAllGeoLocations() {

        return geoLocationRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    //Delete geo location
    @Override
    public void deleteGeoLocation(String id) {

        GeoLocation geoLocation = geoLocationRepository.findById(id)
                .orElseThrow(() -> new CustomException("Geo location not found"));

        geoLocationRepository.delete(geoLocation);
    }

    //Convert Entity -> DTO
    private GeoLocationDTO convertToDTO(GeoLocation geoLocation) {

        GeoLocationDTO dto = new GeoLocationDTO();

        dto.setId(geoLocation.getId());
        dto.setLatitude(geoLocation.getLatitude());
        dto.setLongitude(geoLocation.getLongitude());
        dto.setAddress(geoLocation.getAddress());
        dto.setDistrict(geoLocation.getDistrict());
        dto.setProvince(geoLocation.getProvince());
        dto.setCreatedAt(geoLocation.getCreatedAt());
        dto.setUpdatedAt(geoLocation.getUpdatedAt());

        return dto;
    }
}