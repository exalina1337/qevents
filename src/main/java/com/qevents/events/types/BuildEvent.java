package com.qevents.events.types;

import com.qevents.QEvents;
import com.qevents.utils.MessageUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class BuildEvent extends GameEvent {
    
    private int maxParticipants;
    private int duration; // in minutes
    private String theme;
    
    public BuildEvent(QEvents plugin) {
        super(plugin);
        this.maxParticipants = plugin.getConfigManager().getEventsConfig().getInt("events.build.max-participants", 10);
        this.duration = plugin.getConfigManager().getEventsConfig().getInt("events.build.duration", 20);
        this.theme = getRandomTheme();
    }
    
    @Override
    public String getEventType() {
        return "build";
    }
    
    @Override
    public String getDisplayName() {
        return "Yapı Yarışması";
    }
    
    @Override
    public String getDescription() {
        return "Tema: " + theme + " - En iyi yapıyı inşa edin!";
    }
    
    @Override
    public boolean start() {
        setActive(true);
        
        // Schedule auto-stop
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (isActive()) {
                stop();
            }
        }, duration * 60 * 20L);
        
        return true;
    }
    
    @Override
    public void stop() {
        setActive(false);
        
        // Announce winners
        if (!participants.isEmpty()) {
            MessageUtils.broadcast("&d🏗️ Yapı yarışması sona erdi!");
            MessageUtils.broadcast("&eTema: &f" + theme);
            MessageUtils.broadcast("&eKatılımcı sayısı: &f" + participants.size());
        }
        
        participants.clear();
    }
    
    @Override
    public boolean canJoin(Player player) {
        if (!isActive()) {
            MessageUtils.sendMessage(player, "&cBu etkinlik aktif değil!");
            return false;
        }
        
        if (isParticipant(player)) {
            MessageUtils.sendMessage(player, "&cZaten bu etkinliğe katıldınız!");
            return false;
        }
        
        if (participants.size() >= maxParticipants) {
            MessageUtils.sendMessage(player, "&cEtkinlik dolu! Maksimum katılımcı: " + maxParticipants);
            return false;
        }
        
        return true;
    }
    
    @Override
    public boolean joinEvent(Player player) {
        if (!canJoin(player)) {
            return false;
        }
        
        addParticipant(player);
        
        MessageUtils.sendMessage(player, "&aYapı yarışmasına katıldınız!");
        MessageUtils.sendMessage(player, "&eTema: &f" + theme);
        MessageUtils.sendMessage(player, "&eKatılımcı sayısı: &f" + participants.size() + "/" + maxParticipants);
        
        // Play join sound
        if (plugin.getConfigManager().areSoundsEnabled()) {
            MessageUtils.playSound(player, plugin.getConfigManager().getEventJoinSound());
        }
        
        // Broadcast join message
        MessageUtils.broadcast("&e" + player.getName() + " &7yapı yarışmasına katıldı! &8(" + participants.size() + "/" + maxParticipants + ")");
        
        return true;
    }
    
    @Override
    public boolean leaveEvent(Player player) {
        if (!isParticipant(player)) {
            MessageUtils.sendMessage(player, "&cBu etkinliğe katılmadınız!");
            return false;
        }
        
        removeParticipant(player);
        MessageUtils.sendMessage(player, "&c✗ Yapı yarışmasından ayrıldınız!");
        
        return true;
    }
    
    private String getRandomTheme() {
        String[] themes = {
            "Kale", "Ev", "Köprü", "Gemi", "Uçak", "Araba", "Hayvan", "Ağaç",
            "Çiçek", "Gökkuşağı", "Şato", "Piramit", "Roket", "Robot", "Ejder"
        };
        return themes[(int) (Math.random() * themes.length)];
    }
    
    public String getTheme() {
        return theme;
    }
}