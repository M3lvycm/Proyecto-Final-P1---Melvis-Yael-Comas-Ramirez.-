#!/bin/bash
# Compila y ejecuta la aplicación (macOS y Linux). Uso: ./ejecutar.sh
cd "$(dirname "$0")"

# Variables de entorno de la conexión (DB_URL, DB_USER y DB_PASSWORD).
# Si ya están definidas en el sistema se usan esas. Las que falten se toman del archivo .env,
# que se crea a partir de la plantilla .env.example la primera vez.
if [ -z "$DB_URL" ] || [ -z "$DB_USER" ] || [ -z "$DB_PASSWORD" ]; then
    if [ ! -f .env ]; then
        cp .env.example .env
        echo "Se creó el archivo .env a partir de .env.example"
    fi
    # Carga cada línea NOMBRE=valor del .env, sin reemplazar las que ya estén definidas.
    # El "|| [ -n ... ]" lee también la última línea aunque el archivo no termine en salto de línea.
    while IFS='=' read -r nombre valor || [ -n "$nombre" ]; do
        valor="${valor%$'\r'}"
        if [[ "$nombre" =~ ^[A-Z_]+$ ]] && [ -z "${!nombre}" ] && [ -n "$valor" ]; then
            export "$nombre=$valor"
        fi
    done < .env
fi
if [ -z "$DB_URL" ] || [ -z "$DB_USER" ] || [ -z "$DB_PASSWORD" ]; then
    echo "Faltan datos de conexión. Defina DB_URL, DB_USER y DB_PASSWORD como variables de entorno"
    echo "o complete esos valores en el archivo .env (vea .env.example)."
    exit 1
fi

mkdir -p bin
javac -encoding UTF-8 -d bin -cp lib/mysql-connector-j-9.0.0.jar $(find src -name "*.java") || exit 1
cp -R src/imagenes src/sonidos bin/
java -cp "bin:lib/mysql-connector-j-9.0.0.jar" principal.Main
