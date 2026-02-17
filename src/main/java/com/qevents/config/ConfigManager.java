package com.qevents.config;

import com.qevents.QEvents;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class ConfigManager {
    
    private final QEvents plugin;
    private FileConfiguration config;
    private FileConfiguration eventsConfig;
    private FileConfiguration messagesConfig;
    
    public ConfigManager(QEvents plugin) {
        this.plugin = plugin;
    }
    
    public void loadConfigs() {
        // Load main config
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        this.config = plugin.getConfig();
        
        // Load events config
        loadEventsConfig();
        
        // Load messages config
        loadMessagesConfig();
        
        // Set default values if not exist
        setDefaults();
    }
    
    private void loadEventsConfig() {
        File eventsFile = new File(plugin.getDataFolder(), "events.yml");
        if (!eventsFile.exists()) {
            try {
                // Ensure data folder exists
                if (!plugin.getDataFolder().exists()) {
                    plugin.getDataFolder().mkdirs();
                }
                
                // Try to save resource from JAR
                plugin.saveResource("events.yml", false);
                plugin.getLogger().info("events.yml created successfully from JAR!");
            } catch (IllegalArgumentException e) {
                plugin.getLogger().severe("events.yml not found in JAR resources!");
                plugin.getLogger().severe("Error: " + e.getMessage());
                e.printStackTrace();
            } catch (Exception e) {
                plugin.getLogger().severe("Failed to create events.yml: " + e.getMessage());
                e.printStackTrace();
            }
        }
        
        // Load the config file
        if (eventsFile.exists()) {
            this.eventsConfig = YamlConfiguration.loadConfiguration(eventsFile);
            plugin.getLogger().info("events.yml loaded successfully!");
        } else {
            plugin.getLogger().severe("events.yml file does not exist and could not be created!");
            this.eventsConfig = new YamlConfiguration();
        }
    }
    
    private void loadMessagesConfig() {
        File messagesFile = new File(plugin.getDataFolder(), "messages.yml");
        if (!messagesFile.exists()) {
            try {
                // Ensure data folder exists
                if (!plugin.getDataFolder().exists()) {
                    plugin.getDataFolder().mkdirs();
                }
                
                // Try to save resource from JAR
                plugin.saveResource("messages.yml", false);
                plugin.getLogger().info("messages.yml created successfully from JAR!");
            } catch (IllegalArgumentException e) {
                plugin.getLogger().severe("messages.yml not found in JAR resources!");
                plugin.getLogger().severe("Error: " + e.getMessage());
                e.printStackTrace();
            } catch (Exception e) {
                plugin.getLogger().severe("Failed to create messages.yml: " + e.getMessage());
                e.printStackTrace();
            }
        }
        
        // Load the config file
        if (messagesFile.exists()) {
            this.messagesConfig = YamlConfiguration.loadConfiguration(messagesFile);
            plugin.getLogger().info("messages.yml loaded successfully!");
        } else {
            plugin.getLogger().severe("messages.yml file does not exist and could not be created!");
            this.messagesConfig = new YamlConfiguration();
        }
    }
    
    private void setDefaults() {
        // Discord settings
        if (!config.contains("discord.enabled")) {
            config.set("discord.enabled", true);
            config.set("discord.use-webhook", true);
            
            // Multiple webhooks
            config.set("discord.webhooks.announcements", "YOUR_ANNOUNCEMENT_WEBHOOK_URL_HERE");
            config.set("discord.webhooks.notifications", "");
            config.set("discord.webhooks.status", "");
            config.set("discord.webhooks.system", "");
            
            // Fallback single webhook
            config.set("discord.webhook-url", "YOUR_WEBHOOK_URL_HERE");
            config.set("discord.token", "YOUR_BOT_TOKEN_HERE");
            config.set("discord.channel-id", "YOUR_CHANNEL_ID_HERE");
            config.set("discord.send-announcements", true);
            config.set("discord.server-name", "Minecraft Server");
            
            // Embed types
            config.set("discord.embed-types.event-started", true);
            config.set("discord.embed-types.event-ended", true);
            config.set("discord.embed-types.event-upcoming", true);
            config.set("discord.embed-types.event-notifications", true);
            config.set("discord.embed-types.system-messages", true);
            
            // Embed settings
            config.set("discord.embed.enabled", true);
            config.set("discord.embed.color", "#3498db");
            config.set("discord.embed.logo-url", "https://i.imgur.com/your-logo.png");
            config.set("discord.embed.footer-text", "QEvents - Minecraft Event System");
            config.set("discord.embed.thumbnail", true);
        }
        
        // Bossbar settings
        if (!config.contains("bossbar.enabled")) {
            config.set("bossbar.enabled", true);
            config.set("bossbar.color", "BLUE");
            config.set("bossbar.style", "SOLID");
            config.set("bossbar.duration", 10);
        }
        
        // Title settings
        if (!config.contains("titles.enabled")) {
            config.set("titles.enabled", true);
            config.set("titles.fade-in", 10);
            config.set("titles.stay", 40);
            config.set("titles.fade-out", 10);
        }
        
        // Sound settings
        if (!config.contains("sounds.enabled")) {
            config.set("sounds.enabled", true);
            config.set("sounds.event-start", "ENTITY_ENDER_DRAGON_GROWL");
            config.set("sounds.event-end", "ENTITY_EXPERIENCE_ORB_PICKUP");
            config.set("sounds.event-join", "ENTITY_PLAYER_LEVELUP");
        }
        
        // Auto events
        if (!config.contains("auto-events.enabled")) {
            config.set("auto-events.enabled", true);
            config.set("auto-events.interval", 30); // minutes
            config.set("auto-events.random-selection", true);
            config.set("auto-events.min-players", 3);
            config.set("auto-events.cooldown", 5);
            
            // Notification timings
            config.set("auto-events.notifications.enabled", true);
            config.set("auto-events.notifications.times", Arrays.asList(30, 15, 5, 1)); // minutes before event
            config.set("auto-events.notifications.chat", true);
            config.set("auto-events.notifications.title", true);
            config.set("auto-events.notifications.bossbar", true);
            config.set("auto-events.notifications.actionbar", true);
            config.set("auto-events.notifications.discord", true);
        }
        
        // Language settings
        if (!config.contains("settings.language")) {
            config.set("settings.language", "tr");
            config.set("settings.auto-detect-language", false);
        }
        
        // ActionBar settings
        if (!config.contains("actionbar.enabled")) {
            config.set("actionbar.enabled", true);
            config.set("actionbar.duration", 10); // seconds
            config.set("actionbar.priority", "high"); // low, medium, high
        }
        
        saveConfig();
    }
    
    public void saveConfig() {
        try {
            config.save(new File(plugin.getDataFolder(), "config.yml"));
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save config.yml: " + e.getMessage());
        }
    }
    
    public void reloadConfigs() {
        plugin.reloadConfig();
        this.config = plugin.getConfig();
        loadEventsConfig();
        loadMessagesConfig();
    }
    
    // Discord getters
    public boolean isDiscordEnabled() {
        return config.getBoolean("discord.enabled", true);
    }
    
    public boolean useDiscordWebhook() {
        return config.getBoolean("discord.use-webhook", true);
    }
    
    public String getDiscordWebhookUrl() {
        return config.getString("discord.webhook-url", "");
    }
    
    // Multiple webhook URLs
    public String getDiscordWebhookUrl(String type) {
        String webhookUrl = config.getString("discord.webhooks." + type, "");
        
        // Check if it's a placeholder
        if (webhookUrl.equals("YOUR_ANNOUNCEMENT_WEBHOOK_URL_HERE") || 
            webhookUrl.equals("YOUR_WEBHOOK_URL_HERE")) {
            webhookUrl = "";
        }
        
        // If specific webhook not configured, fall back to announcements
        if (webhookUrl.isEmpty() && !type.equals("announcements")) {
            webhookUrl = config.getString("discord.webhooks.announcements", "");
            if (webhookUrl.equals("YOUR_ANNOUNCEMENT_WEBHOOK_URL_HERE")) {
                webhookUrl = "";
            }
        }
        
        // If announcements also empty, fall back to single webhook
        if (webhookUrl.isEmpty()) {
            webhookUrl = getDiscordWebhookUrl();
        }
        
        return webhookUrl;
    }
    
    // Embed type checks
    public boolean isEmbedTypeEnabled(String embedType) {
        return config.getBoolean("discord.embed-types." + embedType, true);
    }
    
    public boolean isEventStartedEmbedEnabled() {
        return isEmbedTypeEnabled("event-started");
    }
    
    public boolean isEventEndedEmbedEnabled() {
        return isEmbedTypeEnabled("event-ended");
    }
    
    public boolean isEventUpcomingEmbedEnabled() {
        return isEmbedTypeEnabled("event-upcoming");
    }
    
    public boolean isEventNotificationsEmbedEnabled() {
        return isEmbedTypeEnabled("event-notifications");
    }
    
    public boolean isSystemMessagesEmbedEnabled() {
        return isEmbedTypeEnabled("system-messages");
    }
    
    public String getDiscordToken() {
        return config.getString("discord.token", "");
    }
    
    public String getDiscordChannelId() {
        return config.getString("discord.channel-id", "");
    }
    
    public String getDiscordServerName() {
        return config.getString("discord.server-name", "Minecraft Server");
    }
    
    public boolean shouldSendDiscordAnnouncements() {
        return config.getBoolean("discord.send-announcements", true);
    }
    
    public boolean isDiscordEmbedEnabled() {
        return config.getBoolean("discord.embed.enabled", true);
    }
    
    public String getDiscordEmbedColor() {
        return config.getString("discord.embed.color", "#3498db");
    }
    
    public String getDiscordLogoUrl() {
        return config.getString("discord.embed.logo-url", "");
    }
    
    public String getDiscordFooterText() {
        return config.getString("discord.embed.footer-text", "QEvents - Minecraft Etkinlik Sistemi");
    }
    
    public boolean shouldShowDiscordThumbnail() {
        return config.getBoolean("discord.embed.thumbnail", true);
    }
    
    // Bossbar getters
    public boolean isBossbarEnabled() {
        return config.getBoolean("bossbar.enabled", true);
    }
    
    public String getBossbarColor() {
        return config.getString("bossbar.color", "BLUE");
    }
    
    public String getBossbarStyle() {
        return config.getString("bossbar.style", "SOLID");
    }
    
    public int getBossbarDuration() {
        return config.getInt("bossbar.duration", 10);
    }
    
    // Title getters
    public boolean areTitlesEnabled() {
        return config.getBoolean("titles.enabled", true);
    }
    
    public int getTitleFadeIn() {
        return config.getInt("titles.fade-in", 10);
    }
    
    public int getTitleStay() {
        return config.getInt("titles.stay", 40);
    }
    
    public int getTitleFadeOut() {
        return config.getInt("titles.fade-out", 10);
    }
    
    // Sound getters
    public boolean areSoundsEnabled() {
        return config.getBoolean("sounds.enabled", true);
    }
    
    public String getEventStartSound() {
        return config.getString("sounds.event-start", "ENTITY_ENDER_DRAGON_GROWL");
    }
    
    public String getEventEndSound() {
        return config.getString("sounds.event-end", "ENTITY_EXPERIENCE_ORB_PICKUP");
    }
    
    public String getEventJoinSound() {
        return config.getString("sounds.event-join", "ENTITY_PLAYER_LEVELUP");
    }
    
    // Auto events getters
    public boolean areAutoEventsEnabled() {
        return config.getBoolean("auto-events.enabled", true);
    }
    
    public int getAutoEventInterval() {
        return config.getInt("auto-events.interval", 30);
    }
    
    public boolean isRandomSelectionEnabled() {
        return config.getBoolean("auto-events.random-selection", true);
    }
    
    // Notification getters
    public boolean areNotificationsEnabled() {
        return config.getBoolean("auto-events.notifications.enabled", true);
    }
    
    public List<Integer> getNotificationTimes() {
        return config.getIntegerList("auto-events.notifications.times");
    }
    
    public boolean isChatNotificationEnabled() {
        return config.getBoolean("auto-events.notifications.chat", true);
    }
    
    public boolean isTitleNotificationEnabled() {
        return config.getBoolean("auto-events.notifications.title", true);
    }
    
    public boolean isBossbarNotificationEnabled() {
        return config.getBoolean("auto-events.notifications.bossbar", true);
    }
    
    public boolean isDiscordNotificationEnabled() {
        return config.getBoolean("auto-events.notifications.discord", true);
    }
    
    // Language getters
    public String getLanguage() {
        return config.getString("settings.language", "tr");
    }
    
    public boolean isAutoDetectLanguageEnabled() {
        return config.getBoolean("settings.auto-detect-language", false);
    }
    
    // ActionBar getters
    public boolean isActionBarEnabled() {
        return config.getBoolean("actionbar.enabled", true);
    }
    
    public int getActionBarDuration() {
        return config.getInt("actionbar.duration", 10);
    }
    
    public String getActionBarPriority() {
        return config.getString("actionbar.priority", "high");
    }
    
    public boolean isActionBarNotificationEnabled() {
        return config.getBoolean("auto-events.notifications.actionbar", true);
    }
    
    // Config getters
    public FileConfiguration getConfig() {
        return config;
    }
    
    public FileConfiguration getEventsConfig() {
        return eventsConfig;
    }
    
    public FileConfiguration getMessagesConfig() {
        return messagesConfig;
    }
}