# TASKS – Directorio de Usuarios

Leyenda: `[ ]` pendiente. Puntos entre paréntesis = requerimiento de `SPEC.md`.

## Fase 1 – Configuración (RF1, 1.5 pts)
- [x] T1.1 Agregar a `gradle/libs.versions.toml` versiones y alias: retrofit `3.0.0`, converter-gson `3.0.0`, glide (estable, >7 días), lifecycle-viewmodel-ktx.
- [x] T1.2 Declarar las dependencias en `app/build.gradle.kts` con `implementation(libs...)`.
- [x] T1.3 Añadir `<uses-permission android:name="android.permission.INTERNET" />` en `AndroidManifest.xml` bajo `<manifest>`.
- [x] T1.4 Crear `data/Usuario.kt`, `Direccion`, `Empresa`, `RespuestaUsuarios.kt`, `NuevoUsuario.kt`.
- [x] T1.5 Crear `services/ServicioUsuarios.kt` (`listar`, `detalle`, `buscar`, `crear`).
- [x] T1.6 Crear `services/ClienteApi.kt` (Retrofit + `GsonConverterFactory`, base `https://dummyjson.com/`).
- [x] T1.7 Sincronizar y compilar (`./gradlew assembleDebug`).

## Fase 2 – Listado y carga/errores (RF2 3 pts, RF6 1 pt)
- [x] T2.1 Añadir strings: título, estado vacío, `error_sin_conexion`, `error_servidor`, `error_respuesta_invalida`, `error_desconocido`.
- [x] T2.2 Crear `res/layout/item_usuario.xml` (card; `txvNombre`, `txvApellido`, `txvCorreo`; espacio para `imgUsuario`).
- [x] T2.3 Crear `adaptadores/AdaptadorUsuario.kt` con `alSeleccionar`.
- [x] T2.4 Reescribir `activity_main.xml`: `rcvUsuarios`, `progreso`, `txvVacio` (ConstraintLayout, lista `0dp`).
- [x] T2.5 Crear `EstadoUsuarios` y `UsuariosViewModel` con `cargarUsuarios()` y traducción de excepciones (`IOException`, `HttpException`, `JsonParseException`).
- [x] T2.6 `MainActivity`: `enableEdgeToEdge`, `ajustarInsets()`, `LinearLayoutManager`, adaptador, recolectar estado con `repeatOnLifecycle`, `mostrarEstado()` (progreso/lista/vacío/Toast).
- [x] T2.7 Probar: lista con internet; modo avión muestra Toast y no cierra.

## Fase 3 – Detalle (RF3, 2 pts)
- [x] T3.1 Strings de etiquetas del detalle y `no_disponible`, `error_id_invalido`.
- [x] T3.2 Crear `activity_detalle.xml` (ScrollView + LinearLayout, `imgDetalle`, textos, `progreso`).
- [x] T3.3 Crear `EstadoDetalle` y `DetalleViewModel.cargar(id)`.
- [x] T3.4 Crear `DetalleActivity` (lee `EXTRA_USUARIO_ID`, valida, observa estado, rellena vistas, nulos → «No disponible»).
- [x] T3.5 Registrar `DetalleActivity` (`exported="false"`) en el manifiesto.
- [x] T3.6 En `MainActivity`, el click del adaptador lanza `Intent(this, DetalleActivity::class.java).putExtra(...)`.
- [x] T3.7 Probar: el detalle coincide con la fila; error de red muestra Toast.

## Fase 4 – Búsqueda (RF4, 1.5 pts)
- [x] T4.1 Strings `buscar`, `hint_buscar`, `sin_resultados`.
- [x] T4.2 Agregar a `activity_main.xml`: `tilBusqueda`/`edtBusqueda` (`imeOptions=actionSearch`) y `btnBuscar`; anclar la lista debajo.
- [x] T4.3 `UsuariosViewModel.buscar(texto)` (`trim()`; vacío → `cargarUsuarios()`).
- [x] T4.4 `MainActivity`: listener del botón y `setOnEditorActionListener` para `IME_ACTION_SEARCH`; cerrar teclado opcionalmente.
- [x] T4.5 Deshabilitar `btnBuscar` durante `Cargando`.
- [x] T4.6 Probar: «John», sin resultados, vacío.

