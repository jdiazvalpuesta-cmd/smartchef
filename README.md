# SmartChef · Backend

API REST de **SmartChef**, la app de recetas y alimentación saludable de Julián: catálogo de recetas con fotos,
despensa, búsqueda por ingredientes, lista de la compra automática, colecciones, historial semanal con calorías,
informes y avisos de caducidad.

**Stack:** Java 21 · Spring Boot 3.5 · PostgreSQL 16 · Spring Data JPA · Lombok · MapStruct · Spring Security + JWT ·
springdoc (Swagger UI) · `@Scheduled`.

## 1. Arranque rápido

Requisitos: JDK 21 y Docker.

```bash
# 1) Variables de entorno (el fichero .env NO se sube a Git)
cp .env.example .env
#    edita .env: pon una contraseña en DB_PASSWORD y genera la clave JWT:
#    openssl rand -hex 32     -> pégala en JWT_SECRET

# 2) Base de datos PostgreSQL 16
docker compose up -d

# 3) Cargar las variables y arrancar (perfil dev = tareas programadas cada minuto)
set -a; source .env; set +a
SPRING_PROFILES_ACTIVE=dev ./mvnw spring-boot:run
```

En Windows (PowerShell): define las variables con `$env:DB_PASSWORD="..."; $env:JWT_SECRET="..."` y ejecuta `.\mvnw spring-boot:run`.

* Swagger UI: <http://localhost:8080/swagger-ui.html> (botón *Authorize*: pega el token JWT).
* Al arrancar, `schema.sql` crea las tablas y `data.sql` carga datos de prueba (ambos idempotentes).
  Para empezar de cero: `docker compose down -v`.
* Hibernate trabaja con `ddl-auto=validate`: comprueba que las entidades coinciden con `schema.sql`.

### Variables de entorno

| Variable | Obligatoria | Descripción |
|---|---|---|
| `DB_PASSWORD` | Sí | Contraseña de PostgreSQL (la usa también `compose.yaml`) |
| `JWT_SECRET` | Sí | Clave de firma del JWT, **mínimo 32 caracteres** |
| `DB_USER` | No (`smartchef`) | Usuario de PostgreSQL |
| `DB_URL` | No (`jdbc:postgresql://localhost:5432/smartchef`) | URL JDBC |
| `APP_STORAGE_DIR` | No (`./uploads`) | Carpeta donde se guardan las fotos (excluida de Git) |
| `SPRING_PROFILES_ACTIVE` | No | `dev` acorta los cron a 1 minuto |

## 2. Usuarios de prueba

Todos con la contraseña **`Password123!`**.

| Email | Rol | Notas |
|---|---|---|
| `admin@smartchef.es` | ADMIN | Todo |
| `chef.lucia@smartchef.es` | CHEF (id 2) | Autora de las recetas 1, 2, 5, 6, 9, 11 |
| `chef.marco@smartchef.es` | CHEF (id 3) | Autor de las recetas 3, 4, 7, 8, 10, 12 |
| `julian@smartchef.es` | USUARIO (id 4) | Despensa completa, lista abierta, 3 colecciones, historial, preferencias vegetariano + sin gluten |
| `ana@smartchef.es` | USUARIO (id 5) | Preferencias rápido + económico |
| `pablo@`, `sofia@`, `daniel@`, `carmen@`, `ivan@smartchef.es` | USUARIO | |

Casos límite incluidos en `data.sql`: receta **retirada** (11) que sigue en colecciones e historial; receta **sin portada** (12,
no sale en el catálogo); receta que cuesta **2,53 €/ración** (5, justo por encima de «económica»); ingredientes **caducados**
y **caducados hace más de 7 días**; ingredientes que caducan mañana y en 2 días; lista de la compra abierta y cerrada.

## 3. Endpoints

Todas las rutas empiezan por `/api/v1`. Entre paréntesis, el rol requerido.

**Autenticación (público)**
`POST /auth/registro` · `POST /auth/login`

**Los 16 de negocio**

