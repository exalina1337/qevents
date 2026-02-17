package com.qevents.discord;

import com.qevents.QEvents;
import org.bukkit.Bukkit;

import java.awt.*;
import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;

public class DiscordWebhook {
    
    private final QEvents plugin;
    private final String webhookUrl;
    
    public DiscordWebhook(QEvents plugin) {
        this.plugin = plugin;
        this.webhookUrl = plugin.getConfigManager().getDiscordWebhookUrl();
        plugin.getLogger().info("DiscordWebhook initialized with URL: " + 
            (webhookUrl != null && !webhookUrl.isEmpty() ? "***configured***" : "NOT SET"));
    }
    
    public boolean isConfigured() {
        boolean configured = webhookUrl != null && !webhookUrl.isEmpty() && 
               !webhookUrl.equals("YOUR_WEBHOOK_URL_HERE");
        plugin.getLogger().info("Webhook isConfigured check: " + configured);
        return configured;
    }
    
    public void sendEventStartEmbed(String eventName, String description, String eventIcon, 
                                   String eventColor, String imageUrl, int durationMinutes) {
        if (!isConfigured() || !plugin.getConfigManager().shouldSendDiscordAnnouncements() ||
            !plugin.getConfigManager().isEventStartedEmbedEnabled()) {
            return;
        }
        
        String webhookUrl = plugin.getConfigManager().getDiscordWebhookUrl("announcements");
        if (webhookUrl.isEmpty() || webhookUrl.equals("YOUR_ANNOUNCEMENT_WEBHOOK_URL_HERE")) {
            return;
        }
        
        CompletableFuture.runAsync(() -> {
            try {
                String embedJson = createEventStartEmbed(eventName, description, eventIcon, 
                    eventColor, imageUrl, durationMinutes);
                sendWebhook(embedJson, webhookUrl);
                plugin.getLogger().info("Discord webhook sent: Event started - " + eventName);
            } catch (Exception e) {
                plugin.getLogger().warning("Failed to send Discord webhook: " + e.getMessage());
            }
        });
    }
    
    public void sendEventEndEmbed(String eventName, String eventIcon, String eventColor) {
        if (!isConfigured() || !plugin.getConfigManager().shouldSendDiscordAnnouncements() ||
            !plugin.getConfigManager().isEventEndedEmbedEnabled()) {
            return;
        }
        
        String webhookUrl = plugin.getConfigManager().getDiscordWebhookUrl("status");
        if (webhookUrl.isEmpty() || webhookUrl.equals("YOUR_ANNOUNCEMENT_WEBHOOK_URL_HERE")) {
            return;
        }
        
        CompletableFuture.runAsync(() -> {
            try {
                String embedJson = createEventEndEmbed(eventName, eventIcon, eventColor);
                sendWebhook(embedJson, webhookUrl);
                plugin.getLogger().info("Discord webhook sent: Event ended - " + eventName);
            } catch (Exception e) {
                plugin.getLogger().warning("Failed to send Discord webhook: " + e.getMessage());
            }
        });
    }
    
    public void sendEventUpcomingEmbed(String eventName, String description, String eventIcon, 
                                      String eventColor, int secondsUntilStart) {
        if (!isConfigured() || !plugin.getConfigManager().shouldSendDiscordAnnouncements() ||
            !plugin.getConfigManager().isEventUpcomingEmbedEnabled()) {
            return;
        }
        
        String webhookUrl = plugin.getConfigManager().getDiscordWebhookUrl("notifications");
        if (webhookUrl.isEmpty() || webhookUrl.equals("YOUR_ANNOUNCEMENT_WEBHOOK_URL_HERE")) {
            return;
        }
        
        CompletableFuture.runAsync(() -> {
            try {
                String embedJson = createEventUpcomingEmbed(eventName, description, eventIcon, 
                    eventColor, secondsUntilStart);
                sendWebhook(embedJson, webhookUrl);
                plugin.getLogger().info("Discord webhook sent: Event upcoming - " + eventName);
            } catch (Exception e) {
                plugin.getLogger().warning("Failed to send Discord webhook: " + e.getMessage());
            }
        });
    }
    
