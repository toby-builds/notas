#!/bin/bash
set -uo pipefail
APP="${APP_ID:-com.toby.notas.prueba}"
EV="${EVIDENCIA:-evidencia}"
mkdir -p "$EV"
anota() { echo "$*" | tee -a "$EV/registro.txt"; }
cap() { adb exec-out screencap -p > "$EV/$1.png" 2>/dev/null; anota "captura $1"; }
anota "arranca $(date -u)"
adb wait-for-device
adb shell settings put global window_animation_scale 0 > /dev/null 2>&1
adb shell settings put global transition_animation_scale 0 > /dev/null 2>&1
adb shell settings put global animator_duration_scale 0 > /dev/null 2>&1
# El emulador a veces saca el aviso "Pixel Launcher isn't responding" encima de la app
# y Maestro no ve la pantalla. Se apagan los avisos de error del sistema.
adb shell settings put global hide_error_dialogs 1 > /dev/null 2>&1
if ! adb install -r apk/notas-emulador.apk; then anota "no se pudo instalar"; exit 1; fi
adb logcat -c > /dev/null 2>&1 || true
if ( cd "$EV" && timeout 420 maestro test ../flujos/barra-notas.yaml ) > "$EV/maestro.log" 2>&1; then
  anota "FLUJO OK: la herramienta entro en la barra"
else
  anota "FLUJO FALLO"
fi
tail -c 6000 "$EV/maestro.log" >> "$EV/registro.txt" 2>/dev/null || true
find "$HOME/.maestro/tests" -name '*.png' -newermt '-40 minutes' -exec cp {} "$EV"/ \; 2>/dev/null || true
cap 99-final
anota "contenido: $(ls "$EV" | tr '\n' ' ')"
anota "fin"
