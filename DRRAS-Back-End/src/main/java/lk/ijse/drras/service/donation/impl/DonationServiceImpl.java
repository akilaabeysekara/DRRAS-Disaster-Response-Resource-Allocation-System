package lk.ijse.drras.service.donation.impl;

import lk.ijse.drras.dto.donation.DonationDTO;
import lk.ijse.drras.dto.donation.DonationEventDTO;
import lk.ijse.drras.dto.inventory.InventoryDTO;
import lk.ijse.drras.entity.donation.Donation;
import lk.ijse.drras.entity.donation.DonationEvent;
import lk.ijse.drras.entity.donation.DonationItem;
import lk.ijse.drras.entity.donation.DonationPayment;
import lk.ijse.drras.entity.donation.Donor;
import lk.ijse.drras.entity.inventory.Inventory;
import lk.ijse.drras.enums.donation.DonationEventType;
import lk.ijse.drras.enums.donation.DonationStatus;
import lk.ijse.drras.enums.donation.DonationType;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.donation.DonationEventRepository;
import lk.ijse.drras.repository.donation.DonationItemRepository;
import lk.ijse.drras.repository.donation.DonationPaymentRepository;
import lk.ijse.drras.repository.donation.DonationRepository;
import lk.ijse.drras.repository.donation.DonorRepository;
import lk.ijse.drras.repository.inventory.InventoryRepository;
import lk.ijse.drras.service.donation.DonationService;
import lk.ijse.drras.service.inventory.InventoryService;
import lk.ijse.drras.service.inventory.InventoryStockService;
import lk.ijse.drras.service.mail.DonationReceiptDelivery;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;
import java.util.UUID;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

@Service
@RequiredArgsConstructor
@Slf4j
public class DonationServiceImpl implements DonationService {

    private final DonationRepository donationRepository;
    private final DonorRepository donorRepository;
    private final DonationItemRepository donationItemRepository;
    private final DonationPaymentRepository donationPaymentRepository;
    private final DonationEventRepository donationEventRepository;
    private final InventoryRepository inventoryRepository;
    private final InventoryService inventoryService;
    private final InventoryStockService inventoryStockService;
    private final DonationReceiptDelivery receiptDelivery;

    @Override
    @Transactional
    public DonationDTO createDonation(DonationDTO dto) {
        if (dto.getType() == null) {
            throw new CustomException("Donation type is required");
        }
        applyPublicDonor();
        Donor donor = donorRepository.findById(UUID.fromString(dto.getDonorId()))
                .orElseThrow(() -> new CustomException("Donor not found"));

        Donation donation = new Donation();
        donation.setType(dto.getType());
        donation.setStatus(DonationStatus.PENDING);
        donation.setDonor(donor);
        Donation saved = donationRepository.save(donation);
        record(saved, DonationEventType.REGISTERED, "Donation registered.");
        return convertToDTO(saved);
    }

