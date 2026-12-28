# Spike · lector de notificaciones de Yape

APK mínimo de la fase 1 (viabilidad) para ver qué trae de verdad la notificación de un pago de Yape. **No es el código definitivo:** se tira cuando acabe el spike.

Escucha todas las notificaciones del celular y registra solo las de Yape: la app que la publica, el título, el texto, todos los campos extra y la hora. Las de otras apps se descartan sin guardar nada. También registra sus propias notificaciones de prueba, marcadas con `"es_prueba": true`.

Reconoce Yape por su paquete conocido (`com.bcp.innovacxion.yapeapp`) y, por si fuera otro, por cualquier app del lanzador que se llame "Yape". El registro se guarda en JSON Lines, una notificación por línea, en el almacenamiento privado de la app.

## Compilar

Hace falta el JDK 17 o superior y el SDK de Android (`ANDROID_HOME`).

```
cd spike/lector-yape
./gradlew assembleDebug
```

El APK queda en `app/build/outputs/apk/debug/app-debug.apk`.

## Instalar en el celular

### Opción A · por USB con adb (recomendada)
Con adb, Android no bloquea el permiso de acceso a notificaciones.

1. En el celular, activa la depuración por USB:
   - entra en Ajustes → Acerca del teléfono y toca 7 veces "Número de compilación";
   - entra en Opciones de desarrollador y activa "Depuración por USB".
2. Conéctalo por USB a este equipo y acepta el aviso "¿Permitir depuración por USB?".
3. Comprueba que aparece como `device`: `adb devices`.
4. Instala el APK: `adb install -r app/build/outputs/apk/debug/app-debug.apk`.
5. Da el permiso desde la app (botón "Dar acceso a notificaciones" y activa "Spike lector Yape") o por adb:
   `adb shell cmd notification allow_listener spike.lectoryape/spike.lectoryape.YapeListenerService`

### Opción B · copiando el APK
1. Pasa `app-debug.apk` al celular y ábrelo. Android te pedirá permitir "instalar apps desconocidas" a la app desde la que lo abres.
2. En Android 13 o superior, el acceso a notificaciones sale bloqueado para las apps instaladas así. Desbloquéalo en Ajustes → Apps → Spike lector Yape → menú ⋮ → "Permitir ajustes restringidos" (pide tu PIN o huella).
3. Abre la app, pulsa "Dar acceso a notificaciones" y activa "Spike lector Yape".

## Comprobar que funciona
La pantalla tiene que decir:
- Acceso a notificaciones: concedido.
- Servicio: conectado.
- Yape detectado: el paquete de Yape. Si dice "no encontrado", avísame antes de seguir.

Pulsa "Enviar notificación de prueba" y comprueba que aparece abajo con `"es_prueba": true`. Fíjate si el texto llega completo, con el código 482, o tapado: desde Android 15, el sistema puede ocultar los códigos de un solo uso a las apps que leen notificaciones.

## Las pruebas con Yape
Envíate 3–5 yapes de S/ 1 desde otra cuenta, en situaciones distintas:

1. Con la pantalla bloqueada.
2. Con el celular en uso, con otra app abierta.
3. Con Yape abierto.
4. Dos seguidos, rápido, para ver si Yape agrupa o actualiza la notificación.
5. Con un mensaje, si Yape deja añadirlo.

Después, comprueba en el registro que aparecen los yapes. Puedes borrar las notificaciones del celular cuando quieras: el spike también registra cuándo se eliminan.

## Sacar el registro
- **Por USB:** con el celular conectado, ejecuta
  `adb exec-out run-as spike.lectoryape cat files/notificaciones-yape.jsonl > notificaciones-yape.jsonl`.
  También puedes dejarlo conectado y lo saco yo.
- **Exportar a Descargas:** el botón deja `notificaciones-yape-<fecha>.json` en la carpeta Descargas del celular.
- **Compartir registro:** el botón lo envía como texto a la app que elijas.

El registro lleva los nombres reales de quienes pagan. No lo subas al repositorio: el `.gitignore` del spike ya lo excluye.

## Desinstalar
`adb uninstall spike.lectoryape`, o desde Ajustes → Apps.
