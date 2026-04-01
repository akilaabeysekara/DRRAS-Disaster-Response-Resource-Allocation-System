package lk.ijse.drras.service.location.impl;

import lk.ijse.drras.dto.location.geolocation.*;
import lk.ijse.drras.entity.location.GeoLocation;
import lk.ijse.drras.mapper.location.GeoLocationMapper;
import lk.ijse.drras.repository.location.GeoLocationRepository;
import lk.ijse.drras.service.location.GeoLocationService;

import lk.ijse.drras.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class GeoLocationServiceImpl implements GeoLocationService {

    private final GeoLocationRepository repository;
    private final GeoLocationMapper mapper;
    private final IdGenerator idGenerator;

    @Override
    public GeoLocationResponseDTO createLocation(GeoLocationCreateDTO dto) {

        GeoLocation entity = mapper.toEntity(dto);

        // Generate ID
        String id = idGenerator.generate("geo_location", "GEO");
        entity.setId(id);

        repository.save(entity);

        return mapper.toResponseDTO(entity);
    }

    @Override
    public GeoLocationResponseDTO getLocationById(String id) {

        GeoLocation entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("GeoLocation not found: " + id));

        return mapper.toResponseDTO(entity);
    }

    @Override
    public List<GeoLocationResponseDTO> getAllLocations() {

        return mapper.toResponseDTOList(repository.findAll());
    }

    @Override
    public GeoLocationResponseDTO updateLocation(String id, GeoLocationUpdateDTO dto) {

        GeoLocation entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("GeoLocation not found: " + id));

        mapper.updateEntity(dto, entity);

        repository.save(entity);

        return mapper.toResponseDTO(entity);
    }

    @Override
    public void deleteLocation(String id) {

        if (!repository.existsById(id)) {
            throw new RuntimeException("GeoLocation not found: " + id);
        }

        repository.deleteById(id);
    }

    @Override
    public List<GeoLocationResponseDTO> getLocationsByDistrict(String district) {

        return mapper.toResponseDTOList(repository.findByDistrict(district));
    }
}