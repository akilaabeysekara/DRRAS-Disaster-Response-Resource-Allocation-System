package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.distribution.AidDistributionDTO;
import lk.ijse.drras.dto.distribution.AidPackageItemDTO;
import lk.ijse.drras.dto.distribution.DistributionEventDTO;
import lk.ijse.drras.dto.distribution.DistributionLineDTO;
import lk.ijse.drras.dto.distribution.HandoverConfirmDTO;
import lk.ijse.drras.dto.donation.DonationDTO;
import lk.ijse.drras.dto.donation.DonationEventDTO;
import lk.ijse.drras.dto.donation.DonationItemDTO;
import lk.ijse.drras.dto.donation.DonationPaymentDTO;
import lk.ijse.drras.dto.victim.VictimRequestDTO;
import lk.ijse.drras.entity.distribution.AidPackage;
import lk.ijse.drras.entity.disaster.DisasterEvent;
import lk.ijse.drras.entity.donation.Donor;
import lk.ijse.drras.entity.geo.GeoLocation;
import lk.ijse.drras.entity.inventory.Inventory;
import lk.ijse.drras.entity.Resource;
import lk.ijse.drras.entity.inventory.ResourceReservation;
import lk.ijse.drras.enums.distribution.AcknowledgementType;
import lk.ijse.drras.enums.distribution.AidPackageType;
import lk.ijse.drras.enums.victim.AssistanceType;
import lk.ijse.drras.enums.distribution.DistributionEventType;
import lk.ijse.drras.enums.distribution.HandoverReason;
import lk.ijse.drras.enums.donation.CurrencyType;
import lk.ijse.drras.enums.distribution.DistributionStatus;
import lk.ijse.drras.enums.donation.DonationStatus;
import lk.ijse.drras.enums.donation.DonationType;
import lk.ijse.drras.enums.disaster.DisasterStatus;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lk.ijse.drras.enums.inventory.MovementType;
import lk.ijse.drras.enums.donation.PaymentMethod;
import lk.ijse.drras.enums.victim.RequestStatus;
import lk.ijse.drras.enums.inventory.ReservationStatus;
import lk.ijse.drras.enums.ResourceType;
import lk.ijse.drras.enums.victim.VictimCondition;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.distribution.AidPackageRepository;
import lk.ijse.drras.repository.disaster.DisasterEventRepository;
import lk.ijse.drras.repository.donation.DonorRepository;
import lk.ijse.drras.repository.geo.GeoLocationRepository;
import lk.ijse.drras.repository.inventory.InventoryRepository;
import lk.ijse.drras.repository.ResourceRepository;
import lk.ijse.drras.repository.inventory.ResourceReservationRepository;
import lk.ijse.drras.repository.user.UserRepository;
import lk.ijse.drras.repository.victim.VictimRequestRepository;
import lk.ijse.drras.support.StaffSessions;
import lk.ijse.drras.service.distribution.AidDistributionService;
import lk.ijse.drras.service.distribution.AidPackageItemService;
import lk.ijse.drras.service.donation.DonationItemService;
import lk.ijse.drras.service.donation.DonationPaymentService;
import lk.ijse.drras.service.donation.DonationService;
import lk.ijse.drras.service.inventory.InventoryStockService;
import lk.ijse.drras.service.victim.VictimRequestService;
import lk.ijse.drras.support.MySqlIntegrationTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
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
import static org.assertj.core.api.Assertions.tuple;

class DonationAidIT extends MySqlIntegrationTest {

    @Autowired private DonationService donationService;
    @Autowired private DonationItemService donationItemService;
    @Autowired private DonationPaymentService donationPaymentService;
    @Autowired private AidPackageItemService aidPackageItemService;
    @Autowired private AidDistributionService aidDistributionService;
    @Autowired private VictimRequestService victimRequestService;
    @Autowired private InventoryStockService inventoryStockService;
    @Autowired private DonorRepository donorRepository;
    @Autowired private ResourceRepository resourceRepository;
    @Autowired private InventoryRepository inventoryRepository;
    @Autowired private ResourceReservationRepository resourceReservationRepository;
    @Autowired private AidPackageRepository aidPackageRepository;
    @Autowired private VictimRequestRepository victimRequestRepository;
    @Autowired private UserRepository userRepository;

