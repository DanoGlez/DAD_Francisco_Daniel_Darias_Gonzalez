# loginfx

Componente JavaFX de inicio de sesión contra una base de datos MySQL (local o remota).

- **Qué es:** una ventana de login (usuario + contraseña) con registro de nuevos usuarios y configuración de la conexión a la base de datos.
- **Para qué:** añadir un login a cualquier aplicación JavaFX sin programarlo desde cero.
- **A quién va dirigido:** desarrolladores de aplicaciones de escritorio JavaFX.

La conexión (servidor, usuario, contraseña, tabla y columnas) se configura desde la propia interfaz y se guarda en `db_config.txt`, por lo que funciona con cualquier servidor MySQL **sin modificar el código fuente**.

## Contenido

| Ruta | Descripción |
|---|---|
| `loginfx.jar` | Componente empaquetado (clases + código fuente + FXML/CSS) |
| `lib/mysql-connector-j-9.7.0.jar` | Driver JDBC de MySQL |
| `ejemplo/EjemploApp.java` | Ejemplo de integración en una aplicación |
| `doc/` | Documentación Javadoc ([index.html](doc/index.html)) |
| `tests/` | Código fuente de los tests unitarios (JUnit 4) |
| `usuarios.sql` | Script de ejemplo para crear la base de datos y la tabla |
| `db_config.example.txt` | Ejemplo de archivo de configuración |
| `build.sh` | Script para regenerar `loginfx.jar` y `doc/` |

## Dependencias

- **JDK 21 o superior** (compilado con JDK 25, destino Java 21).
- **JavaFX SDK 21 o superior**, módulos `javafx.controls` y `javafx.fxml` ([descarga](https://gluonhq.com/products/javafx/)).
- **MySQL Connector/J** (incluido en `lib/`).
- **Servidor MySQL** con una tabla de usuarios (columna de usuario y columna de contraseña).
- Paquetes estándar de Java usados: `java.sql` (JDBC) y `java.io`.

## Uso

### 1. Añadir el componente al proyecto

Añadir `loginfx.jar` y `lib/mysql-connector-j-9.7.0.jar` al classpath (o como librerías en el IDE) e importar la clase:

```java
import loginfx.Login;
```

### 2. Mostrar el login y comprobar la validación

```java
Login login = new Login();
login.mostrar();                       // abre la ventana de login

Login.validadoProperty().addListener((obs, antes, ahora) -> {
    if (ahora) {                       // usuario validado
        abrirMiAplicacion();
        login.cerrar();
    }
});
```

API pública de `Login`:

| Método | Descripción |
|---|---|
| `mostrar()` | Muestra el login (y la configuración de la BD si aún no existe) |
| `cerrar()` | Cierra la ventana de login |
| `static boolean isValidado()` | `true` si el usuario se ha validado |
| `static ReadOnlyBooleanProperty validadoProperty()` | Propiedad observable del estado de validación |
| `static String getUsuarioValidado()` | Nombre del usuario validado |

Ejemplo completo: [`ejemplo/EjemploApp.java`](ejemplo/EjemploApp.java).

### 3. Ejecutar el ejemplo

Desde la raíz del repositorio (en Windows usar `;` en lugar de `:` en el classpath):

```bash
java --module-path RUTA_JAVAFX/lib --add-modules javafx.controls,javafx.fxml \
     -cp loginfx.jar:lib/mysql-connector-j-9.7.0.jar ejemplo/EjemploApp.java
```

### 4. Configurar la base de datos

La primera vez (si no existe `db_config.txt` en el directorio de ejecución) se abre la ventana **Configurar base de datos**. También es accesible con el botón **Configurar BD** del login. Campos:

| Campo | Ejemplo |
|---|---|
| Ruta (`host:puerto/base_de_datos`) | `localhost:3306/logins` |
| Usuario / contraseña de MySQL | `root` / `****` |
| Tabla | `users` |
| Columna usuario / columna contraseña | `user_name` / `user_password` |

Si la conexión es correcta, se guarda en `db_config.txt` (ver [`db_config.example.txt`](db_config.example.txt)). Para crear una base de datos de prueba: [`usuarios.sql`](usuarios.sql).

### Extraer el código fuente

```bash
jar xf loginfx.jar
```

## Documentación

Javadoc de las clases y métodos en [`doc/`](doc/index.html). Clases del paquete `loginfx`:

- `Login`: clase principal del componente.
- `MySQL`: conexión y operaciones con la base de datos.
- `LoginController`, `RegistroController`, `ConfigBDController`: controladores de las ventanas.

## Tests unitarios

Código fuente en [`tests/`](tests/). Dependencias:

- [JUnit 4.13.2](https://repo1.maven.org/maven2/junit/junit/4.13.2/junit-4.13.2.jar)
- [Hamcrest Core 1.3](https://repo1.maven.org/maven2/org/hamcrest/hamcrest-core/1.3/hamcrest-core-1.3.jar)
- `loginfx.jar`, `lib/mysql-connector-j-9.7.0.jar` y JavaFX

`TestMySQL` prueba la lectura/escritura de la configuración, el login, la consulta y el registro de usuarios. Los tests de base de datos usan el `db_config.txt` del directorio de ejecución y el usuario indicado en las variables `TEST_USUARIO` / `TEST_CONTRASENA`; si no hay conexión, se omiten. `TestLogin` prueba el estado de validación de `Login`.

Con los dos `.jar` de JUnit copiados en `tests/`:

```bash
cd tests
javac --module-path RUTA_JAVAFX/lib --add-modules javafx.controls,javafx.fxml \
      -cp ../loginfx.jar:junit-4.13.2.jar TestMySQL.java TestLogin.java
java  --module-path RUTA_JAVAFX/lib --add-modules javafx.controls,javafx.fxml \
      -cp .:../loginfx.jar:../lib/mysql-connector-j-9.7.0.jar:junit-4.13.2.jar:hamcrest-core-1.3.jar \
      org.junit.runner.JUnitCore TestMySQL TestLogin
```
