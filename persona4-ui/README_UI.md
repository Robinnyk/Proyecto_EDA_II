# Optimizador logístico · Persona 4

Interfaz de escritorio para el proyecto de Estructuras de Datos y Algoritmos II de la EPN. El módulo se ejecuta de forma independiente en `persona4-ui/` y lee las fuentes y los datos de su carpeta hermana `OptimizadorLogisticoEDAII/`.

## Inicio rápido en Windows

En VS Code abre la carpeta `PROYECTO-GIT`, elige **Terminal → Nueva terminal** y ejecuta el lanzador en PowerShell.

```powershell
.\persona4-ui\iniciar.ps1 -SinConexion
```

Para ejecutar las pruebas, usa otra terminal en la misma carpeta.

```powershell
.\persona4-ui\iniciar.ps1 -Pruebas -SinConexion
```

En este equipo ya están disponibles todas las dependencias en la caché local de Maven. En una computadora nueva, instala un JDK 17 o posterior y Maven 3.9, configura `JAVA_HOME` con la carpeta del JDK y omite `-SinConexion` en la primera ejecución para que Maven descargue los componentes necesarios. La vista y sus pruebas requieren una sesión gráfica.

El lanzador localiza el JDK 24 instalado si el `JAVA_HOME` actual es inválido y recupera el valor anterior al salir. No requiere cambios permanentes de configuración. Verificado con JDK 24.0.1, compilación compatible con Java 17, Maven 3.9.12, JavaFX 21.0.6 y JUnit Jupiter 5.11.4.

## Guía de uso

1. Al iniciar, se cargan `data/nodos.csv` y `data/aristas.csv` del proyecto original si existen. Los dos botones de archivo permiten sustituirlos. Presiona **Cargar datos** después de seleccionar la pareja. El indicador muestra las cantidades aceptadas por el cargador.
2. Selecciona **BFS**, el origen y el destino. Con la red normal, de `B01` a `P02` se obtiene `B01 → C02 → P02` en dos saltos. Si eliges `C01` y `C02`, la interfaz indica que no hay ruta activa. El origen y el destino pueden coincidir para una ruta de cero saltos.
3. Selecciona **DFS** y el origen. Se muestran el orden de visita, la alcanzabilidad desde ese origen, los ciclos dirigidos, los aislados y los grupos del bosque DFS. La tabla indica el padre de cada nodo, su tiempo de descubrimiento (`d`) y su tiempo de finalización (`f`). La columna `d/f` reúne ambos tiempos. Por ejemplo, `1/10` indica que el nodo se descubrió en el instante 1 y se terminó de explorar en el 10. El destino queda deshabilitado.
4. Selecciona **Kruskal** y pulsa **Ejecutar**. Origen y destino quedan desactivados. Para **Prim**, selecciona también el nodo inicial. Ambos usan las aristas activas como enlaces no dirigidos y resaltan en morado las elegidas. Con los archivos iniciales, el costo mínimo es `42.5`.
5. Usa la rueda o los botones **−** y **+** para cambiar el zoom. Arrastra un nodo para moverlo o el fondo para desplazar la vista. Al pasar el cursor sobre un nodo o una arista aparecen sus datos. Las conexiones inactivas tienen trazo discontinuo.
6. **Limpiar resultados** conserva la red y su posición. **Reiniciar vista** recupera posiciones y zoom, y mantiene el último resultado. Cambiar una selección de algoritmo o nodo descarta los resultados anteriores.
7. En **Ejecución paso a paso**, usa **Siguiente**, **Anterior** o **Reproducir** para seguir las decisiones en el grafo. **Ver resultado** muestra la selección final. Consulta las otras pestañas para ver la matriz, la lista de adyacencia y las métricas.

### Cola de BFS

En **Ejecución paso a paso**, **Cola antes** muestra los nodos pendientes al comenzar cada paso. **Sale** identifica el nodo que se procesa. **Cola después** muestra en verde cómo queda la cola tras añadir los nuevos vecinos. El primero en entrar es el primero en salir (FIFO). El frente está a la izquierda y `[]` indica una cola vacía.

