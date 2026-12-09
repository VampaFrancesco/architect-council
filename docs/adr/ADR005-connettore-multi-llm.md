# ADR005 · Connettore multi-LLM con Spring AI dietro un'interfaccia nostra

**Stato:** Proposto
**Requisiti:** FR2 (≥ 3 famiglie LLM), FR3 (personalità), FR17 (consumo token), NFR6 (agente aggiungibile da configurazione), NFR11 (timeout/retry/fallback), NFR19 (stesso budget per tutti)
**Data:** 2026-12-09

## Contesto e vincoli

Il sistema deve parlare con almeno tre famiglie di LLM diverse (FR2). Lo schema cita come esempi Google AI Studio, Groq e OpenRouter.
Aggiungere un quarto agente deve richiedere solo configurazione (NFR6). Per ogni chiamata dobbiamo conoscere i token consumati (FR17) e dobbiamo poter limitare il budget in modo uguale per tutti (NFR19).
Se un provider fallisce, si riprova e poi si prosegue con gli altri, purché ne restino almeno 2 (NFR11).

## Alternative considerate

| Alternativa | Pro | Contro |
| :-- | :-- | :-- |
| **A. Spring AI, nascosto dietro un'interfaccia nostra** (`LlmClient` / Adapter) | Client già pronti per molti provider. Per quelli compatibili con le API OpenAI (Groq, OpenRouter) basta cambiare URL. Restituisce l'uso dei token in modo uniforme. Si integra con la configurazione Spring. | Libreria giovane che cambia spesso. Va verificata la versione compatibile con Spring Boot 4.2. |
| B. LangChain4j | Diffuso, con molti provider | Doppia astrazione rispetto all'ecosistema Spring già in uso. Non porta vantaggi chiari per il nostro caso. |
| C. Client HTTP scritti a mano per ogni provider | Controllo totale, nessuna dipendenza | Molto codice ripetitivo (formati, streaming, conteggio token). Ogni nuovo provider richiede codice, contro NFR6. |

## Scelta e motivazione

**Alternativa A**, con una regola precisa: il motore del dibattito (Chair, Blackboard) **non usa mai direttamente** le classi di Spring AI, ma solo una nostra interfaccia `LlmClient`.

- Spring AI evita di riscrivere client, streaming e conteggio dei token (FR17).
- L'interfaccia nostra è il pattern *Adapter* dello schema. Ci rende indipendenti dalla libreria: se Spring AI cambia o non basta, si sostituisce solo l'adapter.
- Gli agenti si definiscono in un file di configurazione (nome, personalità, provider, modello, budget). Aggiungere un agente = aggiungere un blocco di YAML (NFR6, demo del quarto agente al volo).
- Timeout, retry e fallback (NFR11) vanno in un decoratore attorno a `LlmClient`, scritto da noi o con Resilience4j. Così si testano con un client finto che fallisce sempre, come chiede il criterio di accettazione di NFR11.

## Conseguenze

- Ogni provider richiede una chiave API, letta da variabili d'ambiente o da un file `.env` (già escluso in `.gitignore`).
- Serve un `FakeLlmClient` per test e sviluppo, utile anche per NFR10 (agenti che non sono mai d'accordo) e per non consumare token.
- Prima di aggiungere la dipendenza va controllata la versione di Spring AI compatibile con Spring Boot 4.2.

## Quando riesaminare la decisione

Se Spring AI non supporta un provider che vogliamo, se è incompatibile con la nostra versione di Spring Boot, oppure se nasconde informazioni che ci servono (ad esempio i dettagli dei token o degli errori).
