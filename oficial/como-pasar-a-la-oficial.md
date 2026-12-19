# Transcripcion de notas de voz: pasarla a la app oficial

Todo esto esta preparado y **sin desplegar**. Necesita el si de Toby.

## 1. El worker
- Codigo listo: `oficial/transcripcion-worker.js` (mismo que hoy corre en la cuenta de pruebas).
- Se pega como una ruta mas del worker de Notas (el que ya guarda las notas), no como worker suelto.
- Permiso: reusar el mismo token con el que la app ya habla con su servidor. Hoy, en la cuenta de pruebas, usa un token propio que va dentro de `config.js`; eso es lo que hay que quitar.
- Binding necesario en el worker de Notas: `[ai] binding = "AI"`.
- Cuota: 46,6 neuronas por minuto de audio medidos. 10.000 gratis al dia = unos 214 minutos.

## 2. La compilacion
- `oficial/compilar-con-secreto.yml` es el `compilar.yml` con un paso que escribe `config.js` a partir de secretos del repositorio (`NOTAS_SERVER`, `NOTAS_SETUP`, `NOTAS_TX_URL`, `NOTAS_TX_TOKEN`).
- Va fuera de `.github/workflows/` a proposito: no corre hasta que se copie a su sitio.
- Antes de activarlo hay que crear esos cuatro secretos en el repo (Settings > Secrets and variables > Actions). Sin ellos el paso falla y no compila, que es lo que se quiere.

## 3. Orden recomendado
1. Toby dice que si.
2. Se agrega la ruta y el binding al worker de Notas; se comprueba con una llamada suelta.
3. Se crean los secretos y se copia el `compilar.yml` nuevo.
4. Se compila la copia de prueba contra el servidor de verdad y se prueba una nota de 3 minutos.
5. Solo entonces se compila la oficial.
