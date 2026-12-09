# ADR004 · Persistenza e Knowledge Base: PostgreSQL + pgvector

**Stato:** Proposto
**Requisiti:** FR10 (KB e citazioni), FR11 (upload documenti), FR14 (memoria decisioni), FR16 (storico), NFR2 (tracciabilità), NFR28 (setup < 10 min)
**Data:** 2026-12-09

## Contesto e vincoli

Lo schema in [architettura.md](../architettura.md) prevede due archivi:

- **DB storico** (SQLite o PostgreSQL): sessioni, messaggi con `traceId`, ADR e loro stati.
- **Vector DB** (Chroma o FAISS): documenti della Knowledge Base e memoria delle decisioni passate (recupero dei 3–5 casi più simili).

Vincoli:
- il backend è in **Java/Spring**;
- l'intero sistema parte con un solo `docker compose up` (NFR28);
- ogni citazione deve rimandare a un documento reale (FR10), quindi i frammenti nel vector store devono collegarsi in modo affidabile al documento di origine.

Chroma e FAISS nascono per Python. FAISS è una libreria da usare dentro il processo e non ha binding Java ufficiali. Chroma va usato come servizio HTTP separato.

## Alternative considerate

| Alternativa | Pro | Contro |
| :-- | :-- | :-- |
| **A. PostgreSQL + estensione pgvector** (un solo DB) | Un solo container per storico e KB. Un frammento si collega al suo documento con una foreign key (FR10). Si possono unire ricerca vettoriale e filtri SQL in un'unica query, ad esempio "solo decisioni accettate". Supporto in Spring AI (`PgVectorStore`). | Prestazioni inferiori a un vector DB dedicato su milioni di vettori: non è il nostro caso. |
| B. PostgreSQL + Chroma (server HTTP) | È quanto indicato nello schema originale. Chroma è pensato apposta per questo. | Due servizi da tenere allineati. Il collegamento frammento → documento attraversa due sistemi diversi. Un container e una configurazione in più. |
| C. SQLite + FAISS | Nessun server da avviare | FAISS non si integra bene con Java. SQLite regge male la scrittura concorrente, mentre più agenti scrivono in parallelo. |
| D. PostgreSQL + vector store in memoria | Il più semplice da avviare | La memoria delle decisioni (FR14) andrebbe persa a ogni riavvio |

## Scelta e motivazione

**Alternativa A.** Con il nostro volume di dati (decine o centinaia di documenti e il dataset da 100 casi) pgvector basta e avanza. Le alternative portano complessità senza dare benefici misurabili.

In particolare:
- con un solo database, la verifica "ogni citazione si risolve in un documento reale" (FR10) diventa un vincolo di integrità referenziale invece di un controllo tra due sistemi;
- il compose resta di due servizi (app + db), cosa che aiuta NFR28;
- la memoria delle decisioni (FR14) è persistente e si può filtrare per stato dell'ADR con SQL normale.

È una piccola deviazione dallo schema originale (Chroma/FAISS). La motivazione è il backend Java, deciso dopo la stesura dello schema.

## Conseguenze

- Si usa l'immagine Docker `pgvector/pgvector` al posto di `postgres`.
- Serve un modello di embedding. È una scelta da documentare a parte quando si arriva alla KB: provider esterno oppure modello locale, ad esempio tramite Ollama.
- Per i test servono Testcontainers con l'immagine pgvector oppure un profilo con un vector store in memoria.

## Quando riesaminare la decisione

Se la KB cresce oltre qualche centinaio di migliaia di frammenti, se la ricerca vettoriale diventa il collo di bottiglia della latenza, oppure se il team decide di scrivere il modulo `evaluation/` in Python e vuole condividere con esso il vector store.
