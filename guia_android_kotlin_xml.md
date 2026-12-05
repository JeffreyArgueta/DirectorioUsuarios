# Guía de estructura y sintaxis para Android con Kotlin y XML

Esta guía describe cómo construir aplicaciones Android de un solo módulo con `AppCompatActivity`, vistas XML y Material Components. La estructura base es la misma para una pantalla sencilla o una aplicación con varias Activities. Los adaptadores, permisos, servicios HTTP y la base de datos se incorporan según la función que se necesite; no son requisitos de todas las pantallas.

## Reglas para proyectos nuevos

- **Kotlin directo.** Prefiera pasos explícitos y nombres descriptivos aunque ocupen más líneas. Lea los datos, valide, realice la operación y actualice la vista en ese orden. Use `if`/`else`, `when`, `for` y `while` cuando hagan visible la lógica. Evite encadenar funciones de colección o de alcance para reducir líneas si eso dificulta seguir qué cambia y cuándo. Las funciones sencillas de Kotlin y las lambdas que exige Android siguen siendo apropiadas.
- **Sin dependencias nuevas por iniciativa propia.** Use las API de Android y las bibliotecas documentadas en esta guía, incorporando solo las necesarias para la tarea. No instale ni agregue otra biblioteca o plugin a Gradle sin una solicitud explícita. Los ejemplos no requieren instalar componentes ajenos a esa base.
- **Material por defecto.** Use las vistas XML y los componentes Material con su aspecto de tema, sin colores, estilos de marca ni componentes adicionales por iniciativa propia. Si se solicita un color o un componente diferente de la misma biblioteca, aplíquelo con los recursos y atributos de Material existentes; eso no autoriza añadir otra dependencia.
- **Sin pruebas automatizadas escritas por el agente.** No cree ni modifique pruebas unitarias, instrumentadas, de interfaz ni de otro tipo. Si Android Studio generó pruebas de plantilla, déjelas intactas. Para verificar una función, indique los pasos de comprobación manual.

## 1. Estructura del proyecto

| Ubicación | Responsabilidad |
| --- | --- |
| `settings.gradle.kts` | Incluye el módulo `:app` y configura los repositorios de plugins y dependencias. |
| `build.gradle.kts` | Declara los plugins comunes con sus alias; `apply false` evita aplicarlos en la raíz. |
| `gradle/libs.versions.toml` | Centraliza versiones, bibliotecas y plugins. Un alias como `androidx-core-ktx` se consume como `libs.androidx.core.ktx`. |
| `gradle/wrapper/`, `gradlew`, `gradlew.bat` | Fijan la distribución de Gradle y permiten usarla sin depender de una instalación global. |
| `app/build.gradle.kts` | Aplica el plugin de aplicación y configura `namespace`, `applicationId`, SDK, compilación, dependencias y View Binding cuando corresponde. |
| `app/src/main/AndroidManifest.xml` | Registra la aplicación, su tema, las Activities y los permisos. |
| `app/src/main/java/<paquete>/` | Código fuente `.kt`. El nombre de la carpeta `java` no implica que se programe en Java. |
| `app/src/main/res/layout/` | Layouts de pantallas, filas y diálogos. |
| `app/src/main/res/values/` y `values-night/` | Cadenas, colores y tema; `values-night/` contiene la variante para modo oscuro. |
| `app/src/main/res/drawable/`, `mipmap-*` y `xml/` | Recursos gráficos, iconos de lanzamiento y configuraciones XML, respectivamente. |
| `app/src/test/` y `app/src/androidTest/` | Pueden contener archivos de plantilla de Android Studio. El agente no añade ni modifica pruebas en estas carpetas. |

Las Activities y los ViewModels pueden vivir en el paquete base. Distribuya el resto por responsabilidad, no por el número de archivos:

- `clases/`: modelos de pantallas sencillas, normalmente `data class` con propiedades `val`.
- `adaptadores/`: clases que enlazan una colección con un `RecyclerView`. Use un solo nombre para este paquete.
- `datos/`: acceso a archivos internos y objetos de estado en memoria. `data/` es una variante válida; no es obligatorio mantener ambos.
- `data/` y `services/`: modelos de respuesta y funciones de transformación en `data/`; interfaz HTTP y cliente Retrofit en `services/`.
- `data/entity/`, `data/dao/` y `data/repository/`: si se usa Room, separan entidades, consultas y repositorios. La clase que inicializa la base de datos queda en `data/`.

La configuración de esta estructura usa Kotlin integrado en Android Gradle Plugin 9, scripts Gradle Kotlin DSL, `minSdk = 26` y `JavaVersion.VERSION_11` en `compileOptions`. Los valores de `compileSdk`, `targetSdk` y del Wrapper son parámetros del entorno, no reglas de arquitectura. La compatibilidad del código Java no indica qué JDK debe ejecutar Gradle. Mantenga combinaciones compatibles de Android Studio, AGP, Gradle, JDK y SDK.

## 2. Convenciones de nombres y estilo

