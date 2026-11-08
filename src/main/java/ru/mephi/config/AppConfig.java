package ru.mephi.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class AppConfig {
    private static AppConfig instance;
    private final Properties properties;

    private AppConfig() {
        properties = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new RuntimeException("Файл config.properties не найден в resources");
            }
            properties.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при чтении config.properties", e);
        }
    }

    public static synchronized AppConfig getInstance() {
        if (instance == null) {
            instance = new AppConfig();
        }
        return instance;
    }

    public int getDefaultTtlHours() {
        return Integer.parseInt(properties.getProperty("link.default.ttl.hours", "24"));
    }

    public int getDefaultMaxClicks() {
        return Integer.parseInt(properties.getProperty("link.default.max.clicks", "10"));
    }

    public int getShortCodeLength() {
        return Integer.parseInt(properties.getProperty("link.short.code.length", "8"));
    }
}