package lk.ijse.drras.security.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.Optional;

@Component
public class JwtUtil {

    @Value("${jwt.secretKey}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    private Key key;

    //Fails at startup (WeakKeyException) if the secret is shorter than 32 bytes
    @PostConstruct
    public void init(){
        key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(String username, String role) {
        return buildToken(username, role, null);
    }

    public String generateToken(String username, String role, int tokenVersion) {
        return buildToken(username, role, tokenVersion);
    }

    private String buildToken(String username, String role, Integer tokenVersion) {
        JwtBuilder builder = Jwts.builder()
                .setSubject(username)
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration));
        if (tokenVersion != null) {
            builder.claim("tv", tokenVersion);
        }
        return builder.signWith(key, SignatureAlgorithm.HS256).compact();
    }

    //Returns the claims only if the signature is valid and the token has not expired
    public Optional<Claims> parseValidClaims(String token){
        try{
            return Optional.of(extractAllClaims(token));
        }catch(JwtException | IllegalArgumentException e){
            return Optional.empty();
        }
    }

    public String extractUsername(String token){
        return extractAllClaims(token).getSubject();
    }

    public String extractRole(String token){
        return extractAllClaims(token).get("role",String.class);
    }

    public boolean validateToken(String token){
        return parseValidClaims(token).isPresent();
    }

    private Claims extractAllClaims(String token){

        return Jwts.parserBuilder()
                .setSigningKey(key)
                .setAllowedClockSkewSeconds(30)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

}
