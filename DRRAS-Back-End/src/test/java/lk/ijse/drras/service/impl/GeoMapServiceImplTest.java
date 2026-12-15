package lk.ijse.drras.service.impl;
import lk.ijse.drras.service.geo.impl.GeoMapServiceImpl;


import com.fasterxml.jackson.databind.ObjectMapper;
import lk.ijse.drras.dto.geo.VictimMapMarkerDTO;
import lk.ijse.drras.entity.geo.GeoLocation;
import lk.ijse.drras.entity.person.Household;
import lk.ijse.drras.entity.person.HouseholdMember;
import lk.ijse.drras.entity.person.Person;
import lk.ijse.drras.entity.victim.RequestPerson;
import lk.ijse.drras.entity.victim.VictimRequest;
import lk.ijse.drras.enums.victim.AssistanceType;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lk.ijse.drras.enums.geo.LocationAccuracy;
import lk.ijse.drras.enums.geo.LocationSource;
import lk.ijse.drras.enums.victim.PriorityLevel;
import lk.ijse.drras.enums.victim.RequestStatus;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.person.HouseholdMemberRepository;
import lk.ijse.drras.repository.victim.RequestPersonRepository;
import lk.ijse.drras.repository.victim.VictimRequestRepository;
import lk.ijse.drras.service.geo.GeoQueryLimits;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GeoMapServiceImplTest {

    private static final EnumSet<GeoQueryLimits.Filter> FILTERS = EnumSet.of(
            GeoQueryLimits.Filter.DISASTER,
            GeoQueryLimits.Filter.DISTRICT,
            GeoQueryLimits.Filter.PROVINCE,
            GeoQueryLimits.Filter.STATUS
    );

    @Mock private VictimRequestRepository victimRequestRepository;
    @Mock private RequestPersonRepository requestPersonRepository;
    @Mock private HouseholdMemberRepository householdMemberRepository;

    private GeoMapServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new GeoMapServiceImpl(
                victimRequestRepository, requestPersonRepository, householdMemberRepository,
                org.mockito.Mockito.mock(lk.ijse.drras.repository.disaster.DisasterZoneRepository.class),
                org.mockito.Mockito.mock(lk.ijse.drras.repository.disaster.DisasterEventRepository.class),
                org.mockito.Mockito.mock(lk.ijse.drras.repository.shelter.ShelterRepository.class),
                org.mockito.Mockito.mock(lk.ijse.drras.repository.inventory.InventoryRepository.class),
                org.mockito.Mockito.mock(lk.ijse.drras.repository.WeatherDataRepository.class),
                org.mockito.Mockito.mock(lk.ijse.drras.repository.geo.GeoLocationRepository.class),
                org.mockito.Mockito.mock(lk.ijse.drras.repository.disaster.ZoneRiskEventRepository.class),
                new lk.ijse.drras.service.geo.PolygonValidator(new com.fasterxml.jackson.databind.ObjectMapper()),
                org.mockito.Mockito.mock(lk.ijse.drras.service.disaster.SeverityScoringService.class)
        );
    }

    @Test
    void boxKeepsThePinInsideAndDropsThePinOutside() {
        VictimRequest inside = request(6.90, 79.90);
        VictimRequest outside = request(7.50, 80.50);
        when(victimRequestRepository.findMapCandidates(isNull(), isNull(), isNull(), isNull(), eq(6.8), eq(7.0), eq(79.8), eq(80.0)))
                .thenReturn(List.of(inside));
        when(requestPersonRepository.findByVictimRequest_Id(inside.getId())).thenReturn(List.of());

        List<VictimMapMarkerDTO> markers = service.victims(query(null, null, null, null, 6.8, 7.0, 79.8, 80.0, null, null, null));

        assertThat(markers).extracting(VictimMapMarkerDTO::getId).containsExactly(inside.getId());
        assertThat(outside.getLocation().getLatitude()).isEqualTo(7.50);
    }

    @Test
    void radiusKeepsANearPinAndDropsAFarPin() {
        VictimRequest near = request(6.927, 79.861);
        VictimRequest far = request(7.20, 80.20);
        when(victimRequestRepository.findMapCandidates(any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(List.of(near, far));
        when(requestPersonRepository.findByVictimRequest_Id(near.getId())).thenReturn(List.of());

        List<VictimMapMarkerDTO> markers = service.victims(query(null, null, null, null, null, null, null, null, 6.9271, 79.8612, 5.0));

        assertThat(markers).extracting(VictimMapMarkerDTO::getLatitude).containsExactly(6.927);
    }

    @Test
    void closedRequestsStayOffTheMap() {
        VictimRequest open = request(6.91, 79.86);
        VictimRequest closed = request(6.92, 79.87);
        closed.setStatus(RequestStatus.COMPLETED);
        when(victimRequestRepository.findMapCandidates(any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(List.of(open, closed));
        when(requestPersonRepository.findByVictimRequest_Id(open.getId())).thenReturn(List.of());

        List<VictimMapMarkerDTO> markers = service.victims(query(null, null, "Colombo", null, null, null, null, null, null, null, null));

        assertThat(markers).extracting(VictimMapMarkerDTO::getId).containsExactly(open.getId());
    }

    @Test
    void markerOmitsIdentityAndIncludesTheSharedHousehold() throws Exception {
        VictimRequest request = request(6.91, 79.86);
        request.setContactName("Nimal Perera");
        request.setContactNumber("0712345678");
        request.setDescription("Beside the junction");
        Person person = new Person();
        person.setId(UUID.randomUUID());
        RequestPerson link = new RequestPerson();
        link.setPerson(person);
        Household household = new Household();
        household.setId(UUID.randomUUID());
        HouseholdMember member = new HouseholdMember();
        member.setHousehold(household);
        when(victimRequestRepository.findMapCandidates(any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(List.of(request));
        when(requestPersonRepository.findByVictimRequest_Id(request.getId())).thenReturn(List.of(link));
        when(householdMemberRepository.findByPerson_IdAndLeftAtIsNull(person.getId())).thenReturn(List.of(member));

        VictimMapMarkerDTO marker = service.victims(query(null, null, "Colombo", null, null, null, null, null, null, null, null)).get(0);

        assertThat(marker.getHouseholdId()).isEqualTo(household.getId());
        String json = new ObjectMapper().writeValueAsString(marker);
        assertThat(json).doesNotContain("Nimal", "0712345678", "junction", "contactName", "description");
    }

    @Test
    void missingScopeOversizedBoxAndDeepPageAreRejected() {
        assertThatThrownBy(() -> query(null, null, null, null, null, null, null, null, null, null, null))
                .isInstanceOf(CustomException.class)
                .hasMessage("A map query needs a disaster, zone, district, province, bounding box, or radius");
        assertThatThrownBy(() -> query(null, null, null, null, 0.0, 6.0, 79.0, 80.0, null, null, null))
                .isInstanceOf(CustomException.class)
                .hasMessage("Bounding box span cannot exceed 5 degrees");
        assertThatThrownBy(() -> query(null, null, null, null, null, null, null, null, 6.9, 79.8, 51.0))
                .isInstanceOf(CustomException.class)
                .hasMessage("Radius must be greater than 0 and at most 50 kilometres");
        assertThatThrownBy(() -> GeoQueryLimits.parse(21, 100, null, null, "Colombo", null, null, null,
                null, null, null, null, null, null, null, FILTERS))
                .isInstanceOf(CustomException.class)
                .hasMessage("Page window cannot pass 2,000 rows");
    }

    private static lk.ijse.drras.service.geo.GeoQuery query(
            String disasterId, String zoneId, String district, String status,
            Double minLat, Double maxLat, Double minLng, Double maxLng,
            Double latitude, Double longitude, Double radiusKm
    ) {
        return GeoQueryLimits.parse(null, null, disasterId, zoneId, district, null, status, null,
                minLat, maxLat, minLng, maxLng, latitude, longitude, radiusKm, EnumSet.copyOf(FILTERS));
    }

    private static VictimRequest request(double latitude, double longitude) {
        GeoLocation location = new GeoLocation();
        location.setId(UUID.randomUUID());
        location.setLatitude(latitude);
        location.setLongitude(longitude);
        location.setAddress("Junction");
        location.setDistrict("Colombo");
        location.setProvince("Western");
        VictimRequest request = new VictimRequest();
        request.setId(UUID.randomUUID());
        request.setLocation(location);
        request.setLocationAccuracy(LocationAccuracy.EXACT);
        request.setCaptureSource(LocationSource.DEVICE_GPS);
        request.setStatus(RequestStatus.PENDING);
        request.setPriorityLevel(PriorityLevel.HIGH);
        request.setSeverityScore(70.0);
        request.setNumberOfPeople(3);
        request.setEmergencyType(EmergencyType.FLOOD);
        request.setAssistanceType(AssistanceType.RESCUE);
        request.setDescription("Family");
        request.setContactName("Hidden");
        request.setContactNumber("0770000000");
        return request;
    }
}
