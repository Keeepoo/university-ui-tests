package ru.university.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class Config {
    private static final Properties VALUES = new Properties();
    static {
        try (InputStream input = Config.class.getResourceAsStream("/config.properties")) {
            if (input == null) throw new IllegalStateException("config.properties not found");
            VALUES.load(input);
        } catch (IOException e) { throw new ExceptionInInitializerError(e); }
    }
    private Config() { }
    public static String get(String key) { return System.getProperty(key, VALUES.getProperty(key, "")); }
    public static int number(String key) { return Integer.parseInt(get(key)); }
    public static boolean flag(String key) { return Boolean.parseBoolean(get(key)); }
}
