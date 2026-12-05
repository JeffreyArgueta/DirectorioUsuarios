# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users
Estudiante que desarrolla y entrega la app como trabajo académico, y quien la evalúa con una rúbrica de puntos (configuración, listado, detalle, búsqueda, creación, carga y errores). Usa la app en un teléfono para revisar un directorio de personas: explorar la lista, buscar a alguien, abrir su ficha y dar de alta un registro (simulado).

## Product Purpose
Directorio de usuarios que consume la API pública DummyJSON (`/users`): listar con paginación y recarga por gesto, buscar, ver el detalle completo y crear un usuario simulado. Éxito: cumplir todos los requerimientos de la rúbrica de forma clara, estable y sin cierres ante errores de red; la identidad visual es un plus, no debe comprometer claridad ni funciones.

## Operating Context
Proyecto Android de un solo módulo, Kotlin, vistas XML con View Binding, Retrofit + Gson, Glide para fotos, `minSdk 26`, orientación bloqueada en vertical. Los datos son ficticios (DummyJSON): nombres, correos y fotos de muestra; la creación no persiste.

## Capabilities and Constraints
- Funciones existentes que no cambian: listado paginado, recarga por gesto, búsqueda, detalle, creación en diálogo, Toasts de error, progreso.
- Reglas del proyecto (`guia_android_kotlin_xml.md`): sin Jetpack Compose, sin dependencias nuevas, Material 3, textos en `strings.xml`, sin pruebas automatizadas escritas por el agente.
- Material 3 se mantiene como base de componentes; la personalidad se aplica con tema, color, forma y tipografía mediante recursos XML (colores, estilos, drawables y fuentes incluidas en `res/font`), no con bibliotecas.
- Se mantiene la compatibilidad con modo claro y oscuro.
- Los textos y el comportamiento actuales se mantienen; cambios de microcopy solo con aprobación.

## Brand Commitments
Nombre actual: «Directorio Usuarios». No hay logotipo. Dirección visual elegida por el usuario: «Gafete» (cada persona como gafete de congreso con banda de color e identidad tipográfica condensada); el sistema detallado vive en la sección «Identidad visual» de `DESIGN.md`.

## Evidence on Hand
Contenido real únicamente de la API pública DummyJSON (nombres, correos, teléfonos, fotos de avatar). No hay testimonios, métricas ni activos de marca propios; no inventarlos.

## Product Principles
- La claridad y la estabilidad pesan más que la decoración: la rúbrica evalúa funciones.
- La identidad debe vivir en detalles precisos (color, forma, tipografía, estados), no en cambios de flujo.
- Nada que requiera dependencias nuevas ni rompa Material 3 ni el modo oscuro.
- Cada estado (cargando, vacío, error, éxito) debe conservar su propia señal visible.

## Accessibility & Inclusion
Contraste legible en claro y oscuro, objetivos táctiles cómodos y descripciones de contenido en elementos gráficos. Sin requisito de estándar formal establecido.
