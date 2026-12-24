Se lee antes de compilar cualquier app. Cada regla dice qué tiene que cumplir la app nueva, no lo que pasó el día que se arregló.

Sale de los arreglos hechos el 13 de diciembre de 2026 en Calendario (v55), Notas, Recordatorios y Panel Mi Espacio. Las reglas de la primera parte están probadas; las de la segunda están en el código pero sin prueba confirmada; lo que no quedó va aparte, al final, marcado como pendiente.

1. Cómo se entrega y cómo se prueba (probadas)

R1. Todo se compila en GitHub Actions, nada en local. Cada corrida deja su número y su enlace. Así se puede volver atrás.

R2. Cada arreglo lleva su prueba en la misma corrida. Compila, arranca en el emulador, se recorre y saca capturas. Una corrida en verde sin capturas no cuenta como probado.

Excepción (16 dic 2026): en las apps Música y Limpieza se omiten las capturas del emulador mientras su recorrido siga atascado. Se comprueba el APK por dentro y se deja escrito en el informe de la corrida. El resto de apps mantiene la captura obligatoria.

R3. El emulador va acelerado y en Android 13 o superior. El paso "Enable KVM" va primero en el trabajo. Una corrida pasó de 25-30 minutos a 4. Y nunca Android 11: su WebView 83 no pinta el texto de una app híbrida, la pantalla sale en blanco aunque el árbol de accesibilidad tenga todo.

R4. La prueba toca por texto o por nombre accesible, no por coordenadas fijas. Cuando hay que tocar por posición, la posición se mide del volcado de esa misma corrida. Con el teclado abierto la barra sube: el toque de la barra va donde está sin teclado (90 % del alto).

R5. Nada se da por arreglado mirando una captura. Se da por arreglado cuando el APK publicado se abrió y se comprobó por dentro (los recursos dentro del binario) y la captura es del emulador con ese mismo APK instalado. Una imagen retocada no es prueba de nada.

R32. Se compila en GitHub, en repositorio público. En repositorio público los minutos de compilación son gratis e ilimitados; en privado se cobran y la corrida no arranca sin tarjeta. Lo privado no va en el código: las llaves de firma, contraseñas y tokens van como secretos del repositorio. El código de sus apps no lleva datos suyos.

R33. Las dependencias se guardan en caché entre corridas (caché de Gradle y de Maven). No se bajan de cero cada vez: se ahorran entre tres y cinco minutos por corrida y se evita el límite de peticiones de los servidores de Gradle.

R34. Hay un solo molde de compilación, ya probado, y se copia a cada app. El archivo de compilación no se escribe desde cero para cada proyecto.

R35. Se lanza una corrida por tanda de arreglos, no una por arreglo. Primero se junta la lista completa de lo que hay que corregir y se compila una vez.

R39. Dos trabajos por corrida. El primero compila, comprueba el APK por dentro y lo publica; el segundo, aparte, arranca el emulador y hace el recorrido. Si el segundo falla, el APK ya está entregado y no se pierde.

R40. La corrida de pruebas corre solo los flujos de lo que cambió, dos o tres. La batería completa va en una corrida nocturna aparte, no en cada entrega.

R41. Hay un solo molde de pruebas del emulador, escrito una vez. Se prueba primero en la app más avanzada y solo cuando pasa en verde se copia a las demás. Ningún agente escribe su propio guion desde cero.

R42. No entregar un APK a medias. Un APK se entrega solo cuando el molde cierra en verde, con las capturas en la mano y la huella de firma comprobada. Antes de eso no se le manda nada, ni un «aquí tienes mientras armo». Vale para las cuatro apps: Clave, Música, Limpieza y Calendario. Sale del 16 de diciembre: se entregó la 0.5.38 de Clave con 13 cambios buenos y un botón roto (Mandar a la Papelera no aparecía en la pantalla de repetidos), y él dijo que no va a probar y volver a probar, que eso le hace perder tiempo.

