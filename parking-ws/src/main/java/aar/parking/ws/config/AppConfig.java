package aar.parking.ws.config;

import java.io.InputStream;
import java.util.Properties;

public class AppConfig {
    private static final Properties properties = new Properties();

    static {
        try (InputStream in = AppConfig.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) {
                properties.load(in);
            } else {
                System.err.println("config.properties not found in classpath for parking-ws, using defaults.");
            }
        } catch (Exception e) {
            System.err.println("Error loading config.properties: " + e.getMessage());
        }
    }

    public static String getRestApiUrl() {
        return properties.getProperty("rest.api.url", "http://localhost:8080/parking-rest/api");
    }

    public static String getRestApiKey() {
        return properties.getProperty("rest.api.key", "secret-parking-token-2026");
    }

    public static int getPollIntervalSeconds() {
        try {
            return Integer.parseInt(properties.getProperty("rest.poll.interval.seconds", "5"));
        } catch (NumberFormatException e) {
            return 5;
        }
    }
}
