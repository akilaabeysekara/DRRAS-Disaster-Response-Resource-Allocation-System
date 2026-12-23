package lk.ijse.drras.config;

import lk.ijse.drras.dto.donation.CardPaymentStatus;
import lk.ijse.drras.dto.user.LoginDTO;
import lk.ijse.drras.enums.donation.PaymentStatus;
import lk.ijse.drras.repository.user.UserRepository;
import lk.ijse.drras.security.handler.CustomAccessDeniedHandler;
import lk.ijse.drras.security.handler.CustomAuthenticationEntryPoint;
import lk.ijse.drras.security.jwt.JwtUtil;
import lk.ijse.drras.service.assistant.AIChatService;
import lk.ijse.drras.service.assistant.DecisionSupportService;
import lk.ijse.drras.service.assistant.OpenAIService;
import lk.ijse.drras.service.disaster.AlertService;
import lk.ijse.drras.service.disaster.DamageReportService;
import lk.ijse.drras.service.disaster.DisasterEventService;
import lk.ijse.drras.service.disaster.DisasterReportService;
import lk.ijse.drras.service.disaster.DisasterZoneService;
import lk.ijse.drras.service.distribution.AidDistributionService;
import lk.ijse.drras.service.distribution.AidPackageItemService;
import lk.ijse.drras.service.distribution.AidPackageService;
import lk.ijse.drras.service.donation.DonationItemService;
import lk.ijse.drras.service.donation.DonationPaymentService;
import lk.ijse.drras.service.donation.DonationReceiptService;
import lk.ijse.drras.service.donation.DonationService;
import lk.ijse.drras.service.donation.DonorService;
import lk.ijse.drras.service.geo.GeoLocationService;
import lk.ijse.drras.service.geo.GeoMapService;
import lk.ijse.drras.service.inventory.InventoryService;
import lk.ijse.drras.service.inventory.InventoryStockService;
import lk.ijse.drras.service.person.HouseholdService;
import lk.ijse.drras.service.person.PersonService;
import lk.ijse.drras.service.rescue.RescueMissionService;
import lk.ijse.drras.service.rescue.RescueTeamService;
import lk.ijse.drras.service.rescue.RescueUpdateService;
import lk.ijse.drras.service.rescue.TeamPackageAssignmentService;
import lk.ijse.drras.service.resource.ResourceService;
import lk.ijse.drras.service.shelter.ShelterResidentService;
import lk.ijse.drras.service.shelter.ShelterService;
import lk.ijse.drras.service.user.AuthService;
import lk.ijse.drras.service.user.PasswordResetService;
import lk.ijse.drras.service.user.UserService;
import lk.ijse.drras.service.victim.VictimRequestService;
import lk.ijse.drras.service.weather.WeatherDataService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest
@Import({SecurityConfig.class, CorsConfig.class, JwtUtil.class,
        CustomAuthenticationEntryPoint.class, CustomAccessDeniedHandler.class})
@TestPropertySource(properties = {
        "jwt.secretKey=" + CorsFrontendOriginsTest.TEST_SECRET,
        "jwt.expiration=3600000",
        "drras.cors.allowed-origins=https://drras-frontend.vercel.app,https://drras.akilaabeysekara.com",
        "drras.rate-limit.login-per-minute=1000",
        "drras.rate-limit.register-per-minute=1000",
        "drras.rate-limit.victim-requests-per-minute=1000",
        "drras.rate-limit.weather-per-minute=1000",
        "drras.rate-limit.forgot-password-per-minute=1000",
        "drras.rate-limit.reset-password-per-minute=1000",
        "drras.rate-limit.assistant-per-minute=1000",
        "drras.rate-limit.assistant-narration-per-minute=1000"
})
class CorsFrontendOriginsTest {

    static final String TEST_SECRET = "test-only-jwt-secret-for-drras-security-tests-0123456789";
    private static final String VERCEL = "https://drras-frontend.vercel.app";
    private static final String CUSTOM = "https://drras.akilaabeysekara.com";

    @Autowired private MockMvc mockMvc;
    @Autowired private JwtUtil jwtUtil;

    @MockBean private UserDetailsService userDetailsService;
    @MockBean private UserRepository userRepository;
    @MockBean private AIChatService aiChatService;
    @MockBean private AidDistributionService aidDistributionService;
    @MockBean private AidPackageItemService aidPackageItemService;
    @MockBean private AidPackageService aidPackageService;
    @MockBean private AlertService alertService;
    @MockBean private AuthService authService;
    @MockBean private PasswordResetService passwordResetService;
    @MockBean private DamageReportService damageReportService;
    @MockBean private DecisionSupportService decisionSupportService;
    @MockBean private DisasterReportService disasterReportService;
    @MockBean private DisasterEventService disasterEventService;
    @MockBean private DisasterZoneService disasterZoneService;
    @MockBean private DonationItemService donationItemService;
    @MockBean private DonationPaymentService donationPaymentService;
    @MockBean private DonationReceiptService donationReceiptService;
    @MockBean private DonationService donationService;
    @MockBean private DonorService donorService;
    @MockBean private GeoLocationService geoLocationService;
    @MockBean private GeoMapService geoMapService;
    @MockBean private HouseholdService householdService;
    @MockBean private InventoryService inventoryService;
    @MockBean private InventoryStockService inventoryStockService;
    @MockBean private OpenAIService openAIService;
    @MockBean private PersonService personService;
    @MockBean private RescueMissionService rescueMissionService;
    @MockBean private RescueTeamService rescueTeamService;
    @MockBean private RescueUpdateService rescueUpdateService;
    @MockBean private ResourceService resourceService;
    @MockBean private ShelterResidentService shelterResidentService;
    @MockBean private ShelterService shelterService;
    @MockBean private TeamPackageAssignmentService teamPackageAssignmentService;
    @MockBean private UserService userService;
    @MockBean private VictimRequestService victimRequestService;
    @MockBean private WeatherDataService weatherDataService;

