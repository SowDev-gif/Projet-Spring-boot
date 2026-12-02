package sn.isep.tprest.dto; // Package des DTO

import io.swagger.v3.oas.annotations.media.Schema; // Documentation Swagger

public record LoginResponse( // Réponse de connexion
        @Schema(description = "JWT à envoyer dans Authorization: Bearer <token>") String accessToken, // Jeton signé
        @Schema(example = "Bearer") String tokenType, // Toujours "Bearer"
        @Schema(example = "900") long expiresIn) { // Validité en secondes
} // Fin du record
