# Persona 3 · Kruskal y Prim

Kruskal y Prim buscan la forma de conectar todos los nodos de la red con el menor costo total posible. Cuando la red está desconectada, cada grupo obtiene su propio árbol mínimo. El conjunto de esos árboles se llama **bosque de expansión mínima**. Un nodo aislado cuenta como una componente de costo cero.

## Probar los dos algoritmos

En la terminal de PowerShell de VS Code, desde la raíz del repositorio, ejecuta el lanzador.

```powershell
.\persona4-ui\iniciar.ps1 -SinConexion
```

1. En **Nodos** elige [nodos_expansion.csv](ejemplos/nodos_expansion.csv). En **Aristas** elige [aristas_expansion.csv](ejemplos/aristas_expansion.csv). Pulsa **Cargar datos**.
2. Selecciona **Kruskal** y pulsa **Ejecutar**. Este algoritmo trabaja sobre toda la red, por lo que los dos selectores de nodos quedan deshabilitados.
3. Abre **Ejecución paso a paso**. Avanza con **Siguiente** o usa **Reproducir**. Las aristas elegidas se pintan de morado. El borde blanco de la etiqueta de costo identifica la arista del paso actual.
4. Selecciona **Prim**, elige `B01` como origen y vuelve a ejecutar. Compara el orden de selección y el costo acumulado. **Ver resultado** recupera el árbol completo.
5. En **Métricas de rendimiento**, comprueba que **Suma de pesos** coincida con el **Costo total** del panel derecho.

### Qué ocurre en el ejemplo

El ejemplo tiene cinco nodos y siete conexiones activas. La conexión `B01 — P02` de peso `0.5` está inactiva. Los dos algoritmos la omiten.

| Elección | Kruskal | Acumulado | Prim desde B01 | Acumulado |
|---|---|---:|---|---:|
| 1 | P01 — P02 (1) | 1 | B01 — C02 (4) | 4 |
| 2 | C01 — C02 (2) | 3 | C02 — C01 (2) | 6 |
| 3 | C01 — P01 (3) | 6 | C01 — P01 (3) | 9 |
| 4 | B01 — C02 (4) | **10** | P01 — P02 (1) | **10** |

Kruskal descarta las conexiones de pesos 7, 8 y 9 porque sus extremos ya están conectados. En Prim, al empezar en `B01` hay una conexión a `C01` de costo 9. Después de llegar a `C02` aparece una conexión a `C01` de costo 2. Prim sustituye la candidata anterior y suma solo la elegida.

### Resultados para comprobar en clase

| Archivos de entrada | Componentes | Aristas elegidas | Costo mínimo |
|---|---:|---:|---:|
| `data/nodos.csv` y `data/aristas.csv` | 1 | 4 | 42.5 |
| `data/nodos_borde.csv` y `data/aristas_borde.csv` | 3 | 2 | 13 |
| `ejemplos/nodos_expansion.csv` y `ejemplos/aristas_expansion.csv` | 1 | 4 | 10 |

La carpeta `data` pertenece a `OptimizadorLogisticoEDAII`. En los archivos de borde, el cargador descarta dos filas inválidas y queda aislado `P01`. Para cualquier bosque válido, el número de aristas elegidas es igual al de nodos menos el de componentes. Cuando hay costos empatados pueden existir distintos árboles con el mismo costo mínimo.

## Cómo se implementaron

El código de la Persona 3 está en [src/algorithms](../OptimizadorLogisticoEDAII/src/algorithms). Las dos implementaciones conservan las aristas originales. Consideran cada conexión activa en ambos sentidos y omiten los lazos. Así, BFS y DFS siguen respetando las direcciones del archivo. El peso es `costo_distancia`. La capacidad máxima se conserva como dato del enlace.

