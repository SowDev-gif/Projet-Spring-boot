package sn.isep.tprest.exception; // Package des exceptions

public class EmailAlreadyUsedException extends RuntimeException { // Email déjà utilisé -> 409
    public EmailAlreadyUsedException() { // Constructeur
        super("Cet email est déjà utilisé"); // Message lisible sans donnée sensible
    } // Fin du constructeur
} // Fin de la classe
