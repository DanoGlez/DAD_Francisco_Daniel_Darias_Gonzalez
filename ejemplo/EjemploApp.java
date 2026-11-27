/*
 * Ejemplo de integración del componente loginfx en una aplicación JavaFX.
 * Muestra el login y, cuando el usuario se valida, abre la ventana principal.
 *
 * Ejecutar desde la raíz del repositorio (macOS/Linux; en Windows usar ; en vez de :):
 *
 *   java --module-path RUTA_JAVAFX/lib --add-modules javafx.controls,javafx.fxml \
 *        -cp loginfx.jar:lib/mysql-connector-j-9.7.0.jar ejemplo/EjemploApp.java
 *
 * O compilar y ejecutar:
 *
 *   javac --module-path RUTA_JAVAFX/lib --add-modules javafx.controls,javafx.fxml \
 *         -cp loginfx.jar -d ejemplo/out ejemplo/EjemploApp.java
 *   java  --module-path RUTA_JAVAFX/lib --add-modules javafx.controls,javafx.fxml \
 *         -cp ejemplo/out:loginfx.jar:lib/mysql-connector-j-9.7.0.jar EjemploApp
 */

import loginfx.Login;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class EjemploApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        Login login = new Login();

        // Cuando el usuario se valida, se cierra el login y se abre la aplicación
        Login.validadoProperty().addListener((obs, antes, ahora) -> {
            if (ahora) {
                abrirAplicacion(stage);
                login.cerrar();
            }
        });

        login.mostrar();
    }

    private void abrirAplicacion(Stage stage) {
        // También se puede consultar en cualquier momento: Login.isValidado()
        Label texto = new Label("Sesión iniciada como " + Login.getUsuarioValidado());
        StackPane raiz = new StackPane(texto);
        raiz.setAlignment(Pos.CENTER);

        stage.setTitle("Mi aplicación");
        stage.setScene(new Scene(raiz, 400, 200));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
