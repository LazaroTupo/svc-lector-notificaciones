<!-- status: draft -->
# Feasibility · svc-lector-notificaciones

Your internal study to decide whether to go ahead. It is not shown to the client: what the client signs is the proposal, which takes the effort and the timeline from here. It is done with the approved BRD, so the estimate is rough; the analysis refines it.

## Estimate
Horas de mi tiempo, trabajando como marca el marco: Claude Code escribe los documentos y el código, y yo decido, reviso y pruebo en el celular del negocio.

Confirmado el 2026-12-26:
- **Experiencia:** intermedia en Kotlin y Android.
- **Dedicación:** completa, 5 h al día.
- **Celular:** con la última versión vigente de Android. La marca y el modelo no se deciden por ahora.
- **Pruebas reales:** puedo instalar APKs de prueba en el celular y enviarme yapes desde otra cuenta cuando haga falta.

Comprobado en este equipo el 2026-12-26:
- **Java:** JDK 21, instalado con mise.
- **Android SDK** en `~/Android/Sdk`, con `ANDROID_HOME` configurado:
  - plataformas 36 y 36.1;
  - build-tools 35 y 36.1;
  - `cmdline-tools` y `platform-tools` (adb);
  - emulador con dos dispositivos virtuales (Pixel 7 Pro).
- **Sin Android Studio ni Gradle global:** no hacen falta, se compila con el wrapper de Gradle del proyecto.
- **Ningún celular conectado por adb** en este momento.

| Part of the scope | Estimate | Actual | Notes |
|---|---|---|---|
| Spike: notificaciones reales de Yape | 3 h | | APK mínimo que registra las notificaciones de Yape (aplicación que la publica, título, texto, campos extra y hora), instalado en el celular del negocio. Se reciben 3–5 yapes de prueba y se documenta la estructura. Decide si se sigue (ver Decision) |
| Análisis y diseño (fases 2 y 3) | 6 h | | Funcionalidades con sus historias, NFR, estrategia de pruebas, arquitectura, ADR del stack y formato provisional del envío |
| Base de la app | 4 h | | Proyecto Gradle con Kotlin contra la última API de Android (si su plataforma no está instalada, se añade con `sdkmanager`), firma del APK, permiso de acceso a notificaciones y base de datos local |
| BR-01 · Escuchar y filtrar las notificaciones de Yape | 5 h | | Servicio de escucha de Android, filtro por la aplicación de Yape y por "pago recibido", y reconexión del servicio cuando Android lo corta |
| BR-02 · Extraer nombre, monto, código y hora | 5 h | | Intérprete del texto, probado con las muestras reales del spike, pagos "no interpretados" y duplicados. Depende del spike |
| BR-04 · Guardar 30 días | 3 h | | Guardado local sin red y borrado periódico de los pagos enviados con más de 30 días, sin tocar los pendientes |
| BR-05 · No guardar nada de otras apps | 1 h | | Pruebas de que lo descartado no deja rastro: ni en la base de datos ni en los registros de la app |
| BR-06 · Pantalla de estado y lista de pagos | 5 h | | Si está escuchando y si tiene el permiso, guía para excluirla de la optimización de batería, y lista de pagos con su estado de envío |
| BR-03 · Envío al servidor | 4 h | | Un envío por pago con el formato que se acuerde. Mientras el servidor real no exista, se prueba contra un servidor de prueba local |
| BR-07 · Reintentos y aviso | 3 h | | Reintentos con espera creciente y aviso en el celular cuando se agotan |
| Pruebas, integración y publicación (fases 5 y 6) | 6 h | | Pruebas automáticas del intérprete, el filtro y la retención; pasada con yapes reales en el celular; APK firmado y CHANGELOG |
| **Total** | **45 h** | | Con un 20 % de margen: 54 h |

## Timeline
Sin fecha fija (el BRD no la tiene). Con dedicación completa: 5 h al día, de lunes a viernes, empezando el lunes 28 de diciembre de 2026 y sin trabajar el 1 de enero. Hitos, con las horas acumuladas y el día aproximado:

