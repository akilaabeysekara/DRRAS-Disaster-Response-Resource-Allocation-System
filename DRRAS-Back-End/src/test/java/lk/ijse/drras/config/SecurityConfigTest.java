package lk.ijse.drras.config;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lk.ijse.drras.dto.user.LoginDTO;
import lk.ijse.drras.dto.user.RegisterRequestDTO;
import lk.ijse.drras.dto.user.UserDTO;
import lk.ijse.drras.enums.UserRole;
import lk.ijse.drras.security.filter.AuthRateLimitFilter;
import lk.ijse.drras.security.filter.JwtAuthFilter;
import lk.ijse.drras.security.handler.CustomAccessDeniedHandler;
import lk.ijse.drras.security.handler.CustomAuthenticationEntryPoint;
import lk.ijse.drras.repository.user.UserRepository;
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
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import jakarta.servlet.Filter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest
@Import({SecurityConfig.class, CorsConfig.class, JwtUtil.class,
        CustomAuthenticationEntryPoint.class, CustomAccessDeniedHandler.class})
@TestPropertySource(properties = {
        "jwt.secretKey=" + SecurityConfigTest.TEST_SECRET,
        "jwt.expiration=3600000",
        "drras.cors.allowed-origins=http://localhost:5173",
        "drras.rate-limit.login-per-minute=1000",
        "drras.rate-limit.register-per-minute=1000",
        "drras.rate-limit.victim-requests-per-minute=1000",
        "drras.rate-limit.weather-per-minute=1000",
        "drras.rate-limit.forgot-password-per-minute=1000",
        "drras.rate-limit.reset-password-per-minute=1000",
        "drras.rate-limit.assistant-per-minute=1000",
        "drras.rate-limit.assistant-narration-per-minute=1000"
})
class SecurityConfigTest {

    static final String TEST_SECRET = "test-only-jwt-secret-for-drras-security-tests-0123456789";

    @Autowired private MockMvc mockMvc;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private SecurityFilterChain securityFilterChain;
    @Autowired private FilterRegistrationBean<AuthRateLimitFilter> authRateLimitFilterRegistration;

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


    // ---------------------------------------------------------------
    // Access matrix: every endpoint with the minimum access it needs
    // ---------------------------------------------------------------

    enum Access { EVERYONE, AUTHENTICATED, STAFF, ADMIN, DENIED }

    enum Caller { ANONYMOUS, PUBLIC, OFFICER, ADMIN }

    record Endpoint(HttpMethod method, String path, Access access) {}

