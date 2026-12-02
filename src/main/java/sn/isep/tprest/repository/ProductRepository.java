package sn.isep.tprest.repository; // Package des repositories

import org.springframework.data.jpa.repository.JpaRepository; // CRUD JPA prêt à l'emploi
import sn.isep.tprest.entity.Product; // Entité produit

public interface ProductRepository extends JpaRepository<Product, Long> { // Accès aux données produits (CRUD hérité)
} // Fin de l'interface
