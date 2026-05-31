package lk.jiat.slsmartfashion.mail;

import lk.jiat.slsmartfashion.util.Env;

public class VerificationMail implements Mailable {
    private final String to;
    private final String code;

    public VerificationMail(String to, String code) {
        this.to = to;
        this.code = code;
    }

    @Override public String getTo() { return to; }

    @Override public String getSubject() {
        return Env.get("app.name") + " - Email Verification";
    }

    @Override public String getBody() {
        return "<div style='font-family:Arial,sans-serif;max-width:600px;margin:0 auto;'>"
            + "<div style='background:#1a1a2e;padding:30px;text-align:center;'>"
            + "<h1 style='color:#e63946;margin:0;'>SL Smart Fashion</h1>"
            + "<p style='color:#fff;margin:5px 0;'>Sri Lanka's Premier Fashion Store</p>"
            + "</div>"
            + "<div style='background:#f8f9fa;padding:40px;'>"
            + "<h2 style='color:#1a1a2e;'>Verify Your Email Address</h2>"
            + "<p style='color:#555;'>Thank you for registering with SL Smart Fashion. Use the code below to verify your email:</p>"
            + "<div style='background:#fff;border:2px solid #e63946;border-radius:8px;padding:20px;text-align:center;margin:20px 0;'>"
            + "<h1 style='color:#e63946;letter-spacing:10px;margin:0;font-size:36px;'>" + code + "</h1>"
            + "</div>"
            + "<p style='color:#888;font-size:14px;'>This code expires in 24 hours. Do not share this with anyone.</p>"
            + "</div>"
            + "<div style='background:#1a1a2e;padding:20px;text-align:center;'>"
            + "<p style='color:#888;margin:0;font-size:12px;'>&copy; 2024 SL Smart Fashion. All rights reserved.</p>"
            + "</div></div>";
    }
}
