package persona4;

import java.io.IOException;
import java.util.Objects;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;

/** Entrada independiente. No se modifica el arranque de las pruebas del equipo. */
public final class AplicacionUI extends Application {
    @Override
    public void start(Stage ventana) throws IOException {
        Parent raiz = FXMLLoader.load(Objects.requireNonNull(
                AplicacionUI.class.getResource("vista-principal.fxml")));
        Rectangle2D pantalla = Screen.getPrimary().getVisualBounds();
        ventana.setTitle("Optimizador logístico · EDA II");
        ventana.setMinWidth(Math.min(980, pantalla.getWidth()));
        ventana.setMinHeight(Math.min(650, pantalla.getHeight()));
        ventana.setScene(new Scene(raiz, Math.min(1380, pantalla.getWidth() - 52),
                Math.min(870, pantalla.getHeight() - 76)));
        ventana.show();
        if (pantalla.getWidth() <= 1300 || pantalla.getHeight() <= 810) {
            ventana.setMaximized(true);
        }
    }

    public static void main(String[] argumentos) {
        launch(argumentos);
    }
}
