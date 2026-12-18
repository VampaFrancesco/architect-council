# Registro delle decisioni architetturali (ADR)

Qui trovate tutte le scelte tecniche del progetto, ognuna con il suo perché.
Ogni decisione ha un file `ADRnnn-titolo.md`, scritto seguendo il modello ADR del Notion:

1. **Contesto e vincoli**: il problema da risolvere e i requisiti (FR/NFR) coinvolti
2. **Alternative considerate**: le opzioni valutate, con pro e contro
3. **Scelta e motivazione**: cosa si è scelto e perché
4. **Conseguenze**: cosa comporta la scelta, nel bene e nel male
5. **Quando riesaminare la decisione**: le condizioni in cui va rimessa in discussione

**Stati:** `Proposto` (in attesa di decisione del team) → `Accettato` / `Rifiutato`.
Una decisione superata da un'altra diventa `Sostituito da ADRnnn`.

Chiunque può modificare un ADR. Se una scelta cambia, si aggiorna il file oppure se ne scrive uno nuovo che lo sostituisce.

## Indice

| ADR | Titolo | Stato | Requisiti |
| :-- | :-- | :-- | :-- |
| ADR001 | Perché gli agenti devono ragionare in parallelo? *(su Notion, copia in [requisiti](../requisiti/))* | Proposto | FR2, FR3, FR4 |
| ADR002 | Perché il Chair rimanda il messaggio al sistema? *(su Notion, copia in [requisiti](../requisiti/))* | Proposto | FR6, FR7, FR8 |
| [ADR003](ADR003-struttura-repository.md) | Struttura del repository (monorepo con `backend/`, `frontend/`, `evaluation/`) | Accettato | NFR19, NFR28 |
| [ADR004](ADR004-persistenza-e-vector-db.md) | Persistenza e Knowledge Base: PostgreSQL + pgvector | Proposto | FR10, FR11, FR14, NFR2, NFR28 |
| [ADR005](ADR005-connettore-multi-llm.md) | Connettore multi-LLM con Spring AI dietro un'interfaccia nostra | Proposto | FR2, FR17, NFR6, NFR11 |
| [ADR006](ADR006-frontend.md) | Tecnologia del frontend: React + Vite | Accettato | FR15, NFR3, NFR28 |
| [ADR007](ADR007-esecuzione-in-locale.md) | Webapp eseguita in locale con Docker Compose (non pubblicata online) | Accettato | FR15, NFR3, NFR28, privacy |
| [ADR008](ADR008-scheletro-del-progetto.md) | Scheletro: TypeScript, nginx come proxy, una sola origine | Proposto | NFR1, NFR3, NFR28 |
| [ADR009](ADR009-formato-messaggi-dibattito.md) | Formato e validazione dei messaggi del dibattito | Proposto | NFR1, NFR2, FR5 |
| [ADR010](ADR010-controlli-automatici-ci.md) | Test e build automatici a ogni push | Proposto | NFR1, NFR2, NFR28 |
