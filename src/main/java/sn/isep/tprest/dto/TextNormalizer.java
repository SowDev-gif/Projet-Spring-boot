package sn.isep.tprest.dto; // Package des DTO

import java.util.Locale; // Locale indépendante de la langue système

public final class TextNormalizer { // Nettoyage des textes avant validation
    public static final String EMAIL_REGEX = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"; // Exige un domaine avec un point

    private TextNormalizer() { } // Classe utilitaire

    public static String name(String value) { // Nettoie un nom
        return value == null ? null : value.strip(); // Retire les espaces aux extrémités, garde null
    } // Fin de name

    public static String email(String value) { // Normalise un email
        return value == null ? null : value.strip().toLowerCase(Locale.ROOT); // Trim + minuscules indépendantes de la langue (évite le bug turc)
    } // Fin de email
} // Fin de la classe