| Elemento | Convención | Ejemplo neutro |
| --- | --- | --- |
| Activity, ViewModel, modelo y adaptador | `PascalCase`; añada el nombre de la responsabilidad cuando ayude a identificarla. | `RegistroActivity`, `RegistroViewModel`, `Registro`, `AdaptadorRegistro` |
| Layout | `snake_case`, con prefijo según el uso. | `activity_registro.xml`, `item_registro.xml`, `dialog_registro.xml` |
| ID de vista | `lowerCamelCase`, con prefijo de tipo y nombre de función cuando resulte claro. | `btnGuardar`, `edtNombre`, `tilNombre`, `txvEstado`, `rcvRegistros`, `fabAgregar`, `rgTipo`, `rbActivo` |
| ID de raíz o sección | Nombre breve y descriptivo. | `main`, `grupoResultado`, `tarjetaRegistro`, `progreso` |
| Propiedad o función Kotlin | `lowerCamelCase`; use verbos para acciones. | `listaRegistros`, `configurarEventos()`, `mostrarEstado()` |

En XML, `android:id="@+id/edtNombre"` declara el ID; `@id/edtNombre` lo referencia. `activity_registro.xml` genera `ActivityRegistroBinding` y el ID `edtNombre` se usa como `binding.edtNombre`. Hay variantes de prefijo como `txInput`, `txEdit`, `campo` y `texto`; indican la misma función que `til`, `edt` o `txv` según el componente, no tipos distintos. Para una pantalla nueva, mantenga una sola convención.

En Kotlin, declare primero `package` e `import`, después la clase y sus propiedades. Use `private` para detalles internos, `val` por defecto, `var` para estado que cambia y `lateinit var` para referencias que se asignan en `onCreate`. Use `?` para datos que realmente pueden faltar, `?.` y `?:` para tratarlos, y retornos tempranos cuando la validación falle. Son habituales las lambdas en listeners, `when` para opciones o estados, `mutableListOf<T>()` para colecciones editables y la interpolación para mostrar valores. Use identificadores ASCII y reserve la ortografía completa para los textos visibles.

Separe el código por acción, no por cada línea. Por ejemplo, un listener llama a `guardarRegistro()` y esa función lee los campos, los valida y añade el registro con un flujo que pueda leerse de arriba abajo. Para buscar en una lista, un `for` con un `if` y un `break` o `return` es suficiente. No introduzca un ViewModel, corrutinas o un repositorio para una operación simple de interfaz; use esos patrones cuando la consulta, el estado o la persistencia lo justifiquen.

## 3. Diseño de vistas XML

Declare `xmlns:android` para atributos de plataforma, `xmlns:app` para atributos de las bibliotecas y `xmlns:tools` solo si usa opciones de diseño. `tools:context`, `tools:text`, `tools:listitem` y `tools:itemCount` ayudan en la vista previa; no crean datos ni comportamiento en ejecución. Use `dp` para tamaños y espacios, `sp` para tamaños de texto y `?attr/...` para colores y tipografía que dependan del tema.

### Cuándo usar cada contenedor

| Contenedor | Cuándo aplicarlo | Regla de tamaño y posición |
| --- | --- | --- |
| `LinearLayout` vertical | Formulario o resultado que se lee de arriba abajo. | Declare `android:orientation="vertical"`. Es habitual usar `match_parent` de ancho y `wrap_content` de alto para el contenido. |
| `LinearLayout` horizontal | Fila corta: etiqueta y valor, o dos elementos consecutivos. | Use `layout_width="0dp"` con `layout_weight="1"` para el hijo que toma el espacio restante, y `wrap_content` para el valor. |
| `ConstraintLayout` | Pantalla con controles anclados a otros, acciones alineadas o una lista que ocupa el espacio restante. | Defina restricciones horizontales y verticales. Con `0dp`, la dimensión se ajusta a las restricciones; para llenar el espacio, ancle ambos lados del eje correspondiente. |

Con `ConstraintLayout`, combine `Start_toStartOf` y `End_toEndOf` para alinear o extender el ancho; `Top_toBottomOf` encadena controles verticalmente. Para colocar botones lado a lado, relacione sus bordes `start` y `end`; `Baseline_toBaselineOf` permite alinear su texto. Una lista puede usar alto `0dp` y quedar anclada entre el encabezado y el botón inferior. Use `start` y `end` en lugar de `left` y `right` para el posicionamiento semántico.

En formularios largos, use `ScrollView` con un `LinearLayout` vertical como único hijo directo, o `NestedScrollView` con un `ConstraintLayout` interno. `fillViewport="true"` permite que ese hijo ocupe al menos el alto visible. Si el contenedor desplazable es hijo de `ConstraintLayout` y debe llenar la pantalla, restrinja sus cuatro lados. Un `RecyclerView` que tiene su propia zona y desplazamiento no necesita envolverse en otro contenedor desplazable.

### Componentes Material y controles de plataforma

Use `Theme.Material3.DayNight.NoActionBar` y declare el tema de la aplicación en el manifiesto. Los componentes Material pertenecen a `com.google.android.material:material`; conviven con vistas de plataforma como `TextView`, `RadioGroup` y `Toast`, y con componentes AndroidX como `RecyclerView`. Deje que el tema proporcione color, tipografía, forma y elevación. Si se pide un color específico, defínalo como recurso en `colors.xml` y aplíquelo al componente o al tema según el alcance solicitado. Si se pide otro componente Material, use el que ya incluye la dependencia y configure solo los atributos necesarios.

