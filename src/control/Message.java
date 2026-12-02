package control;

public enum Message {
    BACKUP_ONLY_ONE_COPY("Message: Esiste solo una copia di backup: %s : %b"),
    IS_NOT_DIRECTORY("Message: Non è una cartella: %b"),
    TOTAL_WARNING("Finito, totale warning = %d");

    enum Error {
        PERCORSO_NOT_FOUND("Error: percorso/directory non trovato: %s"),
        DIR_NOT_EXIST("Error: La cartella %s non esiste"),
        FILE_NOT_EXIST("Error: Nella cartella %s \t non ci sono file"),
        BACKUP_DIR_NOT_EXIST("Error: Non ci sono le cartelle di backup %s"),
        BACKUP_RECENT_NOT_EXIST("Error: Non ci sono le cartelle di backup di tipo %s");
        private String errorDescription;

        Error(String errorDescription) {
            this.errorDescription = errorDescription;
        }

        public String getErrorDescription() {
            return errorDescription;
        }
    }
    enum Warning {
        FILES_NOT_EXIST("Warning: Non sono presenti file nella cartella %s"),
        FILE_IS_EMPTY("Warning: Il file %s \t è VUOTO nel backup %s"),
        FILE_NOT_FOUND_ON_NEW_BACKUP("Warning: il file %s \t è presente nella vecchia backup %s ma NON nella nuova %s");
        private String warningDescription;

        Warning(String warningDescription) {
            this.warningDescription = warningDescription;
        }

        public String getWarningDescription() {
            return warningDescription;
        }
    }
    enum Alert {
        DIMENSION_DECREASE("Alert: Il file %s \t ha ridotto la sua dimensione di %d MB, la nuova dimensione = %d MB"),
        ;
        private String alertDescription;

        Alert(String alertDescription) {
            this.alertDescription = alertDescription;
        }

        public String getAlertDescription() {
            return alertDescription;
        }
    }
    private String messageDescription;
    Message(String messageDescription) {
        this.messageDescription = messageDescription;
    }

    public String getMessageDescription() {
        return messageDescription;
    }
}

