package es.safareyes.smartchef.dto.request;

import es.safareyes.smartchef.entity.TipoPreferencia;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record PreferenciasRequest(
        @NotNull(message = "Indica la lista de preferencias (puede estar vacía)")
        Set<TipoPreferencia> preferencias
) {
}
