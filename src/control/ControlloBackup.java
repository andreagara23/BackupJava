package control;

import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.time.Instant;
import java.time.ZoneId;
import java.util.stream.Collectors;


/**
 * The class must be close
 */
public class ControlloBackup implements AutoCloseable{
    private final LogFile logFile;
    private final String path;
    private final String pathLogFile;

    public enum BackupType {
        /**
         *
         */
        GIORNALIERO("BKP"),
        SETTIMANALE("BKPS"),
        MENSILE("BKPM");
        private final String prefisso;

        BackupType(String prefisso) {
            this.prefisso = prefisso;
        }

        public static boolean startWith(File file, BackupType backupType) {
            String name = file.getName();
            if (backupType == BackupType.GIORNALIERO) {
                return name.startsWith(BackupType.GIORNALIERO.getPrefisso())
                        && !name.startsWith(BackupType.MENSILE.getPrefisso())
                        && !name.startsWith(BackupType.SETTIMANALE.getPrefisso());
            } else {
                return name.startsWith(backupType.getPrefisso());
            }
        }

        public String getPrefisso() {
            return prefisso;
        }
    }

    public ControlloBackup(String path, String pathLogFile) throws IOException {
        this.pathLogFile = pathLogFile;
        this.logFile = new LogFile(new FileWriter(pathLogFile));
        this.path = path;
    }

    /**
     * Trova i primi due file più recenti seguende la data dell'ultima modifica
     *
     * @param bkp
     * @return File[], file[0] la più recente, file[1] la seconda più recente
     */
    private File[] findLastTwoBackup(File[] bkp) {
        File mostRecentBkp, secondRecentBkp;
        File[] fileOrdinati = Arrays.stream(bkp)
                .sorted((file1, file2) -> getLastModifiedDateTime(file1).compareTo(getLastModifiedDateTime(file2)))
                .toArray(File[]::new);
        mostRecentBkp = fileOrdinati[fileOrdinati.length - 1];
        secondRecentBkp = fileOrdinati[fileOrdinati.length - 2];
        return new File[]{mostRecentBkp, secondRecentBkp};
    }

    /**
     * Controlla se il file esiste altrimenti notifica e chiude il programma
     *
     * @param file
     */
    private boolean exist(File file) {
        if (!file.exists()) {
            writeTemporaryLog("Error: non esiste la cartella di backup");
            return false;
        }
        return true;
    }

    /**
     * Controlla se il directory contiene files altrimenti notifica e chiude il
     * programma
     *
     * @param directory
     */
    private boolean containsFile(File directory) {
        if (directory.listFiles().length == 0) {
            writeTemporaryLog("Error: Nella cartella " + directory.getName() + "\t non ci sono file");
            return false;
        }
        return true;
    }

    /**
     * metodo confronta le dimensioni dei due file e notifica
     *
     * @param fileNuovo
     * @param fileVecchio
     */
    private void confrontaDimensione(File fileNuovo, File fileVecchio) throws IOException {
        // if (fileVecchio.length() == 0) {
        // System.out.println("Il file " + fileVecchio.getName() + "\t nella backup " +
        // fileVecchio.getParentFile().getName() + " è vuoto");
        // } else
        if (fileVecchio.length() > fileNuovo.length() && fileNuovo.length() != 0) {
            double differenzaDimensione = Math.round((fileVecchio.length() - fileNuovo.length()) / 1_048_576f * 1000.0) / 1000.0;
            double nuovaDimensione = Math.round(fileNuovo.length() / 1_048_576f * 1000.0) / 1000.0;
            writeTemporaryLog("Alert: " + fileNuovo.getName() +
                    "\t ha ridotto la sua dimensione di " + differenzaDimensione + " MB. La nuova dimensione = "
                    + nuovaDimensione + " MB");
        }
        // if (fileVecchio.length() == fileNuovo.length()) {
        //     System.out.println("Il file " + fileNuovo.getName()
        //             + " ha mantenuto la stessa dimensione");
        // } else if (fileNuovo.length() > fileVecchio.length()) {
        //     System.out.println("Il file " + fileNuovo.getName() +
        //             " è stato aggiornato. La dimensione è maggiore");
        // } else {
        //     System.out.println("Il file " + fileNuovo.getName()
        //             + " ha ridotto la sua dimensione.");
        // }
    }

