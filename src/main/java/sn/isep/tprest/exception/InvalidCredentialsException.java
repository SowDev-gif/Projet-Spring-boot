package sn.isep.tprest.exception; // Package des exceptions

public class InvalidCredentialsException extends RuntimeException { // Connexion incorrecte -> 401
    public InvalidCredentialsException() { // Constructeur
        super("Identifiants invalides"); // Message générique identique pour email inconnu et mauvais mot de passe
    } // Fin du constructeur
} // Fin de la classe
