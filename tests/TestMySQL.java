/*
 * Tests unitarios (JUnit 4) de la clase loginfx.MySQL.
 *
 * Dependencias: junit-4.13.2.jar, hamcrest-core-1.3.jar, loginfx.jar y
 * mysql-connector-j-9.7.0.jar.
 *
 * Los tests de base de datos usan el archivo db_config.txt del directorio de
 * ejecución y una tabla con al menos un usuario conocido (variables
 * TEST_USUARIO y TEST_CONTRASENA, por defecto dano / 1234). Si no hay
 * conexión, esos tests se omiten (Assume) en lugar de fallar.
 *
 * Compilar y ejecutar desde la carpeta tests (macOS/Linux):
 *   javac --module-path RUTA_JAVAFX/lib --add-modules javafx.controls,javafx.fxml \
 *         -cp ../loginfx.jar:junit-4.13.2.jar TestMySQL.java TestLogin.java
 *   java  --module-path RUTA_JAVAFX/lib --add-modules javafx.controls,javafx.fxml \
 *         -cp .:../loginfx.jar:../lib/mysql-connector-j-9.7.0.jar:junit-4.13.2.jar:hamcrest-core-1.3.jar \
 *         org.junit.runner.JUnitCore TestMySQL TestLogin
 */

import static org.junit.Assert.*;
import static org.junit.Assume.assumeTrue;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.SQLException;

import loginfx.MySQL;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class TestMySQL {

    private static final String ARCHIVO_PRUEBA = "db_config_test.txt";
    private static final String USUARIO = env("TEST_USUARIO", "dano");
    private static final String CONTRASENA = env("TEST_CONTRASENA", "1234");

    private MySQL bd;

    private static String env(String clave, String defecto) {
        String valor = System.getenv(clave);
        return valor != null ? valor : defecto;
    }

    @Before
    public void setUp() {
        bd = MySQL.cargarDesdeArchivo();
    }

    @After
    public void tearDown() {
        new File(ARCHIVO_PRUEBA).delete();
    }

    // ---- Configuración (no necesitan servidor) ----

    @Test
    public void guardarYCargarConservaLosParametros() throws IOException {
        MySQL original = new MySQL("servidor:3306/bd", "admin", "clave=con=iguales",
                "usuarios", "nombre", "pass");
        original.guardarEnArchivo(ARCHIVO_PRUEBA);

        MySQL leida = MySQL.cargarDesdeArchivo(ARCHIVO_PRUEBA);
        assertNotNull(leida);
        assertEquals("servidor:3306/bd", leida.getRuta());
        assertEquals("admin", leida.getUsuario());
        assertEquals("clave=con=iguales", leida.getContrasena());
        assertEquals("usuarios", leida.getTabla());
        assertEquals("nombre", leida.getColumnaUsuario());
        assertEquals("pass", leida.getColumnaContrasena());
    }

    @Test
    public void cargarArchivoInexistenteDevuelveNull() {
        assertNull(MySQL.cargarDesdeArchivo("no_existe_12345.txt"));
    }

    @Test
    public void cargarArchivoIncompletoDevuelveNull() throws IOException {
        try (FileWriter w = new FileWriter(ARCHIVO_PRUEBA)) {
            w.write("ruta=localhost:3306/bd\nusuario=root\n");
        }
        assertNull(MySQL.cargarDesdeArchivo(ARCHIVO_PRUEBA));
    }

    @Test
    public void conexionAServidorInexistenteFalla() {
        MySQL falsa = new MySQL("127.0.0.1:1/nada", "x", "x", "t", "u", "p");
        assertFalse(falsa.probarConexion());
    }

    // ---- Base de datos (se omiten si no hay conexión) ----

    private void requiereConexion() {
        assumeTrue("Sin db_config.txt", bd != null);
        assumeTrue("Sin conexión con MySQL", bd.probarConexion());
    }

    @Test
    public void loginCorrecto() throws SQLException {
        requiereConexion();
        assertTrue(bd.comprobarLogin(USUARIO, CONTRASENA));
    }

    @Test
    public void loginConContrasenaIncorrecta() throws SQLException {
        requiereConexion();
        assertFalse(bd.comprobarLogin(USUARIO, CONTRASENA + "_mal"));
    }

    @Test
    public void loginNoPermiteInyeccionSQL() throws SQLException {
        requiereConexion();
        assertFalse(bd.comprobarLogin("' OR '1'='1", "' OR '1'='1"));
    }

    @Test
    public void existeUsuario() throws SQLException {
        requiereConexion();
        assertTrue(bd.existeUsuario(USUARIO));
        assertFalse(bd.existeUsuario("usuario_que_no_existe_" + System.nanoTime()));
    }

    @Test
    public void registrarUsuarioNuevo() throws SQLException {
        requiereConexion();
        String nuevo = "test_" + System.currentTimeMillis();
        assertTrue(bd.registrarUsuario(nuevo, "clave"));
        assertTrue(bd.existeUsuario(nuevo));
        assertTrue(bd.comprobarLogin(nuevo, "clave"));
    }
}
