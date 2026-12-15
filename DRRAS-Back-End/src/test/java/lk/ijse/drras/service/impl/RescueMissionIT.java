package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.inventory.InventoryDTO;
import lk.ijse.drras.dto.inventory.ReservationRequestDTO;
import lk.ijse.drras.dto.rescue.RescueMissionDTO;
import lk.ijse.drras.dto.rescue.RescueTeamDTO;
import lk.ijse.drras.dto.rescue.RescueUpdateDTO;
import lk.ijse.drras.dto.victim.VictimRequestDTO;
import lk.ijse.drras.dto.victim.VictimRequestEventDTO;
import lk.ijse.drras.entity.disaster.DisasterEvent;
import lk.ijse.drras.entity.geo.GeoLocation;
import lk.ijse.drras.entity.rescue.RescueMission;
import lk.ijse.drras.entity.Resource;
import lk.ijse.drras.enums.victim.AssistanceType;
import lk.ijse.drras.enums.disaster.DisasterStatus;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lk.ijse.drras.enums.victim.RequestStatus;
import lk.ijse.drras.enums.rescue.RescueStatus;
import lk.ijse.drras.enums.ResourceType;
import lk.ijse.drras.enums.rescue.TeamType;
import lk.ijse.drras.enums.victim.VictimCondition;
import lk.ijse.drras.enums.victim.VictimRequestEventType;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.disaster.DisasterEventRepository;
import lk.ijse.drras.repository.geo.GeoLocationRepository;
import lk.ijse.drras.repository.rescue.RescueMissionRepository;
import lk.ijse.drras.repository.ResourceRepository;
import lk.ijse.drras.repository.user.UserRepository;
import lk.ijse.drras.repository.victim.VictimRequestRepository;
import lk.ijse.drras.support.StaffSessions;
import lk.ijse.drras.service.inventory.InventoryService;
import lk.ijse.drras.service.inventory.InventoryStockService;
import lk.ijse.drras.service.rescue.RescueMissionService;
import lk.ijse.drras.service.rescue.RescueTeamService;
import lk.ijse.drras.service.rescue.RescueUpdateService;
import lk.ijse.drras.service.victim.VictimRequestService;
import lk.ijse.drras.support.MySqlIntegrationTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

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

class RescueMissionIT extends MySqlIntegrationTest {

    @Autowired private RescueTeamService rescueTeamService;
    @Autowired private RescueMissionService rescueMissionService;
    @Autowired private RescueUpdateService rescueUpdateService;
    @Autowired private VictimRequestService victimRequestService;
    @Autowired private InventoryService inventoryService;
    @Autowired private InventoryStockService inventoryStockService;
    @Autowired private RescueMissionRepository rescueMissionRepository;
    @Autowired private VictimRequestRepository victimRequestRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private EntityManager entityManager;
    @Autowired private PlatformTransactionManager transactionManager;

    @BeforeEach
    void signInOfficer() {
        StaffSessions.signIn(userRepository, "rescue-officer@drras.test", "rescue_officer");
    }

    @AfterEach
    void clearOfficer() {
        SecurityContextHolder.clearContext();
    }
    @Autowired private ResourceRepository resourceRepository;
    @Autowired private DisasterEventRepository disasterEventRepository;
    @Autowired private GeoLocationRepository geoLocationRepository;

    private final List<UUID> openRequests = new ArrayList<>();

