<!-- status: approved 2026-12-26 · seal c61739e62623 -->
# Business processes · svc-lector-notificaciones

How the business works, so the client (or you, later on) can see it at a glance. It belongs to the BRD level: it talks about roles and steps, not about screens or user stories. The roles are the ones in "Stakeholders" of the BRD.

Each process has its BPMN diagram in `docs/processes/`: the `.bpmn` is the editable source (Camunda Modeler or bpmn.io) and the `.svg` is the picture you show. The AI reads the text of this document, not the diagram.

En las tablas, "Yo" es el dueño del negocio y autor del BRD, y "Lector" es la app de este proyecto (Lector de pagos Yape). El servidor y el sistema de pedidos son otros sistemas: sus pasos aparecen para ver el proceso entero, pero no se construyen aquí.

## Confirmar un pedido pagado con Yape

Serves: BR-01, BR-02, BR-03, BR-04, BR-05, BR-06, BR-07

Que cada pago recibido por Yape llegue solo al servidor con sus datos, para que el sistema de pedidos confirme el pedido por su código de seguridad, sin que nadie revise el celular.

### How it is done today
El cliente paga su pedido por Yape. Yo reviso a mano en el celular si llegó el pago y, si llegó, confirmo el pedido. Con unos 100 pagos al día es lento y muy tedioso, y cada pedido espera hasta que lo reviso.

### How it will be done

| Step | Role | What they do | System |
|---|---|---|---|
| 1 | Cliente | Paga su pedido por Yape y da el código de seguridad del pago | no |
| 2 | Yape | Muestra en el celular del negocio la notificación del pago recibido | no |
| 3 | Lector | Comprueba que la notificación la publica Yape y que es un pago recibido; cualquier otra la descarta sin guardar nada | sí |
| 4 | Lector | Extrae el nombre del pagador (recortado), el monto en soles, el código de seguridad y la hora en que llegó la notificación | sí |
| 5 | Lector | Guarda el pago en el celular, haya o no internet, donde se conserva 30 días | sí |
| 6 | Lector | Envía el pago al servidor | sí |
| 7 | Lector | Si el envío falla, lo reintenta; si sigue fallando, me avisa en el celular y el pago queda pendiente de enviar | sí |
| 8 | Servidor | Guarda el pago | no |
| 9 | Sistema de pedidos | Consulta al servidor si existe un pago con el código de seguridad del pedido | no |
| 10 | Sistema de pedidos | Si existe, confirma el pedido; si no, lo deja pendiente | no |

En cualquier momento puedo abrir la pantalla del Lector para ver si está escuchando y qué pagos ha captado, con su estado de envío. Los pagos se borran solos del celular a los 30 días, salvo los que siguen pendientes de enviar.

### Exceptions
- **La notificación es de otra app, o es de Yape pero no es un pago recibido:** se descarta al momento, sin guardar ni enviar nada.
- **Es un pago de Yape pero su texto no se puede interpretar** (por ejemplo, porque Yape cambió el formato): se guarda su texto marcado como "no interpretado" y se muestra en la lista. Lo reviso yo y se corrige la regla de extracción.
- **La misma notificación llega dos veces o se actualiza:** se registra un solo pago y se envía una sola vez.
- **No hay internet o el servidor no responde:** el pago queda guardado en el celular como pendiente de enviar y se reintenta. Si sigue fallando, el Lector me avisa en el celular. Cuántos reintentos, cada cuánto y qué pasa después del aviso se decide en el diseño.
- **Un pago pendiente de enviar cumple 30 días:** no se borra hasta que se envía.
- **El permiso de acceso a notificaciones está desactivado, o Android cerró el Lector:** no se capta nada. La pantalla muestra que no está escuchando, y yo lo vuelvo a activar.
- **El celular estuvo apagado o sin batería:** esos pagos no se captan (hueco aceptado). Los reviso yo a mano en Yape.
- **El sistema de pedidos no encuentra el pago, o encuentra varios con el mismo código:** el pedido queda pendiente. Lo resuelve el sistema de pedidos, fuera de este proyecto, combinando el código con el monto y la hora.

### Diagram
![Confirmar un pedido pagado con Yape](processes/confirmar-pedido-pagado-con-yape.svg)

Source: `docs/processes/confirmar-pedido-pagado-con-yape.bpmn`.
