package sn.isep.tprest.service; // Package des services

import io.jsonwebtoken.Claims; // Contenu du JWT
import io.jsonwebtoken.JwtException; // Erreur JWT
import io.jsonwebtoken.Jws; // JWT signé
import io.jsonwebtoken.Jwts; // Fabrique JWT
import io.jsonwebtoken.security.Keys; // Fabrique de clés
import java.time.Clock; // Horloge
import java.time.Instant; // Instant
import java.util.Base64; // Décodage Base64
import java.util.Date; // Dates JWT
import javax.crypto.SecretKey; // Clé secrète
import org.springframework.beans.factory.annotation.Value; // Lecture des propriétés
import org.springframework.stereotype.Service; // Déclare un service

@Service // Bean Spring
public class JwtService { // Génère et vérifie les JWT HS256

    private final SecretKey key; // Clé de signature
    private final long ttlSeconds; // Durée de validité en secondes
    private final Clock clock; // Horloge

    public JwtService(@Value("${app.jwt.secret-base64}") String secretBase64, // Clé Base64 externalisée
                      @Value("${app.jwt.ttl-seconds}") long ttlSeconds, // Durée externalisée
                      Clock clock) { // Horloge injectée
        byte[] bytes; // Octets de la clé
        try { // Tente le décodage
            bytes = Base64.getDecoder().decode(secretBase64.trim()); // Décode le Base64
        } catch (IllegalArgumentException e) { // Base64 invalide
            throw new IllegalStateException("JWT_SECRET_BASE64 n'est pas du Base64 valide"); // Refuse de démarrer
        } // Fin du try
        if (bytes.length < 32) { // Taille vérifiée APRÈS décodage
            throw new IllegalStateException("JWT_SECRET_BASE64 doit décoder au moins 32 octets"); // Refuse de démarrer
        } // Fin du test taille
        if (ttlSeconds <= 0) { // Durée incohérente
            throw new IllegalStateException("JWT_TTL_SECONDS doit être strictement positif"); // Refuse de démarrer
        } // Fin du test durée
        this.key = Keys.hmacShaKeyFor(bytes); // Construit la clé HMAC
        this.ttlSeconds = ttlSeconds; // Mémorise la durée
        this.clock = clock; // Mémorise l'horloge
    } // Fin du constructeur

    public String generateToken(Long userId) { // Génère un jeton pour un utilisateur
        return generateToken(userId, clock.instant(), ttlSeconds); // Utilise l'heure courante et la durée configurée
    } // Fin de generateToken

    public String generateToken(Long userId, Instant issuedAt, long ttl) { // Version paramétrable (utile aux tests d'expiration)
        return Jwts.builder() // Début de construction
                .subject(String.valueOf(userId)) // Sujet = identifiant stable
                .issuedAt(Date.from(issuedAt)) // Date d'émission
                .expiration(Date.from(issuedAt.plusSeconds(ttl))) // Date d'expiration
                .signWith(key, Jwts.SIG.HS256) // Signature HS256
                .compact(); // Produit la chaîne du jeton (aucun mot de passe ni hachage dedans)
    } // Fin de generateToken

    public Long extractUserId(String token) { // Vérifie le jeton et retourne l'identifiant
        Jws<Claims> jws = Jwts.parser() // Construit un parseur
                .verifyWith(key) // Vérifie la signature avec notre clé
                .clock(() -> Date.from(clock.instant())) // Utilise notre horloge pour l'expiration
                .build() // Finalise le parseur
                .parseSignedClaims(token); // Refuse non signés, modifiés, mal formés, expirés
        if (!"HS256".equals(jws.getHeader().getAlgorithm())) { // Vérifie l'algorithme attendu
            throw new JwtException("Algorithme inattendu"); // Refuse
        } // Fin du test algorithme
        if (jws.getPayload().getExpiration() == null) { // Exige une expiration
            throw new JwtException("Expiration manquante"); // Refuse
        } // Fin du test expiration
        return Long.valueOf(jws.getPayload().getSubject()); // Identifiant de l'utilisateur
    } // Fin de extractUserId

    public long getTtlSeconds() { return ttlSeconds; } // Durée de validité en secondes
} // Fin de la classe
