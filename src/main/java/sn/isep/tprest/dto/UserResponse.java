package sn.isep.tprest.dto; // Package des DTO

import sn.isep.tprest.entity.Role; // Rôles
import sn.isep.tprest.entity.User; // Entité

public record UserResponse(Long id, String name, String email, Role role) { // Réponse utilisateur : jamais de mot de passe ni de hachage
    public static UserResponse from(User user) { // Convertit l'entité en DTO
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole()); // Copie les 4 champs autorisés
    } // Fin de from
} // Fin du record