    @BeforeEach
    void signInOfficer() {
        StaffSessions.signIn(userRepository, "donation-officer@drras.test", "donation_officer");
    }

    @AfterEach
    void clearOfficer() {
        SecurityContextHolder.clearContext();
    }
    @Autowired private DisasterEventRepository disasterEventRepository;
    @Autowired private GeoLocationRepository geoLocationRepository;

    private final List<UUID> openRequests = new ArrayList<>();

    @Test
    void verifiedGoodsReachRecipientsWithoutBeingConsumedTwice() {
        Donor donor = donor();
        Resource water = resource();
        UUID requestId = openRequest();
        try {
            DonationDTO goods = donation(donor, DonationType.GOODS);
            assertThat(goods.getStatus()).isEqualTo(DonationStatus.PENDING);
            assertThatThrownBy(() -> donationPaymentService.createPayment(payment(goods.getId(), "PAY-GOODS")))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("Payments belong on a monetary donation");

            DonationItemDTO item = new DonationItemDTO();
            item.setDonationId(goods.getId());
            item.setResourceId(water.getId().toString());
            item.setQuantity(4);
            donationItemService.createDonationItem(item);

            DonationDTO verifiedGoods = donationService.verifyDonation(UUID.fromString(goods.getId()));
            Inventory stock = inventoryRepository.findByResource_IdOrderByIdAsc(water.getId()).get(0);
            assertThat(verifiedGoods.getStatus()).isEqualTo(DonationStatus.VERIFIED);
            assertThat(stock.getQuantityAvailable()).isEqualTo(4);
            assertThat(stock.getQuantityReserved()).isZero();
            assertThat(inventoryStockService.getMovements(stock.getId()))
                    .extracting(movement -> movement.getMovementType())
                    .containsExactly(MovementType.RECEIPT);
            assertThatThrownBy(() -> donationService.verifyDonation(UUID.fromString(goods.getId())))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("Invalid donation status transition from VERIFIED to VERIFIED");

            DonationDTO money = donation(donor, DonationType.MONEY);
            assertThatThrownBy(() -> donationService.verifyDonation(UUID.fromString(money.getId())))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("A monetary donation needs a payment before it can be verified");
            donationPaymentService.createPayment(payment(money.getId(), "PAY-1001"));
            assertThatThrownBy(() -> donationPaymentService.createPayment(payment(money.getId(), "PAY-1001")))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("Payment reference has already been recorded");
            DonationDTO verifiedMoney = donationService.verifyDonation(UUID.fromString(money.getId()));
            assertThat(verifiedMoney.getStatus()).isEqualTo(DonationStatus.VERIFIED);
            assertThat(inventoryRepository.findByResource_IdOrderByIdAsc(water.getId()).get(0).getQuantityAvailable())
                    .isEqualTo(4);

            AidPackage aidPackage = aidPackage();
            AidPackageItemDTO contents = new AidPackageItemDTO();
            contents.setAidPackageId(aidPackage.getId().toString());
            contents.setResourceId(water.getId().toString());
            contents.setQuantity(2);
            aidPackageItemService.createAidPackageItem(contents);

            assertThat(aidDistributionService.getPriorityCandidates())
                    .extracting(VictimRequestDTO::getId)
                    .contains(requestId.toString());

            AidDistributionDTO allocated = distribute(aidPackage.getId(), requestId, 1);
            Inventory held = inventoryRepository.findById(stock.getId()).orElseThrow();
            assertThat(allocated.getStatus()).isEqualTo(DistributionStatus.ALLOCATED);
            assertThat(held.getQuantityAvailable()).isEqualTo(4);
            assertThat(held.getQuantityReserved()).isEqualTo(2);
            assertThat(victimRequestRepository.findById(requestId).orElseThrow().getStatus())
                    .isEqualTo(RequestStatus.PENDING);
            assertThatThrownBy(() -> distribute(aidPackage.getId(), requestId, 1))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("Aid package is already being distributed to this victim request");
            assertThat(inventoryRepository.findById(stock.getId()).orElseThrow().getQuantityReserved()).isEqualTo(2);

            aidDistributionService.dispatch(UUID.fromString(allocated.getId()));
            aidDistributionService.deliver(UUID.fromString(allocated.getId()));
            AidDistributionDTO confirmed = aidDistributionService.confirm(UUID.fromString(allocated.getId()));
            Inventory consumed = inventoryRepository.findById(stock.getId()).orElseThrow();
            assertThat(confirmed.getStatus()).isEqualTo(DistributionStatus.CONFIRMED);
            assertThat(consumed.getQuantityAvailable()).isEqualTo(2);
            assertThat(consumed.getQuantityReserved()).isZero();
            assertThat(victimRequestRepository.findById(requestId).orElseThrow().getStatus())
                    .isEqualTo(RequestStatus.PENDING);
            assertThatThrownBy(() -> aidDistributionService.confirm(UUID.fromString(allocated.getId())))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("Invalid aid distribution status transition from CONFIRMED to CONFIRMED");

            advance(requestId, RequestStatus.ASSIGNED, RequestStatus.IN_PROGRESS, RequestStatus.COMPLETED);
            assertThat(victimRequestRepository.findById(requestId).orElseThrow().getStatus())
                    .isEqualTo(RequestStatus.COMPLETED);

            assertThat(donationService.getDonationHistory(UUID.fromString(goods.getId())))
                    .extracting(DonationEventDTO::getMessage)
                    .contains(
                            "Donation registered.",
                            "Stock received: 4 Water.",
                            "Donation verified and physical stock received.");
            assertThat(aidDistributionService.getDistributionHistory(UUID.fromString(allocated.getId())))
                    .extracting(DistributionEventDTO::getEventType, DistributionEventDTO::getActorId, DistributionEventDTO::getMessage)
                    .containsExactly(
                            tuple(DistributionEventType.ALLOCATED, officerId(),
                                    "Aid package allocated to the victim request. Priority is LOW."),
                            tuple(DistributionEventType.DISPATCHED, officerId(), "Aid package dispatched."),
                            tuple(DistributionEventType.DELIVERED, officerId(), "Aid package delivered."),
                            tuple(DistributionEventType.CONFIRMED, officerId(),
                                    "Recipient confirmed delivery and stock was consumed."));
            assertThat(inventoryStockService.getMovements(stock.getId()))
                    .extracting(movement -> movement.getMovementType())
                    .contains(MovementType.RECEIPT, MovementType.RESERVE, MovementType.ALLOCATE);
        } finally {
            closeAll();
        }
    }

