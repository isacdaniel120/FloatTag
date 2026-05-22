package dev.floattag;

import dev.floattag.listeners.PlayerListener;
import dev.floattag.managers.TagManager;
import dev.floattag.tasks.RotationTask;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

public class FloatTag extends JavaPlugin {

    private static FloatTag instance;
    private TagManager tagManager;
    private RotationTask rotationTask;
    private boolean hasPAPI = false;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            hasPAPI = true;
            getLogger().info("PlaceholderAPI hooked.");
        } else {
            getLogger().warning("PlaceholderAPI not found. Placeholders will not be parsed.");
        }

        this.tagManager = new TagManager(this);
        this.rotationTask = new RotationTask(this);

        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
        getServer().getOnlinePlayers().forEach(p -> tagManager.spawnTag(p));
        rotationTask.start();

        getLogger().info("FloatTag enabled.");
    }

    @Override
    public void onDisable() {
        if (rotationTask != null) rotationTask.stop();
        if (tagManager != null) tagManager.removeAllTags();
        getLogger().info("FloatTag disabled.");
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (!command.getName().equalsIgnoreCase("floattag")) return false;

        if (!sender.hasPermission("floattag.admin")) {
            sender.sendMessage(color(getConfig().getString("messages.no-permission", "&cNo permission.")));
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            rotationTask.stop();
            tagManager.removeAllTags();
            reloadConfig();
            tagManager = new TagManager(this);
            rotationTask = new RotationTask(this);
            getServer().getOnlinePlayers().forEach(p -> tagManager.spawnTag(p));
            rotationTask.start();
            sender.sendMessage(color(getConfig().getString("messages.reload", "&aReloaded.")));
            return true;
        }

        sender.sendMessage(color("&eFloatTag &7v" + getDescription().getVersion() + " &8by &fgugli"));
        sender.sendMessage(color("&7/floattag reload &8- &freload the config"));
        return true;
    }

    public static FloatTag getInstance() { return instance; }
    public TagManager getTagManager() { return tagManager; }
    public boolean hasPAPI() { return hasPAPI; }

    public static String color(String text) {
        return text.replace("&", "\u00a7");
    }
}
