package com.qevents.events;

import com.qevents.QEvents;
import com.qevents.utils.MessageUtils;
import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class EventManager {
    
    private final QEvents plugin;
    private final Map<String, EventInfo> scheduledEvents;
    private final Map<String, BukkitTask> notificationTasks;
    private BossBar currentBossBar;
    
    public EventManager(QEvents plugin) {
        this.plugin = plugin;
        this.scheduledEvents = new HashMap<>();
        this.notificationTasks = new HashMap<>();
        
        // Load events from config
        loadEventsFromConfig();
    }
    
    private void loadEventsFromConfig() {
        scheduledEvents.clear(); // Clear existing events before reload
        
        if (plugin.getConfigManager().getEventsConfig().getConfigurationSection("events") == null) {
            return;
        }
        
        for (String eventKey : plugin.getConfigManager().getEventsConfig().getConfigurationSection("events").getKeys(false)) {
            if (!plugin.getConfigManager().getEventsConfig().getBoolean("events." + eventKey + ".enabled", true)) {
                continue;
            }
            
            String displayName = plugin.getConfigManager().getEventsConfig().getString("events." + eventKey + ".display-name", eventKey);
            String description = plugin.getConfigManager().getEventsConfig().getString("events." + eventKey + ".description", "");
            String command = plugin.getConfigManager().getEventsConfig().getString("events." + eventKey + ".command", eventKey);
            int duration = plugin.getConfigManager().getEventsConfig().getInt("events." + eventKey + ".duration", 10);
            boolean autoStart = plugin.getConfigManager().getEventsConfig().getBoolean("events." + eventKey + ".auto-start", true);
            List<String> startTimes = plugin.getConfigManager().getEventsConfig().getStringList("events." + eventKey + ".start-times");
            
            EventInfo eventInfo = new EventInfo(eventKey, displayName, description, command, duration, autoStart, startTimes);
            scheduledEvents.put(command, eventInfo);
        }
        
        plugin.getLogger().info("Loaded " + scheduledEvents.size() + " events from config");
    }
    
    public void reloadEvents() {
        loadEventsFromConfig();
    }
    
    public boolean startEvent(String eventCommand, Player starter) {
        EventInfo eventInfo = scheduledEvents.get(eventCommand);
        if (eventInfo == null) {
            if (starter != null) {
                MessageUtils.sendMessage(starter, "&cGeçersiz etkinlik komutu: " + eventCommand);
            }
            return false;
        }
        
        // Announce event start
        announceEventStart(eventInfo);
        
        // Show bossbar
        showEventBossbar(eventInfo);
        
        // Send Discord embed
        if (plugin.getConfigManager().isDiscordEnabled()) {
            String eventIcon = plugin.getConfigManager().getEventsConfig().getString("events." + eventInfo.getKey() + ".discord.icon", "🎪");
            String eventColor = plugin.getConfigManager().getEventsConfig().getString("events." + eventInfo.getKey() + ".discord.color", "#3498db");
            String imageUrl = plugin.getConfigManager().getEventsConfig().getString("events." + eventInfo.getKey() + ".discord.image-url", "");
            
            if (plugin.getConfigManager().useDiscordWebhook() && plugin.getDiscordWebhook() != null) {
                plugin.getDiscordWebhook().sendEventStartEmbed(
                    eventInfo.getDisplayName(),
                    eventInfo.getDescription(),
                    eventIcon,
                    eventColor,
                    imageUrl,
                    eventInfo.getDuration()
                );
            }
        }
        
        // Schedule event end
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            announceEventEnd(eventInfo);
            hideBossbar();
            
            // Send Discord end embed
            if (plugin.getConfigManager().isDiscordEnabled()) {
                String eventIcon = plugin.getConfigManager().getEventsConfig().getString("events." + eventInfo.getKey() + ".discord.icon", "🏁");
                String eventColor = plugin.getConfigManager().getEventsConfig().getString("events." + eventInfo.getKey() + ".discord.color", "#e74c3c");
                
                if (plugin.getConfigManager().useDiscordWebhook() && plugin.getDiscordWebhook() != null) {
                    plugin.getDiscordWebhook().sendEventEndEmbed(
                        eventInfo.getDisplayName(),
                        eventIcon,
                        eventColor
                    );
                }
            }
        }, eventInfo.getDuration() * 60 * 20L);
        
        return true;
    }
    
    public void scheduleEventNotifications(String eventCommand, long eventStartTime) {
        EventInfo eventInfo = scheduledEvents.get(eventCommand);
        if (eventInfo == null || !plugin.getConfigManager().areNotificationsEnabled()) {
            return;
        }
        
        List<Integer> notificationTimes = plugin.getConfigManager().getNotificationTimes();
        
        for (int minutesBefore : notificationTimes) {
            long notificationTime = eventStartTime - (minutesBefore * 60 * 1000L);
            long delay = notificationTime - System.currentTimeMillis();
            
            if (delay > 0) {
                BukkitTask task = Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    sendEventNotification(eventInfo, minutesBefore);
                }, delay / 50L); // Convert to ticks
                
                notificationTasks.put(eventCommand + "_" + minutesBefore, task);
            }
        }
    }
    
    private void sendEventNotification(EventInfo eventInfo, int minutesBefore) {
        String timeText = minutesBefore >= 60 ? 
            (minutesBefore / 60) + " saat" : 
            minutesBefore + " dakika";
        
        // Chat notification
        if (plugin.getConfigManager().isChatNotificationEnabled()) {
            MessageUtils.broadcast("");
            MessageUtils.broadcast("&6ETKİNLİK HATIRLATMASI!");
            MessageUtils.broadcast("&e" + eventInfo.getDisplayName() + " &f" + timeText + " &7içinde başlayacak!");
            MessageUtils.broadcast("&7" + eventInfo.getDescription());
            MessageUtils.broadcast("");
        }
        
        // Title notification
        if (plugin.getConfigManager().isTitleNotificationEnabled()) {
            String title = MessageUtils.colorize("&6ETKİNLİK YAKLAŞIYOR!");
            String subtitle = MessageUtils.colorize("&e" + eventInfo.getDisplayName() + " &f" + timeText + " &7içinde");
            
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.sendTitle(
                    title,
                    subtitle,
                    plugin.getConfigManager().getTitleFadeIn(),
                    plugin.getConfigManager().getTitleStay(),
                    plugin.getConfigManager().getTitleFadeOut()
                );
            }
        }
        
        // Bossbar notification
        if (plugin.getConfigManager().isBossbarNotificationEnabled()) {
            showNotificationBossbar(eventInfo, timeText);
        }
        
        // Discord notification
        if (plugin.getConfigManager().isDiscordNotificationEnabled() && plugin.getDiscordWebhook() != null) {
            String eventIcon = plugin.getConfigManager().getEventsConfig().getString("events." + eventInfo.getKey() + ".discord.icon", "⏰");
            String eventColor = plugin.getConfigManager().getEventsConfig().getString("events." + eventInfo.getKey() + ".discord.color", "#f39c12");
            
            plugin.getDiscordWebhook().sendEventNotificationEmbed(
                eventInfo.getDisplayName(),
                eventInfo.getDescription(),
                eventIcon,
                eventColor,
                minutesBefore
            );
        }
        
        // Play sound
        if (plugin.getConfigManager().areSoundsEnabled()) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                MessageUtils.playSound(player, "BLOCK_NOTE_BLOCK_PLING");
            }
        }
    }
    
    private void announceEventStart(EventInfo eventInfo) {
        String message = MessageUtils.colorize("&6ETKİNLİK BAŞLADI!");
        String subtitle = MessageUtils.colorize("&e" + eventInfo.getDisplayName());
        
        for (Player player : Bukkit.getOnlinePlayers()) {
            // Send title
            if (plugin.getConfigManager().areTitlesEnabled()) {
                player.sendTitle(
                    message,
                    subtitle,
                    plugin.getConfigManager().getTitleFadeIn(),
                    plugin.getConfigManager().getTitleStay(),
                    plugin.getConfigManager().getTitleFadeOut()
                );
            }
            
            // Send chat message
            MessageUtils.sendMessage(player, "");
            MessageUtils.sendMessage(player, "&6&m                                                              ");
            MessageUtils.sendMessage(player, "&6                    ETKİNLİK BAŞLADI!");
            MessageUtils.sendMessage(player, "");
            MessageUtils.sendMessage(player, "&e  Etkinlik: &f" + eventInfo.getDisplayName());
            MessageUtils.sendMessage(player, "&e  Açıklama: &7" + eventInfo.getDescription());
            MessageUtils.sendMessage(player, "&e  Süre: &f" + eventInfo.getDuration() + " dakika");
            MessageUtils.sendMessage(player, "");
            MessageUtils.sendMessage(player, "&6&m                                                              ");
            MessageUtils.sendMessage(player, "");
            
            // Play sound
            if (plugin.getConfigManager().areSoundsEnabled()) {
                MessageUtils.playSound(player, plugin.getConfigManager().getEventStartSound());
            }
        }
    }
    
    private void announceEventEnd(EventInfo eventInfo) {
        String message = MessageUtils.colorize("&cETKİNLİK BİTTİ!");
        String subtitle = MessageUtils.colorize("&7" + eventInfo.getDisplayName() + " sona erdi");
        
        for (Player player : Bukkit.getOnlinePlayers()) {
            // Send title
            if (plugin.getConfigManager().areTitlesEnabled()) {
                player.sendTitle(
                    message,
                    subtitle,
                    plugin.getConfigManager().getTitleFadeIn(),
                    plugin.getConfigManager().getTitleStay(),
                    plugin.getConfigManager().getTitleFadeOut()
                );
            }
            
            // Send chat message
            MessageUtils.sendMessage(player, "&c" + eventInfo.getDisplayName() + " etkinliği sona erdi!");
            
            // Play sound
            if (plugin.getConfigManager().areSoundsEnabled()) {
                MessageUtils.playSound(player, plugin.getConfigManager().getEventEndSound());
            }
        }
    }
    
    private void showEventBossbar(EventInfo eventInfo) {
        if (!plugin.getConfigManager().isBossbarEnabled()) return;
        
        hideBossbar(); // Hide previous bossbar
        
        try {
            BarColor color = BarColor.valueOf(plugin.getConfigManager().getBossbarColor());
            BarStyle style = BarStyle.valueOf(plugin.getConfigManager().getBossbarStyle());
            
            currentBossBar = Bukkit.createBossBar(
                MessageUtils.colorize("&6" + eventInfo.getDisplayName() + " Etkinliği Başladı!"),
                color,
                style
            );
            
            // Add all online players
            for (Player player : Bukkit.getOnlinePlayers()) {
                currentBossBar.addPlayer(player);
            }
            
            currentBossBar.setVisible(true);
            
            // Schedule bossbar removal
            Bukkit.getScheduler().runTaskLater(plugin, this::hideBossbar, 
                plugin.getConfigManager().getBossbarDuration() * 20L);
                
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("Invalid bossbar color or style in config!");
        }
    }
    
    private void showNotificationBossbar(EventInfo eventInfo, String timeText) {
        if (!plugin.getConfigManager().isBossbarEnabled()) return;
        
        try {
            BarColor color = BarColor.YELLOW;
            BarStyle style = BarStyle.valueOf(plugin.getConfigManager().getBossbarStyle());
            
            BossBar notificationBar = Bukkit.createBossBar(
                MessageUtils.colorize("&e" + eventInfo.getDisplayName() + " " + timeText + " içinde başlayacak!"),
                color,
                style
            );
            
            // Add all online players
            for (Player player : Bukkit.getOnlinePlayers()) {
                notificationBar.addPlayer(player);
            }
            
            notificationBar.setVisible(true);
            
            // Remove after 5 seconds
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                notificationBar.removeAll();
                notificationBar.setVisible(false);
            }, 100L);
                
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("Invalid bossbar style in config!");
        }
    }
    
    private void hideBossbar() {
        if (currentBossBar != null) {
            currentBossBar.removeAll();
            currentBossBar.setVisible(false);
            currentBossBar = null;
        }
    }
    
    public void addPlayerToBossbar(Player player) {
        if (currentBossBar != null && currentBossBar.isVisible()) {
            currentBossBar.addPlayer(player);
        }
    }
    
    public Set<String> getEventCommands() {
        return scheduledEvents.keySet();
    }
    
    public EventInfo getEventInfo(String command) {
        return scheduledEvents.get(command);
    }
    
    public Collection<EventInfo> getAllEvents() {
        return scheduledEvents.values();
    }
    
    public void cancelAllNotifications() {
        for (BukkitTask task : notificationTasks.values()) {
            if (task != null && !task.isCancelled()) {
                task.cancel();
            }
        }
        notificationTasks.clear();
    }
    
    // Missing methods for compatibility
    public Set<String> getEventTypes() {
        return scheduledEvents.keySet();
    }
    
    public boolean hasActiveEvent(String eventType) {
        // Since this is an announcement system, events don't stay "active"
        // Return false as events are just announcements
        return false;
    }
    
    public List<String> getActiveEvents() {
        // Return empty list as this is an announcement system
        return new ArrayList<>();
    }
    
    public void stopAllEvents() {
        // Cancel all notifications and hide bossbar
        cancelAllNotifications();
        hideBossbar();
    }
    
    // Inner class for event information
    public static class EventInfo {
        private final String key;
        private final String displayName;
        private final String description;
        private final String command;
        private final int duration;
        private final boolean autoStart;
        private final List<String> startTimes;
        
        public EventInfo(String key, String displayName, String description, String command, 
                        int duration, boolean autoStart, List<String> startTimes) {
            this.key = key;
            this.displayName = displayName;
            this.description = description;
            this.command = command;
            this.duration = duration;
            this.autoStart = autoStart;
            this.startTimes = startTimes != null ? startTimes : new ArrayList<>();
        }
        
        // Getters
        public String getKey() { return key; }
        public String getDisplayName() { return displayName; }
        public String getDescription() { return description; }
        public String getCommand() { return command; }
        public int getDuration() { return duration; }
        public boolean isAutoStart() { return autoStart; }
        public List<String> getStartTimes() { return startTimes; }
    }
}