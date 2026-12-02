package sn.isep.tprest.entity; // Package des entités

import jakarta.persistence.Column; // Configure une colonne
import jakarta.persistence.Entity; // Déclare une entité JPA
import jakarta.persistence.EnumType; // Mode de stockage des énumérations
import jakarta.persistence.Enumerated; // Configure le stockage d'une énumération
import jakarta.persistence.GeneratedValue; // Identifiant généré
import jakarta.persistence.GenerationType; // Stratégie de génération
import jakarta.persistence.Id; // Clé primaire
import jakarta.persistence.Table; // Nom de la table
import jakarta.persistence.UniqueConstraint; // Contrainte d'unicité

@Entity // Cette classe est mappée sur une table
@Table(name = "users", // "user" est un mot réservé en PostgreSQL, on utilise "users"
        uniqueConstraints = @UniqueConstraint(name = "uk_users_email", columnNames = "email")) // Unicité de l'email nommée (sert à identifier le conflit)
public class User { // Entité utilisateur (jamais exposée directement en JSON)

    @Id // Clé primaire
    @GeneratedValue(strategy = GenerationType.IDENTITY) // La base génère l'identifiant, le client ne peut pas le choisir
    private Long id; // Identifiant technique

    @Column(nullable = false, length = 100) // Nom obligatoire, 100 caractères max
    private String name; // Nom nettoyé

    @Column(nullable = false, length = 254) // Email obligatoire, 254 caractères max
    private String email; // Email normalisé (minuscules, sans espaces)

    @Column(name = "password_hash", nullable = false, length = 100) // Hachage BCrypt (60 caractères), jamais le mot de passe clair
    private String passwordHash; // Hachage du mot de passe

    @Enumerated(EnumType.STRING) // Stocke le libellé (USER/ADMIN), pas le rang ordinal
    @Column(nullable = false, length = 10) // Rôle obligatoire
    private Role role; // Rôle de l'utilisateur

    public Long getId() { return id; } // Lit l'identifiant
    public String getName() { return name; } // Lit le nom
    public void setName(String name) { this.name = name; } // Modifie le nom
    public String getEmail() { return email; } // Lit l'email
    public void setEmail(String email) { this.email = email; } // Modifie l'email
    public String getPasswordHash() { return passwordHash; } // Lit le hachage
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; } // Modifie le hachage
    public Role getRole() { return role; } // Lit le rôle
    public void setRole(Role role) { this.role = role; } // Modifie le rôle
} // Fin de la classe
