package lk.ijse.drras.service.shelter.impl;
import lk.ijse.drras.service.shelter.ShelterService;
import lk.ijse.drras.service.user.ActingUser;
import lk.ijse.drras.service.geo.LocationPins;


import lk.ijse.drras.dto.shelter.ShelterDTO;
import lk.ijse.drras.dto.shelter.ShelterEventDTO;
import lk.ijse.drras.entity.geo.GeoLocation;
import lk.ijse.drras.entity.shelter.Shelter;
import lk.ijse.drras.entity.shelter.ShelterEvent;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.enums.shelter.ShelterEventType;
import lk.ijse.drras.enums.shelter.ShelterStatus;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.geo.GeoLocationRepository;
import lk.ijse.drras.repository.shelter.ShelterEventRepository;
import lk.ijse.drras.repository.shelter.ShelterRepository;
import lk.ijse.drras.service.geo.GeoMath;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

@Service
@RequiredArgsConstructor
public class ShelterServiceImpl implements ShelterService {

    private final ShelterRepository shelterRepository;
    private final GeoLocationRepository geoLocationRepository;
    private final ShelterEventRepository shelterEventRepository;
    private final ActingUser actingUser;
    private final LocationPins locationPins;

    @Override
    @Transactional
    public ShelterDTO createShelter(ShelterDTO dto) {
        User actor = actingUser.require();
        GeoLocation location = geoLocationRepository.findById(parseId(dto.getLocationId(), "Location is required"))
                .orElseThrow(() -> new ResourceNotFoundException("Location not found"));
        if (dto.getCapacity() == null || dto.getCapacity() < 0) {
            throw new CustomException("Capacity must be zero or positive");
        }

        Shelter shelter = new Shelter();
        shelter.setName(requireText(dto.getName(), "Shelter name is required"));
        shelter.setCapacity(dto.getCapacity());
        shelter.setCurrentOccupancy(0);
        shelter.setContactNumber(dto.getContactNumber());
        shelter.setFacilities(blankToNull(dto.getFacilities()));
        shelter.setStatus(ShelterStatus.OPEN);
        shelter.setLocation(location);
        Shelter saved = shelterRepository.save(shelter);
        record(saved, ShelterEventType.REGISTERED, "Shelter registered.", actor);
        return toDto(saved);
    }

    @Override
    @Transactional
    public ShelterDTO updateShelter(UUID id, ShelterDTO dto) {
        User actor = actingUser.require();
        Shelter shelter = shelterRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shelter not found"));
        if (shelter.getStatus() == ShelterStatus.CLOSED) {
            throw new CustomException("Shelter details cannot change while the shelter is CLOSED");
        }

        boolean changed = false;
        if (dto.getName() != null && !dto.getName().equals(shelter.getName())) {
            shelter.setName(requireText(dto.getName(), "Shelter name is required"));
            changed = true;
        }
        if (dto.getCapacity() != null && !dto.getCapacity().equals(shelter.getCapacity())) {
            if (dto.getCapacity() < 0) {
                throw new CustomException("Capacity must be zero or positive");
            }
            if (dto.getCapacity() < shelter.getCurrentOccupancy()) {
                throw new CustomException("Shelter capacity cannot be below current occupancy");
            }
            shelter.setCapacity(dto.getCapacity());
            changed = true;
        }
        if (dto.getContactNumber() != null && !dto.getContactNumber().equals(shelter.getContactNumber())) {
            shelter.setContactNumber(dto.getContactNumber());
            changed = true;
        }
        String facilities = dto.getFacilities() == null ? shelter.getFacilities() : blankToNull(dto.getFacilities());
        if (dto.getFacilities() != null && !Objects.equals(facilities, shelter.getFacilities())) {
            shelter.setFacilities(facilities);
            changed = true;
        }
        boolean inline = LocationPins.hasInlinePin(
                dto.getLatitude(), dto.getLongitude(), dto.getAddress(), dto.getDistrict(), dto.getProvince());
        boolean differentLocation = dto.getLocationId() != null
                && !dto.getLocationId().equals(shelter.getLocation().getId().toString());
        if (inline && differentLocation) {
            throw new CustomException("Send either an existing location or inline coordinates");
        }
        if (inline) {
            shelter.setLocation(locationPins.fork(
                    dto.getLatitude(), dto.getLongitude(), dto.getAddress(), dto.getDistrict(), dto.getProvince()));
            changed = true;
        } else if (differentLocation) {
            GeoLocation location = geoLocationRepository.findById(parseId(dto.getLocationId(), "Location is required"))
                    .orElseThrow(() -> new ResourceNotFoundException("Location not found"));
            shelter.setLocation(location);
            changed = true;
        }
        if (changed) {
            shelterRepository.save(shelter);
            record(shelter, ShelterEventType.UPDATED, "Shelter details updated.", actor);
        }
        return toDto(shelter);
    }

    @Override
    @Transactional
    public ShelterDTO changeStatus(UUID id, ShelterStatus status) {
        User actor = actingUser.require();
        Shelter shelter = shelterRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shelter not found"));
        if (shelter.getStatus() == null || !shelter.getStatus().canTransitionTo(status)) {
            throw new CustomException(
                    "Invalid shelter status transition from " + shelter.getStatus() + " to " + status
            );
        }
        ShelterStatus previous = shelter.getStatus();
        shelter.setStatus(status);
        shelterRepository.save(shelter);
        record(shelter, eventFor(previous, status), messageFor(eventFor(previous, status)), actor);
        return toDto(shelter);
    }

