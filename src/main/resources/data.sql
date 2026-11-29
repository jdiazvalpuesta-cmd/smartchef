-- =====================================================================
-- SmartChef · datos de prueba (idempotentes: ON CONFLICT DO NOTHING)
-- Todos los usuarios tienen la contraseña:  Password123!
-- Para empezar de cero:  docker compose down -v
-- =====================================================================

-- ---------------------------------------------------------------------
-- Usuarios (1 admin, 2 chefs, 7 usuarios)
-- ---------------------------------------------------------------------
INSERT INTO usuarios (id, nombre, email, contrasena, rol) VALUES
 (1,  'Admin SmartChef', 'admin@smartchef.es',      crypt('Password123!', gen_salt('bf', 10)), 'ADMIN'),
 (2,  'Lucía Fernández', 'chef.lucia@smartchef.es', crypt('Password123!', gen_salt('bf', 10)), 'CHEF'),
 (3,  'Marco Ruiz',      'chef.marco@smartchef.es', crypt('Password123!', gen_salt('bf', 10)), 'CHEF'),
 (4,  'Julián Vega',     'julian@smartchef.es',     crypt('Password123!', gen_salt('bf', 10)), 'USUARIO'),
 (5,  'Ana López',       'ana@smartchef.es',        crypt('Password123!', gen_salt('bf', 10)), 'USUARIO'),
 (6,  'Pablo Núñez',     'pablo@smartchef.es',      crypt('Password123!', gen_salt('bf', 10)), 'USUARIO'),
 (7,  'Sofía Marín',     'sofia@smartchef.es',      crypt('Password123!', gen_salt('bf', 10)), 'USUARIO'),
 (8,  'Daniel Ortega',   'daniel@smartchef.es',     crypt('Password123!', gen_salt('bf', 10)), 'USUARIO'),
 (9,  'Carmen Gil',      'carmen@smartchef.es',     crypt('Password123!', gen_salt('bf', 10)), 'USUARIO'),
 (10, 'Iván Soto',       'ivan@smartchef.es',       crypt('Password123!', gen_salt('bf', 10)), 'USUARIO')
ON CONFLICT DO NOTHING;

INSERT INTO preferencias (id, codigo) VALUES
 (1, 'VEGETARIANA'), (2, 'SIN_GLUTEN'), (3, 'RAPIDA'), (4, 'ECONOMICA')
ON CONFLICT DO NOTHING;

-- Julián: vegetariano y sin gluten (su pareja y su hermana). Ana: rápido y económico.
INSERT INTO usuarios_preferencias (usuario_id, preferencia_id) VALUES
 (4, 1), (4, 2), (5, 3), (5, 4)
ON CONFLICT DO NOTHING;

