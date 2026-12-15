package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.distribution.AidDistributionDTO;
import lk.ijse.drras.dto.distribution.AidPackageDTO;
import lk.ijse.drras.dto.distribution.AidPackageItemDTO;
import lk.ijse.drras.dto.person.CloseMembershipDTO;
import lk.ijse.drras.dto.disaster.DisasterAssistanceReportDTO;
import lk.ijse.drras.dto.person.DisasterResidencyDTO;
import lk.ijse.drras.dto.distribution.DistributionLineDTO;
import lk.ijse.drras.dto.victim.EmergencyRegistrationDTO;
import lk.ijse.drras.dto.distribution.HandoverConfirmDTO;
import lk.ijse.drras.dto.person.HouseholdDTO;
import lk.ijse.drras.dto.person.HouseholdMemberDTO;
import lk.ijse.drras.dto.inventory.InventoryDTO;
import lk.ijse.drras.dto.victim.LinkPersonDTO;
import lk.ijse.drras.dto.person.PersonDTO;
import lk.ijse.drras.dto.person.PersonMatchDTO;
import lk.ijse.drras.dto.person.ResidencyEventDTO;
import lk.ijse.drras.dto.person.VerificationUpdateDTO;
import lk.ijse.drras.dto.victim.VictimRequestEventDTO;
import lk.ijse.drras.dto.victim.VictimRequestDTO;
import lk.ijse.drras.entity.disaster.DisasterEvent;
import lk.ijse.drras.entity.geo.GeoLocation;
import lk.ijse.drras.entity.Resource;
import lk.ijse.drras.entity.inventory.ResourceReservation;
import lk.ijse.drras.enums.distribution.AcknowledgementType;
import lk.ijse.drras.enums.distribution.AidPackageType;
import lk.ijse.drras.enums.victim.AssistanceType;
import lk.ijse.drras.enums.disaster.DisasterStatus;
import lk.ijse.drras.enums.distribution.DistributionStatus;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lk.ijse.drras.enums.distribution.HandoverReason;
import lk.ijse.drras.enums.person.HouseholdType;
import lk.ijse.drras.enums.geo.LocationAccuracy;
import lk.ijse.drras.enums.geo.LocationChangeKind;
import lk.ijse.drras.enums.geo.LocationSource;
import lk.ijse.drras.enums.person.MembershipReason;
import lk.ijse.drras.enums.person.MembershipRole;
import lk.ijse.drras.enums.inventory.MovementType;
import lk.ijse.drras.enums.distribution.RemainderDisposition;
import lk.ijse.drras.enums.victim.RequestPersonRole;
import lk.ijse.drras.enums.victim.RequestStatus;
import lk.ijse.drras.enums.person.ResidencyClass;
import lk.ijse.drras.enums.person.ResidencyContext;
import lk.ijse.drras.enums.inventory.ReservationStatus;
import lk.ijse.drras.enums.ResourceType;
import lk.ijse.drras.enums.person.VerificationStatus;
import lk.ijse.drras.enums.victim.VictimCondition;
import lk.ijse.drras.exception.ConflictException;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.disaster.DisasterEventRepository;
import lk.ijse.drras.repository.geo.GeoLocationRepository;
import lk.ijse.drras.repository.inventory.InventoryRepository;
import lk.ijse.drras.repository.inventory.ResourceMovementRepository;
import lk.ijse.drras.repository.ResourceRepository;
import lk.ijse.drras.repository.inventory.ResourceReservationRepository;
import lk.ijse.drras.repository.user.UserRepository;
import lk.ijse.drras.repository.victim.VictimRequestRepository;
import lk.ijse.drras.service.distribution.AidDistributionService;
import lk.ijse.drras.service.distribution.AidPackageItemService;
import lk.ijse.drras.service.distribution.AidPackageService;
import lk.ijse.drras.service.disaster.DisasterReportService;
import lk.ijse.drras.service.person.HouseholdService;
import lk.ijse.drras.service.inventory.InventoryService;
import lk.ijse.drras.service.person.PersonService;
import lk.ijse.drras.service.victim.VictimRequestService;
import lk.ijse.drras.support.MySqlIntegrationTest;
import lk.ijse.drras.support.StaffSessions;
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