    @Override
    @Transactional(readOnly = true)
    public ShelterDTO getShelterById(UUID id) {
        return toDto(shelterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shelter not found")));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShelterDTO> getAllShelters() {
        return shelterRepository.findAll().stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ShelterDTO> pageShelters(Pageable pageable) {
        return PageResponse.of(shelterRepository.findAll(pageable), this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShelterDTO> getAvailableShelters(
            String district,
            String province,
            Integer people,
            Double latitude,
            Double longitude,
            Double radiusKm
    ) {
        int requested = people == null ? 1 : people;
        if (requested < 1) {
            throw new CustomException("People count must be positive");
        }
        boolean radius = latitude != null || longitude != null || radiusKm != null;
        if (radius && (latitude == null || longitude == null || radiusKm == null)) {
            throw new CustomException("A radius query needs a centre and a radius");
        }
        if (radiusKm != null && (radiusKm <= 0 || radiusKm > 50)) {
            throw new CustomException("Radius must be greater than 0 and at most 50 kilometres");
        }
        List<Shelter> shelters;
        if (radius) {
            GeoMath.Box box = GeoMath.around(latitude, longitude, radiusKm);
            shelters = shelterRepository.findAvailableInBox(
                    blankToNull(district), blankToNull(province), requested,
                    box.minLatitude(), box.maxLatitude(), box.minLongitude(), box.maxLongitude()
            ).stream()
                    .filter(shelter -> GeoMath.distanceKm(
                            latitude, longitude,
                            shelter.getLocation().getLatitude(),
                            shelter.getLocation().getLongitude()) <= radiusKm)
                    .toList();
        } else {
            shelters = shelterRepository.findAvailable(blankToNull(district), blankToNull(province), requested);
        }
        return shelters.stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShelterEventDTO> getEvents(UUID id) {
        if (!shelterRepository.existsById(id)) {
            throw new ResourceNotFoundException("Shelter not found");
        }
        return shelterEventRepository.findByShelter_IdOrderByCreatedAtAscIdAsc(id).stream()
                .map(this::toEventDto)
                .toList();
    }

    @Override
    @Transactional
    public void deleteShelter(UUID id) {
        Shelter shelter = shelterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shelter not found"));
        if (shelterEventRepository.existsByShelter_Id(id)) {
            throw new CustomException("Shelter history cannot be deleted");
        }
        shelterRepository.delete(shelter);
    }

    private void record(Shelter shelter, ShelterEventType type, String message, User actor) {
        ShelterEvent event = new ShelterEvent();
        event.setEventType(type);
        event.setMessage(message);
        event.setShelter(shelter);
        event.setActor(actor);
        shelterEventRepository.save(event);
    }

    private static ShelterEventType eventFor(ShelterStatus from, ShelterStatus to) {
        if (to == ShelterStatus.SUSPENDED) {
            return ShelterEventType.SUSPENDED;
        }
        if (to == ShelterStatus.CLOSED) {
            return ShelterEventType.CLOSED;
        }
        if (from == ShelterStatus.CLOSED) {
            return ShelterEventType.REOPENED;
        }
        return ShelterEventType.OPENED;
    }

    private static String messageFor(ShelterEventType type) {
        return switch (type) {
            case REGISTERED -> "Shelter registered.";
            case UPDATED -> "Shelter details updated.";
            case OPENED -> "Shelter opened.";
            case SUSPENDED -> "Shelter suspended.";
            case CLOSED -> "Shelter closed.";
            case REOPENED -> "Shelter reopened.";
            case MIGRATED -> "Shelter migrated.";
        };
    }

    private ShelterDTO toDto(Shelter shelter) {
        ShelterDTO dto = new ShelterDTO();
        dto.setId(shelter.getId().toString());
        dto.setName(shelter.getName());
        dto.setCapacity(shelter.getCapacity());
        dto.setCurrentOccupancy(shelter.getCurrentOccupancy());
        dto.setAvailableCapacity(shelter.getCapacity() - shelter.getCurrentOccupancy());
        dto.setContactNumber(shelter.getContactNumber());
        dto.setFacilities(shelter.getFacilities());
        dto.setStatus(shelter.getStatus());
        dto.setLocationId(shelter.getLocation().getId().toString());
        dto.setDistrict(shelter.getLocation().getDistrict());
        dto.setCreatedAt(shelter.getCreatedAt());
        dto.setUpdatedAt(shelter.getUpdatedAt());
        return dto;
    }

    private ShelterEventDTO toEventDto(ShelterEvent event) {
        ShelterEventDTO dto = new ShelterEventDTO();
        dto.setId(event.getId().toString());
        dto.setEventType(event.getEventType());
        dto.setMessage(event.getMessage());
        dto.setShelterId(event.getShelter().getId().toString());
        dto.setCreatedAt(event.getCreatedAt());
        dto.setUpdatedAt(event.getUpdatedAt());
        return dto;
    }

    private static UUID parseId(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new CustomException(message);
        }
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException exception) {
            throw new CustomException(message);
        }
    }

    private static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new CustomException(message);
        }
        return value.trim();
    }

    private static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
