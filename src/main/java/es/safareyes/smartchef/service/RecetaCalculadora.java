package es.safareyes.smartchef.service;

import es.safareyes.smartchef.entity.Ingrediente;
import es.safareyes.smartchef.entity.Receta;
import es.safareyes.smartchef.entity.RecetaIngrediente;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * RN-02: coste y calorías por ración, vegetariana y sin gluten SALEN de los ingredientes.
 * Nunca se aceptan desde el cliente.
 */
@Component
public class RecetaCalculadora {

    public void recalcular(Receta receta) {
        BigDecimal calorias = BigDecimal.ZERO;
        BigDecimal coste = BigDecimal.ZERO;
        boolean vegetariana = true;
        boolean sinGluten = true;

        for (RecetaIngrediente linea : receta.getIngredientes()) {
            Ingrediente ingrediente = linea.getIngrediente();
            calorias = calorias.add(linea.getCantidad().multiply(ingrediente.getCaloriasPorUnidad()));
            coste = coste.add(linea.getCantidad().multiply(ingrediente.getPrecioPorUnidad()));
            vegetariana &= ingrediente.isVegetariano();
            sinGluten &= ingrediente.isSinGluten();
        }

        BigDecimal raciones = BigDecimal.valueOf(receta.getRaciones());
        receta.setCaloriasPorRacion(calorias.divide(raciones, 2, RoundingMode.HALF_UP));
        receta.setCostePorRacion(coste.divide(raciones, 2, RoundingMode.HALF_UP));
        receta.setVegetariana(vegetariana && !receta.getIngredientes().isEmpty());
        receta.setSinGluten(sinGluten && !receta.getIngredientes().isEmpty());
    }
}