class ProgressiveRegistrationIT extends MySqlIntegrationTest {

    @Autowired private VictimRequestService victimRequestService;
    @Autowired private PersonService personService;
    @Autowired private HouseholdService householdService;
    @Autowired private DisasterReportService disasterReportService;
    @Autowired private AidPackageService aidPackageService;
    @Autowired private AidPackageItemService aidPackageItemService;
    @Autowired private AidDistributionService aidDistributionService;
    @Autowired private InventoryService inventoryService;
    @Autowired private UserRepository userRepository;
    @Autowired private GeoLocationRepository geoLocationRepository;
    @Autowired private DisasterEventRepository disasterEventRepository;
    @Autowired private VictimRequestRepository victimRequestRepository;
    @Autowired private ResourceRepository resourceRepository;
    @Autowired private ResourceReservationRepository resourceReservationRepository;
    @Autowired private ResourceMovementRepository resourceMovementRepository;
    @Autowired private InventoryRepository inventoryRepository;

    private final List<UUID> openRequests = new ArrayList<>();

    @BeforeEach
    void signInOfficer() {
        StaffSessions.signIn(userRepository, "registration-officer@drras.test", "registration_officer");
    }

    @AfterEach
    void clearOfficer() {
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
        SecurityContextHolder.clearContext();
    }

