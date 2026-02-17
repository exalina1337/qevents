package com.qevents;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class QEventsMinimal extends JavaPlugin {
    
    @Override
    public void onEnable() {
        getLogger().info("=================================");
        getLogger().info("QEvents Minimal başlatılıyor...");
        getLogger().info("=================================");
        
        // Config oluştur
        saveDefaultConfig();
        
        getLogger().info("QEvents Minimal başarıyla yüklendi!");
    }
    
    @Override
    public void onDisable() {
        getLogger().info("QEvents Minimal kapatıldı!");
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("qevents")) {
            sender.sendMessage("§6§l=== QEvents Minimal ===");
            sender.sendMessage("§ePlugin çalışıyor!");
            sender.sendMessage("§7Sürüm: §f1.0.0");
            sender.sendMessage("§7Paper: §f" + Bukkit.getVersion());
            return true;
        }
        return false;
    }
}
