package ru.calvian.totalcraft.map;

import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import ru.calvian.totalcraft.map.renderers.CityRenderer;
import ru.calvian.totalcraft.map.renderers.ProvinceRenderer;
import ru.calvian.totalcraft.model.City;
import ru.calvian.totalcraft.model.Province;
import ru.calvian.totalcraft.service.CityService;
import ru.calvian.totalcraft.service.ProvinceService;

import java.util.List;

@RequiredArgsConstructor
public class MapRenderService {

    private final SquareMapManager mapManager;
    private final ProvinceService provinceService;
    private final CityService cityService;

    public void initializeAndRender() {
        if (mapManager == null) {
            Bukkit.getLogger().warning("[TotalCraft] MapManager is not initialized. Skipping render.");
            return;
        }

        List<Province> provinces = provinceService.getAllProvincesWithAllRelations();

        if (provinces == null || provinces.isEmpty()) {
            Bukkit.getLogger().info("[TotalCraft] No provinces found in DB. Map layer will be empty.");
            return;
        }

        Bukkit.getLogger().info("[TotalCraft] Found " + provinces.size() + " provinces. Adding to render queue...");

        for (Province province : provinces) {
            mapManager.addRenderable(new ProvinceRenderer(province));
        }

        List<City> cities = cityService.getAllCities();
        Bukkit.getLogger().info("[TotalCraft] Found " + cities.size() + " cities. Adding to render queue...");

        for (City city : cities) {
            mapManager.addRenderable(new CityRenderer(city));
        }

        mapManager.render();
        Bukkit.getLogger().info("[TotalCraft] Map rendering completed.");
    }

    /**
     * Перерендеривает карту после создания города.
     * Обновляет информацию о провинции и добавляет маркер города.
     */
    public void rerenderAfterCityCreate(City city) {
        if (mapManager == null || city == null) {
            return;
        }

        Bukkit.getLogger().info("[TotalCraft] Rerendering map after city creation: " + city.getName());

        // Очищаем все маркеры
        mapManager.clear();

        // Перерендериваем все провинции (с обновленной информацией о городах)
        List<Province> provinces = provinceService.getAllProvincesWithAllRelations();
        for (Province province : provinces) {
            mapManager.addRenderable(new ProvinceRenderer(province));
        }

        // Добавляем новый город
        mapManager.addRenderable(new CityRenderer(city));

        // Отрисовываем
        mapManager.render();

        Bukkit.getLogger().info("[TotalCraft] Map rerender completed.");
    }

    /**
     * Перерендеривает карту после удаления города.
     */
    public void rerenderAfterCityDelete(Long cityId) {
        if (mapManager == null) {
            return;
        }

        Bukkit.getLogger().info("[TotalCraft] Rerendering map after city deletion: " + cityId);

        mapManager.clear();

        List<Province> provinces = provinceService.getAllProvincesWithAllRelations();
        for (Province province : provinces) {
            mapManager.addRenderable(new ProvinceRenderer(province));
        }

        List<City> cities = cityService.getAllCities();
        for (City city : cities) {
            mapManager.addRenderable(new CityRenderer(city));
        }

        mapManager.render();

        Bukkit.getLogger().info("[TotalCraft] Map rerender completed.");
    }

    public void shutdown() {
        if (mapManager != null) {
            mapManager.clear();
        }
    }
}