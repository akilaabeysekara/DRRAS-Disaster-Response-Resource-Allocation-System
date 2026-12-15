package lk.ijse.drras.service.geo;
import lk.ijse.drras.service.ActingUser;


import lk.ijse.drras.dto.geo.GeoLocationDTO;
import lk.ijse.drras.dto.geo.GeoLocationEventDTO;
import lk.ijse.drras.entity.geo.GeoLocation;
import lk.ijse.drras.entity.geo.GeoLocationEvent;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.exception.ConflictException;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.disaster.DisasterEventRepository;
import lk.ijse.drras.repository.disaster.DisasterZoneRepository;
import lk.ijse.drras.repository.geo.GeoLocationEventRepository;
import lk.ijse.drras.repository.geo.GeoLocationRepository;
import lk.ijse.drras.repository.inventory.InventoryRepository;
import lk.ijse.drras.repository.shelter.ShelterRepository;
import lk.ijse.drras.repository.victim.VictimRequestRepository;
import lk.ijse.drras.repository.WeatherDataRepository;
import lk.ijse.drras.service.geo.GeoLocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GeoLocationServiceImpl implements GeoLocationService {

    private final GeoLocationRepository geoLocationRepository;
    private final GeoLocationEventRepository geoLocationEventRepository;
    private final DisasterEventRepository disasterEventRepository;
    private final DisasterZoneRepository disasterZoneRepository;
    private final ShelterRepository shelterRepository;
    private final VictimRequestRepository victimRequestRepository;
    private final WeatherDataRepository weatherDataRepository;
    private final InventoryRepository inventoryRepository;
    private final ActingUser actingUser;

    @Override
    @Transactional
    public GeoLocationDTO createGeoLocation(GeoLocationDTO dto) {
        requireCoordinate(dto.getLatitude(), dto.getLongitude());
        requireText(dto.getAddress(), dto.getDistrict(), dto.getProvince());

        GeoLocation geoLocation = new GeoLocation();
        geoLocation.setLatitude(dto.getLatitude());
        geoLocation.setLongitude(dto.getLongitude());
        geoLocation.setAddress(dto.getAddress().trim());
        geoLocation.setDistrict(dto.getDistrict().trim());
        geoLocation.setProvince(dto.getProvince().trim());
        return convertToDTO(geoLocationRepository.save(geoLocation));
    }

    @Override
    @Transactional
    public GeoLocationDTO updateGeoLocation(UUID id, GeoLocationDTO dto) {
        GeoLocation geoLocation = geoLocationRepository.findById(id)
                .orElseThrow(() -> new CustomException("Geo location not found"));

        Double nextLatitude = dto.getLatitude() != null ? dto.getLatitude() : geoLocation.getLatitude();
        Double nextLongitude = dto.getLongitude() != null ? dto.getLongitude() : geoLocation.getLongitude();
        requireCoordinate(nextLatitude, nextLongitude);
        String nextAddress = dto.getAddress() != null ? requirePiece(dto.getAddress(), "Address is required") : geoLocation.getAddress();
        String nextDistrict = dto.getDistrict() != null ? requirePiece(dto.getDistrict(), "District is required") : geoLocation.getDistrict();
        String nextProvince = dto.getProvince() != null ? requirePiece(dto.getProvince(), "Province is required") : geoLocation.getProvince();
        requireText(nextAddress, nextDistrict, nextProvince);

        boolean coordinatesChanged = !sameNumber(geoLocation.getLatitude(), nextLatitude)
                || !sameNumber(geoLocation.getLongitude(), nextLongitude);
        boolean textChanged = !geoLocation.getAddress().equals(nextAddress)
                || !geoLocation.getDistrict().equals(nextDistrict)
                || !geoLocation.getProvince().equals(nextProvince);
        if (!coordinatesChanged && !textChanged) {
            return convertToDTO(geoLocation);
        }

        long references = referenceCount(id);
        if (coordinatesChanged && references >= 2) {
            throw new ConflictException(
                    "A shared location's coordinates cannot be changed. Move the individual record instead."
            );
        }
        if (textChanged && references >= 2) {
            if (!Boolean.TRUE.equals(dto.getConfirmSharedUpdate())) {
                throw new CustomException("Shared location address changes require administrator confirmation");
            }
            if (!isAdmin()) {
                throw new AccessDeniedException("Only an administrator can update a shared location address");
            }
        }

        User actor = actingUser.require();
        String reason = requireReason(dto.getReason());
        GeoLocationEvent event = new GeoLocationEvent();
        event.setPreviousLatitude(geoLocation.getLatitude());
        event.setPreviousLongitude(geoLocation.getLongitude());
        event.setPreviousAddress(geoLocation.getAddress());
        event.setPreviousDistrict(geoLocation.getDistrict());
        event.setPreviousProvince(geoLocation.getProvince());
        event.setNewLatitude(nextLatitude);
        event.setNewLongitude(nextLongitude);
        event.setNewAddress(nextAddress);
        event.setNewDistrict(nextDistrict);
        event.setNewProvince(nextProvince);
        event.setReason(reason);
        event.setGeoLocation(geoLocation);
        event.setActor(actor);

        geoLocation.setLatitude(nextLatitude);
        geoLocation.setLongitude(nextLongitude);
        geoLocation.setAddress(nextAddress);
        geoLocation.setDistrict(nextDistrict);
        geoLocation.setProvince(nextProvince);
        GeoLocation saved = geoLocationRepository.save(geoLocation);
        geoLocationEventRepository.save(event);
        return convertToDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public GeoLocationDTO getGeoLocationById(UUID id) {
        return convertToDTO(geoLocationRepository.findById(id)
                .orElseThrow(() -> new CustomException("Geo location not found")));
    }

    @Override
    @Transactional(readOnly = true)
    public List<GeoLocationEventDTO> getEvents(UUID id) {
        if (!geoLocationRepository.existsById(id)) {
            throw new CustomException("Geo location not found");
        }
        return geoLocationEventRepository.findByGeoLocation_IdOrderByCreatedAtAscIdAsc(id)
                .stream()
                .map(this::toEventDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<GeoLocationDTO> getAllGeoLocations() {
        return geoLocationRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Override
    @Transactional
    public void deleteGeoLocation(UUID id) {
        GeoLocation geoLocation = geoLocationRepository.findById(id)
                .orElseThrow(() -> new CustomException("Geo location not found"));
        if (geoLocationEventRepository.existsByGeoLocation_Id(id)) {
            throw new ConflictException("Geo location history cannot be deleted");
        }
        String references = referenceMessage(id);
        if (references != null) {
            throw new ConflictException(references);
        }
        geoLocationRepository.delete(geoLocation);
    }

    private long referenceCount(UUID locationId) {
        return disasterEventRepository.countByLocation_Id(locationId)
                + disasterZoneRepository.countByLocation_Id(locationId)
                + shelterRepository.countByLocation_Id(locationId)
                + victimRequestRepository.countByLocation_Id(locationId)
                + weatherDataRepository.countByLocation_Id(locationId)
                + inventoryRepository.countByLocation_Id(locationId);
    }

    private String referenceMessage(UUID locationId) {
        List<String> parts = new ArrayList<>();
        addCount(parts, disasterEventRepository.countByLocation_Id(locationId), "disaster event");
        addCount(parts, disasterZoneRepository.countByLocation_Id(locationId), "disaster zone");
        addCount(parts, shelterRepository.countByLocation_Id(locationId), "shelter");
        addCount(parts, victimRequestRepository.countByLocation_Id(locationId), "victim request");
        addCount(parts, weatherDataRepository.countByLocation_Id(locationId), "weather observation");
        addCount(parts, inventoryRepository.countByLocation_Id(locationId), "inventory record");
        if (parts.isEmpty()) {
            return null;
        }
        return "Geo location is referenced by " + String.join(", ", parts);
    }

    private static void addCount(List<String> parts, long count, String label) {
        if (count > 0) {
            parts.add(count + " " + label + (count == 1 ? "" : "s"));
        }
    }

    private static boolean isAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return false;
        }
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if ("ROLE_ADMIN".equals(authority.getAuthority())) {
                return true;
            }
        }
        return false;
    }

    public static void requireCoordinate(Double latitude, Double longitude) {
        if (latitude == null || longitude == null
                || latitude.isNaN() || longitude.isNaN()
                || latitude.isInfinite() || longitude.isInfinite()
                || latitude < -90 || latitude > 90
                || longitude < -180 || longitude > 180) {
            throw new CustomException("Latitude must be between -90 and 90 and longitude between -180 and 180");
        }
    }

    private static void requireText(String address, String district, String province) {
        requirePiece(address, "Address is required");
        requirePiece(district, "District is required");
        requirePiece(province, "Province is required");
        if (address.length() > 255) {
            throw new CustomException("Address must not exceed 255 characters");
        }
        if (district.length() > 100 || province.length() > 100) {
            throw new CustomException("District and province must not exceed 100 characters");
        }
    }

    private static String requirePiece(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new CustomException(message);
        }
        return value.trim();
    }

    private static String requireReason(String reason) {
        if (reason == null || reason.isBlank()) {
            throw new CustomException("A location change reason is required");
        }
        String trimmed = reason.trim();
        if (trimmed.length() > 255) {
            throw new CustomException("Location change reason must not exceed 255 characters");
        }
        return trimmed;
    }

    private static boolean sameNumber(Double left, Double right) {
        return Double.compare(left, right) == 0;
    }

    private GeoLocationDTO convertToDTO(GeoLocation geoLocation) {
        GeoLocationDTO dto = new GeoLocationDTO();
        dto.setId(geoLocation.getId().toString());
        dto.setLatitude(geoLocation.getLatitude());
        dto.setLongitude(geoLocation.getLongitude());
        dto.setAddress(geoLocation.getAddress());
        dto.setDistrict(geoLocation.getDistrict());
        dto.setProvince(geoLocation.getProvince());
        dto.setCreatedAt(geoLocation.getCreatedAt());
        dto.setUpdatedAt(geoLocation.getUpdatedAt());
        return dto;
    }

    private GeoLocationEventDTO toEventDto(GeoLocationEvent event) {
        GeoLocationEventDTO dto = new GeoLocationEventDTO();
        dto.setId(event.getId().toString());
        dto.setPreviousLatitude(event.getPreviousLatitude());
        dto.setPreviousLongitude(event.getPreviousLongitude());
        dto.setPreviousAddress(event.getPreviousAddress());
        dto.setPreviousDistrict(event.getPreviousDistrict());
        dto.setPreviousProvince(event.getPreviousProvince());
        dto.setNewLatitude(event.getNewLatitude());
        dto.setNewLongitude(event.getNewLongitude());
        dto.setNewAddress(event.getNewAddress());
        dto.setNewDistrict(event.getNewDistrict());
        dto.setNewProvince(event.getNewProvince());
        dto.setReason(event.getReason());
        dto.setGeoLocationId(event.getGeoLocation().getId().toString());
        dto.setActorId(event.getActor().getId());
        dto.setCreatedAt(event.getCreatedAt());
        dto.setUpdatedAt(event.getUpdatedAt());
        return dto;
    }
}