- [Kruskal.java](../OptimizadorLogisticoEDAII/src/algorithms/Kruskal.java) copia las aristas candidatas a un arreglo y las ordena por mezcla. Divide el arreglo en mitades, ordena cada una y combina ambas de menor a mayor. Para cada conexión, pregunta a Union-Find si une dos grupos distintos. Si los une, acepta la arista. Si ya pertenecen al mismo grupo, registra el ciclo.
- [UnionFind.java](../OptimizadorLogisticoEDAII/src/algorithms/UnionFind.java) mantiene dos arreglos, `padre` y `rango`. El método `find` encuentra el representante de cada grupo y acorta el camino hasta él. El método `union` une raíces distintas por rango y reduce el contador de componentes una vez por unión exitosa.
- [Prim.java](../OptimizadorLogisticoEDAII/src/algorithms/Prim.java) construye listas enlazadas propias para consultar los vecinos en ambos sentidos. Usa un arreglo de nodos visitados y otro con la mejor arista para cada nodo pendiente. Busca el menor costo con un ciclo. Si no puede ampliar el árbol, inicia otro con el primer nodo pendiente.
- [Grafo.java](../OptimizadorLogisticoEDAII/src/model/Grafo.java) expone `getIndice(id)` para consultar la posición que ya corresponde a cada nodo. Esto permite usar los arreglos sin duplicar el índice del modelo.
- [RegistroMST.java](../OptimizadorLogisticoEDAII/src/algorithms/RegistroMST.java) guarda las aristas elegidas y los pasos en las listas de salida. Acumula el costo con `BigDecimal` y entrega el valor como `double` para mantener la interfaz de `ResultadoMST`.

El ordenamiento, la selección de aristas y la detección de ciclos están escritos en Java en el proyecto. Con `V` nodos y `E` aristas, el tiempo de Kruskal es `O(V + E log E)` y el de Prim es `O(V² + E)`. Ambos usan espacio adicional `O(V + E)`, incluido el historial. La matriz que ya tiene el grafo se conserva sin cambios.

## Contrato con la interfaz

| Llamada | Entrada | Salida |
|---|---|---|
| `new Kruskal().ejecutar(grafo)` | Grafo completo | `ResultadoMST` |
| `new Prim().ejecutarDesde(grafo, id)` | Grafo y nodo inicial existente | `ResultadoMST` |
| `new Prim().ejecutar(grafo)` | Grafo, con el primer nodo como inicio | `ResultadoMST` |

En un grafo no vacío, `ejecutarDesde` rechaza un origen inexistente. La interfaz exige un grafo con al menos un nodo. Si las clases reciben directamente un grafo vacío, devuelven cero componentes, costo cero y el paso `SIN_NODOS`.

`ResultadoMST` devuelve las aristas originales con `getAristasSeleccionadas()`, el costo con `getCostoTotal()`, la conectividad con `isConexo()`, el número de grupos con `getComponentes()` y un mensaje con `getMensajeEstado()`. Cada elemento de `getPasos()` contiene el número de paso, la acción, la arista si corresponde, el costo acumulado y el detalle. Solo `SELECCIONADA` suma una arista.

`ServicioAlgoritmos` registra `AdaptadorExpansion` cuando están disponibles las fuentes de expansión. El adaptador mide la llamada y convierte `ResultadoMST` en `BosqueVisual` dentro de `ResultadoVisual`. El panel y las tablas muestran esos datos. El reproductor usa el historial para reconstruir el resaltado sin volver a ejecutar el algoritmo.

## Pruebas

Desde la raíz del repositorio, ejecuta la suite con el siguiente comando.

```powershell
.\persona4-ui\iniciar.ps1 -Pruebas -SinConexion
```

`AlgoritmosExpansionTest` comprueba los algoritmos y Union-Find. `AdaptadorExpansionTest` valida los CSV, las aristas paralelas, los ciclos, los lazos y la integridad del grafo dirigido. `VistaPrincipalTest` verifica los controles, el costo, las métricas, los pasos y la limpieza de resultados en JavaFX. Los informes quedan en `persona4-ui/target/equipo/surefire-reports/`.
