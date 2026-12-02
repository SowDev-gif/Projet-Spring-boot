package sn.isep.tprest.security; // Package de sécurité

import com.fasterxml.jackson.databind.ObjectMapper; // Sérialisation JSON
import jakarta.servlet.http.HttpServletResponse; // Réponse servlet
import java.io.IOException; // Erreur d'écriture
import org.springframework.http.MediaType; // Types MIME
import sn.isep.tprest.exception.ApiError; // Format d'erreur commun

final class JsonErrorWriter { // Écrit une erreur JSON hors des contrôleurs (filtres de sécurité)
    private JsonErrorWriter() { } // Classe utilitaire

    static void write(ObjectMapper mapper, HttpServletResponse response, int status, String message, String path) throws IOException { // Écrit la réponse
        response.setStatus(status); // Statut HTTP
        response.setContentType(MediaType.APPLICATION_JSON_VALUE); // Type JSON
        response.setCharacterEncoding("UTF-8"); // Accents corrects
        mapper.writeValue(response.getWriter(), new ApiError(status, message, null, path)); // Même format que les autres erreurs
    } // Fin de write
} // Fin de la classe
