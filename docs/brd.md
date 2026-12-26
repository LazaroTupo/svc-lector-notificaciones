<!-- status: approved 2026-12-26 · seal d3876d3b7850 -->
# BRD · svc-lector-notificaciones

What the business needs and why. With a client, the client approves it too (`quoralfw approve docs/brd.md --by "<name>"`). It is a living document: when a request that changes it is approved, it is updated here and the request remains as the record of the change.

## Problem and current situation
Tengo un negocio que cobra sus pedidos por Yape, unos 100 pagos al día. Hoy, para confirmar cada pedido, reviso a mano en el celular si llegó el pago. Con ese volumen es lento y muy tedioso, y cada pedido espera hasta que lo reviso.

Ningún sistema se entera de los pagos: el único aviso es la notificación que Yape muestra en el celular del negocio. Yape solo avisa en el celular de los pagos recibidos, no de los que se envían.

Lo que necesito de verdad es que cada pago recibido por Yape llegue solo a mi servidor, con su código de seguridad y demás datos, para que mi sistema de pedidos confirme el pedido sin que yo revise nada.

## Stakeholders

| Role | Who | What they care about |
|---|---|---|
| Dueño del negocio y autor | Yo | Dejar de revisar a mano los pagos y que los pedidos se confirmen solos |
| Clientes del negocio | Quienes pagan sus pedidos por Yape | Que su pedido se confirme en cuanto pagan |
| Servidor receptor | Otro sistema mío | Recibir cada pago con todos sus datos, una sola vez |
| Sistema de pedidos | Otro sistema mío, que consulta el servidor por API | Saber si existe el pago con el código de seguridad que dio el cliente |
| Dependencia externa | App Yape, en el celular del negocio | Que solo se lean las notificaciones que publica, sin tocar la app ni la cuenta |

## Objectives
1. Confirmar los pedidos sin revisar Yape a mano: 0 revisiones manuales para los unos 100 pagos diarios, salvo los que lleguen con el celular apagado.
2. Cada pago recibido en Yape con el celular encendido genera 1 registro con nombre, monto, código de seguridad y hora, sin que nadie intervenga.
3. Cada pago llega al servidor 1 sola vez: se envía en cuanto llega su notificación, se reintenta si falla y, si sigue fallando, me avisa.
4. Se guardan o envían 0 datos de las notificaciones de otras aplicaciones.
5. Cada pago se conserva 30 días en el celular.

## Scope: what it WILL do
De más a menos importante, en la versión 1.0:

1. **Escuchar las notificaciones** del celular y quedarse solo con las de pagos recibidos en Yape. Las demás se descartan al momento, sin guardar ni enviar nada.
2. **Extraer los datos** de cada pago: el nombre del pagador (recortado, tal como lo muestra Yape), el monto en soles, el código de seguridad y la hora en que llegó la notificación. Si las pruebas muestran que la notificación trae algún dato más, se extrae también.
3. **Guardar cada pago en el celular**, también sin internet, y conservarlo 30 días. Pasado ese plazo se borra solo, salvo que siga pendiente de enviar.
4. **Enviar cada pago al servidor** en cuanto llega su notificación. Si el envío falla, se reintenta; si sigue fallando, me avisa en el celular y el pago queda pendiente de enviar.
5. **Una pantalla muy sencilla** que muestre si el lector está escuchando y la lista de pagos captados, con su estado de envío.

Por ahora la prioridad es dejar resuelto cómo se guardan los pagos en el celular. El envío se conecta cuando el servidor esté listo; en qué versión entra se decide en el plan de versiones (fase 2).

## Out of scope: what it will NOT do
- **El servidor receptor y la API** con la que el sistema de pedidos consulta los pagos: son otros sistemas y quedan fuera de este proyecto.
- **Guardar los pagos en el celular más de 30 días.**
- **Confirmar pedidos:** lo hace el sistema de pedidos. Esta app no conoce los pedidos.
- **iPhone:** iOS no deja que una app lea las notificaciones de otras.
- **Plin, bancos y otras billeteras:** de Plin no se conoce cómo notifica, y los bancos avisan por correo, que no interesa.
- **Pagos enviados:** Yape no los notifica en el celular.
- **Otra moneda que no sea el sol.**
- **Llamar a un webhook de otro sistema:** está por verse. Si se decide, entra con una request.
- **Publicar en Google Play:** se instala desde un APK.
- **PIN, huella o cuentas de usuario,** ni varios celulares o varios usuarios.
- **Recuperar los pagos que llegaron con el celular apagado o sin batería:** es un hueco aceptado.
- **Conciliar con los movimientos de Yape o del banco,** cobrar, pagar o tocar la app de Yape.

## Business requirements

