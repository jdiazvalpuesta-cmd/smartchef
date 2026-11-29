# Diagrama entidad-relación de SmartChef

Diagrama en formato Mermaid (se visualiza en GitHub, en IntelliJ con el plugin Mermaid o pegándolo en
<https://mermaid.live>). Exporta una imagen (PNG/SVG) y guárdala en esta carpeta como `diagrama-er.png`.

```mermaid
erDiagram
    USUARIOS ||--o{ RECETAS : "es autor de (CHEF)"
    USUARIOS }o--o{ PREFERENCIAS : "usuarios_preferencias (N:M)"
    USUARIOS ||--o{ DESPENSAS : tiene
    INGREDIENTES ||--o{ DESPENSAS : "está en"
    USUARIOS ||--o{ LISTAS_COMPRA : tiene
    LISTAS_COMPRA ||--|{ LINEAS_LISTA_COMPRA : contiene
    INGREDIENTES ||--o{ LINEAS_LISTA_COMPRA : "aparece en"
    USUARIOS ||--o{ COLECCIONES : crea
    COLECCIONES ||--o{ COLECCIONES_RECETAS : agrupa
    RECETAS ||--o{ COLECCIONES_RECETAS : "se guarda en (N:M)"
    RECETAS ||--|{ RECETAS_INGREDIENTES : usa
    INGREDIENTES ||--o{ RECETAS_INGREDIENTES : "forma parte de (N:M con cantidad)"
    RECETAS ||--|{ PASOS : "se explica en"
    RECETAS ||--o{ FOTOS_RECETAS : "tiene (1 portada + 4)"
    USUARIOS ||--o{ REGISTROS_COMIDA : registra
    RECETAS |o--o{ REGISTROS_COMIDA : "opcional: comida libre sin receta"
    USUARIOS ||--o{ NOTIFICACIONES : recibe

    USUARIOS {
        bigint id PK
        varchar nombre
        varchar email UK
        varchar contrasena
        varchar rol "ADMIN CHEF USUARIO"
        timestamp creado_en
        timestamp actualizado_en
    }
    PREFERENCIAS {
        bigint id PK
        varchar codigo UK "VEGETARIANA SIN_GLUTEN RAPIDA ECONOMICA"
    }
    INGREDIENTES {
        bigint id PK
        varchar nombre UK
        varchar unidad "GRAMOS MILILITROS UNIDADES"
        numeric calorias_por_unidad
        numeric precio_por_unidad
        boolean vegetariano
        boolean sin_gluten
    }
    RECETAS {
        bigint id PK
        varchar titulo
        varchar descripcion
        int tiempo_preparacion
        int raciones "1 a 12"
        varchar dificultad
        numeric calorias_por_racion "calculado"
        numeric coste_por_racion "calculado"
        boolean vegetariana "calculado"
        boolean sin_gluten "calculado"
        boolean activa "baja logica"
        bigint autor_id FK
        timestamp creado_en
        timestamp actualizado_en
    }
    RECETAS_INGREDIENTES {
        bigint id PK
        bigint receta_id FK
        bigint ingrediente_id FK
        numeric cantidad
    }
    PASOS {
        bigint id PK
        bigint receta_id FK
        int numero
        varchar descripcion
    }
    FOTOS_RECETAS {
        bigint id PK
        bigint receta_id FK
        varchar nombre_original
        varchar clave_disco UK
        varchar tipo_contenido
        bigint tamano
        int orden
        boolean portada
        timestamp subida_en
    }
    DESPENSAS {
        bigint id PK
        bigint usuario_id FK
        bigint ingrediente_id FK
        numeric cantidad
        date fecha_caducidad "NULL permitido"
    }
    LISTAS_COMPRA {
        bigint id PK
        bigint usuario_id FK
        varchar estado "ABIERTA CERRADA"
        timestamp creada_en
        timestamp cerrada_en
    }
    LINEAS_LISTA_COMPRA {
        bigint id PK
        bigint lista_id FK
        bigint ingrediente_id FK
        numeric cantidad
        boolean comprada
    }
    COLECCIONES {
        bigint id PK
        bigint usuario_id FK
        varchar nombre
        boolean favoritas
        timestamp creada_en
    }
    COLECCIONES_RECETAS {
        bigint id PK
        bigint coleccion_id FK
        bigint receta_id FK
        timestamp agregada_en
    }
    REGISTROS_COMIDA {
        bigint id PK
        bigint usuario_id FK
        bigint receta_id FK "NULL permitido"
        varchar descripcion_libre
        date fecha
        varchar momento "DESAYUNO COMIDA CENA"
        int raciones
        numeric calorias
        timestamp creado_en
    }
    NOTIFICACIONES {
        bigint id PK
        bigint usuario_id FK
        varchar tipo
        varchar mensaje
        varchar recurso
        bigint recurso_id
        boolean leida
        timestamp creada_en
        varchar clave "idempotencia"
    }
```
