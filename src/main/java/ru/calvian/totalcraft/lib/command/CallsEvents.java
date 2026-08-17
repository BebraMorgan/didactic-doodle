package ru.calvian.totalcraft.lib.command;

import org.bukkit.Bukkit;
import org.bukkit.event.Event;

public interface CallsEvents {
    default void callEvent(Event event) {
        Bukkit.getPluginManager().callEvent(event);
    }
}