1. **Spike, análisis y diseño:** 9 h, hacia el 29 de diciembre.
2. **Captura y extracción** (base, BR-01, BR-02 y BR-05): cada yape recibido queda registrado con sus datos. 24 h, hacia el 4 de enero de 2027.
3. **Almacenamiento y pantalla** (BR-04 y BR-06): la prioridad actual, útil aunque el servidor no exista todavía. 32 h, hacia el 6 de enero.
4. **Envío con reintentos y aviso** (BR-03 y BR-07), contra un servidor de prueba. 39 h, hacia el 7 de enero.
5. **Pruebas y publicación de la 1.0:** 45 h, hacia el 8 de enero.

- **Con el margen del 20 %** (54 h), la 1.0 se publica hacia el 12 de enero de 2027.
- **A este ritmo, el plazo lo marcan las esperas, no las horas:** que yo revise y apruebe cada fase, y tener a mano el celular y los yapes de prueba cuando toca.

Los criterios de éxito 2 (el servidor recibe el pago) y 5 (1 semana de uso real) dependen de que existan el servidor y el sistema de pedidos, que están fuera de este proyecto. Si al publicar la 1.0 todavía no existen, el proyecto queda construido pero sin validar hasta entonces. En qué versión entra el envío se decide en el plan de versiones (fase 2).

## Delivery risks
- **La notificación de Yape no trae el código de seguridad**, o lo trae ofuscado o cortado. Es el riesgo que decide el proyecto, porque los pedidos se confirman por ese código. Lo resuelve el spike antes de seguir. Si no está, se replantea con el monto, la hora y el nombre, o se para.
- **Las notificaciones reales solo existen en el celular del negocio.** El emulador no tiene la cuenta de Yape, así que el spike y la pasada final necesitan ese celular y yapes de prueba enviados desde otra cuenta. Las pruebas automáticas usan las muestras grabadas en el spike.
- **Permiso bloqueado en Android 13 o superior.** A una app instalada desde un APK descargado, Android le bloquea el acceso a notificaciones hasta que se permiten los "ajustes restringidos" en la información de la app. No cambia horas, pero tiene que estar en la guía de instalación.
- **El fabricante del celular cierra apps en segundo plano** (Xiaomi, Huawei y otros lo hacen mucho). La marca y el modelo todavía no se conocen. Si el celular elegido es de uno de esos fabricantes, mantener vivo el servicio puede costar 2–4 h más de ajustes y pruebas.
- **Lo nuevo es el servicio de escucha de notificaciones.** Con experiencia intermedia en Kotlin y Android, la base de la app no preocupa. Lo menos conocido es el servicio de escucha y sus restricciones (el permiso restringido y el segundo plano), y por eso el spike va primero.
- **El servidor no existe todavía.** El envío se construye contra un servidor de prueba, y el formato real puede obligar a retocarlo (1–2 h) cuando el servidor esté listo.
- **Yape cambia el formato de sus notificaciones** durante el desarrollo. Se detecta porque las pruebas usan muestras reales, y el intérprete vive en un solo punto.
- **Disponibilidad:** con dedicación completa no es un riesgo. Lo que puede frenar el proyecto es lo que no depende de mí: el servidor y el sistema de pedidos.

## Cost and value
- **Coste:** unas 45 h de mi tiempo (54 h con margen), unas dos semanas a tiempo completo. Cero soles en software: el SDK de Android y las librerías son libres, y el celular ya lo tengo. Los yapes de prueba son de S/ 1 entre cuentas mías.
- **Alternativa:** cobrar Yape a través de una pasarela de pagos que confirme los pagos por API. Funciona sin depender del texto de las notificaciones, pero cobra una comisión por cada pago y cambia cómo pagan los clientes.
- **Valor:** dejar de revisar a mano unos 100 pagos al día. Por ejemplo, si cada revisión lleva medio minuto, son unos 50 minutos diarios. Los pedidos se confirman en cuanto llega el pago, sin esperar a que yo lo mire.

## Decision
**Seguir (go), con el alcance de la 1.0 del BRD, a condición de que el spike salga bien.** Técnicamente no hay bloqueos conocidos:
- Android permite leer las notificaciones de otras apps con el permiso de acceso a notificaciones;
- el equipo ya tiene SDK, build-tools y JDK;
- guardar sin red, reintentar y avisar son piezas estándar de Android.

La única incógnita que puede tumbar el proyecto es qué trae la notificación de Yape. Por eso el spike (3 h) se hace ahora, en la fase 1, antes de aprobar esta decisión:
- **Si la notificación trae el código de seguridad y el monto legibles:** go.
- **Si no trae el código:** se replantea el BRD (confirmar por monto, hora y nombre) o se para.
