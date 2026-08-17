package ru.calvian.totalcraft.events.state;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import ru.calvian.totalcraft.model.GamePlayer;
import ru.calvian.totalcraft.model.State;

/**
 * Событие удаления государства.
 * Может быть отменено через setCancelled(true).
 */
public class StateDeleteEvent extends Event implements Cancellable {

    private static final HandlerList handlers = new HandlerList();
    private boolean cancelled = false;

    @Getter
    private final Player bukkitPlayer;
    @Getter
    private final GamePlayer gamePlayer;
    @Getter
    private final State state;
    @Setter
    @Getter
    private String cancelMessage;

    public StateDeleteEvent(Player bukkitPlayer, GamePlayer gamePlayer, State state) {
        this.bukkitPlayer = bukkitPlayer;
        this.gamePlayer = gamePlayer;
        this.state = state;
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