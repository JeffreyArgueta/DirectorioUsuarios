# PLAN – Directorio de Usuarios

Orden de implementación pensado para que cada fase deje la app compilando y con algo comprobable manualmente. Detalles técnicos en `DESIGN.md`; criterios en `SPEC.md`; desglose en `TASKS.md`.

## Punto de partida
Proyecto Android Studio ya creado: `namespace com.example.directoriousuarios`, `minSdk 26`, View Binding activo, Material y ConstraintLayout presentes, `MainActivity` vacía con `activity_main.xml` de plantilla. Faltan: INTERNET, Retrofit/Gson, Glide, ViewModel/corrutinas y todo el código de la app.

## Fases

### Fase 1 – Configuración (RF1)
1. Agregar dependencias (Retrofit, converter-gson, Glide, Lifecycle ViewModel) al catálogo de versiones y a `app/build.gradle.kts`.
2. Declarar `INTERNET` en el manifiesto.
3. Crear modelos `data/`, interfaz `ServicioUsuarios` y `ClienteApi`.
4. Verificar: sincronizar Gradle y compilar.

### Fase 2 – Listado (RF2) + carga/errores base (RF6)
1. `strings.xml` con textos de listado y errores.
2. `item_usuario.xml`, `AdaptadorUsuario` (sin Glide aún o con Glide, ver Fase 6).
3. `activity_main.xml` con `rcvUsuarios`, `progreso`, `txvVacio`.
4. `UsuariosViewModel` (estado, `cargarUsuarios()`, traducción de errores).
5. `MainActivity`: insets, adaptador, observar `StateFlow` con `repeatOnLifecycle`, Toast en error.
6. Verificar: lista visible; modo avión → Toast sin cierre.

### Fase 3 – Detalle (RF3)
1. `activity_detalle.xml`, `DetalleViewModel`, `DetalleActivity`, registro en manifiesto.
2. Click de fila → `Intent` con `EXTRA_USUARIO_ID`.
3. Verificar: el detalle coincide con la fila; id inválido no rompe.

### Fase 4 – Búsqueda (RF4)
1. Agregar `tilBusqueda/edtBusqueda` y `btnBuscar` al layout; `buscar()` en el ViewModel.
2. Soportar `IME_ACTION_SEARCH` y texto vacío → listado completo.
3. Verificar: «John», texto sin resultados, vacío.

### Fase 5 – Crear (RF5)
1. `fabAgregar`, `dialog_crear_usuario.xml`, `crear()` y `estadoCreacion` en el ViewModel.
2. Validación, Toast con el `id`, `consumirCreacion()`.
3. Verificar: campos vacíos, éxito, error de red.

### Fase 6 – Extra Glide
1. Vector `ic_usuario`, `ShapeableImageView` circular en la fila, carga con Glide y placeholder/error.
2. Verificar: fotos visibles y sin parpadeos al desplazarse.

### Fase 7 – Verificación final
Ejecutar la lista de comprobación manual de `SPEC.md` §7 y la de la guía (Activity registrada, IDs vs binding, teclado, validación, estados vacíos/errores). Rotación de pantalla. Modo oscuro.

### Fase 8 – Mejoras: recargar y paginación (RF8, RF9)
1. Agregar `androidx.swiperefreshlayout` al catálogo y a `app/build.gradle.kts`.
2. `ServicioUsuarios`: parámetros `limit` y `skip` en `listar` y `buscar`.
3. `UsuariosViewModel`: lista acumulada, consulta vigente, `total`, `recargar()`, `cargarMas()`, estado `CargandoMas`, bloqueo tras fallo de página.
4. `activity_main.xml`: `SwipeRefreshLayout` alrededor del `RecyclerView` y `progresoMas` al pie.
5. `MainActivity`: listener de recarga, `OnScrollListener` con umbral de 5 filas, manejo de `CargandoMas` y del indicador de recarga.
6. Verificar: recarga, paginación, búsqueda paginada, fallos de red.

### Fase 9 – Identidad visual «Gafete» (RF10)
1. Contexto de producto en `PRODUCT.md` y dirección visual aprobada («Gafete») registrada en el brief de superficie.
2. Fuentes Barlow y Barlow Condensed en `res/font` (sin dependencias).
3. Colores claro/oscuro y seis tonos de gafete; tema Material 3 con roles de color, apariencias de texto y estilo de tarjeta; se elimina `values-night/themes.xml` (los colores cambian por `values-night/colors.xml`).
4. Fila y detalle con banda y ranura, foto en placa redondeada y campos etiquetados; diálogo de crear con la misma identidad.
5. Banda y placa coloreadas desde `colorGafete(id)` en el adaptador y en el detalle.
6. Verificar en el dispositivo: claro/oscuro, fuente grande y todas las pantallas.

## Riesgos y mitigaciones
| Riesgo | Mitigación |
| --- | --- |
| Campos faltantes/nulos en JSON | Propiedades nullable; `users` nullable → lista vacía. |
| Aviso de creación repetido tras rotar | Estado `Creado` consumido explícitamente. |
| Cambio de versión de dependencias incompatible con AGP 9.5.3 | Sincronizar tras cada dependencia; elegir versiones con más de 7 días. |
| Texto de búsqueda con espacios/caracteres especiales | `trim()` y `@Query` codifica la URL. |
| Cleartext/HTTPS | La API usa HTTPS; no se requiere `usesCleartextTraffic`. |
| Doble envío al crear | Deshabilitar «Guardar» durante `Guardando`. |
| Paginación: Toasts repetidos al fallar mientras se desplaza | Bloquear nuevas páginas tras un fallo hasta recargar. |
| Paginación: página pedida con una consulta que ya cambió | La consulta vigente solo se actualiza al terminar bien la primera página; `trabajo` cancela la anterior. |
| Estilos de texto del tema no se aplican a algún componente Material | Se definen apariencias propias con `fontFamily` para cada rol usado y se asignan en el tema. |
| Fuente no encontrada o con peso incorrecto | Familia `barlow.xml` con pesos 400/500/700 y archivos estáticos por peso. |
| Dos indicadores a la vez al recargar | El progreso central se oculta mientras `SwipeRefreshLayout` está refrescando. |

## Reglas que se respetan
Sin Compose, sin pruebas automatizadas escritas, sin dependencias adicionales a las pedidas (salvo `swiperefreshlayout` para RF8), Material por defecto, cadenas en `strings.xml`, estilo Kotlin explícito.