| Componente | Uso y atributos |
| --- | --- |
| `TextInputLayout` + `TextInputEditText` | El contenedor tiene el `hint`, estilo de borde, iconos y `error`; el hijo tiene el texto editable, `inputType` e `imeOptions`. Use un ID para cada uno si se accede a ambos. |
| `MaterialButton` | Acciones principales o secundarias. Use el estilo por defecto; si se pide una acción con borde, está disponible `Widget.Material3.Button.OutlinedButton`. |
| `MaterialTextView` o `TextView` | Títulos, estados y resultados. Use `textAppearance` del tema para expresar la jerarquía de texto. |
| `MaterialCardView` | Agrupa un resultado o una fila. Conserve el aspecto por defecto salvo que se pida personalizar esquina, elevación o color. Si recibe pulsaciones, configure también que sea enfocable. |
| `FloatingActionButton` | Acción principal de una lista, por ejemplo abrir un formulario. Ancle a `bottom` y `end`, incluya icono y `contentDescription`, y deje espacio para que no tape la última fila. |
| `CircularProgressIndicator` y `MaterialDivider` | Comunican carga y separan secciones. Para carga indeterminada, el indicador puede iniciar en `gone` y mostrarse desde Kotlin. |
| `RadioGroup` + `MaterialRadioButton` | Selección única. Se lee `checkedRadioButtonId` y se traduce a un valor con `when`. |

En un formulario, `inputType` puede ser `textEmailAddress`, `textPassword`, `number` o `phone`, e `imeOptions` puede ser `actionNext`, `actionDone` o `actionSearch`. Esas opciones preparan el teclado, pero no validan los datos. `app:endIconMode="clear_text"` permite limpiar una entrada y `password_toggle` alterna su visibilidad. Use estilos y atributos compatibles con el tema, aunque también existan estilos de caja con prefijo `Widget.MaterialComponents`.

Aunque es posible escribir textos directamente en XML o Kotlin, para una pantalla nueva conviene poner las cadenas visibles en `strings.xml` y usar `@string/...` o `getString(R.string...)`. Reserve `tools:text` para datos de vista previa.

Este `activity_registro.xml` usa un formulario vertical dentro de un `ScrollView`. El `LinearLayout` es su único hijo directo y tiene altura `wrap_content`, por lo que el contenido puede desplazarse cuando el teclado reduce el espacio visible. Para reproducirlo, defina `etiqueta_nombre`, `accion_mostrar` y `campo_requerido` en `strings.xml`, por ejemplo con los valores «Nombre», «Mostrar» y «Campo requerido».

```xml
<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:fillViewport="true">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="20dp">

        <com.google.android.material.textfield.TextInputLayout
            android:id="@+id/tilNombre"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:hint="@string/etiqueta_nombre">

            <com.google.android.material.textfield.TextInputEditText
                android:id="@+id/edtNombre"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:inputType="textCapWords" />
        </com.google.android.material.textfield.TextInputLayout>

        <com.google.android.material.button.MaterialButton
            android:id="@+id/btnMostrar"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:text="@string/accion_mostrar" />

        <TextView
            android:id="@+id/txvEstado"
            android:layout_width="match_parent"
            android:layout_height="wrap_content" />
    </LinearLayout>
</ScrollView>
```

## 4. Comunicación entre XML, Kotlin y Activities

### Inicialización y eventos

1. Habilite `android { buildFeatures { viewBinding = true } }` en `app/build.gradle.kts` si usará bindings. El plugin de Android genera las clases en `<paquete>.databinding`; no se escriben a mano y no es necesario declarar `<layout>` ni expresiones de Data Binding.
2. En `onCreate(savedInstanceState: Bundle?)`, llame a `super.onCreate`, habilite `enableEdgeToEdge()`, infle la vista y pase `binding.root` a `setContentView`. Después configure márgenes del sistema, listeners y observadores necesarios.
3. Con `ViewCompat.setOnApplyWindowInsetsListener` y `WindowInsetsCompat.Type.systemBars()` (AndroidX Core), ajuste el contenido para que no quede bajo las barras. En los formularios, aplique también el ajuste de teclado descrito abajo. Si la raíz ya tiene padding en XML, conserve sus valores iniciales y sume los insets a esa base en cada llamada; no sume sobre el padding ya modificado.
4. Pase el dato de la vista al código mediante un listener. Lea `text`, normalice con `trim()` cuando aplique y valide antes de guardar o consultar. Limpie el `error` anterior con `tilNombre.error = null`; señale el campo incorrecto en el `TextInputLayout` o use un `Toast` para retroalimentación general. Para enteros, `toIntOrNull()` evita una excepción ante texto inválido; no recorte contraseñas en silencio.
5. Para devolver datos a la vista, asigne `.text` o use `setText(...)` en una entrada, cambie `.isEnabled` o alterne la visibilidad con `View.VISIBLE`/`View.GONE` o `isVisible` de AndroidX Core KTX. `TextWatcher.onTextChanged` permite filtrar mientras se escribe; `setOnEditorActionListener` permite ejecutar la misma acción que el botón al usar `IME_ACTION_SEARCH`.

### Cómo mantener visible el campo al abrir el teclado

1. **XML:** ponga los campos dentro de un `ScrollView` o `NestedScrollView`. Así el contenedor puede desplazarse hacia el campo que recibe el foco y el usuario puede seguir bajando hasta los botones. Use un solo hijo directo y evite fijar su altura en `dp`.
2. **Manifiesto:** configure `android:windowSoftInputMode="adjustResize"` en la declaración de la Activity que tiene el formulario. Para una pantalla interna como la del ejemplo, la entrada va dentro de `<application>`:

   ```xml
   <activity
       android:name=".RegistroActivity"
       android:exported="false"
       android:windowSoftInputMode="adjustResize" />
   ```

