#!/bin/bash
# Prueba rápida en un emulador: abrir, pintar, guardar y salir sin fallos.
set -e
mkdir -p prueba
adb install -r app-debug.apk
adb logcat -c
adb shell am start -W -n io.github.jlcmes.pintame/.MainActivity
sleep 25
adb exec-out screencap -p > prueba/1-inicio.png
adb shell uiautomator dump /sdcard/v.xml >/dev/null
adb pull /sdcard/v.xml prueba/pantalla.xml >/dev/null
grep -q "Elegir dibujo" prueba/pantalla.xml
read W H < <(adb shell wm size | grep -oE '[0-9]+x[0-9]+' | tail -1 | tr x ' ')
adb shell input swipe $((W/5)) $((H/4)) $((W*4/5)) $((H/2)) 900
sleep 1
centro() { grep -oE "text=\"$1\"[^>]*bounds=\"[^\"]+\"|content-desc=\"$1\"[^>]*bounds=\"[^\"]+\"" prueba/pantalla.xml | head -1 | grep -oE '\[[0-9]+,[0-9]+\]\[[0-9]+,[0-9]+\]' | tr -c '0-9\n' ' ' | awk '{print int(($1+$3)/2), int(($2+$4)/2)}'; }
adb shell input tap $(centro "Guardar imagen")
sleep 4
adb exec-out screencap -p > prueba/2-pintado.png
adb shell ls /sdcard/Pictures/Pintame | grep -q pintame-
adb shell input tap $(centro "Elegir dibujo")
sleep 3
adb exec-out screencap -p > prueba/3-dibujos.png
adb shell input keyevent BACK
sleep 2
adb shell dumpsys activity activities | grep -E "ResumedActivity" | grep -q pintame
adb logcat -d > prueba/registro.txt
if grep -E "FATAL EXCEPTION|chromium.*(Uncaught|SyntaxError)" prueba/registro.txt; then exit 1; fi
echo "Prueba superada"
