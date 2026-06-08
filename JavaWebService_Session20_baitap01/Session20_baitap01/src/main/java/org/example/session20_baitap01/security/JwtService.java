package org.example.session20_baitap01.security;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.example.session20_baitap01.model.entity.Employee;
import org.example.session20_baitap01.model.entity.Role;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class JwtService {
    private static final String SECRET_KEY = "3cfa76ef14937c1c0ea519f8fc574d1a4e9311634b8e1b01a7d1a1b1c1d1e1f1";
    private final long accessExpiration = 15 * 60 * 1000; // 15 phút
    private final long refreshExpiration = 7 * 24 * 60 * 60 * 1000; // 7 ngày

    private Key getSignInKey() {
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
    }

    public String generateAccessToken(Employee employee) {
        Map<String, Object> extraClaims = new HashMap<>();
        String roles = employee.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.joining(","));
        extraClaims.put("roles", roles);

        return buildToken(extraClaims, employee.getUsername(), accessExpiration);
    }

    public String generateRefreshToken(Employee employee) {
        return buildToken(new HashMap<>(), employee.getUsername(), refreshExpiration);
    }

    private String buildToken(Map<String, Object> extraClaims, String username, long expiration) {
        return Jwts.builder()
                .setClaims(extraClaims)
                .setSubject(username)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = Jwts.parser()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claimsResolver.apply(claims);
    }

    public boolean isTokenExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }
}