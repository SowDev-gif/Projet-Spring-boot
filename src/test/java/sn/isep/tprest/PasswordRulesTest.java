package sn.isep.tprest; // Package des tests

import static org.junit.jupiter.api.Assertions.assertEquals; // Égalité
import static org.junit.jupiter.api.Assertions.assertNotNull; // Non null
import static org.junit.jupiter.api.Assertions.assertNull; // Null

import org.junit.jupiter.api.Test; // Annotation de test
import sn.isep.tprest.dto.TextNormalizer; // Normalisation
import sn.isep.tprest.validation.PasswordRules; // Règles

class PasswordRulesTest { // Tests unitaires ciblés
    @Test // Cas limites valides
    void acceptsBoundariesAndKeepsSpaces() { // 8 et 72 caractères
        assertNull(PasswordRules.violation("a".repeat(8))); // 8 caractères
        assertNull(PasswordRules.violation("a".repeat(72))); // 72 caractères
        assertNull(PasswordRules.violation("  abc def  ")); // Espaces comptés et conservés
    } // Fin du test

    @Test // Cas invalides
    void rejectsInvalid() { // null, 7, 73
        assertNotNull(PasswordRules.violation(null)); // null
        assertNotNull(PasswordRules.violation("a".repeat(7))); // 7 caractères
        assertNotNull(PasswordRules.violation("a".repeat(73))); // 73 caractères
        assertNotNull(PasswordRules.violation("é".repeat(40))); // 40 caractères mais 80 octets
    } // Fin du test

    @Test // Normalisation
    void normalizes() { // Nom et email
        assertEquals("Clavier", TextNormalizer.name("  Clavier  ")); // Trim du nom
        assertEquals("a@b.sn", TextNormalizer.email("  A@B.Sn ")); // Trim + minuscules
        assertNull(TextNormalizer.email(null)); // null conservé
    } // Fin du test
} // Fin de la classe
