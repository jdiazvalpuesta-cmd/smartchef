package es.safareyes.smartchef.controller;

import es.safareyes.smartchef.dto.request.BusquedaPorIngredientesRequest;
import es.safareyes.smartchef.dto.request.RecetaCreateRequest;
import es.safareyes.smartchef.dto.request.RecetaFiltro;
import es.safareyes.smartchef.dto.request.RecetaUpdateRequest;
import es.safareyes.smartchef.dto.response.PageResponse;
import es.safareyes.smartchef.dto.response.RecetaDetalleResponse;
import es.safareyes.smartchef.dto.response.RecetaResumenResponse;
import es.safareyes.smartchef.dto.response.RecetaSugeridaResponse;
import es.safareyes.smartchef.security.UsuarioPrincipal;
import es.safareyes.smartchef.service.RecetaService;
import es.safareyes.smartchef.service.SugerenciaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/recetas")
@RequiredArgsConstructor
@Tag(name = "Recetas", description = "Catálogo de recetas, alta, modificación, retirada y búsqueda por ingredientes")
public class RecetaController {

    private final RecetaService recetaService;
    private final SugerenciaService sugerenciaService;

    @GetMapping
    @Operation(summary = "Catálogo paginado con filtros combinables (público)",
            description = "Filtros: texto, dificultad, tiempoMax, caloriasMax, ingredienteId, vegetariana, sinGluten, "
                    + "rapida, economica. Paginación: ?page=&size=&sort=. Con sesión iniciada y sin filtros de "
                    + "preferencias se aplican las preferencias guardadas (ignorarPreferencias=true las desactiva).")
    public PageResponse<RecetaResumenResponse> catalogo(
            @ParameterObject RecetaFiltro filtro,
            @ParameterObject @PageableDefault(size = 12, sort = "creadoEn", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal UsuarioPrincipal usuario) {
        return recetaService.buscar(filtro, pageable, usuario);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle con ingredientes, pasos, coste, calorías y preferencias (público)")
    public RecetaDetalleResponse detalle(@PathVariable Long id, @AuthenticationPrincipal UsuarioPrincipal usuario) {
        return recetaService.obtener(id, usuario);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('CHEF','ADMIN')")
    @Operation(summary = "Alta de receta (CHEF)",
            description = "Coste, calorías y preferencias se calculan a partir de los ingredientes.")
    public ResponseEntity<RecetaDetalleResponse> crear(@Valid @RequestBody RecetaCreateRequest request,
                                                       @AuthenticationPrincipal UsuarioPrincipal usuario) {
        RecetaDetalleResponse creada = recetaService.crear(request, usuario);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(creada.id()).toUri();
        return ResponseEntity.created(location).body(creada);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('CHEF','ADMIN')")
    @Operation(summary = "Modificación de receta (CHEF autor o ADMIN)",
            description = "Actualización parcial. Si se envían ingredientes o pasos, la lista completa sustituye a la anterior.")
    public RecetaDetalleResponse actualizar(@PathVariable Long id,
                                            @Valid @RequestBody RecetaUpdateRequest request,
                                            @AuthenticationPrincipal UsuarioPrincipal usuario) {
        return recetaService.actualizar(id, request, usuario);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('CHEF','ADMIN')")
    @Operation(summary = "Retirar receta: baja lógica (CHEF autor o ADMIN)")
    public ResponseEntity<Void> retirar(@PathVariable Long id, @AuthenticationPrincipal UsuarioPrincipal usuario) {
        recetaService.retirar(id, usuario);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/buscar-por-ingredientes")
    @Operation(summary = "Propuestas según mi despensa o una lista de ingredientes (USUARIO)",
            description = "Solo recetas con más del 50 % de sus ingredientes disponibles, ordenadas por porcentaje "
                    + "descendente e indicando los que faltan. Los caducados no cuentan. El cuerpo es opcional.")
    public List<RecetaSugeridaResponse> buscarPorIngredientes(
            @Valid @RequestBody(required = false) BusquedaPorIngredientesRequest request,
            @AuthenticationPrincipal UsuarioPrincipal usuario) {
        return sugerenciaService.buscarPorIngredientes(usuario.getId(), request);
    }
}
