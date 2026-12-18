# ADR010 · Test e build automatici a ogni push

- **Stato** Proposto
- **Requisiti** NFR1, NFR2, NFR28

## Contesto e vincoli

Il progetto integra le modifiche con Git e pubblica su GitHub sia `main` sia i branch di lavoro. Il README chiede già di eseguire i test del backend e la build del frontend prima del push. Vogliamo rendere visibili sul repository i risultati di questi controlli per ogni commit pubblicato.

## Alternative considerate

- **Controlli manuali.** Si eseguono velocemente in locale, ma il risultato resta sul computer di chi li esegue.
- **Workflow GitHub Actions sui push.** Esegue gli stessi controlli su runner Linux e associa il risultato al commit. L’installazione delle dipendenze aggiunge tempo alla prima esecuzione.
- **Workflow avviato dalle pull request.** Permette di vedere l’esito durante una revisione, mentre il flusso del progetto integra i branch direttamente con Git.

## Scelta e motivazione

Il workflow CI parte a ogni push su un branch e separa i controlli in due job. Il backend usa Java 21 e il Maven Wrapper per eseguire i test. Il frontend usa Node 22, installa le dipendenze con `npm ci` ed esegue la build, che include il controllo dei tipi.

Le versioni di Java e Node seguono i Dockerfile. La cache delle dipendenze usa il POM e il wrapper per Maven e il lockfile per npm.

## Conseguenze

GitHub mostra separatamente l’esito dei test backend e della build frontend. Il token del workflow ha il solo permesso di lettura del repository. I controlli usano dati e servizi locali al processo di test e possono partire senza segreti di progetto.

## Quando riesaminare la decisione

Quando si introducono test che richiedono PostgreSQL, test end-to-end con i container o nuove regole di integrazione dei branch.
