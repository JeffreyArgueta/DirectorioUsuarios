# PLAN – Directorio de Publicaciones (versión 2, rama `version-2`)

Refactor de la app de usuarios (v1) a publicaciones (`/posts`) más comentarios en el detalle. Criterios en `SPEC.md`, diseño en `DESIGN.md`, desglose en `TASKS.md`.

## Punto de partida
La v1 está completa y probada: Retrofit/Gson, `MainActivity` (lista, búsqueda, FAB + diálogo), `DetalleActivity`, ViewModels con `StateFlow`, errores de un solo uso, Glide, orientación vertical fija. Estructura de paquetes y reglas de la guía se mantienen. `applicationId`, paquete base y tema no cambian.

## Estrategia
Cada fase termina con una compilación y una prueba manual, salvo la Fase 1, que solo compila junto con la Fase 2 porque las pantallas aún usan los modelos de la v1. Primero se cambia la capa de datos (modelos y servicio), luego cada pantalla en el mismo orden de la v1, y al final se agregan los comentarios y se limpian los restos de la v1. Los renombres se hacen con las herramientas de refactor de Android Studio (Rename) para actualizar bindings, IDs y referencias a la vez.

## Fases

### Fase 1 – Capa de datos (RF1)
1. Renombrar y reemplazar modelos: `Usuario` → `Publicacion` (+ `Reacciones`), `RespuestaUsuarios` → `RespuestaPublicaciones` (campo `posts`), `NuevoUsuario` → `NuevaPublicacion` (`title`, `body`, `userId`). Eliminar `Direccion` y `Empresa`.
2. Crear `Comentario`, `AutorComentario` y `RespuestaComentarios`.
3. Renombrar `ServicioUsuarios` → `ServicioPublicaciones` con los cinco endpoints (`posts`, `posts/{id}`, `posts/search`, `posts/{id}/comments`, `posts/add`).
4. Ajustar `ClienteApi`.
5. Verificar: la app aún no compila por las pantallas; compilar tras la fase 2.

### Fase 2 – Listado (RF2) y errores base (RF6)
1. Renombrar `UsuariosViewModel` → `PublicacionesViewModel` y adaptar a `Publicacion`/`crear(titulo, contenido)` (la creación se completa en la fase 5, pero la firma se deja lista).
2. Reemplazar `item_usuario.xml` por `item_publicacion.xml` (título, vistas, etiquetas, sin imagen) y renombrar `AdaptadorUsuario` → `AdaptadorPublicacion`; quitar Glide del adaptador.
3. Actualizar `activity_main.xml` (`rcvUsuarios` → `rcvPublicaciones`) y `MainActivity`.
4. Actualizar strings (listado, vistas, sin etiquetas, textos de búsqueda).
5. Verificar: la lista muestra título, vistas y etiquetas; errores con Toast.

### Fase 3 – Detalle de la publicación (RF3)
1. `activity_detalle.xml`: reemplazar campos de usuario por título, contenido, etiquetas, vistas, reacciones y `userId`; quitar la imagen.
2. `DetalleViewModel`: usar `Publicacion` y `detalle(id)`; mantener la carga única y el aviso de un solo uso.
3. `DetalleActivity`: nuevos campos, `EXTRA_PUBLICACION_ID`, valores nulos → «No disponible».
4. `MainActivity` envía el id con el nuevo extra.
5. Verificar: el detalle coincide con la fila tocada.

### Fase 4 – Búsqueda (RF4)
1. Apuntar `buscar()` a `posts/search`.
2. Actualizar hint y textos.
3. Verificar: «love», sin resultados, vacío, tecla de búsqueda.

### Fase 5 – Crear (RF5)
1. Reemplazar el diálogo por `dialog_crear_publicacion.xml` (título y contenido multilínea).
2. `MainActivity.mostrarDialogoCrear()` valida ambos campos y llama a `crear(titulo, contenido)`.
3. `crear()` envía `NuevaPublicacion(titulo, contenido, 1)`.
4. Toast «Publicación creada con id N».
5. Verificar: campos vacíos, éxito, sin internet.

### Fase 6 – Comentarios en el detalle (RF7)
1. `item_comentario.xml` y `AdaptadorComentario`.
2. Ampliar `activity_detalle.xml`: encabezado de comentarios, `rcvComentarios`, mensaje de vacío; el scroll pasa a `NestedScrollView` (o se conserva `ScrollView`) con `nestedScrollingEnabled=false` en la lista.
3. `DetalleViewModel`: tras `detalle(id)`, pedir `comentarios(id)` en el mismo trabajo; `EstadoDetalle.Exito(publicacion, comentarios)`; un único mensaje de error.
4. `DetalleActivity`: pintar comentarios, total y estado vacío.
5. Verificar: publicaciones con y sin comentarios; fallo de red.

### Fase 7 – Limpieza y verificación final
1. Quitar Glide de `libs.versions.toml` y `app/build.gradle.kts`.
2. Eliminar `ic_usuario.xml`, strings y layouts sin uso (`foto_usuario`, etiquetas de usuario, `dialog_crear_usuario.xml`).
3. Actualizar `app_name` a «Directorio Publicaciones».
4. Buscar con «Find in Files» restos de `Usuario`, `usuario`, `users`, `Glide` y `R.string` huérfanas.
5. Ejecutar Lint y compilar debug/release.
6. Recorrer los casos manuales de `SPEC.md` §8 y la lista de la guía.

## Riesgos y mitigaciones
| Riesgo | Mitigación |
| --- | --- |
| Renombres dejan referencias rotas (bindings, IDs, strings) | Usar Rename de Android Studio; compilar al final de cada fase; buscar restos con búsqueda global. |
| `userId` no se envía o se envía distinto de 1 | Constante única `1` en el ViewModel; comprobar el JSON de la petición en Logcat o con la respuesta de la API. |
| Dos toasts por fallo (detalle y comentarios) | Carga secuencial y un único `mensajeError` por carga. |
| `RecyclerView` dentro de scroll recorta o hace doble scroll | `wrap_content` + `nestedScrollingEnabled=false`; volumen pequeño de comentarios. |
| Publicaciones con `tags` vacío o nulo | Texto de reemplazo «Sin etiquetas». |
| Comentarios con `user` nulo | Autor alternativo `username`, luego «Anónimo». |
| Quitar Glide rompe imports | Eliminar imports junto con el uso en el adaptador/Detalle en las fases 2 y 3; el Gradle se limpia al final. |

## Reglas que se respetan
Sin Compose, sin pruebas automatizadas escritas, sin dependencias nuevas (solo se quita Glide), Material por defecto, cadenas en `strings.xml`, estilo Kotlin explícito, orientación vertical fija.
