package sn.isep.tprest.dto; // Package des DTO

import io.swagger.v3.oas.annotations.media.Schema; // Documentation Swagger
import jakarta.validation.constraints.DecimalMin; // Minimum décimal
import jakarta.validation.constraints.Digits; // Nombre de chiffres
import jakarta.validation.constraints.NotBlank; // Non vide
import jakarta.validation.constraints.NotNull; // Non null
import jakarta.validation.constraints.Size; // Longueur
import java.math.BigDecimal; // Prix exact

public record ProductRequest( // Corps de création/modification d'un produit
        @NotBlank(message = "Le nom est obligatoire") // Nom obligatoire
        @Size(min = 2, max = 100, message = "Le nom doit contenir entre 2 et 100 caractères") // Longueur après nettoyage
        @Schema(example = "Clavier") // Exemple
        String name, // Nom
        @Size(max = 1000, message = "La description ne doit pas dépasser 1000 caractères") // Jamais tronquée
        @Schema(example = "Clavier mécanique AZERTY", nullable = true) // Exemple
        String description, // Description facultative
        @NotNull(message = "Le prix est obligatoire") // Prix obligatoire
        @DecimalMin(value = "0", inclusive = false, message = "Le prix doit être strictement positif") // > 0
        @Digits(integer = 10, fraction = 2, message = "Le prix doit avoir au plus 2 chiffres après la virgule") // 1.230 refusé
        @Schema(example = "12.34") // Exemple
        BigDecimal price) { // Prix

    public ProductRequest { // Constructeur compact
        name = TextNormalizer.name(name); // Nettoie le nom avant validation
    } // La description est conservée telle quelle
} // Fin du record
