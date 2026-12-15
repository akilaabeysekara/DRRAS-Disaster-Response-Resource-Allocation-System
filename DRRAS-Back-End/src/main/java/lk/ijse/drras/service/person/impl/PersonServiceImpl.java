package lk.ijse.drras.service.person.impl;
import lk.ijse.drras.service.person.PersonService;
import lk.ijse.drras.service.user.ActingUser;


import lk.ijse.drras.dto.person.DisasterResidencyDTO;
import lk.ijse.drras.dto.victim.LinkPersonDTO;
import lk.ijse.drras.dto.person.PersonDTO;
import lk.ijse.drras.dto.person.PersonMatchDTO;
import lk.ijse.drras.dto.person.ResidencyEventDTO;
import lk.ijse.drras.dto.person.VerificationEventDTO;
import lk.ijse.drras.dto.person.VerificationUpdateDTO;
import lk.ijse.drras.entity.disaster.DisasterEvent;
import lk.ijse.drras.entity.person.DisasterResidency;
import lk.ijse.drras.entity.person.Person;
import lk.ijse.drras.entity.victim.RequestPerson;
import lk.ijse.drras.entity.person.ResidencyEvent;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.entity.person.VerificationEvent;
import lk.ijse.drras.entity.victim.VictimRequest;
import lk.ijse.drras.entity.victim.VictimRequestEvent;
import lk.ijse.drras.enums.victim.RequestPersonRole;
import lk.ijse.drras.enums.person.ResidencyClass;
import lk.ijse.drras.enums.person.ResidencyContext;
import lk.ijse.drras.enums.person.VerificationStatus;
import lk.ijse.drras.enums.victim.VictimRequestEventType;
import lk.ijse.drras.exception.ConflictException;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.disaster.DisasterEventRepository;
import lk.ijse.drras.repository.person.DisasterResidencyRepository;
import lk.ijse.drras.repository.person.PersonRepository;
import lk.ijse.drras.repository.person.ResidencyEventRepository;
import lk.ijse.drras.repository.victim.RequestPersonRepository;
import lk.ijse.drras.repository.person.VerificationEventRepository;
import lk.ijse.drras.repository.victim.VictimRequestEventRepository;
import lk.ijse.drras.repository.victim.VictimRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PersonServiceImpl implements PersonService {

    private final PersonRepository personRepository;
    private final RequestPersonRepository requestPersonRepository;
    private final VictimRequestRepository victimRequestRepository;
    private final VictimRequestEventRepository victimRequestEventRepository;
    private final VerificationEventRepository verificationEventRepository;
    private final DisasterResidencyRepository disasterResidencyRepository;
    private final ResidencyEventRepository residencyEventRepository;
    private final DisasterEventRepository disasterEventRepository;
    private final ActingUser actingUser;

    @Override
    @Transactional
    public PersonDTO addToRequest(UUID requestId, PersonDTO dto) {
        User actor = actingUser.require();
        VictimRequest request = lockedRequest(requestId);
        Person person = new Person();
        applyDetails(person, dto, true);
        person.setIdentityStatus(VerificationStatus.UNVERIFIED);
        Person saved = personRepository.save(person);
        RequestPersonRole role = dto.getRequestRole() == null ? RequestPersonRole.MEMBER : dto.getRequestRole();
        link(request, saved, role, actor);
        return toDto(saved, role);
    }

    @Override
    @Transactional
    public PersonDTO linkToRequest(UUID requestId, LinkPersonDTO dto) {
        User actor = actingUser.require();
        if (dto.getPersonId() == null || dto.getRole() == null) {
            throw new CustomException("Person and role are required");
        }
        UUID personId = parseId(dto.getPersonId(), "Person is required");
        lockPerson(personId);
        VictimRequest request = lockedRequest(requestId);
        Person person = personRepository.findById(personId)
                .orElseThrow(() -> new ResourceNotFoundException("Person not found"));
        if (requestPersonRepository.existsByVictimRequest_IdAndPerson_Id(request.getId(), person.getId())) {
            throw new ConflictException("Person is already linked to this victim request");
        }
        link(request, person, dto.getRole(), actor);
        return toDto(person, dto.getRole());
    }

    @Override
    @Transactional
    public PersonDTO updatePerson(UUID id, PersonDTO dto) {
        actingUser.require();
        lockPerson(id);
        Person person = personRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Person not found"));
        applyDetails(person, dto, false);
        return toDto(personRepository.save(person), null);
    }

    @Override
    @Transactional(readOnly = true)
    public PersonDTO getPerson(UUID id) {
        return toDto(personRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Person not found")), null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PersonDTO> getPeopleForRequest(UUID requestId) {
        if (!victimRequestRepository.existsById(requestId)) {
            throw new ResourceNotFoundException("Victim request not found");
        }
        return requestPersonRepository.findByVictimRequest_Id(requestId).stream()
                .sorted(Comparator.comparing(RequestPerson::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(RequestPerson::getId))
                .map(link -> toDto(link.getPerson(), link.getRole()))
                .toList();
    }

    @Override
    @Transactional
    public VerificationEventDTO verifyIdentity(UUID personId, VerificationUpdateDTO dto) {
        User actor = actingUser.require();
        if (dto.getStatus() == null) {
            throw new CustomException("Verification status is required");
        }
        lockPerson(personId);
        Person person = personRepository.findById(personId)
                .orElseThrow(() -> new ResourceNotFoundException("Person not found"));
        VerificationStatus previous = person.getIdentityStatus();
        person.setIdentityStatus(dto.getStatus());
        personRepository.save(person);
        return toEvent(recordVerification(person, null, previous, dto.getStatus(), dto.getNote(), actor));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VerificationEventDTO> getIdentityHistory(UUID personId) {
        if (!personRepository.existsById(personId)) {
            throw new ResourceNotFoundException("Person not found");
        }
        return verificationEventRepository.findByPerson_IdOrderByCreatedAtAscIdAsc(personId).stream()
                .map(this::toEvent)
                .toList();
    }

    @Override
    @Transactional
    public DisasterResidencyDTO recordResidency(UUID personId, DisasterResidencyDTO dto) {
        User actor = actingUser.require();
        if (dto.getResidency() == null) {
            throw new CustomException("Residency is required");
        }
        lockPerson(personId);
        Person person = personRepository.findById(personId)
                .orElseThrow(() -> new ResourceNotFoundException("Person not found"));
        DisasterEvent disaster = disasterEventRepository
                .findById(parseId(dto.getDisasterEventId(), "Disaster event is required"))
                .orElseThrow(() -> new ResourceNotFoundException("Disaster event not found"));
        DisasterResidency residency = disasterResidencyRepository
                .findByPerson_IdAndDisasterEvent_Id(person.getId(), disaster.getId())
                .orElseGet(DisasterResidency::new);
        boolean first = residency.getId() == null;
        ResidencyClass previousResidency = first ? null : residency.getResidency();
        ResidencyContext previousContext = first ? null : residency.getContext();
        boolean changed = first
                || previousResidency != dto.getResidency()
                || !Objects.equals(previousContext, dto.getContext());
        residency.setPerson(person);
        residency.setDisasterEvent(disaster);
        residency.setResidency(dto.getResidency());
        residency.setContext(dto.getContext());
        DisasterResidency saved = disasterResidencyRepository.save(residency);
        if (changed) {
            ResidencyEvent event = new ResidencyEvent();
            event.setPerson(person);
            event.setDisasterEvent(disaster);
            event.setPreviousResidency(previousResidency);
            event.setNewResidency(dto.getResidency());
            event.setPreviousContext(previousContext);
            event.setNewContext(dto.getContext());
            event.setActor(actor);
            residencyEventRepository.save(event);
        }
        return toResidency(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DisasterResidencyDTO> getResidencies(UUID personId) {
        if (!personRepository.existsById(personId)) {
            throw new ResourceNotFoundException("Person not found");
        }
        return disasterResidencyRepository.findByPerson_IdOrderByCreatedAtAscIdAsc(personId).stream()
                .map(this::toResidency)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResidencyEventDTO> getResidencyHistory(UUID personId) {
        if (!personRepository.existsById(personId)) {
            throw new ResourceNotFoundException("Person not found");
        }
        return residencyEventRepository.findByPerson_IdOrderByCreatedAtAscIdAsc(personId).stream()
                .map(this::toResidencyEvent)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PersonMatchDTO> findPossibleMatches(UUID disasterEventId, String phone, String name) {
        if (!disasterEventRepository.existsById(disasterEventId)) {
            throw new ResourceNotFoundException("Disaster event not found");
        }
        String normalizedPhone = blankToNull(phone);
        String normalizedName = blankToNull(name);
        if (normalizedName != null && normalizedName.length() < 2) {
            normalizedName = null;
        }
        if (normalizedPhone == null && normalizedName == null) {
            throw new CustomException("A phone number or name is required");
        }
        List<Person> people = personRepository.findPossibleMatches(disasterEventId, normalizedPhone, normalizedName);
        List<PersonMatchDTO> matches = new ArrayList<>();
        for (Person person : people) {
            PersonMatchDTO match = new PersonMatchDTO();
            match.setPersonId(person.getId().toString());
            match.setName(person.getName());
            match.setPhone(person.getPhone());
            match.setIdentityStatus(person.getIdentityStatus());
            match.setVictimRequestIds(requestPersonRepository.findByPerson_Id(person.getId()).stream()
                    .map(link -> link.getVictimRequest().getId().toString())
                    .distinct()
                    .sorted()
                    .toList());
            matches.add(match);
        }
        matches.sort(Comparator.comparing(PersonMatchDTO::getPersonId));
        return matches;
    }

    private void link(VictimRequest request, Person person, RequestPersonRole role, User actor) {
        if (role == RequestPersonRole.PRIMARY_CONTACT
                && requestPersonRepository.existsByVictimRequest_IdAndRole(request.getId(), RequestPersonRole.PRIMARY_CONTACT)) {
            throw new ConflictException("Victim request already has a primary contact");
        }
        RequestPerson link = new RequestPerson();
        link.setVictimRequest(request);
        link.setPerson(person);
        link.setRole(role);
        requestPersonRepository.save(link);

        VictimRequestEvent event = new VictimRequestEvent();
        event.setVictimRequest(request);
        event.setEventType(VictimRequestEventType.PERSON_LINKED);
        event.setMessage("Person " + person.getId() + " linked as " + role + ".");
        event.setActor(actor);
        victimRequestEventRepository.save(event);
    }

    private VerificationEvent recordVerification(
            Person person,
            lk.ijse.drras.entity.person.Household household,
            VerificationStatus previous,
            VerificationStatus next,
            String note,
            User actor
    ) {
        VerificationEvent event = new VerificationEvent();
        event.setPerson(person);
        event.setHousehold(household);
        event.setPreviousStatus(previous);
        event.setNewStatus(next);
        event.setNote(blankToNull(note));
        event.setActor(actor);
        return verificationEventRepository.save(event);
    }

    private void applyDetails(Person person, PersonDTO dto, boolean creating) {
        if (creating || dto.getName() != null) {
            person.setName(blankToNull(dto.getName()));
        }
        if (creating || dto.getPhone() != null) {
            String phone = blankToNull(dto.getPhone());
            if (phone != null && !phone.matches("^\\+?[0-9]{10}$")) {
                throw new CustomException("Invalid phone number format");
            }
            person.setPhone(phone);
        }
        if (creating || dto.getDateOfBirth() != null) {
            person.setDateOfBirth(dto.getDateOfBirth());
        }
        if (creating || dto.getApproximateAge() != null) {
            if (dto.getApproximateAge() != null && dto.getApproximateAge() < 0) {
                throw new CustomException("Approximate age cannot be negative");
            }
            person.setApproximateAge(dto.getApproximateAge());
        }
        if (creating || dto.getNotes() != null) {
            person.setNotes(blankToNull(dto.getNotes()));
        }
    }

    private VictimRequest lockedRequest(UUID requestId) {
        return victimRequestRepository.findByIdForUpdate(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Victim request not found"));
    }

    private void lockPerson(UUID personId) {
        if (personRepository.lockById(personId).isEmpty()) {
            throw new ResourceNotFoundException("Person not found");
        }
    }

    private PersonDTO toDto(Person person, RequestPersonRole role) {
        PersonDTO dto = new PersonDTO();
        dto.setId(person.getId().toString());
        dto.setName(person.getName());
        dto.setPhone(person.getPhone());
        dto.setDateOfBirth(person.getDateOfBirth());
        dto.setApproximateAge(person.getApproximateAge());
        dto.setNotes(person.getNotes());
        dto.setIdentityStatus(person.getIdentityStatus());
        dto.setRequestRole(role);
        dto.setCreatedAt(person.getCreatedAt());
        dto.setUpdatedAt(person.getUpdatedAt());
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

    private DisasterResidencyDTO toResidency(DisasterResidency residency) {
        DisasterResidencyDTO dto = new DisasterResidencyDTO();
        dto.setId(residency.getId().toString());
        dto.setPersonId(residency.getPerson().getId().toString());
        dto.setDisasterEventId(residency.getDisasterEvent().getId().toString());
        dto.setResidency(residency.getResidency());
        dto.setContext(residency.getContext());
        dto.setCreatedAt(residency.getCreatedAt());
        dto.setUpdatedAt(residency.getUpdatedAt());
        return dto;
    }

    private ResidencyEventDTO toResidencyEvent(ResidencyEvent event) {
        ResidencyEventDTO dto = new ResidencyEventDTO();
        dto.setId(event.getId().toString());
        dto.setPersonId(event.getPerson().getId().toString());
        dto.setDisasterEventId(event.getDisasterEvent().getId().toString());
        dto.setPreviousResidency(event.getPreviousResidency());
        dto.setNewResidency(event.getNewResidency());
        dto.setPreviousContext(event.getPreviousContext());
        dto.setNewContext(event.getNewContext());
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