| # | Método y ruta | Descripción | Roles |
|---|---|---|---|
| 1 | `GET /recetas` | Catálogo paginado con filtros combinables | Público |
| 2 | `GET /recetas/{id}` | Detalle con ingredientes, pasos, coste, calorías y preferencias | Público |
| 3 | `POST /recetas` | Alta de receta | CHEF, ADMIN |
| 4 | `PUT /recetas/{id}` | Modificación | CHEF (autor), ADMIN |
| 5 | `DELETE /recetas/{id}` | Retirar (baja lógica) | CHEF (autor), ADMIN |
| 6 | `GET /ingredientes?texto=` | Catálogo paginado | Público |
| 7 | `POST /recetas/buscar-por-ingredientes` | Propuestas según despensa o lista | USUARIO |
| 8 | `GET /despensa` | Mi despensa (próximos a caducar primero) | USUARIO |
| 9 | `PUT /despensa/{ingredienteId}` | Añadir/actualizar (0 lo elimina) | USUARIO |
| 10 | `POST /listas-compra/desde-receta` | Añadir a la lista abierta lo que falta | USUARIO |
| 11 | `PATCH /listas-compra/{id}/cerrar` | Cerrar y pasar lo comprado a la despensa | USUARIO (propia) |
| 12 | `GET /colecciones` | Mis colecciones con sus recetas | USUARIO |
| 13 | `PUT /colecciones/{nombre}/recetas/{recetaId}` | Guardar receta (crea la colección) | USUARIO |
| 14 | `POST /registros` | Registrar lo cocinado | USUARIO |
| 15 | `GET /registros/semana?fecha=` | Semana por días con calorías | USUARIO |
| 16 | `GET /informes/recetas-populares?desde=&hasta=` | Más cocinadas y más guardadas | ADMIN, CHEF |

**Los 4 avanzados**
`POST /recetas/{id}/fotos` (CHEF autor, multipart) · `GET /fotos/{id}` (público) ·
`GET /notificaciones?leida=` (paginado, solo las mías) · `PATCH /notificaciones/{id}/leida` (solo las mías).

**Extras de apoyo** (para que `Location` apunte a algo y poder guardar preferencias, RN-03):
`GET /usuarios/me` · `PUT /usuarios/me/preferencias` · `GET /ingredientes/{id}` · `POST /ingredientes` (CHEF, ADMIN) ·
`PUT /ingredientes/{id}` (ADMIN) · `GET /listas-compra/{id}` · `GET /registros/{id}` · `DELETE /fotos/{id}` ·
`DELETE /colecciones/{nombre}` · `DELETE /colecciones/{nombre}/recetas/{recetaId}`.

### Códigos HTTP y errores

Todos los errores salen en formato **ProblemDetail (RFC 9457)** desde un único `@RestControllerAdvice`
(`GlobalExceptionHandler`) con `type`, `title`, `status`, `detail`, `instance` y `timestamp`.

| Código | Cuándo |
|---|---|
| 200 / 201 (+`Location`) / 204 | Consulta o modificación / alta / borrado o despensa a 0 |
| 400 | Validación del DTO (incluye la lista `errores` por campo), JSON o parámetro mal formado |
| 401 | Sin token, token inválido o caducado |
| 403 | Rol insuficiente o recurso ajeno (receta de otro chef, notificación o lista de otra persona) |
| 404 | No existe el recurso |
| 409 | Duplicados: email repetido, registro duplicado de día y momento |
| 413 / 415 | Foto > 5 MB / tipo de fichero no permitido |
| 422 | Regla de negocio: transición no válida, receta retirada, borrar «Favoritas», fecha futura… |

Excepciones propias: `RecursoNoEncontradoException`, `ReglaNegocioException`, `ConflictoException`,
`PermisoDenegadoException`, `ParametroInvalidoException`, `FicheroNoValidoException`, `TipoFicheroNoPermitidoException`.

## 4. Seguridad

* JWT sin estado (60 minutos), contraseñas con **BCrypt**, CSRF desactivado (API sin sesión).
* Públicos: Swagger UI, `/auth/**`, `GET /fotos/{id}`, `GET /recetas`, `GET /recetas/{id}`, `GET /ingredientes`.
* **Nivel 1 – por ruta** (`SecurityFilterChain`) y **nivel 2 – por método** (`@PreAuthorize` en `RecetaController`,
  `IngredienteController`, `InformeController` y `FotoController`).
