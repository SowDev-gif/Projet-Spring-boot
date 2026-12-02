package sn.isep.tprest.security; // Package de sécurité

import io.jsonwebtoken.JwtException; // Erreur JWT
import jakarta.servlet.FilterChain; // Chaîne de filtres
import jakarta.servlet.ServletException; // Erreur servlet
import jakarta.servlet.http.HttpServletRequest; // Requête
import jakarta.servlet.http.HttpServletResponse; // Réponse
import java.io.IOException; // Erreur d'E/S
import java.util.List; // Liste
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken; // Jeton d'authentification Spring
import org.springframework.security.core.authority.SimpleGrantedAuthority; // Autorité
import org.springframework.security.core.context.SecurityContextHolder; // Contexte de sécurité
import org.springframework.web.filter.OncePerRequestFilter; // Filtre exécuté une fois par requête
import sn.isep.tprest.repository.UserRepository; // Repository
import sn.isep.tprest.service.JwtService; // Service JWT

public class JwtAuthenticationFilter extends OncePerRequestFilter { // Authentifie via l'en-tête Authorization (pas un @Component : évite le double enregistrement)
    private final JwtService jwtService; // Vérifie les jetons
    private final UserRepository userRepository; // Recharge le compte à chaque requête

    public JwtAuthenticationFilter(JwtService jwtService, UserRepository userRepository) { // Constructeur
        this.jwtService = jwtService; // Mémorise le service JWT
        this.userRepository = userRepository; // Mémorise le repository
    } // Fin du constructeur

    @Override // Implémente le filtre
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException { // Traite la requête
        String header = request.getHeader("Authorization"); // Lit l'en-tête
        if (header != null && header.startsWith("Bearer ")) { // Format attendu
            String token = header.substring(7).trim(); // Extrait le jeton (jamais journalisé)
            try { // Vérifie le jeton
                Long userId = jwtService.extractUserId(token); // Signature, algorithme, expiration
                userRepository.findById(userId).ifPresent(user -> { // Compte supprimé -> pas d'authentification -> 401
                    var authority = new SimpleGrantedAuthority("ROLE_" + user.getRole().name()); // Préfixe ROLE_ exigé par hasRole()
                    var authentication = new UsernamePasswordAuthenticationToken(user.getId(), null, List.of(authority)); // Rôle ACTUEL lu en base
                    SecurityContextHolder.getContext().setAuthentication(authentication); // Authentifie cette requête seulement (pas de session)
                }); // Fin du lambda
            } catch (JwtException | IllegalArgumentException e) { // Jeton invalide, expiré ou sujet illisible
                SecurityContextHolder.clearContext(); // Reste non authentifié
            } // Fin du try
        } // Fin du test d'en-tête
        chain.doFilter(request, response); // Continue la chaîne
    } // Fin de doFilterInternal
} // Fin de la classe
