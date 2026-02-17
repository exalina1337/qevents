package com.qevents.listeners;

import com.qevents.QEvents;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerListener implements Listener {
    
    private final QEvents plugin;
    
    public PlayerListener(QEvents plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        // Add player to bossbar if there's an active event notification
        plugin.getEventManager().addPlayerToBossbar(event.getPlayer());
    }
}