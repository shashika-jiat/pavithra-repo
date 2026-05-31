package lk.jiat.slsmartfashion.util;

import java.io.InputStream;
import java.util.Properties;

public class Env {
    private static final Properties props = new Properties();

    static {
        try (InputStream is = Env.class.getClassLoader().getResourceAsStream("app.properties")) {
            if (is != null) props.load(is);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String get(String key) {
        return props.getProperty(key, "");
    }
}
