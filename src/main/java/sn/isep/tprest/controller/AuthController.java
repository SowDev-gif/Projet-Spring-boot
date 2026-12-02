package sn.isep.tprest.controller; // Package des contrôleurs

import io.swagger.v3.oas.annotations.Operation; // Documente une opération
import io.swagger.v3.oas.annotations.responses.ApiResponse; // Documente une réponse
import io.swagger.v3.oas.annotations.responses.ApiResponses; // Plusieurs réponses
import io.swagger.v3.oas.annotations.security.SecurityRequirements; // Retire l'exigence de sécurité
import io.swagger.v3.oas.annotations.tags.Tag; // Groupe Swagger
import jakarta.validation.Valid; // Déclenche la validation
import org.springframework.http.ResponseEntity; // Réponse HTTP
import org.springframework.web.bind.annotation.PostMapping; // POST
import org.springframework.web.bind.annotation.RequestBody; // Corps JSON
import org.springframework.web.bind.annotation.RequestMapping; // Préfixe d'URI
import org.springframework.web.bind.annotation.RestController; // Contrôleur REST
import sn.isep.tprest.dto.LoginRequest; // Requête de connexion
import sn.isep.tprest.dto.LoginResponse; // Réponse de connexion
import sn.isep.tprest.dto.RegisterRequest; // Requête d'inscription
import sn.isep.tprest.dto.UserResponse; // Réponse utilisateur
import sn.isep.tprest.service.AuthService; // Service de connexion
import sn.isep.tprest.service.UserService; // Service utilisateur

@RestController // Contrôleur REST
@RequestMapping("/api/auth") // Préfixe des URI publiques
@Tag(name = "Authentification (public)") // Groupe Swagger
public class AuthController { // Inscription et connexion
    private final UserService userService; // Service utilisateur
    private final AuthService authService; // Service de connexion

    public AuthController(UserService userService, AuthService authService) { // Injection
        this.userService = userService; // Mémorise
        this.authService = authService; // Mémorise
    } // Fin du constructeur

    @PostMapping("/register") // POST /api/auth/register
    @SecurityRequirements // Opération explicitement publique dans OpenAPI
    @Operation(summary = "Inscrire un compte USER") // Résumé
    @ApiResponses({ // Codes de réponse
            @ApiResponse(responseCode = "201", description = "Compte créé avec le rôle USER"), // Succès
            @ApiResponse(responseCode = "400", description = "Donnée invalide ou champ role présent"), // Erreur 400
            @ApiResponse(responseCode = "409", description = "Email déjà utilisé") // Conflit
    }) // Fin des réponses
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) { // Reçoit {name,email,password}
        UserResponse created = userService.register(request); // Crée le compte
        return ResponseEntity.created(Locations.user(created.id())).body(created); // 201 + Location + DTO
    } // Fin de register

    @PostMapping("/login") // POST /api/auth/login
    @SecurityRequirements // Opération explicitement publique dans OpenAPI
    @Operation(summary = "Authentifier et émettre un JWT") // Résumé
    @ApiResponses({ // Codes de réponse
            @ApiResponse(responseCode = "200", description = "Authentifié : accessToken, tokenType, expiresIn"), // Succès
            @ApiResponse(responseCode = "400", description = "Corps mal formé"), // Erreur 400
            @ApiResponse(responseCode = "401", description = "Identifiants invalides") // Erreur 401
    }) // Fin des réponses
    public LoginResponse login(@Valid @RequestBody LoginRequest request) { // Reçoit {email,password}
        return authService.login(request); // Retourne le JWT
    } // Fin de login
} // Fin de la classe