    static List<Endpoint> endpoints() {
        List<Endpoint> list = new ArrayList<>();

        crud(list, "/api/v1/alerts",           Access.EVERYONE, Access.STAFF, Access.STAFF);
        crud(list, "/api/v1/disaster-events",  Access.EVERYONE, Access.STAFF, Access.STAFF);
        crud(list, "/api/v1/disaster-zones",   Access.EVERYONE, Access.STAFF, Access.STAFF);
        crud(list, "/api/v1/shelters",         Access.EVERYONE, Access.STAFF, Access.STAFF);
        crud(list, "/api/v1/damage-reports",   Access.EVERYONE, Access.STAFF, Access.STAFF);
        crud(list, "/api/v1/weather-data",     Access.EVERYONE, Access.STAFF, Access.STAFF);
        crud(list, "/api/v1/donations",        Access.STAFF, Access.STAFF, Access.STAFF);
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/donations/ID001/receipt", Access.AUTHENTICATED));
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/donors/me", Access.AUTHENTICATED));
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/donation-payments/accepted-cards", Access.EVERYONE));
        list.add(new Endpoint(HttpMethod.POST, "/api/v1/donation-payments/card", Access.AUTHENTICATED));
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/donation-payments/card/ORDER1", Access.AUTHENTICATED));
        list.add(new Endpoint(HttpMethod.POST, "/api/v1/donation-payments/payhere/notify", Access.EVERYONE));
        crud(list, "/api/v1/donors",           Access.STAFF, Access.AUTHENTICATED, Access.STAFF);
        crud(list, "/api/v1/victim-requests",  Access.STAFF, Access.EVERYONE, Access.STAFF);
        crud(list, "/api/v1/donation-payments", Access.STAFF, Access.ADMIN, Access.ADMIN);
        crud(list, "/api/v1/users",            Access.ADMIN, Access.ADMIN, Access.ADMIN);

        for (String staffOnly : List.of(
                "/api/v1/aid-distributions", "/api/v1/aid-packages", "/api/v1/aid-package-items",
                "/api/v1/donation-items", "/api/v1/geo-locations", "/api/v1/inventory",
                "/api/v1/rescue-missions", "/api/v1/rescue-teams", "/api/v1/rescue-updates",
                "/api/v1/resources", "/api/v1/shelter-residents", "/api/v1/team-package-assignments",
                "/api/v1/people", "/api/v1/households")) {
            crud(list, staffOnly, Access.STAFF, Access.STAFF, Access.STAFF);
        }

        list.add(new Endpoint(HttpMethod.GET, "/api/v1/victim-requests/open", Access.STAFF));
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/victim-requests/located", Access.STAFF));
        list.add(new Endpoint(HttpMethod.POST, "/api/v1/victim-requests/emergency", Access.STAFF));
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/victim-requests/ID001/events", Access.STAFF));
        list.add(new Endpoint(HttpMethod.POST, "/api/v1/victim-requests/ID001/people", Access.STAFF));
        list.add(new Endpoint(HttpMethod.POST, "/api/v1/victim-requests/ID001/link-person", Access.STAFF));
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/people/possible-matches", Access.STAFF));
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/reports/disasters/ID001", Access.STAFF));
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/aid-distributions/ID001/lines", Access.STAFF));
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/aid-distributions/ID001/events", Access.STAFF));
        list.add(new Endpoint(HttpMethod.POST, "/api/v1/aid-distributions/ID001/dispatch", Access.STAFF));
        list.add(new Endpoint(HttpMethod.POST, "/api/v1/aid-distributions/ID001/deliver", Access.STAFF));
        list.add(new Endpoint(HttpMethod.POST, "/api/v1/aid-distributions/ID001/confirm", Access.STAFF));
        list.add(new Endpoint(HttpMethod.POST, "/api/v1/aid-distributions/ID001/cancel", Access.STAFF));
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/people/ID001/residencies/history", Access.STAFF));

        list.add(new Endpoint(HttpMethod.GET, "/api/v1/alerts/active", Access.EVERYONE));
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/disaster-events/ID001/events", Access.EVERYONE));
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/disaster-zones/high-risk", Access.EVERYONE));
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/disaster-events/active", Access.EVERYONE));
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/disaster-zones/active", Access.EVERYONE));

        list.add(new Endpoint(HttpMethod.GET, "/api/v1/geo-map/victims", Access.STAFF));
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/geo-map/zones", Access.EVERYONE));
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/geo-map/disasters", Access.EVERYONE));
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/geo-map/shelters", Access.EVERYONE));
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/geo-map/inventory", Access.STAFF));
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/geo-map/weather", Access.EVERYONE));
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/geo-map/locations", Access.STAFF));
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/disaster-zones/ID001/risk-history", Access.STAFF));
        list.add(new Endpoint(HttpMethod.POST, "/api/v1/disaster-zones/ID001/risk-overrides", Access.STAFF));
        list.add(new Endpoint(HttpMethod.POST, "/api/v1/disaster-zones/ID001/risk-recalculations", Access.STAFF));
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/inventory/nearby", Access.STAFF));
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/inventory/low-stock", Access.STAFF));
        list.add(new Endpoint(HttpMethod.POST, "/api/v1/inventory/ID001/receipts", Access.STAFF));
        list.add(new Endpoint(HttpMethod.POST, "/api/v1/inventory/transfers", Access.STAFF));
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/inventory/transfers/ID001", Access.STAFF));
        list.add(new Endpoint(HttpMethod.POST, "/api/v1/inventory/ID001/adjustments", Access.STAFF));
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/inventory/ID001/reconciliation", Access.STAFF));
        list.add(new Endpoint(HttpMethod.POST, "/api/v1/inventory/reservations/ID001/returns", Access.STAFF));

        list.add(new Endpoint(HttpMethod.POST, "/api/v1/auth/login", Access.EVERYONE));
        list.add(new Endpoint(HttpMethod.POST, "/api/v1/auth/register", Access.EVERYONE));
        list.add(new Endpoint(HttpMethod.POST, "/api/v1/auth/forgot-password", Access.EVERYONE));
        list.add(new Endpoint(HttpMethod.POST, "/api/v1/auth/reset-password", Access.EVERYONE));
        list.add(new Endpoint(HttpMethod.POST, "/api/v1/weather-data/current", Access.EVERYONE));
        list.add(new Endpoint(HttpMethod.POST, "/api/v1/auth/logout", Access.AUTHENTICATED));
        list.add(new Endpoint(HttpMethod.POST, "/api/v1/ai/chat", Access.EVERYONE));
        list.add(new Endpoint(HttpMethod.POST, "/api/v1/chat/message", Access.EVERYONE));
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/decision-support/risks", Access.STAFF));
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/decision-support/priorities", Access.STAFF));
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/decision-support/shortages", Access.STAFF));
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/decision-support/allocations", Access.STAFF));
        list.add(new Endpoint(HttpMethod.POST, "/api/v1/decision-support/assist", Access.AUTHENTICATED));

        list.add(new Endpoint(HttpMethod.GET, "/actuator/health", Access.EVERYONE));
        list.add(new Endpoint(HttpMethod.GET, "/actuator/health/liveness", Access.EVERYONE));
        list.add(new Endpoint(HttpMethod.GET, "/actuator/health/readiness", Access.EVERYONE));
        list.add(new Endpoint(HttpMethod.GET, "/actuator/health/db", Access.DENIED));
        list.add(new Endpoint(HttpMethod.POST, "/actuator/health", Access.DENIED));
        list.add(new Endpoint(HttpMethod.GET, "/actuator/env", Access.DENIED));
        list.add(new Endpoint(HttpMethod.GET, "/actuator/info", Access.DENIED));
        list.add(new Endpoint(HttpMethod.GET, "/actuator/beans", Access.DENIED));
        list.add(new Endpoint(HttpMethod.GET, "/actuator/mappings", Access.DENIED));

        //Not covered by any rule -> denyAll fallback
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/auth/login", Access.DENIED));
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/ai/chat", Access.DENIED));
        list.add(new Endpoint(HttpMethod.PATCH, "/api/v1/shelters/SHL001", Access.DENIED));
        list.add(new Endpoint(HttpMethod.GET, "/api/v1/unknown-resource", Access.DENIED));
        list.add(new Endpoint(HttpMethod.GET, "/", Access.DENIED));

        return list;
    }

