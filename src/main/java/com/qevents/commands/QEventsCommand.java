package com.qevents.commands;

import com.qevents.QEvents;
import com.qevents.events.EventManager;
import com.qevents.utils.MessageUtils;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Collection;
import java.util.List;

public class QEventsCommand implements CommandExecutor {
    
    private final QEvents plugin;
    
    public QEventsCommand(QEvents plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (sender instanceof Player) {
                showEventStatus((Player) sender);
            } else {
                showConsoleHelp(sender);
            }
            return true;
        }
        
        String subCommand = args[0].toLowerCase();
        
        switch (subCommand) {
            case "help":
            case "yardim":
                showHelp(sender);
                break;
                
            case "list":
            case "liste":
                showEventList(sender);
                break;
                
            case "status":
            case "durum":
                showEventStatus(sender);
                break;
                
            case "reload":
                if (!sender.hasPermission("qevents.admin")) {
                    MessageUtils.sendMessage((Player) sender, "&cYetkiniz yok!");
                    return true;
                }
                reloadPlugin(sender);
                break;
                
            case "force":
                if (!sender.hasPermission("qevents.admin")) {
                    MessageUtils.sendMessage((Player) sender, "&cYetkiniz yok!");
                    return true;
                }
                forceNextEvent(sender);
                break;
                
            case "info":
                showPluginInfo(sender);
                break;
                
            case "debug":
                if (!sender.hasPermission("qevents.admin")) {
                    MessageUtils.sendMessage((Player) sender, "&cYetkiniz yok!");
                    return true;
                }
                showDebugInfo(sender);
                break;
                
            default:
                showHelp(sender);
                break;
        }
        
