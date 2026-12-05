# DESIGN – Directorio de Usuarios

Sigue `guia_android_kotlin_xml.md`: Activity → ViewModel → servicio Retrofit → API; Kotlin explícito (`if`/`for`/`when`), Material por defecto, nombres de IDs con prefijo de tipo.

## 1. Estructura de paquetes (`com.example.directoriousuarios`)
```
MainActivity.kt              listado, búsqueda, crear
DetalleActivity.kt           detalle de un usuario
UsuariosViewModel.kt         estado de lista/búsqueda/creación
DetalleViewModel.kt          estado del detalle
adaptadores/AdaptadorUsuario.kt
data/Usuario.kt              modelos Gson
data/RespuestaUsuarios.kt
data/NuevoUsuario.kt
services/ServicioUsuarios.kt interfaz Retrofit
services/ClienteApi.kt       object con Retrofit
```

## 2. Modelos (`data/`)
```kotlin
data class Usuario(
    val id: Int,
    val firstName: String?,
    val lastName: String?,
    val email: String?,
    val image: String?,
    val username: String?,
    val phone: String?,
    val age: Int?,
    val gender: String?,
    val birthDate: String?,
    val address: Direccion?,
    val company: Empresa?
)
data class Direccion(val address: String?, val city: String?, val state: String?, val country: String?)
data class Empresa(val name: String?, val title: String?, val department: String?)
data class RespuestaUsuarios(val users: List<Usuario>?, val total: Int?)
data class NuevoUsuario(val firstName: String, val lastName: String)
```
Los nombres de propiedad coinciden con el JSON, por lo que no hace falta `@SerializedName`. En la respuesta de `add`, `id` se lee con `Usuario`.

## 3. Servicio Retrofit (`services/`)
```kotlin
interface ServicioUsuarios {
    @GET("users") suspend fun listar(@Query("limit") limite: Int, @Query("skip") saltar: Int): RespuestaUsuarios
    @GET("users/{id}") suspend fun detalle(@Path("id") id: Int): Usuario
    @GET("users/search") suspend fun buscar(@Query("q") texto: String, @Query("limit") limite: Int, @Query("skip") saltar: Int): RespuestaUsuarios
    @POST("users/add") suspend fun crear(@Body usuario: NuevoUsuario): Usuario
}
```
`object ClienteApi { val servicio by lazy { Retrofit.Builder().baseUrl("https://dummyjson.com/").addConverterFactory(GsonConverterFactory.create()).build().create(ServicioUsuarios::class.java) } }`

## 4. Estado y ViewModels
```kotlin
sealed interface EstadoUsuarios {
    data object Cargando : EstadoUsuarios
    data class Exito(val usuarios: List<Usuario>) : EstadoUsuarios
    data class CargandoMas(val usuarios: List<Usuario>) : EstadoUsuarios
    data class Error(val mensaje: Int) : EstadoUsuarios   // R.string.*
}
```
- `UsuariosViewModel`: `estado: StateFlow<EstadoUsuarios>`; `cargarUsuarios()`, `buscar(texto)` (vacío → `cargarUsuarios()`), `crear(nombre, apellido)`.
- Creación: `estadoCreacion: StateFlow<EstadoCreacion>` con `Inactivo`, `Guardando`, `Creado(id)`, `Fallo(mensaje)`. La Activity muestra el Toast y llama a `consumirCreacion()` para volver a `Inactivo` (evita repetir el aviso al recrearse).
- `DetalleViewModel`: `estado: StateFlow<EstadoDetalle>` (`Cargando`, `Exito(usuario)`, `Error(mensaje)`); `cargar(id)` se llama solo si aún no hay datos.
- Traducción de errores en una función compartida:
  - `IOException` → `error_sin_conexion`
  - `HttpException` → `error_servidor`
  - `JsonParseException` → `error_respuesta_invalida`
  - cualquier otra → `error_desconocido`
- Respuesta con `users == null` se trata como lista vacía.
- Las corrutinas usan `viewModelScope.launch`; Retrofit `suspend` ya sale del hilo principal.

