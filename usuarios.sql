-- Base de datos y tabla de ejemplo para el componente loginfx
CREATE DATABASE IF NOT EXISTS logins;
USE logins;

CREATE TABLE IF NOT EXISTS users (
    user_name     VARCHAR(50)  NOT NULL PRIMARY KEY,
    user_password VARCHAR(100) NOT NULL
);

INSERT IGNORE INTO users (user_name, user_password) VALUES ('dano', '1234');
