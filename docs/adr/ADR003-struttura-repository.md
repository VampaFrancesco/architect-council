# ADR003 · Struttura del repository

**Stato:** Accettato (2026-12-09)
**Requisiti:** NFR19 (validità sperimentale), NFR28 (setup con Docker Compose)
**Data:** 2026-12-09

## Contesto e vincoli

Il progetto è una webapp con backend Java (Spring Boot) e frontend ancora da scegliere ([ADR006](ADR006-frontend.md)).
Comprende anche un modulo offline di valutazione: benchmark, baseline ed esperimenti A e B.
Al momento della decisione l'applicazione Spring si trovava nella radice del repository (`pom.xml`, `src/`).

Lo schema in [architettura.md](../architettura.md) propone questa struttura:

```text
backend/   frontend/   docs/   evaluation/   docker-compose.yml   README.md
```

Vincoli:
- NFR28: chi non ha mai visto il progetto deve avviarlo in meno di 10 minuti con `docker compose up`.
- NFR19: gli scenari di test non devono mai finire nel ciclo di feedback. La valutazione deve quindi stare separata dall'app.

## Alternative considerate

| Alternativa | Pro | Contro |
| :-- | :-- | :-- |
| **A. Monorepo con cartelle separate** (`backend/`, `frontend/`, `evaluation/`) | Un solo clone e un solo `docker compose up`. Confini chiari tra le parti. Ogni parte ha il suo strumento di build (Maven, npm). | Il backend va spostato da subito, operazione piccola finché il codice è vuoto |
| B. Spring nella radice, frontend in `src/main/resources/static` | Nessuno spostamento. Un solo artefatto da distribuire. | Mescola il build Java con quello JS. Non c'è un posto naturale per `evaluation/`. È poco adatta se il frontend è una SPA. |
| C. Più repository (uno per parte) | Isolamento totale | Va contro NFR28 (più clone, versioni da allineare). Troppo per un progetto di corso. |

## Scelta e motivazione

**Alternativa A.** Ricalca lo schema concordato dal team e dà a `evaluation/` un posto separato, come chiede NFR19.
Con un solo `docker-compose.yml` nella radice NFR28 si soddisfa in modo diretto.
Conviene spostare adesso l'app in `backend/` (si sposta un solo file Java), così non tocca farlo più avanti quando ci sarà molto codice.

Se il frontend diventa Thymeleaf + HTMX ([ADR006](ADR006-frontend.md)), `frontend/` può restare vuota e le viste vivono in `backend/`. La struttura del repository resta comunque valida.

## Conseguenze

- Comandi Maven e IDE vanno lanciati da `backend/`, oppure si aggiunge un `pom.xml` aggregatore nella radice.
- Ogni parte ha il proprio Dockerfile e `docker-compose.yml` le avvia insieme.
- Il package Java `it.univaq.architectures.council` non cambia.

## Quando riesaminare la decisione

Se il frontend viene servito direttamente da Spring e `frontend/` resta vuota a lungo, oppure se il modulo `evaluation/` viene scritto in un linguaggio che richiede un'organizzazione diversa.
