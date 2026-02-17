package com.qevents.events.types;

import com.qevents.QEvents;
import com.qevents.utils.MessageUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class PvPEvent extends GameEvent {
    
    private int maxParticipants;
    private int duration; // in minutes
    
    public PvPEvent(QEvents plugin) {
        super(plugin);
        this.maxParticipants = plugin.getConfigManager().getEventsConfig().getInt("events.pvp.max-participants", 16);
        this.duration = plugin.getConfigManager().getEventsConfig().getInt("events.pvp.duration", 15);
    }
    
    @Override
    public String getEventType() {
        return "pvp";
    }
    
    @Override
    public String getDisplayName() {
        return "PvP Turnuvası";
    }
    
    @Override
    public String getDescription() {
        return "Son ayakta kalan kazanır!";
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
            MessageUtils.broadcast("&c⚔️ PvP turnuvası sona erdi!");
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
        
        MessageUtils.sendMessage(player, "&a✓ PvP turnuvasına katıldınız!");
        MessageUtils.sendMessage(player, "&eKatılımcı sayısı: &f" + participants.size() + "/" + maxParticipants);
        
        // Play join sound
        if (plugin.getConfigManager().areSoundsEnabled()) {
            MessageUtils.playSound(player, plugin.getConfigManager().getEventJoinSound());
        }
        
        // Broadcast join message
        MessageUtils.broadcast("&e" + player.getName() + " &7PvP turnuvasına katıldı! &8(" + participants.size() + "/" + maxParticipants + ")");
        
        return true;
    }
    
    @Override
    public boolean leaveEvent(Player player) {
        if (!isParticipant(player)) {
            MessageUtils.sendMessage(player, "&cBu etkinliğe katılmadınız!");
            return false;
        }
        
        removeParticipant(player);
        MessageUtils.sendMessage(player, "&c✗ PvP turnuvasından ayrıldınız!");
        
        return true;
    }
}