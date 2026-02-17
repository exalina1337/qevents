package com.qevents.events.types;

import com.qevents.QEvents;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public abstract class GameEvent {
    
    protected final QEvents plugin;
    protected final List<UUID> participants;
    protected Player starter;
    protected long startTime;
    protected boolean active;
    
    public GameEvent(QEvents plugin) {
        this.plugin = plugin;
        this.participants = new ArrayList<>();
        this.active = false;
    }
    
    public abstract String getEventType();
    public abstract String getDisplayName();
    public abstract String getDescription();
    public abstract boolean start();
    public abstract void stop();
    public abstract boolean canJoin(Player player);
    public abstract boolean joinEvent(Player player);
    public abstract boolean leaveEvent(Player player);
    
    public void setStarter(Player starter) {
        this.starter = starter;
    }
    
    public Player getStarter() {
        return starter;
    }
    
    public List<UUID> getParticipants() {
        return new ArrayList<>(participants);
    }
    
    public int getParticipantCount() {
        return participants.size();
    }
    
    public boolean isParticipant(Player player) {
        return participants.contains(player.getUniqueId());
    }
    
    public boolean isActive() {
        return active;
    }
    
    public long getStartTime() {
        return startTime;
    }
    
    public long getRunningTime() {
        return active ? (System.currentTimeMillis() - startTime) / 1000 : 0;
    }
    
    protected void setActive(boolean active) {
        this.active = active;
        if (active) {
            this.startTime = System.currentTimeMillis();
        }
    }
    
    protected void addParticipant(Player player) {
        if (!participants.contains(player.getUniqueId())) {
            participants.add(player.getUniqueId());
        }
    }
    
    protected void removeParticipant(Player player) {
        participants.remove(player.getUniqueId());
    }
}