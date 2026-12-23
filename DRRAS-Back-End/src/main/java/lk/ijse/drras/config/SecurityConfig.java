package lk.ijse.drras.config;

import lk.ijse.drras.security.filter.AuthRateLimitFilter;
import lk.ijse.drras.security.filter.JwtAuthFilter;
import lk.ijse.drras.security.handler.CustomAccessDeniedHandler;
import lk.ijse.drras.security.handler.CustomAuthenticationEntryPoint;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;

@Configuration
@RequiredArgsConstructor
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private static final String ADMIN = "ADMIN";
    private static final String OFFICER = "OFFICER";

    //Readable by anyone. Their DTOs must not contain personal data (names, phone numbers, home addresses).
    private static final String[] PUBLIC_READ_ENDPOINTS = {
            "/api/v1/alerts/**",
            "/api/v1/disaster-events/**",
            "/api/v1/disaster-zones/**",
            "/api/v1/shelters/**",
            "/api/v1/damage-reports/**",
            "/api/v1/weather-data/**"
    };

    //Operational data managed by ADMIN and OFFICER (DELETE is ADMIN-only, see rules below)
    private static final String[] STAFF_ENDPOINTS = {
            "/api/v1/aid-distributions/**",
            "/api/v1/aid-packages/**",
            "/api/v1/aid-package-items/**",
            "/api/v1/alerts/**",
            "/api/v1/damage-reports/**",
            "/api/v1/decision-support/**",
            "/api/v1/disaster-events/**",
            "/api/v1/disaster-zones/**",
            "/api/v1/donations/**",
            "/api/v1/donation-items/**",
            "/api/v1/donation-payments/**",
            "/api/v1/donors/**",
            "/api/v1/geo-locations/**",
            "/api/v1/geo-map/**",
            "/api/v1/households/**",
            "/api/v1/people/**",
            "/api/v1/reports/**",
            "/api/v1/inventory/**",
            "/api/v1/rescue-missions/**",
            "/api/v1/rescue-teams/**",
            "/api/v1/rescue-updates/**",
            "/api/v1/resources/**",
            "/api/v1/shelters/**",
            "/api/v1/shelter-residents/**",
            "/api/v1/team-package-assignments/**",
            "/api/v1/victim-requests/**",
            "/api/v1/weather-data/**"
    };

    private final JwtAuthFilter jwtAuthFilter;
    private final AuthRateLimitFilter authRateLimitFilter;
    private final CustomAuthenticationEntryPoint authenticationEntryPoint;
    private final CustomAccessDeniedHandler accessDeniedHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                //CSRF protects cookie-based sessions; this API is stateless and uses Bearer tokens
                .csrf(csrf -> csrf.disable())

                .cors(Customizer.withDefaults())

                //The API returns JSON. These headers keep a browser from sniffing, framing, or reusing that response.
                .headers(headers -> headers
                        .contentTypeOptions(Customizer.withDefaults())
                        .frameOptions(frame -> frame.deny())
                        .xssProtection(xss -> xss.disable())
                        .referrerPolicy(referrer -> referrer.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.NO_REFERRER))
                        .contentSecurityPolicy(csp -> csp.policyDirectives(
                                "default-src 'none'; frame-ancestors 'none'; base-uri 'none'"))
                        .permissionsPolicy(permissions -> permissions.policy(
                                "camera=(), microphone=(), geolocation=()"))
                )

                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )

                //Rules are evaluated top to bottom; the first match wins
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/error").permitAll()

                        //Health only. Component and other actuator paths stay on the denyAll fallback.
                        .requestMatchers(HttpMethod.GET,
                                "/actuator/health",
                                "/actuator/health/liveness",
                                "/actuator/health/readiness").permitAll()

                        //Anonymous access
                        .requestMatchers(HttpMethod.POST,
                                "/api/v1/auth/login",
                                "/api/v1/auth/register",
                                "/api/v1/auth/forgot-password",
                                "/api/v1/auth/reset-password",
                                "/api/v1/chat/message",
                                "/api/v1/ai/chat").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/disaster-zones/*/risk-history").hasAnyRole(ADMIN, OFFICER)
                        // Pins only: type, risk, shelter capacity, and weather. No names, phones, or street addresses.
                        .requestMatchers(HttpMethod.GET,
                                "/api/v1/geo-map/disasters",
                                "/api/v1/geo-map/zones",
                                "/api/v1/geo-map/shelters",
                                "/api/v1/geo-map/weather").permitAll()
                        .requestMatchers(HttpMethod.GET, PUBLIC_READ_ENDPOINTS).permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/victim-requests").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/weather-data/current").permitAll()

                        //A signed-in donor starts card checkout. PayHere notifies one public URL.
                        //The checksum authorizes that notification. No other payment route is public.
                        .requestMatchers(HttpMethod.POST, "/api/v1/donation-payments/payhere/notify").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/donation-payments/accepted-cards").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/donation-payments/card").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/v1/donation-payments/card/**").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/v1/donations/*/receipt").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/v1/donors/me").authenticated()

                        //ADMIN only
                        .requestMatchers("/api/v1/users/**").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/**").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.POST, "/api/v1/donation-payments/**").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.PUT, "/api/v1/donation-payments/**").hasRole(ADMIN)

                        //Any signed-in user
                        .requestMatchers(HttpMethod.POST,
                                "/api/v1/auth/logout",
                                "/api/v1/donors",
                                "/api/v1/decision-support/assist"
                        ).authenticated()

                        //ADMIN and OFFICER
                        .requestMatchers(HttpMethod.GET, STAFF_ENDPOINTS).hasAnyRole(ADMIN, OFFICER)
                        .requestMatchers(HttpMethod.POST, STAFF_ENDPOINTS).hasAnyRole(ADMIN, OFFICER)
                        .requestMatchers(HttpMethod.PUT, STAFF_ENDPOINTS).hasAnyRole(ADMIN, OFFICER)

                        //Anything not listed above is blocked
                        .anyRequest().denyAll()
                )

                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .addFilterBefore(
                        jwtAuthFilter,
                        UsernamePasswordAuthenticationFilter.class
                )
                //After JWT so an authenticated staff call is visible before the limit is applied.
                .addFilterAfter(authRateLimitFilter, JwtAuthFilter.class);

        return http.build();
    }

    /**
     * The limiter has to run inside the security chain, after the JWT filter.
     * A servlet-container registration would run first and could not see the staff authentication.
     */
    @Bean
    public FilterRegistrationBean<AuthRateLimitFilter> authRateLimitFilterRegistration(AuthRateLimitFilter filter) {
        FilterRegistrationBean<AuthRateLimitFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }
}
