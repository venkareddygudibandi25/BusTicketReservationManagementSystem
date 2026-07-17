package com.example.demo.security;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.demo.exception.ExceptionMessages;
import com.example.demo.exception.ForbiddenException;
import com.example.demo.exception.UnauthorizedException;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String path = request.getRequestURI();

        // Skip authentication for login/refresh/register endpoints
        if (path.startsWith("/auth")) {
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");
        String token = null;
        String username = null;

        try {
            // 1️⃣ Missing or Invalid Header Format
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                throw new ForbiddenException(ExceptionMessages.INVALID_TOKEN);
            }

            token = authHeader.substring(7);

            // 2️⃣ Extract username & userId from token
            try {
                username = jwtService.extractUsername(token);
                Long userId = jwtService.extractUserId(token);
                request.setAttribute("userId", userId);
            }
            catch (ExpiredJwtException ex) {
                // Allow refresh token to use expired token
                if (path.equals("/auth/refresh")) {
                    username = ex.getClaims().getSubject();
                    request.setAttribute("userId", ex.getClaims().get("id", Long.class));
                } else {
                    throw new UnauthorizedException(ExceptionMessages.TOKEN_EXPIRED);
                }
            }
            catch (MalformedJwtException ex) {
                throw new UnauthorizedException(ExceptionMessages.UNAUTHORIZED);
            }

            // 3️⃣ Validate the token if username is found
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                if (jwtService.isTokenValid(token, userDetails)) {
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails, null, userDetails.getAuthorities());
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                } else {
                    throw new UnauthorizedException(ExceptionMessages.UNAUTHORIZED);
                }
            }

            // Continue with next filters
            filterChain.doFilter(request, response);

        } 
        catch (ForbiddenException ex) { // Missing or invalid header
            handleErrorResponse(response, HttpServletResponse.SC_FORBIDDEN, ex.getMessage());
        } 
        catch (UnauthorizedException ex) { // Unauthorized or expired
            handleErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, ex.getMessage());
        } 
        catch (Exception ex) { // Any other unexpected error
            handleErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, ExceptionMessages.UNAUTHORIZED);
        }
    }

    private void handleErrorResponse(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");

        Map<String, Object> error = new HashMap<>();
        error.put("statusCode", status);
        error.put("isError", true);
        error.put("result", message);

        new ObjectMapper().writeValue(response.getWriter(), error);
    }
}
