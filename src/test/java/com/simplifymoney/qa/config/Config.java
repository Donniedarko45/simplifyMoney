package com.simplifymoney.qa.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Reads config.properties, then local.properties, then -D system properties (last one wins). */
public final class Config {
    private static final Properties PROPS = new Properties();

    static {
        load("config.properties", true);
        load("local.properties", false);
        PROPS.putAll(System.getProperties());
    }

    private Config() {}

    private static void load(String name, boolean required) {
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream(name)) {
            if (in == null) {
                if (required) throw new IllegalStateException(name + " not found on classpath");
                return;
            }
            PROPS.load(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + name, e);
        }
    }

    public static String get(String key) {
        String v = PROPS.getProperty(key);
        return v == null ? "" : v.trim();
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public static boolean getBool(String key) {
        return Boolean.parseBoolean(get(key));
    }
}
