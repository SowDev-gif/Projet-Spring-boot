package sn.isep.tprest.service; // Package des services

import java.sql.SQLException; // Erreur SQL
import java.util.List; // Liste
import java.util.Locale; // Locale
import java.util.Map; // Map
import org.hibernate.exception.ConstraintViolationException; // Violation de contrainte Hibernate
import org.springframework.dao.DataIntegrityViolationException; // Violation d'intégrité Spring
import org.springframework.data.domain.Sort; // Tri
import org.springframework.security.crypto.password.PasswordEncoder; // Encodeur BCrypt
import org.springframework.stereotype.Service; // Déclare un service
import org.springframework.transaction.annotation.Transactional; // Transactions
import sn.isep.tprest.dto.AdminCreateUserRequest; // Création par ADMIN
import sn.isep.tprest.dto.RegisterRequest; // Inscription publique
import sn.isep.tprest.dto.UpdateUserRequest; // Modification
import sn.isep.tprest.dto.UserResponse; // Réponse
import sn.isep.tprest.entity.Role; // Rôles
import sn.isep.tprest.entity.User; // Entité
import sn.isep.tprest.exception.EmailAlreadyUsedException; // 409
import sn.isep.tprest.exception.ResourceNotFoundException; // 404
import sn.isep.tprest.exception.ValidationFailedException; // 400
import sn.isep.tprest.repository.UserRepository; // Repository
import sn.isep.tprest.validation.PasswordRules; // Règles de mot de passe

@Service // Bean Spring
public class UserService { // Règles métier des utilisateurs
    private static final String EMAIL_CONSTRAINT = "uk_users_email"; // Nom de la contrainte d'unicité de l'email
    private final UserRepository userRepository; // Accès aux données
    private final PasswordEncoder passwordEncoder; // Hachage BCrypt

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) { // Injection
        this.userRepository = userRepository; // Mémorise le repository
        this.passwordEncoder = passwordEncoder; // Mémorise l'encodeur
    } // Fin du constructeur

    @Transactional // Une transaction pour toute la méthode
    public UserResponse register(RegisterRequest request) { // Inscription publique
        return UserResponse.from(createUser(request.name(), request.email(), request.password(), Role.USER)); // Le serveur attribue toujours USER
    } // Fin de register

    @Transactional // Transaction
    public UserResponse create(AdminCreateUserRequest request) { // Création par un ADMIN
        return UserResponse.from(createUser(request.name(), request.email(), request.password(), request.role())); // L'admin choisit le rôle
    } // Fin de create

    @Transactional // Transaction
    public boolean bootstrapAdmin(AdminCreateUserRequest request) { // Initialise le premier ADMIN
        if (userRepository.existsByRole(Role.ADMIN)) { // Un ADMIN existe déjà
            return false; // Ne modifie aucun compte
        } // Fin du test
        createUser(request.name(), request.email(), request.password(), Role.ADMIN); // Email déjà pris -> EmailAlreadyUsedException, aucun compte promu
        return true; // Créé
    } // Fin de bootstrapAdmin

    @Transactional(readOnly = true) // Lecture seule
    public List<UserResponse> list() { // Liste des utilisateurs
        return userRepository.findAll(Sort.by("id")).stream().map(UserResponse::from).toList(); // Liste vide -> tableau vide
    } // Fin de list

    @Transactional(readOnly = true) // Lecture seule
    public UserResponse get(Long id) { // Consulte un utilisateur
        return UserResponse.from(find(id)); // 404 si absent
    } // Fin de get

    @Transactional // Transaction
    public UserResponse update(Long id, UpdateUserRequest request) { // Modifie un utilisateur (PUT ne crée jamais)
        User user = find(id); // 404 si absent
        String newHash = null; // Nouveau hachage éventuel
        if (request.isPasswordProvided()) { // password présent dans le JSON
            String violation = PasswordRules.violation(request.getPassword()); // Null ou invalide -> erreur
            if (violation != null) { // Mot de passe invalide
                throw new ValidationFailedException(Map.of("password", violation)); // 400, compte inchangé
            } // Fin du test
            newHash = passwordEncoder.encode(request.getPassword()); // Hache la valeur brute
        } // Fin du bloc password
        userRepository.findByEmail(request.getEmail()) // Cherche le propriétaire de l'email
                .filter(other -> !other.getId().equals(id)) // Garder son propre email est autorisé
                .ifPresent(other -> { throw new EmailAlreadyUsedException(); }); // Email d'un autre compte -> 409
        user.setName(request.getName()); // Met à jour le nom
        user.setEmail(request.getEmail()); // Met à jour l'email
        user.setRole(request.getRole()); // Met à jour le rôle
        if (newHash != null) { // Mot de passe fourni
            user.setPasswordHash(newHash); // Remplace le hachage
        } // Sinon on conserve le hachage existant
        return UserResponse.from(flushOrConflict(user)); // Enregistre et détecte un conflit concurrent
    } // Fin de update

    @Transactional // Transaction
    public void delete(Long id) { // Supprime un utilisateur
        userRepository.delete(find(id)); // 404 si absent
    } // Fin de delete

    private User find(Long id) { // Cherche ou lève 404
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable")); // 404
    } // Fin de find

    private User createUser(String name, String email, String rawPassword, Role role) { // Création commune
        if (userRepository.existsByEmail(email)) { // Contrôle lisible du service
            throw new EmailAlreadyUsedException(); // 409
        } // Fin du test
        User user = new User(); // Nouvelle entité
        user.setName(name); // Nom nettoyé
        user.setEmail(email); // Email normalisé
        user.setPasswordHash(passwordEncoder.encode(rawPassword)); // Hachage BCrypt (jamais de double hachage)
        user.setRole(role); // Rôle
        return flushOrConflict(user); // Enregistre
    } // Fin de createUser

    private User flushOrConflict(User user) { // Enregistre en traduisant le conflit d'email précis
        try { // Tente l'écriture immédiate
            return userRepository.saveAndFlush(user); // saveAndFlush force l'erreur SQL maintenant
        } catch (DataIntegrityViolationException e) { // Violation d'intégrité
            if (isEmailUniqueViolation(e)) { // Seulement si c'est la contrainte d'email
                throw new EmailAlreadyUsedException(); // 409
            } // Fin du test
            throw e; // Les autres erreurs de base ne deviennent pas des conflits d'email
        } // Fin du try
    } // Fin de flushOrConflict

    private boolean isEmailUniqueViolation(Throwable error) { // Cherche la contrainte d'email dans la chaîne des causes
        for (Throwable t = error; t != null; t = t.getCause()) { // Parcourt les causes
            if (t instanceof ConstraintViolationException cve && cve.getConstraintName() != null // Nom de contrainte disponible
                    && cve.getConstraintName().toLowerCase(Locale.ROOT).contains(EMAIL_CONSTRAINT)) { // C'est la nôtre
                return true; // Conflit d'email
            } // Fin du test Hibernate
            if (t instanceof SQLException sql && "23505".equals(sql.getSQLState()) // Code PostgreSQL d'unicité violée
                    && sql.getMessage() != null && sql.getMessage().contains(EMAIL_CONSTRAINT)) { // Sur la contrainte d'email
                return true; // Conflit d'email
            } // Fin du test SQL
        } // Fin de la boucle
        return false; // Autre erreur
    } // Fin de isEmailUniqueViolation
} // Fin de la classe
