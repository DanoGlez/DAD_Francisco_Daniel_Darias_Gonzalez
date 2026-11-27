package loginfx;

import java.io.IOException;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Componente JavaFX de inicio de sesión contra una base de datos MySQL.
 *
 * <p>Es la clase principal del paquete y la única que necesita usar la
 * aplicación que integra el componente. Muestra la ventana de login (con
 * acceso a registro de usuarios y a configuración de la base de datos) y
 * publica el resultado de la validación mediante {@link #isValidado()} y
 * {@link #validadoProperty()}.</p>
 *
 * <p>Los parámetros de acceso a la base de datos se leen del archivo
 * {@value MySQL#ARCHIVO_CONFIG} del directorio de trabajo. Si no existe, se
 * abre automáticamente la ventana de configuración, por lo que el componente
 * puede usarse con cualquier servidor MySQL sin modificar el código.</p>
 *
 * <p>Ejemplo de uso desde el método {@code start} de una aplicación JavaFX:</p>
 * <pre>{@code
 * Login login = new Login();
 * login.mostrar();
 * Login.validadoProperty().addListener((obs, antes, ahora) -> {
 *     if (ahora) {
 *         login.cerrar();
 *         // abrir la aplicación principal
 *     }
 * });
 * }</pre>
 *
 * <p>Debe usarse desde el hilo de JavaFX (JavaFX Application Thread).</p>
 */
public class Login {

    /** Estado de validación, escribible solo dentro del paquete. */
    private static final ReadOnlyBooleanWrapper validado = new ReadOnlyBooleanWrapper(false);

    /** Nombre del último usuario validado, o {@code null}. */
    private static String usuarioValidado = null;

    /** Ventana del login; se crea en {@link #mostrar()}. */
    private Stage ventana;

    /**
     * Crea el componente. No muestra ninguna ventana hasta llamar a
     * {@link #mostrar()}.
     */
    public Login() {
    }

    /**
     * Carga la configuración de la base de datos y muestra la ventana de login.
     * Si no hay configuración válida, abre antes la ventana de configuración.
     * Reinicia el estado de validación a {@code false}.
     *
     * @throws IOException si no se puede cargar la interfaz (archivo FXML)
     */
    public void mostrar() throws IOException {
        marcarValidado(null);
        MySQL.bd = MySQL.cargarDesdeArchivo();

        Parent root = FXMLLoader.load(Login.class.getResource("Login.fxml"));
        ventana = new Stage();
        ventana.setTitle("LOGINFX");
        ventana.setScene(new Scene(root));
        ventana.setResizable(false);
        ventana.show();

        if (MySQL.bd == null) {
            LoginController.abrirConfiguracion(ventana);
        }
    }

    /** Cierra la ventana de login si está abierta. */
    public void cerrar() {
        if (ventana != null) {
            ventana.close();
        }
    }

    /**
     * Devuelve la ventana del login.
     *
     * @return la ventana, o {@code null} si aún no se ha llamado a {@link #mostrar()}
     */
    public Stage getVentana() {
        return ventana;
    }

    /**
     * Indica si el usuario se ha validado correctamente.
     *
     * @return {@code true} si el último intento de login fue correcto
     */
    public static boolean isValidado() {
        return validado.get();
    }

    /**
     * Propiedad de solo lectura con el estado de validación. Permite añadir un
     * listener para reaccionar en cuanto el usuario inicia sesión.
     *
     * @return propiedad observable del estado de validación
     */
    public static ReadOnlyBooleanProperty validadoProperty() {
        return validado.getReadOnlyProperty();
    }

    /**
     * Devuelve el nombre del usuario validado.
     *
     * @return nombre del usuario, o {@code null} si no hay ninguno validado
     */
    public static String getUsuarioValidado() {
        return usuarioValidado;
    }

    /**
     * Actualiza el estado de validación. Uso interno del paquete.
     *
     * @param usuario usuario validado, o {@code null} para marcar como no validado
     */
    static void marcarValidado(String usuario) {
        usuarioValidado = usuario;
        validado.set(usuario != null);
    }
}