3. **Kotlin:** después de `setContentView`, el método `ajustarInsets()` del ejemplo aplica a la raíz desplazable tanto el espacio de las barras (`Type.systemBars()`) como el del teclado (`Type.ime()`). Use `getInsets` con los tipos combinados, sin sumar por separado el alto de la barra inferior y el del teclado. Al cerrar el teclado, el espacio se vuelve a calcular a partir del padding original. No fije un margen con la altura supuesta del teclado.

**Comprobación manual:** abra un formulario largo o use una pantalla pequeña, toque el último campo y escriba. El campo y el texto deben quedar visibles por encima del teclado, y debe poder desplazarse hasta el botón inferior. Al cerrar el teclado no debe quedar un espacio vacío del tamaño que ocupaba.

### Ejemplo: Activity con formulario sencillo

`RegistroActivity.kt` usa el `activity_registro.xml` de la sección anterior. Sustituya `com.example.guia` por el paquete de la aplicación, active View Binding y registre la Activity en el manifiesto. `setOnClickListener` recibe el evento de Android; `mostrarRegistro()` lee, valida y muestra el dato sin delegarlo a otra capa.

```kotlin
package com.example.guia

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.guia.databinding.ActivityRegistroBinding

class RegistroActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegistroBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegistroBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ajustarInsets()

        binding.btnMostrar.setOnClickListener {
            mostrarRegistro()
        }
    }

    private fun ajustarInsets() {
        val raiz = binding.root
        val izquierda = raiz.paddingLeft
        val arriba = raiz.paddingTop
        val derecha = raiz.paddingRight
        val abajo = raiz.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(raiz) { vista, insets ->
            val tipos = WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            val espacios = insets.getInsets(tipos)
            vista.setPadding(
                izquierda + espacios.left,
                arriba + espacios.top,
                derecha + espacios.right,
                abajo + espacios.bottom
            )
            insets
        }
    }

    private fun mostrarRegistro() {
        val nombreIngresado = binding.edtNombre.text?.toString() ?: ""
        val nombre = nombreIngresado.trim()
        binding.tilNombre.error = null

        if (nombre.isBlank()) {
            binding.tilNombre.error = getString(R.string.campo_requerido)
            return
        }

        binding.txvEstado.text = nombre
    }
}
```

`ajustarInsets()` conserva el padding del XML y añade el espacio de las barras o del teclado. `AppCompatActivity` viene de AndroidX AppCompat; `enableEdgeToEdge()` se importa de `androidx.activity`, y las clases para los insets vienen de AndroidX Core. La variante sin View Binding usa `setContentView(R.layout.activity_registro)` seguido de `findViewById<T>(R.id.edtNombre)`. No es necesario buscar manualmente una vista que el binding ya expone.

### Navegación y resultados

- Declare `MainActivity` como entrada con `MAIN`, `LAUNCHER` y `android:exported="true"`. Registre las otras Activities; las que son de uso interno llevan `android:exported="false"`.
- Use `startActivity(Intent(this, DetalleActivity::class.java))` para abrir una pantalla sin esperar respuesta. `Intent` es de Android; `putExtra` añade datos puntuales que el destino puede leer con `intent.getStringExtra(...)` o el getter del tipo correspondiente.
- Para recibir respuesta, registre `registerForActivityResult(ActivityResultContracts.StartActivityForResult())` de AndroidX Activity. Llame a `launcher.launch(intent)` en el evento. En el destino, use `setResult(RESULT_OK, Intent().putExtra("resultado", valor))` y `finish()`. En el origen, compruebe `resultCode` antes de leer `resultado.data?.getStringExtra("resultado")`. Si solo hace falta confirmar el éxito, no envíe un `Intent` de respuesta.
- `finish()` cierra una pantalla. Para que no se pueda regresar a la tarea anterior tras cambiar de flujo de sesión, se usa `FLAG_ACTIVITY_NEW_TASK or FLAG_ACTIVITY_CLEAR_TASK`; no es la navegación habitual entre pantallas. `onSaveInstanceState(Bundle)` conserva valores pequeños de interfaz en una recreación, no registros persistentes.

### Elección del lugar donde vive el estado

| Situación | Patrón |
| --- | --- |
| Validaciones, navegación y acciones inmediatas | Activity con listeners y funciones privadas como `configurarEventos()` o `mostrarResultado()`. |
| Consulta asíncrona y varios estados de interfaz | `ViewModel` con `MutableStateFlow` privado, `StateFlow` público mediante `asStateFlow()` y `viewModelScope.launch`. La Activity obtiene el ViewModel con `by viewModels()`. |
| Consultas locales reactivas | `AndroidViewModel` si necesita `Application` para obtener la base; `LiveData` de solo lectura para listas, selección o eventos. `MutableLiveData` privado y `switchMap` permiten cambiar la consulta cuando cambia el filtro. |

Con `StateFlow`, recolecte desde `lifecycleScope.launch { repeatOnLifecycle(Lifecycle.State.STARTED) { ... } }` para renderizar cuando la Activity está iniciada. Con `LiveData`, la conexión equivalente es `viewModel.registros.observe(this) { registros -> ... }`; observar es un paso explícito, no ocurre por declarar el `LiveData`. La Activity pinta el estado; el ViewModel no conserva vistas ni bindings. Si el ViewModel expone un aviso como `LiveData<Evento?>`, mostrarlo y limpiar su valor tras consumirlo evita repetir ese aviso al observar de nuevo.

## 5. Listas, adaptadores y diálogos

Declare un `RecyclerView` en la pantalla y `item_registro.xml` para una sola fila. Una implementación sencilla sigue esta secuencia:

