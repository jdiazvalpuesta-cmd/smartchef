package es.safareyes.smartchef.controller;

import es.safareyes.smartchef.dto.request.CerrarListaCompraRequest;
import es.safareyes.smartchef.dto.request.ListaCompraDesdeRecetaRequest;
import es.safareyes.smartchef.dto.response.ListaCompraResponse;
import es.safareyes.smartchef.security.UsuarioPrincipal;
import es.safareyes.smartchef.service.ListaCompraService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/listas-compra")
@RequiredArgsConstructor
@Tag(name = "Listas de la compra", description = "Lista abierta generada desde recetas; al cerrarla pasa a la despensa")
public class ListaCompraController {

    private final ListaCompraService listaCompraService;

    @PostMapping("/desde-receta")
    @Operation(summary = "Añadir a mi lista abierta lo que falta para una receta",
            description = "Escala a las raciones pedidas, resta lo que hay en la despensa (sin caducados) y suma a la "
                    + "lista abierta agrupando por ingrediente. Si no hay lista abierta, la crea.")
    public ListaCompraResponse desdeReceta(@AuthenticationPrincipal UsuarioPrincipal usuario,
                                           @Valid @RequestBody ListaCompraDesdeRecetaRequest request) {
        return listaCompraService.anadirDesdeReceta(usuario.getId(), request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver una de mis listas de la compra")
    public ListaCompraResponse obtener(@AuthenticationPrincipal UsuarioPrincipal usuario, @PathVariable Long id) {
        return listaCompraService.obtener(usuario.getId(), id);
    }

    @PatchMapping("/{id}/cerrar")
    @Operation(summary = "Cerrar mi lista y pasar lo comprado a la despensa",
            description = "El cuerpo es opcional: lineasCompradasIds indica qué líneas se han comprado; "
                    + "sin cuerpo se consideran compradas todas.")
    public ListaCompraResponse cerrar(@AuthenticationPrincipal UsuarioPrincipal usuario,
                                      @PathVariable Long id,
                                      @RequestBody(required = false) CerrarListaCompraRequest request) {
        return listaCompraService.cerrar(usuario.getId(), id, request);
    }
}
