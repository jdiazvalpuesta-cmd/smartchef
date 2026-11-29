package es.safareyes.smartchef.mapper;

import es.safareyes.smartchef.dto.request.PasoRequest;
import es.safareyes.smartchef.dto.request.RecetaCreateRequest;
import es.safareyes.smartchef.dto.request.RecetaIngredienteRequest;
import es.safareyes.smartchef.dto.request.RecetaUpdateRequest;
import es.safareyes.smartchef.dto.response.PasoResponse;
import es.safareyes.smartchef.dto.response.RecetaDetalleResponse;
import es.safareyes.smartchef.dto.response.RecetaIngredienteResponse;
import es.safareyes.smartchef.dto.response.RecetaResumenResponse;
import es.safareyes.smartchef.entity.Paso;
import es.safareyes.smartchef.entity.Receta;
import es.safareyes.smartchef.entity.RecetaIngrediente;
import es.safareyes.smartchef.service.ReglasNegocio;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

/** Usa FotoMapper para convertir la lista de fotos de la receta (uses = ...). */
@Mapper(componentModel = "spring", uses = FotoMapper.class)
public interface RecetaMapper {

    // ---------- entidad -> respuesta ----------

    @Mapping(target = "autorNombre", source = "autor.nombre")
    @Mapping(target = "rapida", source = "tiempoPreparacion", qualifiedByName = "esRapida")
    @Mapping(target = "economica", source = "costePorRacion", qualifiedByName = "esEconomica")
    RecetaResumenResponse toResumen(Receta receta);

    List<RecetaResumenResponse> toResumenList(List<Receta> recetas);

    @Mapping(target = "autorNombre", source = "autor.nombre")
    @Mapping(target = "rapida", source = "tiempoPreparacion", qualifiedByName = "esRapida")
    @Mapping(target = "economica", source = "costePorRacion", qualifiedByName = "esEconomica")
    RecetaDetalleResponse toDetalle(Receta receta);

    @Mapping(target = "ingredienteId", source = "ingrediente.id")
    @Mapping(target = "nombre", source = "ingrediente.nombre")
    @Mapping(target = "unidad", source = "ingrediente.unidad")
    RecetaIngredienteResponse toIngredienteResponse(RecetaIngrediente recetaIngrediente);

    List<RecetaIngredienteResponse> toIngredienteResponses(Collection<RecetaIngrediente> recetaIngredientes);

    PasoResponse toPasoResponse(Paso paso);

    // ---------- petición -> entidad ----------

    // Los campos calculados por el servicio (coste, calorías, preferencias) se ignoran
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "autor", ignore = true)
    @Mapping(target = "ingredientes", ignore = true)
    @Mapping(target = "pasos", ignore = true)
    @Mapping(target = "fotos", ignore = true)
    @Mapping(target = "fotoPortadaId", ignore = true)
    @Mapping(target = "caloriasPorRacion", ignore = true)
    @Mapping(target = "costePorRacion", ignore = true)
    @Mapping(target = "vegetariana", ignore = true)
    @Mapping(target = "sinGluten", ignore = true)
    @Mapping(target = "activa", ignore = true)
    @Mapping(target = "creadoEn", ignore = true)
    @Mapping(target = "actualizadoEn", ignore = true)
    Receta toEntity(RecetaCreateRequest request);

    // Actualización parcial: los null no pisan el valor actual; ingredientes y pasos los gestiona el servicio
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "autor", ignore = true)
    @Mapping(target = "ingredientes", ignore = true)
    @Mapping(target = "pasos", ignore = true)
    @Mapping(target = "fotos", ignore = true)
    @Mapping(target = "fotoPortadaId", ignore = true)
    @Mapping(target = "caloriasPorRacion", ignore = true)
    @Mapping(target = "costePorRacion", ignore = true)
    @Mapping(target = "vegetariana", ignore = true)
    @Mapping(target = "sinGluten", ignore = true)
    @Mapping(target = "activa", ignore = true)
    @Mapping(target = "creadoEn", ignore = true)
    @Mapping(target = "actualizadoEn", ignore = true)
    void actualizar(RecetaUpdateRequest request, @MappingTarget Receta receta);

    // Crea un Ingrediente "esqueleto" solo con el id; el servicio lo sustituye por el real
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "receta", ignore = true)
    @Mapping(target = "ingrediente.id", source = "ingredienteId")
    RecetaIngrediente toRecetaIngrediente(RecetaIngredienteRequest request);

    List<RecetaIngrediente> toRecetaIngredientes(List<RecetaIngredienteRequest> requests);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "receta", ignore = true)
    Paso toPaso(PasoRequest request);

    List<Paso> toPasos(List<PasoRequest> requests);

    // ---------- reglas de preferencias calculadas (RN-02) ----------

    @Named("esRapida")
    default boolean esRapida(Integer tiempoPreparacion) {
        return tiempoPreparacion != null && tiempoPreparacion <= ReglasNegocio.MINUTOS_MAX_RAPIDA;
    }

    @Named("esEconomica")
    default boolean esEconomica(BigDecimal costePorRacion) {
        return costePorRacion != null && costePorRacion.compareTo(ReglasNegocio.COSTE_MAX_ECONOMICA) <= 0;
    }
}
