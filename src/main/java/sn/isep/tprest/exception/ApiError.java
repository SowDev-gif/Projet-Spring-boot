package sn.isep.tprest.exception; // Package des exceptions

import com.fasterxml.jackson.annotation.JsonInclude; // Contrôle des champs JSON
import java.util.Map; // Erreurs par champ

@JsonInclude(JsonInclude.Include.NON_NULL) // Les champs null (errors, path) sont omis
public record ApiError(int status, String message, Map<String, String> errors, String path) { // Format commun de toutes les erreurs JSON
} // Fin du record
