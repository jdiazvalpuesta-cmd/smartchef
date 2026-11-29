package es.safareyes.smartchef;

import es.safareyes.smartchef.dto.request.RegistroComidaCreateRequest;
import es.safareyes.smartchef.entity.MomentoComida;
import es.safareyes.smartchef.entity.RegistroComida;
import es.safareyes.smartchef.entity.Usuario;
import es.safareyes.smartchef.exception.ConflictoException;
import es.safareyes.smartchef.exception.ReglaNegocioException;
import es.safareyes.smartchef.mapper.RegistroComidaMapper;
import es.safareyes.smartchef.repository.DespensaRepository;
import es.safareyes.smartchef.repository.RecetaRepository;
import es.safareyes.smartchef.repository.RegistroComidaRepository;
import es.safareyes.smartchef.repository.UsuarioRepository;
import es.safareyes.smartchef.service.NotificacionService;
import es.safareyes.smartchef.service.impl.RegistroComidaServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistroComidaServiceImplTest {

    private static final Clock RELOJ = Clock.fixed(Instant.parse("2026-11-30T10:00:00Z"), ZoneId.of("Europe/Madrid"));
    private static final LocalDate HOY = LocalDate.of(2026, 11, 30);

    @Mock private RegistroComidaRepository registroRepository;
    @Mock private RecetaRepository recetaRepository;
    @Mock private DespensaRepository despensaRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private RegistroComidaMapper registroMapper;
    @Mock private NotificacionService notificacionService;

    private RegistroComidaServiceImpl servicio;

    @BeforeEach
    void preparar() {
        servicio = new RegistroComidaServiceImpl(registroRepository, recetaRepository, despensaRepository,
                usuarioRepository, registroMapper, notificacionService, RELOJ);
    }

    private RegistroComidaCreateRequest comidaLibre(LocalDate fecha) {
        return new RegistroComidaCreateRequest(fecha, MomentoComida.COMIDA, null, "Bocadillo", new BigDecimal("450"), 1, false);
    }

    @Test
    void duplicadoDelMismoDiaYMomentoDaConflicto() {
        when(registroRepository.existsByUsuarioIdAndFechaAndMomento(4L, HOY, MomentoComida.COMIDA)).thenReturn(true);

        assertThrows(ConflictoException.class, () -> servicio.registrar(4L, comidaLibre(HOY)));
        verify(registroRepository, never()).save(any());
    }

    @Test
    void noSePermitenFechasFuturas() {
        assertThrows(ReglaNegocioException.class, () -> servicio.registrar(4L, comidaLibre(HOY.plusDays(1))));
        verify(registroRepository, never()).save(any());
    }

    @Test
    void comidaLibreGuardaLasCaloriasIndicadas() {
        when(registroRepository.existsByUsuarioIdAndFechaAndMomento(4L, HOY, MomentoComida.COMIDA)).thenReturn(false);
        when(usuarioRepository.getReferenceById(4L)).thenReturn(new Usuario());
        when(registroRepository.save(any(RegistroComida.class))).thenAnswer(i -> i.getArgument(0));

        servicio.registrar(4L, comidaLibre(HOY));

        ArgumentCaptor<RegistroComida> captor = ArgumentCaptor.forClass(RegistroComida.class);
        verify(registroRepository).save(captor.capture());
        assertEquals(new BigDecimal("450"), captor.getValue().getCalorias());
        assertEquals("Bocadillo", captor.getValue().getDescripcionLibre());
    }
}