* **Reglas de propiedad** (en los servicios): una persona solo ve su despensa, sus listas, sus colecciones, su historial y sus
  notificaciones (403 si es ajeno); solo el chef autor (o ADMIN) modifica, retira o sube fotos a una receta (RN-10).
* Las funciones personales (despensa, listas, colecciones, historial, búsqueda por ingredientes) son del rol USUARIO
  tal y como indica la matriz del enunciado.

| Recurso | Público | USUARIO | CHEF | ADMIN |
|---|:-:|:-:|:-:|:-:|
| Ver catálogo, detalle, ingredientes, fotos | ✔ | ✔ | ✔ | ✔ |
| Despensa, listas, colecciones, historial, búsqueda por ingredientes | | ✔ | | |
| Alta/edición/retirada de recetas y fotos | | | ✔ (propias) | ✔ |
| Añadir ingredientes al catálogo | | | ✔ | ✔ |
| Modificar ingredientes | | | | ✔ |
| Informes | | | ✔ | ✔ |
| Notificaciones propias | | ✔ | ✔ | ✔ |

## 5. Modelo de datos

Diagrama E/R en [`docs/diagrama-er.md`](docs/diagrama-er.md) y análisis completo en [`docs/analisis.md`](docs/analisis.md).
13 tablas de dominio + seguridad: `usuarios`, `preferencias`, `usuarios_preferencias` (N:M), `ingredientes`, `recetas`,
`recetas_ingredientes` (N:M con cantidad), `pasos`, `fotos_recetas`, `despensas`, `listas_compra`,
`lineas_lista_compra`, `colecciones`, `colecciones_recetas` (N:M), `registros_comida` (receta opcional → FK con NULL),
`notificaciones`. Restricciones `PRIMARY KEY`, `FOREIGN KEY ... ON DELETE`, `UNIQUE`, `NOT NULL` y `CHECK` declaradas en
`schema.sql`, más índices a mano (`idx_recetas_activa_tiempo`, `idx_recetas_titulo_lower`, `idx_despensas_caducidad`,
índices únicos parciales `uq_lista_abierta`, `uq_foto_portada`, `uq_notificacion_clave`…).

## 6. Consultas JPA (16 mínimas)

