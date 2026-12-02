package sn.isep.tprest.security; // Package de sécurité

import com.fasterxml.jackson.databind.ObjectMapper; // JSON
import jakarta.servlet.http.HttpServletRequest; // Requête
import jakarta.servlet.http.HttpServletResponse; // Réponse
import java.io.IOException; // Erreur d'écriture
import org.springframework.security.access.AccessDeniedException; // Accès refusé
import org.springframework.security.web.access.AccessDeniedHandler; // Gestionnaire 403
import org.springframework.stereotype.Component; // Bean

@Component // Bean Spring
public class RestAccessDeniedHandler implements AccessDeniedHandler { // Répond 403 en JSON
    private final ObjectMapper mapper; // Sérialiseur

    public RestAccessDeniedHandler(ObjectMapper mapper) { this.mapper = mapper; } // Injection

    @Override // Implémente l'interface
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException ex) throws IOException { // Appelée si rôle insuffisant
        JsonErrorWriter.write(mapper, response, 403, "Accès refusé : droits insuffisants", request.getRequestURI()); // 403 JSON
    } // Fin de handle
} // Fin de la classe
