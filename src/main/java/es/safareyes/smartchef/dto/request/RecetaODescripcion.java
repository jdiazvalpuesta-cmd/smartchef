package es.safareyes.smartchef.dto.request;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Validador de clase: un registro de comida lleva receta o descripción libre (al menos una). */
@Documented
@Constraint(validatedBy = RecetaODescripcionValidator.class)
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RecetaODescripcion {

    String message() default "Indica una receta o una descripción libre de lo que has comido";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
