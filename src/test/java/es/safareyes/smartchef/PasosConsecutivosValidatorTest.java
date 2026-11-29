package es.safareyes.smartchef;

import es.safareyes.smartchef.dto.request.PasoRequest;
import es.safareyes.smartchef.dto.request.PasosConsecutivosValidator;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasosConsecutivosValidatorTest {

    private final PasosConsecutivosValidator validador = new PasosConsecutivosValidator();

    @Test
    void aceptaPasosConsecutivosAunqueVenganDesordenados() {
        assertTrue(validador.isValid(List.of(new PasoRequest(2, "b"), new PasoRequest(1, "a"), new PasoRequest(3, "c")), null));
    }

    @Test
    void rechazaHuecos() {
        assertFalse(validador.isValid(List.of(new PasoRequest(1, "a"), new PasoRequest(3, "c")), null));
    }

    @Test
    void rechazaNumerosRepetidos() {
        assertFalse(validador.isValid(List.of(new PasoRequest(1, "a"), new PasoRequest(1, "b")), null));
    }

    @Test
    void rechazaQueNoEmpiecenEnUno() {
        assertFalse(validador.isValid(List.of(new PasoRequest(2, "b"), new PasoRequest(3, "c")), null));
    }
}
