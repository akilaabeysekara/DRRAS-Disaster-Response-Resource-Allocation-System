package lk.ijse.drras.service.distribution.impl;
import lk.ijse.drras.service.distribution.AidDistributionService;
import lk.ijse.drras.service.user.ActingUser;


import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import lk.ijse.drras.dto.distribution.AidDistributionDTO;
import lk.ijse.drras.dto.distribution.DistributionEventDTO;
import lk.ijse.drras.dto.distribution.DistributionLineDTO;
import lk.ijse.drras.dto.distribution.HandoverConfirmDTO;
import lk.ijse.drras.dto.inventory.ReservationRequestDTO;
import lk.ijse.drras.dto.inventory.ResourceReservationDTO;
import lk.ijse.drras.dto.victim.VictimRequestDTO;
import lk.ijse.drras.entity.distribution.AidDistribution;
import lk.ijse.drras.entity.distribution.AidPackage;
import lk.ijse.drras.entity.distribution.AidPackageItem;
import lk.ijse.drras.entity.distribution.DistributionEvent;
import lk.ijse.drras.entity.distribution.DistributionLine;
import lk.ijse.drras.entity.person.Household;
import lk.ijse.drras.entity.inventory.Inventory;
import lk.ijse.drras.entity.person.Person;
import lk.ijse.drras.entity.inventory.ResourceReservation;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.entity.victim.VictimRequest;
import lk.ijse.drras.enums.distribution.AcknowledgementType;
import lk.ijse.drras.enums.distribution.DistributionEventType;
import lk.ijse.drras.enums.distribution.DistributionStatus;
import lk.ijse.drras.enums.distribution.HandoverReason;
import lk.ijse.drras.enums.distribution.RemainderDisposition;
import lk.ijse.drras.enums.inventory.ReservationStatus;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.distribution.AidDistributionRepository;
import lk.ijse.drras.repository.distribution.AidPackageRepository;
import lk.ijse.drras.repository.distribution.DistributionEventRepository;
import lk.ijse.drras.repository.distribution.DistributionLineRepository;
import lk.ijse.drras.repository.person.HouseholdMemberRepository;
import lk.ijse.drras.repository.person.HouseholdRepository;
import lk.ijse.drras.repository.inventory.InventoryRepository;
import lk.ijse.drras.repository.person.PersonRepository;
import lk.ijse.drras.repository.victim.RequestPersonRepository;
import lk.ijse.drras.repository.inventory.ResourceReservationRepository;
import lk.ijse.drras.repository.victim.VictimRequestRepository;
import lk.ijse.drras.service.inventory.InventoryStockService;
import lk.ijse.drras.service.victim.VictimRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

@Service
@RequiredArgsConstructor
public class AidDistributionServiceImpl implements AidDistributionService {

    private final AidDistributionRepository aidDistributionRepository;
    private final AidPackageRepository aidPackageRepository;
    private final VictimRequestRepository victimRequestRepository;
    private final InventoryRepository inventoryRepository;
    private final ResourceReservationRepository resourceReservationRepository;
    private final DistributionEventRepository distributionEventRepository;
    private final DistributionLineRepository distributionLineRepository;
    private final PersonRepository personRepository;
    private final HouseholdRepository householdRepository;
    private final HouseholdMemberRepository householdMemberRepository;
    private final RequestPersonRepository requestPersonRepository;
    private final InventoryStockService inventoryStockService;
    private final VictimRequestService victimRequestService;
    private final ActingUser actingUser;
    private final EntityManager entityManager;

