# Architect Council

Un consiglio di agenti AI, ognuno basato su un LLM diverso, che **discute, trova un accordo e propone decisioni architetturali** sotto forma di ADR. La decisione finale spetta sempre all'architetto umano.

Progetto del corso *Software Architecture* 2026/27 (UnivAQ).

## Avvio rapido (meno di 10 minuti)

**Serve solo Docker** con il plugin Compose: [Docker Desktop](https://www.docker.com/products/docker-desktop/) li include entrambi.

<details>
<summary>Su Mac con Homebrew e Colima, al posto di Docker Desktop</summary>

```bash
brew install docker docker-compose colima
colima start
```

Perché `docker` trovi il plugin compose, aggiungere in `~/.docker/config.json`:

```json
"cliPluginsExtraDirs": ["/opt/homebrew/lib/docker/cli-plugins"]
```

Se Docker restituisce errori di `input/output error`, oppure dice che un'immagine è corrotta (`invalid ELF header`), eseguire `colima restart`. Poi cancellare l'immagine rovinata con `docker rmi <immagine>` e scaricarla di nuovo.
</details>

```bash
git clone https://github.com/VampaFrancesco/architect-council.git
cd architect-council
cp .env.example .env        # poi inserire le chiavi API degli LLM
docker compose up --build
```

Poi aprire **http://localhost:3000**.

| Servizio | Indirizzo | Cosa contiene |
| :-- | :-- | :-- |
| frontend | http://localhost:3000 | L'interfaccia web (React) |
| backend | http://localhost:8080 | Le API (Spring Boot) |
| db | localhost:5432 | PostgreSQL + pgvector |

Per fermare tutto: `docker compose down`. I dati del database restano salvati; per cancellarli si usa `docker compose down -v`.

L'app è raggiungibile **solo dal proprio computer**, non dagli altri della rete ([ADR007](docs/adr/ADR007-esecuzione-in-locale.md)).

## ⚠️ Quali dati non inserire

Problema, requisiti e documenti caricati vengono **inviati a tutti i provider LLM configurati**, quindi ad almeno tre aziende esterne.
**Non inserire mai** credenziali, dati personali, documenti aziendali riservati, codice proprietario o dettagli di sicurezza.
Regola pratica: se non lo pubblicheresti su un sito pubblico, non mandarlo al consiglio. L'elenco completo è in [ADR007](docs/adr/ADR007-esecuzione-in-locale.md#quali-dati-non-inviare-agli-llm).

## Sviluppo

Durante lo sviluppo conviene usare Docker solo per il database e avviare backend e frontend a mano, così il riavvio è veloce e funziona il debug. Esegui ciascun comando dalla radice del repository e usa due terminali separati per backend e frontend.

```bash
docker compose up -d db                # 1. solo il database, in background

cd backend && ./mvnw spring-boot:run   # 2. backend su http://localhost:8080

cd frontend && npm ci && npm run dev   # 3. frontend su http://localhost:5173
```

In IntelliJ IDEA, importa `backend/pom.xml` come progetto Maven.

Il frontend in sviluppo inoltra le chiamate `/api` al backend su `localhost:8080`, quindi non serve configurare nulla ([ADR008](docs/adr/ADR008-scheletro-del-progetto.md)).

**Requisiti per lo sviluppo:** Java 21, Node 22, Docker.

| Comando | Cosa fa |
| :-- | :-- |
| `cd backend && ./mvnw test` | Test del backend |
| `cd frontend && npm run build` | Compila il frontend e controlla i tipi |
| `cd frontend && npm run lint` | Controllo del codice del frontend |
| `docker compose logs -f backend` | Log del backend in Docker |

## Come lavoriamo

- **Niente pull request:** si lavora e si fa push direttamente su `main`, oppure su un proprio branch da unire a `main` quando si vuole.
- **Prima del push**, controllare che `main` resti funzionante: `./mvnw test` nel backend, `npm run build` nel frontend.
- **Le issue** si chiudono scrivendo `Closes #<numero>` nel messaggio di commit.
- **Ogni scelta tecnica** (libreria, pattern, struttura) va motivata in un ADR in `docs/adr/`.
- **Mai mettere chiavi API o password nel repo:** vanno nel file `.env`, che git ignora.

## Struttura

```text
backend/                Spring Boot
├── pom.xml             Configurazione Maven
└── src/
    ├── main/java/      Sorgenti Java
    ├── main/resources/ Configurazione e risorse
    └── test/java/      Test del backend
frontend/               React + Vite
├── package.json        Dipendenze e comandi npm
├── src/                Sorgenti React
└── public/             File statici
docs/                   Requisiti, architettura, ADR, user story
docker-compose.yml      Avvio dei servizi in locale
```

La cartella `evaluation/` è prevista per il benchmark e gli esperimenti A e B.

## Documentazione

- [User story e divisione del lavoro](docs/user-stories.md): chi fa cosa, con i link alle issue
- [Decisioni architetturali (ADR)](docs/adr/README.md): ogni scelta tecnica con la sua motivazione
- [Architettura di riferimento](docs/architettura.md)
- [Requisiti (export dal Notion)](docs/requisiti/)

Ogni scelta tecnica va motivata in un ADR in `docs/adr/`.