    @Test
    void emergencyCaseBecomesAHouseholdAndAPartialHandoverWithoutMergingDuplicates() {
        GeoLocation disasterPoint = location("Disaster centre", 6.90, 79.90);
        GeoLocation victimPoint = location("Junction", 6.95, 79.95);
        DisasterEvent disaster = disaster(disasterPoint);
        DisasterEvent otherDisaster = disaster(location("Other district", 7.20, 80.60));

        EmergencyRegistrationDTO emergency = new EmergencyRegistrationDTO();
        emergency.setDisasterEventId(disaster.getId().toString());
        emergency.setLocationAccuracy(LocationAccuracy.DISASTER_AREA);
        emergency.setEmergencyType(EmergencyType.FLOOD);
        emergency.setAssistanceType(AssistanceType.BASIC_NEEDS);
        emergency.setDescription("Family beside the road");
        emergency.setNumberOfPeople(4);
        emergency.setCondition(VictimCondition.INJURED);
        VictimRequestDTO request = victimRequestService.registerEmergency(emergency);
        openRequests.add(UUID.fromString(request.getId()));

        assertThat(request.getStatus()).isEqualTo(RequestStatus.PENDING);
        assertThat(request.getLocationId()).isNull();
        assertThat(request.getLocationAccuracy()).isEqualTo(LocationAccuracy.DISASTER_AREA);
        assertThat(request.getContactName()).isNull();
        assertThat(victimRequestService.getLocatedVictimRequests())
                .extracting(VictimRequestDTO::getId)
                .doesNotContain(request.getId());

        EmergencyRegistrationDTO exact = new EmergencyRegistrationDTO();
        exact.setDisasterEventId(disaster.getId().toString());
        exact.setLocationId(disasterPoint.getId().toString());
        exact.setLocationAccuracy(LocationAccuracy.EXACT);
        exact.setLocationSource(LocationSource.DEVICE_GPS);
        exact.setEmergencyType(EmergencyType.FLOOD);
        exact.setAssistanceType(AssistanceType.RESCUE);
        exact.setDescription("Uses the disaster pin");
        exact.setNumberOfPeople(1);
        exact.setCondition(VictimCondition.STABLE);
        assertThatThrownBy(() -> victimRequestService.registerEmergency(exact))
                .isInstanceOf(CustomException.class)
                .hasMessage("Victim location must not reuse the disaster location");

        VictimRequestDTO corrected = new VictimRequestDTO();
        corrected.setLocationAccuracy(LocationAccuracy.APPROXIMATE);
        corrected.setLocationId(victimPoint.getId().toString());
        corrected.setLocationSource(LocationSource.MANUAL_MAP);
        corrected.setLocationChangeReason("Officer corrected the pin");
        VictimRequestDTO located = victimRequestService.updateVictimRequest(UUID.fromString(request.getId()), corrected);
        assertThat(located.getLocationAccuracy()).isEqualTo(LocationAccuracy.APPROXIMATE);
        assertThat(located.getLocationId()).isNotEqualTo(victimPoint.getId().toString());
        assertThat(located.getLatitude()).isEqualTo(6.95);
        assertThat(located.getLongitude()).isEqualTo(79.95);
        assertThat(located.getCaptureSource()).isEqualTo(LocationSource.MANUAL_MAP);
        VictimRequestEventDTO correction = victimRequestService.getEvents(UUID.fromString(request.getId())).stream()
                .filter(event -> event.getChangeKind() == LocationChangeKind.STAFF_CORRECTION)
                .findFirst()
                .orElseThrow();
        assertThat(correction.getActorId())
                .isEqualTo(userRepository.findByEmail("registration-officer@drras.test").orElseThrow().getId());
        assertThat(correction.getPreviousLatitude()).isNull();
        assertThat(correction.getPreviousAccuracy()).isEqualTo(LocationAccuracy.DISASTER_AREA);
        assertThat(correction.getNewLatitude()).isEqualTo(6.95);
        assertThat(correction.getNewLongitude()).isEqualTo(79.95);
        assertThat(correction.getNewAccuracy()).isEqualTo(LocationAccuracy.APPROXIMATE);
        assertThat(correction.getCaptureSource()).isEqualTo(LocationSource.MANUAL_MAP);
        assertThat(correction.getReason()).isEqualTo("Officer corrected the pin");
        assertThat(victimRequestService.getEvents(UUID.fromString(request.getId())).get(0).getActorId())
                .isEqualTo(correction.getActorId());
        assertThat(victimRequestService.getLocatedVictimRequests())
                .extracting(VictimRequestDTO::getId)
                .contains(request.getId());

        PersonDTO parent = new PersonDTO();
        parent.setName("Nimal Perera");
        parent.setPhone("0712345678");
        parent.setRequestRole(RequestPersonRole.PRIMARY_CONTACT);
        parent = personService.addToRequest(UUID.fromString(request.getId()), parent);
        PersonDTO child = new PersonDTO();
        child.setName("Kumari Perera");
        child.setApproximateAge(7);
        child = personService.addToRequest(UUID.fromString(request.getId()), child);

        HouseholdDTO family = new HouseholdDTO();
        family.setType(HouseholdType.FAMILY);
        family.setPersonId(parent.getId());
        family = householdService.createHousehold(family);
        HouseholdMemberDTO childMembership = new HouseholdMemberDTO();
        childMembership.setPersonId(child.getId());
        childMembership.setRole(MembershipRole.CHILD);
        childMembership.setGuardianPersonId(parent.getId());
        childMembership.setReason(MembershipReason.JOINED);
        childMembership = householdService.addMember(UUID.fromString(family.getId()), childMembership);

        VerificationUpdateDTO verifyChild = new VerificationUpdateDTO();
        verifyChild.setStatus(VerificationStatus.VERIFIED);
        verifyChild.setNote("Birth record seen");
        personService.verifyIdentity(UUID.fromString(child.getId()), verifyChild);
        assertThat(personService.getPerson(UUID.fromString(parent.getId())).getIdentityStatus())
                .isEqualTo(VerificationStatus.UNVERIFIED);
        assertThat(householdService.getHousehold(UUID.fromString(family.getId())).getCompositionStatus())
                .isEqualTo(VerificationStatus.UNVERIFIED);

        VerificationUpdateDTO verifyHousehold = new VerificationUpdateDTO();
        verifyHousehold.setStatus(VerificationStatus.VERIFIED);
        householdService.verifyComposition(UUID.fromString(family.getId()), verifyHousehold);
        assertThat(personService.getPerson(UUID.fromString(parent.getId())).getIdentityStatus())
                .isEqualTo(VerificationStatus.UNVERIFIED);

        PersonDTO cousin = personService.addToRequest(UUID.fromString(request.getId()), named("Cousin Silva"));
        HouseholdMemberDTO cousinMembership = new HouseholdMemberDTO();
        cousinMembership.setPersonId(cousin.getId());
        cousinMembership.setRole(MembershipRole.DEPENDENT);
        cousinMembership.setReason(MembershipReason.JOINED);
        householdService.addMember(UUID.fromString(family.getId()), cousinMembership);
        assertThat(householdService.getHousehold(UUID.fromString(family.getId())).getCompositionStatus())
                .isEqualTo(VerificationStatus.NEEDS_CORRECTION);
        assertThat(personService.getPerson(UUID.fromString(parent.getId())).getIdentityStatus())
                .isEqualTo(VerificationStatus.UNVERIFIED);

        PersonDTO relative = new PersonDTO();
        relative.setName("Aunt Silva");
        relative.setPhone("0770000000");
        relative = personService.addToRequest(UUID.fromString(request.getId()), relative);

        HouseholdDTO relatives = new HouseholdDTO();
        relatives.setType(HouseholdType.SINGLE_PERSON);
        relatives.setPersonId(relative.getId());
        relatives = householdService.createHousehold(relatives);
        HouseholdMemberDTO second = new HouseholdMemberDTO();
        second.setPersonId(child.getId());
        second.setRole(MembershipRole.HEAD);
        second.setReason(MembershipReason.JOINED);
        HouseholdDTO blocked = relatives;
        assertThatThrownBy(() -> householdService.addMember(UUID.fromString(blocked.getId()), second))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Person already belongs to a household");
        HouseholdDTO stillSingle = relatives;
        PersonDTO extra = personService.addToRequest(UUID.fromString(request.getId()), named("Extra"));
        HouseholdMemberDTO extraMember = new HouseholdMemberDTO();
        extraMember.setPersonId(extra.getId());
        extraMember.setRole(MembershipRole.HEAD);
        extraMember.setReason(MembershipReason.JOINED);
        assertThatThrownBy(() -> householdService.addMember(UUID.fromString(stillSingle.getId()), extraMember))
                .isInstanceOf(CustomException.class)
                .hasMessage("A single-person household cannot have another member");

        CloseMembershipDTO temporaryCare = new CloseMembershipDTO();
        temporaryCare.setReason(MembershipReason.TEMPORARY_CARE);
        householdService.closeMembership(
                UUID.fromString(family.getId()), UUID.fromString(childMembership.getId()), temporaryCare);
        HouseholdMemberDTO placed = new HouseholdMemberDTO();
        placed.setPersonId(child.getId());
        placed.setRole(MembershipRole.CHILD);
        placed.setGuardianPersonId(relative.getId());
        placed.setReason(MembershipReason.TEMPORARY_CARE);
        HouseholdDTO occupiedRelative = new HouseholdDTO();
        occupiedRelative.setType(HouseholdType.FAMILY);
        occupiedRelative.setPersonId(relative.getId());
        assertThatThrownBy(() -> householdService.createHousehold(occupiedRelative))
                .isInstanceOf(ConflictException.class);
        HouseholdDTO careHousehold = new HouseholdDTO();
        careHousehold.setType(HouseholdType.FAMILY);
        careHousehold.setPersonId(relative.getId());
        CloseMembershipDTO moved = new CloseMembershipDTO();
        moved.setReason(MembershipReason.MOVED);
        HouseholdMemberDTO relativeMembership = householdService.getMembers(UUID.fromString(relatives.getId())).get(0);
        householdService.closeMembership(
                UUID.fromString(relatives.getId()), UUID.fromString(relativeMembership.getId()), moved);
        careHousehold = householdService.createHousehold(careHousehold);
        placed = householdService.addMember(UUID.fromString(careHousehold.getId()), placed);
        assertThat(householdService.getMembers(UUID.fromString(family.getId())).stream()
                .filter(member -> member.getLeftAt() == null)
                .map(HouseholdMemberDTO::getPersonId))
                .containsExactlyInAnyOrder(parent.getId(), cousin.getId());
        assertThat(placed.getLeftAt()).isNull();
        assertThat(placed.getGuardianPersonId()).isEqualTo(relative.getId());

        DisasterResidencyDTO residency = new DisasterResidencyDTO();
        residency.setDisasterEventId(disaster.getId().toString());
        residency.setResidency(ResidencyClass.NON_RESIDENT);
        residency.setContext(ResidencyContext.TOURIST);
        personService.recordResidency(UUID.fromString(parent.getId()), residency);
        DisasterResidencyDTO elsewhere = new DisasterResidencyDTO();
        elsewhere.setDisasterEventId(otherDisaster.getId().toString());
        elsewhere.setResidency(ResidencyClass.RESIDENT);
        elsewhere.setContext(ResidencyContext.PERMANENT);
        personService.recordResidency(UUID.fromString(parent.getId()), elsewhere);
        elsewhere.setResidency(ResidencyClass.NON_RESIDENT);
        personService.recordResidency(UUID.fromString(parent.getId()), elsewhere);
        personService.recordResidency(UUID.fromString(parent.getId()), elsewhere);
        UUID officerId = userRepository.findByEmail("registration-officer@drras.test").orElseThrow().getId();
        List<ResidencyEventDTO> residencyHistory = personService.getResidencyHistory(UUID.fromString(parent.getId()));
        assertThat(residencyHistory).extracting(
                ResidencyEventDTO::getDisasterEventId,
                ResidencyEventDTO::getPreviousResidency,
                ResidencyEventDTO::getNewResidency,
                ResidencyEventDTO::getActorId
        ).containsExactly(
                org.assertj.core.groups.Tuple.tuple(disaster.getId().toString(), null, ResidencyClass.NON_RESIDENT, officerId),
                org.assertj.core.groups.Tuple.tuple(otherDisaster.getId().toString(), null, ResidencyClass.RESIDENT, officerId),
                org.assertj.core.groups.Tuple.tuple(
                        otherDisaster.getId().toString(), ResidencyClass.RESIDENT, ResidencyClass.NON_RESIDENT, officerId)
        );
        assertThat(personService.getResidencies(UUID.fromString(parent.getId())))
                .extracting(DisasterResidencyDTO::getDisasterEventId, DisasterResidencyDTO::getResidency)
                .containsExactlyInAnyOrder(
                        org.assertj.core.groups.Tuple.tuple(disaster.getId().toString(), ResidencyClass.NON_RESIDENT),
                        org.assertj.core.groups.Tuple.tuple(otherDisaster.getId().toString(), ResidencyClass.NON_RESIDENT)
                );

        Resource rice = resource("Rice");
        UUID inventoryId = stock(rice, 10);
        AidPackageDTO pack = new AidPackageDTO();
        pack.setName("Family ration");
        pack.setType(AidPackageType.FOOD);
        pack = aidPackageService.createAidPackage(pack);
        String packageId = pack.getId();
        AidPackageItemDTO item = new AidPackageItemDTO();
        item.setAidPackageId(pack.getId());
        item.setResourceId(rice.getId().toString());
        item.setQuantity(5);
        aidPackageItemService.createAidPackageItem(item);

        AidDistributionDTO distribution = new AidDistributionDTO();
        distribution.setAidPackageId(pack.getId());
        distribution.setVictimRequestId(request.getId());
        distribution.setPackageCount(1);
        distribution.setPersonId(parent.getId());
        distribution = aidDistributionService.createAidDistribution(distribution);
        assertThat(distribution.getStatus()).isEqualTo(DistributionStatus.ALLOCATED);
        assertThat(distribution.getPersonId()).isEqualTo(parent.getId());
        aidDistributionService.dispatch(UUID.fromString(distribution.getId()));
        aidDistributionService.deliver(UUID.fromString(distribution.getId()));

        ResourceReservation reservation = resourceReservationRepository
                .findByVictimRequest_IdAndStatusIn(UUID.fromString(request.getId()), List.of(ReservationStatus.ACTIVE))
                .get(0);
        HandoverConfirmDTO.Line line = new HandoverConfirmDTO.Line();
        line.setReservationId(reservation.getId().toString());
        line.setDeliveredQuantity(3);
        line.setRemainder(RemainderDisposition.RETURN_TO_STOCK);
        line.setReason(HandoverReason.SHORTAGE);
        HandoverConfirmDTO handover = new HandoverConfirmDTO();
        handover.setAcknowledgement(AcknowledgementType.OFFICER_AUTHORIZED);
        handover.setReason("Recipient was injured");
        handover.setLines(List.of(line));
        AidDistributionDTO confirmed = aidDistributionService.confirm(UUID.fromString(distribution.getId()), handover);

        assertThat(confirmed.getStatus()).isEqualTo(DistributionStatus.CONFIRMED);
        List<DistributionLineDTO> lines = aidDistributionService.getLines(UUID.fromString(distribution.getId()));
        assertThat(lines).hasSize(1);
        assertThat(lines.get(0).getPlannedQuantity()).isEqualTo(5);
        assertThat(lines.get(0).getDeliveredQuantity()).isEqualTo(3);
        assertThat(lines.get(0).getReturnedQuantity()).isEqualTo(2);
        assertThat(lines.get(0).getWrittenOffQuantity()).isZero();
        assertThat(inventoryRepository.findById(inventoryId).orElseThrow().getQuantityAvailable()).isEqualTo(7);
        assertThat(inventoryRepository.findById(inventoryId).orElseThrow().getQuantityReserved()).isZero();
        assertThat(resourceMovementRepository.findByInventory_IdOrderByCreatedAtAscIdAsc(inventoryId))
                .extracting(movement -> movement.getMovementType())
                .contains(MovementType.ALLOCATE, MovementType.RELEASE);
        assertThatThrownBy(() -> aidDistributionService.confirm(UUID.fromString(confirmed.getId()), handover))
                .isInstanceOf(CustomException.class)
                .hasMessageContaining("Invalid aid distribution status transition");
        assertThat(aidPackageItemService.getAidPackageItemById(UUID.fromString(
                aidPackageItemService.getAllAidPackageItems().stream()
                        .filter(existing -> packageId.equals(existing.getAidPackageId()))
                        .findFirst().orElseThrow().getId())).getQuantity()).isEqualTo(5);

        VictimRequestDTO duplicate = victimRequestService.registerEmergency(emergency);
        openRequests.add(UUID.fromString(duplicate.getId()));
        PersonDTO samePhone = new PersonDTO();
        samePhone.setName("Nimal Perera");
        samePhone.setPhone("0712345678");
        samePhone = personService.addToRequest(UUID.fromString(duplicate.getId()), samePhone);
        List<PersonMatchDTO> hints = personService.findPossibleMatches(disaster.getId(), "0712345678", null);
        assertThat(hints).extracting(PersonMatchDTO::getPersonId).contains(parent.getId(), samePhone.getId());
        assertThat(victimRequestRepository.findById(UUID.fromString(duplicate.getId()))).isPresent();
        LinkPersonDTO link = new LinkPersonDTO();
        link.setPersonId(parent.getId());
        link.setRole(RequestPersonRole.MEMBER);
        personService.linkToRequest(UUID.fromString(duplicate.getId()), link);
        assertThat(personService.getPeopleForRequest(UUID.fromString(request.getId())))
                .extracting(PersonDTO::getId)
                .contains(parent.getId());
        assertThat(personService.getPeopleForRequest(UUID.fromString(duplicate.getId())))
                .extracting(PersonDTO::getId)
                .contains(parent.getId(), samePhone.getId());

        DisasterAssistanceReportDTO report = disasterReportService.report(disaster.getId());
        assertThat(report.getDeclaredHeadcount()).isEqualTo(8);
        assertThat(report.getRegisteredIndividuals()).isEqualTo(6);
        assertThat(report.getRegisteredIndividuals()).isNotEqualTo(report.getDeclaredHeadcount());
        assertThat(report.getFamilyHouseholds()).isEqualTo(2);
        assertThat(report.getSinglePersonHouseholds()).isZero();
        assertThat(report.getNonResidents()).isEqualTo(1);
        assertThat(report.getResidents()).isZero();
        assertThat(report.getVerifiedIdentities()).isEqualTo(1);
        assertThat(report.getPendingIdentities()).isEqualTo(5);
        assertThat(report.getDisasterAreaLocations()).isEqualTo(1);
        assertThat(report.getApproximateLocations()).isEqualTo(1);
        assertThat(report.getDelivered()).singleElement().extracting(quantity -> quantity.getQuantity()).isEqualTo(3);
        assertThat(report.getWrittenOff()).isEmpty();
    }

