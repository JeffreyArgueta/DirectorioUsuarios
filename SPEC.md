# SPEC – Directorio de Usuarios

## 1. Objetivo
Aplicación Android que consume la API pública `https://dummyjson.com/` para listar, buscar, consultar en detalle y crear (simulado) usuarios.

## 2. Condiciones obligatorias
| Condición | Valor |
| --- | --- |
| Lenguaje | Kotlin |
| Interfaz | Vistas XML + View Binding (sin Jetpack Compose) |
| `minSdk` | 26 |
| HTTP/JSON | Retrofit + Gson (`converter-gson`) |
| Imágenes (extra) | Glide |
| Paquete base | `com.example.directoriousuarios` |
| Reglas de estilo y estructura | `guia_android_kotlin_xml.md` |

## 3. API
Base URL: `https://dummyjson.com/` (termina en `/`).

| Operación | Método y ruta | Notas |
| --- | --- | --- |
| Listado | `GET users` | Los registros vienen en `users`. |
| Detalle | `GET users/{id}` | Devuelve un único usuario. |
| Búsqueda | `GET users/search?q=John` | Misma forma de respuesta que el listado. |
| Crear | `POST users/add` | Body JSON `{firstName, lastName}`. La API simula el guardado y responde con un `id` nuevo; no persiste. |

Campos usados: `id`, `firstName`, `lastName`, `email`, `image`; en detalle se muestran además los demás campos que la API devuelva (edad, género, teléfono, usuario, fecha de nacimiento, dirección, empresa, etc.). Todo campo no esencial se declara nullable.

## 4. Requerimientos funcionales

### RF1 – Configuración (1.5 pts)
- `android.permission.INTERNET` en el manifiesto (fuera de `<application>`).
- Retrofit configurado con `GsonConverterFactory` y la URL base.
- `data class` para: usuario, respuesta de lista, cuerpo de creación.
- Criterio: la app compila y realiza una llamada exitosa.

### RF2 – Listado (3 pts)
- `MainActivity` muestra un `RecyclerView` con nombre, apellido y correo de cada usuario.
- Se carga automáticamente al abrir la pantalla con `GET users`.
- Estado vacío visible si no hay filas.
- Criterio: se ven los usuarios devueltos por la API con los tres datos por fila.

### RF3 – Detalle (2 pts)
- Tocar una fila abre `DetalleActivity` y le envía el `id` con `Intent.putExtra`.
- `DetalleActivity` consulta `GET users/{id}` y muestra la información completa.
- Si el `id` falta o es inválido, se informa y se cierra la pantalla.
- Criterio: el detalle corresponde al usuario tocado.

### RF4 – Búsqueda (1.5 pts)
- En `MainActivity`: `EditText` (dentro de `TextInputLayout`) y botón «Buscar».
- Muestra en el mismo `RecyclerView` los resultados de `GET users/search?q=<texto>`.
- Texto vacío: se recarga el listado completo.
- Acción de teclado `IME_ACTION_SEARCH` equivale al botón.
- Sin coincidencias: estado vacío (no es un error).

### RF5 – Crear (1 pt)
- Botón (FAB) en `MainActivity` que abre un formulario con nombre y apellido.
- Validación: ambos obligatorios (error en el `TextInputLayout`); el diálogo no se cierra si hay error.
- Al guardar: `POST users/add` y `Toast` con el `id` devuelto.
- El nuevo usuario no aparece en el listado (la API no lo persiste).

### RF6 – Carga y errores (1 pt)
- `ProgressBar` visible mientras se espera cualquier respuesta (listado, búsqueda, detalle, creación); botones deshabilitados durante la carga.
- Sin internet, error HTTP o JSON inválido: `Toast` con mensaje de error; la app no se cierra.
- Los mensajes distinguen: sin conexión, error del servidor (HTTP) y respuesta inválida.

### RF7 – Extra: foto con Glide
- Cada fila del listado muestra la imagen (`image`) con Glide, con placeholder y imagen de error. Circular.

### RF8 – Mejora: recargar deslizando
- En `MainActivity`, deslizar hacia abajo la lista recarga desde la primera página la consulta vigente (listado completo o la última búsqueda).
- Durante la recarga se muestra el indicador del gesto, no el progreso central.
- Si falla, se conserva la lista mostrada, se informa con un Toast y el indicador desaparece.

