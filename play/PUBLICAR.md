# Publicar Píntame en Google Play

## 1. Firmar la app (una sola vez)

1. En tu ordenador, dentro de la carpeta `play`, ejecuta `bash crear-clave.sh`. Te pedirá una contraseña: elígela tú.
2. Guarda `pintame-subida.jks` y la contraseña en un gestor de contraseñas o en una copia de seguridad.
3. En GitHub, abre **Settings > Secrets and variables > Actions** y crea dos secretos:
   - `PINTAME_KEYSTORE_BASE64`: el contenido de `clave-base64.txt`.
   - `PINTAME_PASSWORD`: la contraseña.
4. En **Actions > App Android**, pulsa **Run workflow**. Al terminar, descarga `pintame-google-play`: dentro está el `.aab` firmado.

Alternativa: abre la carpeta `android` en Android Studio y usa **Build > Generate Signed App Bundle**.

## 2. Crear la app en Play Console

| Campo | Valor |
|---|---|
| Nombre | Píntame: colorear para niños |
| Idioma predeterminado | Español (España) |
| Tipo | Juego, gratis |
| Identificador | `io.github.jlcmes.pintame` (no se puede cambiar una vez publicado) |
| Categoría | Educativos |
| Correo | cebrianmarquez@gmail.com |
| Política de privacidad | https://jlcmes.github.io/pintame/privacidad.html |

Acepta la firma de apps de Google Play: Google guarda la clave definitiva y tú solo usas la de subida.

## 3. Ficha de la tienda

**Descripción breve**

Colorea 53 dibujos, tus fotos y dibujos sorpresa. Sin anuncios ni internet.

**Descripción completa**

Píntame es un juego de colorear para niños pequeños. Los botones son dibujos grandes, así que pueden jugar aunque todavía no sepan leer. Y no pasa nada por salirse.

QUÉ PUEDEN PINTAR
• 53 dibujos sencillos: animales, vehículos, un castillo, una princesa, Navidad y más.
• Dibujos sorpresa: con el dado sale cada vez uno distinto, como monstruos, robots, tartas o castillos.
• Vuestras fotos: se puede pintar encima o convertirlas en un dibujo para colorear.

CÓMO PINTAN
• Cera, rotulador, pincel, espray, arcoíris, estrellitas, sellos, cubo de pintura y goma.
• 24 colores y tres grosores.
• Se puede pintar con varios dedos a la vez.
• Botón para deshacer, y los dibujos se guardan solos.

PENSADO PARA LAS FAMILIAS
• Sin anuncios, sin compras y sin cuentas.
• Funciona sin internet: la app ni siquiera pide ese permiso.
• Las fotos y los dibujos se quedan en el dispositivo.
• Música tranquila de fondo, que se puede quitar con un botón.

Para móvil y tableta, en vertical y en horizontal.

**Imágenes** (en esta carpeta)

- Icono: `icono-512.png`
- Gráfico destacado: `grafico-destacado.png`
- Móvil: `movil-1.png` a `movil-5.png`
- Tableta de 7 pulgadas: `tableta7-1.png` y `tableta7-2.png`
- Tableta de 10 pulgadas: `tableta10-1.png` a `tableta10-3.png`

## 4. Contenido de la app

| Apartado | Respuesta |
|---|---|
| Acceso a la app | Todo disponible sin acceso especial |
| Anuncios | No contiene anuncios |
| Público objetivo | Solo «5 años o menos» |
| Seguridad de los datos | No recoge ni comparte datos |
| ID de publicidad | No lo usa |
| Clasificación de contenido | Juego; «No» a violencia, miedo, sexo, lenguaje, drogas, apuestas, chat, compras y ubicación |
| App gubernamental, financiera o de salud | No |

Lee cada pregunta antes de contestar: las declaraciones las firmas tú y Google puede cambiar el texto.

## 5. Probar y publicar

1. Sube el `.aab` a **Pruebas internas**, añádete como tester e instálala en la tablet.
2. Comprueba la cámara de fotos, guardar un dibujo, la música y el botón de atrás.
3. Si va bien, pasa esa versión a **Producción**, elige los países y envíala a revisión.

Notas de la versión 1.0: `Primera versión de Píntame.`

## Siguientes versiones

Cambia el juego en `index.html`, sube `versionCode` en `android/app/build.gradle`, espera a que termine Actions y sube el nuevo `.aab`.
