package me.lukiiy.lysten;

import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Properties;

public class Config {
    private final Properties properties = new Properties();
    private final File file;
    private final String modName;
    protected boolean needsRestart;

    public Config(String fileName, String modName) {
        File confDir = FabricLoader.getInstance().getConfigDir().toFile();
        if (!confDir.exists()) confDir.mkdirs();

        this.file = new File(confDir, fileName + ".properties");
        this.modName = modName;

        load();
    }

    public void load() {
        if (!file.exists()) save();

        try (InputStreamReader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            properties.load(reader);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void save() {
        try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            properties.store(writer, modName + " Config");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public boolean has(String key) {
        return properties.getProperty(key) != null;
    }

    public <T> void set(String key, T value) {
        if (value == null) properties.remove(key); else properties.setProperty(key, String.valueOf(value));

        save();
    }

    public <T> void setIfAbsent(String key, T defaultValue) {
        if (!has(key)) set(key, defaultValue);
    }

    @SuppressWarnings("unchecked")
    public <T> T get(String key, T fallback) {
        String stored = properties.getProperty(key);
        if (stored == null) return fallback;

        try {
            Object parsed = switch (fallback) { // neverending
                case Integer _ -> Integer.parseInt(stored.trim());
                case Long _ -> Long.parseLong(stored.trim());
                case Float _ -> Float.parseFloat(stored.trim());
                case Double _ -> Double.parseDouble(stored.trim());
                case Boolean _ -> Boolean.parseBoolean(stored.trim());
                case Enum<?> _ -> parseEnum(fallback, stored.trim());
                default -> stored;
            };

            return (T) parsed;
        } catch (Exception e) {
            return fallback;
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private <E extends Enum<E>> E parseEnum(Object fallback, String toParse) { // TODO
        Class<E> theClass = (Class<E>) fallback.getClass();

        return Enum.valueOf(theClass, toParse);
    }

    public <T> Key<T> key(String name, T defaultValue) {
        return new Key<>(name, defaultValue);
    }

    public boolean needsRestart() {
        return needsRestart;
    }

    public final class Key<T> {
        public final String key;
        public final T defaultValue;
        public boolean reloadable = true;

        private Key(String key, T defaultValue) {
            this.key = key;
            this.defaultValue = defaultValue;
        }

        public String name() {
            return key;
        }

        public T defaultValue() {
            return defaultValue;
        }

        public T get() {
            return Config.this.get(key, defaultValue);
        }

        public void set(T value) {
            if (!reloadable && !Objects.equals(get(), value)) Config.this.needsRestart = true;

            Config.this.set(key, value);
        }

        public Key<T> setUnreloadable() {
            this.reloadable = false;
            return this;
        }
    }
}