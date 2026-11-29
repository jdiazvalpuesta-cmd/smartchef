package es.safareyes.smartchef.dto.request;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.List;
import java.util.Objects;

public class PasosConsecutivosValidator implements ConstraintValidator<PasosConsecutivos, List<PasoRequest>> {

    @Override
    public boolean isValid(List<PasoRequest> pasos, ConstraintValidatorContext context) {
        if (pasos == null || pasos.isEmpty()) {
            return true; // @NotEmpty se encarga de exigir al menos uno
        }
        if (pasos.stream().anyMatch(p -> p == null || p.numero() == null)) {
            return true; // los errores de cada paso los informa @Valid
        }
        List<Integer> numeros = pasos.stream().map(PasoRequest::numero).filter(Objects::nonNull).sorted().toList();
        for (int i = 0; i < numeros.size(); i++) {
            if (numeros.get(i) != i + 1) {
                return false;
            }
        }
        return true;
    }
}
