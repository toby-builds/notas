#!/bin/bash
# Prueba de la cita en el emulador de verdad (0.75).
#
# Nota nueva, cita, Enter, tocar debajo y escribir. Si el toque se traga o el
# Enter se queda dentro, la ultima comprobacion falla y se ve en las capturas.
#
# Todo lo que pasa se anota en evidencia/registro.txt, porque el registro del
# paso de GitHub no lo podemos leer.
set -uo pipefail

APP="${APP_ID:-com.toby.notas.prueba}"
EV="${EVIDENCIA:-evidencia}"
mkdir -p "$EV"
anota() { echo "$*" | tee -a "$EV/registro.txt"; }
cap() {
  adb exec-out screencap -p > "$EV/$1.png" 2>/dev/null
  anota "captura $1 ($(stat -c%s "$EV/$1.png" 2>/dev/null || echo 0) bytes)"
}

anota "arranca $(date -u)"
anota "adb en: $(command -v adb || echo NO-ENCONTRADO)"
anota "ANDROID_HOME=${ANDROID_HOME:-vacio} ANDROID_SDK_ROOT=${ANDROID_SDK_ROOT:-vacio}"
adb start-server > /dev/null 2>&1
if ! adb wait-for-device; then
  anota "no hay dispositivo"
  exit 1
fi
anota "dispositivo: $(adb devices | tr '\n' ' ')"
anota "version android: $(adb shell getprop ro.build.version.release 2>&1 | tr -d '\r')"

adb shell settings put global window_animation_scale 0 > /dev/null 2>&1
adb shell settings put global transition_animation_scale 0 > /dev/null 2>&1
adb shell settings put global animator_duration_scale 0 > /dev/null 2>&1

if ! adb install -r apk/notas-emulador.apk; then
  anota "no se pudo instalar el APK"
  cap 99-no-instala
  exit 1
fi
anota "APK instalado"
adb shell pm grant "$APP" android.permission.POST_NOTIFICATIONS 2>/dev/null || true
anota "paquete instalado: $(adb shell pm list packages "$APP" | tr -d '\r')"

cap 00-antes
if ( cd "$EV" && timeout 420 maestro test ../flujos/cita-notas.yaml ) > "$EV/maestro.log" 2>&1; then
  anota "FLUJO OK: la cita, el Enter y el toque de abajo pasaron"
else
  anota "FLUJO FALLO: la cita no paso la prueba"
fi
anota "--- ultimas lineas de maestro ---"
tail -c 20000 "$EV/maestro.log" >> "$EV/registro.txt" 2>/dev/null || true
# --- El perro guardian: que la app reciba su identificador de avisos ---
anota "--- avisos ---"
anota "servicios de Google: $(adb shell pm list packages 2>/dev/null | grep -c 'com.google.android.gms')"
adb shell am force-stop "$APP" > /dev/null 2>&1
adb shell monkey -p "$APP" -c android.intent.category.LAUNCHER 1 > /dev/null 2>&1
sleep 12
adb logcat -d -s NotasAvisos:* FirebaseApp:* FirebaseInitProvider:* > "$EV/avisos.log" 2>&1 || true
anota "lineas de avisos: $(wc -l < "$EV/avisos.log" 2>/dev/null || echo 0)"
tail -c 4000 "$EV/avisos.log" >> "$EV/registro.txt" 2>/dev/null || true

# Las capturas que saca el propio flujo viven en la carpeta de pruebas de maestro.
find "$HOME/.maestro/tests" -name '*.png' -newermt '-40 minutes' -exec cp {} "$EV"/ \; 2>/dev/null || true
cap 99-final
anota "contenido de la evidencia: $(ls "$EV" | tr '\n' ' ')"
anota "fin"