    @Test
    void assignsASuitableTeamAndKeepsTheRequestOpenUntilStockIsAllocated() {
        UUID requestId = openRequest(AssistanceType.MEDICAL, 5);
        UUID smallTeam = team("Small", TeamType.MEDICAL, 2, true);
        UUID clinic = team("Clinic", TeamType.MEDICAL, 5, true);
        UUID offDuty = team("Off duty", TeamType.MEDICAL, 5, false);
        UUID shelter = team("Shelter", TeamType.NGO, 8, true);
        try {
            assertThat(rescueTeamService.getAvailableTeamsForRequest(requestId))
                    .extracting(RescueTeamDTO::getId)
                    .containsExactly(clinic.toString());

            assertThatThrownBy(() -> assign(smallTeam, requestId, RescueStatus.PENDING))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("Rescue team capacity is below the number of people");
            assertThatThrownBy(() -> assign(offDuty, requestId, RescueStatus.PENDING))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("Rescue team is not available");
            assertThatThrownBy(() -> assign(shelter, requestId, RescueStatus.PENDING))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("Rescue team is not suitable for this assistance type");

            UUID missionId = assign(clinic, requestId, RescueStatus.COMPLETED);
            RescueMission assigned = rescueMissionRepository.findById(missionId).orElseThrow();
            assertThat(assigned.getStatus()).isEqualTo(RescueStatus.PENDING);
            assertThat(victimRequestRepository.findById(requestId).orElseThrow().getStatus())
                    .isEqualTo(RequestStatus.ASSIGNED);
            assertThat(rescueTeamService.getAvailableTeamsForRequest(requestId)).isEmpty();

            UUID otherClinic = team("Second clinic", TeamType.MEDICAL, 6, true);
            assertThatThrownBy(() -> assign(otherClinic, requestId, RescueStatus.PENDING))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("Victim request already has an active rescue mission");

            RescueUpdateDTO progress = new RescueUpdateDTO();
            progress.setRescueMissionId(missionId.toString());
            progress.setMessage("Reached the flooded lane");
            rescueUpdateService.saveRescueUpdate(progress);

            update(missionId, clinic, requestId, RescueStatus.IN_PROGRESS);
            assertThat(victimRequestRepository.findById(requestId).orElseThrow().getStatus())
                    .isEqualTo(RequestStatus.IN_PROGRESS);

            update(missionId, clinic, requestId, RescueStatus.COMPLETED);
            assertThat(rescueMissionRepository.findById(missionId).orElseThrow().getStatus())
                    .isEqualTo(RescueStatus.COMPLETED);
            assertThat(victimRequestRepository.findById(requestId).orElseThrow().getStatus())
                    .isEqualTo(RequestStatus.IN_PROGRESS);
            assertThatThrownBy(() -> victimRequestService.updateVictimRequest(requestId, status(RequestStatus.COMPLETED)))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("Victim request cannot be completed without a verified resource allocation");

            allocate(requestId);
            victimRequestService.updateVictimRequest(requestId, status(RequestStatus.COMPLETED));
            assertThat(victimRequestRepository.findById(requestId).orElseThrow().getStatus())
                    .isEqualTo(RequestStatus.COMPLETED);

            assertThat(rescueUpdateService.getUpdatesForMission(missionId))
                    .extracting(RescueUpdateDTO::getMessage)
                    .contains(
                            "Rescue team assigned. Victim request is ASSIGNED.",
                            "Reached the flooded lane",
                            "Rescue mission started. Victim request is IN_PROGRESS.",
                            "Rescue mission completed. Victim request remains open until a verified resource allocation exists.");
            assertThatThrownBy(() -> rescueUpdateService.saveRescueUpdate(progress))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("Progress updates are closed for a finished rescue mission");
        } finally {
            closeAll();
        }
    }

    @Test
    void completingAMissionWithAllocatedStockCompletesTheVictimRequest() {
        UUID requestId = openRequest(AssistanceType.RESCUE, 3);
        UUID teamId = team("Fire unit", TeamType.FIRE_RESCUE, 4, true);
        try {
            UUID missionId = assign(teamId, requestId, RescueStatus.PENDING);
            update(missionId, teamId, requestId, RescueStatus.IN_PROGRESS);
            String reservationId = allocate(requestId);

            update(missionId, teamId, requestId, RescueStatus.COMPLETED);

            assertThat(rescueMissionRepository.findById(missionId).orElseThrow().getStatus())
                    .isEqualTo(RescueStatus.COMPLETED);
            assertThat(victimRequestRepository.findById(requestId).orElseThrow().getStatus())
                    .isEqualTo(RequestStatus.COMPLETED);
            assertThat(rescueMissionService.getSelectedRescueMission(missionId).getReservationIds())
                    .contains(reservationId);
            assertThat(rescueUpdateService.getUpdatesForMission(missionId))
                    .extracting(RescueUpdateDTO::getMessage)
                    .contains("Rescue mission completed and the victim request was completed.");
        } finally {
            closeAll();
        }
    }