    @Override
    @Transactional
    public DonationDTO updateDonation(UUID id, DonationDTO dto) {
        Donation donation = donationRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new CustomException("Donation not found"));
        if (donation.getStatus() != DonationStatus.PENDING) {
            throw new CustomException("A verified or rejected donation cannot be changed");
        }
        if (dto.getType() != null && dto.getType() != donation.getType()) {
            throw new CustomException("Donation type cannot be changed");
        }
        if (dto.getDonorId() != null && !dto.getDonorId().equals(donation.getDonor().getId().toString())) {
            Donor donor = donorRepository.findById(UUID.fromString(dto.getDonorId()))
                    .orElseThrow(() -> new CustomException("Donor not found"));
            donation.setDonor(donor);
        }
        return convertToDTO(donationRepository.save(donation));
    }

    @Override
    @Transactional
    public DonationDTO verifyDonation(UUID id) {
        Donation donation = donationRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new CustomException("Donation not found"));
        requireTransition(donation, DonationStatus.VERIFIED);
        if (donation.getType() == DonationType.GOODS) {
            verifyGoods(donation);
            donation.setStatus(DonationStatus.VERIFIED);
            record(donation, DonationEventType.VERIFIED, "Donation verified and physical stock received.");
        } else {
            verifyMoney(donation);
            donation.setStatus(DonationStatus.VERIFIED);
            record(donation, DonationEventType.VERIFIED, "Donation verified.");
            sendConfirmedReceiptsAfterCommit(donation.getId());
        }
        return convertToDTO(donationRepository.save(donation));
    }

    @Override
    @Transactional
    public DonationDTO rejectDonation(UUID id) {
        Donation donation = donationRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new CustomException("Donation not found"));
        requireTransition(donation, DonationStatus.REJECTED);
        donation.setStatus(DonationStatus.REJECTED);
        record(donation, DonationEventType.REJECTED, "Donation rejected.");
        return convertToDTO(donationRepository.save(donation));
    }

    @Override
    @Transactional(readOnly = true)
    public DonationDTO getDonationById(UUID id) {
        return convertToDTO(donationRepository.findById(id)
                .orElseThrow(() -> new CustomException("Donation not found")));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DonationDTO> getAllDonations() {
        return donationRepository.findAll().stream().map(this::convertToDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DonationDTO> pageDonations(Pageable pageable) {
        return PageResponse.of(donationRepository.findAll(pageable), this::convertToDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DonationEventDTO> getDonationHistory(UUID id) {
        if (!donationRepository.existsById(id)) {
            throw new CustomException("Donation not found");
        }
        return donationEventRepository.findByDonation_IdOrderByCreatedAtAscIdAsc(id).stream()
                .map(this::toEventDto)
                .toList();
    }

    @Override
    @Transactional
    public void deleteDonation(UUID id) {
        Donation donation = donationRepository.findById(id)
                .orElseThrow(() -> new CustomException("Donation not found"));
        if (donation.getStatus() != DonationStatus.PENDING || donationEventRepository.existsByDonation_Id(id)) {
            throw new CustomException("Donation history cannot be deleted");
        }
        donationRepository.delete(donation);
    }

    private void verifyGoods(Donation donation) {
        if (donationPaymentRepository.existsByDonation_Id(donation.getId())) {
            throw new CustomException("A goods donation cannot include a payment");
        }
        List<DonationItem> items = donationItemRepository.findByDonation_Id(donation.getId());
        if (items.isEmpty()) {
            throw new CustomException("A goods donation needs at least one item before it can be verified");
        }
        for (DonationItem item : items) {
            receiveItem(donation, item);
        }
    }

    private void sendConfirmedReceiptsAfterCommit(UUID donationId) {
        List<UUID> paymentIds = donationPaymentRepository.findByDonation_Id(donationId).stream()
                .filter(payment -> payment.getStatus() != null && payment.getStatus().countsAsReceivedFunds())
                .map(DonationPayment::getId)
                .toList();
        if (paymentIds.isEmpty()) {
            return;
        }
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            paymentIds.forEach(this::sendConfirmedReceiptQuietly);
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                paymentIds.forEach(DonationServiceImpl.this::sendConfirmedReceiptQuietly);
            }
        });
    }

    private void sendConfirmedReceiptQuietly(UUID paymentId) {
        try {
            receiptDelivery.deliverConfirmedReceipt(paymentId);
        } catch (RuntimeException exception) {
            log.warn("Donation receipt email failed after donation verification ({})",
                    exception.getClass().getSimpleName());
        }
    }

    private void verifyMoney(Donation donation) {
        if (donationItemRepository.existsByDonation_Id(donation.getId())) {
            throw new CustomException("A monetary donation cannot include physical items");
        }
        List<DonationPayment> payments = donationPaymentRepository.findByDonation_Id(donation.getId());
        if (payments.isEmpty()) {
            throw new CustomException("A monetary donation needs a payment before it can be verified");
        }
        boolean received = payments.stream()
                .anyMatch(payment -> payment.getStatus() != null && payment.getStatus().countsAsReceivedFunds());
        if (!received) {
            throw new CustomException("A monetary donation needs a received payment before it can be verified");
        }
    }

    private void receiveItem(Donation donation, DonationItem item) {
        int quantity = item.getQuantity();
        Inventory inventory = item.getInventory();
        if (inventory == null) {
            List<Inventory> rows = inventoryRepository.findByResource_IdOrderByIdAsc(item.getResource().getId());
            if (rows.size() > 1) {
                throw new CustomException("Specify the inventory record for " + item.getResource().getName());
            }
            if (rows.isEmpty()) {
                InventoryDTO created = new InventoryDTO();
                created.setQuantityAvailable(quantity);
                created.setResourceId(item.getResource().getId().toString());
                created = inventoryService.createInventory(created);
                inventory = inventoryRepository.findById(UUID.fromString(created.getId()))
                        .orElseThrow(() -> new CustomException("Inventory not found"));
                item.setInventory(inventory);
                donationItemRepository.save(item);
                record(donation, DonationEventType.STOCK_RECEIVED,
                        "Stock received: " + quantity + " " + item.getResource().getName() + ".");
                return;
            }
            inventory = rows.get(0);
            item.setInventory(inventory);
            donationItemRepository.save(item);
        } else if (!inventory.getResource().getId().equals(item.getResource().getId())) {
            throw new CustomException("Donated resource does not match the selected inventory");
        }
        inventoryStockService.receive(inventory.getId(), quantity);
        record(donation, DonationEventType.STOCK_RECEIVED,
                "Stock received: " + quantity + " " + item.getResource().getName() + ".");
    }

    private void applyPublicDonor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null
                || "anonymousUser".equals(authentication.getName())) {
            return;
        }
        boolean publicRole = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_PUBLIC".equals(authority.getAuthority()));
        if (publicRole) {
            throw new CustomException("Goods donations are recorded by officers and administrators");
        }
    }

    private static void requireTransition(Donation donation, DonationStatus target) {
        if (donation.getStatus() == null || !donation.getStatus().canTransitionTo(target)) {
            throw new CustomException(
                    "Invalid donation status transition from " + donation.getStatus() + " to " + target
            );
        }
    }

    private void record(Donation donation, DonationEventType type, String message) {
        DonationEvent event = new DonationEvent();
        event.setDonation(donation);
        event.setEventType(type);
        event.setMessage(message);
        donationEventRepository.save(event);
    }

    private DonationDTO convertToDTO(Donation donation) {
        DonationDTO dto = new DonationDTO();
        dto.setId(donation.getId().toString());
        dto.setType(donation.getType());
        dto.setStatus(donation.getStatus());
        dto.setDonorId(donation.getDonor().getId().toString());
        return dto;
    }

    private DonationEventDTO toEventDto(DonationEvent event) {
        DonationEventDTO dto = new DonationEventDTO();
        dto.setId(event.getId().toString());
        dto.setEventType(event.getEventType());
        dto.setMessage(event.getMessage());
        dto.setDonationId(event.getDonation().getId().toString());
        dto.setCreatedAt(event.getCreatedAt());
        return dto;
    }
}
