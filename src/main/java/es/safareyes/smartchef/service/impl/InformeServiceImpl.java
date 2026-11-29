package es.safareyes.smartchef.service.impl;

import es.safareyes.smartchef.dto.response.InformePopularesResponse;
import es.safareyes.smartchef.dto.response.RecetaPopularResponse;
import es.safareyes.smartchef.exception.ParametroInvalidoException;
import es.safareyes.smartchef.repository.ColeccionRecetaRepository;
import es.safareyes.smartchef.repository.RegistroComidaRepository;
import es.safareyes.smartchef.service.InformeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InformeServiceImpl implements InformeService {

    private static final int TOP = 10;

    private final RegistroComidaRepository registroRepository;
    private final ColeccionRecetaRepository coleccionRecetaRepository;
    private final Clock clock;

    @Override
    public InformePopularesResponse recetasPopulares(LocalDate desde, LocalDate hasta) {
        LocalDate fin = hasta != null ? hasta : LocalDate.now(clock);
        LocalDate inicio = desde != null ? desde : fin.minusDays(30);
        if (inicio.isAfter(fin)) {
            throw new ParametroInvalidoException("'desde' no puede ser posterior a 'hasta'");
        }
        Pageable top = PageRequest.of(0, TOP);
        List<RecetaPopularResponse> cocinadas = registroRepository.findMasCocinadas(inicio, fin, top);
        List<RecetaPopularResponse> guardadas = coleccionRecetaRepository.findMasGuardadas(
                inicio.atStartOfDay(), fin.plusDays(1).atStartOfDay(), top);
        return new InformePopularesResponse(inicio, fin, cocinadas, guardadas);
    }
}
