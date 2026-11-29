package es.safareyes.smartchef.dto.request;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class RecetaODescripcionValidator implements ConstraintValidator<RecetaODescripcion, RegistroComidaCreateRequest> {

    @Override
    public boolean isValid(RegistroComidaCreateRequest request, ConstraintValidatorContext context) {
        if (request == null) {
            return true;
        }
        boolean hayReceta = request.recetaId() != null;
        boolean hayDescripcion = request.descripcionLibre() != null && !request.descripcionLibre().isBlank();
        return hayReceta || hayDescripcion;
    }
}
