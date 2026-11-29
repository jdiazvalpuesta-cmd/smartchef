package es.safareyes.smartchef;

import es.safareyes.smartchef.entity.Ingrediente;
import es.safareyes.smartchef.entity.Receta;
import es.safareyes.smartchef.entity.RecetaIngrediente;
import es.safareyes.smartchef.service.RecetaCalculadora;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecetaCalculadoraTest {

    private final RecetaCalculadora calculadora = new RecetaCalculadora();

    private Ingrediente ingrediente(String calorias, String precio, boolean vegetariano, boolean sinGluten) {
        Ingrediente i = new Ingrediente();
        i.setCaloriasPorUnidad(new BigDecimal(calorias));
        i.setPrecioPorUnidad(new BigDecimal(precio));
        i.setVegetariano(vegetariano);
        i.setSinGluten(sinGluten);
        return i;
    }

    private void anadir(Receta receta, Ingrediente ingrediente, String cantidad) {
        RecetaIngrediente linea = new RecetaIngrediente();
        linea.setReceta(receta);
        linea.setIngrediente(ingrediente);
        linea.setCantidad(new BigDecimal(cantidad));
        receta.getIngredientes().add(linea);
    }

    @Test
    void calculaCosteCaloriasYPreferenciasPorRacion() {
        Receta receta = new Receta();
        receta.setRaciones(2);
        anadir(receta, ingrediente("2.0000", "0.0100", true, true), "200");    // 400 kcal, 2,00 €
        anadir(receta, ingrediente("1.0000", "0.0200", true, true), "100");    // 100 kcal, 2,00 €

        calculadora.recalcular(receta);

        assertEquals(new BigDecimal("250.00"), receta.getCaloriasPorRacion());
        assertEquals(new BigDecimal("2.00"), receta.getCostePorRacion());
        assertTrue(receta.isVegetariana());
        assertTrue(receta.isSinGluten());
    }

    @Test
    void unSoloIngredienteNoVegetarianoQuitaLaEtiqueta() {
        Receta receta = new Receta();
        receta.setRaciones(1);
        anadir(receta, ingrediente("1.0000", "0.0100", true, true), "100");
        anadir(receta, ingrediente("1.2000", "0.0070", false, false), "100");

        calculadora.recalcular(receta);

        assertFalse(receta.isVegetariana());
        assertFalse(receta.isSinGluten());
    }
}