    @Override
    @Transactional
    public AidDistributionDTO createAidDistribution(AidDistributionDTO dto) {
        User actor = actingUser.require();
        int packageCount = requireCount(dto.getPackageCount());
        UUID packageId = UUID.fromString(dto.getAidPackageId());
        UUID requestId = UUID.fromString(dto.getVictimRequestId());
        // Two allocations can both see no distribution row. Gap locks from those
        // empty lookups do not block each other, so the package row is locked
        // first. It is always present. The second allocation waits, then the
        // locking read sees the committed distribution. Inventory is locked
        // afterwards, inside reserve, so the request lock stays after inventory.
        if (aidDistributionRepository.lockPackage(packageId).isEmpty()) {
            throw new CustomException("Aid package not found");
        }
        if (!aidDistributionRepository.lockOpenForRequest(packageId, requestId).isEmpty()) {
            throw new CustomException("Aid package is already being distributed to this victim request");
        }

        AidPackage aidPackage = aidPackageRepository.findById(packageId)
                .orElseThrow(() -> new CustomException("Aid package not found"));
        VictimRequest request = victimRequestRepository.findById(requestId)
                .orElseThrow(() -> new CustomException("Victim request not found"));
        if (request.getStatus() == null || !request.getStatus().isOpen()) {
            throw new CustomException("Aid can only be allocated to an open victim request");
        }
        Recipient recipient = resolveRecipient(dto, request);
        List<AidPackageItem> items = lockedItems(packageId);
        if (items.isEmpty()) {
            throw new CustomException("Aid package has no contents");
        }

        List<StockLine> lines = new ArrayList<>();
        for (AidPackageItem item : items) {
            int quantity = Math.multiplyExact(item.getQuantity(), packageCount);
            lines.add(new StockLine(resolveInventory(item), quantity));
        }
        lines.sort(Comparator.comparing(line -> line.inventory().getId()));

        List<ResourceReservation> reservations = new ArrayList<>();
        for (StockLine line : lines) {
            ReservationRequestDTO reservation = new ReservationRequestDTO();
            reservation.setVictimRequestId(request.getId().toString());
            reservation.setQuantity(line.quantity());
            ResourceReservationDTO held = inventoryStockService.reserve(line.inventory().getId(), reservation);
            reservations.add(resourceReservationRepository.findById(UUID.fromString(held.getId()))
                    .orElseThrow(() -> new CustomException("Reservation not found")));
        }

        AidDistribution distribution = new AidDistribution();
        distribution.setPackageCount(packageCount);
        distribution.setStatus(DistributionStatus.ALLOCATED);
        distribution.setAidPackage(aidPackage);
        distribution.setVictimRequest(request);
        distribution.setHousehold(recipient.household());
        distribution.setPerson(recipient.person());
        distribution.setReservations(new HashSet<>(reservations));
        AidDistribution saved = aidDistributionRepository.save(distribution);
        String priority = request.getPriorityLevel() == null ? "unset" : request.getPriorityLevel().name();
        record(saved, DistributionEventType.ALLOCATED,
                "Aid package allocated to the victim request. Priority is " + priority + ".",
                actor, null, null);
        return convertToDTO(saved);
    }

    @Override
    @Transactional
    public AidDistributionDTO updateAidDistribution(UUID id, AidDistributionDTO dto) {
        AidDistribution distribution = locked(id);
        if (dto.getAidPackageId() != null
                && !dto.getAidPackageId().equals(distribution.getAidPackage().getId().toString())) {
            throw new CustomException("Aid distribution package cannot be changed");
        }
        if (dto.getVictimRequestId() != null
                && !dto.getVictimRequestId().equals(distribution.getVictimRequest().getId().toString())) {
            throw new CustomException("Aid distribution recipient cannot be changed");
        }
        if (dto.getPackageCount() != null && !dto.getPackageCount().equals(distribution.getPackageCount())) {
            throw new CustomException("Aid distribution quantity cannot be changed");
        }
        if (recipientChanged(dto.getHouseholdId(), distribution.getHousehold() == null
                ? null : distribution.getHousehold().getId())) {
            throw new CustomException("Aid distribution recipient cannot be changed");
        }
        if (recipientChanged(dto.getPersonId(), distribution.getPerson() == null
                ? null : distribution.getPerson().getId())) {
            throw new CustomException("Aid distribution recipient cannot be changed");
        }
        return convertToDTO(distribution);
    }

    @Override
    @Transactional
    public AidDistributionDTO dispatch(UUID id) {
        return advance(id, DistributionStatus.DISPATCHED, DistributionEventType.DISPATCHED, "Aid package dispatched.");
    }

    @Override
    @Transactional
    public AidDistributionDTO deliver(UUID id) {
        return advance(id, DistributionStatus.DELIVERED, DistributionEventType.DELIVERED, "Aid package delivered.");
    }

