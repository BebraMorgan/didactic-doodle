package ru.calvian.totalcraft.map.renderers;

import org.locationtech.jts.geom.Coordinate;
import ru.calvian.totalcraft.map.utils.MapRenderable;
import ru.calvian.totalcraft.model.City;
import ru.calvian.totalcraft.model.Province;
import xyz.jpenilla.squaremap.api.Key;
import xyz.jpenilla.squaremap.api.Point;
import xyz.jpenilla.squaremap.api.SimpleLayerProvider;
import xyz.jpenilla.squaremap.api.marker.Marker;
import xyz.jpenilla.squaremap.api.marker.MarkerOptions;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ProvinceRenderer implements MapRenderable {

    private final Province province;

    public ProvinceRenderer(Province province) {
        this.province = province;
    }

    @Override
    public void render(SimpleLayerProvider provider) {
        List<Point> points = new ArrayList<>();
        for (Coordinate c : province.getBoundary().getCoordinates()) {
            points.add(Point.of(c.x, c.y));
        }

        Marker polygon = Marker.polygon(points);

        // Определяем цвет в зависимости от наличия города и государства
        Color strokeColor;
        Color fillColor;

        if (province.getState() != null) {
            // Провинция входит в государство - синий цвет
            strokeColor = new Color(0x00AAFF);
            fillColor = new Color(0x00AAFF);
        } else if (province.getCity() != null) {
            // Провинция занята городом - зеленый цвет
            strokeColor = new Color(0x00FFAA);
            fillColor = new Color(0x00FFAA);
        } else {
            // Свободная провинция - белый цвет
            strokeColor = new Color(0xFFFFFF);
            fillColor = new Color(0xFFFFFF);
        }

        MarkerOptions options = MarkerOptions.builder()
                .strokeColor(strokeColor)
                .strokeWeight(2)
                .fillColor(fillColor)
                .fillOpacity(0.25)
                .hoverTooltip(buildHoverTooltip())
                .clickTooltip(buildClickTooltip())
                .build();

        polygon.markerOptions(options);

        Key key = Key.of(getMarkerKey());
        provider.addMarker(key, polygon);
    }

    @Override
    public String getMarkerKey() {
        return "province_" + province.getId();
    }

    private String buildHoverTooltip() {
        return """
                <div style="padding:6px 10px;">
                    <b style="font-size:14px; color:#00ffaa;">
                        🌍 %s
                    </b>
                </div>
                """.formatted(province.getName());
    }

    private String buildClickTooltip() {
        City city = province.getCity();
        String cityName = city != null ? city.getName() : "Нет";
        String stateName = province.getState() != null ? province.getState().getName() : "Нет";

        return """
                <div style="padding:8px 12px; min-width:160px;">
                    <div style="font-size:15px; font-weight:bold; color:#00ffaa;">
                        🏛 %s
                    </div>
                    <hr style="border:0; border-top:1px solid #444; margin:6px 0;">
                    <div style="font-size:12px; color:#ccc;">
                        <b>Город:</b> %s<br>
                        <b>Государство:</b> %s<br>
                        <b>ID:</b> %d
                    </div>
                </div>
                """.formatted(
                province.getName(),
                cityName,
                stateName,
                province.getId()
        );
    }
}