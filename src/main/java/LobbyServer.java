import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.GameMode;
import net.minestom.server.entity.Player;
import net.minestom.server.event.GlobalEventHandler;
import net.minestom.server.event.player.AsyncPlayerConfigurationEvent;
import net.minestom.server.event.player.PlayerSpawnEvent;
import net.minestom.server.event.server.ServerListPingEvent;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.block.Block;

public class LobbyServer {

    private static InstanceContainer lobbyInstance;
    private static ConfigManager config;
    private static PluginManager pluginManager;
    private static Pos spawnLocation;

    public static void main(String[] args) {
        // Load configuration
        config = new ConfigManager();
        LoggerUtil.setConfig(config);

        LoggerUtil.info("Starting Minestom Lobby Server...");

        // Initialize spawn location from config
        spawnLocation = new Pos(
                config.getDouble("lobby.spawn.x", 0.5),
                config.getDouble("lobby.spawn.y", 65.0),
                config.getDouble("lobby.spawn.z", 0.5)
        );

        MinecraftServer server = MinecraftServer.init();

        // Set online mode
        boolean onlineMode = config.getBoolean("server.online-mode", false);
        LoggerUtil.info("Online mode: " + (onlineMode ? "enabled" : "disabled"));

        // Create lobby instance
        lobbyInstance = MinecraftServer.getInstanceManager().createInstanceContainer();

        int platformHeight = config.getInt("lobby.platform.height", 64);
        String platformMaterial = config.getString("lobby.platform.material", "STONE");

        lobbyInstance.setGenerator(unit -> {
            unit.modifier().fillHeight(platformHeight, platformHeight, Block.STONE);
        });

        lobbyInstance.enableAutoChunkLoad(true);

        // Register events
        GlobalEventHandler eventHandler = MinecraftServer.getGlobalEventHandler();

        eventHandler.addListener(AsyncPlayerConfigurationEvent.class, event -> {
            Player player = event.getPlayer();
            event.setSpawningInstance(lobbyInstance);
            player.setRespawnPoint(spawnLocation);
        });

        eventHandler.addListener(PlayerSpawnEvent.class, event -> {
            Player player = event.getPlayer();
            setupPlayer(player);
            createLobbyPlatform();

            if (event.isFirstSpawn()) {
                LoggerUtil.logJoin(player.getUsername());
            }
        });

//        // Server list ping (MOTD)
//        eventHandler.addListener(ServerListPingEvent.class, event -> {
//            String motd = config.getString("server.motd", "§6§lMinestom Lobby");
//            var response = event.getResponse();
//            response.setDescription(net.kyori.adventure.text.Component.text(motd));
//        });

        // Register lobby event handler
        new LobbyEventHandler(config);

        // Load plugins
        pluginManager = new PluginManager(config);
        pluginManager.loadPlugins();

        // Start command handler
        new CommandHandler(config, pluginManager);

        // Get server settings from config
        String serverIp = config.getString("server.ip", "0.0.0.0");
        int serverPort = config.getInt("server.port", 25565);

        // Start server
        server.start(serverIp, serverPort);

        LoggerUtil.info("=================================");
        LoggerUtil.info("Lobby server started successfully!");
        LoggerUtil.info("Address: " + serverIp + ":" + serverPort);
        LoggerUtil.info("Type 'help' for available commands");
        LoggerUtil.info("=================================");
    }

    private static void setupPlayer(Player player) {
        // Get gamemode from config
        String gamemodeStr = config.getString("lobby.gamemode", "ADVENTURE");
        GameMode gamemode = GameMode.valueOf(gamemodeStr.toUpperCase());
        player.setGameMode(gamemode);

        // Get flying settings from config
        boolean allowFlying = config.getBoolean("lobby.allow-flying", false);
        player.setAllowFlying(allowFlying);
        player.setFlying(false);

        player.teleport(spawnLocation);
        player.setHealth(20);
        player.setFood(20);

        // Clear inventory
        player.getInventory().clear();

        // Send welcome message from config
        String welcomeMsg = config.getString("messages.welcome", "§6§l» §eWelcome to the Lobby! §6§l«");
        player.sendMessage(welcomeMsg);
    }

    private static void createLobbyPlatform() {
        int size = config.getInt("lobby.platform.size", 10);
        int height = config.getInt("lobby.platform.height", 64);

        Block platformBlock = Block.STONE;
        Block borderBlock = Block.GLASS;

        // Create a spawn platform
        for (int x = -size; x <= size; x++) {
            for (int z = -size; z <= size; z++) {
                lobbyInstance.setBlock(x, height, z, platformBlock);

                // Add border
                if (Math.abs(x) == size || Math.abs(z) == size) {
                    lobbyInstance.setBlock(x, height + 1, z, borderBlock);
                }
            }
        }

        // Add centerpiece
        lobbyInstance.setBlock(0, height + 1, 0, Block.BEACON);
        lobbyInstance.setBlock(0, height, 0, Block.IRON_BLOCK);
    }

    public static InstanceContainer getLobbyInstance() {
        return lobbyInstance;
    }

    public static Pos getSpawnLocation() {
        return spawnLocation;
    }

    public static ConfigManager getConfig() {
        return config;
    }
}