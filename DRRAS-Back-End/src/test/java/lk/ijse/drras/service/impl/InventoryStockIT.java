package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.InventoryDTO;
import lk.ijse.drras.dto.ReservationRequestDTO;
import lk.ijse.drras.dto.ResourceMovementDTO;
import lk.ijse.drras.dto.ResourceReservationDTO;
import lk.ijse.drras.dto.VictimRequestDTO;
import lk.ijse.drras.entity.DisasterEvent;
import lk.ijse.drras.entity.GeoLocation;
import lk.ijse.drras.entity.Inventory;
import lk.ijse.drras.entity.Resource;
import lk.ijse.drras.enums.AssistanceType;
import lk.ijse.drras.enums.DisasterStatus;
import lk.ijse.drras.enums.EmergencyType;
import lk.ijse.drras.enums.MovementType;
import lk.ijse.drras.enums.RequestStatus;
import lk.ijse.drras.enums.ReservationStatus;
import lk.ijse.drras.enums.ResourceType;
import lk.ijse.drras.enums.VictimCondition;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.DisasterEventRepository;
import lk.ijse.drras.repository.GeoLocationRepository;
import lk.ijse.drras.repository.InventoryRepository;
import lk.ijse.drras.repository.ResourceRepository;
import lk.ijse.drras.repository.UserRepository;
import lk.ijse.drras.repository.VictimRequestRepository;
import lk.ijse.drras.service.InventoryService;
import lk.ijse.drras.support.StaffSessions;
import lk.ijse.drras.service.InventoryStockService;
import lk.ijse.drras.service.VictimRequestService;
import lk.ijse.drras.support.MySqlIntegrationTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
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

class InventoryStockIT extends MySqlIntegrationTest {

    @Autowired private InventoryService inventoryService;
    @Autowired private InventoryStockService inventoryStockService;
    @Autowired private VictimRequestService victimRequestService;
    @Autowired private InventoryRepository inventoryRepository;
    @Autowired private ResourceRepository resourceRepository;
    @Autowired private VictimRequestRepository victimRequestRepository;
    @Autowired private UserRepository userRepository;

    @BeforeEach
    void signInOfficer() {
        StaffSessions.signIn(userRepository, "inventory-officer@drras.test", "inventory_officer");
    }

    @AfterEach
    void clearOfficer() {
        SecurityContextHolder.clearContext();
    }
    @Autowired private DisasterEventRepository disasterEventRepository;
    @Autowired private GeoLocationRepository geoLocationRepository;

