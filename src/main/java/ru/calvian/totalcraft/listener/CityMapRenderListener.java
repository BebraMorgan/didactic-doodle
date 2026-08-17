package ru.calvian.totalcraft.listener;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import ru.calvian.totalcraft.Totalcraft;
import ru.calvian.totalcraft.events.city.CityCreateEvent;
import ru.calvian.totalcraft.events.city.CityDeleteEvent;
import ru.calvian.totalcraft.map.MapRenderService;
import ru.calvian.totalcraft.model.City;

public class CityMapRenderListener implements Listener {

    /**
     * После успешного создания города перерендериваем карту.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCityCreateSuccess(CityCreateEvent event) {
        City city = event.getCity();
        if (city == null) {
            return;
        }

        // Вызываем перерендер карты
        MapRenderService mapRenderService = Totalcraft.getInstance().getMapRenderService();
        if (mapRenderService != null) {
            // Выполняем в следующем тике, чтобы дать время завершиться транзакции
            Bukkit.getScheduler().runTaskLater(Totalcraft.getInstance(), () -> {
                mapRenderService.rerenderAfterCityCreate(city);
            }, 1L);
        }
    }

    /**
     * После успешного удаления города перерендериваем карту.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCityDeleteSuccess(CityDeleteEvent event) {
        City city = event.getCity();
        if (city == null) {
            return;
        }

        Long cityId = city.getId();

        // Вызываем перерендер карты
        MapRenderService mapRenderService = Totalcraft.getInstance().getMapRenderService();
        if (mapRenderService != null) {
            // Выполняем в следующем тике
            Bukkit.getScheduler().runTaskLater(Totalcraft.getInstance(), () -> {
                mapRenderService.rerenderAfterCityDelete(cityId);
            }, 1L);
        }
    }
}