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
 * Событие назначения игрока мэром города.
 * Вызывается, когда игрок становится мэром (при создании города или через админ-команду).
 * Может быть отменено через setCancelled(true).
 */
public class PlayerBecomeMayorEvent extends Event implements Cancellable {

    private static final HandlerList handlers = new HandlerList();
    private boolean cancelled = false;

    @Getter
    private final Player bukkitPlayer;
    @Getter
    private final GamePlayer gamePlayer;
    @Getter
    private final City city;
    /**
     * -- GETTER --
     *  Возвращает предыдущего мэра (null, если это первый мэр города).
     */
    @Getter
    private final GamePlayer previousMayor;
    @Setter
    @Getter
    private String cancelMessage;

    /**
     * Конструктор для первого мэра (при создании города).
     */
    public PlayerBecomeMayorEvent(Player bukkitPlayer, GamePlayer gamePlayer, City city) {
        this.bukkitPlayer = bukkitPlayer;
        this.gamePlayer = gamePlayer;
        this.city = city;
        this.previousMayor = null;
    }

    /**
     * Конструктор для передачи прав от предыдущего мэра.
     */
    public PlayerBecomeMayorEvent(Player bukkitPlayer, GamePlayer gamePlayer, City city, GamePlayer previousMayor) {
        this.bukkitPlayer = bukkitPlayer;
        this.gamePlayer = gamePlayer;
        this.city = city;
        this.previousMayor = previousMayor;
    }

    /**
     * Проверяет, является ли это назначение первым мэром города.
     */
    public boolean isFirstMayor() {
        return previousMayor == null;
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