    @Test
    void cancellationReleasesReservedStockAndShortageRollsBack() {
        Donor donor = donor();
        Resource blankets = resource();
        blankets.setName("Blankets");
        blankets = resourceRepository.save(blankets);
        UUID requestId = openRequest();
        try {
            DonationDTO goods = donation(donor, DonationType.GOODS);
            DonationItemDTO item = new DonationItemDTO();
            item.setDonationId(goods.getId());
            item.setResourceId(blankets.getId().toString());
            item.setQuantity(2);
            donationItemService.createDonationItem(item);
            donationService.verifyDonation(UUID.fromString(goods.getId()));
            UUID inventoryId = inventoryRepository.findByResource_IdOrderByIdAsc(blankets.getId()).get(0).getId();

            AidPackage aidPackage = aidPackage();
            AidPackageItemDTO contents = new AidPackageItemDTO();
            contents.setAidPackageId(aidPackage.getId().toString());
            contents.setResourceId(blankets.getId().toString());
            contents.setQuantity(2);
            aidPackageItemService.createAidPackageItem(contents);

            AidDistributionDTO allocated = distribute(aidPackage.getId(), requestId, 1);
            aidDistributionService.cancel(UUID.fromString(allocated.getId()));
            Inventory released = inventoryRepository.findById(inventoryId).orElseThrow();
            assertThat(released.getQuantityAvailable()).isEqualTo(2);
            assertThat(released.getQuantityReserved()).isZero();
            assertThat(aidDistributionService.getDistributionHistory(UUID.fromString(allocated.getId())))
                    .extracting(DistributionEventDTO::getEventType, DistributionEventDTO::getActorId)
                    .containsExactly(
                            tuple(DistributionEventType.ALLOCATED, officerId()),
                            tuple(DistributionEventType.CANCELLED, officerId()));

            assertThatThrownBy(() -> distribute(aidPackage.getId(), requestId, 2))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("Insufficient stock");
            Inventory unchanged = inventoryRepository.findById(inventoryId).orElseThrow();
            assertThat(unchanged.getQuantityAvailable()).isEqualTo(2);
            assertThat(unchanged.getQuantityReserved()).isZero();
        } finally {
            closeAll();
        }
    }

