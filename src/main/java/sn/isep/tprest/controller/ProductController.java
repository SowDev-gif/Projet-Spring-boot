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
import sn.isep.tprest.dto.ProductRequest; // Requête
import sn.isep.tprest.dto.ProductResponse; // Réponse
import sn.isep.tprest.service.ProductService; // Service

@RestController // Contrôleur REST
@RequestMapping("/api/products") // Préfixe des URI produits
@Tag(name = "Produits") // Groupe Swagger
@SecurityRequirement(name = "bearerAuth") // Toutes les opérations exigent bearerAuth
public class ProductController { // CRUD des produits
    private final ProductService productService; // Service

    public ProductController(ProductService productService) { this.productService = productService; } // Injection

    @GetMapping // GET /api/products
    @Operation(summary = "Lister les produits (USER ou ADMIN)") // Résumé
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Liste (éventuellement vide)"), @ApiResponse(responseCode = "401", description = "Non authentifié")}) // Codes
    public List<ProductResponse> list() { return productService.list(); } // Retourne la liste

    @GetMapping("/{id}") // GET /api/products/{id}
    @Operation(summary = "Consulter un produit (USER ou ADMIN)") // Résumé
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Produit"), @ApiResponse(responseCode = "400", description = "Identifiant mal formé"), @ApiResponse(responseCode = "401", description = "Non authentifié"), @ApiResponse(responseCode = "404", description = "Produit inexistant")}) // Codes
    public ProductResponse get(@PathVariable Long id) { return productService.get(id); } // Retourne le produit

    @PostMapping // POST /api/products
    @Operation(summary = "Créer un produit (ADMIN)") // Résumé
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Créé"), @ApiResponse(responseCode = "400", description = "Donnée invalide"), @ApiResponse(responseCode = "401", description = "Non authentifié"), @ApiResponse(responseCode = "403", description = "Rôle insuffisant")}) // Codes
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) { // Reçoit {name,description,price}
        ProductResponse created = productService.create(request); // Crée
        return ResponseEntity.created(Locations.product(created.id())).body(created); // 201 + Location + DTO
    } // Fin de create

    @PutMapping("/{id}") // PUT /api/products/{id}
    @Operation(summary = "Modifier un produit (ADMIN)") // Résumé
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Modifié"), @ApiResponse(responseCode = "400", description = "Donnée invalide"), @ApiResponse(responseCode = "401", description = "Non authentifié"), @ApiResponse(responseCode = "403", description = "Rôle insuffisant"), @ApiResponse(responseCode = "404", description = "Produit inexistant")}) // Codes
    public ProductResponse update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) { return productService.update(id, request); } // Modifie

    @DeleteMapping("/{id}") // DELETE /api/products/{id}
    @Operation(summary = "Supprimer un produit (ADMIN)") // Résumé
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Supprimé, sans corps"), @ApiResponse(responseCode = "401", description = "Non authentifié"), @ApiResponse(responseCode = "403", description = "Rôle insuffisant"), @ApiResponse(responseCode = "404", description = "Produit inexistant")}) // Codes
    public ResponseEntity<Void> delete(@PathVariable Long id) { // Supprime
        productService.delete(id); // Appelle le service
        return ResponseEntity.noContent().build(); // 204 sans corps
    } // Fin de delete
} // Fin de la classe
