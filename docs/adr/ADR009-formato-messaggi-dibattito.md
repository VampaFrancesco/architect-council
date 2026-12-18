# ADR009 · Formato e validazione dei messaggi del dibattito

- **Stato** Proposto
- **Requisiti** NFR1, NFR2, FR5
- **Issue** [#8](https://github.com/VampaFrancesco/architect-council/issues/8)

## Contesto e vincoli

Il Chair coordina gli agenti tramite la Blackboard. Ogni messaggio deve permettere di ricostruire chi ha scritto cosa, in quale giro, in risposta a quale messaggio e con quali fonti. Una proposta deve riportare opzione, motivazione, trade-off, rischi, fonti e confidenza.

## Alternative considerate

- **Testo libero con metadati.** È facile da produrre, ma lo storico e i consumatori devono interpretare i campi della proposta.
- **Record Java con validazione all’ingresso della Blackboard.** Rende i campi espliciti e riusa Jakarta Validation, già presente nel backend. Lo JSON Schema pubblicato per i consumatori va mantenuto allineato al record.
- **Validazione JSON Schema a runtime.** Applica direttamente il contratto ai documenti JSON in ingresso. Richiede un validatore aggiuntivo e una conversione per i messaggi prodotti come record Java.

## Scelta e motivazione

Adottiamo i record Java nel motore e pubblichiamo il [contratto JSON](../../backend/src/main/resources/schemas/debate-message.schema.json) per i consumatori. La Blackboard è il punto di scrittura del dibattito. Valida i campi con Jakarta Validation, verifica le regole che richiedono lo storico e registra i rifiuti con `traceId`, `messageId` e motivo. Il testo e le citazioni del messaggio sono esclusi dal log di rifiuto.

Gli identificativi del messaggio e della traccia sono UUID. I giri iniziano da 1 e la confidenza è un numero tra 0 e 1 inclusi. Il mittente contiene l’identificativo dell’agente e il modello. I destinatari sono identificativi degli agenti. Le citazioni sono riferimenti testuali e la lista può essere vuota. `replyTo` è sempre presente in JSON, con valore `null` per un messaggio autonomo. Quando è valorizzato, deve puntare a un messaggio già registrato nella stessa traccia, nello stesso giro o in un giro precedente.

`PROPOSAL` e `REVISION` hanno un oggetto `proposal` con opzione, motivazione, trade-off e rischi. Fonti e confidenza si leggono dai campi comuni. Negli altri messaggi `proposal` vale `null`.

## Conseguenze

Lo storico in memoria conserva l’ordine di inserimento per traccia e rifiuta gli identificativi duplicati nella stessa traccia. Record e snapshot dello storico hanno liste immutabili. Lo JSON Schema descrive la forma dei messaggi e la Blackboard controlla anche i vincoli tra messaggi.

## Quando riesaminare la decisione

Quando un ingresso esterno riceverà messaggi JSON o quando saranno definiti il formato verificabile delle citazioni e la persistenza dello storico.
