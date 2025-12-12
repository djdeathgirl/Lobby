import net.minestom.server.MinecraftServer;
import net.minestom.server.entity.Player;
import net.minestom.server.event.player.*;
import net.minestom.server.event.entity.EntityDamageEvent;
import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.event.item.ItemDropEvent;

public class LobbyEventHandler {

    public LobbyEventHandler() {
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
                player.sendMessage("§cYou fell into the void!");
            }
        });

        // Chat formatting
        MinecraftServer.getGlobalEventHandler().addListener(PlayerChatEvent.class, event -> {
            Player player = event.getPlayer();
            String message = event.getRawMessage();

            event.setCancelled(true);

            // Broadcast formatted message
            String formatted = "§7" + player.getUsername() + " §8» §f" + message;
            MinecraftServer.getConnectionManager().getOnlinePlayers()
                    .forEach(p -> p.sendMessage(formatted));
        });

        // Join message
        MinecraftServer.getGlobalEventHandler().addListener(PlayerSpawnEvent.class, event -> {
            if (event.isFirstSpawn()) {
                Player player = event.getPlayer();
                String joinMsg = "§a§l+ §a" + player.getUsername() + " joined the lobby";
                MinecraftServer.getConnectionManager().getOnlinePlayers()
                        .forEach(p -> p.sendMessage(joinMsg));
            }
        });

        // Leave message
        MinecraftServer.getGlobalEventHandler().addListener(PlayerDisconnectEvent.class, event -> {
            Player player = event.getPlayer();
            String leaveMsg = "§c§l- §c" + player.getUsername() + " left the lobby";
            MinecraftServer.getConnectionManager().getOnlinePlayers()
                    .forEach(p -> p.sendMessage(leaveMsg));
        });
    }
}