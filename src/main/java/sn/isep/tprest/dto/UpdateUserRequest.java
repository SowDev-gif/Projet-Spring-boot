package sn.isep.tprest.dto; // Package des DTO

import io.swagger.v3.oas.annotations.media.Schema; // Documentation Swagger
import jakarta.validation.constraints.Email; // Format d'email
import jakarta.validation.constraints.NotBlank; // Non vide
import jakarta.validation.constraints.NotNull; // Non null
import jakarta.validation.constraints.Pattern; // Expression régulière
import jakarta.validation.constraints.Size; // Longueur
import sn.isep.tprest.entity.Role; // Rôles

/** Classe (et non record) pour distinguer "password absent" de "password: null". */
public class UpdateUserRequest { // Corps de la modification d'utilisateur

    @NotBlank(message = "Le nom est obligatoire") // Nom obligatoire
    @Size(min = 2, max = 100, message = "Le nom doit contenir entre 2 et 100 caractères") // Longueur
    @Schema(example = "Moussa Ndiaye") // Exemple
    private String name; // Nom

    @NotBlank(message = "L'email est obligatoire") // Email obligatoire
    @Size(max = 254, message = "L'email ne doit pas dépasser 254 caractères") // Longueur
    @Email(message = "Format d'email invalide") // Format
    @Pattern(regexp = TextNormalizer.EMAIL_REGEX, message = "Format d'email invalide") // Domaine avec point
    @Schema(example = "moussa.ndiaye@example.org") // Exemple
    private String email; // Email

    @NotNull(message = "Le rôle est obligatoire (USER ou ADMIN)") // Rôle obligatoire
    @Schema(example = "USER") // Exemple
    private Role role; // Rôle

    @Schema(description = "Facultatif : si omis, le hachage existant est conservé", example = "<nouveau_mot_de_passe_fictif>") // Documentation
    private String password; // Nouveau mot de passe éventuel

    private boolean passwordProvided; // Vrai si la clé "password" figurait dans le JSON (même null)

    public String getName() { return name; } // Lit le nom
    public void setName(String name) { this.name = TextNormalizer.name(name); } // Nettoie le nom à la réception
    public String getEmail() { return email; } // Lit l'email
    public void setEmail(String email) { this.email = TextNormalizer.email(email); } // Normalise l'email à la réception
    public Role getRole() { return role; } // Lit le rôle
    public void setRole(Role role) { this.role = role; } // Définit le rôle
    public String getPassword() { return password; } // Lit le mot de passe brut
    public void setPassword(String password) { // Jackson appelle ce setter seulement si la clé est présente
        this.password = password; // Garde la valeur telle quelle (aucune modification)
        this.passwordProvided = true; // Mémorise que la clé était présente
    } // Fin du setter
    @com.fasterxml.jackson.annotation.JsonIgnore // Ce n'est pas une propriété JSON
    public boolean isPasswordProvided() { return passwordProvided; } // Indique si password a été fourni
} // Fin de la classe
