# TASKS – Directorio de Publicaciones (versión 2)

Leyenda: `[ ]` pendiente. Puntos entre paréntesis = requerimiento de `SPEC.md`. Rama: `version-2`.

## Fase 1 – Capa de datos (RF1, 1.5 pts)
- [x] T1.1 Renombrar `data/Usuario.kt` → `Publicacion.kt` con `id`, `title`, `body`, `tags`, `reactions`, `views`, `userId` (nullable salvo `id`); crear `Reacciones`. Eliminar `Direccion` y `Empresa`.
- [x] T1.2 Renombrar `RespuestaUsuarios` → `RespuestaPublicaciones` (`posts`, `total`).
- [x] T1.3 Renombrar `NuevoUsuario` → `NuevaPublicacion(title, body, userId)`.
- [x] T1.4 Crear `data/Comentario.kt` (`Comentario`, `AutorComentario`) y `data/RespuestaComentarios.kt`.
- [x] T1.5 Renombrar `ServicioUsuarios` → `ServicioPublicaciones` con `listar`, `detalle`, `buscar`, `comentarios`, `crear` (rutas `posts…`).
- [x] T1.6 Ajustar `ClienteApi` al nuevo servicio (URL base sin cambios).
- [x] T1.7 Confirmar que `INTERNET` sigue en el manifiesto.

## Fase 2 – Listado y carga/errores (RF2 3 pts, RF6 1 pt)
- [x] T2.1 Renombrar `UsuariosViewModel` → `PublicacionesViewModel`, `EstadoUsuarios` → `EstadoPublicaciones`; `cargarPublicaciones()`.
- [x] T2.2 Crear `item_publicacion.xml` (`txvTitulo`, `txvVistas`, `txvEtiquetas`) y borrar `item_usuario.xml`.
- [x] T2.3 Renombrar `AdaptadorUsuario` → `AdaptadorPublicacion`: título, «Vistas: N», etiquetas unidas con `for`, texto «Sin etiquetas» si no hay; quitar Glide.
- [x] T2.4 `activity_main.xml`: `rcvUsuarios` → `rcvPublicaciones`; actualizar `tools:listitem`.
- [x] T2.5 `MainActivity`: usar los nombres nuevos, ViewModel, adaptador y binding.
- [x] T2.6 Strings: `vistas`, `sin_etiquetas`, `hint_buscar` («Buscar publicación»), `sin_resultados` («No se encontraron publicaciones»).
- [ ] T2.7 Probar: lista con título, vistas y etiquetas; modo avión muestra Toast sin cierre.

## Fase 3 – Detalle (RF3, 2 pts)
- [x] T3.1 `activity_detalle.xml`: título, contenido, etiquetas, vistas, reacciones y `userId`; quitar `imgDetalle` y campos de usuario.
- [x] T3.2 Strings: `etiqueta_titulo`, `etiqueta_contenido`, `etiqueta_etiquetas`, `etiqueta_reacciones`, `reacciones`, `etiqueta_userid`.
- [x] T3.3 `DetalleViewModel`: tipos `Publicacion`; `EstadoDetalle.Exito(publicacion, comentarios)`; `cargar(id)` una sola vez.
- [x] T3.4 `DetalleActivity`: pintar los campos nuevos (nulos → «No disponible»); renombrar el extra a `EXTRA_PUBLICACION_ID = "publicacionId"`.
- [x] T3.5 `MainActivity`: lanzar `DetalleActivity` con el extra nuevo.
- [ ] T3.6 Probar: el detalle coincide con la fila tocada; id inválido no rompe; error de red muestra Toast.

## Fase 4 – Búsqueda (RF4, 1.5 pts)
- [x] T4.1 `PublicacionesViewModel.buscar()` usa `posts/search?q=` (vacío → listado).
- [x] T4.2 Confirmar botón «Buscar», `IME_ACTION_SEARCH`, cierre del teclado y deshabilitado durante la carga.
- [ ] T4.3 Probar: «love», «zzzz», vacío, tecla de búsqueda, modo avión.