    private static void crud(List<Endpoint> list, String base, Access read, Access create, Access update) {
        list.add(new Endpoint(HttpMethod.GET, base, read));
        list.add(new Endpoint(HttpMethod.GET, base + "/ID001", read));
        list.add(new Endpoint(HttpMethod.POST, base, create));
        list.add(new Endpoint(HttpMethod.PUT, base + "/ID001", update));
        list.add(new Endpoint(HttpMethod.DELETE, base + "/ID001", Access.ADMIN));
    }

    static Stream<Arguments> accessCases() {
        return endpoints().stream().flatMap(endpoint -> Stream.of(Caller.values())
                .map(caller -> Arguments.of(endpoint.method(), endpoint.path(), caller, expectedStatus(endpoint.access(), caller))));
    }

    //Expected: 401 / 403, or 0 meaning "passes security" (any status other than 401 and 403)
    private static int expectedStatus(Access access, Caller caller) {
        boolean signedIn = caller != Caller.ANONYMOUS;
        boolean allowed = switch (access) {
            case EVERYONE -> true;
            case AUTHENTICATED -> signedIn;
            case STAFF -> caller == Caller.OFFICER || caller == Caller.ADMIN;
            case ADMIN -> caller == Caller.ADMIN;
            case DENIED -> false;
        };
        if (allowed) return 0;
        return signedIn ? 403 : 401;
    }

    @Test
    void rateLimitRunsAfterJwtAndIsNotAServletFilter() {
        int jwt = indexOf(securityFilterChain.getFilters(), JwtAuthFilter.class);
        int limit = indexOf(securityFilterChain.getFilters(), AuthRateLimitFilter.class);

        assertThat(jwt).isGreaterThanOrEqualTo(0);
        assertThat(limit).isGreaterThan(jwt);
        assertThat(authRateLimitFilterRegistration.isEnabled()).isFalse();
    }

    private static int indexOf(Iterable<Filter> filters, Class<?> type) {
        int index = 0;
        for (Filter filter : filters) {
            if (type.isInstance(filter)) {
                return index;
            }
            index++;
        }
        return -1;
    }

    @Nested
    class AccessRules {

        @ParameterizedTest(name = "{2} {0} {1} -> {3}")
        @MethodSource("lk.ijse.drras.config.SecurityConfigTest#accessCases")
        void enforcesAccessMatrix(HttpMethod method, String path, Caller caller, int expected) throws Exception {

            MockHttpServletRequestBuilder request = request(method, path);
            if (method == HttpMethod.POST || method == HttpMethod.PUT) {
                request.contentType(MediaType.APPLICATION_JSON).content("{}");
            }
            if (caller != Caller.ANONYMOUS) {
                request.with(user("test-" + caller.name().toLowerCase()).roles(caller.name()));
            }

            int status = mockMvc.perform(request).andReturn().getResponse().getStatus();

            if (expected == 0) {
                assertThat(status).as("%s %s as %s should pass security", method, path, caller)
                        .isNotIn(401, 403);
            } else {
                assertThat(status).as("%s %s as %s", method, path, caller).isEqualTo(expected);
            }
        }
    }


