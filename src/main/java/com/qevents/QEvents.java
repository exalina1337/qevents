package com.qevents;

import com.qevents.commands.EventCommand;
import com.qevents.commands.QEventsCommand;
import com.qevents.config.ConfigManager;
import com.qevents.discord.DiscordWebhook;
import com.qevents.events.EventManager;
import com.qevents.language.LanguageManager;
import com.qevents.listeners.PlayerListener;
import com.qevents.scheduler.EventScheduler;
import com.qevents.utils.ActionBarManager;
import com.qevents.utils.MessageUtils;
import org.bukkit.plugin.java.JavaPlugin;

public class QEvents extends JavaPlugin {
    
    private static QEvents instance;
    private ConfigManager configManager;
    private LanguageManager languageManager;
    private EventManager eventManager;
    private EventScheduler eventScheduler;
    private ActionBarManager actionBarManager;
    private DiscordWebhook discordWebhook;
    
    @Override
    public void onEnable() {
        instance = this;
        
        // Initialize config manager FIRST
        this.configManager = new ConfigManager(this);
        configManager.loadConfigs();
        
        // Then initialize other managers
        this.languageManager = new LanguageManager(this);
        this.actionBarManager = new ActionBarManager(this);
        this.eventManager = new EventManager(this);
        this.eventScheduler = new EventScheduler(this);
        
        // Initialize Discord integration
        if (configManager.isDiscordEnabled()) {
            getLogger().info("Discord enabled in config, initializing webhook...");
            this.discordWebhook = new DiscordWebhook(this);
            if (discordWebhook.isConfigured()) {
                getLogger().info("Discord webhook configured, sending startup message...");
                discordWebhook.sendStartupMessage();
                getLogger().info("Discord webhook integration enabled!");
            } else {
                getLogger().warning("Discord webhook URL not configured!");
                getLogger().warning("Please set a valid webhook URL in config.yml");
            }
        } else {
            getLogger().info("Discord integration is disabled in config.yml");
        }
        
        // Register commands
        getCommand("qevents").setExecutor(new QEventsCommand(this));
        getCommand("qevent").setExecutor(new EventCommand(this));
        
        // Register listeners
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
        
        // Start scheduler
        eventScheduler.startScheduler();
        
        // Register PlaceholderAPI if available
        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            getLogger().info("PlaceholderAPI found! Registering placeholders...");
            // TODO: Register placeholders
        }
        
        getLogger().info("QEvents has been enabled!");
        MessageUtils.log("&aQEvents v" + getDescription().getVersion() + " enabled!");
    }
    
    @Override
    public void onDisable() {
        // Stop all running events
        if (eventManager != null) {
            eventManager.stopAllEvents();
        }
        
        // Stop scheduler
        if (eventScheduler != null) {
            eventScheduler.stopScheduler();
        }
        
        // Cancel all actionbars
        if (actionBarManager != null) {
            actionBarManager.cancelAllActionBars();
        }
        
        // Shutdown Discord webhook
        if (discordWebhook != null) {
            discordWebhook.sendShutdownMessage();
        }
        
        getLogger().info("QEvents has been disabled!");
    }
    
    public static QEvents getInstance() {
        return instance;
    }
    
    public ConfigManager getConfigManager() {
        return configManager;
    }
    
    public LanguageManager getLanguageManager() {
        return languageManager;
    }
    
    public EventManager getEventManager() {
        return eventManager;
    }
    
    public EventScheduler getEventScheduler() {
        return eventScheduler;
    }
    
    public ActionBarManager getActionBarManager() {
        return actionBarManager;
    }
    
    public DiscordWebhook getDiscordWebhook() {
        return discordWebhook;
    }
}