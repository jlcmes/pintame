#!/bin/bash
# Prueba rápida en un emulador: abrir, pintar, guardar y salir sin fallos.
set -e
mkdir -p prueba
adb install -r app-debug.apk
adb logcat -c
adb shell settings put secure immersive_mode_confirmations confirmed
adb shell am start -W -n io.github.jlcmes.pintame/.MainActivity
sleep 25
adb exec-out screencap -p > prueba/1-inicio.png
foto() { python3 - "$1" <<'P' || true
import sys,io,base64
from PIL import Image
i=Image.open(sys.argv[1]).convert("RGB");i.thumbnail((420,900));o=io.BytesIO();i.save(o,"JPEG",quality=60)
print("IMG",sys.argv[1],base64.b64encode(o.getvalue()).decode())
P
}
pip install -q pillow --break-system-packages 2>/dev/null || true
foto prueba/1-inicio.png
for i in 1 2 3 4 5 6; do   # la primera lectura activa la accesibilidad del WebView
  adb shell uiautomator dump /sdcard/v.xml >/dev/null || true
  adb pull /sdcard/v.xml prueba/pantalla.xml >/dev/null
  grep -q "Elegir dibujo" prueba/pantalla.xml && break
  sleep 4
done
grep -q "Elegir dibujo" prueba/pantalla.xml || { cat prueba/pantalla.xml; adb logcat -d | grep -iE "chromium|pintame" | tail -40; exit 1; }
read W H < <(adb shell wm size | grep -oE '[0-9]+x[0-9]+' | tail -1 | tr x ' ')
adb shell input swipe $((W/5)) $((H/4)) $((W*4/5)) $((H/2)) 900
sleep 1
centro() { grep -oE "text=\"$1\"[^>]*bounds=\"[^\"]+\"|content-desc=\"$1\"[^>]*bounds=\"[^\"]+\"" prueba/pantalla.xml | head -1 | grep -oE '\[[0-9]+,[0-9]+\]\[[0-9]+,[0-9]+\]' | tr -c '0-9\n' ' ' | awk '{print int(($1+$3)/2), int(($2+$4)/2)}'; }
adb shell input tap $(centro "Guardar imagen")
sleep 4
adb exec-out screencap -p > prueba/2-pintado.png
foto prueba/2-pintado.png
adb shell ls /sdcard/Pictures/Pintame | grep -q pintame-
adb shell input tap $(centro "Elegir dibujo")
sleep 3
adb exec-out screencap -p > prueba/3-dibujos.png
foto prueba/3-dibujos.png
adb shell input keyevent BACK
sleep 2
adb shell dumpsys activity activities | grep -E "ResumedActivity" | grep -q pintame
adb logcat -d > prueba/registro.txt
if grep -E "Process: io.github.jlcmes.pintame|chromium.*(Uncaught|SyntaxError|Content Security Policy)" prueba/registro.txt; then exit 1; fi
if adb shell dumpsys package io.github.jlcmes.pintame | grep -q "android.permission"; then echo "Pide permisos"; exit 1; fi
echo "Prueba superada"