### RF9 – Mejora: paginación
- El listado y la búsqueda piden los datos por páginas de 30 con `limit` y `skip` (`GET users?limit=30&skip=0`, `GET users/search?q=..&limit=30&skip=0`).
- Al acercarse al final de la lista (a 5 filas), se pide la siguiente página y se agrega a la lista; no se reemplaza ni se pierde la posición.
- Se muestra un indicador pequeño al pie mientras llega la página.
- No se piden más páginas cuando ya se cargó el `total` o la página llega vacía.
- Si falla una página, se informa con un Toast y no se reintenta automáticamente al seguir desplazando (evita Toasts repetidos); deslizar para recargar reinicia.
- Una nueva búsqueda o recarga reinicia la paginación.

### RF10 – Mejora: identidad visual «Gafete»
- Cada usuario se presenta como un gafete de congreso: banda de color sólido con ranura troquelada en la parte superior de la fila y del detalle. El tono (6 posibles) se calcula con el `id` del usuario, así que un mismo usuario conserva su color en lista y detalle.
- Nombre en grotesca condensada pesada y en mayúsculas (Barlow Condensed); resto del texto en Barlow. Fuentes incluidas en `res/font`, sin dependencias.
- Foto en placa de esquinas redondeadas con el tono del gafete a baja opacidad (reemplaza el recorte circular).
- Tema Material 3 propio: tinta azul marino, papel frío, primario cobalto; modo oscuro con paleta propia (no inversión). Tarjetas con borde fino sin elevación; botón flotante en color primario sólido.
- El detalle muestra un gafete grande (banda, foto y nombre) y los datos como campos con etiqueta pequeña en mayúsculas sobre el valor.
- El diálogo de crear usuario es un gafete en blanco: banda cobalto con ranura, título en condensada y los dos campos.
- No cambian funciones ni textos existentes; contraste de texto ≥ 4.5:1 en claro y oscuro.

## 5. Requisitos no funcionales
- Material 3 con aspecto por defecto del tema; sin colores ni estilos de marca.
- Textos visibles en `strings.xml`.
- Soporte de modo claro/oscuro del tema existente.
- Insets (barras del sistema y teclado) manejados como en la guía.
- Las llamadas de red no bloquean el hilo principal.
- No se escriben pruebas automatizadas (regla de la guía); la verificación es manual.
- No se agregan dependencias distintas a las solicitadas (Retrofit, Gson converter, Glide), las mínimas de Lifecycle/corrutinas para el ViewModel, `recyclerview` declarado explícitamente y `swiperefreshlayout` (RF8).

## 6. Fuera de alcance
Persistencia local, edición/eliminación, autenticación, soporte de orientación horizontal (la app se bloquea en vertical).

## 7. Casos de comprobación manual
1. Abrir con internet: aparece progreso y luego la lista con foto, nombre, apellido y correo.
2. Tocar una fila: abre detalle con datos completos del mismo usuario.
3. Buscar «John»: la lista se reemplaza; buscar «zzzz»: estado vacío; buscar vacío: lista completa.
4. Crear con campos vacíos: errores en los campos. Con datos: Toast con el id.
5. Modo avión: abrir, buscar, abrir detalle y crear muestran Toast de error sin cerrar la app.
6. La orientación está bloqueada en vertical: al girar el dispositivo la pantalla no rota.
7. Deslizar hacia abajo recarga la lista; en modo avión muestra Toast y el indicador desaparece.
8. Desplazar hasta el final carga más usuarios (la lista pasa de 30 a más filas) sin saltar de posición; al llegar al total no pide más.
9. Buscar «John» y desplazar: solo pagina si hay más de 30 resultados; una nueva búsqueda reinicia la lista.
10. En modo avión, desplazar al final muestra un solo Toast (no uno por cada movimiento).
11. La lista muestra cada fila con su banda de color y el mismo usuario conserva el color en el detalle.
12. Modo oscuro: fondo azul noche, texto legible, bandas visibles y botón «+» legible.
13. Texto en tamaño de fuente grande del sistema (1.3): sin recortes en filas, detalle ni diálogo.
