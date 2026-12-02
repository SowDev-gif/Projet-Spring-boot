package sn.isep.tprest.validation; // Package des validations

import jakarta.validation.Constraint; // Déclare une contrainte
import jakarta.validation.Payload; // Charge utile standard
import java.lang.annotation.Documented; // Apparaît dans la Javadoc
import java.lang.annotation.ElementType; // Cibles possibles
import java.lang.annotation.Retention; // Durée de vie
import java.lang.annotation.RetentionPolicy; // Politique de rétention
import java.lang.annotation.Target; // Cibles de l'annotation

@Documented // Documentée
@Constraint(validatedBy = ValidPasswordValidator.class) // Classe qui réalise le contrôle
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD, ElementType.ANNOTATION_TYPE}) // Utilisable sur champs et paramètres
@Retention(RetentionPolicy.RUNTIME) // Lue à l'exécution
public @interface ValidPassword { // Annotation @ValidPassword
    String message() default "Mot de passe invalide"; // Message par défaut
    Class<?>[] groups() default {}; // Groupes (obligatoire pour Bean Validation)
    Class<? extends Payload>[] payload() default {}; // Charge utile (obligatoire pour Bean Validation)
} // Fin de l'annotation