    @ParameterizedTest
    @ValueSource(strings = {VERCEL, CUSTOM})
    void preflightFromEitherFrontendOriginIsAllowed(String origin) throws Exception {
        mockMvc.perform(options("/api/v1/auth/login")
                        .header("Origin", origin)
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "authorization,content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", origin))
                .andExpect(header().doesNotExist("Access-Control-Allow-Credentials"));
    }

    @ParameterizedTest
    @ValueSource(strings = {VERCEL, CUSTOM})
    void paymentCheckoutPreflightFromEitherFrontendOriginIsAllowed(String origin) throws Exception {
        mockMvc.perform(options("/api/v1/donation-payments/card")
                        .header("Origin", origin)
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "authorization,content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", origin))
                .andExpect(header().string("Access-Control-Allow-Headers", "authorization, content-type"))
                .andExpect(header().doesNotExist("Access-Control-Allow-Credentials"));
    }

    @ParameterizedTest
    @ValueSource(strings = {VERCEL, CUSTOM})
    void authenticatedPaymentStatusFromEitherFrontendOriginIsAllowed(String origin) throws Exception {
        givenUser("donor@drras.lk", "PUBLIC");
        CardPaymentStatus status = new CardPaymentStatus();
        status.setOrderId("DRRASORDER1");
        status.setPaymentStatus(PaymentStatus.PENDING);
        when(donationPaymentService.cardPaymentStatus("DRRASORDER1")).thenReturn(status);

        mockMvc.perform(get("/api/v1/donation-payments/card/DRRASORDER1")
                        .header("Origin", origin)
                        .header("Authorization", "Bearer " + jwtUtil.generateToken("donor@drras.lk", "PUBLIC")))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", origin));
    }

    @Test
    void payHereNotificationIsNotABrowserCorsRequest() throws Exception {
        mockMvc.perform(post("/api/v1/donation-payments/payhere/notify")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("merchant_id", "1211149")
                        .param("order_id", "DRRASORDER1"))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    @ParameterizedTest
    @ValueSource(strings = {VERCEL, CUSTOM})
    void publicGetFromEitherFrontendOriginGetsCorsHeader(String origin) throws Exception {
        mockMvc.perform(get("/api/v1/alerts").header("Origin", origin))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", origin))
                .andExpect(header().doesNotExist("Access-Control-Allow-Credentials"));
    }

    @ParameterizedTest
    @ValueSource(strings = {VERCEL, CUSTOM})
    void loginFromEitherFrontendOriginGetsCorsHeader(String origin) throws Exception {
        LoginDTO response = new LoginDTO();
        response.setToken("test-token");
        response.setUsername("dev_admin");
        response.setRole("ADMIN");
        when(authService.login(any(LoginDTO.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/auth/login")
                        .header("Origin", origin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@drras.dev\",\"password\":\"submitted-secret\"}"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", origin));
    }

    @ParameterizedTest
    @ValueSource(strings = {VERCEL, CUSTOM})
    void authenticatedOfficerRequestFromEitherFrontendOriginIsAllowed(String origin) throws Exception {
        givenUser("officer@drras.lk", "OFFICER");

        mockMvc.perform(get("/api/v1/rescue-teams")
                        .header("Origin", origin)
                        .header("Authorization", "Bearer " + jwtUtil.generateToken("officer@drras.lk", "OFFICER")))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", origin));
    }

    @ParameterizedTest
    @ValueSource(strings = {VERCEL, CUSTOM})
    void logoutFromEitherFrontendOriginKeepsAuthorizationRules(String origin) throws Exception {
        givenUser("officer@drras.lk", "OFFICER");

        mockMvc.perform(post("/api/v1/auth/logout")
                        .header("Origin", origin)
                        .header("Authorization", "Bearer " + jwtUtil.generateToken("officer@drras.lk", "OFFICER")))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", origin));
    }

    @ParameterizedTest
    @ValueSource(strings = {VERCEL, CUSTOM})
    void publicCallerCannotReachAdminUsersFromEitherFrontendOrigin(String origin) throws Exception {
        givenUser("public@drras.lk", "PUBLIC");

        mockMvc.perform(get("/api/v1/users")
                        .header("Origin", origin)
                        .header("Authorization", "Bearer " + jwtUtil.generateToken("public@drras.lk", "PUBLIC")))
                .andExpect(status().isForbidden())
                .andExpect(header().string("Access-Control-Allow-Origin", origin));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "https://evil.example",
            "https://drras-frontend.vercel.app.evil.example",
            "http://drras.akilaabeysekara.com",
            "https://akilaabeysekara.com.evil.example"
    })
    void unknownOrMismatchedOriginsAreRejected(String origin) throws Exception {
        mockMvc.perform(options("/api/v1/donation-payments/card")
                        .header("Origin", origin)
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "authorization,content-type"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    private void givenUser(String email, String role) {
        when(userDetailsService.loadUserByUsername(email)).thenReturn(
                User.withUsername(email).password("hashed").roles(role).build());
    }
}
