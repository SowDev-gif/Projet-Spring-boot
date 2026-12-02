package sn.isep.tprest.controller; // Package des contrôleurs

import io.swagger.v3.oas.annotations.Operation; // Documente une opération
import io.swagger.v3.oas.annotations.responses.ApiResponse; // Documente une réponse
import io.swagger.v3.oas.annotations.responses.ApiResponses; // Plusieurs réponses
import io.swagger.v3.oas.annotations.security.SecurityRequirement; // Exigence de sécurité
import io.swagger.v3.oas.annotations.tags.Tag; // Groupe Swagger
import jakarta.validation.Valid; // Déclenche la validation
import java.util.List; // Liste
import org.springframework.http.ResponseEntity; // Réponse HTTP
import org.springframework.web.bind.annotation.DeleteMapping; // DELETE
import org.springframework.web.bind.annotation.GetMapping; // GET
import org.springframework.web.bind.annotation.PathVariable; // Variable d'URI
import org.springframework.web.bind.annotation.PostMapping; // POST
import org.springframework.web.bind.annotation.PutMapping; // PUT
import org.springframework.web.bind.annotation.RequestBody; // Corps JSON
import org.springframework.web.bind.annotation.RequestMapping; // Préfixe d'URI
import org.springframework.web.bind.annotation.RestController; // Contrôleur REST
import sn.isep.tprest.dto.AdminCreateUserRequest; // Création
import sn.isep.tprest.dto.UpdateUserRequest; // Modification
import sn.isep.tprest.dto.UserResponse; // Réponse
import sn.isep.tprest.service.UserService; // Service

@RestController // Contrôleur REST
@RequestMapping("/api/users") // Préfixe des URI utilisateurs
@Tag(name = "Utilisateurs (ADMIN)") // Groupe Swagger
@SecurityRequirement(name = "bearerAuth") // Toutes les opérations exigent bearerAuth
public class UserController { // CRUD utilisateurs réservé à ADMIN
    private final UserService userService; // Service

    public UserController(UserService userService) { this.userService = userService; } // Injection

    @GetMapping // GET /api/users
    @Operation(summary = "Lister les utilisateurs (ADMIN)") // Résumé
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Liste (éventuellement vide)"), @ApiResponse(responseCode = "401", description = "Non authentifié"), @ApiResponse(responseCode = "403", description = "Rôle insuffisant")}) // Codes
    public List<UserResponse> list() { return userService.list(); } // Retourne la liste

    @GetMapping("/{id}") // GET /api/users/{id}
    @Operation(summary = "Consulter un utilisateur (ADMIN)") // Résumé
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Utilisateur"), @ApiResponse(responseCode = "400", description = "Identifiant mal formé"), @ApiResponse(responseCode = "401", description = "Non authentifié"), @ApiResponse(responseCode = "403", description = "Rôle insuffisant"), @ApiResponse(responseCode = "404", description = "Utilisateur inexistant")}) // Codes
    public UserResponse get(@PathVariable Long id) { return userService.get(id); } // Retourne l'utilisateur

    @PostMapping // POST /api/users
    @Operation(summary = "Créer un utilisateur et son rôle (ADMIN)") // Résumé
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Créé"), @ApiResponse(responseCode = "400", description = "Donnée invalide ou rôle inconnu"), @ApiResponse(responseCode = "401", description = "Non authentifié"), @ApiResponse(responseCode = "403", description = "Rôle insuffisant"), @ApiResponse(responseCode = "409", description = "Email déjà utilisé")}) // Codes
    public ResponseEntity<UserResponse> create(@Valid @RequestBody AdminCreateUserRequest request) { // Reçoit {name,email,password,role}
        UserResponse created = userService.create(request); // Crée
        return ResponseEntity.created(Locations.user(created.id())).body(created); // 201 + Location + DTO
    } // Fin de create

    @PutMapping("/{id}") // PUT /api/users/{id}
    @Operation(summary = "Modifier un utilisateur (ADMIN)") // Résumé
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Modifié"), @ApiResponse(responseCode = "400", description = "Donnée invalide"), @ApiResponse(responseCode = "401", description = "Non authentifié"), @ApiResponse(responseCode = "403", description = "Rôle insuffisant"), @ApiResponse(responseCode = "404", description = "Utilisateur inexistant"), @ApiResponse(responseCode = "409", description = "Email d'un autre compte")}) // Codes
    public UserResponse update(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest request) { return userService.update(id, request); } // Modifie

    @DeleteMapping("/{id}") // DELETE /api/users/{id}
    @Operation(summary = "Supprimer un utilisateur (ADMIN)") // Résumé
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Supprimé, sans corps"), @ApiResponse(responseCode = "401", description = "Non authentifié"), @ApiResponse(responseCode = "403", description = "Rôle insuffisant"), @ApiResponse(responseCode = "404", description = "Utilisateur inexistant")}) // Codes
    public ResponseEntity<Void> delete(@PathVariable Long id) { // Supprime
        userService.delete(id); // Appelle le service
        return ResponseEntity.noContent().build(); // 204 sans corps
    } // Fin de delete
} // Fin de la classe
