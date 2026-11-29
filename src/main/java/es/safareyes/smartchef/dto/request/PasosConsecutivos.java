package es.safareyes.smartchef.dto.request;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Validador propio: los pasos deben numerarse 1, 2, 3... sin huecos ni repeticiones (RN-01). */
@Documented
@Constraint(validatedBy = PasosConsecutivosValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface PasosConsecutivos {

    String message() default "Los pasos deben numerarse de forma consecutiva empezando en 1, sin huecos";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