Con los archivos iniciales y origen `B01`, el paso 2 empieza con `[B01]`. Sale `B01` y quedan `[C01, C02]`. En el paso 3 sale `C01` y se añade `P01` al final. La cola queda en `[C02, P01]`. Puedes usar **Anterior**, **Siguiente** o **Reproducir** para seguir los cambios.

### Pila de DFS

En **Ejecución paso a paso**, la última columna muestra la pila de llamadas después de cada evento. El nodo del extremo derecho es el tope. Con los archivos iniciales y origen `B01`, el paso 3 muestra `[B01, C01, P01]`. Al finalizar `P01`, el paso 4 vuelve a `[B01, C01]`. Detectar un ciclo mantiene la pila sin cambios. Al terminar cada componente, `[]` indica que la pila quedó vacía.

Usa **Anterior**, **Siguiente** o **Reproducir** para seguir los cambios. Si la pila es larga, coloca el cursor sobre la celda para leerla completa.

### Sumas de pesos en la matriz y la lista de adyacencia

La última columna de la matriz, **Σ salidas**, suma los pesos de cada fila. La última fila, **Σ entradas**, suma los pesos de cada columna. La esquina inferior derecha queda vacía. La lista de adyacencia muestra las mismas dos sumas junto a cada nodo.

Con los CSV iniciales, la fila de `B01` suma `10.5 + 15 = 25.5`. La columna de `P02` suma `11`. Las aristas inactivas quedan fuera del cálculo. Si hay varias conexiones con el mismo origen y destino, ambas tablas usan una sola vez el costo que muestra la matriz para ese par. Los valores se recalculan al cargar otros CSV.

### Ejemplo con rutas alternativas

Carga `ejemplos/nodos_expansion.csv` en **Nodos** y `ejemplos/aristas_expansion.csv` en **Aristas**. Ejecuta Kruskal y después Prim desde `B01`. Los dos seleccionan cuatro conexiones por un costo de `10`. Kruskal descarta tres aristas que cerrarían ciclos. Prim mejora las conexiones candidatas conforme agrega nodos. La [guía de la Persona 3](INTEGRACION_PERSONA3.md) explica los pasos y el código.

### Demostración con los casos de borde

Selecciona `nodos_borde.csv` junto con `aristas_borde.csv` y pulsa **Cargar datos**. Deben quedar cinco nodos y dos aristas. El cargador original avisa en consola de un destino inexistente y un costo inválido. Con DFS desde `B01`, `P01` aparece aislado y se obtienen tres grupos de recorrido. Con BFS desde `B01` hasta `P01` no existe una ruta. Kruskal y Prim muestran un bosque con tres componentes y costo total `13`.

## Cómo se integra el código del equipo

El `pom.xml` propio incorpora `../OptimizadorLogisticoEDAII/src` como raíz de compilación de solo lectura. Maven compila el modelo y el cargador directamente desde los archivos fuente. Los resultados se escriben en `persona4-ui/target/`. No se utiliza `OptimizadorLogisticoEDAII/out/`, donde la versión de `Grafo.class` carece de `getVecinosActivos()`.

| Variante | Cuándo se usa | Salida |
|---|---|---|
| Equipo | Los perfiles `equipo` y `expansion` detectan `RecorridoDFS.java` y `ResultadoMST.java`. Se habilitan BFS, DFS, Kruskal y Prim. | `target/equipo/` |
| Solo recorridos locales | Está presente el paquete de recorridos y falta el de expansión. | `target/recorridos-locales/` |
| Recorridos | El proyecto local carece de esos fuentes y existe la revisión auditada de la Persona 2 en la base local de Git. | `target/recorridos/` |
| Base | No hay fuentes ni revisión disponible, o se solicita `-SoloBase`. La carga, el dibujo y las tablas siguen disponibles. | `target/base/` |

En la rama `master` auditada, el lanzador consulta la revisión `6c1fa6e73b84e4dcef968acb0a74890977061bcb` de `origin/feat/algorithms`. Utiliza `git cat-file` y `git archive` para obtener las cinco fuentes de producción en un ZIP temporal de compilación dentro de `target/`. El compilador lee el ZIP directamente con `--source-path`. Se conserva una única implementación de los algoritmos, la del equipo. El lanzador no cambia de rama, no modifica el índice y no se conecta a Git por red. Una copia sin el historial de Git necesita el paquete de la Persona 2 en el proyecto para habilitar BFS y DFS.

