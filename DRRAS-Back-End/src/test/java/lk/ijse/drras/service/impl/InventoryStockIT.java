package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.inventory.InventoryDTO;
import lk.ijse.drras.dto.inventory.ReservationRequestDTO;
import lk.ijse.drras.dto.inventory.ResourceMovementDTO;
import lk.ijse.drras.dto.inventory.ResourceReservationDTO;
import lk.ijse.drras.dto.victim.VictimRequestDTO;
import lk.ijse.drras.entity.disaster.DisasterEvent;
import lk.ijse.drras.entity.geo.GeoLocation;
import lk.ijse.drras.entity.inventory.Inventory;
import lk.ijse.drras.entity.Resource;
import lk.ijse.drras.enums.victim.AssistanceType;
import lk.ijse.drras.enums.disaster.DisasterStatus;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lk.ijse.drras.enums.inventory.MovementType;
import lk.ijse.drras.enums.victim.RequestStatus;
import lk.ijse.drras.enums.inventory.ReservationStatus;
import lk.ijse.drras.enums.ResourceType;
import lk.ijse.drras.enums.victim.VictimCondition;
import lk.ijse.drras.exception.ConflictException;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.disaster.DisasterEventRepository;
import lk.ijse.drras.repository.geo.GeoLocationRepository;
import lk.ijse.drras.repository.inventory.InventoryRepository;
import lk.ijse.drras.repository.ResourceRepository;
import lk.ijse.drras.repository.user.UserRepository;
import lk.ijse.drras.repository.victim.VictimRequestRepository;
import lk.ijse.drras.service.inventory.InventoryService;
import lk.ijse.drras.service.inventory.InventoryStockService;
import lk.ijse.drras.service.resource.ResourceService;
import lk.ijse.drras.service.victim.VictimRequestService;
import lk.ijse.drras.support.StaffSessions;
import lk.ijse.drras.support.MySqlIntegrationTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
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
    @Autowired private ResourceService resourceService;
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
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        try {
            List<Future<Attempt>> futures = List.of(
                    executor.submit(() -> attempt(ready, start, authentication, inventoryId, firstRequest, 4)),
                    executor.submit(() -> attempt(ready, start, authentication, inventoryId, secondRequest, 4))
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
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        try {
            List<Future<Attempt>> futures = List.of(
                    executor.submit(() -> attemptAllocate(ready, start, authentication, reservationId)),
                    executor.submit(() -> attemptAllocate(ready, start, authentication, reservationId))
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

    @Test
    void receiptIncreasesFreeStockAndLowStockUsesThatFreeQuantity() {
        Resource resource = resource();
        UUID scarce = stock(resource, 2);
        UUID held = stock(resource, 10);
        UUID requestId = openRequest();
        try {
            inventoryStockService.receive(scarce, 1);
            InventoryDTO afterReceipt = inventoryService.getInventoryById(scarce);
            assertThat(afterReceipt.getQuantityAvailable()).isEqualTo(3);
            assertThat(afterReceipt.getQuantityReserved()).isZero();
            assertThat(afterReceipt.getQuantityFree()).isEqualTo(3);

            inventoryStockService.reserve(held, reservation(requestId, 8));
            InventoryDTO afterReserve = inventoryService.getInventoryById(held);
            assertThat(afterReserve.getQuantityAvailable()).isEqualTo(10);
            assertThat(afterReserve.getQuantityReserved()).isEqualTo(8);
            assertThat(afterReserve.getQuantityFree()).isEqualTo(2);

            assertThat(inventoryService.getAllInventory(resource.getId()))
                    .extracting(InventoryDTO::getId)
                    .containsExactlyInAnyOrder(scarce.toString(), held.toString());

            assertThat(inventoryService.getLowStock(2))
                    .extracting(InventoryDTO::getId)
                    .contains(held.toString())
                    .doesNotContain(scarce.toString());
            assertThat(inventoryService.getLowStock(3))
                    .extracting(InventoryDTO::getId)
                    .contains(scarce.toString(), held.toString());
            assertThatThrownBy(() -> inventoryService.getLowStock(-1))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("Low-stock threshold cannot be negative");

            List<ResourceMovementDTO> movements = inventoryStockService.getMovements(scarce);
            assertThat(movements).extracting(ResourceMovementDTO::getMovementType)
                    .containsExactly(MovementType.RECEIPT, MovementType.RECEIPT);
            assertThat(movements.get(1).getQuantity()).isEqualTo(1);
            assertThat(movements.get(1).getQuantityAvailableAfter()).isEqualTo(3);
            assertThat(movements.get(1).getQuantityReservedAfter()).isZero();
        } finally {
            closeRequest(requestId);
        }
    }

    @Test
    void rejectedReceiptAndRejectedAdjustmentLeaveCommittedStockUnchanged() {
        UUID inventoryId = stock(5);
        inventoryStockService.receive(inventoryId, 2);
        assertThatThrownBy(() -> inventoryStockService.receive(inventoryId, 0))
                .isInstanceOf(CustomException.class)
                .hasMessage("Receipt quantity must be positive");
        assertThatThrownBy(() -> inventoryStockService.receive(inventoryId, -1))
                .isInstanceOf(CustomException.class)
                .hasMessage("Receipt quantity must be positive");

        UUID requestId = openRequest();
        try {
            inventoryStockService.reserve(inventoryId, reservation(requestId, 4));
            InventoryDTO adjustment = new InventoryDTO();
            adjustment.setQuantityAvailable(3);
            adjustment.setResourceId(inventoryService.getInventoryById(inventoryId).getResourceId());
            assertThatThrownBy(() -> inventoryService.updateInventory(inventoryId, adjustment))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("On-hand quantity cannot fall below reserved stock");

            Inventory inventory = inventoryRepository.findById(inventoryId).orElseThrow();
            assertThat(inventory.getQuantityAvailable()).isEqualTo(7);
            assertThat(inventory.getQuantityReserved()).isEqualTo(4);
            assertThat(inventoryStockService.getMovements(inventoryId))
                    .extracting(ResourceMovementDTO::getMovementType)
                    .containsExactly(MovementType.RECEIPT, MovementType.RECEIPT, MovementType.RESERVE);
            assertThat(inventoryStockService.getMovements(inventoryId))
                    .extracting(ResourceMovementDTO::getQuantityAvailableAfter)
                    .containsExactly(5, 7, 7);
        } finally {
            closeRequest(requestId);
        }
    }

    @Test
    void concurrentReceiptsBothIncreaseOnHandStock() throws Exception {
        UUID inventoryId = stock(10);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        try {
            List<Future<Attempt>> futures = List.of(
                    executor.submit(() -> attemptReceive(ready, start, authentication, inventoryId, 4)),
                    executor.submit(() -> attemptReceive(ready, start, authentication, inventoryId, 4))
            );
            assertThat(ready.await(10, TimeUnit.SECONDS)).isTrue();
            start.countDown();

            List<Attempt> attempts = new ArrayList<>();
            for (Future<Attempt> future : futures) {
                attempts.add(future.get(20, TimeUnit.SECONDS));
            }

            assertThat(attempts).filteredOn(attempt -> !attempt.reserved())
                    .extracting(Attempt::error)
                    .isEmpty();
            Inventory inventory = inventoryRepository.findById(inventoryId).orElseThrow();
            assertThat(inventory.getQuantityAvailable()).isEqualTo(18);
            assertThat(inventory.getQuantityReserved()).isZero();
            assertThat(inventoryStockService.getMovements(inventoryId))
                    .extracting(ResourceMovementDTO::getQuantity)
                    .containsExactly(10, 4, 4);
            assertThat(inventoryStockService.getMovements(inventoryId))
                    .extracting(ResourceMovementDTO::getQuantityAvailableAfter)
                    .containsExactly(10, 14, 18);
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void missingRecordsAreNotFoundAndAReferencedResourceCannotBeDeleted() {
        UUID missing = UUID.randomUUID();
        assertThatThrownBy(() -> inventoryService.getInventoryById(missing))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Inventory not found")
                .extracting(thrown -> ((ResourceNotFoundException) thrown).getStatus())
                .isEqualTo(HttpStatus.NOT_FOUND);
        assertThatThrownBy(() -> inventoryStockService.getReservation(missing))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Reservation not found")
                .extracting(thrown -> ((ResourceNotFoundException) thrown).getStatus())
                .isEqualTo(HttpStatus.NOT_FOUND);
        assertThatThrownBy(() -> inventoryStockService.getMovements(missing))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Inventory not found");
        assertThatThrownBy(() -> resourceService.getResourceById(missing))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Resource not found");

        Resource unused = resource();
        resourceService.deleteResource(unused.getId());
        assertThat(resourceRepository.findById(unused.getId())).isEmpty();

        Resource referenced = resource();
        UUID inventoryId = stock(referenced, 1);
        assertThatThrownBy(() -> resourceService.deleteResource(referenced.getId()))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Resource cannot be deleted while inventory records reference it")
                .extracting(thrown -> ((ConflictException) thrown).getStatus())
                .isEqualTo(HttpStatus.CONFLICT);
        assertThat(resourceRepository.findById(referenced.getId())).isPresent();
        assertThat(inventoryRepository.findById(inventoryId)).isPresent();
    }

    @Test
    void transferReturnAndReconciliationStayTraceable() {
        Resource water = resource();
        UUID sourceId = stock(water, 10);
        UUID destinationId = stock(water, 1);
        Resource blankets = resource();
        blankets.setName("Blankets");
        blankets.setType(ResourceType.BLANKETS);
        blankets = resourceRepository.save(blankets);
        UUID otherId = stock(blankets, 5);
        UUID requestId = openRequest();
        try {
            var transfer = inventoryStockService.transfer(sourceId, destinationId, 4, "Move to the clinic");
            var sides = inventoryStockService.getTransfer(transfer.getTransferId());

            assertThat(sides).hasSize(2);
            assertThat(sides).extracting(ResourceMovementDTO::getTransferId)
                    .containsOnly(transfer.getTransferId().toString());
            assertThat(sides).extracting(ResourceMovementDTO::getMovementType)
                    .containsExactlyInAnyOrder(MovementType.TRANSFER_OUT, MovementType.TRANSFER_IN);
            assertThat(sides).allMatch(movement -> movement.getActorId() != null && movement.getReason() != null);
            assertThat(inventoryRepository.findById(sourceId).orElseThrow().getQuantityAvailable()).isEqualTo(6);
            assertThat(inventoryRepository.findById(destinationId).orElseThrow().getQuantityAvailable()).isEqualTo(5);
            assertThat(inventoryRepository.findById(sourceId).orElseThrow().getQuantityReserved()).isZero();

            assertThatThrownBy(() -> inventoryStockService.transfer(sourceId, destinationId, 20, "Too much"))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("Insufficient stock");
            assertThatThrownBy(() -> inventoryStockService.transfer(sourceId, otherId, 1, "Wrong resource"))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("Stock can only be transferred between records of the same resource");
            assertThat(inventoryRepository.findById(sourceId).orElseThrow().getQuantityAvailable()).isEqualTo(6);

            var held = inventoryStockService.reserve(sourceId, reservation(requestId, 2));
            inventoryStockService.allocate(UUID.fromString(held.getId()));
            var returned = inventoryStockService.returnDelivered(
                    UUID.fromString(held.getId()), 2, "Unopened packs");
            assertThat(returned.getMovementType()).isEqualTo(MovementType.RETURN);
            assertThat(returned.getActorId()).isNotNull();
            assertThat(inventoryRepository.findById(sourceId).orElseThrow().getQuantityAvailable()).isEqualTo(6);
            assertThatThrownBy(() -> inventoryStockService.returnDelivered(
                    UUID.fromString(held.getId()), 1, "Nothing left"))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("Return quantity exceeds delivered stock");

            assertThat(inventoryStockService.reconcile(sourceId).isConsistent()).isTrue();
            Inventory drifted = inventoryRepository.findById(sourceId).orElseThrow();
            drifted.setQuantityAvailable(99);
            inventoryRepository.saveAndFlush(drifted);
            assertThat(inventoryStockService.reconcile(sourceId).isConsistent()).isFalse();
            assertThat(inventoryStockService.reconcile(sourceId).getFinding())
                    .isEqualTo("Inventory quantities do not match the ledger");
            drifted.setQuantityAvailable(6);
            inventoryRepository.saveAndFlush(drifted);
        } finally {
            closeRequest(requestId);
        }
    }

    private Attempt attempt(
            CountDownLatch ready,
            CountDownLatch start,
            Authentication authentication,
            UUID inventoryId,
            UUID requestId,
            int quantity
    ) {
        ready.countDown();
        try {
            if (!start.await(10, TimeUnit.SECONDS)) {
                return new Attempt(false, "Timed out waiting to reserve");
            }
            SecurityContextHolder.getContext().setAuthentication(authentication);
            inventoryStockService.reserve(inventoryId, reservation(requestId, quantity));
            return new Attempt(true, null);
        } catch (CustomException exception) {
            return new Attempt(false, exception.getMessage());
        } catch (Exception exception) {
            return new Attempt(false, exception.getClass().getSimpleName() + ": " + exception.getMessage());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private Attempt attemptReceive(
            CountDownLatch ready,
            CountDownLatch start,
            Authentication authentication,
            UUID inventoryId,
            int quantity
    ) {
        ready.countDown();
        try {
            if (!start.await(10, TimeUnit.SECONDS)) {
                return new Attempt(false, "Timed out waiting to receive");
            }
            SecurityContextHolder.getContext().setAuthentication(authentication);
            inventoryStockService.receive(inventoryId, quantity);
            return new Attempt(true, null);
        } catch (Exception exception) {
            return new Attempt(false, exception.getClass().getSimpleName() + ": " + exception.getMessage());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private Attempt attemptAllocate(
            CountDownLatch ready,
            CountDownLatch start,
            Authentication authentication,
            UUID reservationId
    ) {
        ready.countDown();
        try {
            if (!start.await(10, TimeUnit.SECONDS)) {
                return new Attempt(false, "Timed out waiting to allocate");
            }
            SecurityContextHolder.getContext().setAuthentication(authentication);
            inventoryStockService.allocate(reservationId);
            return new Attempt(true, null);
        } catch (CustomException exception) {
            return new Attempt(false, exception.getMessage());
        } catch (Exception exception) {
            return new Attempt(false, exception.getClass().getSimpleName() + ": " + exception.getMessage());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private UUID stock(int quantity) {
        return stock(resource(), quantity);
    }

    private UUID stock(Resource resource, int quantity) {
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
        dto.setAssistanceType(AssistanceType.RESCUE);
        dto.setDescription("Needs drinking water");
        dto.setNumberOfPeople(5);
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
