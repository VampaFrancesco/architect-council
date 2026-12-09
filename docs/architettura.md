# Architect Council — Schema Architetturale di Riferimento

Questo documento riassume l'architettura del sistema **Architect Council**, collegando ogni componente ai requisiti del progetto (`FR` / `NFR`) definiti su Notion. È pensato come guida condivisa per tutto il team.

---

## 1. Vista ad Alto Livello (Componenti e Connettori)

```text
+-------------------------------------------------------------------------+
|                     LIVELLO 1: FRONTEND (Web UI - MVC)                  |
|  - Creazione sessione (FR1) e caricamento documenti (FR11)              |
|  - Vista live del dibattito (FR15) e contatore token (FR17)             |
|  - Revisione umana dell'ADR (FR12, FR13) ed esportazione (FR16)         |
+-------------------------------------------------------------------------+
          |                                             ^
          | API REST (HTTP sincrono:                    | WebSocket / SSE
          | comandi, upload, decisioni umane)           | (streaming live < 1s, NFR3)
          v                                             |
+-------------------------------------------------------------------------+
|               LIVELLO 2: BACKEND (Debate Engine - Modulare)             |
|                                                                         |
|  +-------------------------------------------------------------------+  |
|  |  CONTROLLER: Chair Agent / Motore del Dibattito (stile Delphi)    |  |
|  |  - Gestisce i turni: Giro 1 cieco (FR4) -> Giro 2+ anonimo (FR6)  |  |
|  |  - Limite giri e arresto anticipato (FR7, NFR10)                  |  |
|  |  - Gestione stalli (FR8) e redazione ADR finale (FR9)             |  |
|  +-------------------------------------------------------------------+  |
|                                   |                                     |
|                                   v                                     |
|  +-------------------------------------------------------------------+  |
|  |  BLACKBOARD: Stato Condiviso della Sessione + Bus Interno         |  |
|  |  - Memoria centrale: problema, proposte, critiche, schema (NFR1)  |  |
|  |  - Bus interno (Pub/Sub in memoria): notifica in automatico       |  |
|  |    -> WebSocket/SSE (UI) | Logger (NFR2) | Contatore Token (FR17) |  |
|  +-------------------------------------------------------------------+  |
|                                   |                                     |
|                                   v                                     |
|  +-------------------------------------------------------------------+  |
|  |  KNOWLEDGE SOURCES: Agent Registry & Connettore Multi-LLM         |  |
|  |  - >= 3 Agenti su famiglie LLM distinte (FR2) + personalità (FR3) |  |
|  |  - Configurazione esterna + Interfaccia unica / Adapter (NFR6)    |  |
|  |  - Resilienza (Idealized FT): Timeout, Retry, Fallback (NFR11)    |  |
|  +-------------------------------------------------------------------+  |
+-------------------------------------------------------------------------+
          |                                             |
          | Lettura / Scrittura                         | Retrieval (RAG / RAFG)
          v                                             v
+-----------------------------------+   +---------------------------------+
|  LIVELLO 3A: DB STORICO           |   |  LIVELLO 3B: KNOWLEDGE BASE     |
|  (SQLite / PostgreSQL)            |   |  (Vector DB: Chroma / FAISS)    |
|  - Sessioni e messaggi tracciati  |   |  - Documenti condivisi (FR10)   |
|    con traceId (NFR2)             |   |  - Memoria decisioni umane      |
|  - ADR e stati (Proposto,         |   |    passate (FR14, top 3-5)      |
|    Accettato, Rifiutato)          |   |                                 |
+-----------------------------------+   +---------------------------------+

+-------------------------------------------------------------------------+
|              MODULO ESTERNO (OFFLINE): SUITE DI VALUTAZIONE             |
|  - Legge adrminer_v5_100_cases.csv filtrando le colonne vietate         |
|  - Split pulito: feedback_set / test_set (NFR19)                        |
|  - Esegue Esperimento A (Consiglio vs Baseline 1 LLM)                   |
|  - Esegue Esperimento B (Prima vs Dopo Feedback Loop)                   |
+-------------------------------------------------------------------------+
```

---

## 2. Descrizione dei 4 Blocchi Principali

### Livello 1 — Frontend (Web UI)
* **Stile:** MVC (*Model-View-Controller*).
* **Ruolo:** è il punto di contatto con l'architetto umano.
* **Connettori verso il Backend:**
  * **API REST (HTTP):** invia richieste puntuali (avvia sessione, carica documenti, registra esito revisione umana).
  * **WebSocket o SSE:** canale aperto in tempo reale per mostrare ogni messaggio del dibattito entro 1 secondo (`NFR3`) insieme al contatore dei token (`FR17`).

