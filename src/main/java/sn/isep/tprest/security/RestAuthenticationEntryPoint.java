package sn.isep.tprest.security; // Package de sécurité

import com.fasterxml.jackson.databind.ObjectMapper; // JSON
import jakarta.servlet.http.HttpServletRequest; // Requête
import jakarta.servlet.http.HttpServletResponse; // Réponse
import java.io.IOException; // Erreur d'écriture
import org.springframework.security.core.AuthenticationException; // Erreur d'authentification
import org.springframework.security.web.AuthenticationEntryPoint; // Point d'entrée 401
import org.springframework.stereotype.Component; // Bean

@Component // Bean Spring
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint { // Répond 401 en JSON
    private final ObjectMapper mapper; // Sérialiseur

    public RestAuthenticationEntryPoint(ObjectMapper mapper) { this.mapper = mapper; } // Injection

    @Override // Implémente l'interface
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException ex) throws IOException { // Appelée si non authentifié
        JsonErrorWriter.write(mapper, response, 401, "Authentification requise : jeton absent, invalide ou expiré", request.getRequestURI()); // 401 JSON jamais HTML
    } // Fin de commence
} // Fin de la classe
