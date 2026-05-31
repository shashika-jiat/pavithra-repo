package lk.jiat.slsmartfashion.util;

import com.google.gson.Gson;
import java.security.SecureRandom;
import java.util.UUID;

public class AppUtil {
    public static final Gson GSON = new Gson();
    public static final String MAIN_APP_CURRENCY = "LKR";
    public static final String APP_COUNTRY = "Sri Lanka";
    public static final int DEFAULT_SELECTOR_VALUE = 0;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    public static String generateVerificationCode() {
        int code = SECURE_RANDOM.nextInt(1_000_000);
        return String.format("%06d", code);
    }

    public static String generateResetToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    public static String formatCurrency(double amount) {
        return String.format("LKR %.2f", amount);
    }
}
