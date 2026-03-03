package com.prestano.prova.services;

import com.prestano.prova.dtos.UserDTO;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.function.Function;

@Service
public class JWTService {
    @Value("${jwt.secret.key}")
    private String secretKey;

    // Method which generates the JWT token
    public String generateToken(UserDTO user) {
        return Jwts.builder()
                .subject(user.email()) // The token will contain the user's email
                .claim("role", user.role().name()) // The token will claim the user's role

                /*
                 * Date in Java differs from JavaScript,
                 * because while in JS Date.now() returns the current timestamp,
                 * in Java the current timestamp is returned by System.currentTimeMillis().
                 */
                .issuedAt(new Date(System.currentTimeMillis())) // Current timestamp (now)
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 2)) // 2 hours
                .signWith(getSignInKey()) // Sign with the secret key
                .compact(); // Generate the token
    }

    // Method which sets the token to the cookies
    public void setTokenToCookies(@NotNull HttpServletResponse response, @NotNull String token) {
        ResponseCookie cookie = ResponseCookie
                .from("jwt-token", token)
                .httpOnly(true) // Prevents XSS attacks
                .secure(false) // Prevents CSRF attacks (Must be TRUE only in production)
                .path("/") // Makes it available to the whole app
                .sameSite("Strict") // Prevents CSRF attacks
                .maxAge(60 * 60 * 2) // 2 hours
                .build();

        response.addHeader("Set-Cookie", cookie.toString());
    }

    public void removeTokenFromCookies(@NotNull HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie
                .from("jwt-token", "")
                .httpOnly(true)
                .secure(false)
                .path("/")
                .sameSite("Strict")
                .maxAge(0) // It expires immediately, removing the cookie
                .build();

        response.addHeader("Set-Cookie", cookie.toString());
    }

    // The :: operator is a method reference, it's a shorter way to write a lambda expression.
    public String extractEmailFromToken(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public String extractRoleFromToken(String token) {
        return extractClaim(token, claims -> claims.get("role", String.class));
    }

    public boolean isTokenValid(String token) {
        return !isTokenExpired(token);
    }

    // Helper Methods
    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = Jwts.parser()
                .verifyWith(getSignInKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return claimsResolver.apply(claims);
    }

    private boolean isTokenExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }

    private SecretKey getSignInKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }
}