1. Cree una `data class Registro(...)` y un `AdaptadorRegistro` que extienda `RecyclerView.Adapter<AdaptadorRegistro.ViewHolder>` de AndroidX RecyclerView. El `ViewHolder` guarda `ItemRegistroBinding` y entrega `binding.root` a `RecyclerView.ViewHolder`.
2. En `onCreateViewHolder`, construya la fila con `ItemRegistroBinding.inflate(LayoutInflater.from(parent.context), parent, false)`. El `parent` proporciona el contexto y los parámetros de layout; `false` evita adjuntar la raíz antes de que lo haga el `RecyclerView`.
3. En `onBindViewHolder`, lea el elemento indicado por `position` y asigne el contenido de la fila. Si la fila permite selección, reciba una lambda como `alSeleccionar: (Registro) -> Unit` y llámela con el modelo al pulsar. La Activity decide si abre un detalle, edita, confirma o elimina.
4. `getItemCount()` devuelve el tamaño de la colección visible. Para actualizar listas pequeñas con este estilo, conserve una copia propia en el adaptador, haga `clear()` y `addAll(...)`, y notifique con `notifyDataSetChanged()`.
5. Asigne `LinearLayoutManager(this)` y `binding.rcvRegistros.adapter = adaptador` en Kotlin. Como variante, `app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"` fija la distribución en XML, pero **no** asigna el adaptador. `tools:listitem` solo configura la vista previa: no basta con la fila XML o con que el ViewModel exponga los datos.
6. Para filtrar en memoria, mantenga una colección fuente y otra visible. Guarde el texto de búsqueda y quite los espacios externos con `trim()`. Recorra la fuente con `for` y añada cada coincidencia a la lista visible con un `if` y `contains(consulta, ignoreCase = true)`. Reaplique la consulta al reemplazar la fuente. Para filtrar en Room, envíe el texto al ViewModel y observe la consulta filtrada en lugar de duplicar el filtro en el adaptador. Si no hay filas, muestre un texto de estado vacío.

Un FAB puede abrir un diálogo con `DialogRegistroBinding.inflate(layoutInflater)`. Pase `dialogBinding.root` a `AlertDialog.Builder(this).setView(...)` (AndroidX AppCompat), lea la entrada en la acción «Guardar» y actualice el modelo y el adaptador. Para confirmar eliminación o salida, `MaterialAlertDialogBuilder` permite definir título, mensaje y acciones positiva y negativa. Con `setPositiveButton(...)` el diálogo se cierra por defecto tras la pulsación; si debe permanecer abierto cuando los datos no son válidos, configure el listener del botón después de mostrar el diálogo.

### Ejemplo: Activity con lista en memoria y adaptador

Use `activity_lista_registros.xml` con `tilNombre` y su `edtNombre`, un `MaterialButton` con ID `btnGuardar`, un `RecyclerView` con ID `rcvRegistros` y un `TextView` con ID `txvVacio`. Para `item_registro.xml`, use una `MaterialCardView` con estilo predeterminado y un `TextView` con ID `txvNombre`. Con View Binding, ambos layouts generan las clases importadas abajo. Registre `ListaRegistrosActivity` en el manifiesto.

`clases/Registro.kt` guarda el dato que se muestra, no la vista:

```kotlin
package com.example.guia.clases

data class Registro(val nombre: String)
```

`adaptadores/AdaptadorRegistro.kt` infla y llena las filas. `actualizarRegistros()` copia los datos y avisa al `RecyclerView`; no valida el formulario ni decide cuándo guardar:

```kotlin
package com.example.guia.adaptadores

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.guia.clases.Registro
import com.example.guia.databinding.ItemRegistroBinding

class AdaptadorRegistro : RecyclerView.Adapter<AdaptadorRegistro.ViewHolder>() {
    private val registros = mutableListOf<Registro>()

    class ViewHolder(val binding: ItemRegistroBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemRegistroBinding.inflate(inflater, parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val registro = registros[position]
        holder.binding.txvNombre.text = registro.nombre
    }

    override fun getItemCount(): Int {
        return registros.size
    }

    fun actualizarRegistros(nuevosRegistros: List<Registro>) {
        registros.clear()
        registros.addAll(nuevosRegistros)
        notifyDataSetChanged()
    }
}
```

`ListaRegistrosActivity.kt` conecta la vista con el adaptador y controla la validación y el estado vacío. `LinearLayoutManager` coloca las filas en orden y pertenece a AndroidX RecyclerView; `View.GONE` y `View.VISIBLE` pertenecen al SDK de Android:

