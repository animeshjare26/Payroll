package com.animesh.JobPortal.security.jwt;


import com.animesh.JobPortal.config.JwtConfig;
import com.animesh.JobPortal.enums.TokenType;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

@Component
@Slf4j
public class JwtUtils {

    private final JwtConfig jwtConfig;
    private SecretKey accessKey;
    private SecretKey refreshKey;


    public JwtUtils(JwtConfig jwtConfig) {
        this.jwtConfig = jwtConfig;
    }

    // Create SecretKey instances after config is bound
    @PostConstruct
    public void init() {
        this.accessKey = getKey(jwtConfig.getAccess().getSecret());
        this.refreshKey = getKey(jwtConfig.getRefresh().getSecret());
    }

    public String generateAccessToken(String email ){

        JwtConfig.TokenConfig cfg = jwtConfig.getAccess();

        return Jwts
                .builder()
                .subject(email)
                .issuedAt(new Date())
                .expiration(new Date(new Date().getTime() + cfg.getExpiration() * 60 * 1000))
                .signWith(accessKey, Jwts.SIG.HS256)
                .compact();
    }

    public String generateRefreshToken(String email){

        JwtConfig.TokenConfig cfg = jwtConfig.getRefresh();

        return Jwts
                .builder()
                .subject(email)
                .issuedAt(new Date())
                .expiration(new Date(new Date().getTime() + cfg.getExpiration() * 60 * 1000))
                .signWith(refreshKey, Jwts.SIG.HS256)
                .compact();
    }



    public boolean validateAccessToken(String token) {
        return validateToken(token, accessKey);
    }

    public boolean validateRefreshToken(String token) {
        return validateToken(token, refreshKey);
    }

    private boolean validateToken(String token, SecretKey key) {
        try {
            parseClaims(token, key);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("Invalid JWT: {}", e.getMessage());
            return false;
        }
    }


    // Extract subject (email) from access token
    public String extractEmailFromAccessToken(String token) {
        return extractClaimFromAccessToken(token, Claims::getSubject);
    }

    // Extract subject (email) from refresh token
    public String extractEmailFromRefreshToken(String token) {
        return extractClaimFromRefreshToken(token, Claims::getSubject);
    }

    private <T> T extractClaimFromAccessToken(String token, Function<Claims, T> resolver) {
        Claims claims = parseClaims(token, accessKey);
        return resolver.apply(claims);
    }

    private <T> T extractClaimFromRefreshToken(String token, Function<Claims, T> resolver) {
        Claims claims = parseClaims(token, refreshKey);
        return resolver.apply(claims);
    }

    // Generic helper that parses claims using the provided key
    private Claims parseClaims(String token, SecretKey key) throws JwtException {
        // If token is invalid or expired, this will throw a JwtException (e.g., ExpiredJwtException)
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }


    public SecretKey getKey(String secretKey){
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretKey));
    }

    // Returns how many milliseconds are left before the ACCESS token expires
    public long getAccessTokenExpiryInMillis(String token) {
        Claims claims = parseClaims(token, accessKey);
        Date expiration = claims.getExpiration();
        return expiration.getTime() - System.currentTimeMillis();
    }

    // Returns how many milliseconds are left before the REFRESH token expires
    public long getRefreshTokenExpiryInMillis(String token) {
        Claims claims = parseClaims(token, refreshKey);
        Date expiration = claims.getExpiration();
        return expiration.getTime() - System.currentTimeMillis();
    }


}
