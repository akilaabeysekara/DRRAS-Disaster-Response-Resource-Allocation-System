package lk.ijse.drras.service.impl;

import jakarta.persistence.EntityManager;
import lk.ijse.drras.dto.inventory.InventoryDTO;
import lk.ijse.drras.dto.inventory.ReservationRequestDTO;
import lk.ijse.drras.dto.victim.VictimRequestDTO;
import lk.ijse.drras.entity.disaster.DisasterEvent;
import lk.ijse.drras.entity.geo.GeoLocation;
import lk.ijse.drras.entity.Resource;
import lk.ijse.drras.entity.victim.VictimRequest;
import lk.ijse.drras.enums.victim.AssistanceType;
import lk.ijse.drras.enums.disaster.DisasterStatus;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lk.ijse.drras.enums.geo.LocationSource;
import lk.ijse.drras.enums.victim.PriorityLevel;
import lk.ijse.drras.enums.victim.RequestStatus;
import lk.ijse.drras.enums.ResourceType;
import lk.ijse.drras.enums.victim.VictimCondition;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.disaster.DisasterEventRepository;
import lk.ijse.drras.repository.geo.GeoLocationRepository;
import lk.ijse.drras.repository.ResourceRepository;
import lk.ijse.drras.repository.user.UserRepository;
import lk.ijse.drras.repository.victim.VictimRequestRepository;
import lk.ijse.drras.support.StaffSessions;
import lk.ijse.drras.service.inventory.InventoryService;
import lk.ijse.drras.service.inventory.InventoryStockService;
import lk.ijse.drras.service.victim.VictimRequestService;
import lk.ijse.drras.support.MySqlIntegrationTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.hibernate.Session;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

import java.nio.ByteBuffer;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Transactional
class VictimRequestWorkflowIT extends MySqlIntegrationTest {

    @Autowired private VictimRequestService victimRequestService;
    @Autowired private InventoryService inventoryService;
    @Autowired private InventoryStockService inventoryStockService;
    @Autowired private VictimRequestRepository victimRequestRepository;
    @Autowired private DisasterEventRepository disasterEventRepository;
    @Autowired private GeoLocationRepository geoLocationRepository;
    @Autowired private ResourceRepository resourceRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private EntityManager entityManager;

    @BeforeEach
    void signInOfficer() {
        StaffSessions.signIn(userRepository, "request-officer@drras.test", "request_officer");
    }

    @AfterEach
    void clearOfficer() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void persistsServerScoreAndRejectsAnIllegalTransition() {
        References references = references();

        VictimRequestDTO submitted = request(
                references, EmergencyType.OTHER, VictimCondition.STABLE, 1, "One stable person");
        submitted.setPriorityLevel(PriorityLevel.CRITICAL);
        submitted.setSeverityScore(100.0);
        submitted.setStatus(RequestStatus.COMPLETED);

        VictimRequestDTO created = victimRequestService.createVictimRequest(submitted);
        flushAndClear();

        VictimRequest stored = victimRequestRepository.findById(UUID.fromString(created.getId())).orElseThrow();
        assertThat(stored.getStatus()).isEqualTo(RequestStatus.PENDING);
        assertThat(stored.getPriorityLevel()).isEqualTo(PriorityLevel.LOW);
        assertThat(stored.getSeverityScore()).isEqualTo(30.0);

        VictimRequestDTO illegal = new VictimRequestDTO();
        illegal.setStatus(RequestStatus.COMPLETED);
        illegal.setDescription("should not stick");
        illegal.setCondition(VictimCondition.CRITICAL);
        illegal.setPriorityLevel(PriorityLevel.CRITICAL);

        assertThatThrownBy(() -> victimRequestService.updateVictimRequest(stored.getId(), illegal))
                .isInstanceOf(CustomException.class)
                .hasMessage("Invalid victim request status transition from PENDING to COMPLETED");

        flushAndClear();
        VictimRequest unchanged = victimRequestRepository.findById(stored.getId()).orElseThrow();
        assertThat(unchanged.getStatus()).isEqualTo(RequestStatus.PENDING);
        assertThat(unchanged.getDescription()).isEqualTo("One stable person");
        assertThat(unchanged.getCondition()).isEqualTo(VictimCondition.STABLE);
        assertThat(unchanged.getPriorityLevel()).isEqualTo(PriorityLevel.LOW);
    }

