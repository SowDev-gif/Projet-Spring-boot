package sn.isep.tprest.exception; // Package des exceptions

public class ResourceNotFoundException extends RuntimeException { // Ressource absente -> 404
    public ResourceNotFoundException(String message) { // Constructeur
        super(message); // Transmet le message
    } // Fin du constructeur
} // Fin de la classe