    @Test
    void confirmCanReturnSomeItemsAndWriteOffOthersOnTheSameLine() {
        Donor donor = donor();
        Resource rice = resource("Ration rice", ResourceType.FOOD);
        UUID inventoryId = receiveGoods(donor, rice, 10);
        UUID requestId = openRequest();
        AidPackage aidPackage = aidPackage();
        addItem(aidPackage, rice, 5);
        try {
            AidDistributionDTO allocated = distribute(aidPackage.getId(), requestId, 1);
            aidDistributionService.dispatch(UUID.fromString(allocated.getId()));
            aidDistributionService.deliver(UUID.fromString(allocated.getId()));
            ResourceReservation reservation = resourceReservationRepository
                    .findByVictimRequest_IdAndStatusIn(requestId, List.of(ReservationStatus.ACTIVE))
                    .get(0);

            HandoverConfirmDTO.Line line = new HandoverConfirmDTO.Line();
            line.setReservationId(reservation.getId().toString());
            line.setDeliveredQuantity(3);
            line.setReturnedQuantity(1);
            line.setWrittenOffQuantity(1);
            line.setReason(HandoverReason.DAMAGED);
            HandoverConfirmDTO handover = new HandoverConfirmDTO();
            handover.setAcknowledgement(AcknowledgementType.RECIPIENT);
            handover.setLines(List.of(line));
            aidDistributionService.confirm(UUID.fromString(allocated.getId()), handover);

            DistributionLineDTO stored = aidDistributionService.getLines(UUID.fromString(allocated.getId())).get(0);
            assertThat(stored.getPlannedQuantity()).isEqualTo(5);
            assertThat(stored.getDeliveredQuantity()).isEqualTo(3);
            assertThat(stored.getReturnedQuantity()).isEqualTo(1);
            assertThat(stored.getWrittenOffQuantity()).isEqualTo(1);
            assertThat(stored.getReason()).isEqualTo(HandoverReason.DAMAGED);
            assertThat(reservation.getQuantity()).isEqualTo(5);
            assertThat(inventoryRepository.findById(inventoryId).orElseThrow())
                    .extracting(Inventory::getQuantityAvailable, Inventory::getQuantityReserved)
                    .containsExactly(6, 0);
            assertThat(inventoryStockService.getMovements(inventoryId))
                    .filteredOn(movement -> movement.getMovementType() != MovementType.RECEIPT)
                    .extracting(
                            movement -> movement.getMovementType(),
                            movement -> movement.getQuantity(),
                            movement -> movement.getQuantityAvailableAfter(),
                            movement -> movement.getQuantityReservedAfter())
                    .containsExactlyInAnyOrder(
                            tuple(MovementType.RESERVE, 5, 10, 5),
                            tuple(MovementType.ALLOCATE, 3, 7, 2),
                            tuple(MovementType.RELEASE, 1, 7, 1),
                            tuple(MovementType.WRITE_OFF, 1, 6, 0));
            assertThat(aidPackageItemService.getAllAidPackageItems())
                    .filteredOn(item -> aidPackage.getId().toString().equals(item.getAidPackageId()))
                    .extracting(AidPackageItemDTO::getQuantity)
                    .containsExactly(5);
            assertThatThrownBy(() -> aidDistributionService.confirm(UUID.fromString(allocated.getId()), handover))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("Invalid aid distribution status transition from CONFIRMED to CONFIRMED");
            assertThat(aidDistributionService.getLines(UUID.fromString(allocated.getId()))).hasSize(1);
        } finally {
            closeAll();
        }
    }

