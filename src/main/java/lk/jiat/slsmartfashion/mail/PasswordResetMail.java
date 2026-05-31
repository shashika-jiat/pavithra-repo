package lk.jiat.slsmartfashion.mail;

import lk.jiat.slsmartfashion.util.Env;

public class PasswordResetMail implements Mailable {
    private final String to;
    private final String resetLink;

    public PasswordResetMail(String to, String resetLink) {
        this.to = to;
        this.resetLink = resetLink;
    }

    @Override public String getTo() { return to; }

    @Override public String getSubject() {
        return Env.get("app.name") + " - Password Reset Request";
    }

    @Override public String getBody() {
        return "<div style='font-family:Arial,sans-serif;max-width:600px;margin:0 auto;'>"
            + "<div style='background:#1a1a2e;padding:30px;text-align:center;'>"
            + "<h1 style='color:#e63946;margin:0;'>SL Smart Fashion</h1>"
            + "</div>"
            + "<div style='background:#f8f9fa;padding:40px;'>"
            + "<h2 style='color:#1a1a2e;'>Password Reset Request</h2>"
            + "<p style='color:#555;'>We received a request to reset your password. Click the button below to proceed:</p>"
            + "<div style='text-align:center;margin:30px 0;'>"
            + "<a href='" + resetLink + "' style='background:#e63946;color:#fff;padding:14px 32px;border-radius:6px;"
            + "text-decoration:none;font-weight:bold;font-size:16px;'>Reset Password</a>"
            + "</div>"
            + "<p style='color:#888;font-size:13px;'>This link expires in 1 hour. If you did not request a password reset, please ignore this email.</p>"
            + "</div>"
            + "<div style='background:#1a1a2e;padding:20px;text-align:center;'>"
            + "<p style='color:#888;margin:0;font-size:12px;'>&copy; 2024 SL Smart Fashion. All rights reserved.</p>"
            + "</div></div>";
    }
}
