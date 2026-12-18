# ADR008 · Scheletro del progetto: TypeScript, nginx e una sola origine

**Stato:** Proposto
**Requisiti:** NFR1 (schema tipizzato), NFR3 (messaggi a schermo entro 1 s), NFR28 (setup < 10 min)
**Issue:** [#5](https://github.com/VampaFrancesco/architect-council/issues/5)
**Data:** 2026-12-10

## Contesto e vincoli

Con React + Vite ([ADR006](ADR006-frontend.md)) e Docker Compose in locale ([ADR007](ADR007-esecuzione-in-locale.md)) restano tre scelte pratiche da fare per lo scheletro:

1. **Linguaggio del frontend:** JavaScript o TypeScript.
2. **Come raggiunge il backend il browser:** il frontend e il backend sono due servizi separati, quindi due "origini" diverse. Il browser blocca le chiamate tra origini diverse a meno di configurare CORS.
3. **Come si serve il frontend in Docker:** una volta compilato, React è un insieme di file statici che qualcuno deve servire.

Vincoli:
- lo stream live del dibattito (SSE) deve arrivare al browser **senza ritardi** (NFR3);
- i messaggi hanno uno schema tipizzato (NFR1) e il frontend deve mostrarli correttamente;
- l'avvio deve restare un solo comando (NFR28).

## Alternative considerate

### 1. Linguaggio del frontend

| Alternativa | Pro | Contro |
| :-- | :-- | :-- |
| **TypeScript** | Il formato dei messaggi (NFR1) diventa un tipo controllato: se il backend cambia un campo, la compilazione lo segnala. Completamento automatico nell'editor. | Un po' di sintassi in più da imparare |
| JavaScript | Più immediato | Gli errori sui campi dei messaggi si scoprono solo quando la pagina si rompe |

### 2. Come il browser raggiunge il backend

| Alternativa | Pro | Contro |
| :-- | :-- | :-- |
| **Una sola origine con proxy**: il browser chiama solo il frontend, che inoltra `/api` al backend | Niente CORS. Stesso comportamento in sviluppo (proxy di Vite) e in Docker (nginx). | Una configurazione del proxy in due punti (`vite.config.ts` e `nginx.conf`) |
| Due origini con CORS: il browser chiama direttamente il backend su `:8080` | Nessun proxy | Va configurato CORS in Spring, e gli indirizzi cambiano tra sviluppo e Docker |

### 3. Come servire il frontend in Docker

| Alternativa | Pro | Contro |
| :-- | :-- | :-- |
| **nginx** in un container dedicato | Leggero, standard. Fa anche da proxy verso il backend (punto 2) con il buffering disattivato per SSE. | Un container in più |
| File statici dentro Spring Boot | Un container in meno | Il build di Maven dipende da quello di Node: si perde la separazione di [ADR003](ADR003-struttura-repository.md) |
| Server di sviluppo di Vite anche in Docker | Nessuna configurazione | Non è fatto per questo uso: è lento e invia codice non ottimizzato |

## Scelta e motivazione

- **TypeScript.** Lo schema tipizzato dei messaggi (NFR1) è un requisito P0: averlo controllato anche nel frontend evita una classe intera di errori nella vista live.
- **Una sola origine con proxy.** Il browser vede sempre un solo indirizzo:
  - in sviluppo `localhost:5173`, con il proxy di Vite;
  - in Docker `localhost:3001` per impostazione predefinita, con nginx.

  Le chiamate a `/api` e `/actuator` vengono inoltrate al backend. Così non serve CORS e il codice del frontend usa sempre percorsi relativi (`/api/...`), uguali in tutti gli ambienti.
- **nginx.** Serve i file compilati e fa da proxy. Per `/api/` ha il **buffering disattivato**: altrimenti nginx tratterrebbe i messaggi SSE e li manderebbe a blocchi, violando NFR3.

Altre scelte minori, fatte per semplicità:
- **Porte configurabili.** Il frontend usa la 3001 per impostazione predefinita perché la 3000 può essere già occupata da strumenti come Grafana. Backend e database usano 8080 e 5432. Si possono cambiare le porte dell’host con le variabili `COUNCIL_FRONTEND_PORT`, `COUNCIL_BACKEND_PORT` e `COUNCIL_DB_PORT`. I collegamenti interni usano i nomi dei servizi e le porte dei container. Rispetto alle porte fisse, questa soluzione gestisce i conflitti locali e consente ancora di collegarsi a PostgreSQL durante lo sviluppo. Tutte le porte sono pubblicate solo su `127.0.0.1` ([ADR007](ADR007-esecuzione-in-locale.md)).
- **Avvio verificato.** L’ordine di creazione dei container indica solo che i processi sono partiti. Il backend attende PostgreSQL e nginx attende che Spring Boot risponda a `/actuator/health`. Il controllo di nginx passa dallo stesso proxy usato dal browser. `docker compose up --build --wait` aspetta questi controlli prima di terminare.
- **Dockerfile in due fasi:** una fase compila, l'altra esegue solo il risultato, così l'immagine finale è più leggera.
- **`.env` facoltativo:** il compose parte anche senza `.env`. Le chiavi API servono solo quando si usano LLM veri (Fase 3).

## Conseguenze

- Il frontend chiama sempre percorsi relativi (`fetch('/api/...')`) e mai `http://localhost:8080`.
- Un nuovo prefisso del backend, oltre ad `/api` e `/actuator`, va aggiunto sia in `vite.config.ts` sia in `nginx.conf`.
- Lo stream SSE va esposto sotto `/api/`, dove il buffering è già disattivato.
- La porta da aprire nel browser dipende dalla configurazione locale. Il volume PostgreSQL è indipendente dalla mappatura delle porte.
- Il formato dei messaggi deciso nell'issue #1 andrà riportato anche come tipo TypeScript, a mano oppure generandolo dal JSON Schema.

## Quando riesaminare la decisione

Se si sceglie WebSocket invece di SSE per il canale live (issue #3): la configurazione di nginx va adattata, con gli header `Upgrade` e `Connection`.
Se un giorno l'app venisse pubblicata su un server: si aggiungono HTTPS e login, mentre lo schema con nginx davanti al backend resta valido.
