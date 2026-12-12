# Trotta Bus (non ufficiale)

App Android per il trasporto pubblico urbano di Trotta Bus Services nelle reti di Fiumicino e Campobasso. Serve a consultare fermate, linee e orari, a vedere le fermate vicine e a comprare e validare i biglietti tramite il sito del gestore, ticketonbus.trotta.it.

Questa applicazione non è ufficiale e non ha alcun rapporto con Trotta Bus Services S.p.A.

## Funzioni

- Elenco fermate con ricerca per nome o per linea, ordinamento per distanza quando la posizione è disponibile e fermate preferite salvate sul dispositivo.
- Scheda fermata con i prossimi passaggi divisi tra oggi e domani, il tempo mancante e gli orari per linea.
- Elenco linee con numero di corse, giorni di servizio e stagione (invernale o estiva), più una scheda per linea con tutte le fermate e i relativi orari.
- Biglietti: prenotazione, pagamento sulla pagina Nexi del gestore, borsellino, storico e validazione a bordo tramite il codice vettura.
- Creazione dell'account e recupero della password direttamente dall'app: i dati vengono inviati al sito del gestore con gli stessi campi e le stesse regole della sua pagina di registrazione (password di almeno 8 caratteri con maiuscola, minuscola e numero).
- Schermata "Il mio account": dati dell'account, cambio password (il sito la reimposta con un collegamento via e-mail), rimozione della password salvata sul dispositivo. Il sito del gestore non permette di correggere o cancellare un account, quindi per questo l'app prepara un messaggio a Trotta già compilato.
- Accesso ai biglietti con le credenziali di ticketonbus.trotta.it. La password si salva sul dispositivo, cifrata, solo se si spunta "Ricorda la password".

## Dati su fermate e linee

Il file `app/src/main/assets/transit.json` è incluso nell'APK e non richiede connessione. Contiene due reti:

| Rete | Fermate | Linee | Corse |
| --- | --- | --- | --- |
| Fiumicino | 379 | 18 | 108 |
| Campobasso | 324 | 33 | 119 |

I giorni di servizio sono feriale (lun-ven), sabato e festivo; dove la rete pubblica orari del sabato (Fiumicino) il sabato usa solo quelli, altrove vale come un giorno feriale. Le fermate, l'ordine delle fermate, i giorni di servizio e gli orari di partenza provengono dalle pagine ufficiali delle linee invernali ed estive e dai PDF pubblicati dal gestore. Le coordinate delle fermate vengono da OpenStreetMap; quando un nome non è geolocalizzabile la posizione è interpolata lungo il percorso tra le fermate vicine e la fermata è segnalata come approssimativa.

### Orari pubblicati

L'app mostra solo orari pubblicati dal gestore. Campobasso ha gli orari per singola fermata, ricavati dal PDF ufficiale del piano di bacino invernale; per le corse estive esiste solo l'orario di partenza dal capolinea. Per Fiumicino il gestore pubblica unicamente gli orari di partenza dal capolinea. Gli orari di passaggio intermedi, che in una versione precedente venivano calcolati dalla distanza lungo il percorso, sono stati tolti perché troppo lontani da quelli reali: le fermate della linea restano elencate, senza orario.

Nessun dato è in tempo reale: l'app non conosce la posizione dei mezzi.

## Lingue

L'interfaccia è tradotta in inglese (predefinito), italiano, spagnolo, francese, tedesco e rumeno. La lingua si sceglie dalla sezione Info dell'app e viene applicata all'avvio. I testi di errore che arrivano dal sito del gestore restano in italiano.

## Compilazione

Richiede JDK 21 e Android SDK con API 36.

```
JAVA_HOME=/percorso/del/jdk21 ./gradlew :app:assembleDebug
```

APK generato in `app/build/outputs/apk/debug/app-debug.apk`. Per la versione release (firmata con la chiave di debug, adatta all'installazione diretta e non al Play Store) si usa `:app:assembleRelease`, che produce `app/build/outputs/apk/release/app-release.apk`.

Test unitari:

```
JAVA_HOME=/percorso/del/jdk21 ./gradlew :app:testDebugUnitTest
```

## Struttura

```
app/src/main/java/it/trotta/ticketonbus/
  MainActivity.kt            attività principale, apre i link esterni
  data/                      client del sito, parser HTML, modelli, preferenze
  data/transit/              modello del dataset, logica di orari e distanze, GPS
  ui/                        schermate Compose, componenti, view model, messaggi
app/src/main/assets/         dataset delle reti
app/src/main/res/values*/    stringhe tradotte
app/src/test/                test unitari e pagine HTML catturate dal sito
tools/strings_table.py       genera i file di stringhe da un'unica tabella
```

I file in `app/src/test/resources/fixtures` sono risposte reali catturate da ticketonbus.trotta.it, con i dati personali rimossi. Contengono i commenti usati dal sito come marcatori di inizio e fine elenco: il parser li usa come riferimento, quindi non vanno eliminati.

## Attribuzioni

- Linee, fermate e orari: Trotta Bus Services S.p.A., dalle pagine e dai PDF ufficiali del gestore.
- Coordinate delle fermate: OpenStreetMap contributors, licenza ODbL.
- I marchi Trotta Bus e Ticket on Bus appartengono ai rispettivi titolari e sono citati solo per descrivere il servizio.

## Limiti noti

- A Fiumicino sono noti solo gli orari di partenza dal capolinea, non quelli delle fermate intermedie.
- Le coordinate delle fermate sono quelle di OpenStreetMap o interpolate, non quelle ufficiali del gestore: per questo l'app non ha una mappa.
- La validazione di un biglietto richiede il codice vettura esposto a bordo e viene rifiutata dal sistema se il codice è errato.
- L'app dipende dall'HTML del sito del gestore per l'area clienti: se il sito cambia struttura, i parser vanno aggiornati.
