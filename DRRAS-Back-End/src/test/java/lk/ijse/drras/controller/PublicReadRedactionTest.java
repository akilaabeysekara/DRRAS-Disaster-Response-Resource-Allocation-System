package lk.ijse.drras.controller;
import lk.ijse.drras.controller.disaster.DamageReportController;
import lk.ijse.drras.controller.donation.DonationController;
import lk.ijse.drras.controller.shelter.ShelterController;


import lk.ijse.drras.dto.disaster.DamageReportDTO;
import lk.ijse.drras.dto.donation.DonationDTO;
import lk.ijse.drras.dto.shelter.ShelterDTO;
import lk.ijse.drras.enums.disaster.DamageType;
import lk.ijse.drras.enums.donation.DonationStatus;
import lk.ijse.drras.enums.donation.DonationType;
import lk.ijse.drras.enums.shelter.ShelterStatus;
import lk.ijse.drras.exception.GlobalExceptionHandler;
import lk.ijse.drras.service.disaster.DamageReportService;
import lk.ijse.drras.service.donation.DonationService;
import lk.ijse.drras.service.shelter.ShelterService;
import lk.ijse.drras.util.PageResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PublicReadRedactionTest {

    private static final UUID SHELTER_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID REPORT_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID DONATION_ID = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final String DONOR_ID = "44444444-4444-4444-4444-444444444444";

    private final ShelterService shelterService = mock(ShelterService.class);
    private final DamageReportService damageReportService = mock(DamageReportService.class);
    private final DonationService donationService = mock(DonationService.class);
    private MockMvc shelters;
    private MockMvc reports;
    private MockMvc donations;

    @BeforeEach
    void setUp() {
        shelters = MockMvcBuilders.standaloneSetup(new ShelterController(shelterService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        reports = MockMvcBuilders.standaloneSetup(new DamageReportController(damageReportService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        donations = MockMvcBuilders.standaloneSetup(new DonationController(donationService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        when(shelterService.getShelterById(SHELTER_ID)).thenReturn(shelter());
        when(shelterService.getAllShelters()).thenReturn(List.of(shelter()));
        when(shelterService.getAvailableShelters(null, null, null, null, null, null)).thenReturn(List.of(shelter()));
        when(damageReportService.getDamageReportById(REPORT_ID)).thenReturn(report());
        when(damageReportService.getAllDamageReports()).thenReturn(List.of(report()));
        when(donationService.getDonationById(DONATION_ID)).thenReturn(donation());
        when(donationService.getAllDonations()).thenReturn(List.of(donation()));
        when(donationService.pageDonations(any())).thenReturn(new PageResponse<>(
                List.of(donation()), 0, 10, 1, 1, true, true));
        when(shelterService.pageShelters(any())).thenReturn(new PageResponse<>(
                List.of(shelter()), 0, 10, 1, 1, true, true));
        when(damageReportService.pageDamageReports(any())).thenReturn(new PageResponse<>(
                List.of(report()), 0, 10, 1, 1, true, true));
    }

    @AfterEach
    void clearSecurity() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void anonymousShelterReadOmitsContactNumber() throws Exception {
        shelters.perform(get("/api/v1/shelters/{id}", SHELTER_ID).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("School Hall"))
                .andExpect(jsonPath("$.data.capacity").value(100))
                .andExpect(jsonPath("$.data.status").value("OPEN"))
                .andExpect(jsonPath("$.data.contactNumber").doesNotExist());

        shelters.perform(get("/api/v1/shelters").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].name").value("School Hall"))
                .andExpect(jsonPath("$.data[0].contactNumber").doesNotExist());

        shelters.perform(get("/api/v1/shelters").param("page", "0").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].name").value("School Hall"))
                .andExpect(jsonPath("$.data.content[0].contactNumber").doesNotExist());

        shelters.perform(get("/api/v1/shelters/available").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].contactNumber").doesNotExist());
    }

    @Test
    void publicUserShelterReadOmitsContactNumber() throws Exception {
        authenticate("PUBLIC");

        shelters.perform(get("/api/v1/shelters/{id}", SHELTER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.contactNumber").doesNotExist());
    }

    @Test
    void staffShelterReadKeepsContactNumber() throws Exception {
        authenticate("OFFICER");

        shelters.perform(get("/api/v1/shelters/{id}", SHELTER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("School Hall"))
                .andExpect(jsonPath("$.data.contactNumber").value("0771234567"));

        shelters.perform(get("/api/v1/shelters"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].contactNumber").value("0771234567"));
    }

    @Test
    void anonymousDamageReportOmitsDescriptionFacilitiesAndCost() throws Exception {
        reports.perform(get("/api/v1/damage-reports/{id}", REPORT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.damageType").value("BRIDGE"))
                .andExpect(jsonPath("$.data.disasterEventId").value("55555555-5555-5555-5555-555555555555"))
                .andExpect(jsonPath("$.data.description").doesNotExist())
                .andExpect(jsonPath("$.data.affectedFacilities").doesNotExist())
                .andExpect(jsonPath("$.data.estimatedCost").doesNotExist());

        reports.perform(get("/api/v1/damage-reports"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].description").doesNotExist())
                .andExpect(jsonPath("$.data[0].estimatedCost").doesNotExist());

        reports.perform(get("/api/v1/damage-reports").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].description").doesNotExist())
                .andExpect(jsonPath("$.data.content[0].damageType").value("BRIDGE"));
    }

    @Test
    void staffDamageReportKeepsOperationalDetail() throws Exception {
        authenticate("ADMIN");

        reports.perform(get("/api/v1/damage-reports/{id}", REPORT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.description").value("Bridge approach washed out"))
                .andExpect(jsonPath("$.data.affectedFacilities").value("Main road and clinic"))
                .andExpect(jsonPath("$.data.estimatedCost").value(250000.0));
    }

    @Test
    void anonymousDonationReadOmitsDonorId() throws Exception {
        donations.perform(get("/api/v1/donations/{id}", DONATION_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(DONATION_ID.toString()))
                .andExpect(jsonPath("$.data.type").value("GOODS"))
                .andExpect(jsonPath("$.data.status").value("VERIFIED"))
                .andExpect(jsonPath("$.data.donorId").doesNotExist());

        donations.perform(get("/api/v1/donations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].type").value("GOODS"))
                .andExpect(jsonPath("$.data[0].donorId").doesNotExist());

        donations.perform(get("/api/v1/donations").param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].type").value("GOODS"))
                .andExpect(jsonPath("$.data.content[0].donorId").doesNotExist())
                .andExpect(jsonPath("$.data.page").value(0));
    }

    @Test
    void staffDonationReadKeepsDonorId() throws Exception {
        authenticate("OFFICER");

        donations.perform(get("/api/v1/donations/{id}", DONATION_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.donorId").value(DONOR_ID))
                .andExpect(jsonPath("$.data.status").value("VERIFIED"));
    }

    private static void authenticate(String role) {
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new UsernamePasswordAuthenticationToken(
                "user@drras.dev",
                "n/a",
                List.of(new SimpleGrantedAuthority("ROLE_" + role))));
        SecurityContextHolder.setContext(context);
    }

    private static ShelterDTO shelter() {
        ShelterDTO dto = new ShelterDTO();
        dto.setId(SHELTER_ID.toString());
        dto.setName("School Hall");
        dto.setCapacity(100);
        dto.setCurrentOccupancy(20);
        dto.setAvailableCapacity(80);
        dto.setContactNumber("0771234567");
        dto.setFacilities("Water");
        dto.setStatus(ShelterStatus.OPEN);
        dto.setLocationId("66666666-6666-6666-6666-666666666666");
        return dto;
    }

    private static DamageReportDTO report() {
        DamageReportDTO dto = new DamageReportDTO();
        dto.setId(REPORT_ID.toString());
        dto.setDamageType(DamageType.BRIDGE);
        dto.setDescription("Bridge approach washed out");
        dto.setAffectedFacilities("Main road and clinic");
        dto.setEstimatedCost(250000.0);
        dto.setDisasterEventId("55555555-5555-5555-5555-555555555555");
        return dto;
    }

    private static DonationDTO donation() {
        DonationDTO dto = new DonationDTO();
        dto.setId(DONATION_ID.toString());
        dto.setType(DonationType.GOODS);
        dto.setStatus(DonationStatus.VERIFIED);
        dto.setDonorId(DONOR_ID);
        return dto;
    }
}
