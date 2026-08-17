package ru.calvian.totalcraft.map;

import org.bukkit.Bukkit;
import org.bukkit.World;
import ru.calvian.totalcraft.map.utils.MapRenderable;
import xyz.jpenilla.squaremap.api.*;

import java.util.ArrayList;
import java.util.List;

public class SquareMapManager {

    private final Squaremap api;
    private final List<MapRenderable> renderers = new ArrayList<>();
    private SimpleLayerProvider layer;
    private MapWorld mapWorld;

    public SquareMapManager() {
        this.api = SquaremapProvider.get();
    }

    public void init() {
        World world = Bukkit.getWorld("world");
        if (world == null) {
            Bukkit.getLogger().warning("[SquareMap] World 'world' not found!");
            return;
        }

        this.mapWorld = api.getWorldIfEnabled(
                BukkitAdapter.worldIdentifier(world)
        ).orElse(null);

        if (mapWorld == null) {
            Bukkit.getLogger().warning("[SquareMap] World 'world' is not enabled in squaremap config!");
            return;
        }

        Key key = Key.of("provinces_layer");

        this.layer = SimpleLayerProvider.builder("Provinces")
                .showControls(true)
                .defaultHidden(false)
                .layerPriority(10)
                .zIndex(250)
                .build();

        mapWorld.layerRegistry().register(key, layer);
    }


    public void addRenderable(MapRenderable renderable) {
        if (renderable != null) {
            this.renderers.add(renderable);
        }
    }


    public void render() {
        if (layer == null || mapWorld == null) {
            Bukkit.getLogger().warning("[SquareMap] Cannot render: layer or mapWorld is null. Call init() first.");
            return;
        }

        // 1. Очищаем текущие маркеры на слое
        layer.clearMarkers();
        Bukkit.getLogger().info("[SquareMap] Layer cleared. Starting render of " + renderers.size() + " objects...");

        // 2. Итерируем по списку и отрисовываем каждый объект
        int successCount = 0;
        for (MapRenderable renderer : renderers) {
            try {
                renderer.render(layer);
                successCount++;
            } catch (Exception e) {
                Bukkit.getLogger().severe("[SquareMap] Failed to render object with key: " + renderer.getMarkerKey());
                e.printStackTrace();
            }
        }

        Bukkit.getLogger().info("[SquareMap] Render complete. Successfully rendered " + successCount + " objects.");
    }


    public void clear() {
        if (layer != null) {
            layer.clearMarkers();
        }
        renderers.clear();
        Bukkit.getLogger().info("[SquareMap] Manager cleared.");
    }
}