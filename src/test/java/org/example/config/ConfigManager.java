package org.example.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class ConfigManager {

    private static final Properties properties = new Properties();
    private static final String CONFIG_PATH = "src/test/resources/config.properties";

    static {
        try (FileInputStream fis = new FileInputStream(CONFIG_PATH)) {
            properties.load(fis);
        } catch (IOException e) {
            System.err.println("config.properties not found, using defaults.");
        }
    }

    public static String getBaseUrl() {
        return properties.getProperty("base.url", "https://gorest.co.in/public/v2");
    }

    public static String getToken() {
        return properties.getProperty("auth.token", "3952ee2700e3ee3be8a539efbf88c5588d41a4867f39fe18ac31343bfc19e5ac");
    }
}