-- ---------------------------------------------------------------------
-- Ingredientes (calorías y precio por gramo / mililitro / unidad)
-- ---------------------------------------------------------------------
INSERT INTO ingredientes (id, nombre, unidad, calorias_por_unidad, precio_por_unidad, vegetariano, sin_gluten) VALUES
 (1,  'Tomate',              'GRAMOS',     0.1800, 0.0025, TRUE,  TRUE),
 (2,  'Cebolla',             'GRAMOS',     0.4000, 0.0015, TRUE,  TRUE),
 (3,  'Ajo (diente)',        'UNIDADES',   4.0000, 0.0500, TRUE,  TRUE),
 (4,  'Aceite de oliva',     'MILILITROS', 8.8000, 0.0080, TRUE,  TRUE),
 (5,  'Sal',                 'GRAMOS',     0.0000, 0.0005, TRUE,  TRUE),
 (6,  'Pasta',               'GRAMOS',     3.5000, 0.0018, TRUE,  FALSE),
 (7,  'Arroz',               'GRAMOS',     3.6000, 0.0020, TRUE,  TRUE),
 (8,  'Pechuga de pollo',    'GRAMOS',     1.2000, 0.0070, FALSE, TRUE),
 (9,  'Huevo',               'UNIDADES',  78.0000, 0.2500, TRUE,  TRUE),
 (10, 'Patata',              'GRAMOS',     0.7700, 0.0010, TRUE,  TRUE),
 (11, 'Leche',               'MILILITROS', 0.6400, 0.0010, TRUE,  TRUE),
 (12, 'Queso rallado',       'GRAMOS',     3.3000, 0.0100, TRUE,  TRUE),
 (13, 'Pan',                 'GRAMOS',     2.6500, 0.0030, TRUE,  FALSE),
 (14, 'Lechuga',             'UNIDADES',  25.0000, 0.8000, TRUE,  TRUE),
 (15, 'Atún en lata',        'UNIDADES', 120.0000, 1.2000, FALSE, TRUE),
 (16, 'Garbanzos cocidos',   'GRAMOS',     1.2000, 0.0025, TRUE,  TRUE),
 (17, 'Espinacas',           'GRAMOS',     0.2300, 0.0050, TRUE,  TRUE),
 (18, 'Harina de trigo',     'GRAMOS',     3.6000, 0.0012, TRUE,  FALSE),
 (19, 'Pimiento',            'GRAMOS',     0.2700, 0.0030, TRUE,  TRUE),
 (20, 'Calabacín',           'GRAMOS',     0.1700, 0.0020, TRUE,  TRUE),
 (21, 'Salmón',              'GRAMOS',     2.0800, 0.0150, FALSE, TRUE),
 (22, 'Nata para cocinar',   'MILILITROS', 2.9000, 0.0030, TRUE,  TRUE),
 (23, 'Mantequilla',         'GRAMOS',     7.2000, 0.0090, TRUE,  TRUE),
 (24, 'Plátano',             'UNIDADES',  90.0000, 0.3000, TRUE,  TRUE),
 (25, 'Copos de avena',      'GRAMOS',     3.7000, 0.0030, TRUE,  FALSE)
ON CONFLICT DO NOTHING;

-- ---------------------------------------------------------------------
-- Recetas (los campos calculados se rellenan más abajo desde los ingredientes)
-- La 11 está RETIRADA y la 12 NO tiene foto de portada (no sale en el catálogo).
-- La 5 cuesta justo por encima de 2,50 €/ración (caso límite de "económica").
-- ---------------------------------------------------------------------
INSERT INTO recetas (id, titulo, descripcion, tiempo_preparacion, raciones, dificultad, autor_id, activa) VALUES
 (1,  'Tortilla de patatas',          'La clásica tortilla jugosa con cebolla.',                               40, 4, 'MEDIA',   2, TRUE),
 (2,  'Pasta al tomate',              'Pasta con salsa de tomate casera, ajo y queso rallado.',                25, 2, 'FACIL',   2, TRUE),
 (3,  'Arroz con pollo',              'Arroz meloso con pollo, pimiento y tomate.',                            45, 4, 'MEDIA',   3, TRUE),
 (4,  'Ensalada de atún',             'Ensalada fresca con atún, huevo duro y tomate.',                        10, 2, 'FACIL',   3, TRUE),
 (5,  'Salmón al horno con patatas',  'Salmón jugoso sobre cama de patatas panadera.',                         35, 2, 'MEDIA',   2, TRUE),
 (6,  'Crema de calabacín',           'Crema suave de calabacín con un toque de nata.',                        30, 4, 'FACIL',   2, TRUE),
 (7,  'Hummus casero',                'Hummus cremoso de garbanzos para untar o mojar.',                       15, 4, 'FACIL',   3, TRUE),
 (8,  'Tostadas con tomate',          'Desayuno sencillo: pan, tomate y aceite.',                               5, 1, 'FACIL',   3, TRUE),
 (9,  'Tarta de espinacas',           'Tarta salada de espinacas, queso y huevo.',                             70, 6, 'DIFICIL', 2, TRUE),
 (10, 'Gachas de avena con plátano',  'Desayuno saciante con avena, leche y plátano.',                         10, 1, 'FACIL',   3, TRUE),
 (11, 'Pollo con espinacas a la nata','Pollo tierno con espinacas y salsa de nata.',                           35, 2, 'MEDIA',   2, FALSE),
 (12, 'Sopa de cebolla gratinada',    'Sopa de cebolla con pan y queso gratinado.',                            50, 4, 'MEDIA',   3, TRUE)
