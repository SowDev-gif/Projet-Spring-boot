package sn.isep.tprest.dto; // Package des DTO

import com.fasterxml.jackson.annotation.JsonIgnoreProperties; // Contrôle des champs inconnus
import io.swagger.v3.oas.annotations.media.Schema; // Documentation Swagger
import jakarta.validation.constraints.Email; // Format d'email
import jakarta.validation.constraints.NotBlank; // Non vide
import jakarta.validation.constraints.Pattern; // Expression régulière
import jakarta.validation.constraints.Size; // Longueur
import sn.isep.tprest.validation.ValidPassword; // Règles de mot de passe

@JsonIgnoreProperties(ignoreUnknown = false) // Un champ inconnu (ex : role) provoque une erreur 400
public record RegisterRequest( // Corps de l'inscription publique
        @NotBlank(message = "Le nom est obligatoire") // Nom obligatoire
        @Size(min = 2, max = 100, message = "Le nom doit contenir entre 2 et 100 caractères") // Longueur après nettoyage
        @Schema(example = "Awa Diop") // Exemple fictif
        String name, // Nom
        @NotBlank(message = "L'email est obligatoire") // Email obligatoire
        @Size(max = 254, message = "L'email ne doit pas dépasser 254 caractères") // Longueur maximale
        @Email(message = "Format d'email invalide") // Format
        @Pattern(regexp = TextNormalizer.EMAIL_REGEX, message = "Format d'email invalide") // Domaine avec point
        @Schema(example = "awa.diop@example.org") // Exemple fictif
        String email, // Email
        @ValidPassword // 8 à 72 caractères, contenu conservé
        @Schema(example = "<mot_de_passe_fictif>") // Exemple fictif
        String password) { // Mot de passe en clair (uniquement dans ce modèle d'entrée)

    public RegisterRequest { // Constructeur compact exécuté à la désérialisation
        name = TextNormalizer.name(name); // Nettoie le nom avant validation
        email = TextNormalizer.email(email); // Normalise l'email avant validation
    } // Le mot de passe n'est jamais modifié
} // Fin du record
