package com.qevents;

import org.bukkit.plugin.java.JavaPlugin;

public class QEventsSimple extends JavaPlugin {
    
    @Override
    public void onEnable() {
        getLogger().info("QEvents Simple başlatılıyor...");
        
        try {
            // Config kaydet
            saveDefaultConfig();
            getLogger().info("Config kaydedildi");
            
            // Commands kaydet
            getCommand("qevents").setExecutor(new SimpleCommand());
            getLogger().info("Commands kaydedildi");
            
            getLogger().info("QEvents Simple başarıyla yüklendi!");
            
        } catch (Exception e) {
            getLogger().severe("Hata oluştu: " + e.getMessage());
            e.printStackTrace();
            setEnabled(false);
        }
    }
    
    @Override
    public void onDisable() {
        getLogger().info("QEvents Simple kapatılıyor...");
    }
    
    private static class SimpleCommand implements org.bukkit.command.CommandExecutor {
        @Override
        public boolean onCommand(org.bukkit.command.CommandSender sender, 
                               org.bukkit.command.Command command, 
                               String label, String[] args) {
            sender.sendMessage("§6QEvents Simple çalışıyor!");
            return true;
        }
    }
}