ON CONFLICT DO NOTHING;

INSERT INTO recetas_ingredientes (id, receta_id, ingrediente_id, cantidad) VALUES
 -- 1 Tortilla de patatas
 (1, 1, 10, 600), (2, 1, 9, 6), (3, 1, 2, 150), (4, 1, 4, 100), (5, 1, 5, 5),
 -- 2 Pasta al tomate
 (6, 2, 6, 200), (7, 2, 1, 400), (8, 2, 3, 2), (9, 2, 4, 30), (10, 2, 5, 3), (11, 2, 12, 30),
 -- 3 Arroz con pollo
 (12, 3, 7, 300), (13, 3, 8, 400), (14, 3, 19, 150), (15, 3, 2, 100), (16, 3, 1, 200), (17, 3, 4, 40), (18, 3, 5, 5),
 -- 4 Ensalada de atún
 (19, 4, 14, 1), (20, 4, 15, 2), (21, 4, 1, 200), (22, 4, 9, 2), (23, 4, 4, 20),
 -- 5 Salmón al horno con patatas
 (24, 5, 21, 300), (25, 5, 10, 400), (26, 5, 4, 20), (27, 5, 5, 3),
 -- 6 Crema de calabacín
 (28, 6, 20, 600), (29, 6, 2, 100), (30, 6, 10, 200), (31, 6, 22, 100), (32, 6, 4, 20), (33, 6, 5, 4),
 -- 7 Hummus
 (34, 7, 16, 400), (35, 7, 4, 60), (36, 7, 3, 1), (37, 7, 5, 3),
 -- 8 Tostadas con tomate
 (38, 8, 13, 80), (39, 8, 1, 100), (40, 8, 4, 10), (41, 8, 5, 1),
 -- 9 Tarta de espinacas
 (42, 9, 18, 250), (43, 9, 17, 300), (44, 9, 9, 3), (45, 9, 23, 100), (46, 9, 12, 100), (47, 9, 11, 150), (48, 9, 5, 5),
 -- 10 Gachas de avena
 (49, 10, 25, 60), (50, 10, 11, 250), (51, 10, 24, 1),
 -- 11 Pollo con espinacas (retirada)
 (52, 11, 8, 300), (53, 11, 17, 200), (54, 11, 22, 150), (55, 11, 3, 1), (56, 11, 4, 15),
 -- 12 Sopa de cebolla
 (57, 12, 2, 500), (58, 12, 23, 40), (59, 12, 13, 100), (60, 12, 12, 80), (61, 12, 5, 5)
ON CONFLICT DO NOTHING;

