package es.safareyes.smartchef.controller;

import es.safareyes.smartchef.dto.request.IngredienteRequest;
import es.safareyes.smartchef.dto.request.IngredienteUpdateRequest;
import es.safareyes.smartchef.dto.response.IngredienteResponse;
import es.safareyes.smartchef.dto.response.PageResponse;
import es.safareyes.smartchef.service.IngredienteService;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/ingredientes")
@RequiredArgsConstructor
@Tag(name = "Ingredientes", description = "Catálogo común de ingredientes")
public class IngredienteController {

    private final IngredienteService ingredienteService;

    @GetMapping
    @Operation(summary = "Catálogo de ingredientes paginado, con búsqueda por texto (público)")
    public PageResponse<IngredienteResponse> listar(
            @RequestParam(required = false) String texto,
            @ParameterObject @PageableDefault(size = 20, sort = "nombre", direction = Sort.Direction.ASC) Pageable pageable) {
        return ingredienteService.buscar(texto, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de un ingrediente (público)")
    public IngredienteResponse detalle(@PathVariable Long id) {
        return ingredienteService.obtener(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('CHEF','ADMIN')")
    @Operation(summary = "Añadir un ingrediente al catálogo (CHEF, ADMIN)")
    public ResponseEntity<IngredienteResponse> crear(@Valid @RequestBody IngredienteRequest request) {
        IngredienteResponse creado = ingredienteService.crear(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(creado.id()).toUri();
        return ResponseEntity.created(location).body(creado);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Modificar un ingrediente (ADMIN)",
            description = "Recalcula el coste, las calorías y las preferencias de las recetas que lo usan.")
    public IngredienteResponse actualizar(@PathVariable Long id, @Valid @RequestBody IngredienteUpdateRequest request) {
        return ingredienteService.actualizar(id, request);
    }
}