    // ---------------------------------------------------------------
    // Real JWT tokens through JwtAuthFilter
    // ---------------------------------------------------------------

    @Nested
    class JwtAuthentication {

        @Test
        void validAdminTokenGrantsAdminAccess() throws Exception {
            givenUser("admin@drras.lk", "ADMIN", true);

            mockMvc.perform(get("/api/v1/users").header("Authorization", bearer(jwtUtil.generateToken("admin@drras.lk", "ADMIN"))))
                    .andExpect(status().isOk());
        }

        @Test
        void roleIsReadFromDatabaseNotFromTokenClaim() throws Exception {
            givenUser("citizen@drras.lk", "PUBLIC", true);

            mockMvc.perform(get("/api/v1/users").header("Authorization", bearer(jwtUtil.generateToken("citizen@drras.lk", "ADMIN"))))
                    .andExpect(status().isForbidden());
        }

        @Test
        void expiredTokenIsTreatedAsAnonymous() throws Exception {
            givenUser("officer@drras.lk", "OFFICER", true);
            String expired = Jwts.builder()
                    .setSubject("officer@drras.lk")
                    .setIssuedAt(new Date(System.currentTimeMillis() - 7_200_000))
                    .setExpiration(new Date(System.currentTimeMillis() - 3_600_000))
                    .signWith(Keys.hmacShaKeyFor(TEST_SECRET.getBytes(StandardCharsets.UTF_8)), SignatureAlgorithm.HS256)
                    .compact();

            mockMvc.perform(get("/api/v1/alerts").header("Authorization", bearer(expired)))
                    .andExpect(status().isOk());
            mockMvc.perform(get("/api/v1/rescue-teams").header("Authorization", bearer(expired)))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        void tokenSignedWithAnotherKeyIsRejected() throws Exception {
            givenUser("admin@drras.lk", "ADMIN", true);
            String forged = Jwts.builder()
                    .setSubject("admin@drras.lk")
                    .setExpiration(new Date(System.currentTimeMillis() + 3_600_000))
                    .signWith(Keys.hmacShaKeyFor("attacker-controlled-secret-key-0123456789abcdef".getBytes(StandardCharsets.UTF_8)), SignatureAlgorithm.HS256)
                    .compact();

            mockMvc.perform(get("/api/v1/users").header("Authorization", bearer(forged)))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        void malformedTokenDoesNotBreakPublicEndpoints() throws Exception {
            mockMvc.perform(get("/api/v1/alerts").header("Authorization", "Bearer not.a.jwt"))
                    .andExpect(status().isOk());
            mockMvc.perform(get("/api/v1/rescue-teams").header("Authorization", "Bearer not.a.jwt"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        void disabledUserTokenIsRejected() throws Exception {
            givenUser("disabled@drras.lk", "OFFICER", false);

            mockMvc.perform(get("/api/v1/rescue-teams").header("Authorization", bearer(jwtUtil.generateToken("disabled@drras.lk", "OFFICER"))))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        void revokedTokenVersionIsAnonymous() throws Exception {
            givenUser("officer@drras.lk", "OFFICER", true);
            lk.ijse.drras.entity.user.User account = new lk.ijse.drras.entity.user.User();
            account.setTokenVersion(2);
            when(userRepository.findByEmail("officer@drras.lk")).thenReturn(Optional.of(account));

            mockMvc.perform(get("/api/v1/rescue-teams")
                            .header("Authorization", bearer(jwtUtil.generateToken("officer@drras.lk", "OFFICER", 1))))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        void deletedUserTokenIsRejected() throws Exception {
            when(userDetailsService.loadUserByUsername("deleted@drras.lk")).thenThrow(new UsernameNotFoundException("User not found"));

            mockMvc.perform(get("/api/v1/rescue-teams").header("Authorization", bearer(jwtUtil.generateToken("deleted@drras.lk", "OFFICER"))))
                    .andExpect(status().isUnauthorized());
        }

        private void givenUser(String email, String role, boolean enabled) {
            when(userDetailsService.loadUserByUsername(email)).thenReturn(
                    User.withUsername(email).password("hashed").roles(role).disabled(!enabled).build());
        }

        private String bearer(String token) {
            return "Bearer " + token;
        }
    }


    // ---------------------------------------------------------------
    // CORS
    // ---------------------------------------------------------------

    @Nested
    class Cors {

        @Test
        void preflightFromReactDevServerToProtectedEndpointIsAllowed() throws Exception {
            mockMvc.perform(options("/api/v1/rescue-teams")
                            .header("Origin", "http://localhost:5173")
                            .header("Access-Control-Request-Method", "GET")
                            .header("Access-Control-Request-Headers", "authorization,content-type"))
                    .andExpect(status().isOk())
                    .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"))
                    .andExpect(header().doesNotExist("Access-Control-Allow-Credentials"));
        }

        @Test
        void preflightFromUnknownOriginIsRejected() throws Exception {
            mockMvc.perform(options("/api/v1/alerts")
                            .header("Origin", "http://evil.example.com")
                            .header("Access-Control-Request-Method", "GET"))
                    .andExpect(status().isForbidden())
                    .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
        }

        @Test
        void responsesCarryBrowserIsolationHeaders() throws Exception {
            mockMvc.perform(get("/api/v1/alerts"))
                    .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                    .andExpect(header().string("X-Frame-Options", "DENY"))
                    .andExpect(header().string("Referrer-Policy", "no-referrer"))
                    .andExpect(header().string("Content-Security-Policy",
                            "default-src 'none'; frame-ancestors 'none'; base-uri 'none'"))
                    .andExpect(header().string("Permissions-Policy", "camera=(), microphone=(), geolocation=()"));
        }

        @Test
        void simpleRequestFromReactDevServerGetsCorsHeader() throws Exception {
            mockMvc.perform(get("/api/v1/alerts").header("Origin", "http://localhost:5173"))
                    .andExpect(status().isOk())
                    .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
        }
    }


    // ---------------------------------------------------------------
    // Login endpoint
    // ---------------------------------------------------------------

    @Nested
    class Login {

        @Test
        void successfulLoginOmitsPassword() throws Exception {
            LoginDTO response = new LoginDTO();
            response.setToken("test-token");
            response.setUsername("dev_admin");
            response.setRole("ADMIN");
            response.setPassword("submitted-secret");
            when(authService.login(any(LoginDTO.class))).thenReturn(response);

            mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"email\":\"admin@drras.dev\",\"password\":\"submitted-secret\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.token").exists())
                    .andExpect(jsonPath("$.data.username").value("dev_admin"))
                    .andExpect(jsonPath("$.data.role").value("ADMIN"))
                    .andExpect(jsonPath("$.data.password").doesNotExist());

            ArgumentCaptor<LoginDTO> captor = ArgumentCaptor.forClass(LoginDTO.class);
            verify(authService).login(captor.capture());
            assertThat(captor.getValue().getEmail()).isEqualTo("admin@drras.dev");
            assertThat(captor.getValue().getPassword()).isNotBlank();
        }
    }


    // ---------------------------------------------------------------
    // Registration endpoint
    // ---------------------------------------------------------------

    @Nested
    class Registration {

        @Test
        void anonymousUserCanRegisterAndRoleFieldIsIgnored() throws Exception {
            UserDTO created = new UserDTO();
            created.setId("USR010");
            created.setRole(UserRole.PUBLIC);
            created.setPassword("submitted-secret");
            when(authService.register(any(RegisterRequestDTO.class))).thenReturn(created);

            mockMvc.perform(post("/api/v1/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"username":"nimal_p","email":"nimal@example.com","password":"secret1234567",
                                     "phone":"0771234567","role":"ADMIN"}
                                    """))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.status").value(201))
                    .andExpect(jsonPath("$.message").value("Registration successful"))
                    .andExpect(jsonPath("$.data.role").value("PUBLIC"))
                    .andExpect(jsonPath("$.data.password").doesNotExist());

            ArgumentCaptor<RegisterRequestDTO> captor = ArgumentCaptor.forClass(RegisterRequestDTO.class);
            verify(authService).register(captor.capture());
            assertThat(captor.getValue().getEmail()).isEqualTo("nimal@example.com");
            assertThat(captor.getValue().getPassword()).isEqualTo("secret1234567");
        }

        @Test
        void invalidRegistrationReturnsFieldErrors() throws Exception {
            mockMvc.perform(post("/api/v1/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"username\":\"x\",\"email\":\"bad\",\"password\":\"1\",\"phone\":\"12\"}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Validation failed"))
                    .andExpect(jsonPath("$.data.email").exists())
                    .andExpect(jsonPath("$.data.password").exists())
                    .andExpect(jsonPath("$.data.phone").exists());
        }
    }
}
