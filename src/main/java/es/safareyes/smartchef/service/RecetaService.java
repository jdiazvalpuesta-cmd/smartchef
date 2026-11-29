package es.safareyes.smartchef.service;

import es.safareyes.smartchef.dto.request.RecetaCreateRequest;
import es.safareyes.smartchef.dto.request.RecetaFiltro;
import es.safareyes.smartchef.dto.request.RecetaUpdateRequest;
import es.safareyes.smartchef.dto.response.PageResponse;
import es.safareyes.smartchef.dto.response.RecetaDetalleResponse;
import es.safareyes.smartchef.dto.response.RecetaResumenResponse;
import es.safareyes.smartchef.security.UsuarioPrincipal;
import org.springframework.data.domain.Pageable;

public interface RecetaService {

    /** Catálogo paginado. {@code usuario} puede ser null (petición anónima). */
    PageResponse<RecetaResumenResponse> buscar(RecetaFiltro filtro, Pageable pageable, UsuarioPrincipal usuario);

    RecetaDetalleResponse obtener(Long id, UsuarioPrincipal usuario);

    RecetaDetalleResponse crear(RecetaCreateRequest request, UsuarioPrincipal usuario);

    RecetaDetalleResponse actualizar(Long id, RecetaUpdateRequest request, UsuarioPrincipal usuario);

    /** Baja lógica (RN-09). */
    void retirar(Long id, UsuarioPrincipal usuario);
}
