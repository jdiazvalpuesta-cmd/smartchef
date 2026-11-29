package es.safareyes.smartchef.controller;

import es.safareyes.smartchef.dto.response.ColeccionResponse;
import es.safareyes.smartchef.security.UsuarioPrincipal;
import es.safareyes.smartchef.service.ColeccionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/colecciones")
@RequiredArgsConstructor
@Tag(name = "Colecciones", description = "Mis recetas guardadas en colecciones con nombre")
public class ColeccionController {

    private final ColeccionService coleccionService;

    @GetMapping
    @Operation(summary = "Mis colecciones con sus recetas (las retiradas salen marcadas)")
    public List<ColeccionResponse> listar(@AuthenticationPrincipal UsuarioPrincipal usuario) {
        return coleccionService.listar(usuario.getId());
    }

    @PutMapping("/{nombre}/recetas/{recetaId}")
    @Operation(summary = "Guardar una receta en una colección (la crea si no existe)")
    public ColeccionResponse guardarReceta(@AuthenticationPrincipal UsuarioPrincipal usuario,
                                           @PathVariable String nombre, @PathVariable Long recetaId) {
        return coleccionService.guardarReceta(usuario.getId(), nombre, recetaId);
    }

    @DeleteMapping("/{nombre}/recetas/{recetaId}")
    @Operation(summary = "Quitar una receta de una colección")
    public ColeccionResponse quitarReceta(@AuthenticationPrincipal UsuarioPrincipal usuario,
                                          @PathVariable String nombre, @PathVariable Long recetaId) {
        return coleccionService.quitarReceta(usuario.getId(), nombre, recetaId);
    }

    @DeleteMapping("/{nombre}")
    @Operation(summary = "Borrar una colección", description = "«Favoritas» no se puede borrar (422).")
    public ResponseEntity<Void> borrar(@AuthenticationPrincipal UsuarioPrincipal usuario, @PathVariable String nombre) {
        coleccionService.borrar(usuario.getId(), nombre);
        return ResponseEntity.noContent().build();
    }
}
