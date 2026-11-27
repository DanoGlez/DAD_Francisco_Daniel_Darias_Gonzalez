package loginfx;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Controlador de la ventana de login ({@code Login.fxml}).
 *
 * <p>Valida las credenciales contra la base de datos y, si son correctas,
 * actualiza el estado de {@link Login}. Desde esta ventana también se abren
 * las de registro y configuración de la base de datos.</p>
 */
public class LoginController implements Initializable {

    @FXML
    private TextField tf1;

    @FXML
    private PasswordField pf1;

    /** Botón "Acceder". */
    @FXML
    private Button button1;

    /** Botón "Registrarse". */
    @FXML
    private Button button2;

    /** Botón "Configurar BD". */
    @FXML
    private Button button3;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        button1.setOnAction(e -> acceder());
        button2.setOnAction(e -> abrirRegistro());
        button3.setOnAction(e -> abrirConfiguracion(ventana()));
    }

    private Stage ventana() {
        return (Stage) button1.getScene().getWindow();
    }

    private void acceder() {
        if (MySQL.bd == null) {
            mostrarDialogo("Sin base de datos",
                    "Primero tienes que configurar la base de datos.",
                    Alert.AlertType.WARNING);
            return;
        }

        String usuario = tf1.getText().trim();
        String contrasena = pf1.getText();

        if (usuario.isEmpty() || contrasena.isEmpty()) {
            mostrarDialogo("Campos vacíos",
                    "Introduce el usuario y la contraseña.",
                    Alert.AlertType.WARNING);
            return;
        }

        try {
            if (MySQL.bd.comprobarLogin(usuario, contrasena)) {
                mostrarDialogo("Login correcto",
                        "Bienvenido, " + usuario + ".",
                        Alert.AlertType.INFORMATION);
                // Se marca después del diálogo para que la aplicación que
                // escucha el cambio pueda cerrar la ventana sin conflictos.
                Login.marcarValidado(usuario);
            } else {
                Login.marcarValidado(null);
                mostrarDialogo("Error de acceso",
                        "El nombre de usuario y/o la contraseña son incorrectos.",
                        Alert.AlertType.ERROR);
            }
        } catch (SQLException ex) {
            mostrarDialogo("Error de conexión",
                    "No se ha podido conectar con la base de datos.",
                    Alert.AlertType.ERROR);
        }
    }

    private void abrirRegistro() {
        if (MySQL.bd == null) {
            mostrarDialogo("Sin base de datos",
                    "Primero tienes que configurar la base de datos.",
                    Alert.AlertType.WARNING);
            return;
        }
        abrirModal(ventana(), "Registro.fxml", "Nuevo registro", 600, 400);
    }

    /**
     * Abre la ventana de configuración de la base de datos de forma modal,
     * ocultando la ventana de login mientras está abierta.
     *
     * @param ventanaLogin ventana de login propietaria
     */
    static void abrirConfiguracion(Stage ventanaLogin) {
        abrirModal(ventanaLogin, "ConfigBD.fxml", "Configurar base de datos", 600, 680);
    }

    private static void abrirModal(Stage propietaria, String fxml, String titulo,
                                   double ancho, double alto) {
        try {
            Parent root = FXMLLoader.load(LoginController.class.getResource(fxml));
            Stage modal = new Stage();
            modal.setTitle(titulo);
            modal.setScene(new Scene(root, ancho, alto));
            modal.setResizable(false);
            modal.initOwner(propietaria);
            modal.initModality(Modality.WINDOW_MODAL);

            propietaria.hide();
            modal.showAndWait();
            propietaria.show();
        } catch (IOException ex) {
            Alert alerta = new Alert(Alert.AlertType.ERROR,
                    "No se ha podido abrir " + fxml + ".");
            alerta.setHeaderText(null);
            alerta.showAndWait();
        }
    }

    private void mostrarDialogo(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        Stage ventana = ventana();
        Parent contenido = ventana.getScene().getRoot();

        alerta.initOwner(ventana);
        alerta.initModality(Modality.WINDOW_MODAL);

        contenido.setOpacity(0.5);
        alerta.showAndWait();
        contenido.setOpacity(1.0);
    }
}
