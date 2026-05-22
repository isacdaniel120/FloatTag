package dev.floattag.managers;

import dev.floattag.FloatTag;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Location;
import org.bukkit.entity.Display;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class TagManager {

    private final FloatTag plugin;
    private final Map<UUID, TextDisplay> tags = new HashMap<>();
    private int currentSlot = 0;

    public TagManager(FloatTag plugin) {
        this.plugin = plugin;
    }

    public void spawnTag(Player player) {
        removeTag(player);

        double offsetY = plugin.getConfig().getDouble("display.offset-y", 0.3);
        float scale = (float) plugin.getConfig().getDouble("display.scale", 1.0);
        int viewRange = plugin.getConfig().getInt("display.view-range", 32);
        boolean shadow = plugin.getConfig().getBoolean("display.shadow", true);
        boolean background = plugin.getConfig().getBoolean("display.background", false);

        Location loc = player.getLocation().clone().add(0, player.getHeight() + offsetY, 0);

        TextDisplay display = player.getWorld().spawn(loc, TextDisplay.class, td -> {
            td.setText(getFormattedSlot(player, currentSlot));
            td.setBillboard(Display.Billboard.CENTER);
            td.setShadowed(shadow);
            td.setViewRange(viewRange);
            td.setSeeThrough(false);
            td.setPersistent(false);

            if (!background) {
                td.setBackgroundColor(org.bukkit.Color.fromARGB(0, 0, 0, 0));
            }

            td.setTransformation(new Transformation(
                    new Vector3f(0, 0, 0),
                    new AxisAngle4f(0, 0, 0, 1),
                    new Vector3f(scale, scale, scale),
                    new AxisAngle4f(0, 0, 0, 1)
            ));
        });

        tags.put(player.getUniqueId(), display);
        player.addPassenger(display);
    }

    public void removeTag(Player player) {
        TextDisplay display = tags.remove(player.getUniqueId());
        if (display != null && display.isValid()) {
            display.remove();
        }
    }

    public void removeAllTags() {
        tags.values().forEach(td -> {
            if (td != null && td.isValid()) td.remove();
        });
        tags.clear();
    }

    public void rotateAndUpdate() {
        List<String> slots = plugin.getConfig().getStringList("slots");
        if (slots.isEmpty()) return;
        currentSlot = (currentSlot + 1) % slots.size();
        updateAllPlayers();
    }

    public void updateAllPlayers() {
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            TextDisplay display = tags.get(player.getUniqueId());
            if (display == null || !display.isValid()) {
                spawnTag(player);
                continue;
            }
            // Re-attach as passenger if it got detached (e.g. after teleport)
            if (!player.getPassengers().contains(display)) {
                display.teleport(player.getLocation().clone().add(0, player.getHeight() +
                        plugin.getConfig().getDouble("display.offset-y", 0.3), 0));
                player.addPassenger(display);
            }
            display.setText(getFormattedSlot(player, currentSlot));
        }
    }

    private String getFormattedSlot(Player player, int slotIndex) {
        List<String> slots = plugin.getConfig().getStringList("slots");
        if (slots.isEmpty()) return "";

        String text = slots.get(slotIndex % slots.size());

        if (plugin.hasPAPI()) {
            text = PlaceholderAPI.setPlaceholders(player, text);
        }

        return FloatTag.color(text);
    }

    public int getCurrentSlot() { return currentSlot; }
}
