package sn.isep.tprest.config; // Package de configuration

import io.swagger.v3.oas.models.Components; // Composants OpenAPI
import io.swagger.v3.oas.models.OpenAPI; // Document OpenAPI
import io.swagger.v3.oas.models.info.Info; // Informations de l'API
import io.swagger.v3.oas.models.security.SecurityScheme; // Schéma de sécurité
import org.springframework.context.annotation.Bean; // Déclare un bean
import org.springframework.context.annotation.Configuration; // Classe de configuration

@Configuration // Classe de configuration Spring
public class OpenApiConfig { // Configuration Swagger / OpenAPI
    @Bean // Fournit le document OpenAPI
    public OpenAPI openAPI() { // Construit la description de l'API
        return new OpenAPI() // Nouveau document
                .info(new Info() // Informations générales
                        .title("TP API REST sécurisée") // Titre
                        .description("Gestion de produits et d'utilisateurs avec JWT et rôles USER/ADMIN") // Description
                        .version("1.0.0")) // Version de l'API
                .components(new Components().addSecuritySchemes("bearerAuth", // Déclare bearerAuth
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT"))); // HTTP + bearer + JWT
    } // Fin de openAPI
} // Fin de la classe
