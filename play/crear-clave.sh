#!/bin/bash
# Crea la clave de subida de Píntame. Se ejecuta UNA sola vez, en tu ordenador (Linux, macOS o Git Bash; necesita Java).
set -e
[ -e pintame-subida.jks ] && { echo "pintame-subida.jks ya existe: no la sustituyo."; exit 1; }
keytool -genkeypair -v -keystore pintame-subida.jks -storetype PKCS12 -alias pintame -keyalg RSA -keysize 4096 -validity 10000 -dname "CN=Jose Luis Cebrian Marquez, C=ES"
base64 < pintame-subida.jks | tr -d '\n' > clave-base64.txt
echo; echo "Listo. Guarda pintame-subida.jks y la contraseña en un sitio seguro y no los subas al repositorio."
echo "El contenido de clave-base64.txt va en el secreto PINTAME_KEYSTORE_BASE64. Borra ese archivo después."