El perfil base también puede iniciarse expresamente con

```powershell
.\persona4-ui\iniciar.ps1 -SoloBase -SinConexion
```

Si prefieres usar Maven directamente desde `persona4-ui/`, con un `JAVA_HOME` válido, `mvn test` y `mvn javafx:run` usan la variante local que corresponda. Para usar la revisión de Git desde Maven primero prepara el ZIP con el lanzador y luego añade `-Precorridos`. El lanzador automatiza estos pasos.

## Arquitectura MVC y responsabilidades

La vista envía acciones al controlador. Este valida las selecciones mediante los servicios y crea una tarea JavaFX para la lectura o la ejecución. Una vez terminada, el hilo gráfico actualiza el estado, los resaltados y las tablas. El modelo original conserva sus datos y la interfaz mantiene por separado las posiciones, los colores y el zoom.

| Archivo o clase | Función |
|---|---|
| `AplicacionUI` | Arranca JavaFX, carga el FXML y adapta el tamaño de la ventana a la pantalla. |
| `vista-principal.fxml` y `estilos.css` | Definen la distribución adaptable, las cuatro pestañas, la paleta oscura y los estilos de los controles. |
| `ControladorPrincipal` | Coordina archivos, selectores, botones, tareas de fondo, mensajes y resultados. |
| `Algoritmo` | Identifica las cuatro opciones del selector. |
| `EstadoInterfaz` | Mantiene el grafo y el último resultado. Al cargar otra red descarta el recorrido anterior. |
| `ResultadoVisual` | Conserva los datos que la vista presenta, incluidas las filas del historial. |
| `Metricas` | Registra el tiempo, la variación de memoria, los tamaños de la red y la suma de pesos del recorrido. |
| `ValidadorEntradas` | Comprueba rutas de archivos, disponibilidad del algoritmo y selección de nodos. |
| `ServicioCarga` | Detecta encabezados intercambiados y delega la lectura y construcción del grafo a `io.CargadorCSV`. |
| `ServicioAlgoritmos` | Registra los adaptadores que se pudieron compilar, valida la ejecución y la delega al correspondiente. |
| `MedidorRendimiento` | Ejecuta una operación una sola vez y devuelve su resultado original junto a las métricas. |
| `AdaptadorResultados` | Define el contrato de integración entre los algoritmos del equipo y la presentación. |
| `AdaptadorRecorridos` | Está en `src/recorridos/java`. Convierte los resultados reales de BFS y DFS en datos de la vista. |
| `AdaptadorExpansion` y `BosqueVisual` | Convierten el resultado de Kruskal o Prim en aristas, costos, conectividad, componentes y pasos para la vista. |
| `ReproductorPasos` y `ResaltadoGrafo` | Sincronizan el reproductor, la fila seleccionada y las aristas del grafo. |
| `LienzoGrafo` | Distribuye los nodos, gestiona el arrastre, el zoom y los resaltados. |
| `NodoVisual` | Dibuja el identificador y marca el origen, el destino y los nodos del recorrido. |
| `AristaVisual` | Actualiza la flecha y el costo según las posiciones de los extremos. Distingue inactivas, paralelas y bucles. |
| `TablasAdyacencia` | Suma los pesos de cada fila y columna de la matriz, muestra esos totales en la lista de adyacencia y presenta el historial. |
| `PanelResultados` | Presenta las rutas, el análisis DFS, el árbol o bosque mínimo, los mensajes y las métricas. |
| `Icono` | Dibuja los iconos de los controles con trazos vectoriales de JavaFX. |

El grafo de la Persona 1 se entrega a `algorithms.AdaptadorGrafo`. Para BFS, la interfaz usa `reconstruirRuta(destino)`, `distanciasSaltos()` y los padres originales. En DFS se ordenan los identificadores por el tiempo de descubrimiento entregado. Cada fila del historial proviene de un paso registrado por el algoritmo. No se captura la consola, no se simulan resultados y no se repiten los recorridos para dibujarlos.

### Medición