```kotlin
package com.example.guia

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.guia.adaptadores.AdaptadorRegistro
import com.example.guia.clases.Registro
import com.example.guia.databinding.ActivityListaRegistrosBinding

class ListaRegistrosActivity : AppCompatActivity() {
    private lateinit var binding: ActivityListaRegistrosBinding
    private val registros = mutableListOf<Registro>()
    private val adaptador = AdaptadorRegistro()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityListaRegistrosBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ajustarInsets()

        binding.rcvRegistros.layoutManager = LinearLayoutManager(this)
        binding.rcvRegistros.adapter = adaptador
        binding.btnGuardar.setOnClickListener {
            guardarRegistro()
        }
        actualizarLista()
    }

    private fun ajustarInsets() {
        val raiz = binding.root
        val izquierda = raiz.paddingLeft
        val arriba = raiz.paddingTop
        val derecha = raiz.paddingRight
        val abajo = raiz.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(raiz) { vista, insets ->
            val tipos = WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            val espacios = insets.getInsets(tipos)
            vista.setPadding(
                izquierda + espacios.left,
                arriba + espacios.top,
                derecha + espacios.right,
                abajo + espacios.bottom
            )
            insets
        }
    }

    private fun guardarRegistro() {
        val nombreIngresado = binding.edtNombre.text?.toString() ?: ""
        val nombre = nombreIngresado.trim()
        binding.tilNombre.error = null

        if (nombre.isBlank()) {
            binding.tilNombre.error = getString(R.string.campo_requerido)
            return
        }

        val registro = Registro(nombre)
        registros.add(registro)
        binding.edtNombre.text?.clear()
        actualizarLista()
    }

    private fun actualizarLista() {
        adaptador.actualizarRegistros(registros)

        if (registros.isEmpty()) {
            binding.rcvRegistros.visibility = View.GONE
            binding.txvVacio.visibility = View.VISIBLE
        } else {
            binding.rcvRegistros.visibility = View.VISIBLE
            binding.txvVacio.visibility = View.GONE
        }
    }
}
```

Los registros se conservan solo en esta instancia de la Activity y se pierden si se recrea. La muestra no usa Room ni requiere permisos. La sección 8 muestra cómo convertir esta misma lista en una lista persistente mediante un archivo interno.

## 6. Permisos y acceso a datos del dispositivo

No confunda un permiso del manifiesto con uno solicitado en ejecución. Los elementos `<uses-permission>` se declaran bajo `<manifest>`, fuera de `<application>`.

| Necesidad | Manifiesto | En ejecución |
| --- | --- | --- |
| Solicitudes HTTP | `android.permission.INTERNET` | Permiso normal: no se pide con un diálogo. |
| Leer la agenda del dispositivo | `android.permission.READ_CONTACTS` | Compruebe el acceso antes de consultar y solicítelo si falta. |
| Escribir en la agenda del dispositivo | `android.permission.WRITE_CONTACTS` | Compruebe el acceso y solicítelo al intentar guardar; es independiente del permiso de lectura. |
| Archivos internos de la aplicación y Room | No requieren un permiso de almacenamiento. | No solicite permisos que la operación no necesita. |

Para un permiso en ejecución, registre un launcher por operación con `registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedido -> ... }`, de AndroidX Activity. Compruebe `ContextCompat.checkSelfPermission(this, permiso) == PackageManager.PERMISSION_GRANTED` antes de actuar. Si el permiso falta, llame a `launcher.launch(permiso)`; el callback recibe el resultado de forma asíncrona. Si la operación necesita un modelo que ya se capturó en la vista, consérvelo como valor pendiente nullable y límpielo después de procesar el resultado. Ante una denegación, informe qué función no está disponible y no ejecute la operación protegida. Un dato conservado solo en una lista local en memoria no queda guardado en el dispositivo.

La agenda no es una API de Internet. `ContactsContract` define las URI y columnas del proveedor Android; `contentResolver.query(...)` permite leer las columnas necesarias y `cursor.use { ... }` cierra el cursor. Para escribir un registro completo se pueden agrupar operaciones `ContentProviderOperation` y enviarlas con `contentResolver.applyBatch(...)`; `withValueBackReference` vincula los datos secundarios con la fila recién creada. Controle errores y no bloquee la interfaz si el acceso puede tardar.

## 7. Consultas a una API HTTP

La división es **Activity → ViewModel → servicio Retrofit → API**; los modelos de respuesta vuelven al ViewModel, que publica el nuevo estado. La Activity no arma las URL ni interpreta JSON.

1. Declare `INTERNET` en el manifiesto y agregue `com.squareup.retrofit2:retrofit` y `com.squareup.retrofit2:converter-gson`. La versión registrada para ambos es `3.0.0`.
2. Cree la interfaz en `services/`. Una operación de lectura se declara `suspend` con `@GET("v1/registros")` y parámetros como `@Query("nombre") nombre: String`. Retrofit combina la ruta relativa con la URL base, que termina en `/`. Use una URL absoluta en `@GET` si una operación usa otro dominio. Una consulta dependiente puede tomar un identificador o unas coordenadas de la primera respuesta y pasarlos a la siguiente llamada.
3. Reutilice el cliente: `object ClienteApi` con `val servicio by lazy { ... }`. Dentro, `Retrofit.Builder().baseUrl(...).addConverterFactory(GsonConverterFactory.create()).build().create(ServicioRegistros::class.java)` configura la conversión JSON y la implementación de la interfaz. `Retrofit`, `GET` y `Query` son de Retrofit; `GsonConverterFactory` viene del conversor.
4. Defina respuestas como `data class`. `@SerializedName("nombre_completo") val nombreCompleto: String` (Gson) vincula una clave JSON al nombre Kotlin. Declare como nullable los campos que la API puede omitir; por ejemplo, use `respuesta.resultados?.firstOrNull()` para distinguir la ausencia de coincidencias. Coloque en funciones separadas las traducciones de códigos y el formato de valores.
5. En el ViewModel, normalice y valide la entrada. Dentro de `viewModelScope.launch`, publique `Cargando`, invoque las operaciones `suspend` y publique `Exito(datos)` o `Error(mensaje)`. Una `sealed interface` con `data object Cargando` y `data class` para los estados con datos permite tratar todos los casos con `when`. Distinga errores HTTP (`HttpException`), de conexión (`IOException`) y de JSON (`JsonParseException`) de una respuesta válida pero vacía.
6. Al mostrar cada estado, active el progreso y deshabilite temporalmente el botón en carga; oculte el resultado en caso de error y muestre el mensaje; pinte los campos al recibir datos. Abrir un enlace con `Intent.ACTION_VIEW` es navegación a otra aplicación, no una solicitud Retrofit.

