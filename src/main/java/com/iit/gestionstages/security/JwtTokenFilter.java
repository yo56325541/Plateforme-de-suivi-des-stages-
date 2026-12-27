package com.iit.gestionstages.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Lit l'en-tête « Authorization: Bearer ... » et authentifie la requête si le jeton est valide.
 * Créé par SecurityConfig, et non avec @Component : Spring Boot l'appliquerait sinon à toutes les pages.
 */
public class JwtTokenFilter extends OncePerRequestFilter {

    private static final String PREFIXE = "Bearer ";

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    public JwtTokenFilter(JwtUtil jwtUtil, UserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String entete = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (entete != null && entete.startsWith(PREFIXE)) {
            authentifier(entete.substring(PREFIXE.length()));
        }
        filterChain.doFilter(request, response);
    }

    /** Le compte est relu en base : un compte désactivé ou supprimé perd son accès immédiatement. */
    private void authentifier(String token) {
        try {
            UserDetails utilisateur = userDetailsService.loadUserByUsername(jwtUtil.extractUsername(token));
            if (utilisateur.isEnabled()) {
                SecurityContext contexte = SecurityContextHolder.createEmptyContext();
                contexte.setAuthentication(new UsernamePasswordAuthenticationToken(utilisateur, null, utilisateur.getAuthorities()));
                SecurityContextHolder.setContext(contexte);
            }
        } catch (JwtException | IllegalArgumentException | UsernameNotFoundException ex) {
            // Jeton invalide ou expiré : la requête reste anonyme et reçoit une réponse 401.
            logger.debug("Jeton refusé : " + ex.getMessage());
        }
    }
}
