# User story e divisione del lavoro

> **Stato:** proposta del 2026-12-10, da discutere insieme.
> Ogni membro ha una parte del sistema, le sue user story e le sezioni del D1 da scrivere.

**Legenda**
- **Must** = obbligatorio · **Should** = importante · **Could** = se avanza tempo
- **↑** = priorità alzata rispetto al Notion, il motivo è in fondo al documento
- **ASR** = requisito che condiziona l'architettura (serve per la sezione 2 del D1)

---

## In breve

| Chi | Cosa costruisce | Story |
| :-- | :-- | :-- |
| **Membro 1** | Il **motore del dibattito**: il Chair che fa girare i turni e la lavagna condivisa dove gli agenti scrivono | US01–08 |
| **Membro 2** | Gli **agenti** e il collegamento ai vari **LLM**, più la baseline e l'esperimento A | US09–18 |
| **Membro 3** | La **Knowledge Base**, la **memoria** delle decisioni, il **feedback loop** e l'esperimento B | US19–26 |
| **Membro 4** (@ringoliRob) | La **web app**: pagine, vista live, salvataggio dello storico e Docker | US27–34 |

## Prima di dividersi: Sprint 0 (tutti insieme)

Su GitHub: issue [#1–#6](https://github.com/VampaFrancesco/architect-council/milestone/1), milestone "Sprint 0". Il documento D1 è tracciato nell'issue [#7](https://github.com/VampaFrancesco/architect-council/issues/7).

Si decidono insieme 4 cose, che poi tutti usano:

1. **Formato dei messaggi** tra agenti (Membro 1)
2. **Interfaccia verso gli LLM** e un **LLM finto** per i test (Membro 2). Con quello finto si lavora senza chiavi API e senza spendere token.
3. **API ed eventi live** tra backend e pagina web (Membro 4)
4. **Dati da salvare**: sessione, messaggio, ADR, documento (Membri 3 e 4)

---

## Membro 1 · Motore del dibattito

**Sezioni D1:** 3.2, 3.5, 5.2, 5.3
**ADR:** topologia degli agenti, formato dei messaggi, regola di consenso

### US01 · Messaggi con formato fisso — `Must` · ASR · [#8](https://github.com/VampaFrancesco/architect-council/issues/8)
Come **sviluppatore**, voglio che ogni messaggio tra agenti abbia sempre gli stessi campi (chi, a chi, giro, tipo, testo, fonti, confidenza, ora, a cosa risponde), così che tutto il sistema lo capisca e lo storico sia tracciabile.
- **Fatto quando:** il 100% dei messaggi passa la validazione; quelli sbagliati vengono rifiutati e registrati.
- *Requisiti: NFR1, NFR2*

### US02 · Il Chair inquadra il problema — `Should` · [#17](https://github.com/VampaFrancesco/architect-council/issues/17)
Come **architetto**, voglio che il Chair riassuma problema, vincoli e obiettivi di qualità prima del dibattito, così che tutti gli agenti partano dalla stessa base.
- **Fatto quando:** tutti gli agenti ricevono lo stesso identico riassunto.
- *Requisiti: dalla consegna (fase "Frame")*

### US03 · Prima ognuno pensa da solo — `Must` · ASR · [#9](https://github.com/VampaFrancesco/architect-council/issues/9)
Come **architetto**, voglio che nel primo giro ogni agente scriva la sua proposta da solo e in parallelo, così che nessuno si limiti a dare ragione agli altri.
- **Fatto quando:** nel giro 1 nessun agente vede le proposte altrui; ogni proposta ha opzione, motivazione, trade-off, rischi, fonti e confidenza.
- *Requisiti: FR4, FR5*

### US04 · Critica anonima — `Must` · ASR · [#10](https://github.com/VampaFrancesco/architect-council/issues/10)
Come **architetto**, voglio che dal giro 2 ogni agente critichi le proposte degli altri senza sapere chi le ha scritte e poi riveda la propria, così che si cambi idea per gli argomenti e non per l'autore.
- **Fatto quando:** le proposte arrivano senza nome; ogni agente risponde con una critica e una revisione.
- *Requisiti: FR6*

### US05 · Il dibattito finisce sempre — `Must` · ASR · [#11](https://github.com/VampaFrancesco/architect-council/issues/11)
Come **architetto**, voglio che il dibattito si fermi quando c'è accordo o al numero massimo di giri, con un timeout di sicurezza, così che non resti mai bloccato.
- **Fatto quando:** un test con agenti sempre in disaccordo termina; un test con accordo al giro 2 si ferma prima.
- *Requisiti: FR7, NFR10*

### US06 · Regola chiara per l'accordo — `Must` · ASR · [#18](https://github.com/VampaFrancesco/architect-council/issues/18)
Come **architetto**, voglio che "accordo" sia definito da una regola esplicita (voto, punteggio o sintesi del Chair), così da capire perché il consiglio ha deciso.
- **Fatto quando:** la regola è scritta in un ADR, si può configurare e ogni decisione mostra voti o punteggi.
- *Requisiti: dalla consegna*

### US07 · Gestione dello stallo — `Must ↑` · ASR · [#19](https://github.com/VampaFrancesco/architect-council/issues/19)
Come **architetto**, voglio che in caso di stallo il Chair decida dichiarandolo, oppure lasci decidere a me, così che lo stallo non venga nascosto.
- **Fatto quando:** uno stallo produce una decisione marcata "decisa dal Chair" oppure una richiesta all'umano.
- *Requisiti: FR8*

### US08 · ADR finale con il dissenso — `Must ↑` · ASR · [#12](https://github.com/VampaFrancesco/architect-council/issues/12)
Come **architetto**, voglio ricevere dal Chair un ADR completo che riporti anche chi non era d'accordo, così da decidere conoscendo tutte le posizioni.
- **Fatto quando:** l'ADR ha contesto, opzioni, decisione, conseguenze, fonti e opinione di minoranza, in stato "Proposto".
- *Requisiti: FR9*

---

## Membro 2 · Agenti e LLM

**Sezioni D1:** 3.4, 6.2
**ADR:** scelta degli LLM e del framework ([ADR005](adr/ADR005-connettore-multi-llm.md))

### US09 · Un'unica porta verso gli LLM, più un LLM finto — `Must` · ASR · [#13](https://github.com/VampaFrancesco/architect-council/issues/13)
Come **sviluppatore**, voglio un'interfaccia unica per parlare con qualsiasi LLM e un LLM finto che può rispondere, sbagliare o andare in timeout, così da sviluppare e testare senza chiavi API e senza costi.
- **Fatto quando:** il motore usa solo l'interfaccia; l'LLM finto è usato nei test.
- *Requisiti: ADR005*

### US10 · Almeno 3 LLM diversi — `Must` · ASR · [#20](https://github.com/VampaFrancesco/architect-council/issues/20)
Come **architetto**, voglio almeno 3 agenti, ognuno su una famiglia di LLM diversa, così che abbiano punti ciechi diversi.
- **Fatto quando:** una sessione vera gira con 3 agenti su 3 famiglie distinte.
- *Requisiti: FR2*

### US11 · Personalità degli agenti — `Should` · [#21](https://github.com/VampaFrancesco/architect-council/issues/21)
Come **architetto**, voglio che ogni agente abbia un carattere (Pragmatist, Guardian, Innovator, Skeptic), così che il dibattito parta da posizioni diverse.
- **Fatto quando:** ogni agente mostra la sua personalità, che si riflette nelle sue risposte.
- *Requisiti: FR3*

### US12 · Aggiungere un agente senza toccare il codice — `Must ↑` · ASR · [#22](https://github.com/VampaFrancesco/architect-council/issues/22)
Come **sviluppatore**, voglio aggiungere o sostituire un agente cambiando solo la configurazione, così che il consiglio possa crescere senza riscrivere nulla.
- **Fatto quando:** nella demo si aggiunge un quarto agente senza modificare il codice Java.
- *Requisiti: NFR6*

### US13 · Se un LLM cade, si va avanti — `Should` · ASR · [#23](https://github.com/VampaFrancesco/architect-council/issues/23)
Come **architetto**, voglio che se un LLM non risponde si riprovi e poi si continui con gli altri (almeno 2), avvisandomi, così che un guasto non blocchi la sessione.
- **Fatto quando:** un test con un LLM finto sempre in errore porta comunque a termine il dibattito.
- *Requisiti: NFR11*

### US14 · Stesse condizioni per tutti — `Must` · ASR · [#24](https://github.com/VampaFrancesco/architect-council/issues/24)
Come **valutatore**, voglio che tutti gli agenti ricevano lo stesso input, la stessa Knowledge Base e lo stesso budget di token, così che il confronto sia equo.
- **Fatto quando:** i log mostrano input e budget identici per ogni agente.
- *Requisiti: NFR19*

### US15 · Quanto costa una decisione — `Should` · ASR · [#25](https://github.com/VampaFrancesco/architect-council/issues/25)
Come **architetto** e **valutatore**, voglio sapere token, costo e tempo di ogni decisione, così da tenere sotto controllo la spesa e misurarla negli esperimenti.
- **Fatto quando:** ogni messaggio registra i token e ogni sessione ha i totali.
- *Requisiti: FR17, consegna*

### US16 · Esperimenti ripetibili — `Should` · [#30](https://github.com/VampaFrancesco/architect-council/issues/30)
Come **valutatore**, voglio che per ogni chiamata si salvino modello, versione, temperatura e prompt, così che un esperimento si possa ripetere.
- **Fatto quando:** una sessione si può rilanciare con gli stessi parametri.
- *Requisiti: dalla consegna*

### US17 · Baseline: ogni LLM da solo — `Must` · [#35](https://github.com/VampaFrancesco/architect-council/issues/35)
Come **valutatore**, voglio far rispondere ogni LLM da solo (un prompt, niente agenti, niente memoria), così da avere il termine di paragone.
- **Fatto quando:** la baseline gira sugli stessi scenari del consiglio, con lo stesso formato di risposta.
- *Requisiti: dalla consegna*

### US18 · Esperimento A: consiglio contro baseline — `Must` · [#37](https://github.com/VampaFrancesco/architect-council/issues/37)
Come **valutatore**, voglio confrontare consiglio e baseline sugli stessi scenari, così da dimostrare se il consiglio batte il miglior LLM singolo.
- **Fatto quando:** c'è la tabella con accuratezza, trade-off coperti, citazioni corrette, costo e latenza (D1, 6.2).
- *Requisiti: dalla consegna*

---

## Membro 3 · Conoscenza e apprendimento

**Sezioni D1:** 5.4, 6.1, 6.3, 6.4
**ADR:** Knowledge Base e fonti ([ADR004](adr/ADR004-persistenza-e-vector-db.md)), come impara il consiglio

### US19 · Fonti vere, mai inventate — `Must` · ASR · [#26](https://github.com/VampaFrancesco/architect-council/issues/26)
Come **architetto**, voglio che gli agenti consultino una Knowledge Base comune e che ogni citazione porti a un documento reale, così da potermi fidare.
- **Fatto quando:** ogni citazione si apre su un documento esistente; quelle inventate vengono segnalate o scartate.
- *Requisiti: FR10*

### US20 · Caricare nuovi documenti — `Should` · [#27](https://github.com/VampaFrancesco/architect-council/issues/27)
Come **architetto**, voglio aggiungere documenti alla Knowledge Base, così che gli agenti usino anche le mie fonti.
- **Fatto quando:** un documento caricato viene usato dagli agenti nella sessione successiva. *(La pagina di upload è US31, Membro 4.)*
- *Requisiti: FR11*

### US21 · Loop breve: chiedo modifiche — `Must ↑` · ASR · [#31](https://github.com/VampaFrancesco/architect-council/issues/31)
Come **architetto**, voglio chiedere modifiche spiegando il perché e far rifare un giro al consiglio, così da migliorare la decisione in corso.
- **Fatto quando:** il nuovo ADR tiene conto della mia motivazione e la cita. *(Il nuovo giro lo fa partire il motore di Membro 1.)*
- *Requisiti: FR12*

### US22 · Loop lungo: il consiglio ricorda — `Must ↑` · ASR · [#32](https://github.com/VampaFrancesco/architect-council/issues/32)
Come **architetto**, voglio che la mia decisione finale e il motivo vengano ricordati e usati nelle sessioni future, così che il consiglio impari dalle mie scelte.
- **Fatto quando:** una sessione simile ritrova i 3–5 casi passati più vicini e li cita.
- *Requisiti: FR13, FR14*

### US23 · Come impara il consiglio — `Must` · ASR · [#33](https://github.com/VampaFrancesco/architect-council/issues/33)
Come **valutatore**, voglio che sia chiaro e configurabile in che modo il feedback migliora le decisioni (memoria, principi, fiducia per modello…), così da poterlo misurare.
- **Fatto quando:** il meccanismo è descritto in un ADR e si può spegnere, per misurare il "prima".
- *Requisiti: dalla consegna*

### US24 · Benchmark diviso in modo pulito — `Must` · ASR · [#34](https://github.com/VampaFrancesco/architect-council/issues/34)
Come **valutatore**, voglio almeno 20 scenari con risposta corretta, divisi una volta per tutte tra "feedback" e "test", così che il miglioramento non sia solo memoria.
- **Fatto quando:** si usa `adrminer_v5_100_cases.csv` senza le colonne vietate, la divisione è salvata nel repo e un controllo automatico verifica che i casi di test non finiscano mai nel feedback.
- *Requisiti: NFR19, consegna*

### US25 · Come si danno i voti — `Must` · [#36](https://github.com/VampaFrancesco/architect-council/issues/36)
Come **valutatore**, voglio un metodo per giudicare le risposte (una griglia di valutazione, oppure un LLM giudice confrontato con voti umani), così che i punteggi siano credibili.
- **Fatto quando:** la griglia è scritta; se si usa un LLM giudice, si misura quanto concorda con i voti umani. Serve agli esperimenti A e B.
- *Requisiti: dalla consegna*

### US26 · Esperimento B: migliora dopo il feedback? — `Must` · [#38](https://github.com/VampaFrancesco/architect-council/issues/38)
Come **valutatore**, voglio misurare l'accuratezza sui casi di test prima e dopo il feedback, così da dimostrare che il consiglio migliora.
- **Fatto quando:** c'è la curva di apprendimento su più iterazioni (D1, 6.3).
- *Requisiti: dalla consegna*

---

## Membro 4 (@ringoliRob) · Web app e piattaforma

**Sezioni D1:** 3.1, 3.3, 5.1, 5.5
**ADR:** frontend ([ADR006](adr/ADR006-frontend.md)), canale per la vista live

### US27 · Creare una sessione — `Must` · [#14](https://github.com/VampaFrancesco/architect-council/issues/14)
Come **architetto**, voglio creare una sessione inserendo problema, requisiti e vincoli, così da avviare il dibattito.
- **Fatto quando:** la sessione salvata si ritrova con tutti i dati inseriti.
- *Requisiti: FR1*

### US28 · Storico tracciabile — `Must` · ASR · [#15](https://github.com/VampaFrancesco/architect-council/issues/15)
Come **architetto**, voglio che sessioni, messaggi e ADR vengano salvati con un codice di traccia, così da ricostruire chi ha detto cosa e in base a cosa.
- **Fatto quando:** un test automatico sullo storico non trova campi mancanti.
- *Requisiti: NFR2*

### US29 · Dibattito in diretta — `Must ↑` · ASR · [#16](https://github.com/VampaFrancesco/architect-council/issues/16)
Come **architetto**, voglio vedere il dibattito mentre avviene (chi parla, a chi risponde, che fonte usa), così da seguire il ragionamento.
- **Fatto quando:** ogni messaggio compare a schermo entro 1 secondo.
- *Requisiti: FR15, NFR3*

### US30 · Decido io — `Must ↑` · [#28](https://github.com/VampaFrancesco/architect-council/issues/28)
Come **architetto**, voglio accettare, rifiutare o chiedere modifiche all'ADR scrivendo il motivo, così che la decisione finale resti mia.
- **Fatto quando:** ci sono i tre pulsanti, il motivo è obbligatorio e lo stato dell'ADR si aggiorna.
- *Requisiti: FR12, FR13*

### US31 · Pagina di upload — `Should` · [#29](https://github.com/VampaFrancesco/architect-council/issues/29)
Come **architetto**, voglio caricare documenti dalla pagina web, così da arricchire la Knowledge Base senza toccare il codice.
- **Fatto quando:** l'upload funziona dalla pagina. *(La parte backend è US20, Membro 3.)*
- *Requisiti: FR11*

### US32 · Contatore dei token — `Could` · [#39](https://github.com/VampaFrancesco/architect-council/issues/39)
Come **architetto**, voglio vedere token e costo mentre il dibattito procede, così da sapere quanto spendo.
- **Fatto quando:** il contatore si aggiorna in diretta. *(I dati arrivano da US15.)*
- *Requisiti: FR17*

### US33 · Storico ed export — `Could` · [#40](https://github.com/VampaFrancesco/architect-council/issues/40)
Come **architetto**, voglio rivedere ed esportare una sessione conclusa, così da archiviarla o condividerla.
- **Fatto quando:** si esporta in JSON o Markdown.
- *Requisiti: FR16*

### US34 · Si avvia in 10 minuti — `Must ↑` · ASR · [#41](https://github.com/VampaFrancesco/architect-council/issues/41)
Come **sviluppatore** nuovo nel progetto, voglio avviare tutto con `docker compose up` seguendo il README, così da essere operativo in meno di 10 minuti.
- **Fatto quando:** un compagno che non ha mai visto il progetto ci riesce.
- *Requisiti: NFR28*

---

## Ordine di lavoro

1. **Sprint 0:** i 4 contratti comuni (sopra).
2. **Prima versione completa con LLM finti:** una sessione va dalla pagina web fino all'ADR, anche se ancora finta. Comprende US01, 03, 04, 05, 08, 09, 27, 28, 29. Così si vede subito il sistema intero.
3. **Sistema vero:** LLM reali (US10, 13, 14), fonti (US19), consenso e stallo (US06, 07), revisione umana (US30).
4. **Apprendimento e valutazione:** US17, 18, 21–26.
5. **Rifinitura:** Docker (US34, da tenere funzionante sin dall'inizio), funzionalità "Could", demo, documento D1.

## Chi aspetta chi

- **Membro 1 aspetta Membro 2** per gli LLM veri. Intanto usa quello finto.
- **Membro 1 aspetta Membro 3** per le fonti della Knowledge Base. Intanto parte senza.
- **Membro 4 aspetta Membro 1** per gli eventi del dibattito da mostrare live. Il formato si decide nello Sprint 0.
- **Membri 2 e 3** condividono il metodo di valutazione (US25) per gli esperimenti A e B.

## Tutti insieme

- **D1, sezione 1:** tabella dei rischi, da aggiornare per tutto il progetto
- **D1, sezione 2:** requisiti
- **D1, sezione 3.6:** come l'architettura soddisfa i requisiti
- **Notion:** aggiungere le story che vengono dalla consegna e non sono nel Notion (US02, 06, 16, 17, 18, 23, 24, 25, 26)

---

## Appendice · Perché è fatto così

### Perché una parte del sistema a testa

| Alternativa | Scartata perché |
| :-- | :-- |
| Frontend / backend | Il backend è circa l'80% del lavoro: carico sbilanciato |
| Un pilastro a testa | Il dibattito pesa quanto gli altri due pilastri messi insieme |
| Ognuno porta un requisito da capo a fondo | Tutti modificherebbero gli stessi file (Chair, lavagna), con conflitti continui |

**Scelta:** ognuno possiede un pezzo dell'architettura con confini chiari, così si lavora in parallelo. Ognuno ha anche una parte di valutazione o di demo.

### Priorità alzate rispetto al Notion

| Requisito | Da → a | Perché |
| :-- | :-- | :-- |
| FR8 Stallo | P1 → Must | È una regola del protocollo nella consegna. Inoltre il test con agenti sempre in disaccordo finisce per forza in stallo. |
| FR9 ADR con dissenso | P1 → Must | È il risultato finale del dibattito. Gli ADR sono un deliverable. |
| FR12, FR13, FR14 Feedback loop | P1 → Must | È il pilastro 3, obbligatorio. Senza, l'esperimento B non si può fare. |
| FR15, NFR3 Vista live | P1 → Must | "Observable" è obbligatorio ed è un criterio di voto (demo live). |
| NFR6 Agenti sostituibili | P1 → Must | "Swappable" è obbligatorio. |
| NFR28 Docker | P1 → Must | La consegna chiede il setup in meno di 10 minuti ("Source repo: clean history, README, setup in < 10 min"). È obbligatorio il **tempo**, non Docker: Docker Compose è lo strumento scelto dal team nel Notion. Con PostgreSQL + pgvector ([ADR004](adr/ADR004-persistenza-e-vector-db.md)) è il modo più semplice per stare nei 10 minuti. |
| FR17 Token | P2 → Should (dato) / Could (pagina) | Il costo per decisione serve all'esperimento A. Mostrarlo nella pagina è facoltativo. |
