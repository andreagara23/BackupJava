package control.email;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import java.io.File;
import java.io.IOException;
import java.util.Properties;

public class Email {
    private String subject;
    private String text;
    private File[] allegati;
    private String to;
    private String from;
    //   String host = "smtp.office365.com";
    private String host;
    private String password;
    private boolean authentication;
    private int port = -1;
    public enum Host {
        GMAIL("smtp.gmail.com", 587),
        OUTLOOK("smtp.office365.com", 587),
        CUSTOM("smtp.example.com", -1);
        private String host;
        private int tlsPort;
        Host(String host, int tlsPort) {
            this.host = host;
            this.tlsPort = tlsPort;
        }
        public String getHost() {
            return host;
        }
        public int getTlsPort() {
            return tlsPort;
        }
    }
    Email() {

    }
    public static EmailBuilder build() {
        return new EmailBuilder(new Email());
    }

    public void send() {
        // Get system properties
        Properties properties = System.getProperties();
        // Setup mail server
        properties.setProperty("mail.smtp.host", host);
        if (port != -1) {
            properties.put("mail.smtp.port", Integer.toString(port));
        }
        Session session;
        if (authentication) {
            //properties.put("mail.smtp.ssl.enable", "true");
            properties.put("mail.smtp.auth", "true");
            properties.put("mail.smtp.starttls.enable", "true");
            // Get the default Session object. con autenticazione
            session = Session.getInstance(properties, new Authenticator() {
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(from, password);
                }
            });
        } else {
            session = Session.getDefaultInstance(properties);
        }
        try {
            // Create a default MimeMessage object.
            MimeMessage message = new MimeMessage(session);
            // Set From: header field of the header.
            message.setFrom(new InternetAddress(from));
            // Set To: header field of the header.
            message.addRecipient(Message.RecipientType.TO, new InternetAddress(to));
            // Set Subject: header field
            message.setSubject(subject);

            BodyPart messageBodyPart = new MimeBodyPart();
            messageBodyPart.setContent(text, "text/html");

            Multipart multipart = new MimeMultipart();
            multipart.addBodyPart(messageBodyPart);
            if (allegati != null) {
                for (File file : allegati) {
                    MimeBodyPart attachmentPart = new MimeBodyPart();
                    attachmentPart.attachFile(file);
                    multipart.addBodyPart(attachmentPart);
                }
                message.setContent(multipart);
            }
            // Send message
            Transport.send(message);
            System.out.println("Sent message successfully to " + to + "....");
        } catch (MessagingException mex) {
            mex.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public File[] getAllegati() {
        return allegati;
    }

    public void setAllegati(File[] allegati) {
        this.allegati = allegati;
    }

    public String getTo() {
        return to;
    }

    public void setTo(String to) {
        this.to = to;
    }

    public String getFrom() {
        return from;
    }

    public void setFrom(String from) {
        this.from = from;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public String getHost() {
        return host;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isAuthentication() {
        return authentication;
    }

    public void setAuthentication(boolean authentication) {
        this.authentication = authentication;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }
}