## 8. Datos locales: memoria, archivos y Room

| Alternativa | Cuándo usarla | Límite |
| --- | --- | --- |
| `object` con `mutableListOf<T>()` | Compartir un estado temporal entre Activities mientras vive el proceso. | No sobrevive al cierre del proceso; limpie el estado al terminar el flujo y compruebe si falta al recrear una pantalla. |
| Archivo JSON en `context.filesDir` | Persistir un conjunto pequeño sin base de datos. Una clase de acceso separada usa `File`, `JSONArray` y `JSONObject`, lee/escribe en UTF-8 y trata `IOException` y `JSONException`. | Si falta el archivo, se puede devolver una lista vacía; un JSON inválido no equivale a una lista vacía. No use JSON en texto plano para guardar contraseñas. |
| Room | Datos estructurados que requieren filtros, relaciones, consultas reactivas o persistencia más elaborada. | La capa de datos no conecta automáticamente el formulario ni el `RecyclerView`. |

### Ejemplo: guardar y leer un archivo JSON interno

El almacenamiento interno de Android (`context.filesDir`) no es la memoria temporal de una lista. El archivo se conserva aunque cierre la aplicación o el proceso termine. No se requiere permiso de almacenamiento ni se debe escribir una ruta fija del dispositivo. Android elimina los datos locales al borrar el almacenamiento de la aplicación o desinstalarla.

Ponga la lectura y escritura en `datos/ArchivoRegistros.kt` y reutilice `Registro` de la sección 5. El archivo guarda un arreglo JSON: cada elemento tiene una clave `nombre`. El código usa `Context` y `org.json` del SDK de Android, `File` de `java.io` y `readText`/`writeText` de la biblioteca estándar de Kotlin. No requiere agregar dependencias.

```kotlin
package com.example.guia.datos

import android.content.Context
import com.example.guia.clases.Registro
import java.io.File
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class ArchivoRegistros(contexto: Context) {
    private val archivo = File(contexto.filesDir, "registros.json")

    fun leerRegistros(): List<Registro> {
        if (!archivo.exists()) {
            return emptyList()
        }

        val contenido = archivo.readText(Charsets.UTF_8)
        val arreglo = JSONArray(contenido)
        val registros = mutableListOf<Registro>()
        var indice = 0

        while (indice < arreglo.length()) {
            val objeto = arreglo.getJSONObject(indice)
            val nombre = objeto.get("nombre") as? String

            if (nombre == null || nombre.isBlank()) {
                throw JSONException("Registro sin nombre válido")
            }

            val registro = Registro(nombre)
            registros.add(registro)
            indice++
        }

        return registros
    }

    fun agregarRegistro(registro: Registro): List<Registro> {
        val registros = leerRegistros().toMutableList()
        registros.add(registro)
        escribirRegistros(registros)
        return registros
    }

    private fun escribirRegistros(registros: List<Registro>) {
        val arreglo = JSONArray()

        for (registro in registros) {
            val objeto = JSONObject()
            objeto.put("nombre", registro.nombre)
            arreglo.put(objeto)
        }

        archivo.writeText(arreglo.toString(4), Charsets.UTF_8)
    }
}
```

`leerRegistros()` devuelve una lista vacía si es la primera apertura y el archivo aún no existe. Si el archivo existe, lee y valida todas sus entradas. `agregarRegistro()` primero carga lo guardado, añade el nuevo elemento y llama a `escribirRegistros()` para guardar la lista completa. Como la lectura ocurre antes de escribir, un JSON inválido detiene la operación en lugar de tratarlo como una lista vacía y sobrescribirlo. `IOException` indica un problema de acceso o escritura; `JSONException` indica un problema con el contenido.

Para conectarlo con `ListaRegistrosActivity`, declare `private lateinit var archivoRegistros: ArchivoRegistros`, inicialícelo con `ArchivoRegistros(this)` en `onCreate` y, después de configurar el adaptador, llame a `cargarRegistrosGuardados()` en lugar de la primera llamada a `actualizarLista()`. En `guardarRegistro()`, mantenga la lectura y validación del campo, pero reemplace las últimas líneas que agregan el registro en memoria por `guardarEnArchivo(Registro(nombre))`.

Los métodos de abajo van dentro de la Activity. Importe `java.io.IOException`, `org.json.JSONException`, `android.widget.Toast` y `ArchivoRegistros`. Defina en `strings.xml` los mensajes `error_leer_registros`, `error_guardar_registro` y `error_formato_registros`: deben distinguir un fallo de lectura, uno de escritura y un formato inválido.

```kotlin
private fun cargarRegistrosGuardados() {
    try {
        val guardados = archivoRegistros.leerRegistros()
        mostrarRegistrosGuardados(guardados)
    } catch (error: IOException) {
        mostrarErrorArchivo(R.string.error_leer_registros)
    } catch (error: JSONException) {
        mostrarErrorArchivo(R.string.error_formato_registros)
    }
}

private fun guardarEnArchivo(registro: Registro) {
    try {
        val guardados = archivoRegistros.agregarRegistro(registro)
        mostrarRegistrosGuardados(guardados)
        binding.edtNombre.text?.clear()
    } catch (error: IOException) {
        mostrarErrorArchivo(R.string.error_guardar_registro)
    } catch (error: JSONException) {
        mostrarErrorArchivo(R.string.error_formato_registros)
    }
}

private fun mostrarRegistrosGuardados(guardados: List<Registro>) {
    registros.clear()
    registros.addAll(guardados)
    actualizarLista()
}

private fun mostrarErrorArchivo(mensaje: Int) {
    Toast.makeText(this, getString(mensaje), Toast.LENGTH_LONG).show()
}
```

