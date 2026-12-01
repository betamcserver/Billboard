package org.garsooon.billboard.listeners;

import com.legacyminecraft.poseidon.event.profile.PlayerProfileIdChangedEvent;
import com.legacyminecraft.poseidon.event.profile.PlayerProfileNameChangedEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.garsooon.billboard.billboard;

/**
 * Migrates ads when a player's name or UUID changes. Changes are batched and
 * saved once on the next tick.
 */
public class ProfileMigrationListener implements Listener {

    private final billboard plugin;

    private boolean flushScheduled;
    private int renamed;
    private int rekeyed;

    public ProfileMigrationListener(billboard plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onProfileNameChanged(PlayerProfileNameChangedEvent event) {
        if (event.getNewName() == null) return;
        int changed = plugin.getAdManager().renamePlayer(event.getProfile().getUniqueId(), event.getOldName(), event.getNewName());
        if (changed > 0) {
            renamed += changed;
            scheduleFlush();
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onProfileIdChanged(PlayerProfileIdChangedEvent event) {
        if (event.getOldId().equals(event.getNewId())) return;
        int changed = plugin.getAdManager().rekeyPlayer(event.getOldId(), event.getNewId());
        if (changed > 0) {
            rekeyed += changed;
            scheduleFlush();
        }
    }

    private void scheduleFlush() {
        if (flushScheduled) return;
        flushScheduled = true;
        plugin.getServer().getScheduler().scheduleSyncDelayedTask(plugin, this::flush, 1L);
    }

    private void flush() {
        flushScheduled = false;
        plugin.getAdManager().saveData();
        plugin.getLogger().info("Profile migration: " + renamed + " ads renamed, " + rekeyed + " ads re-keyed");
        renamed = 0;
        rekeyed = 0;
    }
}
