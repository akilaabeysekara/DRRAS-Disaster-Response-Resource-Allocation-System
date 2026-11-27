package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.DisasterAssistanceReportDTO;
import lk.ijse.drras.dto.ResourceQuantityDTO;
import lk.ijse.drras.entity.DisasterResidency;
import lk.ijse.drras.entity.DistributionLine;
import lk.ijse.drras.entity.Household;
import lk.ijse.drras.entity.HouseholdMember;
import lk.ijse.drras.entity.Person;
import lk.ijse.drras.entity.RequestPerson;
import lk.ijse.drras.entity.VictimRequest;
import lk.ijse.drras.enums.DistributionStatus;
import lk.ijse.drras.enums.HouseholdType;
import lk.ijse.drras.enums.LocationAccuracy;
import lk.ijse.drras.enums.MembershipRole;
import lk.ijse.drras.enums.RequestStatus;
import lk.ijse.drras.enums.ResidencyClass;
import lk.ijse.drras.enums.VerificationStatus;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.DisasterEventRepository;
import lk.ijse.drras.repository.DisasterResidencyRepository;
import lk.ijse.drras.repository.DistributionLineRepository;
import lk.ijse.drras.repository.HouseholdMemberRepository;
import lk.ijse.drras.repository.RequestPersonRepository;
import lk.ijse.drras.repository.VictimRequestRepository;
import lk.ijse.drras.service.DisasterReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DisasterReportServiceImpl implements DisasterReportService {

    private static final Set<MembershipRole> CHILD_ROLES = EnumSet.of(
            MembershipRole.CHILD,
            MembershipRole.UNACCOMPANIED
    );

    private final DisasterEventRepository disasterEventRepository;
    private final VictimRequestRepository victimRequestRepository;
    private final RequestPersonRepository requestPersonRepository;
    private final HouseholdMemberRepository householdMemberRepository;
    private final DisasterResidencyRepository disasterResidencyRepository;
    private final DistributionLineRepository distributionLineRepository;

    @Override
    @Transactional(readOnly = true)
    public DisasterAssistanceReportDTO report(UUID disasterEventId) {
        if (!disasterEventRepository.existsById(disasterEventId)) {
            throw new ResourceNotFoundException("Disaster event not found");
        }
        List<VictimRequest> requests = victimRequestRepository.findByDisasterEvent_Id(disasterEventId).stream()
                .filter(request -> request.getStatus() != RequestStatus.CANCELLED)
                .toList();
        Set<UUID> requestIds = requests.stream().map(VictimRequest::getId).collect(java.util.stream.Collectors.toSet());
        List<RequestPerson> links = requestPersonRepository.findByVictimRequest_DisasterEvent_Id(disasterEventId).stream()
                .filter(link -> requestIds.contains(link.getVictimRequest().getId()))
                .toList();
        Map<UUID, Person> people = new LinkedHashMap<>();
        for (RequestPerson link : links) {
            people.putIfAbsent(link.getPerson().getId(), link.getPerson());
        }

        DisasterAssistanceReportDTO report = new DisasterAssistanceReportDTO();
        report.setDisasterEventId(disasterEventId.toString());
        report.setDeclaredHeadcount(requests.stream().mapToInt(VictimRequest::getNumberOfPeople).sum());
        report.setRegisteredIndividuals(people.size());
        report.setExactLocations(countAccuracy(requests, LocationAccuracy.EXACT));
        report.setApproximateLocations(countAccuracy(requests, LocationAccuracy.APPROXIMATE));
        report.setUnknownLocations(countAccuracy(requests, LocationAccuracy.UNKNOWN));
        report.setDisasterAreaLocations(countAccuracy(requests, LocationAccuracy.DISASTER_AREA));

        int verifiedPeople = 0;
        for (Person person : people.values()) {
            if (person.getIdentityStatus() == VerificationStatus.VERIFIED) {
                verifiedPeople++;
            }
        }
        report.setVerifiedIdentities(verifiedPeople);
        report.setPendingIdentities(people.size() - verifiedPeople);

        Map<UUID, Household> households = new LinkedHashMap<>();
        int children = 0;
        int dependants = 0;
        for (Person person : people.values()) {
            for (HouseholdMember membership : householdMemberRepository.findByPerson_IdAndLeftAtIsNull(person.getId())) {
                households.putIfAbsent(membership.getHousehold().getId(), membership.getHousehold());
                if (CHILD_ROLES.contains(membership.getRole())) {
                    children++;
                } else if (membership.getRole() == MembershipRole.DEPENDENT) {
                    dependants++;
                }
            }
        }
        report.setChildren(children);
        report.setDependants(dependants);
        report.setFamilyHouseholds((int) households.values().stream()
                .filter(household -> household.getType() == HouseholdType.FAMILY)
                .count());
        report.setSinglePersonHouseholds((int) households.values().stream()
                .filter(household -> household.getType() == HouseholdType.SINGLE_PERSON)
                .count());
        report.setVerifiedHouseholds((int) households.values().stream()
                .filter(household -> household.getCompositionStatus() == VerificationStatus.VERIFIED)
                .count());
        report.setPendingHouseholds(households.size() - report.getVerifiedHouseholds());

        Map<UUID, ResidencyClass> residencyByPerson = new HashMap<>();
        for (DisasterResidency residency : disasterResidencyRepository.findByDisasterEvent_Id(disasterEventId)) {
            if (people.containsKey(residency.getPerson().getId())) {
                residencyByPerson.put(residency.getPerson().getId(), residency.getResidency());
            }
        }
        int residents = 0;
        int nonResidents = 0;
        for (ResidencyClass residency : residencyByPerson.values()) {
            if (residency == ResidencyClass.RESIDENT) {
                residents++;
            } else if (residency == ResidencyClass.NON_RESIDENT) {
                nonResidents++;
            }
        }
        report.setResidents(residents);
        report.setNonResidents(nonResidents);
        report.setUnknownResidency(people.size() - residents - nonResidents);

        Map<UUID, ResourceQuantityDTO> delivered = new LinkedHashMap<>();
        Map<UUID, ResourceQuantityDTO> writtenOff = new LinkedHashMap<>();
        for (DistributionLine line : distributionLineRepository.findByDisasterAndStatus(
                disasterEventId, DistributionStatus.CONFIRMED)) {
            addQuantity(delivered, line, line.getDeliveredQuantity());
            addQuantity(writtenOff, line, line.getWrittenOffQuantity());
        }
        report.setDelivered(sorted(delivered));
        report.setWrittenOff(sorted(writtenOff));
        return report;
    }

    private static int countAccuracy(List<VictimRequest> requests, LocationAccuracy accuracy) {
        return (int) requests.stream()
                .filter(request -> request.getLocationAccuracy() == accuracy)
                .count();
    }

    private static void addQuantity(Map<UUID, ResourceQuantityDTO> totals, DistributionLine line, int quantity) {
        if (quantity <= 0) {
            return;
        }
        UUID resourceId = line.getResource().getId();
        ResourceQuantityDTO total = totals.computeIfAbsent(resourceId, ignored -> {
            ResourceQuantityDTO dto = new ResourceQuantityDTO();
            dto.setResourceId(resourceId.toString());
            dto.setResourceName(line.getResource().getName());
            return dto;
        });
        total.setQuantity(total.getQuantity() + quantity);
    }

    private static List<ResourceQuantityDTO> sorted(Map<UUID, ResourceQuantityDTO> totals) {
        List<ResourceQuantityDTO> values = new ArrayList<>(totals.values());
        values.sort(Comparator.comparing(ResourceQuantityDTO::getResourceId));
        return values;
    }
}