    @Override
    @Transactional
    public AidDistributionDTO confirm(UUID id) {
        return confirm(id, null);
    }

    @Override
    @Transactional
    public AidDistributionDTO confirm(UUID id, HandoverConfirmDTO handover) {
        User actor = actingUser.require();
        AidDistribution distribution = locked(id);
        requireTransition(distribution, DistributionStatus.CONFIRMED);
        AcknowledgementType acknowledgement = handover == null || handover.getAcknowledgement() == null
                ? AcknowledgementType.RECIPIENT
                : handover.getAcknowledgement();
        String reason = handover == null ? null : blankToNull(handover.getReason());
        if (acknowledgement == AcknowledgementType.OFFICER_AUTHORIZED && reason == null) {
            throw new CustomException("An authorized handover requires a reason");
        }

        List<ResourceReservation> reservations = reservationsInInventoryOrder(distribution).stream()
                .filter(reservation -> reservation.getStatus() == ReservationStatus.ACTIVE)
                .toList();
        if (reservations.isEmpty()) {
            throw new CustomException("Aid distribution has no active reservation to confirm");
        }
        Map<UUID, HandoverConfirmDTO.Line> specified = handoverLines(handover, reservations);
        List<Settlement> plan = new ArrayList<>();
        for (ResourceReservation reservation : reservations) {
            plan.add(settlement(reservation, specified.get(reservation.getId())));
        }
        if (plan.stream().allMatch(line -> line.delivered() == 0 && line.writtenOff() == 0)) {
            throw new CustomException("Confirm a handover or cancel the distribution");
        }
        boolean fullDelivery = plan.stream().allMatch(line ->
                line.delivered() == line.planned() && line.writtenOff() == 0 && line.returned() == 0);
        for (int index = 0; index < reservations.size(); index++) {
            ResourceReservation reservation = reservations.get(index);
            Settlement line = plan.get(index);
            inventoryStockService.settleReservation(
                    reservation.getId(),
                    line.delivered(),
                    line.returned(),
                    line.writtenOff(),
                    line.reason() == null ? null : line.reason().name());
            DistributionLine stored = new DistributionLine();
            stored.setDistribution(distribution);
            stored.setReservation(reservation);
            stored.setResource(reservation.getInventory().getResource());
            stored.setPlannedQuantity(line.planned());
            stored.setDeliveredQuantity(line.delivered());
            stored.setReturnedQuantity(line.returned());
            stored.setWrittenOffQuantity(line.writtenOff());
            stored.setReason(line.reason());
            distributionLineRepository.save(stored);
        }
        distribution.setStatus(DistributionStatus.CONFIRMED);
        String message = confirmationMessage(acknowledgement, reason, fullDelivery);
        record(distribution, DistributionEventType.CONFIRMED, message, actor, acknowledgement, reason);
        return convertToDTO(aidDistributionRepository.save(distribution));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DistributionLineDTO> getLines(UUID id) {
        if (!aidDistributionRepository.existsById(id)) {
            throw new CustomException("Aid distribution not found");
        }
        return distributionLineRepository.findByDistribution_IdOrderByResource_IdAsc(id).stream()
                .map(this::toLineDto)
                .toList();
    }

    @Override
    @Transactional
    public AidDistributionDTO cancel(UUID id) {
        User actor = actingUser.require();
        AidDistribution distribution = locked(id);
        requireTransition(distribution, DistributionStatus.CANCELLED);
        List<ResourceReservation> reservations = reservationsInInventoryOrder(distribution);
        if (reservations.stream().anyMatch(reservation -> reservation.getStatus() == ReservationStatus.ALLOCATED)) {
            throw new CustomException("Aid distribution cannot be cancelled after stock has been consumed");
        }
        for (ResourceReservation reservation : reservations) {
            if (reservation.getStatus() == ReservationStatus.ACTIVE) {
                inventoryStockService.cancel(reservation.getId());
            }
        }
        distribution.setStatus(DistributionStatus.CANCELLED);
        record(distribution, DistributionEventType.CANCELLED,
                "Distribution cancelled and reserved stock was released.",
                actor, null, null);
        return convertToDTO(aidDistributionRepository.save(distribution));
    }

    @Override
    @Transactional(readOnly = true)
    public AidDistributionDTO getAidDistributionById(UUID id) {
        return convertToDTO(aidDistributionRepository.findById(id)
                .orElseThrow(() -> new CustomException("Aid distribution not found")));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AidDistributionDTO> getAllAidDistributions() {
        return aidDistributionRepository.findAll().stream().map(this::convertToDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AidDistributionDTO> pageAidDistributions(Pageable pageable) {
        return PageResponse.of(aidDistributionRepository.findAll(pageable), this::convertToDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VictimRequestDTO> getPriorityCandidates() {
        return victimRequestService.getOpenVictimRequestsByPriority();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DistributionEventDTO> getDistributionHistory(UUID id) {
        if (!aidDistributionRepository.existsById(id)) {
            throw new CustomException("Aid distribution not found");
        }
        return distributionEventRepository.findByDistribution_IdOrderByCreatedAtAscIdAsc(id).stream()
                .map(this::toEventDto)
                .toList();
    }

    @Override
    @Transactional
    public void deleteAidDistribution(UUID id) {
        if (!aidDistributionRepository.existsById(id)) {
            throw new CustomException("Aid distribution not found");
        }
        if (distributionEventRepository.existsByDistribution_Id(id)) {
            throw new CustomException("Aid distribution history cannot be deleted");
        }
        aidDistributionRepository.deleteById(id);
    }

    private AidDistributionDTO advance(
            UUID id,
            DistributionStatus status,
            DistributionEventType eventType,
            String message
    ) {
        User actor = actingUser.require();
        AidDistribution distribution = locked(id);
        requireTransition(distribution, status);
        distribution.setStatus(status);
        record(distribution, eventType, message, actor, null, null);
        return convertToDTO(aidDistributionRepository.save(distribution));
    }

    private List<AidPackageItem> lockedItems(UUID packageId) {
        return entityManager.createQuery("""
                        select item from AidPackageItem item
                        where item.aidPackage.id = :packageId
                        order by item.id
                        """, AidPackageItem.class)
                .setParameter("packageId", packageId)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList();
    }

    private List<ResourceReservation> reservationsInInventoryOrder(AidDistribution distribution) {
        List<ResourceReservation> ordered = distribution.getReservations().stream()
                .sorted(Comparator.comparing(reservation -> reservation.getInventory().getId()))
                .toList();
        // The reservation loads its inventory into this persistence context. A later
        // stock lock would reuse that instance and overwrite a concurrent balance.
        // Detach it so allocate and cancel read the locked row.
        for (ResourceReservation reservation : ordered) {
            entityManager.detach(reservation.getInventory());
        }
        return ordered;
    }

    private Inventory resolveInventory(AidPackageItem item) {
        List<Inventory> rows = inventoryRepository.findByResource_IdOrderByIdAsc(item.getResource().getId());
        if (rows.isEmpty()) {
            throw new CustomException("No inventory is available for " + item.getResource().getName());
        }
        if (rows.size() > 1) {
            throw new CustomException("Specify the inventory record for " + item.getResource().getName());
        }
        return rows.get(0);
    }

    private AidDistribution locked(UUID id) {
        return aidDistributionRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new CustomException("Aid distribution not found"));
    }

    private static int requireCount(Integer packageCount) {
        if (packageCount == null || packageCount <= 0) {
            throw new CustomException("Package count must be positive");
        }
        return packageCount;
    }

    private static void requireTransition(AidDistribution distribution, DistributionStatus target) {
        if (distribution.getStatus() == null || !distribution.getStatus().canTransitionTo(target)) {
            throw new CustomException(
                    "Invalid aid distribution status transition from " + distribution.getStatus() + " to " + target
            );
        }
    }

    private void record(
            AidDistribution distribution,
            DistributionEventType type,
            String message,
            User actor,
            AcknowledgementType acknowledgement,
            String acknowledgementReason
    ) {
        DistributionEvent event = new DistributionEvent();
        event.setDistribution(distribution);
        event.setEventType(type);
        event.setMessage(message);
        event.setActor(actor);
        event.setAcknowledgement(acknowledgement);
        event.setAcknowledgementReason(acknowledgementReason);
        distributionEventRepository.save(event);
    }

    private AidDistributionDTO convertToDTO(AidDistribution distribution) {
        AidDistributionDTO dto = new AidDistributionDTO();
        dto.setId(distribution.getId().toString());
        dto.setPackageCount(distribution.getPackageCount());
        dto.setStatus(distribution.getStatus());
        dto.setAidPackageId(distribution.getAidPackage().getId().toString());
        dto.setVictimRequestId(distribution.getVictimRequest().getId().toString());
        dto.setHouseholdId(distribution.getHousehold() == null ? null : distribution.getHousehold().getId().toString());
        dto.setPersonId(distribution.getPerson() == null ? null : distribution.getPerson().getId().toString());
        dto.setCreatedAt(distribution.getCreatedAt());
        dto.setUpdatedAt(distribution.getUpdatedAt());
        dto.setHeldStock(heldStock(distribution));
        return dto;
    }

    private List<AidDistributionDTO.HeldStock> heldStock(AidDistribution distribution) {
        if (distribution.getReservations() == null) {
            return List.of();
        }
        return distribution.getReservations().stream()
                .sorted(Comparator.comparing(ResourceReservation::getId))
                .map(reservation -> {
                    AidDistributionDTO.HeldStock hold = new AidDistributionDTO.HeldStock();
                    hold.setReservationId(reservation.getId().toString());
                    hold.setQuantity(reservation.getQuantity());
                    hold.setStatus(reservation.getStatus());
                    if (reservation.getInventory() != null && reservation.getInventory().getResource() != null) {
                        hold.setResourceName(reservation.getInventory().getResource().getName());
                    }
                    return hold;
                })
                .toList();
    }

    private DistributionEventDTO toEventDto(DistributionEvent event) {
        DistributionEventDTO dto = new DistributionEventDTO();
        dto.setId(event.getId().toString());
        dto.setEventType(event.getEventType());
        dto.setMessage(event.getMessage());
        dto.setDistributionId(event.getDistribution().getId().toString());
        dto.setActorId(event.getActor() == null ? null : event.getActor().getId());
        dto.setAcknowledgement(event.getAcknowledgement());
        dto.setAcknowledgementReason(event.getAcknowledgementReason());
        dto.setCreatedAt(event.getCreatedAt());
        return dto;
    }

    private Recipient resolveRecipient(AidDistributionDTO dto, VictimRequest request) {
        String householdId = blankToNull(dto.getHouseholdId());
        String personId = blankToNull(dto.getPersonId());
        if (householdId != null && personId != null) {
            throw new CustomException("Aid has one recipient");
        }
        Household household = null;
        Person person = null;
        if (personId != null) {
            person = personRepository.findById(parseId(personId, "Person is required"))
                    .orElseThrow(() -> new ResourceNotFoundException("Person not found"));
            if (!requestPersonRepository.existsByVictimRequest_IdAndPerson_Id(request.getId(), person.getId())) {
                throw new CustomException("Recipient is not linked to this victim request");
            }
        }
        if (householdId != null) {
            household = householdRepository.findById(parseId(householdId, "Household is required"))
                    .orElseThrow(() -> new ResourceNotFoundException("Household not found"));
            boolean linked = householdMemberRepository.findByHousehold_IdAndLeftAtIsNull(household.getId()).stream()
                    .anyMatch(member -> requestPersonRepository.existsByVictimRequest_IdAndPerson_Id(
                            request.getId(), member.getPerson().getId()));
            if (!linked) {
                throw new CustomException("Household has no member linked to this victim request");
            }
        }
        return new Recipient(household, person);
    }

    private Map<UUID, HandoverConfirmDTO.Line> handoverLines(
            HandoverConfirmDTO handover,
            List<ResourceReservation> reservations
    ) {
        Map<UUID, HandoverConfirmDTO.Line> specified = new HashMap<>();
        if (handover == null || handover.getLines() == null) {
            return specified;
        }
        for (HandoverConfirmDTO.Line line : handover.getLines()) {
            if (line == null || line.getReservationId() == null) {
                throw new CustomException("Reservation is required");
            }
            UUID reservationId = parseId(line.getReservationId(), "Reservation is required");
            if (specified.put(reservationId, line) != null) {
                throw new CustomException("Handover line is duplicated");
            }
            boolean known = reservations.stream().anyMatch(reservation -> reservation.getId().equals(reservationId));
            if (!known) {
                throw new CustomException("Reservation is not part of this distribution");
            }
        }
        return specified;
    }

    static Settlement settlement(ResourceReservation reservation, HandoverConfirmDTO.Line line) {
        int planned = reservation.getQuantity();
        if (line == null) {
            return new Settlement(planned, planned, 0, 0, HandoverReason.NONE);
        }
        if (line.getDeliveredQuantity() == null || line.getDeliveredQuantity() < 0) {
            throw new CustomException("Delivered quantity cannot be negative");
        }
        int delivered = line.getDeliveredQuantity();
        if (delivered > planned) {
            throw new CustomException("Delivered quantity cannot exceed the reserved quantity");
        }
        boolean explicit = line.getReturnedQuantity() != null || line.getWrittenOffQuantity() != null;
        if (explicit && line.getRemainder() != null) {
            throw new CustomException(
                    "Specify either a remainder disposition or separate returned and written-off quantities");
        }
        int returned;
        int writtenOff;
        if (explicit) {
            returned = line.getReturnedQuantity() == null ? 0 : line.getReturnedQuantity();
            writtenOff = line.getWrittenOffQuantity() == null ? 0 : line.getWrittenOffQuantity();
            if (returned < 0 || writtenOff < 0) {
                throw new CustomException("Handover quantities cannot be negative");
            }
            if (delivered + returned + writtenOff != planned) {
                throw new CustomException("Handover quantities must account for the reserved quantity");
            }
        } else {
            int remainder = planned - delivered;
            returned = 0;
            writtenOff = 0;
            if (remainder > 0) {
                if (line.getRemainder() == null) {
                    throw new CustomException("Remainder disposition is required");
                }
                if (line.getRemainder() == RemainderDisposition.RETURN_TO_STOCK) {
                    returned = remainder;
                } else {
                    writtenOff = remainder;
                }
            }
        }
        HandoverReason reason = line.getReason() == null
                ? (returned + writtenOff == 0 ? HandoverReason.NONE : HandoverReason.OTHER)
                : line.getReason();
        return new Settlement(planned, delivered, returned, writtenOff, reason);
    }

    private static String confirmationMessage(
            AcknowledgementType acknowledgement,
            String reason,
            boolean fullDelivery
    ) {
        if (acknowledgement == AcknowledgementType.OFFICER_AUTHORIZED) {
            return "Officer authorized the handover. " + reason;
        }
        if (fullDelivery) {
            return "Recipient confirmed delivery and stock was consumed.";
        }
        return "Recipient confirmed a partial handover and stock was settled.";
    }

    private DistributionLineDTO toLineDto(DistributionLine line) {
        DistributionLineDTO dto = new DistributionLineDTO();
        dto.setId(line.getId().toString());
        dto.setDistributionId(line.getDistribution().getId().toString());
        dto.setReservationId(line.getReservation().getId().toString());
        dto.setResourceId(line.getResource().getId().toString());
        dto.setResourceName(line.getResource().getName());
        dto.setPlannedQuantity(line.getPlannedQuantity());
        dto.setDeliveredQuantity(line.getDeliveredQuantity());
        dto.setReturnedQuantity(line.getReturnedQuantity());
        dto.setWrittenOffQuantity(line.getWrittenOffQuantity());
        dto.setReason(line.getReason());
        return dto;
    }

    private static boolean recipientChanged(String requestedId, UUID currentId) {
        if (requestedId == null || requestedId.isBlank()) {
            return false;
        }
        return currentId == null || !currentId.toString().equals(requestedId);
    }

    private static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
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

    private record StockLine(Inventory inventory, int quantity) {
    }

    private record Recipient(Household household, Person person) {
    }

    record Settlement(int planned, int delivered, int returned, int writtenOff, HandoverReason reason) {
    }
}
