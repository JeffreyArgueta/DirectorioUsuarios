# DESIGN – Directorio de Publicaciones (versión 2)

Sigue `guia_android_kotlin_xml.md`: Activity → ViewModel → servicio Retrofit → API; Kotlin explícito (`if`/`for`/`when`), Material por defecto, IDs con prefijo de tipo. Es un refactor de la versión 1: se renombra el dominio y se añade la sección de comentarios.

## 1. Estructura de paquetes (`com.example.directoriousuarios`)
```
MainActivity.kt                 listado, búsqueda, crear
DetalleActivity.kt              detalle + comentarios
PublicacionesViewModel.kt       lista/búsqueda/creación   (antes UsuariosViewModel)
DetalleViewModel.kt             detalle + comentarios
Errores.kt                      mensajeDeError (sin cambios)
adaptadores/AdaptadorPublicacion.kt     (antes AdaptadorUsuario)
adaptadores/AdaptadorComentario.kt      NUEVO
data/Publicacion.kt             (antes Usuario.kt; elimina Direccion/Empresa)
data/RespuestaPublicaciones.kt  (antes RespuestaUsuarios.kt)
data/NuevaPublicacion.kt        (antes NuevoUsuario.kt)
data/Comentario.kt              NUEVO (Comentario, AutorComentario)
data/RespuestaComentarios.kt    NUEVO
services/ServicioPublicaciones.kt  (antes ServicioUsuarios.kt)
services/ClienteApi.kt          sin cambios salvo el tipo del servicio
```
Se mantiene el paquete base; los renombres se hacen con «Refactor → Rename» para actualizar referencias y bindings.

## 2. Modelos (`data/`)
```kotlin
data class Publicacion(
    val id: Int,
    val title: String?,
    val body: String?,
    val tags: List<String>?,
    val reactions: Reacciones?,
    val views: Int?,
    val userId: Int?
)
data class Reacciones(val likes: Int?, val dislikes: Int?)
data class RespuestaPublicaciones(val posts: List<Publicacion>?, val total: Int?)
data class NuevaPublicacion(val title: String, val body: String, val userId: Int)

data class Comentario(val id: Int, val body: String?, val postId: Int?, val likes: Int?, val user: AutorComentario?)
data class AutorComentario(val id: Int?, val username: String?, val fullName: String?)
data class RespuestaComentarios(val comments: List<Comentario>?, val total: Int?)
```
Los nombres de propiedad coinciden con el JSON (sin `@SerializedName`). `userId` en `NuevaPublicacion` se declara sin valor por defecto y el ViewModel lo pasa explícitamente (`NuevaPublicacion(titulo, contenido, 1)`), para que el valor `1` quede siempre visible en el código y en el JSON enviado. En la respuesta de `add`, la publicación se lee con `Publicacion`; solo interesa `id`.

## 3. Servicio Retrofit (`services/`)
```kotlin
interface ServicioPublicaciones {
    @GET("posts") suspend fun listar(): RespuestaPublicaciones
    @GET("posts/{id}") suspend fun detalle(@Path("id") id: Int): Publicacion
    @GET("posts/search") suspend fun buscar(@Query("q") texto: String): RespuestaPublicaciones
    @GET("posts/{id}/comments") suspend fun comentarios(@Path("id") id: Int): RespuestaComentarios
    @POST("posts/add") suspend fun crear(@Body publicacion: NuevaPublicacion): Publicacion
}
```
`ClienteApi.servicio` pasa a ser de tipo `ServicioPublicaciones`; la URL base no cambia.

## 4. Estado y ViewModels

### 4.1 `PublicacionesViewModel`
Misma mecánica que `UsuariosViewModel`:
- `EstadoPublicaciones`: `Cargando`, `Exito(publicaciones: List<Publicacion>)`.
- `mensajeError: StateFlow<Int?>` + `consumirError()`.
- `estadoCreacion: StateFlow<EstadoCreacion>` (`Inactivo`, `Guardando`, `Creado(id)`, `Fallo(mensaje)`) + `consumirCreacion()`.
- `cargarPublicaciones()`, `buscar(texto)` (vacío → carga completa; cancela el trabajo anterior), `crear(titulo, contenido)` (envía `NuevaPublicacion(titulo, contenido, 1)`; ignora un segundo envío en curso).
- Ante error se conserva la última lista mostrada.

### 4.2 `DetalleViewModel`
```kotlin
sealed interface EstadoDetalle {
    data object Cargando : EstadoDetalle
    data class Exito(val publicacion: Publicacion?, val comentarios: List<Comentario>) : EstadoDetalle
}
```
- `cargar(id)` se ejecuta una sola vez (`solicitado`). Flujo secuencial dentro de un `viewModelScope.launch`:
  1. `Cargando`.
  2. `detalle(id)`; si falla → `Exito(null, emptyList())` + `mensajeError`, **no** pide comentarios.
  3. `comentarios(id)`; si falla → `Exito(publicacion, emptyList())` + `mensajeError`.
  4. Éxito completo → `Exito(publicacion, comentarios)`.
- Un único `mensajeError` por carga evita Toasts duplicados cuando no hay red.
- Traducción de errores en `mensajeDeError()` (sin cambios): `IOException`, `HttpException`, `JsonParseException`, otro.

## 5. Pantallas

