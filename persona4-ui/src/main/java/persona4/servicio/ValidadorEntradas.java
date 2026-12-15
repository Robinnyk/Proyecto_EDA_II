package persona4.servicio;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import model.Grafo;
import persona4.modelo.Algoritmo;

/** Reglas de selección de archivos y nodos compartidas por los controles de la interfaz. */
public final class ValidadorEntradas {
    public void validarArchivos(Path nodos, Path aristas) {
        validarArchivo(nodos, "nodos");
        validarArchivo(aristas, "aristas");
        try {
            // También detecta dos rutas distintas que apuntan al mismo archivo.
            if (Files.isSameFile(nodos, aristas)) {
                throw new IllegalArgumentException("Selecciona archivos distintos para nodos y aristas.");
            }
        } catch (IOException error) {
            throw new IllegalArgumentException("No se pudieron verificar los archivos seleccionados.", error);
        }
    }

    private void validarArchivo(Path archivo, String tipo) {
        if (archivo == null) {
            throw new IllegalArgumentException("Selecciona el archivo de " + tipo + ".");
        }
        if (!Files.isRegularFile(archivo) || !Files.isReadable(archivo)) {
            throw new IllegalArgumentException("No se puede leer el archivo de " + tipo + ".");
        }
        if (!archivo.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".csv")) {
            throw new IllegalArgumentException("El archivo de " + tipo + " debe tener extensión .csv.");
        }
    }

    public void validarEjecucion(Grafo grafo, Algoritmo algoritmo, boolean disponible,
                                 String origen, String destino) {
        if (grafo == null || grafo.getNodos().isEmpty()) {
            throw new IllegalArgumentException("Carga un grafo con al menos un nodo.");
        }
        if (algoritmo == null) {
            throw new IllegalArgumentException("Selecciona un algoritmo.");
        }
        if (!disponible) {
            throw new IllegalArgumentException(algoritmo + " no está disponible en esta versión.");
        }
        if (algoritmo != Algoritmo.KRUSKAL) {
            validarNodo(grafo, origen, "origen");
        }
        if (algoritmo == Algoritmo.BFS) {
            // Se puede consultar la ruta hasta el propio origen (cero saltos).
            validarNodo(grafo, destino, "destino");
        }
    }

    private void validarNodo(Grafo grafo, String id, String tipo) {
        if (id == null || id.isBlank() || grafo.getNodo(id) == null) {
            throw new IllegalArgumentException("Selecciona un nodo de " + tipo + " del grafo cargado.");
        }
    }
}
