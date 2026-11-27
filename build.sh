#!/bin/sh
# Genera loginfx.jar (clases + código fuente + recursos) y la documentación Javadoc en doc/.
# Uso: FX=/ruta/javafx-sdk/lib ./build.sh
set -e
cd "$(dirname "$0")"
FX="${FX:?Indica la carpeta lib de JavaFX: FX=/ruta/javafx-sdk/lib ./build.sh}"
rm -rf build doc
javac --release 21 --module-path "$FX" --add-modules javafx.controls,javafx.fxml -d build src/loginfx/*.java
cp src/loginfx/*.fxml src/loginfx/*.css src/loginfx/*.java build/loginfx/
jar cf loginfx.jar -C build loginfx
javadoc -quiet --module-path "$FX" --add-modules javafx.controls,javafx.fxml -d doc \
        -sourcepath src -encoding UTF-8 -charset UTF-8 -windowtitle "loginfx" loginfx
rm -rf build
echo "OK: loginfx.jar y doc/"
