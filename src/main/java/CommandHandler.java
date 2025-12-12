import net.minestom.server.MinecraftServer;

import java.util.Scanner;

public class CommandHandler {
    private final ConfigManager config;
    private final PluginManager pluginManager;
    private boolean running = true;

    public CommandHandler(ConfigManager config, PluginManager pluginManager) {
        this.config = config;
        this.pluginManager = pluginManager;
        startConsoleReader();
    }

    private void startConsoleReader() {
        Thread consoleThread = new Thread(() -> {
            Scanner scanner = new Scanner(System.in);

            while (running) {
                if (scanner.hasNextLine()) {
                    String input = scanner.nextLine();
                    handleCommand(input);
                }
            }

            scanner.close();
        }, "Console-Thread");

        consoleThread.setDaemon(true);
        consoleThread.start();
    }

    private void handleCommand(String input) {
        String[] args = input.split(" ");
        String command = args[0].toLowerCase();

        LoggerUtil.info("[CONSOLE] Executing command: " + input);

        switch (command) {
            case "stop" -> {
                LoggerUtil.info("Stopping server...");
                MinecraftServer.stopCleanly();
                running = false;
            }

            case "restart" -> {
                LoggerUtil.info("Restarting server...");
                MinecraftServer.getConnectionManager().getOnlinePlayers()
                        .forEach(player -> player.kick("§cServer is restarting..."));

                // Wait a bit for players to disconnect
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

                MinecraftServer.stopCleanly();
                running = false;

                // Note: Actual restart would require external script
                LoggerUtil.info("Server stopped. Use external script to restart.");
            }

            case "reload" -> {
                LoggerUtil.info("Reloading configuration and plugins...");
                config.reload();

                if (config.getBoolean("plugins.enabled", true)) {
                    pluginManager.reloadPlugins();
                }

                LoggerUtil.info("Reload complete!");
            }

            case "list" -> {
                int online = MinecraftServer.getConnectionManager().getOnlinePlayers().size();
                LoggerUtil.info("Players online: " + online);
                MinecraftServer.getConnectionManager().getOnlinePlayers()
                        .forEach(player -> LoggerUtil.info("  - " + player.getUsername()));
            }

            case "plugins" -> {
                if (config.getBoolean("plugins.enabled", true)) {
                    LoggerUtil.info("Loaded plugins: " + pluginManager.getLoadedPlugins().size());
                    pluginManager.getLoadedPlugins().forEach(name ->
                            LoggerUtil.info("  - " + name)
                    );
                } else {
                    LoggerUtil.info("Plugin system is disabled in config.yml");
                }
            }

            case "help" -> {
                LoggerUtil.info("Available commands:");
                LoggerUtil.info("  stop - Stop the server");
                LoggerUtil.info("  restart - Restart the server");
                LoggerUtil.info("  reload - Reload config and plugins");
                LoggerUtil.info("  list - List online players");
                LoggerUtil.info("  plugins - List loaded plugins");
                LoggerUtil.info("  help - Show this help message");
            }

            default -> LoggerUtil.warn("Unknown command: " + command + ". Type 'help' for available commands.");
        }
    }
}