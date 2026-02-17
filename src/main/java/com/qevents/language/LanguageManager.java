package com.qevents.language;

import com.qevents.QEvents;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class LanguageManager {
    
    private final QEvents plugin;
    private final Map<String, FileConfiguration> languages;
    private String currentLanguage;
    
    public LanguageManager(QEvents plugin) {
        this.plugin = plugin;
        this.languages = new HashMap<>();
        this.currentLanguage = "tr"; // Default Turkish
        
        loadLanguages();
    }
    
    private void loadLanguages() {
        // Load Turkish (default)
        loadLanguage("tr");
        
        // Load English
        loadLanguage("en");
        
        // Set current language from config (with null check)
        if (plugin.getConfigManager() != null && plugin.getConfigManager().getConfig() != null) {
            this.currentLanguage = plugin.getConfigManager().getConfig().getString("settings.language", "tr");
        } else {
            this.currentLanguage = "tr"; // Fallback to Turkish
        }
        
        plugin.getLogger().info("Loaded languages: " + languages.keySet());
        plugin.getLogger().info("Current language: " + currentLanguage);
    }
    
    private void loadLanguage(String lang) {
        File langFile = new File(plugin.getDataFolder(), "languages/" + lang + ".yml");
        
        if (!langFile.exists()) {
            // Create language file with defaults
            createDefaultLanguageFile(lang);
        }
        
        FileConfiguration langConfig = YamlConfiguration.loadConfiguration(langFile);
        languages.put(lang, langConfig);
    }
    
    private void createDefaultLanguageFile(String lang) {
        File langDir = new File(plugin.getDataFolder(), "languages");
        if (!langDir.exists()) {
            langDir.mkdirs();
        }
        
        File langFile = new File(langDir, lang + ".yml");
        
        try {
            langFile.createNewFile();
            FileConfiguration config = YamlConfiguration.loadConfiguration(langFile);
            
            if (lang.equals("tr")) {
                setTurkishMessages(config);
            } else if (lang.equals("en")) {
                setEnglishMessages(config);
            }
            
            config.save(langFile);
            plugin.getLogger().info("Created default language file: " + lang + ".yml");
            
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to create language file: " + lang + ".yml");
            e.printStackTrace();
        }
    }
    
    private void setTurkishMessages(FileConfiguration config) {
        // Event Messages
        config.set("event.started", "&6{event} etkinliği başladı!");
        config.set("event.ended", "&c{event} etkinliği sona erdi!");
        config.set("event.upcoming", "&6YAKLAŞAN ETKİNLİK!");
        config.set("event.notification", "&6ETKİNLİK HATIRLATMASI!");
        config.set("event.time-remaining", "&e{event} &f{time} &7içinde başlayacak!");
        
        // Actionbar Messages
        config.set("actionbar.event-starting", "&6{event} başlıyor! &e{time} kaldı");
        config.set("actionbar.event-active", "&a{event} aktif! &7Süre: {duration}dk");
        config.set("actionbar.next-event", "&7Sonraki etkinlik: &e{event} &8({time})");
        
        // Title Messages
        config.set("title.event-started.title", "&6ETKİNLİK BAŞLADI!");
        config.set("title.event-started.subtitle", "&e{event}");
        config.set("title.event-ended.title", "&cETKİNLİK BİTTİ!");
        config.set("title.event-ended.subtitle", "&7{event} sona erdi");
        config.set("title.event-upcoming.title", "&6ETKİNLİK YAKLAŞIYOR!");
        config.set("title.event-upcoming.subtitle", "&e{event} &f{time} &7içinde");
        
        // Command Messages
        config.set("command.no-permission", "&cYetkiniz yok!");
        config.set("command.event-started", "&a{event} etkinliği başlatıldı!");
        config.set("command.event-failed", "&cEtkinlik başlatılamadı!");
        config.set("command.invalid-event", "&cGeçersiz etkinlik komutu: {command}");
        config.set("command.scheduler-disabled", "&cOtomatik etkinlik sistemi kapalı!");
        config.set("command.force-success", "&aSonraki etkinlik zorla başlatılıyor...");
        config.set("command.reload-success", "&aQEvents başarıyla yeniden yüklendi!");
        config.set("command.reload-failed", "&cYeniden yükleme sırasında hata oluştu!");
        
        // Time Units
        config.set("time.seconds", "saniye");
        config.set("time.minutes", "dakika");
        config.set("time.hours", "saat");
        config.set("time.days", "gün");
    }
    
    private void setEnglishMessages(FileConfiguration config) {
        // Event Messages
        config.set("event.started", "&6{event} event has started!");
        config.set("event.ended", "&c{event} event has ended!");
        config.set("event.upcoming", "&6UPCOMING EVENT!");
        config.set("event.notification", "&6EVENT REMINDER!");
        config.set("event.time-remaining", "&e{event} &7will start in &f{time}&7!");
        
        // Actionbar Messages
        config.set("actionbar.event-starting", "&6{event} starting! &e{time} left");
        config.set("actionbar.event-active", "&a{event} active! &7Duration: {duration}min");
        config.set("actionbar.next-event", "&7Next event: &e{event} &8({time})");
        
        // Title Messages
        config.set("title.event-started.title", "&6EVENT STARTED!");
        config.set("title.event-started.subtitle", "&e{event}");
        config.set("title.event-ended.title", "&cEVENT ENDED!");
        config.set("title.event-ended.subtitle", "&7{event} has ended");
        config.set("title.event-upcoming.title", "&6EVENT APPROACHING!");
        config.set("title.event-upcoming.subtitle", "&e{event} &7in &f{time}");
        
        // Command Messages
        config.set("command.no-permission", "&cYou don't have permission!");
        config.set("command.event-started", "&a{event} event started!");
        config.set("command.event-failed", "&cFailed to start event!");
        config.set("command.invalid-event", "&cInvalid event command: {command}");
        config.set("command.scheduler-disabled", "&cAuto event scheduler is disabled!");
        config.set("command.force-success", "&aForcing next event...");
        config.set("command.reload-success", "&aQEvents reloaded successfully!");
        config.set("command.reload-failed", "&cError occurred while reloading!");
        
        // Time Units
        config.set("time.seconds", "seconds");
        config.set("time.minutes", "minutes");
        config.set("time.hours", "hours");
        config.set("time.days", "days");
    }
    
    public String getMessage(String key, String... placeholders) {
        FileConfiguration langConfig = languages.get(currentLanguage);
        
        if (langConfig == null) {
            // Fallback to Turkish if current language not found
            langConfig = languages.get("tr");
        }
        
        String message = langConfig.getString(key, "§cMissing message: " + key);
        
        // Replace placeholders
        for (int i = 0; i < placeholders.length; i += 2) {
            if (i + 1 < placeholders.length) {
                message = message.replace("{" + placeholders[i] + "}", placeholders[i + 1]);
            }
        }
        
        return message;
    }
    
    public String getCurrentLanguage() {
        return currentLanguage;
    }
    
    public void setLanguage(String language) {
        if (languages.containsKey(language)) {
            this.currentLanguage = language;
            plugin.getConfigManager().getConfig().set("settings.language", language);
            plugin.getConfigManager().saveConfig();
            plugin.getLogger().info("Language changed to: " + language);
        } else {
            plugin.getLogger().warning("Language not found: " + language);
        }
    }
    
    public void reloadLanguages() {
        languages.clear();
        loadLanguages();
    }
}