        return true;
    }
    
    private void showHelp(CommandSender sender) {
        if (sender instanceof Player) {
            Player player = (Player) sender;
            MessageUtils.sendMessage(player, "");
            MessageUtils.sendMessage(player, "&6&m                    &r &6QEvents Yardım &m                    ");
            MessageUtils.sendMessage(player, "");
            MessageUtils.sendMessage(player, "&e/qevents &8- &7Aktif etkinlikleri göster");
            MessageUtils.sendMessage(player, "&e/qevents list &8- &7Tüm etkinlik türlerini listele");
            MessageUtils.sendMessage(player, "&e/qevents status &8- &7Etkinlik durumunu göster");
            MessageUtils.sendMessage(player, "&e/qevents info &8- &7Plugin bilgilerini göster");
            MessageUtils.sendMessage(player, "");
            MessageUtils.sendMessage(player, "&e/event list &8- &7Mevcut etkinlikleri listele");
            MessageUtils.sendMessage(player, "&e/event info <komut> &8- &7Etkinlik detaylarını göster");
            
            if (player.hasPermission("qevents.admin")) {
                MessageUtils.sendMessage(player, "");
                MessageUtils.sendMessage(player, "&cAdmin Komutları:");
                MessageUtils.sendMessage(player, "&c/qevents reload &8- &7Plugini yeniden yükle");
                MessageUtils.sendMessage(player, "&c/qevents force &8- &7Sonraki etkinliği zorla başlat");
                MessageUtils.sendMessage(player, "&c/qevents debug &8- &7Debug bilgilerini göster");
                MessageUtils.sendMessage(player, "&c/event start <komut> &8- &7Etkinlik başlat");
            }
            
            MessageUtils.sendMessage(player, "");
            MessageUtils.sendMessage(player, "&6&m                                                              ");
            MessageUtils.sendMessage(player, "");
        } else {
            showConsoleHelp(sender);
        }
    }
    
    private void showConsoleHelp(CommandSender sender) {
        sender.sendMessage("§6=== QEvents Console Commands ===");
        sender.sendMessage("§e/qevents list §7- List all event types");
        sender.sendMessage("§e/qevents status §7- Show event status");
        sender.sendMessage("§e/qevents reload §7- Reload plugin");
        sender.sendMessage("§e/qevents force §7- Force next event");
        sender.sendMessage("§e/qevents info §7- Show plugin info");
        sender.sendMessage("§e/event start <type> §7- Start event");
        sender.sendMessage("§e/event stop <type> §7- Stop event");
    }
    
    private void showEventList(CommandSender sender) {
        if (sender instanceof Player) {
            Player player = (Player) sender;
            MessageUtils.sendMessage(player, "");
            MessageUtils.sendMessage(player, "&6Mevcut Etkinlik Türleri:");
            MessageUtils.sendMessage(player, "");
            
            for (String eventType : plugin.getEventManager().getEventTypes()) {
                String displayName = getEventDisplayName(eventType);
                boolean isActive = plugin.getEventManager().hasActiveEvent(eventType);
                String status = isActive ? "&aAktif" : "&7Pasif";
                
                MessageUtils.sendMessage(player, "&e• &f" + displayName + " &8- " + status);
            }
            
            MessageUtils.sendMessage(player, "");
        } else {
            sender.sendMessage("§6Available Event Types:");
            for (String eventType : plugin.getEventManager().getEventTypes()) {
                boolean isActive = plugin.getEventManager().hasActiveEvent(eventType);
                String status = isActive ? "§aActive" : "§7Inactive";
                sender.sendMessage("§e• " + eventType + " §8- " + status);
            }
        }
    }
    
    private void showEventStatus(CommandSender sender) {
        List<String> activeEvents = plugin.getEventManager().getActiveEvents();
        
        if (sender instanceof Player) {
            Player player = (Player) sender;
            
            if (activeEvents.isEmpty()) {
                MessageUtils.sendMessage(player, "&eŞu anda aktif etkinlik yok!");
                
                if (plugin.getEventScheduler().isSchedulerRunning()) {
                    long timeUntilNext = plugin.getEventScheduler().getTimeUntilNextEvent();
                    if (timeUntilNext > 0) {
                        String timeStr = MessageUtils.formatTime(timeUntilNext);
                        MessageUtils.sendMessage(player, "&7Sonraki otomatik etkinlik: &f" + timeStr);
                    }
                }
                return;
            }
            
            MessageUtils.sendMessage(player, "");
            MessageUtils.sendMessage(player, "&6Aktif Etkinlikler:");
            MessageUtils.sendMessage(player, "");
            
            for (String eventName : activeEvents) {
                MessageUtils.sendMessage(player, "&e• &f" + eventName);
            }
            MessageUtils.sendMessage(player, "");
        } else {
            if (activeEvents.isEmpty()) {
                sender.sendMessage("§eNo active events");
                return;
            }
            
            sender.sendMessage("§6Active Events:");
            for (String eventName : activeEvents) {
                sender.sendMessage("§e• " + eventName);
            }
        }
    }
    
    private void reloadPlugin(CommandSender sender) {
        try {
            plugin.getConfigManager().reloadConfigs();
            plugin.getEventManager().reloadEvents(); // Reload events from events.yml
            plugin.getEventScheduler().stopScheduler();
            plugin.getEventScheduler().startScheduler();
            
            if (sender instanceof Player) {
                MessageUtils.sendMessage((Player) sender, "&aQEvents başarıyla yeniden yüklendi!");
            } else {
                sender.sendMessage("§aQEvents reloaded successfully!");
            }
        } catch (Exception e) {
            if (sender instanceof Player) {
                MessageUtils.sendMessage((Player) sender, "&cYeniden yükleme sırasında hata oluştu!");
            } else {
                sender.sendMessage("§cError reloading plugin: " + e.getMessage());
            }
            plugin.getLogger().severe("Error reloading plugin: " + e.getMessage());
        }
    }
    
    private void forceNextEvent(CommandSender sender) {
        if (!plugin.getEventScheduler().isSchedulerRunning()) {
            if (sender instanceof Player) {
                MessageUtils.sendMessage((Player) sender, "&cOtomatik etkinlik sistemi kapalı!");
            } else {
                sender.sendMessage("§cAuto event scheduler is disabled!");
            }
            return;
        }
        
        plugin.getEventScheduler().forceNextEvent();
        
        if (sender instanceof Player) {
            MessageUtils.sendMessage((Player) sender, "&aSonraki etkinlik zorla başlatılıyor...");
        } else {
            sender.sendMessage("§aForcing next event...");
        }
    }
    
    private void showPluginInfo(CommandSender sender) {
        if (sender instanceof Player) {
            Player player = (Player) sender;
            MessageUtils.sendMessage(player, "");
            MessageUtils.sendMessage(player, "&6QEvents Plugin Bilgileri");
            MessageUtils.sendMessage(player, "");
            MessageUtils.sendMessage(player, "&eSürüm: &f" + plugin.getDescription().getVersion());
            MessageUtils.sendMessage(player, "&eYazar: &f" + plugin.getDescription().getAuthors().get(0));
            MessageUtils.sendMessage(player, "&eWebsite: &f" + plugin.getDescription().getWebsite());
            MessageUtils.sendMessage(player, "");
            MessageUtils.sendMessage(player, "&eAktif Etkinlik Sayısı: &f" + plugin.getEventManager().getActiveEvents().size());
            MessageUtils.sendMessage(player, "&eOtomatik Etkinlikler: &f" + (plugin.getConfigManager().areAutoEventsEnabled() ? "Açık" : "Kapalı"));
            MessageUtils.sendMessage(player, "&eDiscord Entegrasyonu: &f" + (plugin.getConfigManager().isDiscordEnabled() ? "Açık" : "Kapalı"));
            MessageUtils.sendMessage(player, "");
        } else {
            sender.sendMessage("§6QEvents v" + plugin.getDescription().getVersion());
            sender.sendMessage("§eAuthor: " + plugin.getDescription().getAuthors().get(0));
            sender.sendMessage("§eActive Events: " + plugin.getEventManager().getActiveEvents().size());
            sender.sendMessage("§eAuto Events: " + (plugin.getConfigManager().areAutoEventsEnabled() ? "Enabled" : "Disabled"));
            sender.sendMessage("§eDiscord: " + (plugin.getConfigManager().isDiscordEnabled() ? "Enabled" : "Disabled"));
        }
    }
    
    private String getEventDisplayName(String eventType) {
        switch (eventType.toLowerCase()) {
            case "parkour":
                return "Parkour Yarışması";
            case "pvp":
                return "PvP Turnuvası";
            case "build":
                return "Yapı Yarışması";
            default:
                return eventType;
        }
    }
    
    private void showDebugInfo(CommandSender sender) {
        // Get timezone from config
        String timezoneStr = plugin.getConfigManager().getConfig().getString("auto-events.timezone", "Europe/Istanbul");
        ZoneId timezone;
        
        try {
            timezone = ZoneId.of(timezoneStr);
        } catch (Exception e) {
            timezone = ZoneId.systemDefault();
        }
        
        if (sender instanceof Player) {
            Player player = (Player) sender;
            MessageUtils.sendMessage(player, "");
            MessageUtils.sendMessage(player, "&6QEvents Debug Bilgileri");
            MessageUtils.sendMessage(player, "");
            
            // Server time
            java.time.LocalTime now = java.time.ZonedDateTime.now(timezone).toLocalTime();
            MessageUtils.sendMessage(player, "&eSunucu Saati: &f" + now.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")));
            MessageUtils.sendMessage(player, "&eTimezone: &f" + timezoneStr);
            
            // Scheduler status
            MessageUtils.sendMessage(player, "&eScheduler Durumu: &f" + (plugin.getEventScheduler().isSchedulerRunning() ? "Aktif" : "Kapalı"));
            
            // Next event time
            long timeUntilNext = plugin.getEventScheduler().getTimeUntilNextEvent();
            if (timeUntilNext > 0) {
                String timeStr = MessageUtils.formatTime(timeUntilNext);
                MessageUtils.sendMessage(player, "&eSonraki Etkinlik: &f" + timeStr);
            } else {
                MessageUtils.sendMessage(player, "&eSonraki Etkinlik: &cBulunamadı");
            }
            
            // All scheduled events
            MessageUtils.sendMessage(player, "");
            MessageUtils.sendMessage(player, "&eProgramlanmış Etkinlikler:");
            for (EventManager.EventInfo eventInfo : plugin.getEventManager().getAllEvents()) {
                if (eventInfo.isAutoStart() && !eventInfo.getStartTimes().isEmpty()) {
                    MessageUtils.sendMessage(player, "&e• &f" + eventInfo.getDisplayName());
                    MessageUtils.sendMessage(player, "  &7Saatler: &f" + String.join(", ", eventInfo.getStartTimes()));
                }
            }
            
            MessageUtils.sendMessage(player, "");
        } else {
            sender.sendMessage("§6=== QEvents Debug Info ===");
            java.time.LocalTime now = java.time.ZonedDateTime.now(timezone).toLocalTime();
            sender.sendMessage("§eServer Time: " + now.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")));
            sender.sendMessage("§eTimezone: " + timezoneStr);
            sender.sendMessage("§eScheduler Running: " + plugin.getEventScheduler().isSchedulerRunning());
            
            long timeUntilNext = plugin.getEventScheduler().getTimeUntilNextEvent();
            if (timeUntilNext > 0) {
                sender.sendMessage("§eNext Event In: " + MessageUtils.formatTime(timeUntilNext));
            } else {
                sender.sendMessage("§eNext Event: §cNot found");
            }
        }
    }
}