package sn.isep.tprest; // Package des tests

import static org.junit.jupiter.api.Assertions.assertEquals; // Égalité
import static org.junit.jupiter.api.Assertions.assertThrows; // Exception attendue

import io.jsonwebtoken.ExpiredJwtException; // Jeton expiré
import io.jsonwebtoken.JwtException; // Erreur JWT
import io.jsonwebtoken.Jwts; // Fabrique JWT
import io.jsonwebtoken.security.Keys; // Clés
import java.security.SecureRandom; // Aléa sûr
import java.time.Clock; // Horloge
import java.time.Instant; // Instant
import java.time.ZoneOffset; // Fuseau
import java.util.Base64; // Base64
import org.junit.jupiter.api.Test; // Annotation de test
import sn.isep.tprest.service.JwtService; // Service testé

class JwtServiceTest { // Tests unitaires du JWT
    private static final Instant NOW = Instant.parse("2026-12-02T10:00:00Z"); // Heure fixe
    private final Clock clock = Clock.fixed(NOW, ZoneOffset.UTC); // Horloge contrôlée

    private static String randomKey(int bytes) { // Clé aléatoire encodée en Base64
        byte[] b = new byte[bytes]; // Tableau d'octets
        new SecureRandom().nextBytes(b); // Remplit au hasard
        return Base64.getEncoder().encodeToString(b); // Encode
    } // Fin de randomKey

    private JwtService service() { return new JwtService(randomKey(32), 900, clock); } // Service avec clé valide

    @Test // Aller-retour
    void roundTrip() { // Génère puis vérifie
        JwtService s = service(); // Service
        assertEquals(42L, s.extractUserId(s.generateToken(42L))); // Le sujet est retrouvé
    } // Fin du test

    @Test // Expiration
    void expiredTokenIsRejected() { // Émis il y a 1000 s pour 900 s
        JwtService s = service(); // Service
        String token = s.generateToken(1L, NOW.minusSeconds(1000), 900); // Jeton expiré
        assertThrows(ExpiredJwtException.class, () -> s.extractUserId(token)); // Refusé
    } // Fin du test

    @Test // Jeton non signé
    void unsignedTokenIsRejected() { // Sans signature
        String token = Jwts.builder().subject("1").compact(); // Jeton non signé
        assertThrows(JwtException.class, () -> service().extractUserId(token)); // Refusé
    } // Fin du test

    @Test // Mauvaise clé
    void tokenSignedWithAnotherKeyIsRejected() { // Signature différente
        String token = Jwts.builder().subject("1").signWith(Keys.hmacShaKeyFor(Base64.getDecoder().decode(randomKey(32)))).compact(); // Autre clé
        assertThrows(JwtException.class, () -> service().extractUserId(token)); // Refusé
    } // Fin du test

    @Test // Mal formé
    void malformedTokenIsRejected() { // Texte quelconque
        assertThrows(JwtException.class, () -> service().extractUserId("pas.un.jwt")); // Refusé
    } // Fin du test

    @Test // Clé trop courte ou invalide
    void weakOrInvalidSecretRefusesStartup() { // Démarrage refusé
        assertThrows(IllegalStateException.class, () -> new JwtService(randomKey(16), 900, clock)); // 16 octets
        assertThrows(IllegalStateException.class, () -> new JwtService("pas du base64 !!", 900, clock)); // Base64 invalide
        assertThrows(IllegalStateException.class, () -> new JwtService("", 900, clock)); // Vide
    } // Fin du test
} // Fin de la classe