    @Test
    void concurrentAllocationsOfTheSamePackageCannotBothSucceed() throws Exception {
        Donor donor = donor();
        Resource water = resource("Concurrent water", ResourceType.WATER);
        UUID inventoryId = receiveGoods(donor, water, 10);
        UUID requestId = openRequest();
        AidPackage aidPackage = aidPackage();
        addItem(aidPackage, water, 2);
        try {
            List<Outcome> outcomes = race(
                    () -> distribute(aidPackage.getId(), requestId, 1),
                    () -> distribute(aidPackage.getId(), requestId, 1)
            );

            assertThat(outcomes).filteredOn(Outcome::succeeded).hasSize(1);
            assertThat(outcomes).filteredOn(outcome -> !outcome.succeeded())
                    .extracting(Outcome::error)
                    .containsExactly("Aid package is already being distributed to this victim request");
            Inventory stock = inventoryRepository.findById(inventoryId).orElseThrow();
            assertThat(stock.getQuantityAvailable()).isEqualTo(10);
            assertThat(stock.getQuantityReserved()).isEqualTo(2);
        } finally {
            closeAll();
        }
    }

    @Test
    void concurrentConfirmationOfSharedInventoryKeepsBothBalances() throws Exception {
        Donor donor = donor();
        Resource water = resource("Shared water", ResourceType.WATER);
        Resource blankets = resource("Shared blankets", ResourceType.OTHER);
        UUID waterId = receiveGoods(donor, water, 10);
        UUID blanketId = receiveGoods(donor, blankets, 10);
        UUID firstRequest = openRequest();
        UUID secondRequest = openRequest();
        AidPackage firstPackage = aidPackage();
        AidPackage secondPackage = aidPackage();
        addItem(firstPackage, water, 1);
        addItem(firstPackage, blankets, 1);
        addItem(secondPackage, water, 1);
        addItem(secondPackage, blankets, 1);
        try {
            AidDistributionDTO first = distribute(firstPackage.getId(), firstRequest, 1);
            AidDistributionDTO second = distribute(secondPackage.getId(), secondRequest, 1);
            aidDistributionService.dispatch(UUID.fromString(first.getId()));
            aidDistributionService.deliver(UUID.fromString(first.getId()));
            aidDistributionService.dispatch(UUID.fromString(second.getId()));
            aidDistributionService.deliver(UUID.fromString(second.getId()));

            List<Outcome> outcomes = race(
                    () -> aidDistributionService.confirm(UUID.fromString(first.getId())),
                    () -> aidDistributionService.confirm(UUID.fromString(second.getId()))
            );

            assertThat(outcomes).allMatch(Outcome::succeeded);
            assertThat(aidDistributionService.getAidDistributionById(UUID.fromString(first.getId())).getStatus())
                    .isEqualTo(DistributionStatus.CONFIRMED);
            assertThat(aidDistributionService.getAidDistributionById(UUID.fromString(second.getId())).getStatus())
                    .isEqualTo(DistributionStatus.CONFIRMED);
            assertThat(inventoryRepository.findById(waterId).orElseThrow())
                    .extracting(Inventory::getQuantityAvailable, Inventory::getQuantityReserved)
                    .containsExactly(8, 0);
            assertThat(inventoryRepository.findById(blanketId).orElseThrow())
                    .extracting(Inventory::getQuantityAvailable, Inventory::getQuantityReserved)
                    .containsExactly(8, 0);
        } finally {
            closeAll();
        }
    }