`MedidorRendimiento` registra `System.nanoTime()` inmediatamente antes y después de `ejecutar()`. Lee el uso aproximado de memoria de la JVM mediante `Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()` y presenta la diferencia en KiB. La variación puede ser cero o negativa por el recolector de basura u otras tareas de la JVM. Se excluyen la carga, la reconstrucción posterior de la ruta, el conteo de aristas, las conversiones, las tablas y el dibujo. La cantidad de aristas incluye las inactivas.

La tarjeta **Suma de pesos** de **Métricas de rendimiento** usa el campo `costoDistancia` de las aristas activas. Para BFS y DFS la suma se calcula después de medir el algoritmo.

- **BFS** suma las aristas de la ruta encontrada. Con los CSV de ejemplo, la ruta `B01 → C02 → P02` suma `15 + 11 = 26`. Si el origen y el destino coinciden, muestra `0`. Si el destino es inalcanzable, muestra **Sin ruta**.
- **DFS** suma una vez cada arista que descubre un nodo en todos los grupos del recorrido. Con los mismos CSV y origen `B01`, suma `10.5 + 6 + 15 + 11 = 42.5`. La conexión inactiva de peso `4.5` queda fuera del total.
- **Kruskal y Prim** devuelven el costo del árbol o bosque como parte de su ejecución. Las métricas reutilizan ese total. En la tabla de pasos se ve cuándo aumenta el costo acumulado.

Cuando hay varias aristas activas de distinto peso para un mismo paso, BFS y DFS solo indican los nodos que conectan. En ese caso la tarjeta muestra **Indeterminado**.

## Pruebas automatizadas

| Pruebas | Cobertura |
|---|---|
| `ValidadorEntradasTest` | Archivos inválidos, selección, grafo vacío, origen, destino y opciones deshabilitadas. |
| `ServicioCargaTest` | CSV normales y de borde, datos descartados, encabezados, matriz y lista reales. |
| `MedidorRendimientoTest` | Una sola invocación, conservación del resultado, conteos y propagación de errores. |
| `VistaPrincipalTest` | Carga real de FXML, controles, tablas, arrastre, zoom, reinicio, suma de pesos, ruta ausente y limpieza de resultados. |
| `EstadoInterfazTest` | Reinicio y recarga del estado después de un BFS real. Requiere recorridos. |
| `IntegracionAlgoritmosTest` | BFS, DFS, pasos, padres, tiempos, suma de pesos, ciclos, aristas paralelas, dirección, rutas de cero saltos e inexistentes y desconexión. Requiere recorridos. |
| `AdaptadorExpansionTest` | Aristas seleccionadas, costo total y pasos de Kruskal y Prim con las clases de expansión disponibles. |
| `AlgoritmosExpansionTest` | Union-Find, nodos aislados, empates, costo cero, decimales y diferentes inicios de Prim. |

Los informes de JUnit quedan en `target/<variante>/surefire-reports/`. Las pruebas de la escena utilizan datos reales del proyecto y no manipulan el escritorio. Con los archivos locales del equipo y el JDK configurado, este comando guarda las capturas en `target/equipo/` al ejecutarlo desde el módulo.

```powershell
mvn -o "-Dtest=VistaPrincipalTest" "-Dcapturas=true" test
```

## Pendientes y limitaciones

- El visor de `-SoloBase` deshabilita la ejecución de algoritmos. Inicia el módulo sin esa opción para trabajar con el código local del equipo.
- La matriz original representa con cero tanto la ausencia de arista activa como un costo cero. Consulta la lista de adyacencia para distinguirlos. Los errores por fila solo se informan en la consola del cargador y el conteo superior refleja los registros aceptados.
- `componentes()` entrega grupos del bosque DFS. En un grafo dirigido estos dependen del orden de exploración. `conexoDesdeOrigen()` indica si se llega a todos los nodos partiendo del origen elegido.
- Si hay varias aristas activas con los mismos extremos, los padres del recorrido identifican únicamente los nodos. La interfaz evita atribuir la selección a una arista concreta en ese caso.
- En redes densas pueden superponerse etiquetas. Usa el zoom y el arrastre para separarlas. El modelo original construye una matriz cuadrada en memoria.
- Con JDK 24 y JavaFX 21 pueden aparecer avisos de acceso nativo o de `sun.misc.Unsafe`. JUnit también puede advertir que JavaFX se cargó desde el classpath. En el equipo de desarrollo estos avisos permitieron completar el arranque y las pruebas.