INSERT INTO pasos (id, receta_id, numero, descripcion) VALUES
 (1, 1, 1, 'Pela y corta las patatas en láminas finas y la cebolla en juliana.'),
 (2, 1, 2, 'Fríe las patatas y la cebolla a fuego medio en aceite hasta que estén tiernas.'),
 (3, 1, 3, 'Bate los huevos, mezcla con las patatas escurridas y cuaja la tortilla por ambos lados.'),
 (4, 2, 1, 'Sofríe el ajo laminado en aceite y añade el tomate troceado con sal.'),
 (5, 2, 2, 'Cuece la pasta en agua con sal el tiempo indicado en el paquete.'),
 (6, 2, 3, 'Mezcla la pasta con la salsa y espolvorea el queso rallado.'),
 (7, 3, 1, 'Dora el pollo troceado en una paella con aceite y sal.'),
 (8, 3, 2, 'Añade cebolla, pimiento y tomate y sofríe hasta que se reduzca.'),
 (9, 3, 3, 'Incorpora el arroz y el doble de agua y cocina 18 minutos.'),
 (10, 4, 1, 'Cuece los huevos 10 minutos, enfríalos y pélalos.'),
 (11, 4, 2, 'Trocea la lechuga y el tomate en un bol.'),
 (12, 4, 3, 'Añade el atún, el huevo troceado y aliña con aceite.'),
 (13, 5, 1, 'Corta las patatas en rodajas y hornéalas 15 minutos a 200 ºC.'),
 (14, 5, 2, 'Coloca el salmón encima con sal y un hilo de aceite.'),
 (15, 5, 3, 'Hornea otros 15 minutos y sirve.'),
 (16, 6, 1, 'Sofríe la cebolla y añade el calabacín y la patata troceados.'),
 (17, 6, 2, 'Cubre con agua, cuece 20 minutos y tritura.'),
 (18, 6, 3, 'Añade la nata, rectifica de sal y sirve caliente.'),
 (19, 7, 1, 'Escurre los garbanzos y reserva un poco del líquido.'),
 (20, 7, 2, 'Tritura los garbanzos con el ajo, el aceite y la sal.'),
 (21, 7, 3, 'Ajusta la textura con el líquido reservado.'),
 (22, 8, 1, 'Tuesta el pan.'),
 (23, 8, 2, 'Ralla el tomate y extiéndelo sobre el pan con aceite y sal.'),
 (24, 9, 1, 'Mezcla la harina con la mantequilla fría y forma la masa.'),
 (25, 9, 2, 'Saltea las espinacas y mézclalas con el queso, los huevos y la leche.'),
 (26, 9, 3, 'Forra el molde con la masa y vierte el relleno.'),
 (27, 9, 4, 'Hornea 40 minutos a 180 ºC.'),
 (28, 10, 1, 'Calienta la leche con la avena a fuego suave 5 minutos.'),
 (29, 10, 2, 'Sirve con el plátano en rodajas.'),
 (30, 11, 1, 'Dora el pollo en trozos con aceite y ajo.'),
 (31, 11, 2, 'Añade las espinacas y la nata y cocina 10 minutos.'),
 (32, 12, 1, 'Pocha la cebolla en mantequilla durante 25 minutos.'),
 (33, 12, 2, 'Añade agua y sal, cuece 15 minutos y reparte en cuencos con pan.'),
 (34, 12, 3, 'Cubre con queso y gratina en el horno.')
ON CONFLICT DO NOTHING;

-- Recalcula los campos calculados (RN-02) a partir de los ingredientes
UPDATE recetas r
SET calorias_por_racion = ROUND(c.calorias / r.raciones, 2),
    coste_por_racion    = ROUND(c.coste / r.raciones, 2),
    vegetariana         = c.vegetariana,
    sin_gluten          = c.sin_gluten
FROM (
    SELECT ri.receta_id,
           SUM(ri.cantidad * i.calorias_por_unidad) AS calorias,
           SUM(ri.cantidad * i.precio_por_unidad)   AS coste,
           BOOL_AND(i.vegetariano)                  AS vegetariana,
           BOOL_AND(i.sin_gluten)                   AS sin_gluten
    FROM recetas_ingredientes ri
    JOIN ingredientes i ON i.id = ri.ingrediente_id
    GROUP BY ri.receta_id
) c
WHERE c.receta_id = r.id;