    @Test
    void persistsALegalWorkflowAndRecalculatedPriority() {
        References references = references();
        VictimRequestDTO created = victimRequestService.createVictimRequest(request(
                references, EmergencyType.FLOOD, VictimCondition.INJURED, 5, "Five injured people"));
        UUID id = UUID.fromString(created.getId());

        assertThat(created.getStatus()).isEqualTo(RequestStatus.PENDING);
        assertThat(created.getPriorityLevel()).isEqualTo(PriorityLevel.MEDIUM);
        assertThat(created.getSeverityScore()).isEqualTo(55.0);

        VictimRequestDTO assigned = new VictimRequestDTO();
        assigned.setStatus(RequestStatus.ASSIGNED);
        assigned.setCondition(VictimCondition.CRITICAL);
        assigned.setEmergencyType(EmergencyType.TSUNAMI);
        assigned.setNumberOfPeople(20);
        assigned.setPriorityLevel(PriorityLevel.LOW);
        assigned.setSeverityScore(1.0);

        VictimRequestDTO updated = victimRequestService.updateVictimRequest(id, assigned);
        flushAndClear();

        VictimRequest stored = victimRequestRepository.findById(id).orElseThrow();
        assertThat(updated.getStatus()).isEqualTo(RequestStatus.ASSIGNED);
        assertThat(stored.getStatus()).isEqualTo(RequestStatus.ASSIGNED);
        assertThat(stored.getPriorityLevel()).isEqualTo(PriorityLevel.CRITICAL);
        assertThat(stored.getSeverityScore()).isEqualTo(100.0);

        victimRequestService.updateVictimRequest(id, statusOnly(RequestStatus.IN_PROGRESS));
        assertThatThrownBy(() -> victimRequestService.updateVictimRequest(id, statusOnly(RequestStatus.COMPLETED)))
                .isInstanceOf(CustomException.class)
                .hasMessage("Victim request cannot be completed without a verified resource allocation");
        flushAndClear();
        assertThat(victimRequestRepository.findById(id).orElseThrow().getStatus()).isEqualTo(RequestStatus.IN_PROGRESS);

        allocateStock(id);
        VictimRequestDTO completed = victimRequestService.updateVictimRequest(id, statusOnly(RequestStatus.COMPLETED));
        flushAndClear();

        assertThat(completed.getStatus()).isEqualTo(RequestStatus.COMPLETED);
        assertThat(victimRequestRepository.findById(id).orElseThrow().getStatus()).isEqualTo(RequestStatus.COMPLETED);
        assertThatThrownBy(() -> victimRequestService.updateVictimRequest(id, statusOnly(RequestStatus.CANCELLED)))
                .isInstanceOf(CustomException.class)
                .hasMessage("Invalid victim request status transition from COMPLETED to CANCELLED");
    }

    @Test
    void listsOpenRequestsByPriorityThenRegistrationTimeThenId() {
        References references = references();
        LocalDateTime earlier = LocalDateTime.of(2026, 1, 2, 8, 0);
        LocalDateTime later = earlier.plusHours(3);

        VictimRequestDTO olderLow = victimRequestService.createVictimRequest(request(
                references, EmergencyType.OTHER, VictimCondition.STABLE, 1, "Older low"));
        VictimRequestDTO newerCritical = victimRequestService.createVictimRequest(request(
                references, EmergencyType.TSUNAMI, VictimCondition.CRITICAL, 20, "Newer critical"));
        VictimRequestDTO newerHigh = victimRequestService.createVictimRequest(request(
                references, EmergencyType.FLOOD, VictimCondition.INJURED, 10, "Newer high"));
        VictimRequestDTO tiedLowerId = victimRequestService.createVictimRequest(request(
                references, EmergencyType.LANDSLIDE, VictimCondition.INJURED, 4, "Tied lower id"));
        VictimRequestDTO tiedHigherId = victimRequestService.createVictimRequest(request(
                references, EmergencyType.FIRE, VictimCondition.STABLE, 6, "Tied higher id"));
        VictimRequestDTO completed = victimRequestService.createVictimRequest(request(
                references, EmergencyType.TSUNAMI, VictimCondition.CRITICAL, 20, "Completed"));
        VictimRequestDTO cancelled = victimRequestService.createVictimRequest(request(
                references, EmergencyType.TSUNAMI, VictimCondition.CRITICAL, 20, "Cancelled"));

        setCreatedAt(UUID.fromString(olderLow.getId()), earlier);
        setCreatedAt(UUID.fromString(newerCritical.getId()), later);
        setCreatedAt(UUID.fromString(newerHigh.getId()), later);
        LocalDateTime tiedAt = earlier.plusMinutes(30);
        UUID lowerId = UUID.fromString("00000000-0000-4000-8000-000000000001");
        UUID higherId = UUID.fromString("00000000-0000-4000-8000-000000000002");
        replaceId(UUID.fromString(tiedLowerId.getId()), lowerId, tiedAt);
        replaceId(UUID.fromString(tiedHigherId.getId()), higherId, tiedAt);

        advance(UUID.fromString(completed.getId()), RequestStatus.ASSIGNED, RequestStatus.IN_PROGRESS, RequestStatus.COMPLETED);
        advance(UUID.fromString(cancelled.getId()), RequestStatus.CANCELLED);

        List<String> openIds = victimRequestService.getOpenVictimRequestsByPriority().stream()
                .map(VictimRequestDTO::getId)
                .toList();

        assertThat(openIds).containsExactly(
                newerCritical.getId(),
                newerHigh.getId(),
                lowerId.toString(),
                higherId.toString(),
                olderLow.getId()
        );
        assertThat(openIds).doesNotContain(completed.getId(), cancelled.getId());
    }