La lista y el campo se actualizan tras confirmar que la escritura terminó; si falla, el campo conserva lo que se escribió en el formulario. Este ejemplo síncrono está pensado para un ejercicio con pocos registros. Si la lectura o escritura puede tardar, sáquela del hilo de interfaz y actualice las vistas al terminar. Compruebe el resultado guardando un registro, cerrando y volviendo a abrir la aplicación: debe reaparecer al leer el archivo, no porque la Activity anterior siga en memoria.

### Estructura de Room

1. En `data/entity`, represente cada tabla con `@Entity` y un modelo singular. Use nombres de tabla en plural, `@PrimaryKey(autoGenerate = true)` para el ID e índices únicos para las claves de negocio. `@ColumnInfo(name = "grupo_id")` permite mantener la columna SQL en `snake_case` y usar `grupoId` en Kotlin. Una relación opcional puede combinar clave foránea, índice en la columna hija y `onDelete = ForeignKey.SET_NULL` si esa columna es nullable.
2. En `data/dao`, una interfaz genérica `BaseDao<T>` puede concentrar `@Insert`, `@Update`, `@Delete` y, si se necesita, `@Upsert`. Cada `@Dao` concreto agrega sus `@Query`. Enlace argumentos SQL con `:parametro`; use `suspend` para escrituras o lecturas puntuales y `LiveData` para lecturas observables. Una operación que no permita valores negativos puede imponer esa condición en el `WHERE` y comprobar el número de filas afectadas.
3. Para devolver una entidad con otra asociada, use una clase de resultado con `@Embedded` y `@Relation`. No es una tabla adicional. Use `@Transaction` en los métodos de consulta que ensamblan la relación con varias lecturas.
4. En `data`, cree una clase abstracta `@Database(entities = [...], version = 1)` que extienda `RoomDatabase` y exponga cada DAO. Reutilice una sola instancia mediante `companion object`, `@Volatile` y `synchronized`, con `Room.databaseBuilder(context.applicationContext, ...)`. La migración destructiva elimina datos si no existe una ruta de migración; es solo para desarrollo.
5. En `data/repository`, un `BaseRepository<T>` puede delegar las operaciones comunes al DAO. Los repositorios concretos exponen búsquedas, totales y operaciones específicas. El ViewModel recibe o construye esos repositorios y usa el filtro para elegir qué `LiveData` mostrar.
6. Para completar una pantalla, haga explícitas todas las conexiones: el listener llama al ViewModel, la Activity observa los datos, entrega la lista al adaptador y actualiza el formulario según la selección. Una Activity que solo infla la vista tiene preparada la interfaz, aunque ya existan DAO, repositorio y ViewModel; no tiene operaciones CRUD conectadas hasta enlazar esos eventos.

## 9. Bibliotecas y comprobación manual

Esta tabla identifica dependencias y API ya utilizadas; no es una lista para instalar completa. Reutilice las dependencias que ya estén disponibles y aplique Room, KSP o Retrofit solo en los casos que lo requieran. Las API que llegan de forma transitiva no obligan a añadir otra entrada a Gradle por iniciativa propia.

| Función | Biblioteca o API de origen |
| --- | --- |
| Activities, resultados, View Binding e insets | `androidx.appcompat:appcompat`, `androidx.activity:activity-ktx`, `androidx.core:core-ktx`; el plugin de Android genera View Binding. |
| Layouts, estilo y listas | `androidx.constraintlayout:constraintlayout`, `com.google.android.material:material` y `androidx.recyclerview:recyclerview` cuando se usa una lista. |
| Estado observable y corrutinas | `androidx.lifecycle:lifecycle-viewmodel-ktx` y `androidx.lifecycle:lifecycle-livedata-ktx` para el estado local reactivo. `lifecycleScope` y `repeatOnLifecycle` son de AndroidX Lifecycle; `launch` y `StateFlow` pertenecen a `kotlinx.coroutines`. No agregue dependencias nuevas solo para reproducir una pantalla que no utiliza estas API. |
| HTTP y JSON remoto | Retrofit y `converter-gson`. `HttpException` proviene de Retrofit; `JsonParseException` y `SerializedName`, de Gson. |
| Base local | `androidx.room:room-runtime`, `room-ktx` y `ksp("androidx.room:room-compiler:<version>")` con el plugin `com.google.devtools.ksp`. Use la misma versión para los artefactos Room. |
| Archivos, contactos e Intents | `java.io.File`, `org.json`, `android.provider.ContactsContract` y `android.content.Intent`; no necesitan una biblioteca de terceros. |

Antes de dar por completa una pantalla, compruebe que la Activity esté registrada, el layout se infle antes de acceder a sus vistas, los IDs correspondan al binding, el teclado no oculte acciones, la validación se ejecute antes de guardar, la lista tenga administrador y adaptador, y cada acción solicitada tenga resultado visible. En funciones con permisos, HTTP o persistencia, compruebe también la denegación, la ausencia de resultados y los errores, no solo el caso exitoso.
