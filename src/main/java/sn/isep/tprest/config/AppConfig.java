package sn.isep.tprest.config; // Package de configuration

import java.time.Clock; // Horloge injectable
import org.springframework.context.annotation.Bean; // Déclare un bean
import org.springframework.context.annotation.Configuration; // Classe de configuration

@Configuration // Classe de configuration Spring
public class AppConfig { // Beans généraux
    @Bean // Fournit l'horloge au JwtService
    public Clock clock() { // Horloge système
        return Clock.systemUTC(); // UTC ; remplaçable par une horloge fixe dans les tests
    } // Fin de clock
} // Fin de la classe
