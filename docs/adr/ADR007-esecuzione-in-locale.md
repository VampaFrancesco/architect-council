# ADR007 · Webapp eseguita in locale

**Stato:** Accettato (2026-12-10)
**Requisiti:** FR15 + NFR3 (dibattito visibile dal vivo), NFR28 (setup < 10 min), rischio "Data privacy" della consegna (D1, sezione 1)
**Data:** 2026-12-10

## Contesto e vincoli

Il team ha scelto una **webapp**: un'interfaccia nel browser è immediata da usare e adatta a mostrare il dibattito dal vivo nella demo.
Ci si è chiesti se una webapp sia meno sicura di un programma "in locale" e, al contrario, se un programma in locale non sia troppo scomodo da installare.

In realtà sono due domande distinte:
- **Tecnologia dell'interfaccia:** browser, applicazione desktop oppure riga di comando.
- **Dove gira il sistema:** sul computer dell'utente oppure su un server raggiungibile da internet.

Cosa chiede la consegna:
- una demo dal vivo con gli agenti che dialogano ("Observable");
- un repo che si avvia in meno di 10 minuti;
- una vista di deployment che dica dove girano agenti e Knowledge Base e quali chiamate vanno ai provider LLM esterni (D1, sezione 5.5);
- un'analisi del rischio di privacy: quali dati vengono mandati ai provider esterni.

**Non chiede** di pubblicare il sistema online.

## Alternative considerate

| Alternativa | Sicurezza | Installazione | Demo dal vivo |
| :-- | :-- | :-- | :-- |
| **A. Webapp in locale** (Docker Compose, si apre su `localhost`) | Dati e chiavi API restano sul computer dell'utente. Nessuna porta esposta su internet. | Si installa solo Docker, poi un comando | Ottima: browser e aggiornamenti in tempo reale |
| B. Webapp pubblicata su un server | Servono login, HTTPS, protezione delle chiavi API e gestione degli utenti: lavoro in più senza benefici per il corso | Nessuna per l'utente, ma va gestito e pagato un server | Ottima |
| C. Applicazione desktop (JavaFX, Electron) | Uguale ad A: le chiamate agli LLM escono comunque verso i provider | Un pacchetto diverso per ogni sistema operativo, più lavoro e più fragile | Buona, ma l'interfaccia è da costruire da zero |
| D. Riga di comando | Uguale ad A | Semplice | Scarsa: difficile mostrare chi risponde a chi in tempo reale |

## Scelta e motivazione

**A: webapp eseguita in locale.**

- **Sicurezza:** ha lo stesso livello di un'applicazione desktop, perché tutto gira sul computer dell'utente. Cambia solo che l'interfaccia si apre nel browser invece che in una finestra propria.
- **Installazione:** è la più semplice tra quelle che hanno una buona interfaccia. Con Docker Compose basta un comando, mentre un'app desktop richiede un pacchetto per ogni sistema operativo.
- **Demo:** il browser è il modo più semplice per mostrare il dibattito dal vivo.
- **Futuro:** se un giorno servisse pubblicarla online, è già una webapp. Basterebbe aggiungere login e HTTPS, senza riscrivere nulla.

**Il vero rischio di privacy non dipende da questa scelta:** il testo del problema e i documenti della Knowledge Base vengono comunque **inviati ai provider LLM esterni**, qualunque sia l'interfaccia. Va gestito a parte (vedi Conseguenze) e scritto nella tabella dei rischi del D1.

## Conseguenze

- In `docker-compose.yml` le porte si pubblicano solo su `127.0.0.1` (ad esempio `127.0.0.1:8080:8080`), così l'app non è raggiungibile da altri computer della stessa rete.
- Non serve un sistema di login: c'è un solo utente, quello che ha avviato l'app sul proprio computer.
- Le chiavi API degli LLM stanno in un file `.env` locale, già escluso da git in `.gitignore`. Nel repo va messo solo un `.env.example` senza valori veri.
- **Privacy verso i provider:** nel README va scritto chiaramente che problema e documenti vengono inviati ai provider configurati, quindi vale la sezione seguente. Come possibile estensione, uno o più agenti possono usare un modello locale tramite Ollama, così quei dati non escono dal computer. Il limite è che servono hardware adeguato e almeno 3 famiglie di modelli diverse (FR2).

### Quali dati non inviare agli LLM

Tutto quello che entra in una sessione viene inviato a **ogni** provider del consiglio, quindi ad almeno 3 aziende diverse: il problema, i requisiti, i vincoli, i documenti della Knowledge Base e le motivazioni scritte dall'architetto.
Una volta inviati, quei dati sono soggetti ai termini del provider: conservazione, log e, in alcuni piani gratuiti, anche l'uso per migliorare i modelli.
Prima di configurare un provider vanno lette le sue condizioni d'uso dei dati, in particolare per i piani gratuiti.

**Da non inserire mai** (né nel problema, né nei documenti caricati, né nelle motivazioni):

| Tipo di dato | Esempi | Perché |
| :-- | :-- | :-- |
| Credenziali e segreti | Password, chiavi API, token, chiavi SSH, stringhe di connessione al database, certificati | Chi li legge accede ai sistemi. Una chiave finita in un log non si può più "ritirare", va revocata. |
| Dati personali | Nomi e cognomi, email, numeri di matricola, telefoni, indirizzi, dati di clienti o dipendenti | Sono protetti dal GDPR: inviarli a terzi senza base giuridica è una violazione. |
| Documenti riservati di un'azienda | Architetture interne, documenti sotto NDA, materiale aziendale non pubblico (anche di aziende partner del corso) | Non siamo autorizzati a condividerli con terze parti. |
| Codice sorgente proprietario | Codice non open source di un'azienda o di un cliente | È proprietà intellettuale altrui. |
| Dettagli di sicurezza | Vulnerabilità non corrette, configurazioni di firewall, indirizzi IP e nomi di server interni | Forniscono a un attaccante una mappa del sistema. |
| Dati economici o contrattuali | Contratti, prezzi riservati, budget | Sono informazioni commerciali riservate. |

**Si possono usare senza problemi:**
- documentazione pubblica: cataloghi di pattern e tattiche, ISO/IEC 25010, documentazione ufficiale delle tecnologie, technology radar;
- ADR e progetti open source pubblici, compreso il dataset di benchmark, per quanto riguarda la privacy. Il benchmark ha anche un vincolo diverso, legato alla validità sperimentale: non vanno inviate le colonne `Source project`, `Source ADR` e `Case ID` (NFR19).
- scenari inventati o resi anonimi: ad esempio "un'azienda manifatturiera con 5.000 macchine" invece del nome reale.

**Regola pratica:** prima di inserire un testo, chiedersi "potrei pubblicarlo su un sito pubblico?". Se la risposta è no, non va mandato al consiglio, a meno che quell'agente usi un modello locale.

**Possibili protezioni nel sistema**, da valutare come user story aggiuntive:
- un avviso nella pagina di creazione della sessione e in quella di upload;
- un filtro che, prima dell'invio, individua e oscura email, chiavi API e password riconoscibili, e lo segnala all'utente;
- grazie alla tracciabilità (NFR2), è comunque sempre possibile ricostruire cosa è stato inviato a quale provider.

## Quando riesaminare la decisione

Se il sistema deve essere usato da più persone contemporaneamente o da remoto: in quel caso va pubblicato su un server con login e HTTPS.
Se i dati da analizzare non possono uscire dall'organizzazione: in quel caso servono solo modelli locali, e va rivisto anche [ADR005](ADR005-connettore-multi-llm.md).
