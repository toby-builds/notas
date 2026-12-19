#!/bin/bash
# Prueba del perro guardian: el telefono recibe el aviso con la app CERRADA.
set -uo pipefail
APP="${APP_ID:-com.toby.notas.prueba}"
EV="${EVIDENCIA:-evidencia}"
ESPERA="${ESPERA:-300}"
mkdir -p "$EV"
anota() { echo "$*" | tee -a "$EV/registro.txt"; }
cap() { adb exec-out screencap -p > "$EV/$1.png" 2>/dev/null; anota "captura $1 ($(stat -c%s "$EV/$1.png" 2>/dev/null || echo 0) bytes)"; }
anota "arranca $(date -u)"
adb wait-for-device
anota "servicios de Google: $(adb shell pm list packages 2>/dev/null | grep -c 'com.google.android.gms')"
adb shell settings put global window_animation_scale 0 > /dev/null 2>&1
if ! adb install -r apk/notas-emulador.apk; then anota "no se pudo instalar"; exit 1; fi
adb shell pm grant "$APP" android.permission.POST_NOTIFICATIONS 2>/dev/null || true
adb logcat -c > /dev/null 2>&1 || true
adb shell monkey -p "$APP" -c android.intent.category.LAUNCHER 1 > /dev/null 2>&1
# Esperar de verdad a que Firebase de el identificador (hasta 2 minutos).
LISTO=0
for i in $(seq 1 24); do
  sleep 5
  if adb logcat -d -s NotasAvisos:* 2>/dev/null | grep -q 'token guardado'; then LISTO=1; break; fi
done
anota "identificador tras $((i*5))s: $LISTO ($(adb logcat -d -s NotasAvisos:* 2>/dev/null | grep -c 'token guardado') lineas)"
adb logcat -d -s NotasAvisos:* FirebaseApp:* > "$EV/arranque.log" 2>&1 || true
cap 01-abierta
adb shell am force-stop "$APP"
sleep 3
anota "app cerrada: $(adb shell pidof "$APP" 2>/dev/null | tr -d '\r' | sed 's/^$/sin proceso/')"
adb logcat -c > /dev/null 2>&1 || true
anota "esperando el aviso $ESPERA segundos (mandarlo ahora al tema notas) $(date -u)"
sleep "$ESPERA"
anota "--- registro tras la espera ---"
adb logcat -d -s NotasAvisos:* FirebaseMessaging:* > "$EV/avisos.log" 2>&1 || true
tail -c 4000 "$EV/avisos.log" >> "$EV/registro.txt" 2>/dev/null || true
adb shell cmd statusbar expand-notifications > /dev/null 2>&1 || true
sleep 2
cap 02-barra-de-avisos
adb shell dumpsys notification --noredact 2>/dev/null | grep -i -A2 'com.toby.notas.prueba' | head -30 >> "$EV/registro.txt" || true
anota "fin"
# reintento: la primera corrida no arranco el emulador
