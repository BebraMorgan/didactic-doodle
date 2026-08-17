package ru.calvian.totalcraft.map.renderers;

import org.bukkit.Bukkit;
import org.hibernate.Hibernate;
import org.locationtech.jts.geom.Coordinate;
import ru.calvian.totalcraft.map.utils.MapRenderable;
import ru.calvian.totalcraft.model.City;
import ru.calvian.totalcraft.model.GamePlayer;
import xyz.jpenilla.squaremap.api.Key;
import xyz.jpenilla.squaremap.api.Point;
import xyz.jpenilla.squaremap.api.SimpleLayerProvider;
import xyz.jpenilla.squaremap.api.marker.Marker;
import xyz.jpenilla.squaremap.api.marker.MarkerOptions;

import java.awt.*;

public class CityRenderer implements MapRenderable {

    private final City city;

    public CityRenderer(City city) {
        this.city = city;
    }

    @Override
    public void render(SimpleLayerProvider provider) {
        Coordinate center;
        if (city.getProvince() != null && city.getProvince().getBoundary() != null) {
            center = city.getProvince().getBoundary().getCentroid().getCoordinate();
        } else {
            center = new Coordinate(0, 0);
        }

        Point point = Point.of(center.x, center.y);
        Marker marker = Marker.circle(point, 50);

        MarkerOptions options = MarkerOptions.builder()
                .strokeColor(new Color(0xFFAA00))
                .strokeWeight(3)
                .fillColor(new Color(0xFFAA00))
                .fillOpacity(0.6)
                .hoverTooltip(buildHoverTooltip())
                .clickTooltip(buildClickTooltip())
                .build();

        marker.markerOptions(options);

        Key key = Key.of(getMarkerKey());
        provider.addMarker(key, marker);
    }

    @Override
    public String getMarkerKey() {
        return "city_" + city.getId();
    }

    private String buildHoverTooltip() {
        return """
                <div style="padding:6px 10px;">
                    <b style="font-size:14px; color:#FFAA00;">
                        🏙️ %s
                    </b>
                </div>
                """.formatted(city.getName());
    }

    private String buildClickTooltip() {
        // БЕЗОПАСНОЕ ПОЛУЧЕНИЕ МЭРА с инициализацией прокси
        String mayorName = "Не назначен";
        try {
            GamePlayer mayor = city.getMayor();
            if (mayor != null) {
                // Принудительно инициализируем прокси, если нужно
                Hibernate.initialize(mayor);
                mayorName = mayor.getName();
            }
        } catch (Exception e) {
            Bukkit.getLogger().warning("[CityRenderer] Failed to load mayor for city " + city.getName() + ": " + e.getMessage());
        }

        // БЕЗОПАСНОЕ ПОЛУЧЕНИЕ НАСЕЛЕНИЯ
        int population = 0;
        try {
            if (city.getPlayers() != null) {
                Hibernate.initialize(city.getPlayers());
                population = city.getPlayers().size();
            }
        } catch (Exception e) {
            Bukkit.getLogger().warning("[CityRenderer] Failed to load players for city " + city.getName() + ": " + e.getMessage());
        }

        // БЕЗОПАСНОЕ ПОЛУЧЕНИЕ ГОСУДАРСТВА
        String stateName = "Независимый";
        try {
            if (city.getState() != null) {
                Hibernate.initialize(city.getState());
                stateName = city.getState().getName();
            }
        } catch (Exception e) {
            Bukkit.getLogger().warning("[CityRenderer] Failed to load state for city " + city.getName() + ": " + e.getMessage());
        }

        // БЕЗОПАСНОЕ ПОЛУЧЕНИЕ ПРОВИНЦИИ
        String provinceName = "Нет";
        try {
            if (city.getProvince() != null) {
                Hibernate.initialize(city.getProvince());
                provinceName = city.getProvince().getName();
            }
        } catch (Exception e) {
            Bukkit.getLogger().warning("[CityRenderer] Failed to load province for city " + city.getName() + ": " + e.getMessage());
        }

        return """
                <div style="padding:8px 12px; min-width:180px;">
                    <div style="font-size:15px; font-weight:bold; color:#FFAA00;">
                        🏙️ %s
                    </div>
                    <hr style="border:0; border-top:1px solid #444; margin:6px 0;">
                    <div style="font-size:12px; color:#ccc;">
                        <b>Мэр:</b> %s<br>
                        <b>Население:</b> %d<br>
                        <b>Государство:</b> %s<br>
                        <b>Провинция:</b> %s<br>
                        <b>ID:</b> %d
                    </div>
                </div>
                """.formatted(
                city.getName(),
                mayorName,
                population,
                stateName,
                provinceName,
                city.getId()
        );
    }
}