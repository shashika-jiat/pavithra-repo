package lk.jiat.slsmartfashion.mail;

public interface Mailable {
    String getTo();
    String getSubject();
    String getBody();
}