    /**
     * Trova elemento nell'array ed esegui controlli sulle dimensioni
     * in caso vine trovato elimina il file dall'array senza shifting
     *
     * @param fileVecchi
     * @param fileNuovo
     * @return index del file corrispodente nell'array altrimenti ritorna -1
     */
    private int searchAndControls(File[] fileVecchi, File fileNuovo) throws IOException {
        int index = -1;
        for (int i = 0; i < fileVecchi.length; i++) {
            File f = fileVecchi[i];
            if (f == null) {
                continue;
            }
            if (f.getName().equals(fileNuovo.getName())) {
                confrontaDimensione(fileNuovo, f);
                return i;
            }
        }
        return index;
    }

    public static boolean esisteBackupRecenti(File[] bkp) {
        return Arrays.stream(bkp)
                .anyMatch(file -> getLastModifiedDateTime(file).toLocalDate().isEqual(LocalDate.now())
                        || getLastModifiedDateTime(file).isAfter(LocalDateTime.now().minusDays(1).withHour(22).withMinute(30)));
    }

    public static File[] getBackupConTipo(File[] bkp, BackupType backupType) {
        return Arrays.stream(bkp)
                .filter(file -> BackupType.startWith(file, backupType) && file.isDirectory())
                .toArray(File[]::new);
    }

    /**
     * S
     * @return int, ritorna -3 se non rileva nessun backup di qualsiasi tipo
     * @throws IOException
     */
    public int verifyAllBackupType() throws IOException {
        int tempWarning, warnings = 0;
        int countError = 0;
        for (ControlloBackup.BackupType backupType : ControlloBackup.BackupType.values()) {
            warnings += ((tempWarning = verifyBackup(backupType)) > 0) ? tempWarning : 0;
            if (tempWarning == -3 || tempWarning == -2) {
                logFile.deleteTemporary();
                if (tempWarning == -3)
                    countError++;
            } else {
                logFile.writeOnFile();
            }
        }
        if (countError == 3) {
            writeTemporaryLog("Data di esecuzione: " + LocalDate.now() + ".\r\n");
            writeTemporaryLog("Non è stato rilevato backup eseguito tra ieri (dopo le 22:30) e oggi");
            logFile.writeOnFile();
            return -3;
        }
        return warnings;
    }