-- ---------------------------------------------------------------------
-- Fotos (los ficheros "seed-*.png" se generan al arrancar si no existen)
-- ---------------------------------------------------------------------
INSERT INTO fotos_recetas (id, receta_id, nombre_original, clave_disco, tipo_contenido, tamano, orden, portada) VALUES
 (1,  1,  'tortilla.png',   'seed-1.png',  'image/png', 2048, 1, TRUE),
 (2,  2,  'pasta.png',      'seed-2.png',  'image/png', 2048, 1, TRUE),
 (3,  3,  'arroz.png',      'seed-3.png',  'image/png', 2048, 1, TRUE),
 (4,  4,  'ensalada.png',   'seed-4.png',  'image/png', 2048, 1, TRUE),
 (5,  5,  'salmon.png',     'seed-5.png',  'image/png', 2048, 1, TRUE),
 (6,  6,  'crema.png',      'seed-6.png',  'image/png', 2048, 1, TRUE),
 (7,  7,  'hummus.png',     'seed-7.png',  'image/png', 2048, 1, TRUE),
 (8,  8,  'tostadas.png',   'seed-8.png',  'image/png', 2048, 1, TRUE),
 (9,  9,  'tarta.png',      'seed-9.png',  'image/png', 2048, 1, TRUE),
 (10, 10, 'gachas.png',     'seed-10.png', 'image/png', 2048, 1, TRUE),
 (11, 11, 'pollo.png',      'seed-11.png', 'image/png', 2048, 1, TRUE),
 (12, 1,  'tortilla-2.png', 'seed-12.png', 'image/png', 2048, 2, FALSE),
 (13, 2,  'pasta-2.png',    'seed-13.png', 'image/png', 2048, 2, FALSE)
ON CONFLICT DO NOTHING;

-- ---------------------------------------------------------------------
-- Despensa (fechas relativas a hoy). Casos límite: a punto de caducar, caducado y caducado hace >7 días.
-- ---------------------------------------------------------------------
INSERT INTO despensas (id, usuario_id, ingrediente_id, cantidad, fecha_caducidad) VALUES
 (1,  4, 1,  500,  CURRENT_DATE + 6),
 (2,  4, 2,  300,  CURRENT_DATE + 15),
 (3,  4, 10, 1000, CURRENT_DATE + 20),
 (4,  4, 9,  6,    CURRENT_DATE + 2),      -- caduca en 2 días: genera aviso
 (5,  4, 4,  500,  NULL),
 (6,  4, 6,  500,  NULL),
 (7,  4, 11, 500,  CURRENT_DATE - 3),      -- caducada: no cuenta en la búsqueda por ingredientes
 (8,  4, 12, 100,  CURRENT_DATE - 10),     -- caducada hace más de 7 días: la purga la tarea programada
 (9,  4, 5,  200,  NULL),
 (10, 4, 3,  4,    CURRENT_DATE + 5),
 (11, 5, 1,  300,  CURRENT_DATE + 3),
 (12, 5, 7,  500,  NULL),
 (13, 5, 8,  400,  CURRENT_DATE + 1),      -- caduca mañana
 (14, 5, 19, 150,  CURRENT_DATE + 4),
 (15, 6, 9,  3,    CURRENT_DATE + 1),
 (16, 7, 15, 2,    NULL)
ON CONFLICT DO NOTHING;

-- ---------------------------------------------------------------------
-- Listas de la compra: Julián tiene una ABIERTA; Ana una CERRADA
-- ---------------------------------------------------------------------
INSERT INTO listas_compra (id, usuario_id, estado, creada_en, cerrada_en) VALUES
 (1, 4, 'ABIERTA', CURRENT_TIMESTAMP - INTERVAL '1 day', NULL),
 (2, 5, 'CERRADA', CURRENT_TIMESTAMP - INTERVAL '6 days', CURRENT_TIMESTAMP - INTERVAL '5 days')
ON CONFLICT DO NOTHING;

INSERT INTO lineas_lista_compra (id, lista_id, ingrediente_id, cantidad, comprada) VALUES
 (1, 1, 8,  400, FALSE),
 (2, 1, 7,  300, FALSE),
 (3, 1, 19, 150, FALSE),
 (4, 2, 21, 300, TRUE),
 (5, 2, 17, 200, TRUE)
