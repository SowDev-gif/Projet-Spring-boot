package sn.isep.tprest.dto; // Package des DTO

import io.swagger.v3.oas.annotations.media.Schema; // Documentation Swagger
import jakarta.validation.constraints.NotBlank; // Non vide
import jakarta.validation.constraints.NotEmpty; // Non vide (espaces autorisés)

public record LoginRequest( // Corps de la connexion
        @NotBlank(message = "L'email est obligatoire") // Email obligatoire
        @Schema(example = "awa.diop@example.org") // Exemple
        String email, // Email
        @NotEmpty(message = "Le mot de passe est obligatoire") // Mot de passe obligatoire
        @Schema(example = "<mot_de_passe_fictif>") // Exemple
        String password) { // Mot de passe en clair

    public LoginRequest { // Constructeur compact
        email = TextNormalizer.email(email); // Normalise l'email avant la recherche
    } // Le mot de passe n'est pas modifié
} // Fin du record