| # | Consulta | Formato | Repositorio | La usa |
|---|---|---|---|---|
| 1 | `existsByEmailIgnoreCase` | Q1 | `UsuarioRepository` | `POST /auth/registro` |
| 2 | `findByEmailIgnoreCase` | Q1 | `UsuarioRepository` | Login (`UserDetailsService`) |
| 3 | `findByNombreContainingIgnoreCase(texto, Pageable)` | Q1 + Q6 | `IngredienteRepository` | `GET /ingredientes` |
| 4 | `existsByUsuarioIdAndFechaAndMomento` | Q1 | `RegistroComidaRepository` | `POST /registros` (409) |
| 5 | `findByUsuarioIdAndFechaBetweenOrderByFechaAsc` | Q1 + Q8 | `RegistroComidaRepository` | `GET /registros/semana` |
| 6 | `findByUsuarioIdAndEstado` (lista abierta) | Q1 + Q8 | `ListaCompraRepository` | `POST /listas-compra/desde-receta` |
| 7 | `findByUsuarioIdAndNombreIgnoreCase` | Q1 | `ColeccionRepository` | `PUT /colecciones/...` |
| 8 | `countByRecetaId` | Q1 | `FotoRecetaRepository` | `POST /recetas/{id}/fotos` (máx. 5) |
| 9 | `findFirstByRecetaIdAndPortadaFalseOrderByOrdenAsc` | Q1 | `FotoRecetaRepository` | `DELETE /fotos/{id}` (nueva portada) |
| 10 | `existsByUsuarioIdAndClave` | Q1 | `NotificacionRepository` | Tareas programadas (idempotencia) |
| 11 | `countByUsuarioIdAndFechaCaducidadLessThan` | Q1 | `DespensaRepository` | `POST /recetas/buscar-por-ingredientes` |
| 12 | `findIdsIngredientesDisponibles` (`@Param`) | Q2 | `DespensaRepository` | `POST /recetas/buscar-por-ingredientes` |
| 13 | `findUsuarioIdsConRecetaGuardada` (JOIN) | Q2 | `ColeccionRecetaRepository` | `DELETE /recetas/{id}` (avisos) |
| 14 | `findMasCocinadas` (JOIN + COUNT + GROUP BY, `SELECT new`) | Q2 + Q5 | `RegistroComidaRepository` | `GET /informes/recetas-populares` |
| 15 | `findMasGuardadas` (JOIN + COUNT + GROUP BY, `SELECT new`) | Q2 + Q5 | `ColeccionRecetaRepository` | `GET /informes/recetas-populares` |
| 16 | `resumenPorDia` (SUM + COUNT + GROUP BY, `SELECT new`) | Q2 + Q5 | `RegistroComidaRepository` | `GET /registros/semana` |
| 17 | `findActivasConIngrediente` (JOIN) | Q2 | `RecetaRepository` | Tarea de caducidad (receta sugerida) |
| 18 | `findConIngrediente` (JOIN + `@EntityGraph`) | Q2 + Q8 | `RecetaRepository` | `PUT /ingredientes/{id}` (recalcular) |
| 19 | `buscarCoincidencias` (nativa: `FILTER`, `GROUP BY` + `HAVING`) | Q3 + Q5 (interfaz) | `RecetaRepository` | `POST /recetas/buscar-por-ingredientes` |
| 20 | `caloriasDeLaSemana` (nativa: `DATE_TRUNC`, `COALESCE`) | Q3 | `RegistroComidaRepository` | Tarea resumen semanal |
| 21 | `findUsuariosConRegistrosEnSemana` (nativa: `DATE_TRUNC`) | Q3 | `RegistroComidaRepository` | Tarea resumen semanal |
| 22 | `eliminarCaducadosAntesDe` (`@Modifying(clearAutomatically)`) | Q4 | `DespensaRepository` | Tarea de caducidad |
| 23 | `marcarCompradas` (`@Modifying(clearAutomatically)`) | Q4 | `LineaListaCompraRepository` | `PATCH /listas-compra/{id}/cerrar` |
| 24 | `findCaducidades` (proyección por **interfaz** `CaducidadView`) | Q5 | `DespensaRepository` | Tarea de caducidad |
| 25 | `findAll(Specification, Pageable)` con `RecetaSpecifications` | Q6 + Q7 | `RecetaRepository` | `GET /recetas` |
| 26 | `findDetalleById` (`@EntityGraph`: autor, ingredientes, pasos) | Q8 | `RecetaRepository` | `GET /recetas/{id}` y servicios de lista, registro y compra |
| 27 | `findConIngredientesByIdIn` (`@EntityGraph`) | Q8 | `RecetaRepository` | `POST /recetas/buscar-por-ingredientes` |
| 28 | `findByUsuarioIdAndNombre…`, `findByUsuarioIdOrderByFavoritasDesc…` (`@EntityGraph`) | Q1 + Q8 | `ColeccionRepository` | `GET /colecciones` |
| 29 | `findByUsuarioIdOrderByCreadaEnDesc` / `…AndLeida…` (`Pageable`) | Q1 + Q6 | `NotificacionRepository` | `GET /notificaciones` |

## 7. Tareas programadas

Ver [`docs/tareas.md`](docs/tareas.md). Resumen: cada día a las 09:00 avisa de ingredientes que caducan en ≤ 2 días y elimina los
caducados hace > 7 días; cada lunes a las 09:00 envía el resumen de la semana anterior. Cron en `application.yml`
(`app.scheduling.*`), 1 minuto en el perfil `dev`. Idempotentes mediante la `clave` de la notificación.

## 8. Ficheros e imágenes

* `multipart/form-data`, campo `archivo`; solo `image/jpeg`, `image/png`, `image/webp`; máximo 5 MB.
* Se comprueba el tipo declarado, la extensión **y los primeros bytes** del fichero (firma real de la imagen).
* En disco se guarda con nombre `UUID.ext` en `app.storage.dir`; la BD solo guarda metadatos (nombre original, clave, tipo,
  tamaño, orden, portada, fecha). Los DTO nunca exponen la clave ni la ruta.
