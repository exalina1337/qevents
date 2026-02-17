package com.qevents.utils;

import com.qevents.QEvents;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;

public class ActionBarManager {
    
    private final QEvents plugin;
    private final Map<Player, BukkitTask> activeBars;
    
    public ActionBarManager(QEvents plugin) {
        this.plugin = plugin;
        this.activeBars = new HashMap<>();
    }
    
    /**
     * Send actionbar message to a player
     */
    public void sendActionBar(Player player, String message) {
        if (!plugin.getConfigManager().isActionBarEnabled()) {
            return;
        }
        
        try {
            player.spigot().sendMessage(ChatMessageType.ACTION_BAR, 
                new TextComponent(MessageUtils.colorize(message)));
        } catch (Exception e) {
            // Fallback for older versions or compatibility issues
            plugin.getLogger().warning("Failed to send actionbar to " + player.getName() + ": " + e.getMessage());
        }
    }
    
    /**
     * Send actionbar message to all online players
     */
    public void sendActionBarToAll(String message) {
        if (!plugin.getConfigManager().isActionBarEnabled()) {
            return;
        }
        
        for (Player player : Bukkit.getOnlinePlayers()) {
            sendActionBar(player, message);
        }
    }
    
    /**
     * Send persistent actionbar that stays for specified duration
     */
    public void sendPersistentActionBar(Player player, String message, int durationSeconds) {
        if (!plugin.getConfigManager().isActionBarEnabled()) {
            return;
        }
        
        // Cancel existing actionbar for this player
        cancelActionBar(player);
        
        // Send actionbar every second to keep it visible
        BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            sendActionBar(player, message);
        }, 0L, 20L); // Every second
        
        activeBars.put(player, task);
        
        // Cancel after duration
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            cancelActionBar(player);
        }, durationSeconds * 20L);
    }
    
    /**
     * Send persistent actionbar to all players
     */
    public void sendPersistentActionBarToAll(String message, int durationSeconds) {
        if (!plugin.getConfigManager().isActionBarEnabled()) {
            return;
        }
        
        for (Player player : Bukkit.getOnlinePlayers()) {
            sendPersistentActionBar(player, message, durationSeconds);
        }
    }
    
    /**
     * Cancel actionbar for specific player
     */
    public void cancelActionBar(Player player) {
        BukkitTask task = activeBars.remove(player);
        if (task != null && !task.isCancelled()) {
            task.cancel();
        }
        
        // Clear actionbar
        sendActionBar(player, "");
    }
    
    /**
     * Cancel all active actionbars
     */
    public void cancelAllActionBars() {
        for (Map.Entry<Player, BukkitTask> entry : activeBars.entrySet()) {
            BukkitTask task = entry.getValue();
            if (task != null && !task.isCancelled()) {
                task.cancel();
            }
            
            // Clear actionbar
            sendActionBar(entry.getKey(), "");
        }
        
        activeBars.clear();
    }
    
    /**
     * Send event notification actionbar
     */
    public void sendEventNotification(String eventName, String timeRemaining) {
        String message = plugin.getLanguageManager().getMessage("actionbar.event-starting", 
            "event", eventName, "time", timeRemaining);
        
        int duration = plugin.getConfigManager().getActionBarDuration();
        sendPersistentActionBarToAll(message, duration);
    }
    
    /**
     * Send event active actionbar
     */
    public void sendEventActive(String eventName, int durationMinutes) {
        String message = plugin.getLanguageManager().getMessage("actionbar.event-active", 
            "event", eventName, "duration", String.valueOf(durationMinutes));
        
        int duration = plugin.getConfigManager().getActionBarDuration();
        sendPersistentActionBarToAll(message, duration);
    }
    
    /**
     * Send next event info actionbar
     */
    public void sendNextEventInfo(String eventName, String timeUntil) {
        String message = plugin.getLanguageManager().getMessage("actionbar.next-event", 
            "event", eventName, "time", timeUntil);
        
        sendActionBarToAll(message);
    }
    
    /**
     * Clean up when player leaves
     */
    public void onPlayerQuit(Player player) {
        cancelActionBar(player);
    }
}