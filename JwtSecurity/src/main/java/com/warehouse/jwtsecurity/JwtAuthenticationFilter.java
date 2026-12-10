package com.warehouse.jwtsecurity;

import java.io.IOException;
import java.util.List;

import org.slf4j.MDC;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";

    private final AccessTokenDecoder accessTokenDecoder;
    private final AccessTokenPrincipalMapper accessTokenPrincipalMapper;

    public JwtAuthenticationFilter(final AccessTokenDecoder accessTokenDecoder,
                                   final AccessTokenPrincipalMapper accessTokenPrincipalMapper) {
        this.accessTokenDecoder = accessTokenDecoder;
        this.accessTokenPrincipalMapper = accessTokenPrincipalMapper;
    }

    @Override
    protected void doFilterInternal(final HttpServletRequest request,
                                    final HttpServletResponse response,
                                    final FilterChain filterChain) throws ServletException, IOException {
        final String authorizationHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorizationHeader == null || !authorizationHeader.startsWith(BEARER_PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }
        try {
            final AccessTokenClaims claims = this.accessTokenDecoder.decode(
                    authorizationHeader.substring(BEARER_PREFIX.length()));
            final UsernamePasswordAuthenticationToken authentication =
                    UsernamePasswordAuthenticationToken.authenticated(accessTokenPrincipalMapper.map(claims), null,
                            List.of());
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            final SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
            securityContext.setAuthentication(authentication);
            SecurityContextHolder.setContext(securityContext);
            MDC.put("operator", String.valueOf(claims.operatorId().value()));
            MDC.put("user", String.valueOf(claims.userId().value()));
        } catch (final JwtException | IllegalArgumentException exception) {
            SecurityContextHolder.clearContext();
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired JWT token");
            return;
        }
        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove("operator");
            MDC.remove("user");
        }
    }
}
