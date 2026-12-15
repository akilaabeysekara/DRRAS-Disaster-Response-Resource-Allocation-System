package lk.ijse.drras.service.shelter.impl;
import lk.ijse.drras.service.shelter.ShelterResidentService;
import lk.ijse.drras.service.user.ActingUser;


import jakarta.persistence.EntityManager;
import lk.ijse.drras.dto.shelter.ShelterResidentDTO;
import lk.ijse.drras.dto.shelter.ShelterResidentEventDTO;
import lk.ijse.drras.entity.shelter.Shelter;
import lk.ijse.drras.entity.shelter.ShelterResident;
import lk.ijse.drras.entity.shelter.ShelterResidentEvent;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.entity.victim.VictimRequest;
import lk.ijse.drras.enums.shelter.ShelterResidentEventType;
import lk.ijse.drras.enums.shelter.ShelterResidentStatus;
import lk.ijse.drras.exception.ConflictException;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.shelter.ShelterRepository;
import lk.ijse.drras.repository.shelter.ShelterResidentEventRepository;
import lk.ijse.drras.repository.shelter.ShelterResidentRepository;
import lk.ijse.drras.repository.shelter.StayLocation;
import lk.ijse.drras.repository.victim.VictimRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

@Service
@RequiredArgsConstructor
public class ShelterResidentServiceImpl implements ShelterResidentService {

    static final String STALE_STAY = "Stay changed before the operation completed. Refresh and try again.";

    private final ShelterResidentRepository shelterResidentRepository;
    private final ShelterRepository shelterRepository;
    private final VictimRequestRepository victimRequestRepository;
    private final ShelterResidentEventRepository shelterResidentEventRepository;
    private final ActingUser actingUser;
    private final EntityManager entityManager;

    @Override
    @Transactional
    public ShelterResidentDTO createShelterResident(ShelterResidentDTO dto) {
        User actor = actingUser.require();
        UUID shelterId = parseId(dto.getShelterId(), "Shelter is required");
        Shelter shelter = lockedShelter(shelterId);
        if (shelter.getStatus() == null || !shelter.getStatus().acceptsCheckIn()) {
            throw new CustomException("Shelter is not open for check-in");
        }

        VictimRequest request = null;
        int people;
        String name;
        if (dto.getVictimRequestId() != null && !dto.getVictimRequestId().isBlank()) {
            request = victimRequestRepository.findByIdForUpdate(parseId(dto.getVictimRequestId(), "Victim request is required"))
                    .orElseThrow(() -> new ResourceNotFoundException("Victim request not found"));
            if (request.getStatus() == null || !request.getStatus().isOpen()) {
                throw new CustomException("Shelter can only be assigned to an open victim request");
            }
            people = dto.getPeopleCount() == null ? request.getNumberOfPeople() : dto.getPeopleCount();
            if (people < 1) {
                throw new CustomException("People count must be positive");
            }
            if (people > request.getNumberOfPeople()) {
                throw new CustomException("People count cannot exceed the victim request");
            }
            // Lock only the stay rows. A plain exists() can miss a row committed after this
            // transaction's first read, and loading the stay entity would also lock its shelter.
            if (!shelterResidentRepository.lockCheckedInIds(request.getId()).isEmpty()) {
                throw new CustomException("Victim request already has an active shelter stay");
            }
            name = blankToNull(dto.getName());
            if (name == null) {
                name = request.getContactName();
            }
        } else {
            if (dto.getPeopleCount() != null && dto.getPeopleCount() != 1) {
                throw new CustomException("Walk-in check-in is for one person");
            }
            people = 1;
            name = blankToNull(dto.getName());
        }
        if (name == null) {
            throw new CustomException("Resident name is required");
        }
        if (name.length() > 100) {
            throw new CustomException("Resident name must not exceed 100 characters");
        }
        if (freeSpace(shelter) < people) {
            throw new CustomException("Shelter does not have enough free space");
        }

        shelter.setCurrentOccupancy(shelter.getCurrentOccupancy() + people);
        shelterRepository.save(shelter);

        ShelterResident stay = new ShelterResident();
        stay.setName(name);
        stay.setPeopleCount(people);
        stay.setCheckInTime(LocalDateTime.now());
        stay.setStatus(ShelterResidentStatus.CHECKED_IN);
        stay.setShelter(shelter);
        stay.setVictimRequest(request);
        ShelterResident saved = shelterResidentRepository.save(stay);
        record(saved, shelter, ShelterResidentEventType.CHECKED_IN, "Checked in " + people + " people.", actor);
        return toDto(saved);
    }

