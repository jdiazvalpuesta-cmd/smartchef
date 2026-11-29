# Tareas programadas de SmartChef

Las tareas viven en `scheduler/SmartChefScheduler.java`. **No contienen lógica**: llaman a los servicios
`CaducidadService` y `RegistroComidaService`, que son **idempotentes**.

| Tarea | Cron por defecto (`application.yml`) | Qué hace | Servicio |
|---|---|---|---|
| `tareaCaducidad` | `0 0 9 * * *` (cada día, 09:00) | Avisa de los ingredientes que caducan en 2 días o menos, sugiriendo una receta que los use, y elimina de la despensa lo caducado hace más de 7 días | `CaducidadService` |
| `tareaResumenSemanal` | `0 0 9 * * MON` (cada lunes, 09:00) | Envía a cada persona con comidas registradas un resumen de la semana anterior (comidas y kcal) | `RegistroComidaService.enviarResumenesSemanales()` |

Las expresiones cron están en `app.scheduling.*` de `application.yml`. El perfil `dev`
(`application-dev.yml`) las acorta a **1 minuto** para poder probarlas sin esperar.

## Idempotencia (si la tarea corre dos veces, no duplica nada)

* **Avisos de caducidad:** la notificación guarda en BD una `clave` = `CAD:<despensaId>:<fechaCaducidad>`. Antes de crearla se
  comprueba `existsByUsuarioIdAndClave`, y además hay un índice único parcial `uq_notificacion_clave (usuario_id, clave)`.
* **Resumen semanal:** clave `RESUMEN:<lunes de la semana>`; una sola notificación por persona y semana.
* **Purga de caducados:** un `DELETE` repetido no borra nada la segunda vez.
* **Receta retirada en una colección:** clave `RETIRADA:<recetaId>`.

## Cómo probarlas con el perfil `dev`

1. Arranca con el perfil dev:
   ```bash
   docker compose up -d
   set -a; source .env; set +a
   SPRING_PROFILES_ACTIVE=dev ./mvnw spring-boot:run
   ```
2. Los datos de `data.sql` ya incluyen casos para la tarea de caducidad (fechas relativas a hoy):
   * Julián (id 4): huevos que caducan en 2 días → aviso; leche caducada hace 3 días (no se borra todavía);
     queso caducado hace 10 días → **lo elimina la purga**.
   * Ana (id 5): pechuga de pollo que caduca mañana, tomate en 3 días.
3. Espera 1 minuto y mira el log: aparecen las líneas `[TAREA] Caducidad de la despensa: fin (N avisos nuevos, M eliminados)`.
4. Inicia sesión como `julian@smartchef.es` y llama a `GET /api/v1/notificaciones` → verás los avisos nuevos.
5. **Comprueba la idempotencia:** espera otro minuto. En el log verás `0 avisos nuevos, 0 eliminados` y el número de
   notificaciones no cambia.
6. Para el resumen semanal: tras 1 minuto, `GET /api/v1/notificaciones?leida=false` incluye
   «Resumen de la semana del dd/MM al dd/MM…» para Julián, Ana, Pablo, Sofía y Daniel si tienen comidas registradas
   en la semana anterior (los datos de ejemplo usan fechas relativas, así que depende del día en que arranques;
   registra una comida con `POST /api/v1/registros` en fecha de la semana pasada para forzarlo).
7. Para apagar las tareas (por ejemplo en pruebas): `app.scheduling.enabled=false`.
