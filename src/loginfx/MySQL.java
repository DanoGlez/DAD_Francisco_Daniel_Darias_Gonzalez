package loginfx;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Acceso a la base de datos MySQL de usuarios.
 *
 * <p>Guarda los parámetros de conexión (servidor, credenciales, tabla y
 * columnas) y ofrece las operaciones de login, consulta y registro de
 * usuarios. Los parámetros se leen y guardan en un archivo de texto con
 * formato {@code clave=valor}.</p>
 */
public class MySQL {

    /** Archivo de configuración por defecto, relativo al directorio de trabajo. */
    public static final String ARCHIVO_CONFIG = "db_config.txt";

    /** Configuración activa que usan las ventanas del componente ({@code null} si no hay). */
    static MySQL bd = null;

    /** Servidor, puerto y base de datos, p. ej. {@code localhost:3306/logins}. */
    private final String ruta;
    private final String usuario;
    private final String contrasena;
    private final String tabla;
    private final String columnaUsuario;
    private final String columnaContrasena;

    /**
     * Crea una configuración de acceso.
     *
     * @param ruta              servidor, puerto y base de datos ({@code host:puerto/bd})
     * @param usuario           usuario de MySQL
     * @param contrasena        contraseña de MySQL
     * @param tabla             tabla donde están los usuarios de la aplicación
     * @param columnaUsuario    columna con el nombre de usuario
     * @param columnaContrasena columna con la contraseña
     */
    public MySQL(String ruta, String usuario, String contrasena,
                 String tabla, String columnaUsuario, String columnaContrasena) {
        this.ruta = ruta;
        this.usuario = usuario;
        this.contrasena = contrasena;
        this.tabla = tabla;
        this.columnaUsuario = columnaUsuario;
        this.columnaContrasena = columnaContrasena;
    }

    /** @return servidor, puerto y base de datos */
    public String getRuta() {
        return ruta;
    }

    /** @return usuario de MySQL */
    public String getUsuario() {
        return usuario;
    }

    /** @return contraseña de MySQL */
    public String getContrasena() {
        return contrasena;
    }

    /** @return tabla de usuarios */
    public String getTabla() {
        return tabla;
    }

    /** @return columna del nombre de usuario */
    public String getColumnaUsuario() {
        return columnaUsuario;
    }

    /** @return columna de la contraseña */
    public String getColumnaContrasena() {
        return columnaContrasena;
    }

    /**
     * Abre una conexión JDBC con el servidor.
     *
     * @return conexión abierta (el llamador debe cerrarla)
     * @throws SQLException si no se puede conectar
     */
    public Connection conectar() throws SQLException {
        return DriverManager.getConnection("jdbc:mysql://" + ruta, usuario, contrasena);
    }

    /**
     * Comprueba que se puede conectar y que existen la tabla y las columnas.
     *
     * @return {@code true} si la configuración es válida
     */
    public boolean probarConexion() {
        String sql = "SELECT " + columnaUsuario + ", " + columnaContrasena
                + " FROM " + tabla + " LIMIT 1";

        try (Connection conexion = conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.executeQuery();
            return true;
        } catch (SQLException ex) {
            return false;
        }
    }

    /**
     * Comprueba si el usuario y la contraseña coinciden con un registro de la tabla.
     *
     * @param usuario    nombre de usuario
     * @param contrasena contraseña
     * @return {@code true} si las credenciales son correctas
     * @throws SQLException si falla la consulta
     */
    public boolean comprobarLogin(String usuario, String contrasena) throws SQLException {
        String sql = "SELECT " + columnaUsuario + " FROM " + tabla
                + " WHERE " + columnaUsuario + " = ? AND " + columnaContrasena + " = ?";

        try (Connection conexion = conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, usuario);
            ps.setString(2, contrasena);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Comprueba si ya existe un usuario con ese nombre.
     *
     * @param usuario nombre de usuario
     * @return {@code true} si existe
     * @throws SQLException si falla la consulta
     */
    public boolean existeUsuario(String usuario) throws SQLException {
        String sql = "SELECT " + columnaUsuario + " FROM " + tabla
                + " WHERE " + columnaUsuario + " = ?";

        try (Connection conexion = conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, usuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Inserta un nuevo usuario en la tabla.
     *
     * @param usuario    nombre de usuario
     * @param contrasena contraseña
     * @return {@code true} si se ha insertado
     * @throws SQLException si falla la inserción
     */
    public boolean registrarUsuario(String usuario, String contrasena) throws SQLException {
        String sql = "INSERT INTO " + tabla + " (" + columnaUsuario + ", " + columnaContrasena + ")"
                + " VALUES (?, ?)";

        try (Connection conexion = conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, usuario);
            ps.setString(2, contrasena);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Guarda la configuración en {@value #ARCHIVO_CONFIG}.
     *
     * @throws IOException si no se puede escribir el archivo
     */
    public void guardarEnArchivo() throws IOException {
        guardarEnArchivo(ARCHIVO_CONFIG);
    }

    /**
     * Guarda la configuración en el archivo indicado.
     *
     * @param archivo ruta del archivo
     * @throws IOException si no se puede escribir el archivo
     */
    public void guardarEnArchivo(String archivo) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(archivo))) {
            writer.write("ruta=" + ruta);
            writer.newLine();
            writer.write("usuario=" + usuario);
            writer.newLine();
            writer.write("contrasena=" + contrasena);
            writer.newLine();
            writer.write("tabla=" + tabla);
            writer.newLine();
            writer.write("columnaUsuario=" + columnaUsuario);
            writer.newLine();
            writer.write("columnaContrasena=" + columnaContrasena);
            writer.newLine();
        }
    }

    /**
     * Lee la configuración de {@value #ARCHIVO_CONFIG}.
     *
     * @return la configuración, o {@code null} si el archivo no existe o está incompleto
     */
    public static MySQL cargarDesdeArchivo() {
        return cargarDesdeArchivo(ARCHIVO_CONFIG);
    }

    /**
     * Lee la configuración del archivo indicado.
     *
     * @param archivo ruta del archivo
     * @return la configuración, o {@code null} si el archivo no existe o está incompleto
     */
    public static MySQL cargarDesdeArchivo(String archivo) {
        String ruta = null;
        String usuario = null;
        String contrasena = "";
        String tabla = null;
        String colUsuario = null;
        String colContrasena = null;

        try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#") || !line.contains("=")) {
                    continue;
                }
                String[] parts = line.split("=", 2);
                String key = parts[0].trim();
                String value = parts[1].trim();

                switch (key) {
                    case "ruta" -> ruta = value;
                    case "usuario" -> usuario = value;
                    case "contrasena" -> contrasena = value;
                    case "tabla" -> tabla = value;
                    case "columnaUsuario" -> colUsuario = value;
                    case "columnaContrasena" -> colContrasena = value;
                    default -> { }
                }
            }
        } catch (IOException e) {
            return null;
        }

        if (ruta == null || usuario == null || tabla == null
                || colUsuario == null || colContrasena == null) {
            return null;
        }

        return new MySQL(ruta, usuario, contrasena, tabla, colUsuario, colContrasena);
    }
}
