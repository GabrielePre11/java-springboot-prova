package com.prestano.prova.config;

import com.prestano.prova.services.JWTService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * @ This class is the equivalent of a middleware in Express,
 * @ and it's used to authenticate the user before allowing him to access the protected routes.
 * @ It checks if the user is authenticated by verifying the JWT token.
 * @ It will be called for every request to a protected route.
 */

@Component
public class JWTAuthenticationFilter extends OncePerRequestFilter {
    // Dependency Injection of the JWTService
    private final JWTService jwtService;

    // Instantiating the JWTService
    public JWTAuthenticationFilter(JWTService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull FilterChain filterChain) throws ServletException, IOException {
        try {
            String jwtToken = null;

            /*
             * If the request contains the cookies (it returns an array of cookies),
             * it will loop through them with a for of and check if the cookie name is "jwt-token".
             * If it finds it, it will assign the value of the cookie to the jwtToken variable.
             * p.s equals is used instead of == to compare strings in Java 'cause in Java string are objects,
             * whereas in JavaScript strings are primitive values.
             *
             * @ JS PRIMITIVE VALUES: [string, number, boolean, null, undefined, symbol] - stored in stack
             * @ JS OBJECTS (reference types): [array, function, object] - stored in heap
             *
             * @ JAVA PRIMITIVE VALUES: [byte, short, int, long, float, double, char, boolean] - stored in stack
             */
            if(request.getCookies() != null) {
                for (Cookie cookie : request.getCookies()) {
                    if("jwt-token".equals(cookie.getName())) {
                        jwtToken = cookie.getValue();
                    }
                }
            }

            /*
             * If the jwtToken is null, it means that the user is not authenticated,
             * hence, if the request is public, it will allow the request to continue,
             * otherwise, it will throw an exception (403 Forbidden).
             */
            if(jwtToken == null) {
                filterChain.doFilter(request, response);
                return;
            }

            String email = jwtService.extractEmailFromToken(jwtToken);

            // If the email is not null and the user is not authenticated, it will check if the token is valid.
            if(email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                if(jwtService.isTokenValid(jwtToken)) {
                    // Extracting the role from the token
                    String role = jwtService.extractRoleFromToken(jwtToken);
                    // Creating the authority (the role will be prefixed with "ROLE_ + USER | ADMIN")
                    SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + role);

                    /*
                      This is like a "pass" for Spring Security.
                      The first parameter is the email, the second is the password (null in this case, 'cause there's the token),
                      and the third is the list of authorities (roles).
                     */
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            email, null, List.of(authority)
                    );
                    // Setting the details of the authentication token
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // This is the equivalent of: req.user = decoded in Express
                    // This will be the authentication object for the current request.
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (Exception e) {
            SecurityContextHolder.clearContext();
        }
        // We let the request continue
        filterChain.doFilter(request, response);
    }
}