## Fase 5 – Crear (RF5, 1 pt)
- [x] T5.1 Strings: `crear_usuario`, `nombre`, `apellido`, `guardar`, `cancelar`, `campo_requerido`, `usuario_creado`.
- [x] T5.2 Crear `dialog_crear_usuario.xml` (`tilNombre/edtNombre`, `tilApellido/edtApellido`).
- [x] T5.3 Agregar `fabAgregar` a `activity_main.xml` (con `contentDescription`, sin tapar la última fila).
- [x] T5.4 `UsuariosViewModel.crear()` y `EstadoCreacion` (`Inactivo`, `Guardando`, `Creado(id)`, `Fallo(mensaje)`) + `consumirCreacion()`.
- [x] T5.5 `MainActivity.mostrarDialogoCrear()`: validar tras `show()` sin cerrar con errores; enviar `crear()`.
- [x] T5.6 Observar `estadoCreacion`: Toast con el id o con el error; llamar `consumirCreacion()`.
- [x] T5.7 Probar: vacíos, éxito (Toast con id), sin internet.

## Fase 6 – Extra Glide
- [x] T6.1 Crear `res/drawable/ic_usuario.xml` (vector para placeholder/error).
- [x] T6.2 Añadir `ShapeableImageView` `imgUsuario` circular en `item_usuario.xml`.
- [x] T6.3 En `AdaptadorUsuario.onBindViewHolder`, cargar `usuario.image` con Glide (`placeholder`, `error`, `circleCrop`).
- [x] T6.4 (Opcional) Mostrar también la foto en `DetalleActivity` con Glide.
- [x] T6.5 Probar: fotos visibles y correctas al desplazarse.

## Fase 7 – Verificación final
- [x] T7.1 Recorrer los casos de `SPEC.md` §7.
- [x] T7.2 Revisar lista de la guía: Activities registradas, IDs vs binding, teclado/insets, validación previa, estados vacíos y errores.
- [x] T7.3 Probar que la orientación queda bloqueada en vertical y el modo oscuro.
- [x] T7.4 Confirmar que no se crearon ni modificaron pruebas automatizadas.

## Fase 8 – Mejoras: recargar y paginación (RF8, RF9)
- [x] T8.1 Agregar `androidx.swiperefreshlayout:swiperefreshlayout` `1.2.0` al catálogo y a `app/build.gradle.kts`.
- [x] T8.2 `ServicioUsuarios`: `limit` y `skip` en `listar` y `buscar`.
- [x] T8.3 `UsuariosViewModel`: `acumulados`, `consultaActual`, `total`, `recargar()`, `cargarMas()`, `EstadoUsuarios.CargandoMas`, bloqueo tras fallo.
- [x] T8.4 `activity_main.xml`: `SwipeRefreshLayout` (`swipeRefresh`) alrededor de `rcvUsuarios` y `progresoMas`.
- [x] T8.5 `MainActivity`: listener de recarga, `OnScrollListener` (umbral 5), manejo de `CargandoMas` y de `isRefreshing`.
- [ ] T8.6 Probar: recarga con éxito y en modo avión; paginación hasta el total; búsqueda y su reinicio; fallo de red al paginar (un solo Toast).

## Fase 9 – Identidad visual «Gafete» (RF10)
- [x] T9.1 Crear `PRODUCT.md` y registrar la dirección «Gafete» en el brief de superficie (`.impeccable/surfaces/`).
- [x] T9.2 Agregar fuentes `barlow_*` y `barlow_condensed_*` en `res/font` y la familia `barlow.xml`.
- [x] T9.3 Colores `gf_*` (claro y oscuro) y seis `gafete_*`; tema Material 3 en `themes.xml`; borrar `values-night/themes.xml`.
- [x] T9.4 `type.xml`: apariencias de texto y estilo de tarjeta (borde fino, sin elevación).
- [x] T9.5 Drawables `bg_ranura` y `bg_foto`; icono del «+» en `colorOnPrimary`.
- [x] T9.6 `item_usuario.xml` y `activity_detalle.xml` con banda, ranura, foto en placa y campos etiquetados; diálogo `dialog_crear_usuario.xml` con banda cobalto, título y campos, abierto con `MaterialAlertDialogBuilder`.
- [x] T9.7 `colorGafete(id)` en `Formato.kt`; adaptador y detalle pintan banda y placa; foto con `CenterCrop` + `RoundedCorners` (Glide, sin dependencias nuevas).
- [x] T9.8 Documentar la identidad visual en `DESIGN.md`.
- [ ] T9.9 Probar: lista, detalle, diálogo, estados (cargando, vacío, error), modo oscuro y fuente grande.

## Mapa de puntos
| Requerimiento | Pts | Tareas |
| --- | --- | --- |
| Configuración | 1.5 | T1.* |
| Listado | 3 | T2.* |
| Detalle | 2 | T3.* |
| Búsqueda | 1.5 | T4.* |
| Crear | 1 | T5.* |
| Carga y errores | 1 | T2.1, T2.5–T2.7 y errores en T3–T5 |
| Extra Glide | – | T6.* |
| Mejoras (recarga y paginación) | – | T8.* |
| Identidad visual «Gafete» | – | T9.* |
