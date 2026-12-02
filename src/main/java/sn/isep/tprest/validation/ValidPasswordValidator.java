package sn.isep.tprest.validation; // Package des validations

import jakarta.validation.ConstraintValidator; // Interface de validateur
import jakarta.validation.ConstraintValidatorContext; // Contexte de validation

public class ValidPasswordValidator implements ConstraintValidator<ValidPassword, String> { // Valide un mot de passe String
    @Override // Implémente l'interface
    public boolean isValid(String value, ConstraintValidatorContext context) { // Appelée à chaque validation
        String violation = PasswordRules.violation(value); // Applique les règles communes
        if (violation == null) { // Aucune violation
            return true; // Valide
        } // Fin du test
        context.disableDefaultConstraintViolation(); // Retire le message générique
        context.buildConstraintViolationWithTemplate(violation).addConstraintViolation(); // Ajoute le message précis (sans recopier le mot de passe)
        return false; // Invalide
    } // Fin de isValid
} // Fin de la classe