    public void sendEventNotificationEmbed(String eventName, String description, String eventIcon, 
                                          String eventColor, int minutesUntilStart) {
        if (!isConfigured() || !plugin.getConfigManager().shouldSendDiscordAnnouncements() ||
            !plugin.getConfigManager().isEventNotificationsEmbedEnabled()) {
            return;
        }
        
        String webhookUrl = plugin.getConfigManager().getDiscordWebhookUrl("notifications");
        if (webhookUrl.isEmpty() || webhookUrl.equals("YOUR_ANNOUNCEMENT_WEBHOOK_URL_HERE")) {
            return;
        }
        
        CompletableFuture.runAsync(() -> {
            try {
                String embedJson = createEventNotificationEmbed(eventName, description, eventIcon, 
                    eventColor, minutesUntilStart);
                sendWebhook(embedJson, webhookUrl);
                plugin.getLogger().info("Discord webhook sent: Event notification - " + eventName);
            } catch (Exception e) {
                plugin.getLogger().warning("Failed to send Discord webhook: " + e.getMessage());
            }
        });
    }
    
    public void sendStartupMessage() {
        plugin.getLogger().info("sendStartupMessage called");
        
        if (!isConfigured()) {
            plugin.getLogger().warning("Webhook not configured, skipping startup message");
            return;
        }
        
        if (!plugin.getConfigManager().isSystemMessagesEmbedEnabled()) {
            plugin.getLogger().info("System messages disabled in config");
            return;
        }
        
        String webhookUrl = plugin.getConfigManager().getDiscordWebhookUrl("system");
        plugin.getLogger().info("System webhook URL: " + (webhookUrl.isEmpty() ? "EMPTY" : "***set***"));
        
        if (webhookUrl.isEmpty() || webhookUrl.equals("YOUR_ANNOUNCEMENT_WEBHOOK_URL_HERE")) {
            plugin.getLogger().warning("System webhook URL not configured, skipping");
            return;
        }
        
        CompletableFuture.runAsync(() -> {
            try {
                plugin.getLogger().info("Creating startup embed...");
                String embedJson = createStartupEmbed();
                plugin.getLogger().info("Sending webhook to Discord...");
                sendWebhook(embedJson, webhookUrl);
                plugin.getLogger().info("Discord webhook sent: Startup message");
            } catch (Exception e) {
                plugin.getLogger().warning("Failed to send startup webhook: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
    
    public void sendShutdownMessage() {
        if (!isConfigured() || !plugin.getConfigManager().isSystemMessagesEmbedEnabled()) {
            return;
        }
        
        String webhookUrl = plugin.getConfigManager().getDiscordWebhookUrl("system");
        if (webhookUrl.isEmpty() || webhookUrl.equals("YOUR_ANNOUNCEMENT_WEBHOOK_URL_HERE")) {
            return;
        }
        
        try {
            String embedJson = createShutdownEmbed();
            sendWebhook(embedJson, webhookUrl);
            plugin.getLogger().info("Discord webhook sent: Shutdown message");
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to send shutdown webhook: " + e.getMessage());
        }
    }
    
    public void sendReloadMessage() {
        if (!isConfigured() || !plugin.getConfigManager().isSystemMessagesEmbedEnabled()) {
            return;
        }
        
        String webhookUrl = plugin.getConfigManager().getDiscordWebhookUrl("system");
        if (webhookUrl.isEmpty() || webhookUrl.equals("YOUR_ANNOUNCEMENT_WEBHOOK_URL_HERE")) {
            return;
        }
        
        CompletableFuture.runAsync(() -> {
            try {
                String embedJson = createReloadEmbed();
                sendWebhook(embedJson, webhookUrl);
                plugin.getLogger().info("Discord webhook sent: Reload message");
            } catch (Exception e) {
                plugin.getLogger().warning("Failed to send reload webhook: " + e.getMessage());
            }
        });
    }
    
    private String createEventStartEmbed(String eventName, String description, String eventIcon, 
                                        String eventColor, String imageUrl, int durationMinutes) {
        long timestamp = Instant.now().getEpochSecond();
        String serverName = plugin.getConfigManager().getConfig().getString("discord.server-name", "Minecraft Server");
        String footerText = plugin.getConfigManager().getDiscordFooterText();
        String logoUrl = plugin.getConfigManager().getDiscordLogoUrl();
        
        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"embeds\": [{");
        json.append("\"title\": \"").append(eventIcon).append(" ETKİNLİK BAŞLADI!\",");
        json.append("\"description\": \"**").append(eventName).append("** etkinliği şimdi başladı!\",");
        json.append("\"color\": ").append(parseColor(eventColor)).append(",");
        json.append("\"fields\": [");
        json.append("{\"name\": \"📋 Etkinlik\", \"value\": \"").append(eventName).append("\", \"inline\": true},");
        json.append("{\"name\": \"📝 Açıklama\", \"value\": \"").append(description).append("\", \"inline\": true},");
        json.append("{\"name\": \"⏱️ Süre\", \"value\": \"").append(durationMinutes).append(" dakika\", \"inline\": true},");
        json.append("{\"name\": \"🎮 Sunucu\", \"value\": \"").append(serverName).append("\", \"inline\": true},");
        json.append("{\"name\": \"⏰ Başlama Zamanı\", \"value\": \"<t:").append(timestamp).append(":R>\", \"inline\": true}");
        json.append("],");
        
        if (imageUrl != null && !imageUrl.isEmpty()) {
            json.append("\"thumbnail\": {\"url\": \"").append(imageUrl).append("\"},");
        }
        
        json.append("\"footer\": {\"text\": \"").append(footerText).append("\"");
        if (logoUrl != null && !logoUrl.isEmpty()) {
            json.append(", \"icon_url\": \"").append(logoUrl).append("\"");
        }
        json.append("},");
        json.append("\"timestamp\": \"").append(Instant.now().toString()).append("\"");
        json.append("}]}");
        
        return json.toString();
    }
    
    private String createEventEndEmbed(String eventName, String eventIcon, String eventColor) {
        String footerText = plugin.getConfigManager().getDiscordFooterText();
        String logoUrl = plugin.getConfigManager().getDiscordLogoUrl();
        
        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"embeds\": [{");
        json.append("\"title\": \"").append(eventIcon).append(" ETKİNLİK BİTTİ!\",");
        json.append("\"description\": \"**").append(eventName).append("** etkinliği sona erdi!\",");
        json.append("\"color\": ").append(parseColor(eventColor, true)).append(",");
        json.append("\"fields\": [");
        json.append("{\"name\": \"📋 Etkinlik\", \"value\": \"").append(eventName).append("\", \"inline\": true},");
        json.append("{\"name\": \"🎉 Teşekkürler\", \"value\": \"Katılan herkese teşekkürler!\", \"inline\": false}");
        json.append("],");
        json.append("\"footer\": {\"text\": \"").append(footerText).append("\"");
        if (logoUrl != null && !logoUrl.isEmpty()) {
            json.append(", \"icon_url\": \"").append(logoUrl).append("\"");
        }
        json.append("},");
        json.append("\"timestamp\": \"").append(Instant.now().toString()).append("\"");
        json.append("}]}");
        
        return json.toString();
    }
    
    private String createEventUpcomingEmbed(String eventName, String description, String eventIcon, 
                                           String eventColor, int secondsUntilStart) {
        long startTimestamp = Instant.now().getEpochSecond() + secondsUntilStart;
        String footerText = plugin.getConfigManager().getDiscordFooterText();
        String logoUrl = plugin.getConfigManager().getDiscordLogoUrl();
        
        String timeText = formatTime(secondsUntilStart);
        
        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"embeds\": [{");
        json.append("\"title\": \"⚡ YAKLAŞAN ETKİNLİK!\",");
        json.append("\"description\": \"**").append(eventName).append("** ").append(timeText).append(" içinde başlayacak!\",");
        json.append("\"color\": ").append(parseColor("#f39c12")).append(",");
        json.append("\"fields\": [");
        json.append("{\"name\": \"📋 Etkinlik\", \"value\": \"").append(eventName).append("\", \"inline\": true},");
        json.append("{\"name\": \"📝 Açıklama\", \"value\": \"").append(description).append("\", \"inline\": true},");
        json.append("{\"name\": \"⏰ Başlama\", \"value\": \"<t:").append(startTimestamp).append(":R>\", \"inline\": true},");
        json.append("{\"name\": \"🎮 Hazır Olun!\", \"value\": \"Etkinlik başladığında duyuru yapılacak!\", \"inline\": false}");
        json.append("],");
        json.append("\"footer\": {\"text\": \"").append(footerText).append("\"");
        if (logoUrl != null && !logoUrl.isEmpty()) {
            json.append(", \"icon_url\": \"").append(logoUrl).append("\"");
        }
        json.append("},");
        json.append("\"timestamp\": \"").append(Instant.now().toString()).append("\"");
        json.append("}]}");
        
        return json.toString();
    }
    
    private String createStartupEmbed() {
        String footerText = plugin.getConfigManager().getDiscordFooterText();
        String logoUrl = plugin.getConfigManager().getDiscordLogoUrl();
        String version = plugin.getDescription().getVersion();
        
        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"embeds\": [{");
        json.append("\"title\": \"🤖 QEvents Discord Entegrasyonu\",");
        json.append("\"description\": \"Discord webhook entegrasyonu başarıyla aktif edildi!\",");
        json.append("\"color\": ").append(parseColor("#27ae60")).append(",");
        json.append("\"fields\": [");
        json.append("{\"name\": \"📢 Duyurular\", \"value\": \"Etkinlik duyuruları bu kanalda paylaşılacak\", \"inline\": true},");
        json.append("{\"name\": \"🎪 Etkinlikler\", \"value\": \"Otomatik ve manuel etkinlik bildirimleri\", \"inline\": true},");
        json.append("{\"name\": \"📊 Sürüm\", \"value\": \"QEvents v").append(version).append("\", \"inline\": true},");
        json.append("{\"name\": \"📊 Durum\", \"value\": \"✅ Sistem aktif ve hazır!\", \"inline\": false}");
        json.append("],");
        json.append("\"footer\": {\"text\": \"").append(footerText).append("\"");
        if (logoUrl != null && !logoUrl.isEmpty()) {
            json.append(", \"icon_url\": \"").append(logoUrl).append("\"");
        }
        json.append("},");
        json.append("\"timestamp\": \"").append(Instant.now().toString()).append("\"");
        json.append("}]}");
        
        return json.toString();
    }
    
    private String createEventNotificationEmbed(String eventName, String description, String eventIcon, 
                                               String eventColor, int minutesUntilStart) {
        String footerText = plugin.getConfigManager().getDiscordFooterText();
        String logoUrl = plugin.getConfigManager().getDiscordLogoUrl();
        String timeText = minutesUntilStart >= 60 ? 
            (minutesUntilStart / 60) + " saat" : 
            minutesUntilStart + " dakika";
        
        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"embeds\": [{");
        json.append("\"title\": \"").append(eventIcon).append(" ETKİNLİK HATIRLATMASI!\",");
        json.append("\"description\": \"**").append(eventName).append("** ").append(timeText).append(" içinde başlayacak!\",");
        json.append("\"color\": ").append(parseColor("#f39c12")).append(",");
        json.append("\"fields\": [");
        json.append("{\"name\": \"📋 Etkinlik\", \"value\": \"").append(eventName).append("\", \"inline\": true},");
        json.append("{\"name\": \"📝 Açıklama\", \"value\": \"").append(description).append("\", \"inline\": true},");
        json.append("{\"name\": \"⏰ Kalan Süre\", \"value\": \"").append(timeText).append("\", \"inline\": true}");
        json.append("],");
        json.append("\"footer\": {\"text\": \"").append(footerText).append("\"");
        if (logoUrl != null && !logoUrl.isEmpty()) {
            json.append(", \"icon_url\": \"").append(logoUrl).append("\"");
        }
        json.append("},");
        json.append("\"timestamp\": \"").append(Instant.now().toString()).append("\"");
        json.append("}]}");
        
        return json.toString();
    }
    
