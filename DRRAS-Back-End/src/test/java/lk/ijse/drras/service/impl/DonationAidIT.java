package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.AidDistributionDTO;
import lk.ijse.drras.dto.AidPackageItemDTO;
import lk.ijse.drras.dto.DistributionEventDTO;
import lk.ijse.drras.dto.DonationDTO;
import lk.ijse.drras.dto.DonationEventDTO;
import lk.ijse.drras.dto.DonationItemDTO;
import lk.ijse.drras.dto.DonationPaymentDTO;
import lk.ijse.drras.dto.VictimRequestDTO;
import lk.ijse.drras.entity.AidPackage;
import lk.ijse.drras.entity.DisasterEvent;
import lk.ijse.drras.entity.Donor;
import lk.ijse.drras.entity.GeoLocation;
import lk.ijse.drras.entity.Inventory;
import lk.ijse.drras.entity.Resource;
import lk.ijse.drras.enums.AidPackageType;
import lk.ijse.drras.enums.AssistanceType;
import lk.ijse.drras.enums.CurrencyType;
import lk.ijse.drras.enums.DistributionStatus;
import lk.ijse.drras.enums.DonationStatus;
import lk.ijse.drras.enums.DonationType;
import lk.ijse.drras.enums.DisasterStatus;
import lk.ijse.drras.enums.EmergencyType;
import lk.ijse.drras.enums.MovementType;
import lk.ijse.drras.enums.PaymentMethod;
import lk.ijse.drras.enums.RequestStatus;
import lk.ijse.drras.enums.ResourceType;
import lk.ijse.drras.enums.VictimCondition;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.AidPackageRepository;
import lk.ijse.drras.repository.DisasterEventRepository;
import lk.ijse.drras.repository.DonorRepository;
import lk.ijse.drras.repository.GeoLocationRepository;
import lk.ijse.drras.repository.InventoryRepository;
import lk.ijse.drras.repository.ResourceRepository;
import lk.ijse.drras.repository.UserRepository;
import lk.ijse.drras.repository.VictimRequestRepository;
import lk.ijse.drras.support.StaffSessions;
import lk.ijse.drras.service.AidDistributionService;
import lk.ijse.drras.service.AidPackageItemService;
import lk.ijse.drras.service.DonationItemService;
import lk.ijse.drras.service.DonationPaymentService;
import lk.ijse.drras.service.DonationService;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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
                    .extracting(DistributionEventDTO::getMessage)
                    .contains(
                            "Aid package allocated to the victim request. Priority is LOW.",
                            "Aid package dispatched.",
                            "Aid package delivered.",
                            "Recipient confirmed delivery and stock was consumed.");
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
        Resource resource = new Resource();
        resource.setName("Water");
        resource.setUnit("litre");
        resource.setType(ResourceType.WATER);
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
        dto.setLocationId(location.getId().toString());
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
}