    @Test
    void publicRegistrationStoresItsOwnPinAndANullActor() {
        DisasterEvent disaster = disaster(location("Disaster centre", 6.90, 79.90));
        VictimRequestDTO registration = new VictimRequestDTO();
        registration.setDisasterEventId(disaster.getId().toString());
        registration.setLatitude(6.94);
        registration.setLongitude(79.94);
        registration.setAddress("GPS position");
        registration.setDistrict("Colombo");
        registration.setProvince("Western");
        registration.setLocationSource(LocationSource.DEVICE_GPS);
        registration.setEmergencyType(EmergencyType.FLOOD);
        registration.setAssistanceType(AssistanceType.RESCUE);
        registration.setDescription("Water in the house");
        registration.setNumberOfPeople(2);
        registration.setCondition(VictimCondition.INJURED);
        registration.setContactName("Nimal Perera");
        registration.setContactNumber("0712345678");
        registration.setStatus(RequestStatus.PENDING);

        VictimRequestDTO created = victimRequestService.createVictimRequest(registration);
        openRequests.add(UUID.fromString(created.getId()));

        assertThat(created.getCaptureSource()).isEqualTo(LocationSource.DEVICE_GPS);
        assertThat(created.getLatitude()).isEqualTo(6.94);
        assertThat(created.getLocationId()).isNotEqualTo(disaster.getLocation().getId().toString());
        VictimRequestEventDTO createdEvent = victimRequestService.getEvents(UUID.fromString(created.getId())).get(0);
        assertThat(createdEvent.getActorId()).isNull();
        assertThat(createdEvent.getChangeKind()).isEqualTo(LocationChangeKind.INITIAL_CAPTURE);
        assertThat(createdEvent.getNewLatitude()).isEqualTo(6.94);
        assertThat(createdEvent.getCaptureSource()).isEqualTo(LocationSource.DEVICE_GPS);
    }

