package lk.ijse.drras.service.shelter;
import lk.ijse.drras.service.shelter.ShelterResidentServiceImpl;


import lk.ijse.drras.dto.shelter.ShelterDTO;
import lk.ijse.drras.dto.shelter.ShelterResidentDTO;
import lk.ijse.drras.dto.victim.VictimRequestDTO;
import lk.ijse.drras.entity.disaster.DisasterEvent;
import lk.ijse.drras.entity.geo.GeoLocation;
import lk.ijse.drras.entity.shelter.Shelter;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.enums.victim.AssistanceType;
import lk.ijse.drras.enums.disaster.DisasterStatus;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lk.ijse.drras.enums.victim.RequestStatus;
import lk.ijse.drras.enums.shelter.ShelterResidentStatus;
import lk.ijse.drras.enums.shelter.ShelterStatus;
import lk.ijse.drras.enums.UserRole;
import lk.ijse.drras.enums.victim.VictimCondition;
import lk.ijse.drras.exception.ConflictException;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.disaster.DisasterEventRepository;
import lk.ijse.drras.repository.geo.GeoLocationRepository;
import lk.ijse.drras.repository.shelter.ShelterRepository;
import lk.ijse.drras.repository.user.UserRepository;
import lk.ijse.drras.repository.victim.VictimRequestRepository;
import lk.ijse.drras.service.shelter.ShelterResidentService;
import lk.ijse.drras.service.shelter.ShelterService;
import lk.ijse.drras.service.victim.VictimRequestService;
import lk.ijse.drras.support.MySqlIntegrationTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ShelterOccupancyIT extends MySqlIntegrationTest {

    private static final String OFFICER_EMAIL = "shelter-officer@drras.test";

    @Autowired private ShelterService shelterService;
    @Autowired private ShelterResidentService shelterResidentService;
    @Autowired private VictimRequestService victimRequestService;
    @Autowired private ShelterRepository shelterRepository;
    @Autowired private VictimRequestRepository victimRequestRepository;
    @Autowired private GeoLocationRepository geoLocationRepository;
    @Autowired private DisasterEventRepository disasterEventRepository;
    @Autowired private UserRepository userRepository;

    private final List<UUID> openRequests = new ArrayList<>();

    @AfterEach
    void clearOfficer() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void checkInKeepsServerOccupancyAndLeavesTheRequestOpen() {
        signIn();
        UUID requestId = openRequest(2);
        UUID shelterId = shelter("Temple hall", 4, "Colombo", "Western");
        try {
            Shelter created = shelterRepository.findById(shelterId).orElseThrow();
            assertThat(created.getStatus()).isEqualTo(ShelterStatus.OPEN);
            assertThat(created.getCurrentOccupancy()).isZero();
            assertThat(shelterService.getEvents(shelterId))
                    .extracting("eventType", "message")
                    .contains(org.assertj.core.groups.Tuple.tuple(
                            lk.ijse.drras.enums.shelter.ShelterEventType.REGISTERED, "Shelter registered."));

            ShelterResidentDTO stay = checkIn(shelterId, requestId, null, null);
            assertThat(stay.getPeopleCount()).isEqualTo(2);
            assertThat(stay.getName()).isEqualTo("Nimal Perera");
            assertThat(stay.getStatus()).isEqualTo(ShelterResidentStatus.CHECKED_IN);
            assertThat(occupancy(shelterId)).isEqualTo(2);
            assertThat(victimRequestRepository.findById(requestId).orElseThrow().getStatus())
                    .isEqualTo(RequestStatus.PENDING);
            assertThat(shelterResidentService.getEvents(UUID.fromString(stay.getId())))
                    .allSatisfy(event -> {
                        assertThat(event.getActorId()).isEqualTo(officerId().toString());
                        assertThat(event.getMessage()).doesNotContain(OFFICER_EMAIL);
                    });

            assertThatThrownBy(() -> checkIn(shelterId, requestId, null, null))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("Victim request already has an active shelter stay");
            assertThat(occupancy(shelterId)).isEqualTo(2);

            assertThat(shelterService.getAvailableShelters("Colombo", "Western", 2, null, null, null))
                    .extracting(ShelterDTO::getId)
                    .contains(shelterId.toString());
            assertThat(shelterService.getAvailableShelters("Colombo", "Western", 3, null, null, null)).isEmpty();
        } finally {
            closeAll();
        }
    }

    @Test
    void twoCheckInsCannotTakeTheLastSpace() throws Exception {
        signIn();
        UUID shelterId = shelter("Last bed", 1, "Galle", "Southern");
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            List<Future<Attempt>> futures = List.of(
                    executor.submit(() -> attemptCheckIn(ready, start, shelterId, "First guest")),
                    executor.submit(() -> attemptCheckIn(ready, start, shelterId, "Second guest"))
            );
            assertThat(ready.await(10, TimeUnit.SECONDS)).isTrue();
            start.countDown();
            List<Attempt> attempts = new ArrayList<>();
            for (Future<Attempt> future : futures) {
                attempts.add(future.get(30, TimeUnit.SECONDS));
            }

            assertThat(attempts).filteredOn(Attempt::checkedIn).hasSize(1);
            assertThat(attempts).filteredOn(attempt -> !attempt.checkedIn())
                    .extracting(Attempt::error)
                    .containsExactly("Shelter does not have enough free space");
            assertThat(occupancy(shelterId)).isEqualTo(1);
            assertThat(shelterResidentService.search(shelterId, null, true)).hasSize(1);
        } finally {
            executor.shutdownNow();
            closeAll();
        }
    }

    @Test
    void fullDestinationRollsBackTheTransfer() {
        signIn();
        UUID requestId = openRequest(2);
        UUID sourceId = shelter("Source hall", 5, "Kandy", "Central");
        UUID destinationId = shelter("Full hall", 1, "Kandy", "Central");
        try {
            ShelterResidentDTO stay = checkIn(sourceId, requestId, null, null);
            checkIn(destinationId, null, "Walk in", null);
            assertThat(occupancy(sourceId)).isEqualTo(2);
            assertThat(occupancy(destinationId)).isEqualTo(1);

            assertThatThrownBy(() -> shelterResidentService.transfer(UUID.fromString(stay.getId()), destinationId))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("Shelter does not have enough free space");

            assertThat(occupancy(sourceId)).isEqualTo(2);
            assertThat(occupancy(destinationId)).isEqualTo(1);
            assertThat(shelterResidentService.getShelterResidentById(UUID.fromString(stay.getId())).getStatus())
                    .isEqualTo(ShelterResidentStatus.CHECKED_IN);
            assertThat(shelterResidentService.search(destinationId, null, true)).hasSize(1);
        } finally {
            closeAll();
        }
    }

    @Test
    void checkOutAfterTransferConflictsAndDoesNotDecrementTheSourceAgain() {
        signIn();
        UUID requestId = openRequest(1);
        UUID sourceId = shelter("From hall", 4, "Matara", "Southern");
        UUID destinationId = shelter("To hall", 4, "Matara", "Southern");
        try {
            ShelterResidentDTO original = checkIn(sourceId, requestId, null, null);
            ShelterResidentDTO moved = shelterResidentService.transfer(UUID.fromString(original.getId()), destinationId);

            assertThatThrownBy(() -> shelterResidentService.checkOut(UUID.fromString(original.getId())))
                    .isInstanceOf(ConflictException.class)
                    .hasMessage(ShelterResidentServiceImpl.STALE_STAY);
            assertThat(occupancy(sourceId)).isZero();
            assertThat(occupancy(destinationId)).isEqualTo(1);
            assertThat(shelterResidentService.getShelterResidentById(UUID.fromString(original.getId())).getStatus())
                    .isEqualTo(ShelterResidentStatus.TRANSFERRED);

            shelterResidentService.checkOut(UUID.fromString(moved.getId()));
            assertThat(occupancy(destinationId)).isZero();
            assertThat(victimRequestRepository.findById(requestId).orElseThrow().getStatus())
                    .isEqualTo(RequestStatus.PENDING);
        } finally {
            closeAll();
        }
    }

    private Attempt attemptCheckIn(CountDownLatch ready, CountDownLatch start, UUID shelterId, String name) {
        ready.countDown();
        try {
            if (!start.await(10, TimeUnit.SECONDS)) {
                return new Attempt(false, "Timed out waiting to check in");
            }
            signIn();
            checkIn(shelterId, null, name, null);
            return new Attempt(true, null);
        } catch (CustomException exception) {
            return new Attempt(false, exception.getMessage());
        } catch (Exception exception) {
            return new Attempt(false, exception.getClass().getSimpleName() + ": " + exception.getMessage());
        }
    }

    private ShelterResidentDTO checkIn(UUID shelterId, UUID requestId, String name, Integer people) {
        ShelterResidentDTO dto = new ShelterResidentDTO();
        dto.setShelterId(shelterId.toString());
        if (requestId != null) {
            dto.setVictimRequestId(requestId.toString());
        }
        dto.setName(name);
        dto.setPeopleCount(people);
        return shelterResidentService.createShelterResident(dto);
    }

    private UUID shelter(String name, int capacity, String district, String province) {
        GeoLocation location = new GeoLocation();
        location.setLatitude(6.9);
        location.setLongitude(79.8);
        location.setAddress(name + " road");
        location.setDistrict(district);
        location.setProvince(province);
        location = geoLocationRepository.save(location);

        ShelterDTO dto = new ShelterDTO();
        dto.setName(name);
        dto.setCapacity(capacity);
        dto.setCurrentOccupancy(99);
        dto.setStatus(ShelterStatus.CLOSED);
        dto.setContactNumber("0771234567");
        dto.setFacilities("Water");
        dto.setLocationId(location.getId().toString());
        return UUID.fromString(shelterService.createShelter(dto).getId());
    }

    private UUID openRequest(int people) {
        GeoLocation location = new GeoLocation();
        location.setLatitude(7.2);
        location.setLongitude(80.6);
        location.setAddress("Request road");
        location.setDistrict("Kandy");
        location.setProvince("Central");
        location = geoLocationRepository.save(location);
        GeoLocation victimLocation = new GeoLocation();
        victimLocation.setLatitude(7.21);
        victimLocation.setLongitude(80.61);
        victimLocation.setAddress("Victim point");
        victimLocation.setDistrict("Kandy");
        victimLocation.setProvince("Central");
        victimLocation = geoLocationRepository.save(victimLocation);

        DisasterEvent event = new DisasterEvent();
        event.setDisasterType(EmergencyType.FLOOD);
        event.setDescription("Shelter flood");
        event.setStartTime(LocalDateTime.of(2026, 1, 2, 8, 0));
        event.setStatus(DisasterStatus.ACTIVE);
        event.setLocation(location);
        event = disasterEventRepository.save(event);

        VictimRequestDTO dto = new VictimRequestDTO();
        dto.setEmergencyType(EmergencyType.FLOOD);
        dto.setAssistanceType(AssistanceType.SHELTER);
        dto.setDescription("Family needs shelter");
        dto.setNumberOfPeople(people);
        dto.setCondition(VictimCondition.STABLE);
        dto.setContactName("Nimal Perera");
        dto.setContactNumber("0712345678");
        dto.setStatus(RequestStatus.COMPLETED);
        dto.setDisasterEventId(event.getId().toString());
        dto.setLatitude(victimLocation.getLatitude());
        dto.setLongitude(victimLocation.getLongitude());
        dto.setAddress(victimLocation.getAddress());
        dto.setDistrict(victimLocation.getDistrict());
        dto.setProvince(victimLocation.getProvince());
        dto.setLocationSource(lk.ijse.drras.enums.geo.LocationSource.DEVICE_GPS);
        UUID id = UUID.fromString(victimRequestService.createVictimRequest(dto).getId());
        openRequests.add(id);
        return id;
    }

    private int occupancy(UUID shelterId) {
        return shelterRepository.findById(shelterId).orElseThrow().getCurrentOccupancy();
    }

    private void signIn() {
        if (!userRepository.existsByEmail(OFFICER_EMAIL)) {
            User user = new User();
            user.setUsername("shelter_officer");
            user.setEmail(OFFICER_EMAIL);
            user.setPassword("hash");
            user.setPhone("0710000001");
            user.setRole(UserRole.OFFICER);
            user.setActive(true);
            userRepository.save(user);
        }
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                OFFICER_EMAIL, null, List.of(new SimpleGrantedAuthority("ROLE_OFFICER"))));
    }

    private UUID officerId() {
        return userRepository.findByEmail(OFFICER_EMAIL).orElseThrow().getId();
    }

    private void closeAll() {
        for (UUID requestId : openRequests) {
            victimRequestRepository.findById(requestId).ifPresent(request -> {
                if (request.getStatus() != null && request.getStatus().isOpen()) {
                    VictimRequestDTO dto = new VictimRequestDTO();
                    dto.setStatus(RequestStatus.CANCELLED);
                    victimRequestService.updateVictimRequest(requestId, dto);
                }
            });
        }
        openRequests.clear();
    }

    private record Attempt(boolean checkedIn, String error) {
    }
}
