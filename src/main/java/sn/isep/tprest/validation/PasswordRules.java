package sn.isep.tprest.validation; // Package des validations

import java.nio.charset.StandardCharsets; // Pour compter les octets UTF-8

public final class PasswordRules { // Règles du mot de passe, partagées par les DTO et le service
    public static final int MIN = 8; // Longueur minimale en caractères Unicode
    public static final int MAX = 72; // Longueur maximale en caractères Unicode (limite BCrypt)

    private PasswordRules() { } // Classe utilitaire : pas d'instance

    /** Retourne le message d'erreur, ou null si le mot de passe est valide. */
    public static String violation(String password) { // Contrôle un mot de passe brut
        if (password == null) { // Valeur absente ou null
            return "Le mot de passe est obligatoire"; // Erreur
        } // Fin du test null
        int length = password.codePointCount(0, password.length()); // Compte les caractères Unicode (pas les unités UTF-16)
        if (length < MIN) { // Trop court
            return "Le mot de passe doit contenir au moins 8 caractères"; // Erreur minimum
        } // Fin du test minimum
        if (length > MAX) { // Trop long
            return "Le mot de passe ne doit pas dépasser 72 caractères"; // Erreur maximum
        } // Fin du test maximum
        if (password.getBytes(StandardCharsets.UTF_8).length > MAX) { // BCrypt ne lit que 72 octets
            return "Le mot de passe dépasse 72 octets (limite de BCrypt)"; // Erreur octets
        } // Fin du test octets
        return null; // Aucune violation : le contenu (espaces compris) n'est jamais modifié
    } // Fin de violation
} // Fin de la classe
