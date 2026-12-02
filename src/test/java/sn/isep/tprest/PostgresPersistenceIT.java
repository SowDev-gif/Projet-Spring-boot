package sn.isep.tprest; // Package des tests

import static org.junit.jupiter.api.Assertions.assertEquals; // Égalité
import static org.junit.jupiter.api.Assertions.assertThrows; // Exception attendue

import java.math.BigDecimal; // Prix exact
import org.junit.jupiter.api.BeforeEach; // Avant chaque test
import org.junit.jupiter.api.Test; // Annotation de test
import org.springframework.beans.factory.annotation.Autowired; // Injection
import org.springframework.dao.DataIntegrityViolationException; // Violation d'intégrité
import org.springframework.jdbc.core.JdbcTemplate; // SQL direct
import sn.isep.tprest.entity.Product; // Entité
import sn.isep.tprest.entity.Role; // Rôles
import sn.isep.tprest.entity.User; // Entité
import sn.isep.tprest.repository.ProductRepository; // Repository
import sn.isep.tprest.repository.UserRepository; // Repository

class PostgresPersistenceIT extends AbstractIT { // Mapping, unicité et persistance sur PostgreSQL
    @Autowired UserRepository users; // Repository utilisateurs
    @Autowired ProductRepository products; // Repository produits
    @Autowired JdbcTemplate jdbc; // Accès SQL brut

    @BeforeEach // Nettoyage
    void clean() { products.deleteAll(); users.deleteAll(); } // Tables vides

    private User user(String email) { // Fabrique un utilisateur
        User u = new User(); // Nouvelle entité
        u.setName("Compte Test"); // Nom
        u.setEmail(email); // Email
        u.setPasswordHash("$2a$10$hachage.fictif.pour.le.test.de.contrainte.xxxxxxxxxxxxxxxxx"); // Hachage fictif
        u.setRole(Role.ADMIN); // Rôle
        return u; // Résultat
    } // Fin de user

    @Test // Unicité en base, en contournant le contrôle du service
    void postgresRejectsDuplicateEmail() { // Deux emails normalisés identiques
        users.saveAndFlush(user("dup@example.org")); // Premier enregistrement
        assertThrows(DataIntegrityViolationException.class, () -> users.saveAndFlush(user("dup@example.org"))); // PostgreSQL refuse le doublon
    } // Fin du test

    @Test // Mapping du rôle
    void roleIsStoredAsLabel() { // Libellé et non ordinal
        users.saveAndFlush(user("role@example.org")); // Enregistre
        assertEquals("ADMIN", jdbc.queryForObject("select role from users where email = ?", String.class, "role@example.org")); // Libellé
    } // Fin du test

    @Test // Précision du prix
    void priceKeepsExactPrecision() { // 12.30 relu à l'identique
        Product p = new Product(); // Nouvelle entité
        p.setName("Clavier"); // Nom
        p.setPrice(new BigDecimal("12.30")); // Prix
        Long id = products.saveAndFlush(p).getId(); // Enregistre
        assertEquals(0, new BigDecimal("12.30").compareTo(products.findById(id).orElseThrow().getPrice())); // Valeur exacte
        assertEquals(0, new BigDecimal("12.30").compareTo(jdbc.queryForObject("select price from products where id = ?", BigDecimal.class, id))); // Valeur SQL
    } // Fin du test
} // Fin de la classe
