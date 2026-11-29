package es.safareyes.smartchef.service.impl;

import es.safareyes.smartchef.entity.Receta;
import es.safareyes.smartchef.entity.TipoNotificacion;
import es.safareyes.smartchef.entity.TipoRecurso;
import es.safareyes.smartchef.repository.DespensaRepository;
import es.safareyes.smartchef.repository.RecetaRepository;
import es.safareyes.smartchef.repository.projection.CaducidadView;
import es.safareyes.smartchef.service.CaducidadService;
import es.safareyes.smartchef.service.NotificacionService;
import es.safareyes.smartchef.service.ReglasNegocio;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CaducidadServiceImpl implements CaducidadService {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM");

    private final DespensaRepository despensaRepository;
    private final RecetaRepository recetaRepository;
    private final NotificacionService notificacionService;
    private final Clock clock;

    @Override
    @Transactional
    public int avisarProximasCaducidades() {
        LocalDate hoy = LocalDate.now(clock);
        List<CaducidadView> proximos = despensaRepository.findCaducidades(hoy, hoy.plusDays(ReglasNegocio.DIAS_AVISO_CADUCIDAD));
        int nuevos = 0;
        for (CaducidadView item : proximos) {
            // Idempotente: la clave identifica "este ingrediente de esta despensa con esta fecha de caducidad"
            String clave = "CAD:" + item.getDespensaId() + ":" + item.getFechaCaducidad();
            String mensaje = "Tu ingrediente «" + item.getIngredienteNombre() + "» caduca el "
                    + item.getFechaCaducidad().format(FORMATO) + "." + sugerencia(item.getIngredienteId());
            boolean creada = notificacionService.crearUnaVez(item.getUsuarioId(), TipoNotificacion.CADUCIDAD_PROXIMA,
                    mensaje, TipoRecurso.DESPENSA, item.getDespensaId(), clave);
            if (creada) {
                nuevos++;
            }
        }
        log.info("Avisos de caducidad: {} ingredientes próximos a caducar, {} avisos nuevos", proximos.size(), nuevos);
        return nuevos;
    }

    @Override
    @Transactional
    public int purgarCaducados() {
        LocalDate limite = LocalDate.now(clock).minusDays(ReglasNegocio.DIAS_PURGA_CADUCADOS);
        int borrados = despensaRepository.eliminarCaducadosAntesDe(limite);   // Q4
        log.info("Purga de despensa: {} ingredientes caducados antes del {} eliminados", borrados, limite);
        return borrados;
    }

    /** Sugiere una receta activa que use el ingrediente que va a caducar. */
    private String sugerencia(Long ingredienteId) {
        List<Receta> recetas = recetaRepository.findActivasConIngrediente(ingredienteId, PageRequest.of(0, 1));
        return recetas.isEmpty() ? "" : " Prueba la receta «" + recetas.get(0).getTitulo() + "».";
    }
}