    @Test
    void reservesReleasesAllocatesAndRecordsTheLedger() {
        UUID requestId = openRequest();
        UUID inventoryId = stock(10);
        try {
            ResourceReservationDTO held = inventoryStockService.reserve(inventoryId, reservation(requestId, 4));
            Inventory afterReserve = inventoryRepository.findById(inventoryId).orElseThrow();
            assertThat(held.getStatus()).isEqualTo(ReservationStatus.ACTIVE);
            assertThat(afterReserve.getQuantityAvailable()).isEqualTo(10);
            assertThat(afterReserve.getQuantityReserved()).isEqualTo(4);
            assertThat(victimRequestRepository.findById(requestId).orElseThrow().getStatus()).isEqualTo(RequestStatus.PENDING);

            ResourceReservationDTO released = inventoryStockService.cancel(UUID.fromString(held.getId()));
            Inventory afterRelease = inventoryRepository.findById(inventoryId).orElseThrow();
            assertThat(released.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
            assertThat(afterRelease.getQuantityAvailable()).isEqualTo(10);
            assertThat(afterRelease.getQuantityReserved()).isEqualTo(0);

            assertThatThrownBy(() -> inventoryStockService.allocate(UUID.fromString(held.getId())))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("Only an active reservation can be allocated");

            ResourceReservationDTO again = inventoryStockService.reserve(inventoryId, reservation(requestId, 4));
            ResourceReservationDTO allocated = inventoryStockService.allocate(UUID.fromString(again.getId()));
            Inventory afterAllocate = inventoryRepository.findById(inventoryId).orElseThrow();
            assertThat(allocated.getStatus()).isEqualTo(ReservationStatus.ALLOCATED);
            assertThat(afterAllocate.getQuantityAvailable()).isEqualTo(6);
            assertThat(afterAllocate.getQuantityReserved()).isEqualTo(0);
            assertThat(victimRequestRepository.findById(requestId).orElseThrow().getStatus()).isEqualTo(RequestStatus.PENDING);

            assertThatThrownBy(() -> inventoryStockService.allocate(UUID.fromString(again.getId())))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("Only an active reservation can be allocated");
            assertThat(inventoryRepository.findById(inventoryId).orElseThrow().getQuantityAvailable()).isEqualTo(6);

            List<ResourceMovementDTO> movements = inventoryStockService.getMovements(inventoryId);
            assertThat(movements).extracting(ResourceMovementDTO::getMovementType)
                    .containsExactly(
                            MovementType.RECEIPT,
                            MovementType.RESERVE,
                            MovementType.RELEASE,
                            MovementType.RESERVE,
                            MovementType.ALLOCATE);
            assertThat(movements).extracting(ResourceMovementDTO::getQuantityAvailableAfter)
                    .containsExactly(10, 10, 10, 10, 6);
            assertThat(movements).extracting(ResourceMovementDTO::getQuantityReservedAfter)
                    .containsExactly(0, 4, 0, 4, 0);
            assertThat(movements.get(4).getVictimRequestId()).isEqualTo(requestId.toString());
            assertThat(movements.get(4).getReservationId()).isEqualTo(again.getId());
        } finally {
            closeRequest(requestId);
        }
    }

    @Test
    void completionRequiresAVerifiedAllocationAndStockCannotGoNegative() {
        UUID requestId = openRequest();
        UUID inventoryId = stock(5);
        try {
            advance(requestId, RequestStatus.ASSIGNED, RequestStatus.IN_PROGRESS);
            assertThatThrownBy(() -> advance(requestId, RequestStatus.COMPLETED))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("Victim request cannot be completed without a verified resource allocation");
            assertThat(victimRequestRepository.findById(requestId).orElseThrow().getStatus())
                    .isEqualTo(RequestStatus.IN_PROGRESS);

            ResourceReservationDTO held = inventoryStockService.reserve(inventoryId, reservation(requestId, 2));
            assertThat(victimRequestRepository.findById(requestId).orElseThrow().getStatus())
                    .isEqualTo(RequestStatus.IN_PROGRESS);
            assertThatThrownBy(() -> advance(requestId, RequestStatus.COMPLETED))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("Victim request cannot be completed without a verified resource allocation");

            inventoryStockService.allocate(UUID.fromString(held.getId()));
            assertThat(victimRequestRepository.findById(requestId).orElseThrow().getStatus())
                    .isEqualTo(RequestStatus.IN_PROGRESS);
            advance(requestId, RequestStatus.COMPLETED);
            assertThat(victimRequestRepository.findById(requestId).orElseThrow().getStatus())
                    .isEqualTo(RequestStatus.COMPLETED);
            assertThat(inventoryRepository.findById(inventoryId).orElseThrow().getQuantityAvailable()).isEqualTo(3);

            InventoryDTO negative = new InventoryDTO();
            negative.setQuantityAvailable(-1);
            negative.setResourceId(resource().getId().toString());
            assertThatThrownBy(() -> inventoryService.createInventory(negative))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("Quantity cannot be negative");

            UUID otherRequest = openRequest();
            extraRequests.add(otherRequest);
            inventoryStockService.reserve(inventoryId, reservation(otherRequest, 2));
            InventoryDTO belowReserved = new InventoryDTO();
            belowReserved.setQuantityAvailable(1);
            belowReserved.setResourceId(inventoryService.getInventoryById(inventoryId).getResourceId());
            assertThatThrownBy(() -> inventoryService.updateInventory(inventoryId, belowReserved))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("On-hand quantity cannot fall below reserved stock");
            Inventory unchanged = inventoryRepository.findById(inventoryId).orElseThrow();
            assertThat(unchanged.getQuantityAvailable()).isEqualTo(3);
            assertThat(unchanged.getQuantityReserved()).isEqualTo(2);
        } finally {
            closeRequest(requestId);
        }
    }

    @Test
    void concurrentReservationsCannotConsumeTheSameFreeStock() throws Exception {
        UUID inventoryId = stock(5);
        UUID firstRequest = openRequest();
        UUID secondRequest = openRequest();
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            List<Future<Attempt>> futures = List.of(
                    executor.submit(() -> attempt(ready, start, inventoryId, firstRequest, 4)),
                    executor.submit(() -> attempt(ready, start, inventoryId, secondRequest, 4))
            );
            assertThat(ready.await(10, TimeUnit.SECONDS)).isTrue();
            start.countDown();

            List<Attempt> attempts = new ArrayList<>();
            for (Future<Attempt> future : futures) {
                attempts.add(future.get(20, TimeUnit.SECONDS));
            }

            assertThat(attempts).filteredOn(Attempt::reserved).hasSize(1);
            assertThat(attempts).filteredOn(attempt -> !attempt.reserved())
                    .extracting(Attempt::error)
                    .containsExactly("Insufficient stock");

            Inventory inventory = inventoryRepository.findById(inventoryId).orElseThrow();
            assertThat(inventory.getQuantityAvailable()).isEqualTo(5);
            assertThat(inventory.getQuantityReserved()).isEqualTo(4);
        } finally {
            executor.shutdownNow();
            closeRequest(firstRequest);
            closeRequest(secondRequest);
        }
    }