R43. Antes de escribir código, revisar. Los guiones también se revisan antes de correr. Todo guion comprueba sus precondiciones antes de arrancar (que el archivo exista y la ruta no esté vacía, formatos como los devuelve la herramienta, valores leídos del artefacto y no escritos a mano) y falla en segundos; si una corrida se cae por el guion, se dice con esas palabras y no se mezcla con los resultados de la aplicación. Sale del 16 de diciembre: tres corridas seguidas se cayeron por el guion y no por la app (una por un error de sintaxis, otra por comparar la huella de firma en un formato que no era, otra porque el paso que instala el APK no encontraba el archivo); él dijo: «el problema que estamos teniendo aquí es siempre de guion… a mí me parece que antes de escribir código debes de revisar».

R44. El modo automático no se congela. La configuración que la app copia al arrancar para fijar el idioma no toca el modo noche: en attachBaseContext se borra UI_MODE_NIGHT del uiMode, y nunca se llama a AppCompatDelegate.setDefaultNightMode. El tema lo resuelve Compose leyendo la configuración de la pantalla.

R45. Se compila un solo APK, el del teléfono. Sin emulador y sin capturas. Se le entrega a Toby en cuanto compila, para que lo pruebe él. Reemplaza desde el 23 de diciembre de 2026 a R2, R39, R41 y R42 en todo lo que hablen de emulador, capturas y de no entregar hasta que el molde cierre. Lo ordenó él: «de ahora en adelante déjalo como regla de compilación… No se van a hacer dos APK, se va a hacer una sola y no se va a hacer con emulador. Tan pronto la APK esté me la envías para yo probarla».

2. Lo que tiene que quedar siempre al alcance (probadas)

R6. Ninguna herramienta puede quedar fuera de la pantalla. Si la barra no cabe (20 iconos en 412 puntos dejan 8 visibles), hay un botón fijo al final, fuera del deslizamiento, que abre el panel completo con todas las herramientas y su nombre escrito. Ese botón no se puede apagar.

R7. Un icono no lleva su nombre flotando encima. El nombre va en el panel.

R8. Todo menú se coloca dentro de la parte visible de la pantalla (visualViewport), nunca debajo del teclado. La última opción, Eliminar, tiene que verse sin desplazar nada.

R9. Toda pantalla tiene una puerta clara para guardar y para salir. Si se quita el visto bueno de la barra, el botón atrás del teléfono pregunta "¿Guardar antes de salir?" y guarda de verdad.

R10. Una maqueta no se copia tal cual si le falta algo que hoy es la única forma de usar la app. El + para crear y la lupa para buscar se reponen, del color del día, sin cambiar nada más.

3. Contraste y lectura sobre foto (probadas)

R11. Todo control que va encima de una foto lleva círculo oscurecido y una sombra degradada arriba. Se comprueba sobre la foto más clara que tenga el usuario: el cielo casi blanco del estadio fue donde los tres puntos se veían flojos.

R12. Nada de la ficha puede quedar debajo de la barra del sistema. Se mide en el emulador real con volcado de pantalla: la captura de Robolectric no lleva barra de estado ni de navegación y dio un falso positivo con el botón tapado.

R13. El modo oscuro sale solo con el teléfono. La app lee el tema del sistema y elige la paleta: el color del día manda y la letra cambia a clara. Sin interruptor dentro de la app.

4. Textos y fechas (probadas)

R14. Ninguna etiqueta se saca cortando un texto por el primer trozo con letras. "7:00 AM (hora de Caracas)" daba "7:00 AM de". Se ignoran "hora", "de", "del", "la", "oficial" y las zonas UTC, y se comprueba pasando los datos reales del usuario: 16 de sus 359 eventos salían mal.

R15. Si una línea lleva dos horas, las dos llevan su país o se queda solo la de Caracas. Nunca una con país y otra sin él.

R16. Un rótulo de fecha no se escribe fijo. Se calcula la diferencia en días con la fecha de Caracas y dice "Hoy", "Mañana" o solo la fecha. La agenda decía "MAÑANA · 12 DIC" un domingo 13.

5. Colores y formatos (probadas)

R17. Una sola paleta en toda la app. Los mismos colores en color de texto, resaltador y fondo del bloque, en rejilla de tres en tres, con el "sin color" (el círculo rayado) como último de la rejilla.

