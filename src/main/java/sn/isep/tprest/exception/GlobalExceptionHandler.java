package sn.isep.tprest.exception; // Package des exceptions

import java.util.LinkedHashMap; // Map ordonnée
import java.util.Map; // Map
import org.slf4j.Logger; // Journalisation
import org.slf4j.LoggerFactory; // Fabrique de loggers
import org.springframework.beans.TypeMismatchException; // Identifiant non convertible
import org.springframework.http.HttpHeaders; // En-têtes HTTP
import org.springframework.http.HttpStatus; // Statuts HTTP
import org.springframework.http.HttpStatusCode; // Code HTTP générique
import org.springframework.http.ResponseEntity; // Réponse HTTP
import org.springframework.http.converter.HttpMessageNotReadableException; // JSON illisible
import org.springframework.web.bind.MethodArgumentNotValidException; // Validation @Valid échouée
import org.springframework.web.bind.annotation.ExceptionHandler; // Méthode de gestion d'erreur
import org.springframework.web.bind.annotation.RestControllerAdvice; // Gestionnaire global
import org.springframework.web.context.request.ServletWebRequest; // Accès à la requête servlet
import org.springframework.web.context.request.WebRequest; // Requête générique
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler; // Base qui gère les erreurs Spring MVC

@RestControllerAdvice // Intercepte les exceptions de tous les contrôleurs
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler { // Centralise toutes les erreurs au même format

    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class); // Logger

    private static String path(WebRequest request) { // Extrait le chemin de la requête
        return request instanceof ServletWebRequest s ? s.getRequest().getRequestURI() : null; // URI ou null
    } // Fin de path

    private static ResponseEntity<Object> build(int status, String message, Map<String, String> errors, WebRequest request) { // Fabrique la réponse
        return ResponseEntity.status(status).body(new ApiError(status, message, errors, path(request))); // Corps JSON commun
    } // Fin de build

    @Override // Surcharge : @Valid a échoué
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) { // 400
        Map<String, String> errors = new LinkedHashMap<>(); // Erreurs par champ
        ex.getBindingResult().getFieldErrors().forEach(fe -> errors.putIfAbsent(fe.getField(), fe.getDefaultMessage())); // Règle violée, sans recopier la valeur
        return build(400, "Données invalides", errors, request); // Réponse 400
    } // Fin de la méthode

    @Override // Surcharge : JSON illisible, rôle inconnu, champ interdit
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) { // 400
        return build(400, "Corps JSON illisible ou non conforme", null, request); // Aucun détail interne
    } // Fin de la méthode

    @Override // Surcharge : identifiant non convertible (ex : /api/products/abc)
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) { // 400
        return build(400, "Identifiant mal formé", null, request); // Réponse 400
    } // Fin de la méthode

    @Override // Surcharge : toutes les autres erreurs Spring MVC (404 route, 405, 415...)
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers, HttpStatusCode statusCode, WebRequest request) { // Format commun
        String message = statusCode.value() == 404 ? "Ressource introuvable" : "Requête invalide"; // Message simple
        return build(statusCode.value(), message, null, request); // Réponse avec le statut d'origine
    } // Fin de la méthode

    @ExceptionHandler(ValidationFailedException.class) // Validation du service
    public ResponseEntity<Object> handleValidation(ValidationFailedException ex, WebRequest request) { // 400
        return build(400, "Données invalides", ex.getErrors(), request); // Réponse 400
    } // Fin de la méthode

    @ExceptionHandler(ResourceNotFoundException.class) // Ressource absente
    public ResponseEntity<Object> handleNotFound(ResourceNotFoundException ex, WebRequest request) { // 404
        return build(404, ex.getMessage(), null, request); // Réponse 404
    } // Fin de la méthode

    @ExceptionHandler(EmailAlreadyUsedException.class) // Conflit d'email
    public ResponseEntity<Object> handleConflict(EmailAlreadyUsedException ex, WebRequest request) { // 409
        return build(409, ex.getMessage(), Map.of("email", "Cet email est déjà utilisé"), request); // Réponse 409
    } // Fin de la méthode

    @ExceptionHandler(InvalidCredentialsException.class) // Connexion incorrecte
    public ResponseEntity<Object> handleCredentials(InvalidCredentialsException ex, WebRequest request) { // 401
        return build(401, ex.getMessage(), null, request); // Réponse 401
    } // Fin de la méthode

    @ExceptionHandler(Exception.class) // Filet de sécurité : toute autre erreur
    public ResponseEntity<Object> handleOther(Exception ex, WebRequest request) { // 500
        LOG.error("Erreur interne non gérée : {}", ex.getClass().getName()); // Journalise seulement le type (pas de détail sensible)
        return build(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Erreur interne du serveur", null, request); // Aucune trace exposée
    } // Fin de la méthode
} // Fin de la classe
