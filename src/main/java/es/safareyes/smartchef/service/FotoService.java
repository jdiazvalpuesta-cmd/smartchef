package es.safareyes.smartchef.service;

import es.safareyes.smartchef.dto.response.FotoResponse;
import es.safareyes.smartchef.security.UsuarioPrincipal;
import org.springframework.web.multipart.MultipartFile;

public interface FotoService {

    FotoResponse subir(Long recetaId, MultipartFile archivo, boolean portada, UsuarioPrincipal usuario);

    FotoDescarga descargar(Long fotoId);

    void borrar(Long fotoId, UsuarioPrincipal usuario);
}
