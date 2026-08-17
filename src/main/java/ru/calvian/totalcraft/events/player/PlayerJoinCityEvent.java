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
 * Событие присоединения игрока к городу.
 * Вызывается, когда игрок вступает в город.
 * Может быть отменено через setCancelled(true).
 */
public class PlayerJoinCityEvent extends Event implements Cancellable {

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
     *  Возвращает предыдущий город игрока (null, если игрок не был в городе).
     */
    @Getter
    private final City previousCity;
    @Setter
    @Getter
    private String cancelMessage;

    /**
     * Конструктор для игрока, который не был в городе.
     */
    public PlayerJoinCityEvent(Player bukkitPlayer, GamePlayer gamePlayer, City city) {
        this.bukkitPlayer = bukkitPlayer;
        this.gamePlayer = gamePlayer;
        this.city = city;
        this.previousCity = null;
    }

    /**
     * Конструктор для игрока, который переходит из одного города в другой.
     */
    public PlayerJoinCityEvent(Player bukkitPlayer, GamePlayer gamePlayer, City city, City previousCity) {
        this.bukkitPlayer = bukkitPlayer;
        this.gamePlayer = gamePlayer;
        this.city = city;
        this.previousCity = previousCity;
    }

    /**
     * Проверяет, переходит ли игрок из другого города.
     */
    public boolean isTransfer() {
        return previousCity != null;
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