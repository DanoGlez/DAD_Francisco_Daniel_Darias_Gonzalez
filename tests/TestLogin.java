/*
 * Tests unitarios (JUnit 4) de la clase loginfx.Login.
 * Ver TestMySQL.java para dependencias y comandos de compilación y ejecución.
 */

import static org.junit.Assert.*;

import javafx.beans.property.ReadOnlyBooleanProperty;
import loginfx.Login;

import org.junit.Test;

public class TestLogin {

    @Test
    public void alCrearseNoHayUsuarioValidado() {
        new Login();
        assertFalse(Login.isValidado());
        assertNull(Login.getUsuarioValidado());
    }

    @Test
    public void propiedadCoincideConMetodo() {
        ReadOnlyBooleanProperty propiedad = Login.validadoProperty();
        assertNotNull(propiedad);
        assertEquals(Login.isValidado(), propiedad.get());
    }

    @Test
    public void ventanaNoSeCreaHastaMostrar() {
        assertNull(new Login().getVentana());
    }
}