| ID | Business requirement |
|---|---|
| BR-01 | Enterarse automáticamente de cada pago recibido por Yape, sin revisar el celular a mano |
| BR-02 | Tener de cada pago el nombre del pagador, el monto, el código de seguridad y la hora en que llegó |
| BR-03 | Que cada pago llegue al servidor en cuanto se recibe, reintentando si falla, para que el sistema de pedidos confirme el pedido por su código de seguridad |
| BR-04 | Conservar en el celular los pagos captados durante 30 días, aunque no haya internet |
| BR-05 | No guardar ni enviar nada de las notificaciones de otras aplicaciones |
| BR-06 | Saber si el lector está funcionando y ver los pagos que ha captado |
| BR-07 | Enterarme cuando un pago no se pudo enviar al servidor después de los reintentos |

## Assumptions
Los confirmo yo con notificaciones reales en la fase 1 (viabilidad):

- **Qué notifica Yape:** solo los pagos recibidos, no los enviados.
- **Qué trae la notificación:** el nombre recortado del pagador, el monto y el código de seguridad, en su texto. La estructura exacta (título, texto, campos, partes ofuscadas) aún no se conoce y se documenta con las pruebas.
- **De dónde viene:** las notificaciones de Yape se reconocen por la aplicación que las publica, no solo por su texto.
- **Dónde se instala:** en el mismo celular que tiene la cuenta de Yape del negocio, con las notificaciones de Yape activadas.
- **Versión de Android:** la del celular del negocio, por confirmar.

Los confirmo yo en el diseño:

- **El cliente da el código de seguridad de su yape** al hacer su pedido, y así lo recibe el sistema de pedidos.
- **El servidor receptor** aceptará un envío por cada pago. Su dirección y el formato del envío se acuerdan cuando esté listo.
- **Los reintentos:** cuántos, cada cuánto, cómo es el aviso y qué pasa con un pago después del aviso (si se vuelve a intentar más tarde o lo reenvío yo) se deciden en el diseño.

## Constraints
- **Plataforma:** solo Android, en un único celular: el del negocio.
- **Lenguaje:** Kotlin.
- **Instalación:** APK instalado a mano, sin Google Play.
- **Alcance:** solo Yape y solo pagos recibidos. La moneda es siempre el sol.
- **Privacidad:** las notificaciones de otras apps se descartan sin guardar nada. Los datos de los pagos se quedan solo conmigo (en el celular y en mi servidor). En el celular se conservan 30 días.
- **Sin internet:** el lector tiene que seguir captando y guardando pagos.
- **Envío:** al servidor, con reintentos; si sigue fallando, aviso en el celular.
- **Acceso:** sin PIN ni huella.
- **Plazo y presupuesto:** no definidos.

## Risks
- **Yape cambia el texto de sus notificaciones y la extracción falla.** La interpretación del texto vive en un solo punto, para corregirla rápido. Si una notificación de pago de Yape no se puede interpretar, se guarda su texto marcada como "no interpretada", para no perder el pago.
- **Android o el fabricante del celular cierra el lector en segundo plano** para ahorrar batería, y se pierden pagos sin saberlo. Se pide excluirlo de la optimización de batería, y la pantalla muestra si está escuchando.
- **Varios pagos comparten código de seguridad.** Si el código es corto, con unos 100 pagos al día se repetirá, y el sistema de pedidos podría confirmar el pedido equivocado. Se envía siempre el código junto con el monto, la hora y el nombre, para que la consulta los combine.
- **Otra app publica una notificación que imita a Yape.** Se filtra por la aplicación que publica la notificación, nunca solo por su texto.
- **El mismo pago se registra dos veces,** porque Android vuelve a publicar o actualiza la misma notificación. Se detectan los duplicados antes de guardar y enviar.
- **El celular se queda sin internet o el servidor no responde.** El pago queda guardado en el celular como pendiente de enviar y se reintenta. Si sigue fallando, me avisa en el celular.
- **Un pago pendiente de enviar cumple 30 días** y se borraría sin haber llegado al servidor. Ningún pago pendiente de enviar se borra hasta que se envía.
- **El celular está apagado o sin batería.** Esos pagos no se captan (hueco aceptado) y los reviso a mano en Yape.

## Success criteria
1. Al recibir un yape de prueba, el pago aparece en la lista del celular con su nombre, monto, código de seguridad y hora, sin tocar nada.
2. El servidor recibe ese mismo pago, una sola vez, en cuanto llega la notificación.
3. Con el celular sin internet, el pago queda guardado en el celular como pendiente de enviar y se reintenta. Si tras los reintentos no se pudo enviar, recibo un aviso en el celular.
4. Una notificación de otra app, por ejemplo WhatsApp, no se guarda ni se envía.
5. Durante 1 semana de uso real confirmo los pedidos sin abrir Yape para revisar pagos.
