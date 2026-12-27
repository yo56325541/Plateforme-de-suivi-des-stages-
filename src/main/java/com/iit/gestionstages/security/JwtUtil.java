package com.iit.gestionstages.security;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;

/** Crée et vérifie les jetons JWT de l'API. */
@Component
public class JwtUtil {

    private final SecretKey cle;
    private final Duration duree;

    /** Sans clé configurée, une clé aléatoire est créée : les jetons sont alors perdus à chaque redémarrage. */
    public JwtUtil(@Value("${jwt.secret:}") String secret, @Value("${jwt.duree:1h}") Duration duree) {
        this.cle = secret.isBlank() ? Jwts.SIG.HS256.key().build()
                : Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.duree = duree;
    }

    public String generateToken(String username, List<String> roles) {
        Instant maintenant = Instant.now();
        return Jwts.builder()
                .subject(username)
                .claim("roles", roles)
                .issuedAt(Date.from(maintenant))
                .expiration(Date.from(maintenant.plus(duree)))
                .signWith(cle)
                .compact();
    }

    /** Vérifie la signature et la date d'expiration, puis lit l'identifiant. */
    public String extractUsername(String token) throws JwtException {
        return Jwts.parser().verifyWith(cle).build().parseSignedClaims(token).getPayload().getSubject();
    }
}
