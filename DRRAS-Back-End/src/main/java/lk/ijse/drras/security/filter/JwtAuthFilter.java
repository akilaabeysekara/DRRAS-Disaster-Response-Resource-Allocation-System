package lk.ijse.drras.security.filter;

import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lk.ijse.drras.security.jwt.JwtUtil;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

/**
 * Authenticates requests that carry a valid Bearer token.
 * An invalid, expired, or revoked token never fails the request here: the request continues
 * as anonymous, so public endpoints still work and protected ones return 401 from the entry point.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        final String authHeader=request.getHeader("Authorization");

        if(authHeader==null || !authHeader.startsWith("Bearer ")
                || SecurityContextHolder.getContext().getAuthentication()!=null){
            filterChain.doFilter(request,response);
            return;
        }

        Optional<Claims> claims=jwtUtil.parseValidClaims(authHeader.substring(7));

        if(claims.isEmpty()){
            log.debug("Ignoring invalid or expired JWT for {}", request.getRequestURI());
            filterChain.doFilter(request,response);
            return;
        }

        try{
            UserDetails userDetails=userDetailsService.loadUserByUsername(claims.get().getSubject());

            if(userDetails.isEnabled()){

                UsernamePasswordAuthenticationToken authenticationToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );

                authenticationToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                SecurityContextHolder.getContext().setAuthentication(authenticationToken);
            }
        }catch(UsernameNotFoundException e){
            log.debug("JWT subject no longer exists");
        }

        filterChain.doFilter(request,response);
    }
}
