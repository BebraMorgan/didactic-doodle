package ru.calvian.totalcraft.map.utils;

import xyz.jpenilla.squaremap.api.SimpleLayerProvider;


public interface MapRenderable {
    void render(SimpleLayerProvider provider);

    String getMarkerKey();
}