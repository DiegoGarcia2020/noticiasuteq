# Práctica 4 - Noticias, Videos y Revistas UTEQ con Supabase

Aplicación Android desarrollada en **Kotlin** que consulta información institucional de la **UTEQ** desde **Supabase** usando el SDK `supabase-kt`. Contiene tres pantallas con **ListView** y elementos personalizados: las **últimas noticias**, los **videos de resúmenes semanales** y las **revistas mensuales**. Las imágenes se cargan desde Internet con **Glide** y los enlaces se abren mediante **Intent**.

<div align="center">
  <img src="capturas/noticias.png" alt="Noticias UTEQ" width="250"/>
  <img src="capturas/videos.png" alt="Videos UTEQ" width="250"/>
  <img src="capturas/revistas.png" alt="Revistas UTEQ" width="250"/>
</div>

## Pantallas

### 1. Noticias UTEQ (`NoticiasActivity`)

Archivo de diseño: `activity_noticias.xml` · Elemento de la lista: `ly_noticia.xml`
Tabla de Supabase: `noticias` · Últimas **10** noticias ordenadas por `fecha_publicacion` de forma **descendente**.

| Elemento | Componente | Descripción |
|---|---|---|
| Logo de la universidad | `ImageView` | Imagen `logouteq` en la parte superior |
| Lista de noticias | `ListView` | Muestra las noticias con `SimpleAdapter` y el diseño `ly_noticia` |
| Categoría | `TextView` | En verde, o en dorado si es "Académica" |
| Titular | `TextView` | Título de la noticia en negrita |
| Imagen de portada | `ImageView` | Cargada desde Internet con Glide |
| Fecha de publicación | `ImageView` + `TextView` | Ícono de calendario y texto "Publicada el: …" |
| Enlace | `ImageView` + `TextView` | Ícono web y URL subrayada; abre la noticia en el navegador |
| Pie de página | `TextView` | Texto "UTEQ 2025" en la parte inferior |

### 2. Videos de resúmenes semanales (`VideosActivity`)

Archivo de diseño: `activity_videos.xml` · Elemento de la lista: `ly_video.xml`
Tabla de Supabase: `videos_youtube` · Últimos **10** videos ordenados por `fecha_publicacion` de forma **descendente**.

| Elemento | Componente | Descripción |
|---|---|---|
| Escudo y logo | `ImageView` | Imágenes `logoputeq` y `videos` (UTEQ Noticias) en la parte superior |
| Lista de videos | `ListView` | Muestra los videos con `SimpleAdapter` y el diseño `ly_video` |
| Título del video | `TextView` | Título en negrita |
| Imagen de portada | `ImageView` | Cargada con Glide; al tocarla se abre el video |
| Fecha de publicación | `ImageView` + `TextView` | Ícono de calendario y texto "Publicado el: …" |
| Enlace | `ImageView` + `TextView` | Ícono de YouTube y URL subrayada; abre el video en YouTube o en el navegador |
| Pie de página | `TextView` | Texto "UTEQ 2025" en la parte inferior |

### 3. Revistas mensuales (`RevistasActivity`)

Archivo de diseño: `activity_revistas.xml` · Elemento de la lista: `ly_revista.xml`
Tabla de Supabase: `revistas` · Últimas **10** ediciones ordenadas por `anio` y `mes` de forma **descendente**.

| Elemento | Componente | Descripción |
|---|---|---|
| Escudo y logo | `ImageView` | Imágenes `logoputeq` y `videos` (UTEQ Noticias) en la parte superior |
| Lista de revistas | `ListView` | Muestra las revistas con `SimpleAdapter` y el diseño `ly_revista` |
| Portada | `ImageView` | Lado **izquierdo**, cargada con Glide |
| Título | `TextView` | Lado **derecho**, en verde y negrita |
| Año y mes | `ImageView` + `TextView` | Ícono de calendario y texto "Año: 2025 Mes 6" |
| Enlace | `ImageView` + `TextView` | Ícono de PDF y URL subrayada; abre la revista en el navegador |
| Pie de página | `TextView` | Texto "UTEQ 2025" en la parte inferior |

## Estructura del proyecto

```
com.example.noticiasuteq/
├── NoticiasActivity.kt
├── VideosActivity.kt
├── RevistasActivity.kt
├── data/
│   └── SupabaseManager.kt         # Cliente de Supabase con el módulo Postgrest
├── models/
│   ├── Noticia.kt                 # @Serializable - tabla noticias
│   ├── Video.kt                   # @Serializable - tabla videos_youtube
│   └── Revista.kt                 # @Serializable - tabla revistas
└── utils/
    └── SupabaseErrorHandler.kt    # Diálogo de error de conexión
```

## Detalles técnicos

- **Lenguaje:** Kotlin.
- **Conexión a Supabase:** librería `supabase-kt` (BOM `3.6.0`) con el módulo `postgrest-kt` y el cliente `ktor-client-android`.
- **Consultas:** `from("tabla").select { order(..., Order.DESCENDING); limit(10) }.decodeList<Modelo>()`, ejecutadas con corrutinas (`lifecycleScope.launch`).
- **Serialización:** plugin `org.jetbrains.kotlin.plugin.serialization`; los modelos usan `@Serializable` y `@SerialName("fecha_publicacion")`.
- **ListView personalizado:** `SimpleAdapter` con una lista de `mapOf(...)` que une cada dato con un `id` del layout del elemento, y un `ViewBinder` para:
  - cargar las imágenes con **Glide** (`com.github.bumptech.glide:glide:4.16.0`),
  - subrayar los enlaces (`Paint.UNDERLINE_TEXT_FLAG`) y abrirlos al tocarlos,
  - cambiar el color de la categoría de la noticia.
- **Apertura de enlaces:** `Intent(Intent.ACTION_VIEW, url.toUri())`, que abre el navegador o la app de YouTube.
- **Íconos:** vectores `ic_calendario`, `ic_web`, `ic_youtube` e `ic_pdf` en `res/drawable`.
- **Credenciales:** `SUPABASE_URL` y `SUPABASE_KEY` se leen desde `local.properties` y se exponen con `buildConfigField` en `BuildConfig`.
- **Permisos:** `android.permission.INTERNET` en el `AndroidManifest.xml`.
- **Pantalla de inicio:** se define en el `AndroidManifest.xml` mediante el `intent-filter` con `MAIN` y `LAUNCHER` en la actividad que se quiere ejecutar.
- **SDK:** mínimo 30 (Android 11), objetivo 37.

## Base de datos

Las tablas `noticias`, `videos_youtube` y `revistas` tienen **RLS** activado, con una política de solo lectura (`lectura_publica`) para el rol `anon`.

| Tabla | Columnas utilizadas |
|---|---|
| `noticias` | `id`, `titulo`, `categoria`, `fecha_publicacion`, `url`, `imagen` |
| `videos_youtube` | `id`, `titulo`, `fecha_publicacion`, `url`, `imagen` |
| `revistas` | `id`, `titulo`, `anio`, `mes`, `url`, `imagen` |

## Configuración

Agrega en el archivo `local.properties` (en la raíz del proyecto):

```properties
SUPABASE_URL=https://TU-PROYECTO.supabase.co
SUPABASE_KEY=TU_ANON_KEY
```

> `local.properties` está incluido en `.gitignore`, por lo que las credenciales no se suben al repositorio.
