import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LoggerUtil {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static ConfigManager config;

    public static void setConfig(ConfigManager configManager) {
        config = configManager;
    }

    public static void info(String message) {
        if (config != null && config.getBoolean("logging.enabled", true)) {
            String time = LocalDateTime.now().format(TIME_FORMAT);
            System.out.println("[" + time + "] [INFO] " + message);
        }
    }

    public static void warn(String message) {
        if (config != null && config.getBoolean("logging.enabled", true)) {
            String time = LocalDateTime.now().format(TIME_FORMAT);
            System.out.println("[" + time + "] [WARN] " + message);
        }
    }

    public static void error(String message) {
        if (config != null && config.getBoolean("logging.enabled", true)) {
            String time = LocalDateTime.now().format(TIME_FORMAT);
            System.err.println("[" + time + "] [ERROR] " + message);
        }
    }

    public static void logJoin(String playerName) {
        if (config != null && config.getBoolean("logging.log-joins", true)) {
            info("Player joined: " + playerName);
        }
    }

    public static void logLeave(String playerName) {
        if (config != null && config.getBoolean("logging.log-leaves", true)) {
            info("Player left: " + playerName);
        }
    }

    public static void logChat(String playerName, String message) {
        if (config != null && config.getBoolean("logging.log-chat", true)) {
            info("[CHAT] " + playerName + ": " + message);
        }
    }

    public static void logCommand(String playerName, String command) {
        if (config != null && config.getBoolean("logging.log-commands", true)) {
            info("[COMMAND] " + playerName + ": " + command);
        }
    }
}
