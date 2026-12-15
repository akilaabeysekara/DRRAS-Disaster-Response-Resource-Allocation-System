package lk.ijse.drras.service.person.impl;
import lk.ijse.drras.service.person.HouseholdService;
import lk.ijse.drras.service.user.ActingUser;


import lk.ijse.drras.dto.person.CloseMembershipDTO;
import lk.ijse.drras.dto.person.HouseholdDTO;
import lk.ijse.drras.dto.person.HouseholdMemberDTO;
import lk.ijse.drras.dto.person.VerificationEventDTO;
import lk.ijse.drras.dto.person.VerificationUpdateDTO;
import lk.ijse.drras.entity.person.Household;
import lk.ijse.drras.entity.person.HouseholdMember;
import lk.ijse.drras.entity.person.Person;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.entity.person.VerificationEvent;
import lk.ijse.drras.enums.person.HouseholdType;
import lk.ijse.drras.enums.person.MembershipReason;
import lk.ijse.drras.enums.person.MembershipRole;
import lk.ijse.drras.enums.person.VerificationStatus;
import lk.ijse.drras.exception.ConflictException;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.person.HouseholdMemberRepository;
import lk.ijse.drras.repository.person.HouseholdRepository;
import lk.ijse.drras.repository.person.PersonRepository;
import lk.ijse.drras.repository.person.VerificationEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class HouseholdServiceImpl implements HouseholdService {

    private final HouseholdRepository householdRepository;
    private final HouseholdMemberRepository householdMemberRepository;
    private final PersonRepository personRepository;
    private final VerificationEventRepository verificationEventRepository;
    private final ActingUser actingUser;

    @Override
    @Transactional
    public HouseholdDTO createHousehold(HouseholdDTO dto) {
        actingUser.require();
        if (dto.getType() == null) {
            throw new CustomException("Household type is required");
        }
        Household household = new Household();
        household.setType(dto.getType());
        household.setCompositionStatus(VerificationStatus.UNVERIFIED);
        Household saved = householdRepository.saveAndFlush(household);
        if (dto.getType() == HouseholdType.SINGLE_PERSON) {
            if (dto.getPersonId() == null || dto.getPersonId().isBlank()) {
                throw new CustomException("A single-person household requires its resident");
            }
            HouseholdMemberDTO member = new HouseholdMemberDTO();
            member.setPersonId(dto.getPersonId());
            member.setRole(MembershipRole.HEAD);
            member.setReason(MembershipReason.JOINED);
            addMember(saved.getId(), member);
        } else if (dto.getPersonId() != null && !dto.getPersonId().isBlank()) {
            HouseholdMemberDTO member = new HouseholdMemberDTO();
            member.setPersonId(dto.getPersonId());
            member.setRole(MembershipRole.HEAD);
            member.setReason(MembershipReason.JOINED);
            addMember(saved.getId(), member);
        }
        return toDto(householdRepository.findById(saved.getId()).orElseThrow());
    }

    @Override
    @Transactional(readOnly = true)
    public HouseholdDTO getHousehold(UUID id) {
        return toDto(householdRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Household not found")));
    }

    @Override
    @Transactional
    public HouseholdMemberDTO addMember(UUID householdId, HouseholdMemberDTO dto) {
        User actor = actingUser.require();
        if (dto.getPersonId() == null || dto.getRole() == null || dto.getReason() == null) {
            throw new CustomException("Person, role, and reason are required");
        }
        if (dto.getReason() == MembershipReason.SEPARATED) {
            throw new CustomException("Separation closes a membership");
        }
        UUID personId = parseId(dto.getPersonId(), "Person is required");
        UUID guardianId = dto.getGuardianPersonId() == null || dto.getGuardianPersonId().isBlank()
                ? null
                : parseId(dto.getGuardianPersonId(), "Guardian is required");
        List<UUID> personIds = new ArrayList<>();
        personIds.add(personId);
        if (guardianId != null && !guardianId.equals(personId)) {
            personIds.add(guardianId);
        }
        personIds.stream().sorted().forEach(this::lockPerson);
        lockHousehold(householdId);

        Person person = personRepository.findById(personId)
                .orElseThrow(() -> new ResourceNotFoundException("Person not found"));
        Household household = householdRepository.findById(householdId)
                .orElseThrow(() -> new ResourceNotFoundException("Household not found"));
        if (!householdMemberRepository.findByPerson_IdAndLeftAtIsNull(person.getId()).isEmpty()) {
            throw new ConflictException("Person already belongs to a household");
        }

        List<HouseholdMember> open = householdMemberRepository.findByHousehold_IdAndLeftAtIsNull(household.getId());
        if (household.getType() == HouseholdType.SINGLE_PERSON) {
            if (!open.isEmpty()) {
                throw new CustomException("A single-person household cannot have another member");
            }
            if (dto.getRole() != MembershipRole.HEAD) {
                throw new CustomException("A single-person household member is the household head");
            }
        }
        if (dto.getRole() == MembershipRole.HEAD
                && open.stream().anyMatch(member -> member.getRole() == MembershipRole.HEAD)) {
            throw new CustomException("Household already has a head");
        }
        if (dto.getRole() == MembershipRole.UNACCOMPANIED && guardianId != null) {
            throw new CustomException("An unaccompanied child has no guardian on this membership");
        }
        Person guardian = null;
        if (guardianId != null) {
            if (guardianId.equals(person.getId())) {
                throw new CustomException("A person cannot be their own guardian");
            }
            guardian = open.stream()
                    .map(HouseholdMember::getPerson)
                    .filter(member -> member.getId().equals(guardianId))
                    .findFirst()
                    .orElseThrow(() -> new CustomException("Guardian must be an open member of this household"));
        }

        HouseholdMember membership = new HouseholdMember();
        membership.setHousehold(household);
        membership.setPerson(person);
        membership.setRole(dto.getRole());
        membership.setReason(dto.getReason());
        membership.setGuardian(guardian);
        membership.setJoinedAt(LocalDateTime.now());
        HouseholdMember saved = householdMemberRepository.save(membership);
        markCompositionForReview(household, actor);
        return toMember(saved);
    }

    @Override
    @Transactional
    public HouseholdMemberDTO closeMembership(UUID householdId, UUID memberId, CloseMembershipDTO dto) {
        User actor = actingUser.require();
        if (dto.getReason() == null || dto.getReason() == MembershipReason.JOINED) {
            throw new CustomException("A closed membership needs a departure reason");
        }
        HouseholdMember current = householdMemberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Household member not found"));
        if (!current.getHousehold().getId().equals(householdId)) {
            throw new ResourceNotFoundException("Household member not found");
        }
        lockPerson(current.getPerson().getId());
        lockHousehold(householdId);
        HouseholdMember membership = householdMemberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Household member not found"));
        if (membership.getLeftAt() != null) {
            throw new CustomException("Household membership is already closed");
        }
        membership.setLeftAt(LocalDateTime.now());
        membership.setReason(dto.getReason());
        HouseholdMember saved = householdMemberRepository.save(membership);
        markCompositionForReview(membership.getHousehold(), actor);
        return toMember(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HouseholdMemberDTO> getMembers(UUID householdId) {
        if (!householdRepository.existsById(householdId)) {
            throw new ResourceNotFoundException("Household not found");
        }
        return householdMemberRepository.findByHousehold_IdOrderByJoinedAtAscIdAsc(householdId).stream()
                .map(this::toMember)
                .toList();
    }

    @Override
    @Transactional
    public VerificationEventDTO verifyComposition(UUID householdId, VerificationUpdateDTO dto) {
        User actor = actingUser.require();
        if (dto.getStatus() == null) {
            throw new CustomException("Verification status is required");
        }
        lockHousehold(householdId);
        Household household = householdRepository.findById(householdId)
                .orElseThrow(() -> new ResourceNotFoundException("Household not found"));
        VerificationStatus previous = household.getCompositionStatus();
        household.setCompositionStatus(dto.getStatus());
        householdRepository.save(household);
        VerificationEvent event = new VerificationEvent();
        event.setHousehold(household);
        event.setPreviousStatus(previous);
        event.setNewStatus(dto.getStatus());
        event.setNote(blankToNull(dto.getNote()));
        event.setActor(actor);
        return toEvent(verificationEventRepository.save(event));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VerificationEventDTO> getCompositionHistory(UUID householdId) {
        if (!householdRepository.existsById(householdId)) {
            throw new ResourceNotFoundException("Household not found");
        }
        return verificationEventRepository.findByHousehold_IdOrderByCreatedAtAscIdAsc(householdId).stream()
                .map(this::toEvent)
                .toList();
    }

    private void markCompositionForReview(Household household, User actor) {
        if (household.getCompositionStatus() != VerificationStatus.VERIFIED) {
            return;
        }
        household.setCompositionStatus(VerificationStatus.NEEDS_CORRECTION);
        householdRepository.save(household);
        VerificationEvent event = new VerificationEvent();
        event.setHousehold(household);
        event.setPreviousStatus(VerificationStatus.VERIFIED);
        event.setNewStatus(VerificationStatus.NEEDS_CORRECTION);
        event.setNote("Membership changed after verification");
        event.setActor(actor);
        verificationEventRepository.save(event);
    }

    private void lockPerson(UUID personId) {
        if (personRepository.lockById(personId).isEmpty()) {
            throw new ResourceNotFoundException("Person not found");
        }
    }

    private void lockHousehold(UUID householdId) {
        if (householdRepository.lockById(householdId).isEmpty()) {
            throw new ResourceNotFoundException("Household not found");
        }
    }

    private HouseholdDTO toDto(Household household) {
        HouseholdDTO dto = new HouseholdDTO();
        dto.setId(household.getId().toString());
        dto.setType(household.getType());
        dto.setCompositionStatus(household.getCompositionStatus());
        dto.setCreatedAt(household.getCreatedAt());
        dto.setUpdatedAt(household.getUpdatedAt());
        return dto;
    }

    private HouseholdMemberDTO toMember(HouseholdMember membership) {
        HouseholdMemberDTO dto = new HouseholdMemberDTO();
        dto.setId(membership.getId().toString());
        dto.setHouseholdId(membership.getHousehold().getId().toString());
        dto.setPersonId(membership.getPerson().getId().toString());
        dto.setRole(membership.getRole());
        dto.setReason(membership.getReason());
        dto.setGuardianPersonId(membership.getGuardian() == null ? null : membership.getGuardian().getId().toString());
        dto.setJoinedAt(membership.getJoinedAt());
        dto.setLeftAt(membership.getLeftAt());
        return dto;
    }

    private VerificationEventDTO toEvent(VerificationEvent event) {
        VerificationEventDTO dto = new VerificationEventDTO();
        dto.setId(event.getId().toString());
        dto.setPreviousStatus(event.getPreviousStatus());
        dto.setNewStatus(event.getNewStatus());
        dto.setNote(event.getNote());
        dto.setPersonId(event.getPerson() == null ? null : event.getPerson().getId().toString());
        dto.setHouseholdId(event.getHousehold() == null ? null : event.getHousehold().getId().toString());
        dto.setActorId(event.getActor().getId());
        dto.setCreatedAt(event.getCreatedAt());
        return dto;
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
}
