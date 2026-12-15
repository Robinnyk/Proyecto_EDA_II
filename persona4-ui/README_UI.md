# Optimizador logístico · Persona 4

Interfaz de escritorio para el proyecto de Estructuras de Datos y Algoritmos II de la EPN. El módulo se ejecuta de forma independiente en `persona4-ui/` y lee las fuentes y los datos de su carpeta hermana `OptimizadorLogisticoEDAII/`.

## Inicio rápido en Windows

Abre PowerShell en la raíz `PROYECTO-GIT` y ejecuta

```powershell
.\persona4-ui\iniciar.ps1 -SinConexion
```

Para ejecutar las pruebas, cierra la ventana y usa

```powershell
.\persona4-ui\iniciar.ps1 -Pruebas -SinConexion
```

En este equipo ya están disponibles todas las dependencias en la caché local de Maven. En una computadora nueva, instala un JDK 17 o posterior y Maven 3.9, configura `JAVA_HOME` con la carpeta del JDK y omite `-SinConexion` en la primera ejecución para que Maven descargue los componentes necesarios. La vista y sus pruebas requieren una sesión gráfica.

El lanzador localiza el JDK 24 instalado si el `JAVA_HOME` actual es inválido y recupera el valor anterior al salir. No requiere cambios permanentes de configuración. Verificado con JDK 24.0.1, compilación compatible con Java 17, Maven 3.9.12, JavaFX 21.0.6 y JUnit Jupiter 5.11.4.

## Guía de uso

1. Al iniciar, se cargan `data/nodos.csv` y `data/aristas.csv` del proyecto original si existen. Los dos botones de archivo permiten sustituirlos. Presiona **Cargar datos** después de seleccionar la pareja. El indicador muestra las cantidades aceptadas por el cargador.
2. Selecciona **BFS**, el origen y el destino. Con la red normal, de `B01` a `P02` se obtiene `B01 → C02 → P02` en dos saltos. Si eliges `C01` y `C02`, la interfaz indica que no hay ruta activa. El origen y el destino pueden coincidir para una ruta de cero saltos.
3. Selecciona **DFS** y el origen. Se muestran el orden de visita, la alcanzabilidad desde ese origen, los ciclos dirigidos, los aislados, los grupos del bosque DFS, los padres y los tiempos de descubrimiento y finalización. El destino queda deshabilitado.
4. Usa la rueda o los botones **−** y **+** para cambiar el zoom. Arrastra un nodo para moverlo o el fondo para desplazar la vista. Al pasar el cursor sobre un nodo o una arista aparecen sus datos. Las conexiones inactivas tienen trazo discontinuo.
5. **Limpiar resultados** conserva la red y su posición. **Reiniciar vista** recupera posiciones y zoom, y mantiene el último recorrido. Cambiar una selección de algoritmo o nodo descarta los resultados anteriores.
6. Consulta la matriz, las conexiones salientes, la ejecución paso a paso y las métricas en las pestañas inferiores. Arrastra la separación horizontal para dar más espacio a la tabla o al grafo. Las celdas largas ofrecen el contenido completo al colocar el cursor encima.

### Demostración con los casos de borde

Selecciona `nodos_borde.csv` junto con `aristas_borde.csv` y pulsa **Cargar datos**. Deben quedar cinco nodos y dos aristas. El cargador original avisa en consola de un destino inexistente y un costo inválido. Con DFS desde `B01`, `P01` aparece aislado y se obtienen tres grupos de recorrido. Con BFS desde `B01` hasta `P01` no existe una ruta.

## Cómo se integra el código del equipo

El `pom.xml` propio incorpora `../OptimizadorLogisticoEDAII/src` como raíz de compilación de solo lectura. Maven compila el modelo y el cargador directamente desde los archivos fuente. Los resultados se escriben en `persona4-ui/target/`. No se utiliza `OptimizadorLogisticoEDAII/out/`, donde la versión de `Grafo.class` carece de `getVecinosActivos()`.

