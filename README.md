# Descripción general

loginfx es un componente software precompilado y empaquetado (Java + JavaFX) que ofrece una interfaz gráfica de inicio de sesión de usuarios contra una base de datos MySQL local o remota.

Está dirigido a desarrolladores de aplicaciones de escritorio JavaFX que necesiten un login básico (usuario + contraseña) sin programarlo desde cero. Incluye registro de nuevos usuarios.

También ofrece una ventana de configuración de los parámetros de acceso a la base de datos (servidor, usuario, contraseña, tabla, columna de usuario y columna de contraseña). Estos parámetros se guardan en el archivo `db_config.txt`, por lo que el componente funciona con cualquier servidor MySQL sin modificar el código fuente.

La integración consiste en crear un objeto `Login` y consultar el estado de validación del usuario mediante `Login.isValidado()` o `Login.validadoProperty()`.

# Dependencias

El componente se ha compilado con JDK 25 (Eclipse Temurin 25.0.5.1) y JavaFX SDK 25.0.5 en macOS, con destino Java 21. Requiere:

- JRE 21 o superior y JavaFX SDK compatible (módulos `javafx.controls` y `javafx.fxml`). El ejemplo `hello.jar` requiere JRE 25.
- Conector JDBC de MySQL independiente de la plataforma: `mysql-connector-j-9.7.0.jar`, incluido en la subcarpeta `lib` y referenciado desde el manifiesto de `loginfx.jar`.
- Servidor MySQL local o remoto con una tabla de usuarios (columna de nombre de usuario y columna de contraseña).
- Paquetes estándar de Java: `java.sql` (JDBC) y `java.io`.

# Uso

Descargar `loginfx.jar` y la carpeta `lib`, añadir `loginfx.jar` al class-path o a las librerías del IDE e importar la clase `loginfx.Login` en la clase principal o launcher:

```java
Login login = new Login();
login.mostrar();                                  // muestra la ventana de login
Login.validadoProperty().addListener((obs, antes, validado) -> {
    if (validado) {                               // usuario validado
        // abrir la aplicación
        login.cerrar();
    }
});
```

| Método de `Login` | Descripción |
|---|---|
| `mostrar()` | Muestra el login. Si no existe `db_config.txt`, abre antes la configuración de la base de datos |
| `cerrar()` | Cierra la ventana de login |
| `static boolean isValidado()` | Devuelve `true` si el usuario se ha validado |
| `static ReadOnlyBooleanProperty validadoProperty()` | Propiedad observable del estado de validación |
| `static String getUsuarioValidado()` | Nombre del usuario validado |

Ejemplo de integración: [HelloApp_Launcher.java](HelloApp_Launcher.java), que enlaza el componente con la aplicación de muestra [hello.jar](hello.jar). Ejecución desde la carpeta del repositorio:

```bash
java --module-path RUTA_JAVAFX/lib --add-modules javafx.controls,javafx.fxml --enable-native-access=javafx.graphics -cp loginfx.jar:hello.jar HelloApp_Launcher.java
```

Al ejecutarlo por primera vez se solicitan los parámetros de acceso a la base de datos (por ejemplo, ruta `localhost:3306/logins`, tabla `users`, columnas `user_name` y `user_password`). El botón **Configurar BD** permite modificarlos posteriormente.

`loginfx.jar` incluye el código fuente de todas las clases. Para extraerlo:

```bash
jar xf loginfx.jar
```

# Documentación

Documentación Javadoc de las clases y métodos del paquete `loginfx` disponible [aquí](doc/).

# Tests unitarios

Las clases `Login` y `MySQL` se han probado con JUnit 4.13.2 y Hamcrest Core 1.3 ([junit-4.13.2.jar](https://repo1.maven.org/maven2/junit/junit/4.13.2/junit-4.13.2.jar), [hamcrest-core-1.3.jar](https://repo1.maven.org/maven2/org/hamcrest/hamcrest-core/1.3/hamcrest-core-1.3.jar)) contra un servidor MySQL local.

El código fuente de los tests está disponible [aquí](tests/). Las instrucciones de compilación y ejecución se incluyen en `TestMySQL.java`.

IMPORTANTE: los tests de base de datos utilizan el archivo `db_config.txt` del directorio de ejecución y un usuario existente (variables de entorno `TEST_USUARIO` y `TEST_CONTRASENA`). Si no hay conexión, esos tests se omiten.