R18. Los botones de formato son interruptores. El primer toque abre los colores y no aplica ninguno. Tocar un color lo deja activo. El segundo toque en el botón apaga. El botón se ve marcado cuando está activo.

R19. Cambiar el color de algo ya escrito reemplaza el color, no lo anida.

R20. El fondo de un párrafo llega hasta arriba. La barra de estado se pinta del mismo color, sin banda negra.

6. Imágenes, datos y consumo (probadas)

R21. Toda ruta de imagen se comprueba antes de publicar. Un HEAD a cada ruta; si alguna da 404, la edición no se publica y el guardián dice cuáles faltan. El 12 se publicó una edición con 18 fotos en una ruta que ya no existía y nadie lo notó.

R22. Un campo de foto acepta ruta completa si empieza por "/". Así la foto vive en un solo sitio y no se duplican bytes en una segunda carpeta.

R23. Las filas de una agenda van en bloque, no en rejilla de dos columnas. Título a ancho completo, hora en su propia línea a la derecha, iconos a 17 px y escudos a 26 px.

R24. Los datos que la app pide al arrancar los sirve el servidor desde su almacén , con vuelta atrás a los archivos estáticos, y la ruta de salud responde 200.

R25. El consumo se mide por ruta y se da el número medido con su rango de fechas. Nunca una estimación presentada como medición.

R26. Al empaquetar una app híbrida, los archivos del repositorio se copian encima del APK base, nunca en lugar de. El script borraba la carpeta web del base y el APK salía sin tipografía, sin escáner y sin OCR. Después se comprueba dentro del APK que las piezas están.

7. Alarmas y recordatorios (en código, sin prueba confirmada)

R27. Aplazar (+10, +30) cuenta desde AHORA cuando la hora ya pasó , nunca desde la hora vieja: si no, el aviso cae en el pasado.

R28. Reprogramar guarda hora y fecha en la tarea y vuelve a armar la alarma exacta con el mismo identificador.

R29. "Listo" cancela la alarma. "Eliminar" borra la tarea y su alarma, con confirmación.

R30. Lo que vence en menos de 30 minutos se aplica al instante, no en la revisión de los 15. El servidor marca el cambio como urgente cuando el recordatorio vence dentro de los próximos 30 minutos, o venció hace menos de una hora (un movimiento o un borrado que llega tarde), y manda esa marca dentro del aviso de Google. La app, al recibir el aviso, aplica en el acto: baja el cambio, escribe la fila, arma la alarma y redibuja el widget, sin esperar a la revisión. Los cambios que no son urgentes esperan su turno. WorkManager no alcanza como única vía: la batería agresiva de HiOS lo mata, y por eso además va una alarma propia de AlarmManager, que sí sobrevive a cerrar la app de recientes.

R31. Los flujos de emulador van en cadenas paralelas, no todos seguidos ni todos sueltos. Los flujos de una app comparten estado (uno crea el almacén, otro arranca con la app ya abierta), así que no se pueden repartir uno por runner: los que dependen del anterior fallan con "elemento no encontrado". Se parte en cadenas que conservan el orden interno y se lanzan en paralelo; en Clave son [persistente → propio] y [claro → oscuro]. Medido el 15 de diciembre: los cuatro flujos seguidos costaban 4 min 13 s y el paso del emulador 5,5 min; en dos cadenas el paso baja a 3,5 min por cadena y la corrida entera de 12,2 a 10,5 min. Dos cosas que se probaron y no sirven: la imagen ATD deja la pantalla negra y los flujos visuales no encuentran el texto, y la caché del AVD se restaura pero el emulador se crea de nuevo en cada job, así que el arranque sigue en ~25 s.

R36. Toda lectura de pantalla y todo toque del emulador llevan tope de tiempo. Si el emulador se atasca, el paso falla y sigue; nunca se queda esperando para siempre. (Hoy dos corridas se colgaron por esto.)

R37. La captura no depende de una carpeta que pueda no existir: se saca con adb y, si no hay nada, la corrida sigue y lo deja escrito, en vez de reventar el paso.

R38. Cuando se prueben avisos, el emulador va con la imagen que trae los servicios de Google. La imagen sin servicios no puede recibir avisos, y probar ahí da verde falso.

