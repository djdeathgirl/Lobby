import org.yaml.snakeyaml.Yaml;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ConfigManager {
    private static final String CONFIG_FILE = "config.yml";
    private Map<String, Object> config;

    public ConfigManager() {
        loadConfig();
    }

    public void loadConfig() {
        File configFile = new File(CONFIG_FILE);

        if (!configFile.exists()) {
            createDefaultConfig();
        }

        try (InputStream input = Files.newInputStream(configFile.toPath())) {
            Yaml yaml = new Yaml();
            config = yaml.load(input);
            System.out.println("[Config] Configuration loaded successfully!");
        } catch (IOException e) {
            System.err.println("[Config] Failed to load config: " + e.getMessage());
            config = new HashMap<>();
        }
    }

    private void createDefaultConfig() {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("config.yml")) {
            if (input == null) {
                // Create default config
                String defaultConfig = """
                    server:
                      ip: "0.0.0.0"
                      port: 25565
                      online-mode: false
                      motd: "§6§lMinestom Lobby §8| §7Welcome!"
                    
                    lobby:
                      spawn:
                        x: 0.5
                        y: 65.0
                        z: 0.5
                      gamemode: "ADVENTURE"
                      allow-flying: false
                      platform:
                        size: 10
                        height: 64
                        material: "STONE"
                        border-material: "GLASS"
                    
                    messages:
                      welcome: "§6§l» §eWelcome to the Lobby! §6§l«"
                      player-join: "§a§l+ §a{player} joined the lobby"
                      player-leave: "§c§l- §c{player} left the lobby"
                      void-teleport: "§cYou fell into the void!"
                      chat-format: "§7{player} §8» §f{message}"
                    
                    plugins:
                      enabled: true
                      folder: "plugins"
                      enabled-plugins: []
                    
                    logging:
                      enabled: true
                      log-joins: true
                      log-leaves: true
                      log-chat: true
                      log-commands: true
                      log-movement: false
                    """;

                Files.writeString(Path.of(CONFIG_FILE), defaultConfig);
                System.out.println("[Config] Created default config.yml");
            }
        } catch (IOException e) {
            System.err.println("[Config] Failed to create default config: " + e.getMessage());
        }
    }

    public String getString(String path, String defaultValue) {
        Object value = getNestedValue(path);
        return value != null ? value.toString() : defaultValue;
    }

    public int getInt(String path, int defaultValue) {
        Object value = getNestedValue(path);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return defaultValue;
    }

    public double getDouble(String path, double defaultValue) {
        Object value = getNestedValue(path);
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        return defaultValue;
    }

    public boolean getBoolean(String path, boolean defaultValue) {
        Object value = getNestedValue(path);
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        return defaultValue;
    }

    @SuppressWarnings("unchecked")
    public List<String> getStringList(String path) {
        Object value = getNestedValue(path);
        if (value instanceof List) {
            return (List<String>) value;
        }
        return List.of();
    }

    private Object getNestedValue(String path) {
        String[] keys = path.split("\\.");
        Object current = config;

        for (String key : keys) {
            if (current instanceof Map) {
                current = ((Map<?, ?>) current).get(key);
            } else {
                return null;
            }
        }

        return current;
    }

    public void reload() {
        loadConfig();
        System.out.println("[Config] Configuration reloaded!");
    }
}
