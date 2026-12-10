# ADR006 · Tecnologia del frontend

**Stato:** Accettato (2026-12-10): **A. React + Vite**
**Requisiti:** FR1, FR11, FR12, FR13, FR15 (dibattito in diretta), FR16, FR17, NFR3 (messaggio a schermo entro 1 s), NFR28 (setup < 10 min)
**Data:** 2026-12-09

## Contesto e vincoli

Il team ha scelto di fare una **webapp**: è più immediata da usare e più comune per gli utenti rispetto a un'app desktop o a riga di comando. Il backend è in Java/Spring.

Il frontend deve:
- gestire form classici: creazione della sessione, upload dei documenti, revisione dell'ADR;
- mostrare **il dibattito in diretta**: chi parla, a chi risponde, quale fonte usa, e i token consumati. Ogni messaggio deve comparire entro 1 secondo (NFR3) tramite WebSocket o SSE, come previsto nello schema.

La vista live è la parte più impegnativa ed è quella che pesa di più nella scelta.

## Alternative considerate

| Alternativa | Pro | Contro |
| :-- | :-- | :-- |
| **A. React + Vite** (SPA in `frontend/`) | Lo standard di fatto, con molta documentazione e molti componenti pronti. Gestisce bene una UI che si aggiorna in continuo (lista dei messaggi, contatori, stato dei giri). Netta separazione tra API REST e UI. | Un secondo progetto, con Node e npm, e un secondo container. Richiede conoscere JS/TS. Si duplicano i tipi dei messaggi tra Java e TS (mitigabile generandoli dallo schema JSON di NFR1). |
| **B. Thymeleaf + HTMX** (viste dentro Spring) | Tutto in Java/Spring: un solo progetto, un solo build, un solo container. HTMX supporta SSE in modo nativo. Il più veloce da avviare. | Diventa scomodo se la UI cresce, ad esempio con filtri, grafici o stato complesso lato client. È un ecosistema meno diffuso. |
| C. Angular / Vue / Svelte | Validi quanto React | Nessun vantaggio specifico per noi rispetto ad A, ed esistono meno esempi da cui partire |

## Scelta e motivazione

**Decisione del team (2026-12-10): A, React + Vite.** Il frontend ha un responsabile dedicato (area 4 di [user-stories.md](../user-stories.md)). La vista live del dibattito è un criterio di valutazione, quindi conviene la tecnologia che gestisce meglio un'interfaccia che si aggiorna in continuo.

I criteri usati per scegliere tra le due opzioni:

- **A (React + Vite)** se almeno una persona conosce già JavaScript o TypeScript. È più adatta a una vista live ricca e regge meglio la crescita dell'interfaccia (storico, export, grafici dei token).
- **B (Thymeleaf + HTMX)** se il team conosce solo Java e vuole arrivare prima a una demo funzionante. È la più semplice per NFR28.

In tutti e due i casi il backend espone gli stessi endpoint REST e lo stesso stream SSE, quindi passare da B ad A in seguito non richiede di riscrivere il backend.

## Conseguenze

- **Con A:** cartella `frontend/` con il proprio Dockerfile, CORS o proxy di Vite in sviluppo, e i tipi TS generati dallo schema dei messaggi.
- **Con B:** `frontend/` resta vuota ([ADR003](ADR003-struttura-repository.md)), si aggiunge lo starter Thymeleaf e HTMX si carica come singolo file JS.

## Quando riesaminare la decisione

Con B: quando la UI richiede uno stato client complesso. Con A: se il costo di mantenere due build supera il beneficio, ad esempio perché nessuno nel team lavora sul frontend.
