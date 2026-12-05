---
version: 1
slug: "app-src-main-res-layout-activity-main-xml"
primary_target: "app/src/main/res/layout/activity_main.xml"
related_targets: ["app/src/main/res/layout/item_usuario.xml","app/src/main/res/layout/activity_detalle.xml","app/src/main/res/layout/dialog_crear_usuario.xml"]
---

# Surface brief: directorio de usuarios (Android)

Scope and mode: Operate. Pantallas de lista/búsqueda/crear (`activity_main`, `item_usuario`, `dialog_crear_usuario`) y detalle (`activity_detalle`). Rediseño de apariencia sobre funciones existentes; Material 3 gobierna estructura, navegación y controles.

Audience, job, action, constraints: estudiante que entrega el proyecto y evaluador con rúbrica; explora la lista, busca, abre la ficha y crea un registro simulado. Sin dependencias nuevas, textos y comportamiento sin cambios, modo claro y oscuro, orientación vertical.

## Direction contract

THESIS (revisada por el usuario): la banda de gafete y el encabezado grande se descartaron. La identidad queda en color, tipografía condensada y formas: tinta azul marino, papel frío, nombres en condensada pesada y foto de esquinas redondeadas. Rechaza la lista Material genérica de tarjeta elevada y texto gris.

OWN-WORLD: tinta azul marino (#101A33 / #0A1128 en oscuro) sobre papel frío (#F3F5F9) con tarjetas blancas de borde fino; seis tonos de banda saturados (cobalto, mandarina, verde azulado, magenta, oro, violeta); primario cobalto. Tipo: Barlow Condensed ExtraBold en mayúsculas para nombres y títulos, Barlow para cuerpo y etiquetas. Fotos en placa de esquinas redondeadas con el tono del gafete a baja opacidad.

STORY: el usuario reconoce una lista de gafetes, distingue de un vistazo a cada persona por su banda y su nombre grande, abre la ficha y encuentra el mismo gafete en grande con los datos en campos etiquetados.

FIRST VIEWPORT: encabezado con el nombre de la app en condensada pesada; debajo, campo de búsqueda y botón «Buscar» estándar; después la lista de gafetes: banda de color de 16 dp con ranura centrada, foto a la izquierda en placa tintada, nombre en mayúsculas grande, apellido y correo debajo. FAB cobalto sólido abajo a la derecha.

FORM: assigned direction (notation of conference name badges), index 3 of the grounded list, seed:d010edfac44a5e8b. Se tomó de «pase de abordar» la disciplina de campos etiquetados con etiqueta pequeña sobre el valor, aplicada al detalle.

FINISH: unreviewed and undocumented is unfinished; this build ends with the finish review, the verdict, DESIGN.md, and every shipping raster carrying its provenance

## Unresolved decisions
Ninguna de producto. Las pantallas no se pueden capturar en este entorno (sin Android SDK): la verificación visual la hace el usuario en el dispositivo.