    private String createShutdownEmbed() {
        String footerText = plugin.getConfigManager().getDiscordFooterText();
        String logoUrl = plugin.getConfigManager().getDiscordLogoUrl();
        
        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"embeds\": [{");
        json.append("\"title\": \"🔴 QEvents Kapatılıyor\",");
        json.append("\"description\": \"Plugin kapatılıyor...\",");
        json.append("\"color\": ").append(parseColor("#e74c3c")).append(",");
        json.append("\"footer\": {\"text\": \"").append(footerText).append("\"");
        if (logoUrl != null && !logoUrl.isEmpty()) {
            json.append(", \"icon_url\": \"").append(logoUrl).append("\"");
        }
        json.append("},");
        json.append("\"timestamp\": \"").append(Instant.now().toString()).append("\"");
        json.append("}]}");
        
        return json.toString();
    }
    
    private String createReloadEmbed() {
        String footerText = plugin.getConfigManager().getDiscordFooterText();
        String logoUrl = plugin.getConfigManager().getDiscordLogoUrl();
        
        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"embeds\": [{");
        json.append("\"title\": \"🔄 QEvents Yeniden Yüklendi\",");
        json.append("\"description\": \"Plugin başarıyla yeniden yüklendi!\",");
        json.append("\"color\": ").append(parseColor("#f39c12")).append(",");
        json.append("\"footer\": {\"text\": \"").append(footerText).append("\"");
        if (logoUrl != null && !logoUrl.isEmpty()) {
            json.append(", \"icon_url\": \"").append(logoUrl).append("\"");
        }
        json.append("},");
        json.append("\"timestamp\": \"").append(Instant.now().toString()).append("\"");
        json.append("}]}");
        
        return json.toString();
    }
    
    private void sendWebhook(String jsonPayload, String webhookUrl) throws IOException {
        plugin.getLogger().info("Connecting to webhook URL...");
        URL url = new URL(webhookUrl);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("User-Agent", "QEvents-Webhook/1.0");
        connection.setDoOutput(true);
        
        plugin.getLogger().info("Sending JSON payload...");
        try (OutputStream os = connection.getOutputStream()) {
            byte[] input = jsonPayload.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }
        
        int responseCode = connection.getResponseCode();
        plugin.getLogger().info("Discord response code: " + responseCode);
        
        if (responseCode < 200 || responseCode >= 300) {
            throw new IOException("HTTP " + responseCode + ": " + connection.getResponseMessage());
        }
    }
    
    private int parseColor(String colorHex) {
        return parseColor(colorHex, false);
    }
    
    private int parseColor(String colorHex, boolean darker) {
        try {
            if (!colorHex.startsWith("#")) {
                colorHex = "#" + colorHex;
            }
            
            Color color = Color.decode(colorHex);
            
            if (darker) {
                // Make color darker for end events
                color = color.darker();
            }
            
            return (color.getRed() << 16) | (color.getGreen() << 8) | color.getBlue();
        } catch (Exception e) {
            // Default to blue if parsing fails
            return 0x3498db;
        }
    }
    
    private String formatTime(int seconds) {
        if (seconds < 60) {
            return seconds + " saniye";
        } else if (seconds < 3600) {
            int minutes = seconds / 60;
            int remainingSeconds = seconds % 60;
            if (remainingSeconds == 0) {
                return minutes + " dakika";
            } else {
                return minutes + " dakika " + remainingSeconds + " saniye";
            }
        } else {
            int hours = seconds / 3600;
            int minutes = (seconds % 3600) / 60;
            if (minutes == 0) {
                return hours + " saat";
            } else {
                return hours + " saat " + minutes + " dakika";
            }
        }
    }
}