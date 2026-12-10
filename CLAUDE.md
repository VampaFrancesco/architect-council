# Architect Council

Webapp universitaria (UnivAQ): un consiglio di agenti LLM discute un problema architetturale e il Chair produce un ADR che l'umano approva o rifiuta.
Backend Java 21 / Spring Boot in `backend/`, frontend React + Vite in `frontend/` (ADR006), avvio in locale con Docker Compose (ADR007).

- Requisiti (export Notion): `docs/requisiti/`
- Architettura di riferimento: `docs/architettura.md`
- Decisioni tecniche: `docs/adr/` (indice in `docs/adr/README.md`)
- Consegna del corso e template del deliverable D1: `docs/consegna/`
- User story e divisione del lavoro tra i 4 membri: `docs/user-stories.md`
- Backend Spring in `backend/` (ADR003): build e test con `cd backend && ./mvnw test`

## Regola: ogni scelta va motivata in un ADR

Ogni scelta tecnica (stack, librerie, struttura, pattern, trade-off) va documentata in `docs/adr/ADRnnn-titolo.md` **nella stessa modifica** in cui viene fatta, con le sezioni:
Contesto e vincoli / Alternative considerate / Scelta e motivazione / Conseguenze / Quando riesaminare la decisione.
Citare i requisiti FR/NFR coinvolti, mettere lo stato `Proposto` finché il team non decide e aggiornare l'indice in `docs/adr/README.md`.
