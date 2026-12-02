# Backup Controller

Programma Java da riga di comando che verifica ogni giorno che i backup di più server/clienti siano stati eseguiti correttamente e, in caso di anomalie, invia un'email di riepilogo con i file di log in allegato.

> Progetto sviluppato durante un'esperienza di PCTO in ambito sistemi e reti.

## Cosa controlla

Per ogni sottocartella della cartella radice (una per server/cliente) cerca le cartelle di backup di tre tipi, riconosciute dal prefisso del nome:

| Tipo        | Prefisso |
|-------------|----------|
| Giornaliero | `BKP`    |
| Settimanale | `BKPS`   |
| Mensile     | `BKPM`   |

Per ciascun tipo segnala un **warning** quando:

1. non esiste nessun backup tra le 22:30 di ieri e oggi;
2. il backup più recente non contiene file o contiene file vuoti;
3. un file presente nel backup precedente manca in quello nuovo.

Segnala inoltre un **alert** (non conteggiato come warning) se un file è diventato più piccolo rispetto al backup precedente.

Viene generato un file di log per ogni server/cliente. Al termine parte un'email HTML con il riepilogo (OK / numero di warning per ciascuno) e, in allegato, i log di chi ha warning.

## Struttura attesa

```
backups/                 <- primo argomento
├── server1/
│   ├── BKP20261120/
│   ├── BKP20261121/
│   ├── BKPS20261115/
│   └── BKPM20261101/
└── server2/
    └── ...
```

## Requisiti

- Java 8 o superiore
- JavaMail (`javax.mail`) e JavaBeans Activation Framework (`activation`), da scaricare e mettere nella cartella `lib/`

## Configurazione

Prima dell'uso, sostituisci i valori segnaposto nel codice:

- mittente e server SMTP in `src/control/email/EmailBackup.java` e nell'enum `Host` di `Email.java`
- destinatari in `src/Main.java`

## Compilazione ed esecuzione

```bash
# compilazione
javac -cp "lib/*" -d out $(find src -name "*.java")

# esecuzione (su Windows usa ; al posto di :)
java -cp "out:lib/*" Main <cartella_backup> <cartella_log>
```

- `<cartella_backup>`: cartella radice con una sottocartella per server/cliente
- `<cartella_log>`: dove salvare i log (viene creata una sottocartella `logAAAAMMGG` per ogni giorno)

Per un controllo giornaliero automatico si può schedulare il comando con Task Scheduler (Windows) o cron (Linux).

## Struttura del codice

```
src/
├── Main.java                  # ciclo sulle cartelle, riepilogo e invio email
└── control/
    ├── ControlloBackup.java   # logica dei controlli sui backup
    ├── LogFile.java           # scrittura log con buffer temporaneo
    ├── Allegato.java          # log + numero di warning da allegare
    ├── Message.java           # testi dei messaggi
    └── email/
        ├── Email.java         # invio via JavaMail
        ├── EmailBuilder.java  # builder per costruire l'email
        └── EmailBackup.java   # email con mittente/host preimpostati
```
