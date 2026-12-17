package persona4.servicio;

import io.CargadorCSV;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;
import model.Grafo;

/** Comprueba la selección y delega al cargador del equipo toda la construcción del grafo. */
public final class ServicioCarga {
    private final ValidadorEntradas validador = new ValidadorEntradas();
    private final CargadorCSV cargador = new CargadorCSV();

    public Grafo cargar(Path nodos, Path aristas) throws IOException {
        validador.validarArchivos(nodos, aristas);
        descartarEncabezadoIncorrecto(nodos, "origen,destino,", "aristas");
        descartarEncabezadoIncorrecto(aristas, "id_nodo,nombre,", "nodos");
        return cargador.cargarGrafo(nodos.toString(), aristas.toString());
    }

    // El cargador acepta CSV sin encabezado. Solo se rechaza el encabezado del otro tipo de archivo.
    private void descartarEncabezadoIncorrecto(Path archivo, String prefijo, String otroTipo)
            throws IOException {
        try (BufferedReader lector = new BufferedReader(new FileReader(archivo.toFile()))) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                if (linea.isBlank()) {
                    continue;
                }
                String encabezado = linea.trim().replace("\uFEFF", "").replace(" ", "")
                        .toLowerCase(Locale.ROOT);
                if (encabezado.startsWith(prefijo)) {
                    String campo = otroTipo.equals("aristas") ? "Aristas" : "Nodos";
                    throw new IllegalArgumentException("Selecciona " + archivo.getFileName()
                            + " en el botón «" + campo + "». Usa el primer botón para nodos y el segundo para aristas.");
                }
                break;
            }
        }
    }
}
