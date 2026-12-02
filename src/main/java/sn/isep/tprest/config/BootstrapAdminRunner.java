package sn.isep.tprest.config; // Package de configuration

import jakarta.validation.ConstraintViolation; // Violation de validation
import jakarta.validation.Validator; // Validateur Bean Validation
import java.util.Set; // Ensemble
import java.util.stream.Collectors; // Collecteurs
import org.slf4j.Logger; // Journalisation
import org.slf4j.LoggerFactory; // Fabrique de loggers
import org.springframework.beans.factory.annotation.Value; // Lecture des propriétés
import org.springframework.boot.CommandLineRunner; // Code exécuté au démarrage
import org.springframework.context.annotation.Profile; // Activation par profil
import org.springframework.stereotype.Component; // Bean
import sn.isep.tprest.dto.AdminCreateUserRequest; // DTO de création
import sn.isep.tprest.entity.Role; // Rôles
import sn.isep.tprest.exception.EmailAlreadyUsedException; // Email pris
import sn.isep.tprest.service.UserService; // Service

@Component // Bean Spring
@Profile("bootstrap") // Désactivé par défaut : actif seulement avec SPRING_PROFILES_ACTIVE=tp,bootstrap
public class BootstrapAdminRunner implements CommandLineRunner { // Crée le premier ADMIN au démarrage
    private static final Logger LOG = LoggerFactory.getLogger(BootstrapAdminRunner.class); // Logger
    private final UserService userService; // Service métier
    private final Validator validator; // Mêmes validations que les autres créations
    private final String name; // Nom de l'admin
    private final String email; // Email de l'admin
    private final String password; // Mot de passe temporaire (jamais journalisé)

    public BootstrapAdminRunner(UserService userService, Validator validator, // Dépendances
                                @Value("${BOOTSTRAP_ADMIN_NAME}") String name, // Variable temporaire obligatoire
                                @Value("${BOOTSTRAP_ADMIN_EMAIL}") String email, // Variable temporaire obligatoire
                                @Value("${BOOTSTRAP_ADMIN_PASSWORD}") String password) { // Variable temporaire obligatoire
        this.userService = userService; // Mémorise le service
        this.validator = validator; // Mémorise le validateur
        this.name = name; // Mémorise le nom
        this.email = email; // Mémorise l'email
        this.password = password; // Mémorise le mot de passe
    } // Fin du constructeur

    @Override // Implémente CommandLineRunner
    public void run(String... args) { // Exécuté une fois au démarrage
        AdminCreateUserRequest request = new AdminCreateUserRequest(name, email, password, Role.ADMIN); // Normalise nom et email
        Set<ConstraintViolation<AdminCreateUserRequest>> violations = validator.validate(request); // Mêmes règles que l'API
        if (!violations.isEmpty()) { // Données invalides
            String details = violations.stream().map(v -> v.getPropertyPath() + " : " + v.getMessage()).sorted().collect(Collectors.joining(" ; ")); // Messages sans valeurs
            throw new IllegalStateException("Initialisation arrêtée : données invalides (" + details + ")"); // Arrête le démarrage
        } // Fin du test
        try { // Tente la création
            boolean created = userService.bootstrapAdmin(request); // Crée seulement si aucun ADMIN n'existe
            LOG.info(created ? "Premier ADMIN créé. Arrêtez l'application, retirez le profil bootstrap et ses variables, puis redémarrez avec tp seul." // Succès
                    : "Un ADMIN existe déjà : aucun compte modifié."); // Rien à faire
        } catch (EmailAlreadyUsedException e) { // Email déjà attribué
            throw new IllegalStateException("Initialisation arrêtée : l'email choisi est déjà pris par un compte existant. Aucun compte n'a été promu ni modifié."); // Message explicite
        } // Fin du try
    } // Fin de run
} // Fin de la classe