Probado y descartado el 15 de diciembre en la suite de dieciséis flujos de Clave. Se intentó el mismo corte: [persistente → claro → oscuro] en una cadena y el resto en otra. Salió rojo: arranque-claro y arranque-oscuro necesitan lo que deja persistente-propio, así que la cadena corta no se sostiene y no hay corte posible en esa suite. La mejora de cadenas solo aplica a suites de flujos independientes, como la de cuatro. La rama pruebas-cadenas-16 quedó sin fusionar y la principal sigue con cadena única.

Registro del 15 de diciembre de 2026 · tubería de pruebas de Clave.

- Síntoma: la corrida tardaba 12,2 min y el emulador era el cuello, con 4 min 13 s solo en los cuatro flujos.

- Causa: los cuatro flujos iban seguidos en un solo emulador.

- Solución: dos cadenas en paralelo, y el script de pruebas acepta el nombre de los flujos que debe correr.

- Archivos: .github/workflows/apk.yml y ci/prueba-maestro.sh, rama pruebas-paralelas.

- Medido: corrida 12,2 → 10,5 min; paso del emulador 5,5 → 3,5 min por cadena.

- Build: corrida 49702808736.

8. Pendiente, no cerrado el 13 de diciembre

No está hecho. Si se retoma, se hace con su prueba y su captura.

**Calendario**

• 9 escudos que faltan (Real Cundinamarca, Fortaleza, Osasuna, Tavernes, Viking, y los sub-17 de Colombia, Egipto y Japón) y 57 fotos de estadio repartidas en 27 estadios.

• Tabla de los 42 clubes que no están en el APK, con su estadio y su ciudad.

• El círculo de los tres puntos se ve flojo sobre el cielo casi blanco del estadio.

• La portada de la ficha va por porcentaje del alto de pantalla (48 %). Falta que se dimensione por el alto que deje el bloque de texto, para que no dependa del teléfono.

**Notas**

• Tres de los cinco arreglos del video de 1:59: selección continua dentro de cada color, el teclado que no sube al tocar una imagen más el botón "Adjuntar", y mover un elemento a otra carpeta, incluidas las notas de voz.

• Los 21 iconos de la barra que faltan frente a los 34 de la app de referencia.

• El menú de color todavía no escribe los nombres (Roja, Naranja, Amarillo, Azul, Verde, Rosa, Púrpura, Gris, Sin fondo).

• Dos instrucciones del propio Toby se contradicen y falta su decisión: a las 4:48 pidió que el segundo toque del resaltador solo cerrara y no apagara; a las 6:15 pidió que apagara. Hoy está como la segunda.

• El bloque plegable nace vacío desde la 0.55, pero el video nuevo sugiere que el "Título" del bloque es donde se escribe el título. Falta decidirlo.

• El APK con la barra nueva y el resaltador está probado y sin publicar: espera un sí explícito para ese APK. La 0.57 sigue siendo la única versión en el enlace.

**Recordatorios**

• El APK no está publicado.

• El menú de cuatro desde la tarjeta pequeña y la prueba de la alarma con la app cerrada quedaron en corrida, sin captura confirmada.

**Panel Mi Espacio**

• La caché del service worker queda con 0 entradas porque la escritura no se cuelga de `event.waitUntil`: cada apertura vuelve a bajar todas las imágenes, 18.975 peticiones al día, el 38 % del gasto.

• Los estáticos (js y css) se piden primero a la red; pasarlos a "primero la copia y se refresca detrás" ahorra casi todo ese 17,5 %.

• El freno de `/api/ping` de 8 segundos a 5 minutos, y no pedirlo con la pestaña oculta.

• Las imágenes del Manchester City que no cargan y el botón verde de arriba a la derecha, que se ve grande: pedidos a las 7:20, en arreglo.

• La clave del panel cambió y la sesión de Toby quedó caducada: el panel está en la pantalla de "Escribe tu clave" hasta que vuelva a entrar.

Esta misma base está en el repositorio de Notas, en BASE-DE-ARREGLOS.md (main). Si cambia una regla, se cambia en los dos sitios.
