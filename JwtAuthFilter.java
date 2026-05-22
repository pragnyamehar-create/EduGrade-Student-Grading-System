package com.edugrade.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JwtAuthFilter — runs once per HTTP request.
 *
 * What it does:
 *   1. Reads the "Authorization: Bearer <token>" header
 *   2. Validates the JWT using JwtUtils
 *   3. Loads the user from DB
 *   4. Sets the authentication in Spring's SecurityContext
 *      so the rest of the app knows who is logged in
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthFilter.class);

    @Autowired private JwtUtils jwtUtils;
    @Autowired private UserDetailsServiceImpl userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest  request,
            HttpServletResponse response,
            FilterChain         filterChain
    ) throws ServletException, IOException {

        try {
            // Step 1: Extract the JWT from the Authorization header
            String jwt = parseJwt(request);

            // Step 2: Validate the token
            if (jwt != null && jwtUtils.validateToken(jwt)) {

                // Step 3: Get the user's email from the token
                String email = jwtUtils.getEmailFromToken(jwt);

                // Step 4: Load full UserDetails from DB
                UserDetails userDetails = userDetailsService.loadUserByUsername(email);

                // Step 5: Build an Authentication object and set it in SecurityContext
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,                          // credentials not needed after login
                                userDetails.getAuthorities()   // ROLE_ADMIN or ROLE_STUDENT
                        );

                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }

        } catch (Exception e) {
            logger.error("Cannot set user authentication: {}", e.getMessage());
        }

        // Continue to the next filter in the chain
        filterChain.doFilter(request, response);
    }

    /**
     * Extracts the JWT string from the Authorization header.
     * Header format: "Authorization: Bearer eyJhbGci..."
     */
    private String parseJwt(HttpServletRequest request) {
        String headerAuth = request.getHeader("Authorization");

        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
            return headerAuth.substring(7);   // strip "Bearer " prefix
        }
        return null;
    }
}
