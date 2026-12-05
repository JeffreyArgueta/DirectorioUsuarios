# SPEC – Directorio de Publicaciones (versión 2, rama `version-2`)

## 1. Objetivo
Refactor de la app «Directorio de Usuarios» (versión 1, `/users`) a una app que consume el recurso `/posts` de `https://dummyjson.com/`: listar, buscar, ver en detalle (con comentarios) y crear (simulado) publicaciones.

La estructura, la arquitectura (Activity → ViewModel → Retrofit) y la mayor parte de las pantallas de la versión 1 se conservan; cambian el dominio (usuarios → publicaciones), los campos mostrados, el formulario de creación y la pantalla de detalle.

## 2. Condiciones obligatorias
| Condición | Valor |
| --- | --- |
| Lenguaje | Kotlin |
| Interfaz | Vistas XML + View Binding (sin Jetpack Compose) |
| `minSdk` | 26 |
| HTTP/JSON | Retrofit + Gson (`converter-gson`) |
| Paquete base | `com.example.directoriousuarios` (se mantiene) |
| Reglas de estilo y estructura | `guia_android_kotlin_xml.md` |

La API no requiere clave.

## 3. API
Base URL: `https://dummyjson.com/` (termina en `/`).

| Operación | Método y ruta | Respuesta |
| --- | --- | --- |
| Listado | `GET posts` | `{ "posts": [...], "total", "skip", "limit" }` |
| Detalle | `GET posts/{id}` | Una publicación |
| Búsqueda | `GET posts/search?q=love` | Misma forma que el listado |
| Crear | `POST posts/add` | Body `{title, body, userId}`; la API simula el guardado y responde con la publicación y un `id` nuevo; no persiste |
| Comentarios | `GET posts/{id}/comments` | `{ "comments": [...], "total", "skip", "limit" }` |

Forma de una publicación: `id`, `title`, `body`, `tags` (lista de texto), `reactions {likes, dislikes}`, `views`, `userId`.
Forma de un comentario: `id`, `body`, `postId`, `likes`, `user {id, username, fullName}`.
Todo campo no esencial se declara nullable.

## 4. Requerimientos funcionales

### RF1 – Configuración (1.5 pts)
- `android.permission.INTERNET` en el manifiesto (ya existe; se conserva).
- Retrofit con `GsonConverterFactory` y la URL base (ya existe; se conserva).
- `data class` nuevas para publicación, respuesta de lista, cuerpo de creación, comentario y respuesta de comentarios.
- Criterio: la app compila y realiza llamadas a `/posts` correctamente.

### RF2 – Listado (3 pts)
- `MainActivity` muestra un `RecyclerView` con, por fila: **título** (`title`), **cantidad de vistas** (`views`) y **etiquetas** (`tags`).
- Se carga automáticamente al abrir la pantalla con `GET posts`.
- Etiquetas vacías o ausentes: se muestra un texto de reemplazo («Sin etiquetas»).
- Estado vacío visible si no hay filas.
- Criterio: cada fila muestra los tres datos de la publicación devuelta por la API.

### RF3 – Detalle (2 pts)
- Tocar una fila abre `DetalleActivity` y le envía el `id` con `Intent.putExtra`.
- `DetalleActivity` consulta `GET posts/{id}` y muestra la información completa: título, contenido (`body`), etiquetas, vistas, reacciones (likes y dislikes) y `userId`.
- Si el `id` falta o es inválido, se informa con un Toast y se cierra la pantalla.
- Criterio: el detalle corresponde a la publicación tocada.

### RF4 – Búsqueda (1.5 pts)
- En `MainActivity`: `EditText` (dentro de `TextInputLayout`) y botón «Buscar».
- Muestra en el mismo `RecyclerView` los resultados de `GET posts/search?q=<texto>`.
- Texto vacío: se recarga el listado completo.
- `IME_ACTION_SEARCH` equivale al botón.
- Sin coincidencias: estado vacío (no es un error).