### Livello 2 — Backend (Monolite Modulare)
* **Controller (`Chair Agent` / Motore del Dibattito):** coordina l'intero flusso. Impedisce agli agenti di vedersi nel primo giro (`FR4`), oscura i nomi nel giro di critica (`FR6`), impone la terminazione (`FR7`, `NFR10`), gestisce i pareggi (`FR8`) e genera l'ADR finale con eventuale dissenso (`FR9`).
* **Blackboard (Stato condiviso) + Bus Interno:** gli agenti non si parlano mai direttamente, ma leggono e scrivono sulla Blackboard tramite uno schema JSON validato (`NFR1`). Ogni aggiornamento attiva il **bus interno** (Pub/Sub leggero in memoria), che avvisa in parallelo la vista live, il logger e il contatore dei token.
* **Knowledge Sources (`Agent Registry` + Connettore Multi-LLM):** gestisce almeno 3 agenti su 3 famiglie LLM diverse (`FR2`) con personalità distinte (`FR3`). Ogni provider esterno (es. Google AI Studio, Groq, OpenRouter) è nascosto dietro un'unica interfaccia (*Adapter*) e caricato da file di configurazione, permettendo di aggiungere un 4° agente al volo (`NFR6`). Include **Timeout, Retry e Fallback** per non bloccarsi se un LLM fallisce (`NFR11`).

### Livello 3 — Dati (Persistenza e Memoria)
* **DB Storico (SQLite / PostgreSQL):** conserva tutte le sessioni, i log completi con `traceId` (`NFR2`) e il ciclo di vita degli ADR (`Proposto` → `Accettato` / `Rifiutato`).
* **Vector DB (ChromaDB / FAISS):** gestisce la Knowledge Base condivisa per citazioni verificabili (`FR10`, `FR11`) e la memoria delle decisioni umane (`FR14`), recuperando i 3–5 casi passati più simili nelle sessioni future.

### Modulo Offline — Suite di Valutazione (`evaluation/`)
* Vive separato dall'applicazione web.
* Carica il dataset `adrminer_v5_100_cases.csv` escludendo `Source project`, `Source ADR` e `Case ID`, gestisce lo split `feedback_set` / `test_set` (`NFR19`), esegue la **Baseline** (singolo LLM) e il **Consiglio**, e produce metriche e grafici per il Report finale (accuratezza, tipi di errore, token e latenza).

---

## 3. Flusso di una Sessione (End-to-End)

1. **Creazione (`FR1`):** l'umano inserisce problema, requisiti e vincoli dal Frontend; il Backend crea la sessione sulla Blackboard assegnando un `traceId`.
2. **Giro 1 — Proposte indipendenti (`FR4`):** il Chair interroga in parallelo i 3+ agenti passando lo stesso problema e lo stesso contesto dalla Knowledge Base, senza mostrare le risposte altrui.
3. **Giro 2+ — Critica anonima (`FR6`, `FR7`):** il Chair rimuove i nomi degli autori dalle proposte sulla Blackboard e avvia i round di critica fino al consenso o al limite massimo di giri. Ogni messaggio aggiorna in diretta UI, log e token tramite il Bus Interno.
4. **Proposta ADR (`FR8`, `FR9`):** il Chair risolve eventuali stalli e genera l'ADR in stato `Proposto` (includendo il dissenso).
5. **Feedback Loop (`FR12`, `FR13`, `FR14`):**
   * *Loop breve:* se l'umano chiede modifiche, il Consiglio esegue un nuovo giro di revisione.
   * *Loop lungo:* quando l'umano approva o rifiuta con motivazione, lo stato dell'ADR viene aggiornato e la decisione viene salvata nel Vector DB per migliorare le sessioni future.

---

## 4. Mappa Rapida: Requisiti → Scelte Architetturali

| Requisiti (Notion) | Scelta Architetturale |
| :--- | :--- |
| `FR2`, `FR3`, `NFR6` | Interfaccia comune (*Adapter*) + file di configurazione per agenti intercambiabili |
| `FR4`, `FR6`, `FR7`, `FR8`, `NFR10` | Stile **Blackboard** + **Chair** come Controller (protocollo Delphi) |
| `FR10`, `FR11`, `FR14` | **Vector DB** condiviso (RAG / RAFG con recupero top 3–5 casi) |
| `FR15`, `FR17`, `NFR3` | **Bus interno** (Pub/Sub in memoria) + **WebSocket / SSE** verso il Frontend |
| `NFR1`, `NFR2` | Schema JSON tipizzato validato + log strutturati con `traceId` |
| `NFR11` | Modello *Idealized FT* con tattiche di **Timeout, Retry, Fallback** |
| `NFR19` | Modulo `evaluation/` separato con split rigoroso `feedback_set` / `test_set` |
| `NFR28` | Monolite modulare impacchettato con **Docker Compose** (setup < 10 min) |

---

## 5. Struttura Consigliata della Repository Git

```text
architect-council/
├── backend/              # Motore dibattito, Chair, Blackboard, connettori LLM
├── frontend/             # Interfaccia web live (MVC)
├── docs/                 # Documentazione architetturale, diagrammi e ADR
├── evaluation/           # Benchmark CSV, Baseline, Esperimenti A & B, grafici
├── docker-compose.yml    # Avvio completo in un comando (< 10 min)
└── README.md             # Guida di installazione e uso
```