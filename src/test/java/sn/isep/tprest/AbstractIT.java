package sn.isep.tprest; // Package des tests

import java.security.SecureRandom; // Aléa sûr
import java.util.Base64; // Base64
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc; // Active MockMvc avec la vraie sécurité
import org.springframework.boot.test.context.SpringBootTest; // Contexte Spring complet
import org.springframework.test.context.ActiveProfiles; // Profil de test
import org.springframework.test.context.DynamicPropertyRegistry; // Propriétés dynamiques
import org.springframework.test.context.DynamicPropertySource; // Source de propriétés dynamiques

@SpringBootTest // Démarre l'application complète
@AutoConfigureMockMvc // Fournit MockMvc (filtres de sécurité réels inclus)
@ActiveProfiles("test") // Utilise application-test.properties (PostgreSQL tp_rest_test)
abstract class AbstractIT { // Base commune des tests d'intégration
    @DynamicPropertySource // Fournit la clé JWT de test
    static void jwtSecret(DynamicPropertyRegistry registry) { // Enregistre la propriété
        registry.add("app.jwt.secret-base64", () -> { // Générée à chaque exécution : aucune clé en dur
            byte[] bytes = new byte[32]; // 32 octets
            new SecureRandom().nextBytes(bytes); // Aléatoires
            return Base64.getEncoder().encodeToString(bytes); // Base64
        }); // Fin du fournisseur
    } // Fin de jwtSecret
} // Fin de la classe