    /**
     * Metodo verifica gli backup che sono all'interno della cartella indicati nel
     * path ed esegue un controllo confrontando contenuti dei due backup più
     * recenti.
     * Controllo si esegue solo su backup giornalieri che iniziano il loro nome con
     * BKP
     * Metodo notifica in caso:
     * 1. se il nuovo backup contiene un file vuoto
     * 2. se il nuovo backup non contiene un file che è presente nel vecchio backup
     * 3. se il nuovo backup non contiene alcun file
     *
     * @return int numero di warning trovati
     */
    public int verifyBackup(BackupType backupType) throws IOException {
        writeTemporaryLog("\r\nControllo sui backup " + backupType.name() + " nella cartella: " + path);
        writeTemporaryLog("Orario di esecuzione: " + LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES));
        File cartellaBkp = new File(path);
        if (!cartellaBkp.exists() || !cartellaBkp.isDirectory()) {
            writeTemporaryLog("Error: percorso/directory non trovato: " + path);
            return -2;
        }
        File[] bkp = getBackupConTipo(cartellaBkp.listFiles(), backupType);
        if (bkp.length == 0) {
            writeTemporaryLog("Message: non sono stati rilevati cartelle di backup " + backupType.name());
            return -2;
        }
        //Controlla se recentemente sono stati eseguiti backup
        //Un backup recente deve essere fatto nella stessa giornata del lancio del programma o giorno prima dopo le ore 22:30
        if (!esisteBackupRecenti(bkp)) {
            writeTemporaryLog("Message: non sono state rilevate le cartelle di backup " + backupType.name() + " tra ieri (dopo le 22:30) e oggi");
            return -3;
        }
        if (bkp.length == 1) {
            return verifyOneCopyBackup(bkp[0]);
        } else {
            File[] lastTwoBkp = findLastTwoBackup(bkp);
            return verifyTwoCopyBackup(lastTwoBkp[1], lastTwoBkp[0]);
        }
    }

    /**
     * Ritorna un oggetto LocalDateTime dell'ultima data di modifica del file
     *
     * @param file da cui ricavare la data dell'ultima modifica
     * @return LocalDateTime ritorna dataTime dell'ultima modifica del file
     */
    private static LocalDateTime getLastModifiedDateTime(File file) {
        return LocalDateTime.ofInstant(
                Instant.ofEpochMilli(file.lastModified()), ZoneId.systemDefault());
    }

    private int verifyOneCopyBackup(File bkp) throws IOException {
        int warning = 0;
        writeTemporaryLog("Message: E'presente solo una copia di backup " + bkp.getName() + " : " + getLastModifiedDateTime(bkp).truncatedTo(ChronoUnit.MINUTES));
        File check = bkp;
        if (check.listFiles() == null) {
            writeTemporaryLog("Error: Non è una cartella: " + bkp.getName() + " : " + getLastModifiedDateTime(bkp));
            writeTemporaryLog("\r\nFinito, totale warning = " + warning);
            return warning;
        }
        if (check.listFiles().length == 0) {
            writeTemporaryLog("Warning: non sono stati rilevati file nella cartella " + check.getName());
            warning++;
        } else {
            for (File file : check.listFiles()) {
                if (file.length() == 0) {
                    writeTemporaryLog("Warning: " + file.getName() + "\t nel backup " + check.getName() + " è vuoto");
                    warning++;
                }
            }
        }
        writeTemporaryLog("\r\nFinito, totale warning = " + warning);
        return warning;
    }

    private int verifyTwoCopyBackup(File vecchioBkp, File nuovoBkp) throws IOException {
        int warning = 0;
        LocalDateTime dateVecchio = getLastModifiedDateTime(vecchioBkp).truncatedTo(ChronoUnit.MINUTES),
                dateNuovo = getLastModifiedDateTime(nuovoBkp).truncatedTo(ChronoUnit.MINUTES);
        writeTemporaryLog("Controllo tra il backup vecchio " + vecchioBkp.getName() + ": "
                + dateVecchio + " e nuovo " + nuovoBkp.getName() + ": " + dateNuovo);
        if (!exist(vecchioBkp) || !exist(nuovoBkp)) {
            return -1;
        }
        if (!containsFile(nuovoBkp)) {
            writeTemporaryLog("\r\nFinito, totale warning = " + ++warning);
            return warning;
        }
        File[] fileCartella1 = vecchioBkp.listFiles(), fileCartella2 = nuovoBkp.listFiles();
        for (File f2 : fileCartella2) {
            if (f2.length() == 0) {
                writeTemporaryLog("Warning: " + f2.getName() + "\t nel nuovo backup " + nuovoBkp.getName() + " è vuoto");
                warning++;
            }
            int index;
            if ((index = searchAndControls(fileCartella1, f2)) != -1) {
                fileCartella1[index] = null;
            }
        }
        for (File file : fileCartella1) {
            if (file != null) {
                writeTemporaryLog("Warning: " + file.getName() + "\t è presente nel vecchio backup ma NON nel nuovo");
                warning++;
            }
        }
        writeTemporaryLog("\r\nFinito, totale warning = " + warning);
        return warning;
    }

    private void writeTemporaryLog(String s) {
        String newLine = System.lineSeparator();
        logFile.writeTemporary(s);
        logFile.writeTemporary(newLine);
    }

    public void close() {
        try {
            logFile.writeOnFile();
            logFile.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
