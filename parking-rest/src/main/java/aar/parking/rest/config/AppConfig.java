package aar.parking.rest.config;

import java.io.InputStream;
import java.util.Properties;

public class AppConfig {
    private static final Properties properties = new Properties();

    static {
        try (InputStream in = AppConfig.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) {
                properties.load(in);
            } else {
                System.err.println("config.properties not found in classpath, using defaults.");
            }
        } catch (Exception e) {
            System.err.println("Error loading config.properties: " + e.getMessage());
        }
    }

    public static String getApiKey() {
        return properties.getProperty("api.key", "secret-parking-token-2026");
    }

    public static int getSimulationIntervalSeconds() {
        try {
            return Integer.parseInt(properties.getProperty("simulation.interval.seconds", "5"));
        } catch (NumberFormatException e) {
            return 5;
        }
    }
}
