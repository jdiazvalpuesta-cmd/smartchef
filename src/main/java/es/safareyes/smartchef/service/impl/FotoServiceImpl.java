package es.safareyes.smartchef.service.impl;

import es.safareyes.smartchef.dto.response.FotoResponse;
import es.safareyes.smartchef.entity.FotoReceta;
import es.safareyes.smartchef.entity.Receta;
import es.safareyes.smartchef.exception.PermisoDenegadoException;
import es.safareyes.smartchef.exception.RecursoNoEncontradoException;
import es.safareyes.smartchef.exception.ReglaNegocioException;
import es.safareyes.smartchef.mapper.FotoMapper;
import es.safareyes.smartchef.repository.FotoRecetaRepository;
import es.safareyes.smartchef.repository.RecetaRepository;
import es.safareyes.smartchef.security.UsuarioPrincipal;
import es.safareyes.smartchef.service.FotoDescarga;
import es.safareyes.smartchef.service.FotoService;
import es.safareyes.smartchef.service.ReglasNegocio;
import es.safareyes.smartchef.storage.ArchivoAlmacenado;
import es.safareyes.smartchef.storage.StorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Clock;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FotoServiceImpl implements FotoService {

    private final FotoRecetaRepository fotoRepository;
    private final RecetaRepository recetaRepository;
    private final StorageService storageService;
    private final FotoMapper fotoMapper;
    private final Clock clock;

    @Override
    @Transactional
    public FotoResponse subir(Long recetaId, MultipartFile archivo, boolean portada, UsuarioPrincipal usuario) {
        Receta receta = recetaRepository.findById(recetaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la receta con id " + recetaId));
        comprobarAutor(receta, usuario);

        // Una portada + hasta 4 adicionales = 5 fotos como máximo
        if (fotoRepository.countByRecetaId(recetaId) >= ReglasNegocio.MAX_FOTOS_RECETA) {
            throw new ReglaNegocioException("Una receta admite como máximo " + ReglasNegocio.MAX_FOTOS_RECETA
                    + " fotos (1 portada y 4 adicionales)");
        }

        ArchivoAlmacenado guardado = storageService.guardar(archivo);   // valida tipo, extensión y contenido
        try {
            boolean haySinPortada = fotoRepository.findByRecetaIdAndPortadaTrue(recetaId).isEmpty();
            boolean esPortada = portada || haySinPortada;               // la primera foto es siempre la portada
            if (esPortada && !haySinPortada) {
                // Solo puede haber una portada: se quita la anterior ANTES de insertar la nueva
                fotoRepository.findByRecetaIdAndPortadaTrue(recetaId).ifPresent(anterior -> {
                    anterior.setPortada(false);
                    fotoRepository.saveAndFlush(anterior);
                });
            }
            FotoReceta foto = new FotoReceta();
            foto.setReceta(receta);
            foto.setNombreOriginal(guardado.nombreOriginal());
            foto.setClaveDisco(guardado.clave());
            foto.setTipoContenido(guardado.tipoContenido());
            foto.setTamano(guardado.tamano());
            foto.setOrden(fotoRepository.maxOrden(recetaId) + 1);
            foto.setPortada(esPortada);
            foto.setSubidaEn(LocalDateTime.now(clock));
            FotoReceta persistida = fotoRepository.saveAndFlush(foto);
            log.info("Foto {} subida a la receta {} (portada={})", persistida.getId(), recetaId, esPortada);
            return fotoMapper.toResponse(persistida);
        } catch (RuntimeException e) {
            storageService.borrar(guardado.clave());                    // no dejar ficheros huérfanos
            throw e;
        }
    }

    @Override
    public FotoDescarga descargar(Long fotoId) {
        FotoReceta foto = cargar(fotoId);
        return new FotoDescarga(storageService.cargar(foto.getClaveDisco()), foto.getTipoContenido());
    }

    @Override
    @Transactional
    public void borrar(Long fotoId, UsuarioPrincipal usuario) {
        FotoReceta foto = cargar(fotoId);
        comprobarAutor(foto.getReceta(), usuario);
        Long recetaId = foto.getReceta().getId();
        boolean eraPortada = foto.isPortada();
        String clave = foto.getClaveDisco();

        fotoRepository.delete(foto);
        fotoRepository.flush();
        storageService.borrar(clave);                                   // borrar la foto borra también el fichero

        // Si se borró la portada, la siguiente foto pasa a serlo
        if (eraPortada) {
            fotoRepository.findFirstByRecetaIdAndPortadaFalseOrderByOrdenAsc(recetaId)
                    .ifPresent(siguiente -> siguiente.setPortada(true));
        }
        log.info("Foto {} de la receta {} borrada", fotoId, recetaId);
    }

    private FotoReceta cargar(Long fotoId) {
        return fotoRepository.findById(fotoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la foto con id " + fotoId));
    }

    /** Solo el chef autor (o un administrador) gestiona las fotos de una receta. */
    private void comprobarAutor(Receta receta, UsuarioPrincipal usuario) {
        if (!usuario.esAdmin() && !recetaRepository.existsByIdAndAutorId(receta.getId(), usuario.getId())) {
            throw new PermisoDenegadoException("Solo el chef autor puede gestionar las fotos de esta receta");
        }
    }
}
