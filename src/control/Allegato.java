package control;

import java.io.*;

public class Allegato {

    private int nWarning;

    private File fileLog;

    public Allegato(int nWarning, File fileLog) {
        this.nWarning = nWarning;
        this.fileLog = fileLog;
    }

    public int getnWarning() {
        return nWarning;
    }

    public void setnWarning(int nWarning) {
        this.nWarning = nWarning;
    }

    public File getFileLog() {
        return fileLog;
    }

    public void setFileLog(File fileLog) {
        this.fileLog = fileLog;
    }
}