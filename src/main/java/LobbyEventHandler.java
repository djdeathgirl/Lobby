import net.minestom.server.MinecraftServer;
import net.minestom.server.entity.Player;
import net.minestom.server.event.player.*;
import net.minestom.server.event.entity.EntityDamageEvent;
import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.event.item.ItemDropEvent;

public class LobbyEventHandler {

    private final ConfigManager config;

    public LobbyEventHandler(ConfigManager config) {
        this.config = config;
        registerEvents();
    }

    private void registerEvents() {
        // Prevent damage
        MinecraftServer.getGlobalEventHandler().addListener(EntityDamageEvent.class, event -> {
            if (event.getEntity() instanceof Player) {
                event.setCancelled(true);
            }
        });

        // Prevent item dropping
        MinecraftServer.getGlobalEventHandler().addListener(ItemDropEvent.class, event -> {
            event.setCancelled(true);
        });

        // Prevent inventory clicking
        MinecraftServer.getGlobalEventHandler().addListener(InventoryPreClickEvent.class, event -> {
            if (event.getPlayer() != null) {
                event.setCancelled(true);
            }
        });

        // Prevent block breaking
        MinecraftServer.getGlobalEventHandler().addListener(PlayerBlockBreakEvent.class, event -> {
            event.setCancelled(true);
        });

        // Prevent block placing
        MinecraftServer.getGlobalEventHandler().addListener(PlayerBlockPlaceEvent.class, event -> {
            event.setCancelled(true);
        });

        // Respawn on void fall
        MinecraftServer.getGlobalEventHandler().addListener(PlayerMoveEvent.class, event -> {
            Player player = event.getPlayer();
            if (player.getPosition().y() < 0) {
                player.teleport(LobbyServer.getSpawnLocation());

                String voidMsg = config.getString("messages.void-teleport", "§cYou fell into the void!");
                player.sendMessage(voidMsg);
            }
        });

        // Chat formatting
        MinecraftServer.getGlobalEventHandler().addListener(PlayerChatEvent.class, event -> {
            Player player = event.getPlayer();
            String message = event.getRawMessage();

            event.setCancelled(true);

            // Log chat
            LoggerUtil.logChat(player.getUsername(), message);

            // Get chat format from config
            String chatFormat = config.getString("messages.chat-format", "§7{player} §8» §f{message}");
            String formatted = chatFormat
                    .replace("{player}", player.getUsername())
                    .replace("{message}", message);

            // Broadcast formatted message
            MinecraftServer.getConnectionManager().getOnlinePlayers()
                    .forEach(p -> p.sendMessage(formatted));
        });

        // Join message
        MinecraftServer.getGlobalEventHandler().addListener(PlayerSpawnEvent.class, event -> {
            if (event.isFirstSpawn()) {
                Player player = event.getPlayer();

                String joinMsgTemplate = config.getString("messages.player-join", "§a§l+ §a{player} joined the lobby");
                String joinMsg = joinMsgTemplate.replace("{player}", player.getUsername());

                MinecraftServer.getConnectionManager().getOnlinePlayers()
                        .forEach(p -> p.sendMessage(joinMsg));
            }
        });

        // Leave message
        MinecraftServer.getGlobalEventHandler().addListener(PlayerDisconnectEvent.class, event -> {
            Player player = event.getPlayer();

            LoggerUtil.logLeave(player.getUsername());

            String leaveMsgTemplate = config.getString("messages.player-leave", "§c§l- §c{player} left the lobby");
            String leaveMsg = leaveMsgTemplate.replace("{player}", player.getUsername());

            MinecraftServer.getConnectionManager().getOnlinePlayers()
                    .forEach(p -> p.sendMessage(leaveMsg));
        });
    }
}