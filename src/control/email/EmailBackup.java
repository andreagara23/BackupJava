package control.email;

public class EmailBackup extends Email{
    EmailBackup() {
      setFrom("backup@example.com");
      setPort(Host.CUSTOM.getTlsPort());
      setHost(Host.CUSTOM.getHost());
      setAuthentication(false);
    }
    
    public static EmailBuilder build() {
        return new EmailBuilder(new EmailBackup());
    }
}