    @Test
    void cancellationAfterStockConsumptionIsRejected() {
        Donor donor = donor();
        Resource water = resource("Consumed water", ResourceType.WATER);
        UUID inventoryId = receiveGoods(donor, water, 4);
        UUID requestId = openRequest();
        AidPackage aidPackage = aidPackage();
        addItem(aidPackage, water, 2);
        try {
            AidDistributionDTO allocated = distribute(aidPackage.getId(), requestId, 1);
            List<ResourceReservation> held = resourceReservationRepository.findByVictimRequest_IdAndStatusIn(
                    requestId, List.of(ReservationStatus.ACTIVE));
            assertThat(held).hasSize(1);
            inventoryStockService.allocate(held.get(0).getId());

            assertThatThrownBy(() -> aidDistributionService.cancel(UUID.fromString(allocated.getId())))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("Aid distribution cannot be cancelled after stock has been consumed");

            assertThat(aidDistributionService.getAidDistributionById(UUID.fromString(allocated.getId())).getStatus())
                    .isEqualTo(DistributionStatus.ALLOCATED);
            Inventory stock = inventoryRepository.findById(inventoryId).orElseThrow();
            assertThat(stock.getQuantityAvailable()).isEqualTo(2);
            assertThat(stock.getQuantityReserved()).isZero();
            assertThat(aidDistributionService.getDistributionHistory(UUID.fromString(allocated.getId())))
                    .extracting(DistributionEventDTO::getMessage)
                    .doesNotContain("Distribution cancelled and reserved stock was released.");
        } finally {
            closeAll();
        }
    }

    @Test
    void packageContentsCannotChangeWhileADistributionIsOpening() throws Exception {
        Donor donor = donor();
        Resource water = resource("Editable water", ResourceType.WATER);
        UUID inventoryId = receiveGoods(donor, water, 10);
        UUID requestId = openRequest();
        AidPackage aidPackage = aidPackage();
        AidPackageItemDTO item = addItem(aidPackage, water, 2);
        try {
            List<Outcome> outcomes = race(
                    () -> distribute(aidPackage.getId(), requestId, 1),
                    () -> changeQuantity(item.getId(), 5)
            );
            Outcome allocated = outcomes.get(0);
            Outcome edited = outcomes.get(1);

            assertThat(allocated.succeeded()).isTrue();
            int quantity = aidPackageItemService.getAidPackageItemById(UUID.fromString(item.getId())).getQuantity();
            Inventory stock = inventoryRepository.findById(inventoryId).orElseThrow();
            assertThat(stock.getQuantityReserved()).isEqualTo(quantity);
            assertThat(stock.getQuantityAvailable()).isEqualTo(10);
            if (edited.succeeded()) {
                assertThat(quantity).isEqualTo(5);
            } else {
                assertThat(edited.error())
                        .isEqualTo("Aid package contents cannot change while a distribution is in progress");
                assertThat(quantity).isEqualTo(2);
            }

            assertThatThrownBy(() -> changeQuantity(item.getId(), 9))
                    .isInstanceOf(CustomException.class)
                    .hasMessage("Aid package contents cannot change while a distribution is in progress");
            assertThat(aidPackageItemService.getAidPackageItemById(UUID.fromString(item.getId())).getQuantity())
                    .isEqualTo(quantity);
            assertThat(inventoryRepository.findById(inventoryId).orElseThrow().getQuantityReserved())
                    .isEqualTo(quantity);
        } finally {
            closeAll();
        }
    }

    private DonationDTO donation(Donor donor, DonationType type) {
        DonationDTO dto = new DonationDTO();
        dto.setDonorId(donor.getId().toString());
        dto.setType(type);
        dto.setStatus(DonationStatus.VERIFIED);
        return donationService.createDonation(dto);
    }

    private DonationPaymentDTO payment(String donationId, String reference) {
        DonationPaymentDTO dto = new DonationPaymentDTO();
        dto.setDonationId(donationId);
        dto.setAmount(1500.0);
        dto.setCurrency(CurrencyType.LKR);
        dto.setPaymentMethod(PaymentMethod.CASH);
        dto.setTransactionReference(reference);
        return dto;
    }