* Una portada obligatoria para salir en el catálogo y hasta 4 fotos adicionales. Borrar una foto borra también el fichero.
* Con los datos de ejemplo, al arrancar se generan imágenes de colores `seed-N.png` para que `GET /fotos/{id}` funcione.

## 9. Decisiones de diseño

* **`Set` + `List` en la receta (MultipleBagFetchException):** `Receta.ingredientes` es un `Set` y `Receta.pasos` una `List`.
  Así `@EntityGraph` carga ambas colecciones con una sola consulta. Las fotos no entran en el grafo: se cargan lazy con una
  segunda consulta (una por detalle, no una por receta, así no hay N+1).
* **Desnormalización justificada:** `calorias_por_racion`, `coste_por_racion`, `vegetariana`, `sin_gluten` se guardan en `recetas`
  pero **siempre se calculan** (`RecetaCalculadora`) al crear/editar la receta o al modificar un ingrediente. Permiten filtrar y
  paginar el catálogo con una `Specification` sin recorrer los ingredientes en cada búsqueda. «Rápida» y «económica» no se guardan:
  se derivan de `tiempo_preparacion` y `coste_por_racion`.
* **Calorías y precio con 4 decimales:** son valores *por gramo/mililitro/unidad* (0,0025 €/g), por eso `NUMERIC(10,4)`.
  Todos los importes y cantidades de las recetas usan `BigDecimal`, nunca `double`.
* **Foto de portada con `@Formula`:** `Receta.fotoPortadaId` se calcula en la propia SELECT; el catálogo muestra la portada sin
  consultas extra.
* **Sin `@Data` en entidades:** su `equals`/`hashCode`/`toString` recorren las relaciones LAZY → cargas innecesarias,
  `LazyInitializationException` y bucles en las relaciones bidireccionales. Se usan `@Getter`, `@Setter`,
  `@NoArgsConstructor`, `@AllArgsConstructor` y `@ToString(exclude = …)`.
* **Auditoría:** `Usuario` y `Receta` heredan de `Auditable` (`creadoEn`, `actualizadoEn` con `@PrePersist` / `@PreUpdate`).
* **Idempotencia de las tareas:** la `clave` de cada notificación automática tiene un índice único parcial por persona.
* **Reemplazo de ingredientes/pasos al editar:** se vacía la colección, se hace `flush` y se añaden las nuevas, para que Hibernate
  borre antes de insertar y no choque con los `UNIQUE`.
* **Inyección por constructor** (`@RequiredArgsConstructor`), nunca `@Autowired` en atributos. Los controladores solo manejan DTOs.
* **Zona horaria:** `Europe/Madrid` en JVM, Jackson, Hibernate y PostgreSQL (`TZ` en `compose.yaml`).

## 10. Validaciones propias

* `@PasosConsecutivos` (+ `PasosConsecutivosValidator`): pasos numerados 1, 2, 3… sin huecos (RN-01).
* `@RecetaODescripcion` (validador de clase): un registro de comida lleva receta o descripción libre.

## 11. Pruebas

* **Postman / Bruno:** importa `postman/SmartChef.postman_collection.json` y el entorno
  `postman/SmartChef.postman_environment.json`. Ejecuta primero las peticiones de la carpeta *00 · Login* (guardan los tokens de
  ADMIN, CHEF y USUARIO). Incluye casos de error (401, 403, 404, 409, 413, 415, 422) y subida de ficheros: en las peticiones
  *Subir foto* elige un fichero en el campo `archivo`.
* **Tests automáticos:** `./mvnw test` (JUnit 5 + Mockito: calculadora de recetas, validador de pasos y reglas de
  `RegistroComidaService`).
* **Tareas programadas:** ver `docs/tareas.md`.

## 12. Estructura

```
es.safareyes.smartchef
├── config      OpenAPI, propiedades, Clock, scheduling
├── controller  @RestController (solo DTOs)
├── dto         request / response (records)
├── entity      @Entity y enums
├── exception   excepciones propias + @RestControllerAdvice
├── mapper      MapStruct
├── repository  Spring Data JPA (+ projection)
├── scheduler   @Scheduled
├── security    SecurityConfig, filtro JWT, UserDetailsService
├── service     interfaces + impl (reglas de negocio)
└── storage     StorageService (ficheros en disco)
```
