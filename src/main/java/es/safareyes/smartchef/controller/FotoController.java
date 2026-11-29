package es.safareyes.smartchef.controller;

import es.safareyes.smartchef.dto.response.FotoResponse;
import es.safareyes.smartchef.security.UsuarioPrincipal;
import es.safareyes.smartchef.service.FotoDescarga;
import es.safareyes.smartchef.service.FotoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Fotos", description = "Fotos de los platos: portada obligatoria y hasta 4 adicionales")
public class FotoController {

    private final FotoService fotoService;

    @PostMapping(path = "/recetas/{id}/fotos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('CHEF','ADMIN')")
    @Operation(summary = "Subir una foto a mi receta (CHEF autor)",
            description = "multipart/form-data con el campo 'archivo' (jpeg, png o webp, máx. 5 MB). "
                    + "La primera foto es la portada; con portada=true la nueva sustituye a la anterior. "
                    + "413 si es demasiado grande, 415 si el tipo no está permitido.")
    public ResponseEntity<FotoResponse> subir(@PathVariable Long id,
                                              @RequestParam("archivo") MultipartFile archivo,
                                              @RequestParam(defaultValue = "false") boolean portada,
                                              @AuthenticationPrincipal UsuarioPrincipal usuario) {
        FotoResponse creada = fotoService.subir(id, archivo, portada, usuario);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/v1/fotos/{id}").buildAndExpand(creada.id()).toUri();
        return ResponseEntity.created(location).body(creada);
    }

    @GetMapping("/fotos/{id}")
    @SecurityRequirements
    @Operation(summary = "Descargar una foto (público)")
    public ResponseEntity<Resource> descargar(@PathVariable Long id) {
        FotoDescarga descarga = fotoService.descargar(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(descarga.tipoContenido()))
                .cacheControl(CacheControl.maxAge(1, TimeUnit.DAYS).cachePublic())
                .body(descarga.recurso());
    }

    @DeleteMapping("/fotos/{id}")
    @PreAuthorize("hasAnyRole('CHEF','ADMIN')")
    @Operation(summary = "Borrar una foto y su fichero (CHEF autor o ADMIN)")
    public ResponseEntity<Void> borrar(@PathVariable Long id, @AuthenticationPrincipal UsuarioPrincipal usuario) {
        fotoService.borrar(id, usuario);
        return ResponseEntity.noContent().build();
    }
}
