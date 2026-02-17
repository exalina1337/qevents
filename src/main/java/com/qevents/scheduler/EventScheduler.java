package com.qevents.scheduler;

import com.qevents.QEvents;
import com.qevents.events.EventManager;
import com.qevents.utils.MessageUtils;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class EventScheduler {
    
    private final QEvents plugin;
    private BukkitTask schedulerTask;
    private final Random random;
    private long lastEventTime;
    private final Set<String> triggeredEvents;
    private String lastCheckedMinute;
    
    public EventScheduler(QEvents plugin) {
        this.plugin = plugin;
        this.random = new Random();
        this.lastEventTime = System.currentTimeMillis();
        this.triggeredEvents = new HashSet<>();
        this.lastCheckedMinute = "";
    }
    
    public void startScheduler() {
        if (!plugin.getConfigManager().areAutoEventsEnabled()) {
            plugin.getLogger().info("Auto events are disabled in config");
            return;
        }
        
        stopScheduler(); // Stop existing scheduler if running
        
        // Reset last checked minute on restart
        lastCheckedMinute = "";
        
        // Start scheduled events checker (runs every minute)
        if (plugin.getConfigManager().getConfig().getBoolean("auto-events.scheduled", true)) {
            schedulerTask = new BukkitRunnable() {
                @Override
                public void run() {
                    checkScheduledEvents();
                }
            }.runTaskTimer(plugin, 20L, 1200L); // Check every minute (1200 ticks = 60 seconds)
            
            plugin.getLogger().info("Scheduled event checker started - checking every minute");
        }
    }
    
    public void stopScheduler() {
        if (schedulerTask != null && !schedulerTask.isCancelled()) {
            schedulerTask.cancel();
            schedulerTask = null;
            plugin.getLogger().info("Scheduled event checker stopped");
        }
    }
    
    private void checkScheduledEvents() {
        // Get timezone from config
        String timezoneStr = plugin.getConfigManager().getConfig().getString("auto-events.timezone", "Europe/Istanbul");
        ZoneId timezone;
        
        try {
            timezone = ZoneId.of(timezoneStr);
        } catch (Exception e) {
            plugin.getLogger().warning("Invalid timezone in config: " + timezoneStr + ", using system default");
            timezone = ZoneId.systemDefault();
        }
        
        // Get current time in configured timezone
        LocalTime now = ZonedDateTime.now(timezone).toLocalTime();
        String currentTime = now.format(DateTimeFormatter.ofPattern("HH:mm"));
        
        // Debug mode
        boolean debugMode = plugin.getConfigManager().getConfig().getBoolean("settings.debug-mode", false);
        
        if (debugMode) {
            plugin.getLogger().info("[Scheduler] Checking events at " + currentTime);
        }
        
        // Prevent duplicate triggers in the same minute
        if (currentTime.equals(lastCheckedMinute)) {
            if (debugMode) {
                plugin.getLogger().info("[Scheduler] Already checked this minute, skipping");
            }
            return;
        }
        lastCheckedMinute = currentTime;
        
        // Clear triggered events from previous minute
        triggeredEvents.clear();
        
        // Check minimum players
        int minPlayers = plugin.getConfigManager().getConfig().getInt("auto-events.min-players", 1);
        if (Bukkit.getOnlinePlayers().size() < minPlayers) {
            if (debugMode) {
                plugin.getLogger().info("[Scheduler] Not enough players online (" + Bukkit.getOnlinePlayers().size() + "/" + minPlayers + ")");
            }
            return;
        }
        
        // Check all events for matching times
        int checkedEvents = 0;
        for (EventManager.EventInfo eventInfo : plugin.getEventManager().getAllEvents()) {
            if (!eventInfo.isAutoStart()) {
                continue;
            }
            
            checkedEvents++;
            
            if (debugMode) {
                plugin.getLogger().info("[Scheduler] Checking event: " + eventInfo.getDisplayName() + " with times: " + String.join(", ", eventInfo.getStartTimes()));
            }
            
            // Check if current time matches any start time
            for (String startTime : eventInfo.getStartTimes()) {
                if (debugMode) {
                    plugin.getLogger().info("[Scheduler] Comparing " + currentTime + " with " + startTime);
                }
                
                if (startTime.equals(currentTime)) {
                    String eventKey = eventInfo.getCommand() + "_" + currentTime;
                    
                    // Prevent duplicate triggers
                    if (triggeredEvents.contains(eventKey)) {
                        if (debugMode) {
                            plugin.getLogger().info("[Scheduler] Event already triggered this minute, skipping");
                        }
                        continue;
                    }
                    
                    triggeredEvents.add(eventKey);
                    
                    // Start event
                    plugin.getLogger().info("[Scheduler] Starting scheduled event: " + eventInfo.getDisplayName() + " at " + currentTime);
                    startScheduledEvent(eventInfo.getCommand());
                    break;
                }
            }
        }
        
        if (debugMode && checkedEvents > 0) {
            plugin.getLogger().info("[Scheduler] Checked " + checkedEvents + " events, no matches found");
        }
    }
    
    private void startScheduledEvent(String eventCommand) {
        // Announce upcoming event
        announceUpcomingEvent(eventCommand);
        
        // Schedule notifications before event starts
        long eventStartTime = System.currentTimeMillis() + 3000; // 3 seconds from now
        plugin.getEventManager().scheduleEventNotifications(eventCommand, eventStartTime);
        
        // Start event after delay
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            boolean started = plugin.getEventManager().startEvent(eventCommand, null);
            if (started) {
                lastEventTime = System.currentTimeMillis();
                plugin.getLogger().info("Started scheduled event: " + eventCommand);
            } else {
                plugin.getLogger().warning("Failed to start scheduled event: " + eventCommand);
            }
        }, 60L); // 3 second delay
    }
    
    private void announceUpcomingEvent(String eventCommand) {
        EventManager.EventInfo eventInfo = plugin.getEventManager().getEventInfo(eventCommand);
        if (eventInfo == null) {
            return;
        }
        
        String eventName = eventInfo.getDisplayName();
        
        // Broadcast announcement
        MessageUtils.broadcast("");
        MessageUtils.broadcast("&6YAKLAŞAN ETKİNLİK!");
        MessageUtils.broadcast("&e" + eventName + " &73 saniye içinde başlayacak!");
        MessageUtils.broadcast("&7" + eventInfo.getDescription());
        MessageUtils.broadcast("");
        
        // Send Discord notification
        if (plugin.getConfigManager().isDiscordEnabled() && plugin.getDiscordWebhook() != null) {
            String eventIcon = plugin.getConfigManager().getEventsConfig().getString("events." + eventInfo.getKey() + ".discord.icon", "⚡");
            String eventColor = plugin.getConfigManager().getEventsConfig().getString("events." + eventInfo.getKey() + ".discord.color", "#f39c12");
            
            plugin.getDiscordWebhook().sendEventUpcomingEmbed(
                eventName,
                eventInfo.getDescription(),
                eventIcon,
                eventColor,
                3  // 3 seconds until start
            );
        }
        
        // Play sound to all players
        if (plugin.getConfigManager().areSoundsEnabled()) {
            Bukkit.getOnlinePlayers().forEach(player -> {
                MessageUtils.playSound(player, "BLOCK_NOTE_BLOCK_PLING");
            });
        }
    }
    
    public void forceNextEvent() {
        // Get a random event and start it immediately
        List<EventManager.EventInfo> allEvents = new ArrayList<>(plugin.getEventManager().getAllEvents());
        
        if (allEvents.isEmpty()) {
            plugin.getLogger().warning("No events available to force start");
            return;
        }
        
        EventManager.EventInfo randomEvent = allEvents.get(random.nextInt(allEvents.size()));
        plugin.getLogger().info("Force starting event: " + randomEvent.getDisplayName());
        startScheduledEvent(randomEvent.getCommand());
    }
    
    public long getTimeUntilNextEvent() {
        if (schedulerTask == null) return -1;
        
        // Get timezone from config
        String timezoneStr = plugin.getConfigManager().getConfig().getString("auto-events.timezone", "Europe/Istanbul");
        ZoneId timezone;
        
        try {
            timezone = ZoneId.of(timezoneStr);
        } catch (Exception e) {
            timezone = ZoneId.systemDefault();
        }
        
        // Find the next scheduled event time
        LocalTime now = ZonedDateTime.now(timezone).toLocalTime();
        LocalTime nextEventTime = null;
        
        for (EventManager.EventInfo eventInfo : plugin.getEventManager().getAllEvents()) {
            if (!eventInfo.isAutoStart()) {
                continue;
            }
            
            for (String startTime : eventInfo.getStartTimes()) {
                try {
                    LocalTime eventTime = LocalTime.parse(startTime, DateTimeFormatter.ofPattern("HH:mm"));
                    
                    // If event time is in the future today
                    if (eventTime.isAfter(now)) {
                        if (nextEventTime == null || eventTime.isBefore(nextEventTime)) {
                            nextEventTime = eventTime;
                        }
                    }
                } catch (Exception e) {
                    // Invalid time format, skip
                }
            }
        }
        
        if (nextEventTime == null) {
            // No events today, check tomorrow's first event
            LocalTime earliestTime = null;
            for (EventManager.EventInfo eventInfo : plugin.getEventManager().getAllEvents()) {
                if (!eventInfo.isAutoStart()) continue;
                
                for (String startTime : eventInfo.getStartTimes()) {
                    try {
                        LocalTime eventTime = LocalTime.parse(startTime, DateTimeFormatter.ofPattern("HH:mm"));
                        if (earliestTime == null || eventTime.isBefore(earliestTime)) {
                            earliestTime = eventTime;
                        }
                    } catch (Exception e) {
                        // Invalid time format, skip
                    }
                }
            }
            
            if (earliestTime != null) {
                // Calculate time until tomorrow's event
                long secondsUntilMidnight = 86400 - (now.toSecondOfDay());
                long secondsFromMidnight = earliestTime.toSecondOfDay();
                return secondsUntilMidnight + secondsFromMidnight;
            }
            
            return -1;
        }
        
        // Calculate seconds until next event
        return nextEventTime.toSecondOfDay() - now.toSecondOfDay();
    }
    
    public boolean isSchedulerRunning() {
        return schedulerTask != null && !schedulerTask.isCancelled();
    }
}