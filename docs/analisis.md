# Análisis de SmartChef

Fuente: historia de Julián, primera reunión y reunión de requisitos (sección 6 del enunciado).

## 1. Sustantivos → entidades

| Sustantivo del texto | Entidad / tabla | Notas |
|---|---|---|
| persona registrada, chef, equipo | `Usuario` (`usuarios`) | Rol ADMIN, CHEF o USUARIO |
| preferencias (vegetariano, sin gluten, rápido, económico) | `Preferencia` (`preferencias`) | Catálogo de 4 valores; N:M con usuario |
| ingrediente (catálogo común) | `Ingrediente` | Unidad, calorías y precio por unidad, vegetariano, sin gluten |
| receta | `Receta` | Título, descripción, tiempo, raciones, dificultad, autor |
| ingredientes con su cantidad | `RecetaIngrediente` | N:M receta–ingrediente **con atributo** `cantidad` |
| pasos en orden | `Paso` | 1:N, numerados sin huecos |
| fotos de platos | `FotoReceta` | Portada + hasta 4; solo metadatos, fichero en disco |
| qué tengo en casa | `Despensa` | Persona + ingrediente + cantidad + caducidad (opcional) |
| lista de la compra | `ListaCompra` + `LineaListaCompra` | Estado ABIERTA / CERRADA; una abierta por persona |
| colecciones («Favoritas», «Para el táper») | `Coleccion` + `ColeccionReceta` | N:M colección–receta con tabla intermedia |
| qué cocino cada día | `RegistroComida` | Día + momento; la receta es opcional (comida libre) |
| aviso de caducidad, resumen semanal | `Notificacion` | Con clave de idempotencia |

## 2. Atributos y restricciones relevantes

* **Usuario:** nombre, email (único, sin distinguir mayúsculas), contraseña (BCrypt), rol, auditoría.
* **Ingrediente:** nombre único; unidad ∈ {GRAMOS, MILILITROS, UNIDADES}; calorías y precio **por unidad de medida**
  (`NUMERIC(10,4)`, porque 1 g cuesta fracciones de céntimo); `vegetariano`, `sin_gluten`.
* **Receta:** `tiempo_preparacion > 0`; `raciones` entre 1 y 12; dificultad ∈ {FACIL, MEDIA, DIFICIL}; `activa` (baja lógica);
  campos **calculados**: `calorias_por_racion`, `coste_por_racion`, `vegetariana`, `sin_gluten`.
* **RecetaIngrediente:** `cantidad > 0`; único (receta, ingrediente); de 1 a 30 por receta (RN-01, en el DTO).
* **Paso:** único (receta, número); numeración consecutiva desde 1 (validador propio).
* **FotoReceta:** `clave_disco` UUID único; tipo ∈ {jpeg, png, webp}; tamaño ≤ 5 MB; una sola portada por receta
  (índice único parcial); máximo 5 fotos por receta (servicio).
* **Despensa:** única (persona, ingrediente); `cantidad > 0` (con 0 se borra la fila); `fecha_caducidad` **admite NULL**.
* **ListaCompra:** una sola `ABIERTA` por persona (índice único parcial); `cerrada_en` obligatoria si está CERRADA.
* **Coleccion:** nombre único por persona sin distinguir mayúsculas; `favoritas` solo puede ser «Favoritas».
* **RegistroComida:** único (persona, fecha, momento); `receta_id` **admite NULL**; debe haber receta **o** descripción libre.
* **Notificacion:** tipo (enum), mensaje, recurso relacionado, leída, fecha y `clave` única por persona.

## 3. Relaciones y cardinalidad

| Relación | Cardinalidad | Tipo |
|---|---|---|
| Usuario (chef) — Receta | 1 : N | 1:N |
| Receta — Paso | 1 : N | 1:N (composición) |
| Receta — FotoReceta | 1 : N (máx. 5) | 1:N |
| Receta — Ingrediente | N : M con `cantidad` | N:M con tabla intermedia propia |
| Usuario — Preferencia | N : M | N:M (`usuarios_preferencias`) |
| Usuario — Ingrediente (despensa) | N : M con cantidad y caducidad | N:M con atributos |
| Usuario — ListaCompra — Línea — Ingrediente | 1:N, 1:N, N:1 | |
| Usuario — Coleccion — Receta | 1:N y N:M | `colecciones_recetas` |
| Usuario — RegistroComida — Receta | 1:N y N:1 **opcional** | FK que admite NULL |
| Usuario — Notificacion | 1 : N | |

## 4. Reglas de negocio que afectan a los datos

* RN-01: 1–30 ingredientes, ≥ 1 paso numerado sin huecos, tiempo > 0, 1–12 raciones.
* RN-02: vegetariana / sin gluten / rápida (≤ 30 min) / económica (≤ 2,50 €/ración) **se calculan**; coste y calorías por ración salen de los ingredientes.
* RN-03: las preferencias del perfil se aplican por defecto en las búsquedas.
* RN-04: búsqueda por ingredientes: solo > 50 % de coincidencia, orden por porcentaje, sin contar caducados.
* RN-05/06: lista de la compra: escalar, restar despensa, sumar a la abierta; cerrar pasa lo comprado a la despensa.
* RN-07: un registro por día y momento (409); sin fechas futuras; descontar de la despensa sin bajar de cero.
* RN-08: «Favoritas» se crea al registrarse y no se borra; sin recetas repetidas en una colección.
* RN-09: baja lógica de recetas; se siguen viendo en colecciones e historial, marcadas como retiradas.
* RN-10: solo el chef autor o un ADMIN modifica o retira una receta (403).

## 5. Decisiones de modelado

* **Desnormalización justificada:** `calorias_por_racion`, `coste_por_racion`, `vegetariana` y `sin_gluten` se guardan en `recetas`
  aunque salen de los ingredientes. Motivo: el catálogo se filtra y pagina con una sola consulta (Specification) y
  calcularlos en cada búsqueda obligaría a agrupar todos los ingredientes. Nunca se aceptan del cliente y se recalculan
  al crear/modificar la receta y al modificar un ingrediente.
* **Claves sustitutas** (`id` identidad) también en las tablas intermedias, con restricción `UNIQUE` sobre el par de claves
  foráneas. Simplifica el mapeo JPA y los borrados por `orphanRemoval`.
* **Foto de portada:** no hay columna en `recetas` (evita una FK circular); se marca con `portada = TRUE` y un índice único parcial.
