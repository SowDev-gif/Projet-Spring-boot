package sn.isep.tprest.controller; // Package des contrôleurs

import java.net.URI; // URI
import org.springframework.web.servlet.support.ServletUriComponentsBuilder; // Construit des URI à partir de la requête

final class Locations { // Fabrique les en-têtes Location
    private Locations() { } // Classe utilitaire

    static URI user(Long id) { // Location d'un utilisateur
        return ServletUriComponentsBuilder.fromCurrentContextPath().path("/api/users/{id}").buildAndExpand(id).toUri(); // /api/users/{id}
    } // Fin de user

    static URI product(Long id) { // Location d'un produit
        return ServletUriComponentsBuilder.fromCurrentContextPath().path("/api/products/{id}").buildAndExpand(id).toUri(); // /api/products/{id}
    } // Fin de product
} // Fin de la classe
