package sn.isep.tprest.exception; // Package des exceptions

import java.util.Map; // Erreurs par champ

public class ValidationFailedException extends RuntimeException { // Validation faite dans le service -> 400
    private final transient Map<String, String> errors; // Erreurs par champ

    public ValidationFailedException(Map<String, String> errors) { // Constructeur
        super("Données invalides"); // Message général
        this.errors = errors; // Mémorise les erreurs
    } // Fin du constructeur

    public Map<String, String> getErrors() { return errors; } // Lit les erreurs
} // Fin de la classe