    private PersonDTO named(String name) {
        PersonDTO person = new PersonDTO();
        person.setName(name);
        return person;
    }

    private GeoLocation location(String address, double latitude, double longitude) {
        GeoLocation location = new GeoLocation();
        location.setLatitude(latitude);
        location.setLongitude(longitude);
        location.setAddress(address);
        location.setDistrict("Colombo");
        location.setProvince("Western");
        return geoLocationRepository.save(location);
    }

    private DisasterEvent disaster(GeoLocation location) {
        DisasterEvent event = new DisasterEvent();
        event.setDisasterType(EmergencyType.FLOOD);
        event.setDescription(location.getAddress());
        event.setStartTime(LocalDateTime.of(2026, 1, 1, 6, 0));
        event.setStatus(DisasterStatus.ACTIVE);
        event.setLocation(location);
        return disasterEventRepository.save(event);
    }

    private Resource resource(String name) {
        Resource resource = new Resource();
        resource.setName(name);
        resource.setUnit("kg");
        resource.setType(ResourceType.FOOD);
        return resourceRepository.save(resource);
    }

    private UUID stock(Resource resource, int quantity) {
        InventoryDTO dto = new InventoryDTO();
        dto.setQuantityAvailable(quantity);
        dto.setResourceId(resource.getId().toString());
        return UUID.fromString(inventoryService.createInventory(dto).getId());
    }
}