### 4.1 Recarga y paginación
- `UsuariosViewModel` mantiene `acumulados` (lista mostrada), `consultaActual` (vacía = listado), `total` y `masBloqueado`. Tamaño de página: 30.
- `cargarUsuarios()`, `buscar(texto)` y `recargar()` llaman a `cargarPrimeraPagina(consulta)`: cancelan el trabajo en curso, piden `skip = 0`, reemplazan `acumulados`, guardan `consultaActual` y `total` solo si la petición tiene éxito y desbloquean `cargarMas()`. Si falla, se emite `Exito` con la lista previa y el error.
- `cargarMas()` no hace nada si hay un trabajo activo, está bloqueado o `acumulados.size >= total`. Emite `CargandoMas(lista)`, pide `skip = acumulados.size`, agrega la página y emite `Exito`. Una página vacía fija `total` al tamaño actual. Si falla, bloquea nuevas páginas y emite el error una vez.
- Es la Activity quien decide cuándo pedir más: un `RecyclerView.OnScrollListener` llama a `cargarMas()` cuando `findLastVisibleItemPosition() >= itemCount - 5` y el desplazamiento es hacia abajo.

## 5. Pantallas

### 5.1 `activity_main.xml` (ConstraintLayout, `id=main`)
```
[ tilBusqueda(edtBusqueda) ][ btnBuscar ]
[ progreso (CircularProgressIndicator, gone) ]
[ swipeRefresh (SwipeRefreshLayout, 0dp x 0dp) → rcvUsuarios (match_parent) ]
[ progresoMas (pequeño, al pie, gone) ]
[ txvVacio (gone, centrado) ]
                                   [ fabAgregar ]
```
- `edtBusqueda`: `inputType=text`, `imeOptions=actionSearch`.
- `fabAgregar`: abajo-derecha, icono `@android:drawable/ic_input_add` o vector propio, con `contentDescription`; `rcvUsuarios` con `clipToPadding=false` y padding inferior para no quedar tapado.
- Estados: CargandoMas → `progresoMas` visible; Cargando → progreso central visible (salvo si `swipeRefresh.isRefreshing`, que usa su propio indicador), `btnBuscar` y `fabAgregar` deshabilitados; Exito con lista → `rcvUsuarios` visible; Exito vacío → `txvVacio`; Error → Toast, se conserva la lista anterior.

### 5.2 `item_usuario.xml`
`MaterialCardView` (clickable, focusable) con `LinearLayout` horizontal: `imgUsuario` (56dp, circular vía `ShapeableImageView` con `shapeAppearanceOverlay` de Material `Material3.Corner.Full` / recorte circular) + columna vertical con `txvNombre` (`firstName`), `txvApellido` (`lastName`), `txvCorreo` (`email`).

### 5.3 `AdaptadorUsuario`
`RecyclerView.Adapter` con `ViewHolder(binding: ItemUsuarioBinding)`, lista interna, `actualizarUsuarios(List<Usuario>)` con `clear/addAll/notifyDataSetChanged`, y lambda `alSeleccionar: (Usuario) -> Unit`. Glide:
```kotlin
Glide.with(holder.binding.root).load(usuario.image)
    .placeholder(R.drawable.ic_usuario).error(R.drawable.ic_usuario)
    .circleCrop().into(holder.binding.imgUsuario)
```
Se necesita un vector `ic_usuario.xml` (drawable) para placeholder/error.

### 5.4 `activity_detalle.xml`
`ScrollView` (`id=main`, `fillViewport`) con `LinearLayout` vertical: `imgDetalle`, nombre completo, y filas etiqueta/valor (usuario, correo, teléfono, edad, género, nacimiento, dirección, empresa/cargo) como `TextView`; `progreso` centrado. Valores nulos se muestran como «No disponible» (`@string/no_disponible`).
Intent: `putExtra("usuarioId", id)` desde `MainActivity`; se define constante `EXTRA_USUARIO_ID` en `DetalleActivity.companion`. Se lee con `getIntExtra(EXTRA_USUARIO_ID, -1)`.

### 5.5 Diálogo de creación `dialog_crear_usuario.xml`
`LinearLayout` vertical con `tilNombre/edtNombre` y `tilApellido/edtApellido` (`textCapWords`). Se infla con `DialogCrearUsuarioBinding`, `AlertDialog.Builder(this).setView(...)` con botones «Guardar» y «Cancelar». El listener de «Guardar» se asigna tras `show()` para que no cierre ante datos inválidos; se cierra al pasar a `Guardando`. Se evita doble envío deshabilitando el botón.

### 5.6 Recarga por gesto
`MainActivity` asigna `swipeRefresh.setOnRefreshListener { viewModel.recargar() }`. `isRefreshing` se apaga al recibir `Exito`, tanto si la recarga tuvo éxito como si falló (en ese caso se conserva la lista y el Toast informa).