## Fase 5 – Crear (RF5, 1 pt)
- [x] T5.1 Crear `dialog_crear_publicacion.xml` (`tilTitulo/edtTitulo`, `tilContenido/edtContenido` multilínea) y borrar `dialog_crear_usuario.xml`.
- [x] T5.2 Strings: `crear_publicacion`, `publicacion_creada` («Publicación creada con id %1$d»); actualizar `contentDescription` del FAB.
- [x] T5.3 `PublicacionesViewModel.crear(titulo, contenido)` envía `NuevaPublicacion(titulo, contenido, 1)`.
- [x] T5.4 `MainActivity.mostrarDialogoCrear()`: validar ambos campos con `trim()`, errores en los `TextInputLayout`, diálogo abierto si hay error.
- [x] T5.5 Toast con el id devuelto y aviso de un solo uso (`consumirCreacion()`).
- [ ] T5.6 Probar: vacíos, un solo campo vacío, éxito (Toast con id), sin internet.

## Fase 6 – Comentarios en el detalle (RF7)
- [x] T6.1 Crear `item_comentario.xml` (`txvAutor`, `txvComentario`, `txvLikesComentario`).
- [x] T6.2 Crear `adaptadores/AdaptadorComentario.kt` con `actualizarComentarios(List<Comentario>)`.
- [x] T6.3 `activity_detalle.xml`: `txvEncabezadoComentarios`, `rcvComentarios` (`wrap_content`, `nestedScrollingEnabled=false`), `txvSinComentarios`.
- [x] T6.4 Strings: `encabezado_comentarios`, `sin_comentarios`, `autor_anonimo`, `likes_comentario`.
- [x] T6.5 `DetalleViewModel`: tras `detalle(id)` pedir `comentarios(id)` en el mismo trabajo; si el detalle falla no se piden; si fallan los comentarios se conserva la publicación; un único `mensajeError`.
- [x] T6.6 `DetalleActivity`: configurar `LinearLayoutManager` y adaptador; mostrar total, lista o mensaje de vacío; autor = `fullName` → `username` → «Anónimo».
- [ ] T6.7 Probar: publicación con comentarios, sin comentarios, modo avión.

## Fase 7 – Limpieza y verificación final
- [ ] T7.1 Quitar Glide de `gradle/libs.versions.toml` y `app/build.gradle.kts`.
- [ ] T7.2 Eliminar `drawable/ic_usuario.xml` y strings sin uso (`foto_usuario`, `etiqueta_usuario`, `etiqueta_correo`, `etiqueta_telefono`, `etiqueta_edad`, `etiqueta_genero`, `etiqueta_nacimiento`, `etiqueta_direccion`, `etiqueta_empresa`, `etiqueta_cargo`, `etiqueta_nombre`, `etiqueta_apellido`, `usuario_creado`).
- [ ] T7.3 `app_name` → «Directorio Publicaciones».
- [ ] T7.4 Búsqueda global de restos: `Usuario`, `usuario`, `users`, `Glide`, `imgUsuario`.
- [ ] T7.5 Ejecutar Lint y compilar debug y release; revisar advertencias nuevas.
- [ ] T7.6 Recorrer los casos de `SPEC.md` §8 y la lista de la guía (Activities registradas, IDs vs binding, teclado/insets, validación previa, estados vacíos y errores).
- [ ] T7.7 Confirmar que no se crearon ni modificaron pruebas automatizadas.

## Mapa de puntos
| Requerimiento | Pts | Tareas |
| --- | --- | --- |
| Configuración | 1.5 | T1.* |
| Listado | 3 | T2.* |
| Detalle | 2 | T3.* |
| Búsqueda | 1.5 | T4.* |
| Crear | 1 | T5.* |
| Carga y errores | 1 | T2.1, T2.5–T2.7 y errores en T3–T6 |
| Comentarios (adicional) | – | T6.* |
