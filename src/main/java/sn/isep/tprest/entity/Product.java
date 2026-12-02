package sn.isep.tprest.entity; // Package des entités

import jakarta.persistence.Column; // Configure une colonne
import jakarta.persistence.Entity; // Déclare une entité JPA
import jakarta.persistence.GeneratedValue; // Identifiant généré
import jakarta.persistence.GenerationType; // Stratégie de génération
import jakarta.persistence.Id; // Clé primaire
import jakarta.persistence.Table; // Nom de la table
import java.math.BigDecimal; // Type exact pour l'argent

@Entity // Entité JPA
@Table(name = "products") // Table products
public class Product { // Entité produit

    @Id // Clé primaire
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Identifiant généré par la base
    private Long id; // Identifiant technique

    @Column(nullable = false, length = 100) // Nom obligatoire
    private String name; // Nom nettoyé

    @Column(length = 1000) // Description facultative de 1000 caractères max
    private String description; // Description (peut être null)

    @Column(nullable = false, precision = 12, scale = 2) // 12 chiffres dont 2 décimaux : aucune perte de précision
    private BigDecimal price; // Prix exact

    public Long getId() { return id; } // Lit l'identifiant
    public String getName() { return name; } // Lit le nom
    public void setName(String name) { this.name = name; } // Modifie le nom
    public String getDescription() { return description; } // Lit la description
    public void setDescription(String description) { this.description = description; } // Modifie la description
    public BigDecimal getPrice() { return price; } // Lit le prix
    public void setPrice(BigDecimal price) { this.price = price; } // Modifie le prix
} // Fin de la classe
