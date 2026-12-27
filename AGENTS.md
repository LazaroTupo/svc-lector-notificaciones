# svc-lector-notificaciones · context for the AI

## What it is
Lector de pagos Yape: app Android para un solo celular, instalada por APK, que escucha las notificaciones, se queda solo con las de pagos recibidos en Yape y extrae el nombre del pagador (recortado, tal como lo muestra Yape), el monto en soles, el código de seguridad y la hora de llegada. Guarda cada pago en el celular 30 días y lo envía a un servidor, con reintentos y un aviso en el celular si sigue fallando. En el servidor, otro sistema confirma los pedidos por el código de seguridad. Detalle en `docs/brd.md`.

Hechos que lo condicionan todo:
- Solo Android: iOS no deja que una app lea las notificaciones de otras.
- Lo único que hace es escuchar las notificaciones de Yape. Las de otras apps se descartan al momento, sin guardar ni enviar nada.
- El servidor receptor y la API que consulta el sistema de pedidos son otros sistemas: no se construyen aquí. El servidor aún no existe, así que la prioridad es el almacenamiento en el celular.
- Un pago pendiente de enviar no se borra al cumplir 30 días: solo se borran los ya enviados.
- La estructura real de la notificación de Yape (título, texto, campos ofuscados) aún no se conoce: se documenta con pruebas reales en la fase 1. No inventar formatos ni ejemplos.
- La moneda es siempre el sol (S/). Yape solo notifica los pagos recibidos, no los enviados.
- Se apunta a la última versión vigente de Android. La marca y el modelo del celular aún no se conocen.

## Stack
Propuesto, pendiente del ADR `docs/adr/0001-stack.md` (fase 3):
- Kotlin, app Android nativa.
- El servicio de Android para escuchar notificaciones (NotificationListenerService), con el permiso de acceso a notificaciones.
- El almacenamiento en el celular y la forma de envío al servidor se deciden en el diseño.

## Commands

| To | Command |
|---|---|
| Install | pending |
| Run locally | pending |
| Test | pending |

## Where things are

| You need to know | Read |
|---|---|
| What the business needs and what will not be done | `docs/brd.md` |
| What the software must do | `docs/requirements/` (features with their FRs and user stories, and the NFRs) |
| How the pieces fit together | `docs/architecture.md` |
| Why something was chosen | `docs/adr/` |
| What was asked and when | `docs/requests/` |
| Which folder does what | `docs/repo-map.md` |
| Phase, version plan, backlog and validation | `ROADMAP.md` |
| What a term, acronym or ID means | `quoralfw glossary <term>` |

## Rules
1. The AI proposes and the user decides. Never approve on your own: approve only when the user tells you to, and only with `quoralfw approve` (Claude Code asks the user to confirm). Never write `status: approved` by hand.
2. Do not write the code of a feature until it meets the DoR (the ROADMAP says "Ready").
3. When a technical decision is made in the chat, create its ADR with `quoralfw add . adr "<title>"` and fill it in. When someone else asks for something or what was agreed changes, create its request with `add . request "<title>"`. A fix released as a version of its own carries a request that the user approves first (a maintenance version: propose it when the status reports libraries with known vulnerabilities). A small fix that rides along with another version, or an internal improvement that changes nothing agreed, needs no request: write it in the CHANGELOG.
4. To know what has to be built, read the BRD and the features: they describe how things are now. Requests are history: open them only to find out who asked for something and why.
5. When a commit finishes a user story, end its message with `Closes: US-NN`. That is how the framework knows a feature is built. Commits never credit the AI: no `Co-Authored-By` line for it.
6. Read `docs/repo-map.md` before opening folders; if you have to explore, use a subagent.
7. Do not read `node_modules/`, `dist/`, `build/` or `*.sql` dumps.
8. Hooks run the framework for you: the session starts with the project status; approving a document asks the user first, writing an approval by hand or a secret into a file is refused; editing a document shows you its validation errors; every commit is checked for secrets and errors, and `Closes: US-NN` is only accepted when its feature is Ready. Fix what they report. If the hooks are not installed, run `quoralfw check .` yourself.
   If you edit an approved document, its approval stops counting: tell the user it needs approving again.
9. Before closing a session, update "What works and what is next" in `ROADMAP.md`.
10. Design skills (Hallmark, Taste and the like) work in their own folders, which git ignores. When the user confirms a direction, put its palette, typography and shapes in `docs/ui/style-guide.md` and export the final mockups to `docs/ui/mockups/`, one image per screen and width.
11. At the start of a session, propose the next step the status gives you, with its prompt; do not wait to be asked.
