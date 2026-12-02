package control;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Writer;

public class LogFile extends BufferedWriter {
    private String tempBuffer = "";
    public LogFile(Writer out) {
        super(out);
    }

    public void writeTemporary(String s) {
        tempBuffer = tempBuffer + s;
    }
    public void deleteTemporary (){
        tempBuffer = "";
    }
    public void writeOnFile () throws IOException {
        write(tempBuffer);
        tempBuffer = "";
    }

}