    @Test
    void concurrentAssignmentsCannotGiveOneTeamTwoActiveMissions() throws Exception {
        UUID teamId = team("Shared unit", TeamType.MEDICAL, 20, true);
        UUID firstRequest = openRequest(AssistanceType.MEDICAL, 4);
        UUID secondRequest = openRequest(AssistanceType.MEDICAL, 4);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            Authentication officer = SecurityContextHolder.getContext().getAuthentication();
            List<Future<Attempt>> futures = List.of(
                    executor.submit(() -> attemptAssign(officer, ready, start, teamId, firstRequest)),
                    executor.submit(() -> attemptAssign(officer, ready, start, teamId, secondRequest))
            );
            assertThat(ready.await(10, TimeUnit.SECONDS)).isTrue();
            start.countDown();
            List<Attempt> attempts = new ArrayList<>();
            for (Future<Attempt> future : futures) {
                attempts.add(future.get(20, TimeUnit.SECONDS));
            }

            assertThat(attempts).filteredOn(Attempt::assigned).hasSize(1);
            assertThat(attempts).filteredOn(attempt -> !attempt.assigned())
                    .extracting(Attempt::error)
                    .containsExactly("Rescue team is already assigned to an active mission");
            assertThat(rescueMissionRepository.findByRescueTeam_IdAndStatusIn(
                    teamId, List.of(RescueStatus.PENDING, RescueStatus.IN_PROGRESS))).hasSize(1);
        } finally {
            executor.shutdownNow();
            closeAll();
        }
    }

    @Test
    void missionStatusChangesAreRecordedAndCancellationWaitsUntilTheMissionFails() {
        UUID requestId = openRequest(AssistanceType.MEDICAL, 4);
        UUID teamId = team("History clinic", TeamType.MEDICAL, 6, true);
        UUID officerId = userRepository.findByEmail("rescue-officer@drras.test").orElseThrow().getId();
        try {
            UUID missionId = assign(teamId, requestId, RescueStatus.PENDING);
            assertThat(victimRequestService.getEvents(requestId))
                    .filteredOn(event -> event.getEventType() == VictimRequestEventType.STATUS_CHANGED)
                    .singleElement()
                    .satisfies(event -> {
                        assertThat(event.getMessage()).isEqualTo("Status changed from PENDING to ASSIGNED.");
                        assertThat(event.getActorId()).isEqualTo(officerId);
                    });

            assertThatThrownBy(() -> victimRequestService.updateVictimRequest(requestId, status(RequestStatus.CANCELLED)))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("Victim request cannot be cancelled while a rescue mission is active");
            assertThat(victimRequestRepository.findById(requestId).orElseThrow().getStatus())
                    .isEqualTo(RequestStatus.ASSIGNED);

            update(missionId, teamId, requestId, RescueStatus.IN_PROGRESS);
            assertThat(victimRequestService.getEvents(requestId))
                    .filteredOn(event -> event.getEventType() == VictimRequestEventType.STATUS_CHANGED)
                    .extracting(VictimRequestEventDTO::getMessage)
                    .containsExactly(
                            "Status changed from PENDING to ASSIGNED.",
                            "Status changed from ASSIGNED to IN_PROGRESS.");
            assertThat(victimRequestService.getEvents(requestId))
                    .filteredOn(event -> event.getEventType() == VictimRequestEventType.STATUS_CHANGED)
                    .extracting(VictimRequestEventDTO::getActorId)
                    .containsOnly(officerId);

            assertThatThrownBy(() -> victimRequestService.updateVictimRequest(requestId, status(RequestStatus.CANCELLED)))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("Victim request cannot be cancelled while a rescue mission is active");
            assertThat(victimRequestRepository.findById(requestId).orElseThrow().getStatus())
                    .isEqualTo(RequestStatus.IN_PROGRESS);

            update(missionId, teamId, requestId, RescueStatus.FAILED);
            victimRequestService.updateVictimRequest(requestId, status(RequestStatus.CANCELLED));
            assertThat(victimRequestRepository.findById(requestId).orElseThrow().getStatus())
                    .isEqualTo(RequestStatus.CANCELLED);
            assertThat(rescueMissionRepository.findById(missionId).orElseThrow().getStatus())
                    .isEqualTo(RescueStatus.FAILED);
            assertThat(victimRequestService.getEvents(requestId))
                    .filteredOn(event -> event.getEventType() == VictimRequestEventType.STATUS_CHANGED)
                    .extracting(VictimRequestEventDTO::getMessage)
                    .containsExactly(
                            "Status changed from PENDING to ASSIGNED.",
                            "Status changed from ASSIGNED to IN_PROGRESS.",
                            "Status changed from IN_PROGRESS to CANCELLED.");
        } finally {
            closeAll();
        }
    }

    @Test
    void assignmentRollsBackWhenTheStatusEventCannotBeRecorded() {
        UUID requestId = openRequest(AssistanceType.RESCUE, 2);
        UUID teamId = team("Rollback unit", TeamType.FIRE_RESCUE, 4, true);
        removeSignedInOfficer();
        try {
            assertThatThrownBy(() -> assign(teamId, requestId, RescueStatus.PENDING))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage("User not found");
            assertThat(victimRequestRepository.findById(requestId).orElseThrow().getStatus())
                    .isEqualTo(RequestStatus.PENDING);
            assertThat(rescueMissionRepository.findByVictimRequest_IdAndStatusIn(
                    requestId,
                    List.of(RescueStatus.PENDING, RescueStatus.IN_PROGRESS, RescueStatus.COMPLETED, RescueStatus.FAILED)))
                    .isEmpty();
            assertThat(victimRequestService.getEvents(requestId))
                    .extracting(VictimRequestEventDTO::getEventType)
                    .containsExactly(VictimRequestEventType.CREATED);
        } finally {
            StaffSessions.signIn(userRepository, "rescue-officer@drras.test", "rescue_officer");
            closeAll();
        }
    }

    @Test
    void assignmentAndCancellationCannotBothSucceed() throws Exception {
        UUID teamId = team("Race unit", TeamType.MEDICAL, 8, true);
        UUID requestId = openRequest(AssistanceType.MEDICAL, 3);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        Authentication officer = SecurityContextHolder.getContext().getAuthentication();
        try {
            Future<Attempt> assignment = executor.submit(() -> attemptAssign(officer, ready, start, teamId, requestId));
            Future<Attempt> cancellation = executor.submit(() -> attemptCancel(officer, ready, start, requestId));
            assertThat(ready.await(10, TimeUnit.SECONDS)).isTrue();
            start.countDown();
            Attempt assigned = assignment.get(20, TimeUnit.SECONDS);
            Attempt cancelled = cancellation.get(20, TimeUnit.SECONDS);

            boolean missionActive = !rescueMissionRepository.findByVictimRequest_IdAndStatusIn(
                    requestId, List.of(RescueStatus.PENDING, RescueStatus.IN_PROGRESS)).isEmpty();
            RequestStatus status = victimRequestRepository.findById(requestId).orElseThrow().getStatus();
            if (assigned.assigned()) {
                assertThat(cancelled.assigned()).isFalse();
                assertThat(cancelled.error()).isEqualTo("Victim request cannot be cancelled while a rescue mission is active");
                assertThat(missionActive).isTrue();
                assertThat(status).isEqualTo(RequestStatus.ASSIGNED);
            } else {
                assertThat(cancelled.assigned()).isTrue();
                assertThat(assigned.error()).isEqualTo("Rescue teams can only be assigned to an open victim request");
                assertThat(missionActive).isFalse();
                assertThat(status).isEqualTo(RequestStatus.CANCELLED);
            }
        } finally {
            executor.shutdownNow();
            closeAll();
        }
    }

    private Attempt attemptAssign(
            Authentication officer,
            CountDownLatch ready,
            CountDownLatch start,
            UUID teamId,
            UUID requestId
    ) {
        ready.countDown();
        asOfficer(officer);
        try {
            if (!start.await(10, TimeUnit.SECONDS)) {
                return new Attempt(false, "Timed out waiting to assign");
            }
            assign(teamId, requestId, RescueStatus.PENDING);
            return new Attempt(true, null);
        } catch (CustomException exception) {
            return new Attempt(false, exception.getMessage());
        } catch (Exception exception) {
            return new Attempt(false, exception.getClass().getSimpleName() + ": " + exception.getMessage());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private Attempt attemptCancel(Authentication officer, CountDownLatch ready, CountDownLatch start, UUID requestId) {
        ready.countDown();
        asOfficer(officer);
        try {
            if (!start.await(10, TimeUnit.SECONDS)) {
                return new Attempt(false, "Timed out waiting to cancel");
            }
            victimRequestService.updateVictimRequest(requestId, status(RequestStatus.CANCELLED));
            return new Attempt(true, null);
        } catch (CustomException exception) {
            return new Attempt(false, exception.getMessage());
        } catch (Exception exception) {
            return new Attempt(false, exception.getClass().getSimpleName() + ": " + exception.getMessage());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private static void asOfficer(Authentication officer) {
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(officer);
        SecurityContextHolder.setContext(context);
    }

    private void removeSignedInOfficer() {
        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            userRepository.findByEmail("rescue-officer@drras.test").ifPresent(officer -> {
                entityManager.createQuery("update VictimRequestEvent e set e.actor = null where e.actor.id = :id")
                        .setParameter("id", officer.getId())
                        .executeUpdate();
                entityManager.createQuery("update ResourceMovement m set m.actor = null where m.actor.id = :id")
                        .setParameter("id", officer.getId())
                        .executeUpdate();
                entityManager.clear();
                userRepository.deleteById(officer.getId());
            });
        });
    }

    private UUID assign(UUID teamId, UUID requestId, RescueStatus submittedStatus) {
        RescueMissionDTO dto = new RescueMissionDTO();
        dto.setStatus(submittedStatus);
        dto.setRescueTeamId(teamId.toString());
        dto.setVictimRequestId(requestId.toString());
        dto.setNotes("Assignment");
        rescueMissionService.saveRescueMission(dto);
        return rescueMissionRepository.findByVictimRequest_IdAndStatusIn(
                        requestId, List.of(RescueStatus.PENDING, RescueStatus.IN_PROGRESS))
                .get(0)
                .getId();
    }

    private void update(UUID missionId, UUID teamId, UUID requestId, RescueStatus status) {
        RescueMissionDTO dto = new RescueMissionDTO();
        dto.setStatus(status);
        dto.setRescueTeamId(teamId.toString());
        dto.setVictimRequestId(requestId.toString());
        rescueMissionService.updateRescueMission(missionId, dto);
    }

    private String allocate(UUID requestId) {
        Resource resource = new Resource();
        resource.setName("Medicine");
        resource.setUnit("kit");
        resource.setType(ResourceType.MEDICINE_KIT);
        resource = resourceRepository.save(resource);

        InventoryDTO inventory = new InventoryDTO();
        inventory.setQuantityAvailable(1);
        inventory.setResourceId(resource.getId().toString());
        UUID inventoryId = UUID.fromString(inventoryService.createInventory(inventory).getId());

        ReservationRequestDTO reservation = new ReservationRequestDTO();
        reservation.setVictimRequestId(requestId.toString());
        reservation.setQuantity(1);
        return inventoryStockService.allocate(UUID.fromString(
                inventoryStockService.reserve(inventoryId, reservation).getId())).getId();
    }

    private UUID team(String name, TeamType type, int capacity, boolean available) {
        RescueTeamDTO dto = new RescueTeamDTO();
        dto.setTeamName(name);
        dto.setOrganization("DRRAS");
        dto.setPhone("0712345678");
        dto.setTeamType(type);
        dto.setCapacity(capacity);
        dto.setAvailable(available);
        rescueTeamService.saveRescueTeam(dto);
        return rescueTeamService.getAllRescueTeams().stream()
                .filter(team -> name.equals(team.getTeamName()))
                .map(team -> UUID.fromString(team.getId()))
                .findFirst()
                .orElseThrow();
    }

    private UUID openRequest(AssistanceType assistanceType, int people) {
        GeoLocation location = new GeoLocation();
        location.setLatitude(6.9271);
        location.setLongitude(79.8612);
        location.setAddress("Main Street");
        location.setDistrict("Colombo");
        location.setProvince("Western");
        location = geoLocationRepository.save(location);
        GeoLocation victimLocation = new GeoLocation();
        victimLocation.setLatitude(6.91);
        victimLocation.setLongitude(79.85);
        victimLocation.setAddress("Victim point");
        victimLocation.setDistrict("Colombo");
        victimLocation.setProvince("Western");
        victimLocation = geoLocationRepository.save(victimLocation);

        DisasterEvent event = new DisasterEvent();
        event.setDisasterType(EmergencyType.FLOOD);
        event.setDescription("River flood");
        event.setStartTime(LocalDateTime.of(2026, 1, 1, 6, 0));
        event.setStatus(DisasterStatus.ACTIVE);
        event.setLocation(location);
        event = disasterEventRepository.save(event);

        VictimRequestDTO dto = new VictimRequestDTO();
        dto.setEmergencyType(EmergencyType.FLOOD);
        dto.setAssistanceType(assistanceType);
        dto.setDescription("People need rescue");
        dto.setNumberOfPeople(people);
        dto.setCondition(VictimCondition.INJURED);
        dto.setContactName("Nimal Perera");
        dto.setContactNumber("0712345678");
        dto.setStatus(RequestStatus.PENDING);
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

    private VictimRequestDTO status(RequestStatus status) {
        VictimRequestDTO dto = new VictimRequestDTO();
        dto.setStatus(status);
        return dto;
    }

    private void closeAll() {
        for (UUID requestId : openRequests) {
            victimRequestRepository.findById(requestId).ifPresent(request -> {
                if (request.getStatus() == null || !request.getStatus().isOpen()) {
                    return;
                }
                for (RescueMission mission : rescueMissionRepository.findByVictimRequest_IdAndStatusIn(
                        requestId, List.of(RescueStatus.PENDING, RescueStatus.IN_PROGRESS))) {
                    update(mission.getId(), mission.getRescueTeam().getId(), requestId, RescueStatus.FAILED);
                }
                victimRequestService.updateVictimRequest(requestId, status(RequestStatus.CANCELLED));
            });
        }
        openRequests.clear();
    }

    private record Attempt(boolean assigned, String error) {
    }
}
