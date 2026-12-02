package sn.isep.tprest.repository; // Package des repositories

import java.util.Optional; // Résultat éventuellement absent
import org.springframework.data.jpa.repository.JpaRepository; // CRUD JPA prêt à l'emploi
import sn.isep.tprest.entity.Role; // Rôles
import sn.isep.tprest.entity.User; // Entité utilisateur

public interface UserRepository extends JpaRepository<User, Long> { // Accès aux données utilisateurs
    Optional<User> findByEmail(String email); // Cherche un utilisateur par email normalisé
    boolean existsByEmail(String email); // Vrai si l'email est déjà pris
    boolean existsByRole(Role role); // Vrai si au moins un compte a ce rôle
} // Fin de l'interface
