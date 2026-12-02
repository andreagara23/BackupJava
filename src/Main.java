// Press Shift twice to open the Search Everywhere dialog and type `show whitespaces`,
// then press Enter. You can now see whitespace characters in your code.

import control.*;
import control.ControlloBackup;
import control.email.Email;
import control.email.EmailBackup;

import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;

public class Main {
    /**
     * Lancia il controllo sul backup
     *
     * @param args - arg. obblig. args[0] è il percorso della cartella nella quale
     *             eseguire controlli dei backup.
     *             - arg. obblig args[1]: percorso della cartella su cui scrivere i log
     */
    public static void main(String[] args) throws IOException {
        if (args.length != 2) {
            System.out.println("Error: servono due parametri: cartella dei backup e cartella dei log");
            return;
        }
        File root = new File(args[0]);
        File logsDir = new File(args[1]);
        HashMap<String, Allegato> allegati = new HashMap<>(15);
        int totaleWarning = 0;
        if (args.length == 2) {
            System.out.println("Controllo sui backup nella cartella: " + root.getAbsolutePath());
            File fileLogThisDay = new File(logsDir, "log" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE));
            fileLogThisDay.mkdir();
            System.out.println("I file log vengono salvati nella cartella: " + fileLogThisDay.getAbsolutePath());
            for (int j = 0; j < root.listFiles().length; j++) {
                File file = root.listFiles()[j];
                File log = new File(fileLogThisDay, "log" + file.getName().toUpperCase() + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + ".txt");
                log.createNewFile();
                int warnings = 0;
                try (ControlloBackup controlloBackup = new ControlloBackup(file.getAbsolutePath(), log.getAbsolutePath())) {
                    warnings = controlloBackup.verifyAllBackupType();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                if (warnings >= 0) {
                    allegati.put(file.getName(), new Allegato(warnings, log));
                    totaleWarning += warnings;
                }
                if (warnings == -3) {
                    allegati.put(file.getName(), new Allegato(1, log));
                    totaleWarning++;
                }
            }
            File[] allegatiInviare = allegati.values().stream()
                    .filter(allegato -> allegato.getnWarning() > 0)
                    .map(allegato -> allegato.getFileLog())
                    .toArray(File[]::new);
            String message = buildMessage(allegati, totaleWarning);
            sendEmail("destinatario@example.com", totaleWarning, allegatiInviare, message);
            return;

        }
    }

    public static String buildMessage(HashMap<String, Allegato> map, int warning) {
        String text = "E' stato eseguito un controllo dei backup alle ore " + LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES) + ". ";
        text = text + "<br/>Sono stati rilevati in totale " + warning + " warnings" + ". ";
        text = text + "<br/>Riepilogo:";
        String[] nomeClienti = map.keySet().toArray(new String[0]);
        text = text + "<ul>";
        for (String nomeCliente : nomeClienti) {
            Allegato allegato = map.get(nomeCliente);
            text = text + "<li>"  + nomeCliente + ": " + (allegato.getnWarning() > 0 ? allegato.getnWarning() + " warning" : "OK") + "</li>";
        }
        text = text + "</ul>";
        text = text + "Sono allegati i relativi file log in presenza di warning.";
        return text;
    }
    public static void sendEmail(String dest, int warning, File[] pathAllegati, String text) {
        Email emailBackup = EmailBackup.build()
                .setTo(dest)
                .setSubject(warning + " warning nei backup")
                .setText(text)
                .setAllegati(pathAllegati)
                .getEmail();
        emailBackup.send();
    }
}
