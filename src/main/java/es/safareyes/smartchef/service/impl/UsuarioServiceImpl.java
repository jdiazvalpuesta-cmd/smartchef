package es.safareyes.smartchef.service.impl;

import es.safareyes.smartchef.dto.request.PreferenciasRequest;
import es.safareyes.smartchef.dto.response.UsuarioResponse;
import es.safareyes.smartchef.entity.Preferencia;
import es.safareyes.smartchef.entity.TipoPreferencia;
import es.safareyes.smartchef.entity.Usuario;
import es.safareyes.smartchef.exception.RecursoNoEncontradoException;
import es.safareyes.smartchef.mapper.UsuarioMapper;
import es.safareyes.smartchef.repository.PreferenciaRepository;
import es.safareyes.smartchef.repository.UsuarioRepository;
import es.safareyes.smartchef.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PreferenciaRepository preferenciaRepository;
    private final UsuarioMapper usuarioMapper;

    @Override
    public UsuarioResponse obtenerPerfil(Long usuarioId) {
        return usuarioMapper.toResponse(cargar(usuarioId));
    }

    @Override
    @Transactional
    public UsuarioResponse actualizarPreferencias(Long usuarioId, PreferenciasRequest request) {
        Usuario usuario = cargar(usuarioId);
        Set<Preferencia> nuevas = request.preferencias().isEmpty()
                ? new HashSet<>()
                : new HashSet<>(preferenciaRepository.findByCodigoIn(request.preferencias()));
        usuario.getPreferencias().clear();
        usuario.getPreferencias().addAll(nuevas);
        log.info("Usuario {} actualiza sus preferencias: {}", usuarioId, request.preferencias());
        return usuarioMapper.toResponse(usuario);
    }

    @Override
    public Set<TipoPreferencia> preferenciasDe(Long usuarioId) {
        return cargar(usuarioId).getPreferencias().stream()
                .map(Preferencia::getCodigo)
                .collect(Collectors.toSet());
    }

    private Usuario cargar(Long usuarioId) {
        return usuarioRepository.findConPreferenciasById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + usuarioId));
    }
}
