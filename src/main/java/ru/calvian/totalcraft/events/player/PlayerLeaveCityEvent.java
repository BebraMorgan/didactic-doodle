package ru.calvian.totalcraft.events.player;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import ru.calvian.totalcraft.model.City;
import ru.calvian.totalcraft.model.GamePlayer;

/**
 * Событие выхода игрока из города.
 * Вызывается, когда игрок покидает город.
 * Может быть отменено через setCancelled(true).
 */
public class PlayerLeaveCityEvent extends Event implements Cancellable {

    private static final HandlerList handlers = new HandlerList();
    private boolean cancelled = false;

    @Getter
    private final Player bukkitPlayer;
    @Getter
    private final GamePlayer gamePlayer;
    @Getter
    private final City city;
    @Setter
    @Getter
    private String cancelMessage;

    public PlayerLeaveCityEvent(Player bukkitPlayer, GamePlayer gamePlayer, City city) {
        this.bukkitPlayer = bukkitPlayer;
        this.gamePlayer = gamePlayer;
        this.city = city;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }
}