### 5.1 `activity_main.xml`
Sin cambios estructurales: `tilBusqueda/edtBusqueda`, `btnBuscar`, `rcvUsuarios` → renombrar a `rcvPublicaciones`, `txvVacio`, `progreso`, `fabAgregar`. Se actualizan los textos (`hint_buscar`: «Buscar publicación», `crear_publicacion`) y `contentDescription` del FAB.

### 5.2 `item_publicacion.xml` (antes `item_usuario.xml`)
`MaterialCardView` (clickable, focusable) con `LinearLayout` vertical y sin imagen:
- `txvTitulo`: título (`textAppearanceTitleMedium`, máx. 2 líneas con `ellipsize="end"`).
- `txvVistas`: «Vistas: N» (`getString(R.string.vistas, n)`).
- `txvEtiquetas`: etiquetas unidas por «, » o `@string/sin_etiquetas`.

### 5.3 `AdaptadorPublicacion`
Igual que `AdaptadorUsuario` (`alSeleccionar: (Publicacion) -> Unit`, `actualizarPublicaciones`, `notifyDataSetChanged`), sin Glide. Se construye el texto de etiquetas con un `for` explícito (guía: sin encadenados).

### 5.4 `activity_detalle.xml`
`NestedScrollView` (`id=main`, `fillViewport`) con `LinearLayout` vertical:
```
txvTitulo
etiqueta+valor: Contenido (txvContenido), Etiquetas (txvEtiquetas), Vistas (txvVistas),
                Reacciones (txvReacciones: «Me gusta: N · No me gusta: N»), Usuario (txvUserId)
txvEncabezadoComentarios («Comentarios (N)»)
rcvComentarios  (wrap_content, nestedScrollingEnabled=false)
txvSinComentarios (gone)
progreso (centrado, gone)
```
Todo el contenido (menos `progreso`) se envuelve en `grupoDetalle` (como en la v1) para ocultarlo mientras carga. El `RecyclerView` de comentarios usa `wrap_content` dentro del scroll de la pantalla porque la cantidad de comentarios por publicación es pequeña; `nestedScrollingEnabled=false` evita doble desplazamiento. Intent: `EXTRA_PUBLICACION_ID = "publicacionId"` (antes `usuarioId`), leído con `getIntExtra(..., -1)`.

### 5.5 `item_comentario.xml` y `AdaptadorComentario`
`MaterialCardView` con `txvAutor` (`user.fullName`, o `username`, o «Anónimo»), `txvComentario` (`body`) y `txvLikesComentario` («Me gusta: N»). Adaptador estándar con `actualizarComentarios(List<Comentario>)`.

### 5.6 Diálogo `dialog_crear_publicacion.xml` (antes `dialog_crear_usuario.xml`)
`tilTitulo/edtTitulo` (`textCapSentences`, `actionNext`) y `tilContenido/edtContenido` (`textMultiLine|textCapSentences`, `minLines=3`, `gravity=top`). Misma lógica: `AlertDialog.Builder`, listener de «Guardar» asignado tras `show()`, valida con `trim()`, llama a `viewModel.crear(titulo, contenido)` y cierra. `userId` no se muestra.

## 6. Manifiesto
Sin cambios funcionales: `INTERNET`, `MainActivity` (`LAUNCHER`, `portrait`, `adjustResize`) y `DetalleActivity` (`exported=false`, `portrait`).

## 7. Dependencias
- **Se elimina** `com.github.bumptech.glide:glide` (y su versión/alias) de `libs.versions.toml` y `app/build.gradle.kts`.
- Se conservan Retrofit y converter-gson `3.0.0`, `lifecycle-viewmodel-ktx 2.10.0`, `recyclerview 1.3.2`.
- Sin dependencias nuevas.

## 8. Recursos
- **Eliminar:** `drawable/ic_usuario.xml`; string `foto_usuario`; layouts/etiquetas de usuario (`etiqueta_usuario`, `etiqueta_correo`, `etiqueta_telefono`, `etiqueta_edad`, `etiqueta_genero`, `etiqueta_nacimiento`, `etiqueta_direccion`, `etiqueta_empresa`, `etiqueta_cargo`, `etiqueta_nombre`, `etiqueta_apellido`).
- **Conservar:** `drawable/ic_agregar.xml`.
- **Nuevas strings:** `hint_buscar` (actualizada), `crear_publicacion`, `etiqueta_titulo`, `etiqueta_contenido`, `vistas` («Vistas: %1$d»), `sin_etiquetas`, `etiqueta_etiquetas`, `etiqueta_reacciones`, `reacciones` («Me gusta: %1$d · No me gusta: %2$d»), `etiqueta_userid`, `encabezado_comentarios` («Comentarios (%1$d)»), `sin_comentarios`, `autor_anonimo`, `likes_comentario` («Me gusta: %1$d»), `publicacion_creada` («Publicación creada con id %1$d»), `error_id_invalido` (se conserva) y `no_disponible` (se conserva).
- `app_name` pasa a «Directorio Publicaciones» (el `applicationId` y el tema `Theme.DirectorioUsuarios` se conservan para no romper la instalación ni referencias).

## 9. Decisiones
- Refactor por renombre: se reutiliza la arquitectura probada de la v1; el riesgo está en los renombres, no en la lógica.
- Carga secuencial detalle → comentarios en un solo trabajo: simplifica el estado y evita Toasts duplicados.
- Comentarios en `RecyclerView` dentro de un scroll: aceptable por volumen pequeño; se deja documentado.
- Sin imágenes: se elimina Glide en lugar de dejar una dependencia sin uso.
