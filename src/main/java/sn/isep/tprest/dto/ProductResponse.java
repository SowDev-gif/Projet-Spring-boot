package sn.isep.tprest.dto; // Package des DTO

import java.math.BigDecimal; // Prix exact
import sn.isep.tprest.entity.Product; // Entité

public record ProductResponse(Long id, String name, String description, BigDecimal price) { // Réponse produit
    public static ProductResponse from(Product product) { // Convertit l'entité en DTO
        return new ProductResponse(product.getId(), product.getName(), product.getDescription(), product.getPrice()); // Copie les champs
    } // Fin de from
} // Fin du record