    @Override
    @Transactional
    public ShelterResidentDTO checkOut(UUID id) {
        StayLocation location = shelterResidentRepository.findStayLocationById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resident not found"));
        entityManager.clear();
        User actor = actingUser.require();

        Shelter shelter = lockedShelter(location.shelterId());
        if (location.requestId() != null) {
            victimRequestRepository.findByIdForUpdate(location.requestId())
                    .orElseThrow(() -> new ResourceNotFoundException("Victim request not found"));
        }
        ShelterResident stay = lockedStay(id);
        requireCurrentStay(stay, location.shelterId(), location.requestId());

        int people = stay.getPeopleCount();
        if (shelter.getCurrentOccupancy() < people) {
            throw new CustomException("Shelter occupancy is inconsistent");
        }
        shelter.setCurrentOccupancy(shelter.getCurrentOccupancy() - people);
        stay.setStatus(ShelterResidentStatus.CHECKED_OUT);
        stay.setCheckOutTime(LocalDateTime.now());
        shelterRepository.save(shelter);
        shelterResidentRepository.save(stay);
        record(stay, shelter, ShelterResidentEventType.CHECKED_OUT, "Checked out " + people + " people.", actor);
        return toDto(stay);
    }

    @Override
    @Transactional
    public ShelterResidentDTO transfer(UUID id, UUID destinationShelterId) {
        if (destinationShelterId == null) {
            throw new CustomException("Destination shelter is required");
        }
        StayLocation location = shelterResidentRepository.findStayLocationById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resident not found"));
        if (destinationShelterId.equals(location.shelterId())) {
            throw new CustomException("Transfer to the same shelter is not allowed");
        }
        entityManager.clear();
        User actor = actingUser.require();

        List<UUID> shelterIds = new ArrayList<>(List.of(location.shelterId(), destinationShelterId));
        shelterIds.sort(UUID::compareTo);
        Shelter first = lockedShelter(shelterIds.get(0));
        Shelter second = lockedShelter(shelterIds.get(1));
        Shelter source = first.getId().equals(location.shelterId()) ? first : second;
        Shelter destination = first.getId().equals(destinationShelterId) ? first : second;
        if (location.requestId() != null) {
            victimRequestRepository.findByIdForUpdate(location.requestId())
                    .orElseThrow(() -> new ResourceNotFoundException("Victim request not found"));
        }
        ShelterResident stay = lockedStay(id);
        requireCurrentStay(stay, location.shelterId(), location.requestId());

        if (destination.getStatus() == null || !destination.getStatus().acceptsCheckIn()) {
            throw new CustomException("Destination shelter is not open");
        }
        int people = stay.getPeopleCount();
        if (freeSpace(destination) < people) {
            throw new CustomException("Shelter does not have enough free space");
        }
        if (source.getCurrentOccupancy() < people) {
            throw new CustomException("Shelter occupancy is inconsistent");
        }

        source.setCurrentOccupancy(source.getCurrentOccupancy() - people);
        destination.setCurrentOccupancy(destination.getCurrentOccupancy() + people);
        stay.setStatus(ShelterResidentStatus.TRANSFERRED);
        stay.setCheckOutTime(LocalDateTime.now());

        ShelterResident moved = new ShelterResident();
        moved.setName(stay.getName());
        moved.setPeopleCount(people);
        moved.setCheckInTime(LocalDateTime.now());
        moved.setStatus(ShelterResidentStatus.CHECKED_IN);
        moved.setShelter(destination);
        moved.setVictimRequest(stay.getVictimRequest());

        shelterRepository.save(source);
        shelterRepository.save(destination);
        shelterResidentRepository.save(stay);
        ShelterResident saved = shelterResidentRepository.save(moved);
        record(stay, source, ShelterResidentEventType.TRANSFERRED, "Transferred " + people + " people.", actor);
        record(saved, destination, ShelterResidentEventType.CHECKED_IN, "Checked in " + people + " people.", actor);
        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ShelterResidentDTO getShelterResidentById(UUID id) {
        return toDto(shelterResidentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resident not found")));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShelterResidentDTO> search(UUID shelterId, UUID victimRequestId, Boolean activeOnly) {
        return shelterResidentRepository.search(shelterId, victimRequestId, Boolean.TRUE.equals(activeOnly))
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ShelterResidentDTO> pageSearch(
            UUID shelterId,
            UUID victimRequestId,
            Boolean activeOnly,
            Pageable pageable
    ) {
        return PageResponse.of(
                shelterResidentRepository.search(shelterId, victimRequestId, Boolean.TRUE.equals(activeOnly), pageable),
                this::toDto
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShelterResidentEventDTO> getEvents(UUID id) {
        if (!shelterResidentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Resident not found");
        }
        return shelterResidentEventRepository.findByShelterResident_IdOrderByCreatedAtAscIdAsc(id).stream()
                .map(this::toEventDto)
                .toList();
    }

    @Override
    @Transactional
    public void deleteShelterResident(UUID id) {
        ShelterResident stay = shelterResidentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resident not found"));
        if (shelterResidentEventRepository.existsByShelterResident_Id(id)) {
            throw new CustomException("Shelter stay history cannot be deleted");
        }
        shelterResidentRepository.delete(stay);
    }

    private Shelter lockedShelter(UUID id) {
        return shelterRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shelter not found"));
    }

    private ShelterResident lockedStay(UUID id) {
        return shelterResidentRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resident not found"));
    }

    private void requireCurrentStay(ShelterResident stay, UUID shelterId, UUID requestId) {
        UUID actualShelter = stay.getShelter() == null ? null : stay.getShelter().getId();
        UUID actualRequest = stay.getVictimRequest() == null ? null : stay.getVictimRequest().getId();
        if (stay.getStatus() != ShelterResidentStatus.CHECKED_IN
                || !Objects.equals(shelterId, actualShelter)
                || !Objects.equals(requestId, actualRequest)) {
            throw new ConflictException(STALE_STAY);
        }
    }

    private void record(
            ShelterResident stay,
            Shelter shelter,
            ShelterResidentEventType type,
            String message,
            User actor
    ) {
        ShelterResidentEvent event = new ShelterResidentEvent();
        event.setEventType(type);
        event.setMessage(message);
        event.setShelterResident(stay);
        event.setShelter(shelter);
        event.setActor(actor);
        shelterResidentEventRepository.save(event);
    }

    private ShelterResidentDTO toDto(ShelterResident stay) {
        ShelterResidentDTO dto = new ShelterResidentDTO();
        dto.setId(stay.getId().toString());
        dto.setName(stay.getName());
        dto.setPeopleCount(stay.getPeopleCount());
        dto.setCheckInTime(stay.getCheckInTime());
        dto.setCheckOutTime(stay.getCheckOutTime());
        dto.setStatus(stay.getStatus());
        dto.setShelterId(stay.getShelter().getId().toString());
        if (stay.getVictimRequest() != null) {
            dto.setVictimRequestId(stay.getVictimRequest().getId().toString());
        }
        dto.setCreatedAt(stay.getCreatedAt());
        dto.setUpdatedAt(stay.getUpdatedAt());
        return dto;
    }

    private ShelterResidentEventDTO toEventDto(ShelterResidentEvent event) {
        ShelterResidentEventDTO dto = new ShelterResidentEventDTO();
        dto.setId(event.getId().toString());
        dto.setEventType(event.getEventType());
        dto.setMessage(event.getMessage());
        dto.setShelterResidentId(event.getShelterResident().getId().toString());
        dto.setShelterId(event.getShelter().getId().toString());
        if (event.getActor() != null) {
            dto.setActorId(event.getActor().getId().toString());
        }
        dto.setCreatedAt(event.getCreatedAt());
        dto.setUpdatedAt(event.getUpdatedAt());
        return dto;
    }

    private static int freeSpace(Shelter shelter) {
        return shelter.getCapacity() - shelter.getCurrentOccupancy();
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

    private static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
