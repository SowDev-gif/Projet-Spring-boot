package sn.isep.tprest; // Package racine de l'application

import org.springframework.boot.SpringApplication; // Permet de lancer l'application
import org.springframework.boot.autoconfigure.SpringBootApplication; // Active l'auto-configuration Spring Boot

@SpringBootApplication // Marque la classe principale (scan des composants + auto-configuration)
public class TpRestApiApplication { // Classe de démarrage
    public static void main(String[] args) { // Point d'entrée Java
        SpringApplication.run(TpRestApiApplication.class, args); // Démarre Spring et le serveur web embarqué
    } // Fin de main
} // Fin de la classe
