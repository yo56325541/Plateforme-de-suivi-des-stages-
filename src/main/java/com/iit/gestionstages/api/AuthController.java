package com.iit.gestionstages.api;

import com.iit.gestionstages.security.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Délivre les jetons JWT demandés par l'API. */
@RestController
@RequestMapping(value = "/auth", produces = MediaType.TEXT_PLAIN_VALUE)
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public AuthController(AuthenticationManager authenticationManager, JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    /** Client externe (PHP, mobile, ARC) : identifiant et mot de passe contre un jeton. */
    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestParam String username, @RequestParam String password) {
        try {
            return ResponseEntity.ok(jeton(authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(username, password))));
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Identifiant ou mot de passe incorrect.");
        }
    }

    /** Pages de l'application : la personne est déjà connectée par session, elle reçoit un jeton pour l'API. */
    @GetMapping("/jeton")
    public String jeton(Authentication authentication) {
        return jwtUtil.generateToken(authentication.getName(), authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).map(role -> role.replaceFirst("^ROLE_", "")).toList());
    }
}
