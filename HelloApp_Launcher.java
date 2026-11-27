/*
EJEMPLO DE INTEGRACIÓN DEL COMPONENTE loginfx EN UNA APLICACIÓN (helloapp, incluida en hello.jar)
MEDIANTE UN LAUNCHER: se muestra el login y, cuando el usuario se valida, se abre la aplicación.

EJECUCIÓN (desde la carpeta del repositorio; en Windows usar ; en lugar de :):
java --module-path RUTA_JAVAFX/lib --add-modules javafx.controls,javafx.fxml --enable-native-access=javafx.graphics -cp loginfx.jar:hello.jar HelloApp_Launcher.java

COMPILACIÓN (opcional):
javac --module-path RUTA_JAVAFX/lib --add-modules javafx.controls,javafx.fxml -cp loginfx.jar:hello.jar HelloApp_Launcher.java

IMPORTANTE: HelloApp_Launcher.java, loginfx.jar, hello.jar y la carpeta lib deben estar en el mismo directorio;
en caso contrario, modificar el class-path.

Para integrar el componente en tu aplicación, sustituye HelloApp por tu clase principal adaptada
(sin extends Application ni main, como helloapp.HelloApp).
*/

import loginfx.Login;      // componente de login
import helloapp.HelloApp;  // aplicación que se abre tras el login

import javafx.application.Application;
import javafx.stage.Stage;

public class HelloApp_Launcher extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        Login login = new Login();

        // Se ejecuta cuando cambia el estado de validación del usuario
        Login.validadoProperty().addListener((obs, antes, validado) -> {
            if (validado) {
                try {
                    new HelloApp().hello_app();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                login.cerrar();
            }
        });

        login.mostrar();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