    private List<Outcome> race(Runnable first, Runnable second) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        try {
            Future<Outcome> firstOutcome = executor.submit(() -> runRace(ready, start, authentication, first));
            Future<Outcome> secondOutcome = executor.submit(() -> runRace(ready, start, authentication, second));
            assertThat(ready.await(10, TimeUnit.SECONDS)).isTrue();
            start.countDown();
            return List.of(firstOutcome.get(30, TimeUnit.SECONDS), secondOutcome.get(30, TimeUnit.SECONDS));
        } finally {
            executor.shutdownNow();
        }
    }

    private Outcome runRace(
            CountDownLatch ready,
            CountDownLatch start,
            Authentication authentication,
            Runnable action
    ) {
        ready.countDown();
        try {
            if (!start.await(10, TimeUnit.SECONDS)) {
                return new Outcome(false, "Timed out waiting to start");
            }
            SecurityContextHolder.getContext().setAuthentication(authentication);
            action.run();
            return new Outcome(true, null);
        } catch (CustomException exception) {
            return new Outcome(false, exception.getMessage());
        } catch (Exception exception) {
            return new Outcome(false, exception.getClass().getSimpleName() + ": " + exception.getMessage());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private UUID receiveGoods(Donor donor, Resource resource, int quantity) {
        DonationDTO goods = donation(donor, DonationType.GOODS);
        DonationItemDTO item = new DonationItemDTO();
        item.setDonationId(goods.getId());
        item.setResourceId(resource.getId().toString());
        item.setQuantity(quantity);
        donationItemService.createDonationItem(item);
        donationService.verifyDonation(UUID.fromString(goods.getId()));
        return inventoryRepository.findByResource_IdOrderByIdAsc(resource.getId()).get(0).getId();
    }

    private AidPackageItemDTO addItem(AidPackage aidPackage, Resource resource, int quantity) {
        AidPackageItemDTO contents = new AidPackageItemDTO();
        contents.setAidPackageId(aidPackage.getId().toString());
        contents.setResourceId(resource.getId().toString());
        contents.setQuantity(quantity);
        return aidPackageItemService.createAidPackageItem(contents);
    }

    private void changeQuantity(String itemId, int quantity) {
        AidPackageItemDTO update = new AidPackageItemDTO();
        update.setQuantity(quantity);
        aidPackageItemService.updateAidPackageItem(UUID.fromString(itemId), update);
    }

    private UUID officerId() {
        return userRepository.findByEmail("donation-officer@drras.test").orElseThrow().getId();
    }

    private AidDistributionDTO distribute(UUID packageId, UUID requestId, int packageCount) {
        AidDistributionDTO dto = new AidDistributionDTO();
        dto.setAidPackageId(packageId.toString());
        dto.setVictimRequestId(requestId.toString());
        dto.setPackageCount(packageCount);
        return aidDistributionService.createAidDistribution(dto);
    }

    private void advance(UUID requestId, RequestStatus... statuses) {
        for (RequestStatus status : statuses) {
            VictimRequestDTO dto = new VictimRequestDTO();
            dto.setStatus(status);
            victimRequestService.updateVictimRequest(requestId, dto);
        }
    }

    private Donor donor() {
        Donor donor = new Donor();
        donor.setName("Kamal Silva");
        donor.setEmail("donor-" + UUID.randomUUID() + "@drras.test");
        donor.setPhone("0712345678");
        return donorRepository.save(donor);
    }

    private Resource resource() {
        return resource("Water", ResourceType.WATER);
    }

    private Resource resource(String name, ResourceType type) {
        Resource resource = new Resource();
        resource.setName(name);
        resource.setUnit("unit");
        resource.setType(type);
        return resourceRepository.save(resource);
    }

    private AidPackage aidPackage() {
        AidPackage aidPackage = new AidPackage();
        aidPackage.setName("Relief pack");
        aidPackage.setType(AidPackageType.WATER);
        aidPackage.setDescription("Two units");
        return aidPackageRepository.save(aidPackage);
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
        dto.setEmergencyType(EmergencyType.OTHER);
        dto.setAssistanceType(AssistanceType.BASIC_NEEDS);
        dto.setDescription("Needs drinking water");
        dto.setNumberOfPeople(1);
        dto.setCondition(VictimCondition.STABLE);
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

    private record Outcome(boolean succeeded, String error) {
    }
}