    @Test
    void concurrentAllocationsConsumeAReservationOnlyOnce() throws Exception {
        UUID requestId = openRequest();
        UUID inventoryId = stock(5);
        ResourceReservationDTO held = inventoryStockService.reserve(inventoryId, reservation(requestId, 4));
        UUID reservationId = UUID.fromString(held.getId());
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            List<Future<Attempt>> futures = List.of(
                    executor.submit(() -> attemptAllocate(ready, start, reservationId)),
                    executor.submit(() -> attemptAllocate(ready, start, reservationId))
            );
            assertThat(ready.await(10, TimeUnit.SECONDS)).isTrue();
            start.countDown();

            List<Attempt> attempts = new ArrayList<>();
            for (Future<Attempt> future : futures) {
                attempts.add(future.get(20, TimeUnit.SECONDS));
            }

            assertThat(attempts).filteredOn(Attempt::reserved).hasSize(1);
            assertThat(attempts).filteredOn(attempt -> !attempt.reserved())
                    .extracting(Attempt::error)
                    .containsExactly("Only an active reservation can be allocated");

            Inventory inventory = inventoryRepository.findById(inventoryId).orElseThrow();
            assertThat(inventory.getQuantityAvailable()).isEqualTo(1);
            assertThat(inventory.getQuantityReserved()).isEqualTo(0);
            assertThat(inventoryStockService.getReservation(reservationId).getStatus())
                    .isEqualTo(ReservationStatus.ALLOCATED);
        } finally {
            executor.shutdownNow();
            closeRequest(requestId);
        }
    }

    private Attempt attempt(
            CountDownLatch ready,
            CountDownLatch start,
            UUID inventoryId,
            UUID requestId,
            int quantity
    ) {
        ready.countDown();
        try {
            if (!start.await(10, TimeUnit.SECONDS)) {
                return new Attempt(false, "Timed out waiting to reserve");
            }
            inventoryStockService.reserve(inventoryId, reservation(requestId, quantity));
            return new Attempt(true, null);
        } catch (CustomException exception) {
            return new Attempt(false, exception.getMessage());
        } catch (Exception exception) {
            return new Attempt(false, exception.getClass().getSimpleName() + ": " + exception.getMessage());
        }
    }

    private Attempt attemptAllocate(CountDownLatch ready, CountDownLatch start, UUID reservationId) {
        ready.countDown();
        try {
            if (!start.await(10, TimeUnit.SECONDS)) {
                return new Attempt(false, "Timed out waiting to allocate");
            }
            inventoryStockService.allocate(reservationId);
            return new Attempt(true, null);
        } catch (CustomException exception) {
            return new Attempt(false, exception.getMessage());
        } catch (Exception exception) {
            return new Attempt(false, exception.getClass().getSimpleName() + ": " + exception.getMessage());
        }
    }

    private UUID stock(int quantity) {
        Resource resource = resource();
        InventoryDTO dto = new InventoryDTO();
        dto.setQuantityAvailable(quantity);
        dto.setResourceId(resource.getId().toString());
        return UUID.fromString(inventoryService.createInventory(dto).getId());
    }

    private Resource resource() {
        Resource resource = new Resource();
        resource.setName("Water");
        resource.setUnit("litre");
        resource.setType(ResourceType.WATER);
        return resourceRepository.save(resource);
    }

    private ReservationRequestDTO reservation(UUID requestId, int quantity) {
        ReservationRequestDTO dto = new ReservationRequestDTO();
        dto.setVictimRequestId(requestId.toString());
        dto.setQuantity(quantity);
        return dto;
    }

    private UUID openRequest() {
        GeoLocation location = new GeoLocation();
        location.setLatitude(6.9271);
        location.setLongitude(79.8612);
        location.setAddress("Main Street");
        location.setDistrict("Colombo");
        location.setProvince("Western");
        location = geoLocationRepository.save(location);

        DisasterEvent event = new DisasterEvent();
        event.setDisasterType(EmergencyType.FLOOD);
        event.setDescription("River flood");
        event.setStartTime(LocalDateTime.of(2026, 1, 1, 6, 0));
        event.setStatus(DisasterStatus.ACTIVE);
        event.setLocation(location);
        event = disasterEventRepository.save(event);

        VictimRequestDTO dto = new VictimRequestDTO();
        dto.setEmergencyType(EmergencyType.FLOOD);
        dto.setAssistanceType(AssistanceType.RESCUE);
        dto.setDescription("Needs drinking water");
        dto.setNumberOfPeople(5);
        dto.setCondition(VictimCondition.INJURED);
        dto.setContactName("Nimal Perera");
        dto.setContactNumber("0712345678");
        dto.setStatus(RequestStatus.PENDING);
        dto.setDisasterEventId(event.getId().toString());
        dto.setLocationId(location.getId().toString());
        return UUID.fromString(victimRequestService.createVictimRequest(dto).getId());
    }

    private final List<UUID> extraRequests = new ArrayList<>();

    private void advance(UUID requestId, RequestStatus... statuses) {
        for (RequestStatus status : statuses) {
            VictimRequestDTO dto = new VictimRequestDTO();
            dto.setStatus(status);
            victimRequestService.updateVictimRequest(requestId, dto);
        }
    }

    private void closeRequest(UUID requestId) {
        closeIfOpen(requestId);
        for (UUID extra : extraRequests) {
            closeIfOpen(extra);
        }
        extraRequests.clear();
    }

    private void closeIfOpen(UUID requestId) {
        victimRequestRepository.findById(requestId).ifPresent(request -> {
            if (request.getStatus() != null && request.getStatus().isOpen()) {
                VictimRequestDTO dto = new VictimRequestDTO();
                dto.setStatus(RequestStatus.CANCELLED);
                victimRequestService.updateVictimRequest(requestId, dto);
            }
        });
    }

    private record Attempt(boolean reserved, String error) {
    }
}