    private void advance(UUID id, RequestStatus... statuses) {
        for (RequestStatus status : statuses) {
            if (status == RequestStatus.COMPLETED) {
                allocateStock(id);
            }
            victimRequestService.updateVictimRequest(id, statusOnly(status));
        }
    }

    private void allocateStock(UUID victimRequestId) {
        Resource resource = new Resource();
        resource.setName("Water");
        resource.setUnit("litre");
        resource.setType(ResourceType.WATER);
        resource = resourceRepository.save(resource);

        InventoryDTO inventory = new InventoryDTO();
        inventory.setQuantityAvailable(1);
        inventory.setResourceId(resource.getId().toString());
        InventoryDTO saved = inventoryService.createInventory(inventory);

        ReservationRequestDTO reservation = new ReservationRequestDTO();
        reservation.setVictimRequestId(victimRequestId.toString());
        reservation.setQuantity(1);
        inventoryStockService.allocate(UUID.fromString(
                inventoryStockService.reserve(UUID.fromString(saved.getId()), reservation).getId()));
    }

    private VictimRequestDTO statusOnly(RequestStatus status) {
        VictimRequestDTO dto = new VictimRequestDTO();
        dto.setStatus(status);
        return dto;
    }

    private VictimRequestDTO request(
            References references,
            EmergencyType emergencyType,
            VictimCondition condition,
            int numberOfPeople,
            String description
    ) {
        VictimRequestDTO dto = new VictimRequestDTO();
        dto.setEmergencyType(emergencyType);
        dto.setAssistanceType(AssistanceType.RESCUE);
        dto.setDescription(description);
        dto.setNumberOfPeople(numberOfPeople);
        dto.setCondition(condition);
        dto.setContactName("Nimal Perera");
        dto.setContactNumber("0712345678");
        dto.setStatus(RequestStatus.PENDING);
        dto.setDisasterEventId(references.eventId().toString());
        GeoLocation pin = geoLocationRepository.findById(references.locationId()).orElseThrow();
        dto.setLatitude(pin.getLatitude());
        dto.setLongitude(pin.getLongitude());
        dto.setAddress(pin.getAddress());
        dto.setDistrict(pin.getDistrict());
        dto.setProvince(pin.getProvince());
        dto.setLocationSource(LocationSource.MANUAL_MAP);
        return dto;
    }

    private References references() {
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
        return new References(event.getId(), victimLocation.getId());
    }

    private void setCreatedAt(UUID id, LocalDateTime createdAt) {
        updateRequest(id, id, createdAt);
    }

    private void replaceId(UUID currentId, UUID newId, LocalDateTime createdAt) {
        updateRequest(currentId, newId, createdAt);
    }

    private void updateRequest(UUID currentId, UUID newId, LocalDateTime createdAt) {
        entityManager.flush();
        entityManager.unwrap(Session.class).doWork(connection -> {
            try (Statement checks = connection.createStatement()) {
                checks.execute("SET FOREIGN_KEY_CHECKS = 0");
            }
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE victim_request SET id = ?, created_at = ? WHERE id = ?");
                 PreparedStatement events = connection.prepareStatement(
                         "UPDATE victim_request_event SET victim_request_id = ? WHERE victim_request_id = ?")) {
                statement.setBytes(1, uuidToBytes(newId));
                statement.setObject(2, createdAt);
                statement.setBytes(3, uuidToBytes(currentId));
                if (statement.executeUpdate() != 1) {
                    throw new IllegalStateException("Victim request row was not updated for " + currentId);
                }
                events.setBytes(1, uuidToBytes(newId));
                events.setBytes(2, uuidToBytes(currentId));
                events.executeUpdate();
            } catch (IllegalStateException exception) {
                throw exception;
            } catch (Exception exception) {
                throw new IllegalStateException("Could not adjust victim request " + currentId, exception);
            } finally {
                try (Statement checks = connection.createStatement()) {
                    checks.execute("SET FOREIGN_KEY_CHECKS = 1");
                } catch (Exception exception) {
                    throw new IllegalStateException("Could not restore foreign key checks", exception);
                }
            }
        });
        entityManager.clear();
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    private static byte[] uuidToBytes(UUID uuid) {
        byte[] bytes = new byte[16];
        ByteBuffer.wrap(bytes)
                .putLong(uuid.getMostSignificantBits())
                .putLong(uuid.getLeastSignificantBits());
        return bytes;
    }

    private record References(UUID eventId, UUID locationId) {
    }
}
