package com.example.URL_Shortener_Service.with.Analytics.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Collection;
import java.util.Date;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class JwtProvider {

    private final SecretKey key = Keys.hmacShaKeyFor(JwtConstant.SECRET_KEY.getBytes());
    private static final long ACCESS_TOKEN_EXPIRATION = 86400000; // 24 hours
    private static final long REFRESH_TOKEN_EXPIRATION = 604800000; // 7 days


    public String generateToken(Authentication auth) {
        return generateToken(auth, ACCESS_TOKEN_EXPIRATION);
    }


    public String generateRefreshToken(Authentication auth) {
        return generateToken(auth, REFRESH_TOKEN_EXPIRATION);
    }


    private String generateToken(Authentication auth, long expirationTime) {
        Collection<? extends GrantedAuthority> authorities = auth.getAuthorities();
        String roles = populateAuthorities(authorities);

        return Jwts.builder()
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationTime))
                .claim("email", auth.getName())
                .claim("role", roles)
                .signWith(key)
                .compact();
    }

    public String getEmailFromJwtToken(String jwt) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(jwt)
                    .getBody();

            return (String) claims.get("email");
        } catch (Exception e) {
            System.out.println(" Error parsing JWT email: " + e.getMessage());
            throw e;
        }
    }


    public String getRoleFromJwtToken(String jwt) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(jwt)
                    .getBody();

            return (String) claims.get("role");
        } catch (Exception e) {
            System.out.println(" Error parsing JWT role: " + e.getMessage());
            throw e;
        }
    }

    /**
     */
    public boolean isTokenExpired(String jwt) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(jwt)
                    .getBody();

            Date expiration = claims.getExpiration();
            return expiration.before(new Date());
        } catch (Exception e) {
            System.out.println(" Error checking expiration: " + e.getMessage());
            throw e;
        }
    }

    public String populateAuthorities(Collection<? extends GrantedAuthority> authorities) {
        Set<String> roles = authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
        return String.join(",", roles);
    }
}
