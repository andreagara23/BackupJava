package control.email;

import java.io.File;

public class EmailBuilder {
    private Email email;

    EmailBuilder() {
        this.email = new Email();
    }
    EmailBuilder(Email email) {
        this.email = email;
    }

    public EmailBuilder setSubject(String subject) {
        email.setSubject(subject);
        return this;
    }

    public EmailBuilder setText(String text) {
        email.setText(text);
        return this;
    }

    public EmailBuilder setAllegati(File[] allegati) {
        email.setAllegati(allegati);
        return this;
    }

    public EmailBuilder setFrom(String from) {
        email.setFrom(from);
        return this;
    }

    public EmailBuilder setHost(String host) {
        email.setHost(host);
        return this;
    }

    public EmailBuilder setTo(String to) {
        email.setTo(to);
        return this;
    }

    public EmailBuilder setPassword(String password) {
        email.setPassword(password);
        return this;
    }

    public EmailBuilder setAuthentication(boolean authentication) {
        email.setAuthentication(authentication);
        return this;
    }

    public EmailBuilder setPort(int port) {
        email.setPort(port);
        return this;
    }

    public Email getEmail() {
        return email;
    }

}
