package dev.floattag.listeners;

import dev.floattag.FloatTag;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public class PlayerListener implements Listener {

    private final FloatTag plugin;

    public PlayerListener(FloatTag plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        plugin.getServer().getScheduler().runTaskLater(plugin, () ->
                plugin.getTagManager().spawnTag(event.getPlayer()), 5L);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.getTagManager().removeTag(event.getPlayer());
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        plugin.getServer().getScheduler().runTaskLater(plugin, () ->
                plugin.getTagManager().spawnTag(event.getPlayer()), 5L);
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent event) {
        // Remove old tag immediately (it stays in old world otherwise)
        plugin.getTagManager().removeTag(event.getPlayer());
        plugin.getServer().getScheduler().runTaskLater(plugin, () ->
                plugin.getTagManager().spawnTag(event.getPlayer()), 5L);
    }
}
