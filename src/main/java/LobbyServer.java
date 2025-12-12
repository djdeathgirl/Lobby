import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.GameMode;
import net.minestom.server.entity.Player;
import net.minestom.server.event.GlobalEventHandler;
import net.minestom.server.event.player.AsyncPlayerConfigurationEvent;
import net.minestom.server.event.player.PlayerSpawnEvent;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.block.Block;

public class LobbyServer {

    private static InstanceContainer lobbyInstance;
    private static final Pos SPAWN_LOCATION = new Pos(0.5, 65, 0.5);

    public static void main(String[] args) {
        MinecraftServer server = MinecraftServer.init();

        // Create lobby instance
        lobbyInstance = MinecraftServer.getInstanceManager().createInstanceContainer();
        lobbyInstance.setGenerator(unit -> {
            unit.modifier().fillHeight(64, 64, Block.GRASS_BLOCK);
        });

        // Enable chunk autoloading
        lobbyInstance.enableAutoChunkLoad(true);

        // Register events
        GlobalEventHandler eventHandler = MinecraftServer.getGlobalEventHandler();

        eventHandler.addListener(AsyncPlayerConfigurationEvent.class, event -> {
            Player player = event.getPlayer();
            event.setSpawningInstance(lobbyInstance);
            player.setRespawnPoint(SPAWN_LOCATION);
        });

        eventHandler.addListener(PlayerSpawnEvent.class, event -> {
            Player player = event.getPlayer();
            setupPlayer(player);
            createLobbyPlatform();
        });

        // Register additional handlers
        new LobbyEventHandler();

        // Start server
        server.start("0.0.0.0", 25565);

        System.out.println("Lobby server started on port 25565");
    }

    private static void setupPlayer(Player player) {
        player.setGameMode(GameMode.ADVENTURE);
        player.setAllowFlying(false);
        player.setFlying(false);
        player.teleport(SPAWN_LOCATION);
        player.setHealth(20);
        player.setFood(20);

        // Clear inventory
        player.getInventory().clear();

        // Send welcome message
        player.sendMessage("§6§l» §eWelcome to the Lobby! §6§l«");
    }

    private static void createLobbyPlatform() {
        // Create a spawn platform
        for (int x = -10; x <= 10; x++) {
            for (int z = -10; z <= 10; z++) {
                lobbyInstance.setBlock(x, 64, z, Block.STONE);

                // Add border
                if (Math.abs(x) == 10 || Math.abs(z) == 10) {
                    lobbyInstance.setBlock(x, 65, z, Block.GLASS);
                }
            }
        }

        // Add centerpiece
        lobbyInstance.setBlock(0, 65, 0, Block.BEACON);
        lobbyInstance.setBlock(0, 64, 0, Block.IRON_BLOCK);
    }

    public static InstanceContainer getLobbyInstance() {
        return lobbyInstance;
    }

    public static Pos getSpawnLocation() {
        return SPAWN_LOCATION;
    }
}
