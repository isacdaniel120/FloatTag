package dev.floattag.tasks;

import dev.floattag.FloatTag;
import org.bukkit.scheduler.BukkitTask;

public class RotationTask {

    private final FloatTag plugin;
    private BukkitTask task;

    public RotationTask(FloatTag plugin) {
        this.plugin = plugin;
    }

    public void start() {
        long intervalTicks = plugin.getConfig().getInt("rotation-interval", 60) * 20L;
        task = plugin.getServer().getScheduler().runTaskTimer(
                plugin,
                () -> plugin.getTagManager().rotateAndUpdate(),
                intervalTicks,
                intervalTicks
        );
    }

    public void stop() {
        if (task != null && !task.isCancelled()) {
            task.cancel();
        }
    }
}