### RF5 – Crear (1 pt)
- Botón (FAB) en `MainActivity` que abre un formulario con **título** y **contenido (body)**.
- `userId` se envía siempre con valor `1` (no se muestra ni se edita).
- Validación: ambos campos obligatorios (error en el `TextInputLayout`); el diálogo no se cierra si hay error.
- Al guardar: `POST posts/add` con `{title, body, userId: 1}` y `Toast` con el `id` devuelto.
- La publicación creada no aparece en el listado (la API no la persiste).

### RF6 – Carga y errores (1 pt)
- `ProgressBar` visible mientras se espera cualquier respuesta (listado, búsqueda, detalle, comentarios, creación); botones deshabilitados durante la carga que corresponda.
- Sin internet, error HTTP o JSON inválido: `Toast` con mensaje de error; la app no se cierra.
- Mensajes distinguen: sin conexión, error del servidor (HTTP), respuesta inválida y error desconocido.
- Los avisos son de un solo uso (no se repiten al recrear la pantalla).

### RF7 – Comentarios en el detalle (requerimiento adicional)
- En `DetalleActivity`, tras mostrar la publicación, se consulta `GET posts/{id}/comments` y se listan los comentarios.
- Cada comentario muestra: autor (`user.fullName`, con `username` como alternativa), texto (`body`) y likes.
- Sin comentarios: texto «Esta publicación no tiene comentarios».
- Si falla la carga de comentarios, la publicación sigue visible y se informa con un Toast; si falla la publicación, no se piden los comentarios.
- Se muestra un encabezado con el total de comentarios.

## 5. Cambios respecto a la versión 1
| Tema | Versión 1 | Versión 2 |
| --- | --- | --- |
| Recurso | `users` | `posts` |
| Campos en lista | nombre, apellido, correo (+ foto) | título, vistas, etiquetas |
| Formulario de crear | nombre, apellido | título, contenido; `userId = 1` |
| Detalle | datos del usuario | datos de la publicación + comentarios |
| Imágenes / Glide | Sí (extra) | **No**: no hay imágenes; se elimina la dependencia y los recursos asociados |
| Textos | Usuario/nombre/correo | Publicación/título/vistas/etiquetas |

## 6. Requisitos no funcionales
- Material 3 con aspecto por defecto del tema; sin colores ni estilos de marca.
- Textos visibles en `strings.xml`.
- Orientación bloqueada en vertical (se conserva).
- Modo claro/oscuro del tema existente.
- Insets (barras y teclado) como en la guía.
- Las llamadas de red no bloquean el hilo principal.
- No se escriben pruebas automatizadas (regla de la guía); verificación manual.
- No se agregan dependencias nuevas; sí se **quita Glide**. Se conservan Retrofit, converter-gson, lifecycle-viewmodel-ktx y recyclerview.

## 7. Fuera de alcance
Paginación, persistencia local, edición/eliminación, comentar desde la app, autenticación, imágenes, soporte de orientación horizontal.

## 8. Casos de comprobación manual
1. Abrir con internet: progreso y luego lista con título, vistas y etiquetas por fila.
2. Tocar una fila: detalle con título, contenido, etiquetas, vistas, reacciones y `userId` de la misma publicación; debajo, los comentarios.
3. Publicación sin comentarios: aparece el mensaje correspondiente (probar con varias publicaciones).
4. Buscar «love»: la lista se reemplaza; buscar «zzzz»: estado vacío; buscar vacío: lista completa.
5. Crear con campos vacíos: errores en los campos. Con datos: Toast con el id (diálogo cierra).
6. Modo avión: abrir, buscar, abrir detalle y crear muestran Toast de error sin cerrar la app.
7. Comentarios fallan pero la publicación carga: se ve la publicación y el Toast (difícil de reproducir; revisar por lectura de código).
8. Orientación bloqueada en vertical; modo oscuro legible; barras del sistema y teclado no tapan contenido.
9. No quedan referencias visibles a «usuarios» en pantallas, ni a Glide en Gradle.
