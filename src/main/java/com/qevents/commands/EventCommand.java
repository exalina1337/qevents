package com.qevents.commands;

import com.qevents.QEvents;
import com.qevents.events.EventManager;
import com.qevents.utils.MessageUtils;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class EventCommand implements CommandExecutor {
    
    private final QEvents plugin;
    
    public EventCommand(QEvents plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            showEventHelp(sender);
            return true;
        }
        
        String subCommand = args[0].toLowerCase();
        
        switch (subCommand) {
            case "start":
            case "baslat":
                if (!sender.hasPermission("qevents.manage")) {
                    MessageUtils.sendMessage((Player) sender, "&cYetkiniz yok!");
                    return true;
                }
                startEvent(sender, args);
                break;
                
            case "list":
            case "liste":
                showEventList(sender);
                break;
                
            case "info":
                showEventInfo(sender, args);
                break;
                
            default:
                showEventHelp(sender);
                break;
        }
        
        return true;
    }
    
    private void startEvent(CommandSender sender, String[] args) {
        if (args.length < 2) {
            if (sender instanceof Player) {
                MessageUtils.sendMessage((Player) sender, "&cKullanım: &e/event start <komut>");
                showAvailableEvents(sender);
            } else {
                sender.sendMessage("§cUsage: /event start <command>");
                showAvailableEvents(sender);
            }
            return;
        }
        
        String eventCommand = args[1].toLowerCase();
        boolean started = plugin.getEventManager().startEvent(eventCommand, sender instanceof Player ? (Player) sender : null);
        
        if (started) {
            if (sender instanceof Player) {
                MessageUtils.sendMessage((Player) sender, "&a✓ " + eventCommand + " etkinliği başlatıldı!");
            } else {
                sender.sendMessage("§aEvent started successfully: " + eventCommand);
            }
        } else {
            if (sender instanceof Player) {
                MessageUtils.sendMessage((Player) sender, "&c✗ Etkinlik başlatılamadı!");
            } else {
                sender.sendMessage("§cFailed to start event: " + eventCommand);
            }
        }
    }
    
    private void showEventList(CommandSender sender) {
        if (sender instanceof Player) {
            Player player = (Player) sender;
            MessageUtils.sendMessage(player, "");
            MessageUtils.sendMessage(player, "&6&l🎪 Mevcut Etkinlikler:");
            MessageUtils.sendMessage(player, "");
            
            for (EventManager.EventInfo eventInfo : plugin.getEventManager().getAllEvents()) {
                MessageUtils.sendMessage(player, "&e• " + eventInfo.getDisplayName());
                MessageUtils.sendMessage(player, "  &7Komut: &f/event start " + eventInfo.getCommand());
                MessageUtils.sendMessage(player, "  &7Açıklama: &f" + eventInfo.getDescription());
                MessageUtils.sendMessage(player, "  &7Süre: &f" + eventInfo.getDuration() + " dakika");
                MessageUtils.sendMessage(player, "");
            }
        } else {
            sender.sendMessage("§6Available Events:");
            for (EventManager.EventInfo eventInfo : plugin.getEventManager().getAllEvents()) {
                sender.sendMessage("§e• " + eventInfo.getDisplayName() + " §7(Command: " + eventInfo.getCommand() + ")");
                sender.sendMessage("  §7Description: " + eventInfo.getDescription());
                sender.sendMessage("  §7Duration: " + eventInfo.getDuration() + " minutes");
            }
        }
    }
    
    private void showEventInfo(CommandSender sender, String[] args) {
        if (args.length < 2) {
            if (sender instanceof Player) {
                MessageUtils.sendMessage((Player) sender, "&cKullanım: &e/event info <komut>");
            } else {
                sender.sendMessage("§cUsage: /event info <command>");
            }
            return;
        }
        
        String eventCommand = args[1].toLowerCase();
        EventManager.EventInfo eventInfo = plugin.getEventManager().getEventInfo(eventCommand);
        
        if (eventInfo == null) {
            if (sender instanceof Player) {
                MessageUtils.sendMessage((Player) sender, "&cBu komutla etkinlik bulunamadı!");
            } else {
                sender.sendMessage("§cEvent not found with command: " + eventCommand);
            }
            return;
        }
        
        if (sender instanceof Player) {
            Player player = (Player) sender;
            MessageUtils.sendMessage(player, "");
            MessageUtils.sendMessage(player, "&6&l📋 " + eventInfo.getDisplayName() + " Bilgileri");
            MessageUtils.sendMessage(player, "");
            MessageUtils.sendMessage(player, "&eAçıklama: &f" + eventInfo.getDescription());
            MessageUtils.sendMessage(player, "&eKomut: &f/event start " + eventInfo.getCommand());
            MessageUtils.sendMessage(player, "&eSüre: &f" + eventInfo.getDuration() + " dakika");
            MessageUtils.sendMessage(player, "&eOtomatik Başlatma: &f" + (eventInfo.isAutoStart() ? "Açık" : "Kapalı"));
            
            if (!eventInfo.getStartTimes().isEmpty()) {
                MessageUtils.sendMessage(player, "&eProgramlı Saatler: &f" + String.join(", ", eventInfo.getStartTimes()));
            }
            
            MessageUtils.sendMessage(player, "");
        } else {
            sender.sendMessage("§6Event Info: " + eventInfo.getDisplayName());
            sender.sendMessage("§eDescription: " + eventInfo.getDescription());
            sender.sendMessage("§eCommand: /event start " + eventInfo.getCommand());
            sender.sendMessage("§eDuration: " + eventInfo.getDuration() + " minutes");
            sender.sendMessage("§eAuto Start: " + (eventInfo.isAutoStart() ? "Enabled" : "Disabled"));
            
            if (!eventInfo.getStartTimes().isEmpty()) {
                sender.sendMessage("§eScheduled Times: " + String.join(", ", eventInfo.getStartTimes()));
            }
        }
    }
    
    private void showAvailableEvents(CommandSender sender) {
        if (sender instanceof Player) {
            Player player = (Player) sender;
            MessageUtils.sendMessage(player, "&eMevcut etkinlik komutları:");
            for (String command : plugin.getEventManager().getEventCommands()) {
                MessageUtils.sendMessage(player, "&a• &f" + command);
            }
        } else {
            sender.sendMessage("§eAvailable event commands:");
            for (String command : plugin.getEventManager().getEventCommands()) {
                sender.sendMessage("§a• §f" + command);
            }
        }
    }
    
    private void showEventHelp(CommandSender sender) {
        if (sender instanceof Player) {
            Player player = (Player) sender;
            MessageUtils.sendMessage(player, "");
            MessageUtils.sendMessage(player, "&6&l🎪 Event Komutları:");
            MessageUtils.sendMessage(player, "");
            MessageUtils.sendMessage(player, "&e/event list &7- Mevcut etkinlikleri listele");
            MessageUtils.sendMessage(player, "&e/event info <komut> &7- Etkinlik bilgilerini göster");
            
            if (player.hasPermission("qevents.manage")) {
                MessageUtils.sendMessage(player, "");
                MessageUtils.sendMessage(player, "&c&lAdmin Komutları:");
                MessageUtils.sendMessage(player, "&c/event start <komut> &7- Etkinlik başlat");
            }
            
            MessageUtils.sendMessage(player, "");
        } else {
            sender.sendMessage("§6Event Commands:");
            sender.sendMessage("§e/event list §7- List available events");
            sender.sendMessage("§e/event info <command> §7- Show event information");
            sender.sendMessage("§e/event start <command> §7- Start event (admin only)");
        }
    }
}