## 6. Manifiesto
```xml
<uses-permission android:name="android.permission.INTERNET" />
...
<activity android:name=".MainActivity" exported="true" windowSoftInputMode="adjustResize">…LAUNCHER…</activity>
<activity android:name=".DetalleActivity" android:exported="false" />
```

## 7. Dependencias (única adición a Gradle)
En `gradle/libs.versions.toml` y `app/build.gradle.kts`:
- `com.squareup.retrofit2:retrofit` y `converter-gson` → `3.0.0` (versión indicada en la guía).
- `com.github.bumptech.glide:glide` → versión estable publicada hace más de 7 días (verificar al agregar; p. ej. 4.16.0).
- `androidx.lifecycle:lifecycle-viewmodel-ktx` (y `lifecycle-runtime-ktx` si `lifecycleScope`/`repeatOnLifecycle` no llegan transitivamente) para ViewModel y corrutinas.
`RecyclerView` y `ShapeableImageView` llegan con `material`. Sin plugins ni KSP.

## 8. Strings nuevas
`buscar`, `hint_buscar`, `sin_resultados`, `crear_usuario`, `nombre`, `apellido`, `guardar`, `cancelar`, `campo_requerido`, `usuario_creado` («Usuario creado con id %1$d»), `error_sin_conexion`, `error_servidor`, `error_respuesta_invalida`, `error_desconocido`, `error_id_invalido`, `no_disponible`, y etiquetas del detalle.

## 9. Decisiones
- ViewModel + `StateFlow`: justificado por consulta asíncrona con varios estados (guía §4).
- Formulario de creación como diálogo: acción puntual de dos campos, sin pantalla extra.
- Detalle consulta la API (no reutiliza el objeto de la lista) por requerimiento.

## 10. Identidad visual «Gafete»
Cada persona es un gafete de congreso. Material 3 sigue gobernando estructura, navegación y controles; la personalidad vive en color, forma, tipografía y un gesto firma.

**Gesto firma.** Banda de color sólido con ranura troquelada al tope de la fila (16 dp) y del gafete del detalle (36 dp). `colorGafete(contexto, id)` (en `Formato.kt`) elige uno de seis tonos con `floorMod(id, 6)`: cobalto, mandarina, turquesa, magenta, oro y violeta (`gafete_*`). La ranura (`bg_ranura`) toma el color de fondo de la ventana, como un hueco que deja ver lo que hay detrás.

**Color (roles Material).** Claro: papel frío `#F3F5F9`, tarjetas `#FFFFFF`, tinta `#101A33`, tinta suave `#4C5675`, primario cobalto `#2438C8`. Oscuro: azul noche `#0A1128`, superficie `#131C3A`, tinta `#E8ECFA`, primario `#A9B6FF`. Colores en `values/colors.xml` y `values-night/colors.xml` (`gf_*`); un solo `themes.xml`. Contrastes calculados de texto principal y secundario: 6.6:1 a 17:1 en claro y 7.5:1 a 15.8:1 en oscuro.

**Tipografía.** Barlow Condensed ExtraBold en mayúsculas para nombres y encabezados; Barlow Condensed Bold para títulos; Barlow (400/500/700) para cuerpo y etiquetas. Archivos estáticos en `res/font` (licencia SIL OFL), familia `barlow.xml`. Las apariencias propias están en `type.xml` y se asignan a los roles Material en el tema (`textAppearance*`).

**Forma y elevación.** Tarjetas `Widget.Directorio.Card` (borde fino `colorOutlineVariant`, sin elevación, esquinas Material). Foto en placa `bg_foto` (esquinas 10 dp) teñida con el tono del gafete a 25 % de opacidad; la imagen se recorta con `CenterCrop` + `RoundedCorners` de Glide. FAB en `Widget.Material3.FloatingActionButton.Primary`.

**Detalle.** Gafete grande (banda, foto de 128 dp, nombre en `HeadlineLarge`) y debajo los datos como pares etiqueta (`CampoEtiqueta`, 13 sp, mayúsculas, tinta suave) y valor (cuerpo).

**Pantalla principal.** Búsqueda estándar, lista de gafetes y FAB; sin encabezado propio.

**Diálogo de crear.** `MaterialAlertDialogBuilder` con el tema `ThemeOverlay.Directorio.Dialogo` (esquinas 16 dp). El diálogo es un gafete en blanco: banda cobalto con ranura (`bg_banda_dialogo`), título «Crear usuario» en `HeadlineMedium` y los campos Nombre y Apellido.

**Restricciones respetadas.** Sin dependencias nuevas (fuentes y colores son recursos), modo claro y oscuro con paleta propia, funciones y textos sin cambios.
