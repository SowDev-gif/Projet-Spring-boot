package sn.isep.tprest.dto; // Package des DTO

import io.swagger.v3.oas.annotations.media.Schema; // Documentation Swagger
import jakarta.validation.constraints.Email; // Format d'email
import jakarta.validation.constraints.NotBlank; // Non vide
import jakarta.validation.constraints.NotNull; // Non null
import jakarta.validation.constraints.Pattern; // Expression régulière
import jakarta.validation.constraints.Size; // Longueur
import sn.isep.tprest.entity.Role; // Rôles
import sn.isep.tprest.validation.ValidPassword; // Règles de mot de passe

public record AdminCreateUserRequest( // Corps de la création d'utilisateur par un ADMIN
        @NotBlank(message = "Le nom est obligatoire") // Nom obligatoire
        @Size(min = 2, max = 100, message = "Le nom doit contenir entre 2 et 100 caractères") // Longueur
        @Schema(example = "Moussa Ndiaye") // Exemple
        String name, // Nom
        @NotBlank(message = "L'email est obligatoire") // Email obligatoire
        @Size(max = 254, message = "L'email ne doit pas dépasser 254 caractères") // Longueur
        @Email(message = "Format d'email invalide") // Format
        @Pattern(regexp = TextNormalizer.EMAIL_REGEX, message = "Format d'email invalide") // Domaine avec point
        @Schema(example = "moussa.ndiaye@example.org") // Exemple
        String email, // Email
        @ValidPassword // Règles du mot de passe
        @Schema(example = "<mot_de_passe_fictif>") // Exemple
        String password, // Mot de passe en clair
        @NotNull(message = "Le rôle est obligatoire (USER ou ADMIN)") // Rôle obligatoire
        @Schema(example = "USER") // Exemple
        Role role) { // Rôle attribué

    public AdminCreateUserRequest { // Constructeur compact
        name = TextNormalizer.name(name); // Nettoie le nom
        email = TextNormalizer.email(email); // Normalise l'email
    } // Fin du constructeur
} // Fin du record