| Variante | Cuándo se usa | Salida |
|---|---|---|
| Equipo | El paquete de recorridos ya está integrado en el proyecto local. Maven detecta `src/algorithms/RecorridoDFS.java` y espera el conjunto completo de clases de la Persona 2. | `target/equipo/` |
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
| `Metricas` | Registra el tiempo, la variación de memoria y los tamaños de la red. |
| `ValidadorEntradas` | Comprueba rutas de archivos, disponibilidad del algoritmo y selección de nodos. |
| `ServicioCarga` | Detecta encabezados intercambiados y delega la lectura y construcción del grafo a `io.CargadorCSV`. |
| `ServicioAlgoritmos` | Registra los adaptadores que se pudieron compilar, valida la ejecución y la delega al correspondiente. |
| `MedidorRendimiento` | Ejecuta una operación una sola vez y devuelve su resultado original junto a las métricas. |
| `AdaptadorResultados` | Define el contrato de integración entre los algoritmos del equipo y la presentación. |
| `AdaptadorRecorridos` | Está en `src/recorridos/java`. Convierte los resultados reales de BFS y DFS en datos de la vista. |
| `LienzoGrafo` | Distribuye los nodos por tipo logístico o en cuadrícula, gestiona el arrastre, el zoom y los resaltados. |
| `NodoVisual` | Dibuja el identificador y marca el origen, el destino y los nodos del recorrido. |
| `AristaVisual` | Actualiza la flecha y el costo según las posiciones de los extremos. Distingue inactivas, paralelas y bucles. |
| `TablasAdyacencia` | Consulta la matriz por índice y la lista por identificador. Genera las columnas para cada historial. |
| `PanelResultados` | Presenta las rutas, el análisis DFS, los mensajes y las métricas. |
| `Icono` | Dibuja los iconos de los controles con trazos vectoriales de JavaFX. |

El grafo de la Persona 1 se entrega a `algorithms.AdaptadorGrafo`. Para BFS, la interfaz usa `reconstruirRuta(destino)`, `distanciasSaltos()` y los padres originales. En DFS se ordenan los identificadores por el tiempo de descubrimiento entregado. Cada fila del historial proviene de un paso registrado por el algoritmo. No se captura la consola, no se simulan resultados y no se repiten los recorridos para dibujarlos.

### Medición

`MedidorRendimiento` registra `System.nanoTime()` inmediatamente antes y después de `ejecutar()`. Lee el uso aproximado de memoria de la JVM mediante `Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()` y presenta la diferencia en KiB. La variación puede ser cero o negativa por el recolector de basura u otras tareas de la JVM. Se excluyen la carga, la reconstrucción posterior de la ruta, el conteo de aristas, las conversiones, las tablas y el dibujo. La cantidad de aristas incluye las inactivas.

## Pruebas automatizadas

| Pruebas | Cobertura |
|---|---|
| `ValidadorEntradasTest` | Archivos inválidos, selección, grafo vacío, origen, destino y opciones deshabilitadas. |
| `ServicioCargaTest` | CSV normales y de borde, datos descartados, encabezados, matriz y lista reales. |
| `MedidorRendimientoTest` | Una sola invocación, conservación del resultado, conteos y propagación de errores. |
| `VistaPrincipalTest` | Carga real de FXML, controles, tablas, arrastre, zoom, reinicio, ruta ausente y limpieza del historial. |
| `EstadoInterfazTest` | Reinicio y recarga del estado después de un BFS real. Requiere recorridos. |
| `IntegracionAlgoritmosTest` | BFS, DFS, pasos, padres, tiempos, aislamiento, dirección, rutas de cero saltos e inexistentes y desconexión. Requiere recorridos. |

Los informes de JUnit quedan en `target/<variante>/surefire-reports/`. La variante con recorridos ejecuta 23 pruebas y la variante base 15. Las pruebas de la escena utilizan datos reales del proyecto y no manipulan el escritorio. Para guardar capturas de esa escena en `target/recorridos/`, una vez preparado el ZIP y con el JDK configurado, ejecuta desde el módulo

```powershell
mvn -o -Precorridos "-Dtest=VistaPrincipalTest" "-Dcapturas=true" test
```

## Pendientes y limitaciones

- **Kruskal y Prim** permanecen visibles con la ejecución deshabilitada. La Persona 3 debe entregar las clases, aristas seleccionadas, costo, conectividad e historial, y definir el tratamiento de conexiones dirigidas y grafos desconectados. Para integrarlos habrá que implementar `AdaptadorResultados`, registrarlo en `ServicioAlgoritmos` y ampliar `ResultadoVisual`, el panel, los resaltados y las pruebas con los datos reales.
- La matriz original representa con cero tanto la ausencia de arista activa como un costo cero. Consulta la lista de adyacencia para distinguirlos. Los errores por fila solo se informan en la consola del cargador y el conteo superior refleja los registros aceptados.
- `componentes()` entrega grupos del bosque DFS. En un grafo dirigido estos dependen del orden de exploración. `conexoDesdeOrigen()` indica si se llega a todos los nodos partiendo del origen elegido.
- Si hay varias aristas activas con los mismos extremos, los padres del recorrido identifican únicamente los nodos. La interfaz evita atribuir la selección a una arista concreta en ese caso.
- En redes densas pueden superponerse etiquetas. Usa el zoom y el arrastre para separarlas. El modelo original construye una matriz cuadrada en memoria.
- Con JDK 24 y JavaFX 21 pueden aparecer avisos de acceso nativo o de `sun.misc.Unsafe`. JUnit también puede advertir que JavaFX se cargó desde el classpath. En el equipo de desarrollo estos avisos permitieron completar el arranque y las pruebas.
