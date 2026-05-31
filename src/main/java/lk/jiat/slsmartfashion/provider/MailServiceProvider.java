package lk.jiat.slsmartfashion.provider;

import jakarta.mail.*;
import jakarta.mail.internet.*;
import lk.jiat.slsmartfashion.mail.Mailable;
import lk.jiat.slsmartfashion.util.Env;

import java.util.Properties;

public class MailServiceProvider {
    private static MailServiceProvider instance;
    private final Session session;

    private MailServiceProvider() {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", Env.get("mail.host"));
        props.put("mail.smtp.port", Env.get("mail.port"));

        String username = Env.get("mail.username");
        String password = Env.get("mail.password");

        session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });
    }

    public static MailServiceProvider getInstance() {
        if (instance == null) instance = new MailServiceProvider();
        return instance;
    }

    public void sendMail(Mailable mail) {
        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(Env.get("app.mail"), Env.get("app.name")));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(mail.getTo()));
            message.setSubject(mail.getSubject());
            message.setContent(mail.getBody(), "text/html; charset=utf-8");
            Transport.send(message);
        } catch (Exception e) {
            System.err.println("Mail sending failed: " + e.getMessage());
        }
    }
}
