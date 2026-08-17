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
 * Событие передачи статуса мэра от одного игрока другому.
 * Вызывается, когда текущий мэр передает права новому мэру.
 * Может быть отменено через setCancelled(true).
 */
public class MayorTransferEvent extends Event implements Cancellable {

    private static final HandlerList handlers = new HandlerList();
    private boolean cancelled = false;

    /**
     * -- GETTER --
     *  Возвращает Bukkit-игрока текущего мэра (того, кто инициировал передачу).
     */
    @Getter
    private final Player currentMayorBukkitPlayer;
    /**
     * -- GETTER --
     *  Возвращает текущего мэра (того, кто передает права).
     */
    @Getter
    private final GamePlayer currentMayor;
    /**
     * -- GETTER --
     *  Возвращает нового мэра (того, кому передаются права).
     */
    @Getter
    private final GamePlayer newMayor;
    /**
     * -- GETTER --
     *  Возвращает город, в котором происходит передача прав.
     */
    @Getter
    private final City city;
    @Setter
    @Getter
    private String cancelMessage;

    public MayorTransferEvent(Player currentMayorBukkitPlayer, GamePlayer currentMayor,
                              GamePlayer newMayor, City city) {
        this.currentMayorBukkitPlayer = currentMayorBukkitPlayer;
        this.currentMayor = currentMayor;
        this.newMayor = newMayor;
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