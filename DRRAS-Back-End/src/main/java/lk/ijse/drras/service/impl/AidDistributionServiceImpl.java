package lk.ijse.drras.service.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import lk.ijse.drras.dto.AidDistributionDTO;
import lk.ijse.drras.dto.DistributionEventDTO;
import lk.ijse.drras.dto.ReservationRequestDTO;
import lk.ijse.drras.dto.ResourceReservationDTO;
import lk.ijse.drras.dto.VictimRequestDTO;
import lk.ijse.drras.entity.AidDistribution;
import lk.ijse.drras.entity.AidPackage;
import lk.ijse.drras.entity.AidPackageItem;
import lk.ijse.drras.entity.DistributionEvent;
import lk.ijse.drras.entity.Inventory;
import lk.ijse.drras.entity.ResourceReservation;
import lk.ijse.drras.entity.VictimRequest;
import lk.ijse.drras.enums.DistributionEventType;
import lk.ijse.drras.enums.DistributionStatus;
import lk.ijse.drras.enums.ReservationStatus;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.AidDistributionRepository;
import lk.ijse.drras.repository.AidPackageRepository;
import lk.ijse.drras.repository.DistributionEventRepository;
import lk.ijse.drras.repository.InventoryRepository;
import lk.ijse.drras.repository.ResourceReservationRepository;
import lk.ijse.drras.repository.VictimRequestRepository;
import lk.ijse.drras.service.AidDistributionService;
import lk.ijse.drras.service.InventoryStockService;
import lk.ijse.drras.service.VictimRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AidDistributionServiceImpl implements AidDistributionService {

    private final AidDistributionRepository aidDistributionRepository;
    private final AidPackageRepository aidPackageRepository;
    private final VictimRequestRepository victimRequestRepository;
    private final InventoryRepository inventoryRepository;
    private final ResourceReservationRepository resourceReservationRepository;
    private final DistributionEventRepository distributionEventRepository;
    private final InventoryStockService inventoryStockService;
    private final VictimRequestService victimRequestService;
    private final EntityManager entityManager;

    @Override
    @Transactional
    public AidDistributionDTO createAidDistribution(AidDistributionDTO dto) {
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
        distribution.setReservations(new HashSet<>(reservations));
        AidDistribution saved = aidDistributionRepository.save(distribution);
        String priority = request.getPriorityLevel() == null ? "unset" : request.getPriorityLevel().name();
        record(saved, DistributionEventType.ALLOCATED,
                "Aid package allocated to the victim request. Priority is " + priority + ".");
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
        AidDistribution distribution = locked(id);
        requireTransition(distribution, DistributionStatus.CONFIRMED);
        for (ResourceReservation reservation : reservationsInInventoryOrder(distribution)) {
            if (reservation.getStatus() == ReservationStatus.ACTIVE) {
                inventoryStockService.allocate(reservation.getId());
            }
        }
        distribution.setStatus(DistributionStatus.CONFIRMED);
        record(distribution, DistributionEventType.CONFIRMED,
                "Recipient confirmed delivery and stock was consumed.");
        return convertToDTO(aidDistributionRepository.save(distribution));
    }

    @Override
    @Transactional
    public AidDistributionDTO cancel(UUID id) {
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
                "Distribution cancelled and reserved stock was released.");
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
        AidDistribution distribution = locked(id);
        requireTransition(distribution, status);
        distribution.setStatus(status);
        record(distribution, eventType, message);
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

    private void record(AidDistribution distribution, DistributionEventType type, String message) {
        DistributionEvent event = new DistributionEvent();
        event.setDistribution(distribution);
        event.setEventType(type);
        event.setMessage(message);
        distributionEventRepository.save(event);
    }

    private AidDistributionDTO convertToDTO(AidDistribution distribution) {
        AidDistributionDTO dto = new AidDistributionDTO();
        dto.setId(distribution.getId().toString());
        dto.setPackageCount(distribution.getPackageCount());
        dto.setStatus(distribution.getStatus());
        dto.setAidPackageId(distribution.getAidPackage().getId().toString());
        dto.setVictimRequestId(distribution.getVictimRequest().getId().toString());
        dto.setCreatedAt(distribution.getCreatedAt());
        dto.setUpdatedAt(distribution.getUpdatedAt());
        return dto;
    }

    private DistributionEventDTO toEventDto(DistributionEvent event) {
        DistributionEventDTO dto = new DistributionEventDTO();
        dto.setId(event.getId().toString());
        dto.setEventType(event.getEventType());
        dto.setMessage(event.getMessage());
        dto.setDistributionId(event.getDistribution().getId().toString());
        dto.setCreatedAt(event.getCreatedAt());
        return dto;
    }

    private record StockLine(Inventory inventory, int quantity) {
    }
}