ON CONFLICT DO NOTHING;

-- ---------------------------------------------------------------------
-- Colecciones: "Favoritas" para todos (id = usuario) y algunas más
-- ---------------------------------------------------------------------
INSERT INTO colecciones (id, usuario_id, nombre, favoritas) VALUES
 (1,  1,  'Favoritas', TRUE), (2,  2,  'Favoritas', TRUE), (3,  3,  'Favoritas', TRUE),
 (4,  4,  'Favoritas', TRUE), (5,  5,  'Favoritas', TRUE), (6,  6,  'Favoritas', TRUE),
 (7,  7,  'Favoritas', TRUE), (8,  8,  'Favoritas', TRUE), (9,  9,  'Favoritas', TRUE),
 (10, 10, 'Favoritas', TRUE),
 (11, 4,  'Para el táper',  FALSE),
 (12, 4,  'Cenas rápidas',  FALSE),
 (13, 5,  'Para el táper',  FALSE)
ON CONFLICT DO NOTHING;

INSERT INTO colecciones_recetas (id, coleccion_id, receta_id) VALUES
 (1,  4, 1), (2,  4, 2), (3,  4, 11),          -- la 11 está retirada: se sigue viendo, marcada
 (4,  11, 3), (5,  11, 6),
 (6,  12, 4), (7,  12, 7), (8,  12, 8),
 (9,  5, 1), (10, 5, 3), (11, 5, 6), (12, 5, 10),
 (13, 13, 9),
 (14, 6, 2), (15, 7, 7), (16, 8, 1), (17, 9, 5), (18, 10, 2), (19, 6, 6), (20, 7, 1)
ON CONFLICT DO NOTHING;

-- ---------------------------------------------------------------------
-- Historial de comidas (fechas relativas). Calorías de las recetas se calculan abajo.
-- ---------------------------------------------------------------------
INSERT INTO registros_comida (id, usuario_id, receta_id, descripcion_libre, fecha, momento, raciones, calorias) VALUES
 (1,  4, 2,    NULL,                       CURRENT_DATE - 1, 'COMIDA',   2, 0),
 (2,  4, 1,    NULL,                       CURRENT_DATE - 1, 'CENA',     1, 0),
 (3,  4, NULL, 'Café con tostada',         CURRENT_DATE - 2, 'DESAYUNO', 1, 150),
 (4,  4, 3,    NULL,                       CURRENT_DATE - 2, 'COMIDA',   1, 0),
 (5,  4, 4,    NULL,                       CURRENT_DATE - 3, 'CENA',     1, 0),
 (6,  4, 11,   NULL,                       CURRENT_DATE - 4, 'COMIDA',   1, 0),  -- receta retirada
 (7,  4, 7,    NULL,                       CURRENT_DATE - 5, 'CENA',     1, 0),
 (8,  5, 2,    NULL,                       CURRENT_DATE - 1, 'COMIDA',   1, 0),
 (9,  5, 6,    NULL,                       CURRENT_DATE - 1, 'CENA',     2, 0),
 (10, 5, 10,   NULL,                       CURRENT_DATE - 2, 'DESAYUNO', 1, 0),
 (11, 5, 1,    NULL,                       CURRENT_DATE - 8, 'COMIDA',   1, 0),
 (12, 6, 1,    NULL,                       CURRENT_DATE - 3, 'COMIDA',   1, 0),
 (13, 6, NULL, 'Bocadillo de jamón',       CURRENT_DATE - 3, 'CENA',     1, 450),
 (14, 7, 5,    NULL,                       CURRENT_DATE - 2, 'CENA',     1, 0),
 (15, 8, 3,    NULL,                       CURRENT_DATE - 6, 'COMIDA',   2, 0)
ON CONFLICT DO NOTHING;

UPDATE registros_comida rc
SET calorias = ROUND(r.calorias_por_racion * rc.raciones, 2)
FROM recetas r
WHERE rc.receta_id = r.id AND rc.id <= 15;

-- ---------------------------------------------------------------------
-- Notificaciones de ejemplo
-- ---------------------------------------------------------------------
INSERT INTO notificaciones (id, usuario_id, tipo, mensaje, recurso, recurso_id, leida, creada_en, clave) VALUES
 (1, 4, 'CADUCIDAD_PROXIMA', 'Tus huevos caducan pronto. Prueba la receta «Tortilla de patatas».', 'DESPENSA', 4, FALSE, CURRENT_TIMESTAMP - INTERVAL '2 hours', NULL),
 (2, 4, 'RECETA_RETIRADA', 'La receta «Pollo con espinacas a la nata» de tu colección Favoritas ha sido retirada.', 'RECETA', 11, FALSE, CURRENT_TIMESTAMP - INTERVAL '1 day', NULL),
 (3, 4, 'RESUMEN_SEMANAL', 'Resumen de la semana pasada: 6 comidas registradas.', 'SEMANA', NULL, TRUE, CURRENT_TIMESTAMP - INTERVAL '3 days', NULL),
 (4, 5, 'CADUCIDAD_PROXIMA', 'Tu pechuga de pollo caduca mañana. Prueba la receta «Arroz con pollo».', 'DESPENSA', 13, FALSE, CURRENT_TIMESTAMP - INTERVAL '1 hour', NULL),
 (5, 5, 'LISTA_COMPRA_ACTUALIZADA', 'Tu lista de la compra se ha actualizado con «Salmón al horno con patatas».', 'LISTA_COMPRA', 2, TRUE, CURRENT_TIMESTAMP - INTERVAL '6 days', NULL)
ON CONFLICT DO NOTHING;

-- ---------------------------------------------------------------------
-- Reinicia las secuencias (los datos anteriores llevan id explícito)
-- ---------------------------------------------------------------------
SELECT setval(pg_get_serial_sequence('usuarios', 'id'),              (SELECT MAX(id) FROM usuarios));
SELECT setval(pg_get_serial_sequence('preferencias', 'id'),          (SELECT MAX(id) FROM preferencias));
SELECT setval(pg_get_serial_sequence('ingredientes', 'id'),          (SELECT MAX(id) FROM ingredientes));
SELECT setval(pg_get_serial_sequence('recetas', 'id'),               (SELECT MAX(id) FROM recetas));
SELECT setval(pg_get_serial_sequence('recetas_ingredientes', 'id'),  (SELECT MAX(id) FROM recetas_ingredientes));
SELECT setval(pg_get_serial_sequence('pasos', 'id'),                 (SELECT MAX(id) FROM pasos));
SELECT setval(pg_get_serial_sequence('fotos_recetas', 'id'),         (SELECT MAX(id) FROM fotos_recetas));
SELECT setval(pg_get_serial_sequence('despensas', 'id'),             (SELECT MAX(id) FROM despensas));
SELECT setval(pg_get_serial_sequence('listas_compra', 'id'),         (SELECT MAX(id) FROM listas_compra));
SELECT setval(pg_get_serial_sequence('lineas_lista_compra', 'id'),   (SELECT MAX(id) FROM lineas_lista_compra));
SELECT setval(pg_get_serial_sequence('colecciones', 'id'),           (SELECT MAX(id) FROM colecciones));
SELECT setval(pg_get_serial_sequence('colecciones_recetas', 'id'),   (SELECT MAX(id) FROM colecciones_recetas));
SELECT setval(pg_get_serial_sequence('registros_comida', 'id'),      (SELECT MAX(id) FROM registros_comida));
SELECT setval(pg_get_serial_sequence('notificaciones', 'id'),        (SELECT MAX(id) FROM notificaciones));
